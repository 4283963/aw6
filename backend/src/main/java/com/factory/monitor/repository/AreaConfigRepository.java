package com.factory.monitor.repository;

import com.factory.monitor.entity.AreaConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AreaConfigRepository extends JpaRepository<AreaConfig, Long> {

    Optional<AreaConfig> findByAreaName(String areaName);

    void deleteByAreaName(String areaName);
}
