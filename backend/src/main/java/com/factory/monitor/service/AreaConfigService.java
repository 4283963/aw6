package com.factory.monitor.service;

import com.factory.monitor.entity.AreaConfig;
import com.factory.monitor.repository.AreaConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AreaConfigService {

    private final AreaConfigRepository areaConfigRepository;

    public List<AreaConfig> findAll() {
        return areaConfigRepository.findAll();
    }

    public Optional<AreaConfig> findByAreaName(String areaName) {
        return areaConfigRepository.findByAreaName(areaName);
    }

    @Transactional
    public AreaConfig save(AreaConfig config) {
        Optional<AreaConfig> existing = areaConfigRepository.findByAreaName(config.getAreaName());
        if (existing.isPresent()) {
            AreaConfig toUpdate = existing.get();
            toUpdate.setTempThreshold(config.getTempThreshold());
            toUpdate.setHumidityThreshold(config.getHumidityThreshold());
            toUpdate.setDutyEmail(config.getDutyEmail());
            toUpdate.setDutyPerson(config.getDutyPerson());
            return areaConfigRepository.save(toUpdate);
        }
        return areaConfigRepository.save(config);
    }

    @Transactional
    public void deleteByAreaName(String areaName) {
        areaConfigRepository.deleteByAreaName(areaName);
    }
}
