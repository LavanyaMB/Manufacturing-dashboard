package com.manufacturing.config;

import com.manufacturing.event.MachineAlertEvent;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

@Configuration
public class KafkaConfig {

    @Value("${app.kafka.topics.machine-alert}")
    private String alertTopic;

    @Value("${app.kafka.topics.machine-alert-dlt}")
    private String alertDltTopic;

    @Bean
    public NewTopic machineAlertTopic() {
        return TopicBuilder.name(alertTopic).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic machineAlertDltTopic() {
        return TopicBuilder.name(alertDltTopic).partitions(1).replicas(1).build();
    }

    @Bean
    public KafkaTemplate<String, MachineAlertEvent> kafkaTemplate(
            ProducerFactory<String, MachineAlertEvent> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }
}
