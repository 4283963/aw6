package com.factory.monitor.repository;

import com.factory.monitor.entity.SensorData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SensorDataRepository extends JpaRepository<SensorData, Long> {

    List<SensorData> findByAreaAndTimestampBetween(String area, LocalDateTime start, LocalDateTime end);

    Optional<SensorData> findTopBySensorIdOrderByTimestampDesc(String sensorId);

    List<SensorData> findByTimestampBetween(LocalDateTime start, LocalDateTime end);

    void deleteByTimestampBefore(LocalDateTime timestamp);
}
