package com.manufacturing.kafka.consumer;

import com.manufacturing.event.MachineAlertEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class AlertNotificationConsumer {

    @KafkaListener(topics = "${app.kafka.topics.machine-alert}", groupId = "email-alert-group")
    public void handleAlertEvent(MachineAlertEvent event) {
        log.warn("🚨 ALERT [{}] Machine: {} | Metric: {} | Value: {} exceeds threshold: {}",
                event.getSeverity(),
                event.getMachineCode(),
                event.getMetricType(),
                event.getActualValue(),
                event.getThresholdValue());
    }
}