package com.manufacturing.repository;

import com.manufacturing.entity.MetricReading;
import com.manufacturing.enums.MetricType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface MetricReadingRepository extends JpaRepository<MetricReading, UUID> {
    List<MetricReading> findByMachineIdAndMetricTypeAndRecordedAtAfterOrderByRecordedAtAsc(
        UUID machineId, MetricType metricType, LocalDateTime after);

    @Query("SELECT m FROM MetricReading m WHERE m.machine.id = :machineId AND m.recordedAt = " +
           "(SELECT MAX(m2.recordedAt) FROM MetricReading m2 WHERE m2.machine.id = :machineId AND m2.metricType = m.metricType)")
    List<MetricReading> findLatestReadingsPerMetric(@Param("machineId") UUID machineId);

    void deleteByRecordedAtBefore(LocalDateTime before);
}
