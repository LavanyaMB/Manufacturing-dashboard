package com.manufacturing.kafka.consumer;

import com.manufacturing.event.MachineAlertEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component @RequiredArgsConstructor @Slf4j
public class WebSocketAlertConsumer {

    private final SimpMessagingTemplate messagingTemplate;

    @KafkaListener(topics = "${app.kafka.topics.machine-alert}", groupId = "websocket-alert-group")
    public void handleAlertEvent(MachineAlertEvent event) {
        log.info("Pushing alert to WebSocket for machine: {}", event.getMachineCode());
        messagingTemplate.convertAndSend("/topic/alerts", event);
        messagingTemplate.convertAndSend("/topic/alerts/" + event.getMachineId(), event);
    }
}
