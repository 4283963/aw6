package com.factory.monitor.service;

import com.factory.monitor.entity.AlertEvent;
import com.factory.monitor.entity.AreaConfig;
import com.factory.monitor.repository.AlertEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AlertService {

    private final AlertEventRepository alertEventRepository;
    private final JavaMailSender mailSender;

    @Transactional
    public AlertEvent createAlert(String area, String alertType,
                                  Double currentValue, Double thresholdValue,
                                  AreaConfig areaConfig) {
        String message = String.format("区域[%s] %s超标: 当前值%.1f, 阈值%.1f",
                area, alertType, currentValue, thresholdValue);

        AlertEvent event = new AlertEvent();
        event.setArea(area);
        event.setAlertType(alertType);
        event.setCurrentValue(currentValue);
        event.setThresholdValue(thresholdValue);
        event.setMessage(message);
        event.setEmailSent(false);
        event.setCreatedAt(LocalDateTime.now());

        AlertEvent saved = alertEventRepository.save(event);
        log.warn("ALERT: {}", message);

        if (areaConfig != null && areaConfig.getDutyEmail() != null
                && !areaConfig.getDutyEmail().trim().isEmpty()) {
            sendAlertEmailAsync(saved, areaConfig);
        } else {
            log.warn("area {} has no duty email configured, skip email notification", area);
        }

        return saved;
    }

    @Async
    public void sendAlertEmailAsync(AlertEvent event, AreaConfig areaConfig) {
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setTo(areaConfig.getDutyEmail());
            mail.setSubject("【厂房环境告警】" + event.getArea() + " " + event.getAlertType() + "超标");
            mail.setText(buildEmailBody(event, areaConfig));
            mailSender.send(mail);

            event.setEmailSent(true);
            event.setEmailSentAt(LocalDateTime.now());
            alertEventRepository.save(event);
            log.info("alert email sent to {} for area {}", areaConfig.getDutyEmail(), event.getArea());
        } catch (Exception e) {
            log.error("failed to send alert email for area {}: {}", event.getArea(), e.getMessage(), e);
        }
    }

    private String buildEmailBody(AlertEvent event, AreaConfig areaConfig) {
        StringBuilder sb = new StringBuilder();
        sb.append("厂房环境监控系统 - 告警通知\n\n");
        sb.append("告警区域: ").append(event.getArea()).append("\n");
        sb.append("告警类型: ").append(event.getAlertType()).append("\n");
        sb.append("当前数值: ").append(String.format("%.1f", event.getCurrentValue())).append("\n");
        sb.append("报警阈值: ").append(String.format("%.1f", event.getThresholdValue())).append("\n");
        sb.append("告警时间: ").append(event.getCreatedAt()).append("\n");
        if (areaConfig.getDutyPerson() != null) {
            sb.append("值班人员: ").append(areaConfig.getDutyPerson()).append("\n");
        }
        sb.append("\n请及时处理！");
        return sb.toString();
    }

    public List<AlertEvent> findRecentAlerts(int hours) {
        LocalDateTime start = LocalDateTime.now().minusHours(hours);
        LocalDateTime end = LocalDateTime.now();
        return alertEventRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(start, end);
    }

    public List<AlertEvent> findAlertsByArea(String area) {
        return alertEventRepository.findByAreaOrderByCreatedAtDesc(area);
    }

    public List<AlertEvent> findAllAlerts() {
        return alertEventRepository.findAllByOrderByCreatedAtDesc();
    }
}
