package com.manufacturing.service;

import com.manufacturing.entity.Alert;
import com.manufacturing.entity.AlertThreshold;
import com.manufacturing.entity.Machine;
import com.manufacturing.enums.AlertSeverity;
import com.manufacturing.enums.MetricType;
import com.manufacturing.kafka.producer.AlertEventProducer;
import com.manufacturing.repository.AlertRepository;
import com.manufacturing.repository.AlertThresholdRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlertServiceTest {

    @Mock private AlertThresholdRepository thresholdRepository;
    @Mock private AlertRepository alertRepository;
    @Mock private AlertEventProducer alertEventProducer;
    @InjectMocks private AlertService alertService;

    private Machine machine;
    private AlertThreshold threshold;

    @BeforeEach
    void setUp() {
        machine = Machine.builder()
                .id(UUID.randomUUID()).code("MCH-001").name("Test Machine").build();
        threshold = AlertThreshold.builder()
                .id(UUID.randomUUID()).machine(machine)
                .metricType(MetricType.TEMPERATURE)
                .maxValue(100.0).severity(AlertSeverity.HIGH).isActive(true).build();
    }

    @Test
    void checkThreshold_whenValueExceedsMax_shouldCreateAlertAndPublishEvent() {
        when(thresholdRepository.findByMachineIdAndMetricTypeAndIsActiveTrue(
                machine.getId(), MetricType.TEMPERATURE))
                .thenReturn(Optional.of(threshold));
        when(alertRepository.save(any(Alert.class))).thenAnswer(i -> i.getArgument(0));

        alertService.checkThreshold(machine, MetricType.TEMPERATURE, 115.0);

        verify(alertRepository).save(any(Alert.class));
        verify(alertEventProducer).publishAlert(any());
    }

    @Test
    void checkThreshold_whenValueWithinRange_shouldNotCreateAlert() {
        when(thresholdRepository.findByMachineIdAndMetricTypeAndIsActiveTrue(
                machine.getId(), MetricType.TEMPERATURE))
                .thenReturn(Optional.of(threshold));

        alertService.checkThreshold(machine, MetricType.TEMPERATURE, 85.0);

        verify(alertRepository, never()).save(any());
        verify(alertEventProducer, never()).publishAlert(any());
    }

    @Test
    void checkThreshold_whenNoThresholdConfigured_shouldDoNothing() {
        when(thresholdRepository.findByMachineIdAndMetricTypeAndIsActiveTrue(
                machine.getId(), MetricType.TEMPERATURE))
                .thenReturn(Optional.empty());

        alertService.checkThreshold(machine, MetricType.TEMPERATURE, 150.0);

        verify(alertRepository, never()).save(any());
    }
}
