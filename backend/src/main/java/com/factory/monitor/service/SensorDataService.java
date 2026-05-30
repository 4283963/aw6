package com.factory.monitor.service;

import com.factory.monitor.dto.AreaStatus;
import com.factory.monitor.dto.AreaSummaryDTO;
import com.factory.monitor.dto.SensorDataDTO;
import com.factory.monitor.entity.AlertEvent;
import com.factory.monitor.entity.AreaConfig;
import com.factory.monitor.entity.SensorData;
import com.factory.monitor.repository.SensorDataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SensorDataService {

    private final SensorDataRepository sensorDataRepository;
    private final AreaConfigService areaConfigService;
    private final AlertService alertService;

    private static final double MIN_VALID_TEMP_MIN = -40.0;
    private static final double MAX_VALID_TEMP_MAX = 85.0;
    private static final double MIN_VALID_HUMIDITY = 0.0;
    private static final double MAX_VALID_HUMIDITY = 100.0;
    private static final int MIN_VALID_DATA_THRESHOLD = 1;
    private static final double OFFLINE_RATIO_THRESHOLD = 0.3;
    private static final int ALERT_CHECK_MINUTES = 5;

    @Transactional
    public List<SensorData> batchSave(List<SensorDataDTO> dtoList) {
        if (dtoList == null || dtoList.isEmpty()) {
            return Collections.emptyList();
        }
        List<SensorData> entities = dtoList.stream()
                .filter(Objects::nonNull)
                .map(this::toEntity)
                .filter(this::isValidSensorData)
                .collect(Collectors.toList());
        if (entities.isEmpty()) {
            log.warn("batchSave: no valid data to save, all {} records filtered out", dtoList.size());
            return Collections.emptyList();
        }
        List<SensorData> saved = sensorDataRepository.saveAll(entities);

        Set<String> affectedAreas = saved.stream()
                .map(SensorData::getArea)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        for (String area : affectedAreas) {
            try {
                checkThresholds(area);
            } catch (Exception e) {
                log.error("threshold check failed for area {}: {}", area, e.getMessage(), e);
            }
        }

        return saved;
    }

    private void checkThresholds(String area) {
        Optional<AreaConfig> configOpt = areaConfigService.findByAreaName(area);
        if (configOpt.isEmpty()) {
            return;
        }
        AreaConfig config = configOpt.get();

        AreaSummaryDTO summary = getAreaSummary(area, ALERT_CHECK_MINUTES);
        if (summary == null || summary.getStatus() == AreaStatus.OFFLINE) {
            return;
        }

        if (config.getTempThreshold() != null && summary.getAvgTemperature() != null
                && summary.getAvgTemperature() > config.getTempThreshold()) {
            try {
                alertService.createAlert(area, "温度",
                        summary.getAvgTemperature(), config.getTempThreshold(), config);
            } catch (Exception e) {
                log.error("create temp alert failed for area {}: {}", area, e.getMessage());
            }
        }

        if (config.getHumidityThreshold() != null && summary.getAvgHumidity() != null
                && summary.getAvgHumidity() > config.getHumidityThreshold()) {
            try {
                alertService.createAlert(area, "湿度",
                        summary.getAvgHumidity(), config.getHumidityThreshold(), config);
            } catch (Exception e) {
                log.error("create humidity alert failed for area {}: {}", area, e.getMessage());
            }
        }
    }

    public AreaSummaryDTO getAreaSummary(String area, int minutes) {
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusMinutes(minutes);
        List<SensorData> areaData = sensorDataRepository.findByAreaAndTimestampBetween(area, start, end);
        return calculateAreaSummary(area, areaData, 1);
    }

    public Map<String, AreaSummaryDTO> getAllAreasSummaryMap(int minutes) {
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusMinutes(minutes);
        List<SensorData> allData = sensorDataRepository.findByTimestampBetween(start, end);

        Map<String, List<SensorData>> groupedData = allData.stream()
                .collect(Collectors.groupingBy(SensorData::getArea));

        long distinctSensors = allData.stream()
                .map(SensorData::getSensorId)
                .distinct()
                .count();
        long totalAreas = groupedData.keySet().size();
        long sensorsPerArea = totalAreas > 0 ? Math.max(1, distinctSensors / totalAreas) : 1;

        Map<String, AreaSummaryDTO> result = new HashMap<>();

        for (Map.Entry<String, List<SensorData>> entry : groupedData.entrySet()) {
            try {
                AreaSummaryDTO summary = calculateAreaSummary(entry.getKey(), entry.getValue(), sensorsPerArea);
                result.put(entry.getKey(), summary);
            } catch (Exception e) {
                log.error("calculate area {} summary failed: {}", entry.getKey(), e.getMessage());
                result.put(entry.getKey(), createOfflineSummary(entry.getKey(), sensorsPerArea));
            }
        }
        return result;
    }

    public List<AreaSummaryDTO> getAllAreasSummary(int minutes) {
        return new ArrayList<>(getAllAreasSummaryMap(minutes).values());
    }

    private AreaSummaryDTO calculateAreaSummary(String area, List<SensorData> areaData, long expectedSensorCount) {
        if (areaData == null || areaData.isEmpty()) {
            return createOfflineSummary(area, expectedSensorCount);
        }

        List<SensorData> validData = areaData.stream()
                .filter(this::isValidSensorData)
                .collect(Collectors.toList());

        if (validData.isEmpty()) {
            log.warn("area {}: all {} data records invalid, marked as offline", area, areaData.size());
            return createOfflineSummary(area, expectedSensorCount);
        }

        double validRatio = (double) validData.size() / areaData.size();

        try {
            DoubleSummaryStatistics tempStats = validData.stream()
                    .filter(d -> d.getTemperature() != null)
                    .mapToDouble(SensorData::getTemperature)
                    .summaryStatistics();

            DoubleSummaryStatistics humStats = validData.stream()
                    .filter(d -> d.getHumidity() != null)
                    .mapToDouble(SensorData::getHumidity)
                    .summaryStatistics();

            if (tempStats.getCount() < MIN_VALID_DATA_THRESHOLD
                    || humStats.getCount() < MIN_VALID_DATA_THRESHOLD) {
                log.warn("area {}: not enough valid data (temp:{}, hum:{}, marked offline",
                        area, tempStats.getCount(), humStats.getCount());
                return createOfflineSummary(area, expectedSensorCount);
            }

            AreaStatus status = validRatio < OFFLINE_RATIO_THRESHOLD
                    ? AreaStatus.WARNING
                    : AreaStatus.ONLINE;

            return new AreaSummaryDTO(
                    area,
                    tempStats.getAverage(),
                    humStats.getAverage(),
                    (long) validData.size(),
                    expectedSensorCount,
                    status
            );
        } catch (ArithmeticException e) {
            log.error("area {}: arithmetic exception during average calculation: {}", area, e.getMessage());
            return createOfflineSummary(area, expectedSensorCount);
        } catch (Exception e) {
            log.error("area {}: unexpected exception: {}", area, e.getMessage());
            return createOfflineSummary(area, expectedSensorCount);
        }
    }

    private AreaSummaryDTO createOfflineSummary(String area, long expectedSensorCount) {
        return new AreaSummaryDTO(
                area,
                null,
                null,
                0L,
                expectedSensorCount,
                AreaStatus.OFFLINE
        );
    }

    private boolean isValidSensorData(SensorData data) {
        if (data == null) return false;
        if (data.getSensorId() == null || data.getSensorId().trim().isEmpty()) return false;
        if (data.getArea() == null || data.getArea().trim().isEmpty()) return false;
        if (data.getTimestamp() == null) return false;

        boolean tempValid = data.getTemperature() != null
                && data.getTemperature() >= MIN_VALID_TEMP_MIN
                && data.getTemperature() <= MAX_VALID_TEMP_MAX;

        boolean humValid = data.getHumidity() != null
                && data.getHumidity() >= MIN_VALID_HUMIDITY
                && data.getHumidity() <= MAX_VALID_HUMIDITY;

        return tempValid && humValid;
    }

    private SensorData toEntity(SensorDataDTO dto) {
        SensorData entity = new SensorData();
        entity.setSensorId(dto.getSensorId());
        entity.setSensorName(dto.getSensorName());
        entity.setArea(dto.getZone());
        entity.setTemperature(dto.getTemperature());
        entity.setHumidity(dto.getHumidity());
        if (dto.getTimestamp() != null) {
            entity.setTimestamp(LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(dto.getTimestamp()), ZoneId.systemDefault()));
        } else {
            entity.setTimestamp(LocalDateTime.now());
        }
        return entity;
    }

    public List<SensorData> findByAreaAndTimeRange(String area, LocalDateTime start, LocalDateTime end) {
        return sensorDataRepository.findByAreaAndTimestampBetween(area, start, end);
    }

    public SensorData findLatestBySensorId(String sensorId) {
        return sensorDataRepository.findTopBySensorIdOrderByTimestampDesc(sensorId).orElse(null);
    }

    @Transactional
    public void deleteBefore(LocalDateTime timestamp) {
        sensorDataRepository.deleteByTimestampBefore(timestamp);
    }
}
