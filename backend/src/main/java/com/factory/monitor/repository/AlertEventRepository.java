package com.factory.monitor.repository;

import com.factory.monitor.entity.AlertEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AlertEventRepository extends JpaRepository<AlertEvent, Long> {

    List<AlertEvent> findByAreaOrderByCreatedAtDesc(String area);

    List<AlertEvent> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime start, LocalDateTime end);

    List<AlertEvent> findByEmailSentFalse();

    List<AlertEvent> findAllByOrderByCreatedAtDesc();
}
