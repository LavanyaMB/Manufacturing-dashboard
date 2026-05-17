package com.manufacturing.service;

import com.manufacturing.entity.Alert;
import com.manufacturing.entity.AlertThreshold;
import com.manufacturing.entity.Machine;
import com.manufacturing.enums.MetricType;
import com.manufacturing.event.MachineAlertEvent;
import com.manufacturing.kafka.producer.AlertEventProducer;
import com.manufacturing.repository.AlertRepository;
import com.manufacturing.repository.AlertThresholdRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.UUID;

@Service @RequiredArgsConstructor @Slf4j
public class AlertService {

    private final AlertThresholdRepository thresholdRepository;
    private final AlertRepository alertRepository;
    private final AlertEventProducer alertEventProducer;

    @Transactional
    public void checkThreshold(Machine machine, MetricType metricType, double value) {
        thresholdRepository.findByMachineIdAndMetricTypeAndIsActiveTrue(machine.getId(), metricType)
                .ifPresent(threshold -> {
                    boolean breached = isBreached(threshold, value);
                    if (breached) {
                        Alert alert = createAlert(machine, threshold, value);
                        publishAlertEvent(alert, machine, threshold, value);
                    }
                });
    }

    private boolean isBreached(AlertThreshold threshold, double value) {
        if (threshold.getMaxValue() != null && value > threshold.getMaxValue()) return true;
        if (threshold.getMinValue() != null && value < threshold.getMinValue()) return true;
        return false;
    }

    @Transactional
    public Alert createAlert(Machine machine, AlertThreshold threshold, double value) {
        double thresholdValue = value > (threshold.getMaxValue() != null ? threshold.getMaxValue() : Double.MAX_VALUE)
                ? threshold.getMaxValue() : threshold.getMinValue();

        String message = String.format("Machine %s: %s value %.2f breached threshold %.2f",
                machine.getCode(), threshold.getMetricType(), value, thresholdValue);

        Alert alert = Alert.builder()
                .machine(machine)
                .metricType(threshold.getMetricType())
                .actualValue(value)
                .thresholdValue(thresholdValue)
                .severity(threshold.getSeverity())
                .message(message)
                .build();
        return alertRepository.save(alert);
    }

    private void publishAlertEvent(Alert alert, Machine machine, AlertThreshold threshold, double value) {
        MachineAlertEvent event = MachineAlertEvent.builder()
                .alertId(alert.getId())
                .machineId(machine.getId())
                .machineCode(machine.getCode())
                .machineName(machine.getName())
                .metricType(threshold.getMetricType())
                .actualValue(value)
                .thresholdValue(alert.getThresholdValue())
                .severity(threshold.getSeverity())
                .message(alert.getMessage())
                .supervisorEmail("supervisor@manufacturing.com")
                .occurredAt(LocalDateTime.now())
                .build();
        alertEventProducer.publishAlert(event);
    }

    public Page<Alert> getUnacknowledgedAlerts(Pageable pageable) {
        return alertRepository.findByIsAcknowledgedFalseOrderByCreatedAtDesc(pageable);
    }

    public long countUnacknowledgedAlerts() {
        return alertRepository.countByIsAcknowledgedFalse();
    }

    @Transactional
    public Alert acknowledgeAlert(UUID alertId, UUID userId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new RuntimeException("Alert not found: " + alertId));
        alert.setAcknowledged(true);
        alert.setAcknowledgedBy(userId);
        alert.setAcknowledgedAt(LocalDateTime.now());
        return alertRepository.save(alert);
    }
}
