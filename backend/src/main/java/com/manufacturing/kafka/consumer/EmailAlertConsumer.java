package com.manufacturing.kafka.consumer;

import com.manufacturing.event.MachineAlertEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class EmailAlertConsumer {

    @KafkaListener(topics = "${app.kafka.topics.machine-alert}", groupId = "websocket-alert-group")
    public void handleAlertEvent(MachineAlertEvent event) {
        log.info("Alert received for machine: {} severity: {}",
                event.getMachineCode(), event.getSeverity());
    }
}