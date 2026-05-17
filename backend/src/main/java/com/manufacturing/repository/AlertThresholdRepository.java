package com.manufacturing.repository;

import com.manufacturing.entity.AlertThreshold;
import com.manufacturing.enums.MetricType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AlertThresholdRepository extends JpaRepository<AlertThreshold, UUID> {
    List<AlertThreshold> findByMachineIdAndIsActiveTrue(UUID machineId);
    Optional<AlertThreshold> findByMachineIdAndMetricTypeAndIsActiveTrue(UUID machineId, MetricType metricType);
}
