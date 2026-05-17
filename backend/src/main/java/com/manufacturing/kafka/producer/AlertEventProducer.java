package com.manufacturing.kafka.producer;

import com.manufacturing.event.MachineAlertEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component @RequiredArgsConstructor @Slf4j
public class AlertEventProducer {

    private final KafkaTemplate<String, MachineAlertEvent> kafkaTemplate;

    @Value("${app.kafka.topics.machine-alert}")
    private String alertTopic;

    public void publishAlert(MachineAlertEvent event) {
        try {
            kafkaTemplate.send(alertTopic, event.getMachineId().toString(), event);
            log.info("Alert published for machine: {}", event.getMachineCode());
        } catch (Exception e) {
            log.warn("Kafka unavailable - alert not published for machine: {}. Error: {}",
                    event.getMachineCode(), e.getMessage());
        }
    }
}