package com.manufacturing.service;

import com.manufacturing.dto.response.MetricReadingResponse;
import com.manufacturing.enums.MetricType;
import com.manufacturing.repository.MetricReadingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MetricsService {

    private final MetricReadingRepository metricReadingRepository;

    public List<MetricReadingResponse> getRecentMetrics(UUID machineId, MetricType metricType, int minutes) {
        LocalDateTime since = LocalDateTime.now().minusMinutes(minutes);
        return metricReadingRepository
                .findByMachineIdAndMetricTypeAndRecordedAtAfterOrderByRecordedAtAsc(machineId, metricType, since)
                .stream()
                .map(r -> MetricReadingResponse.builder()
                        .machineId(r.getMachine().getId())
                        .machineCode(r.getMachine().getCode())
                        .machineName(r.getMachine().getName())
                        .metricType(r.getMetricType())
                        .value(r.getValue())
                        .unit(r.getUnit())
                        .recordedAt(r.getRecordedAt())
                        .build())
                .toList();
    }

    public List<MetricReadingResponse> getLatestMetrics(UUID machineId) {
        return metricReadingRepository.findLatestReadingsPerMetric(machineId)
                .stream()
                .map(r -> MetricReadingResponse.builder()
                        .machineId(r.getMachine().getId())
                        .machineCode(r.getMachine().getCode())
                        .machineName(r.getMachine().getName())
                        .metricType(r.getMetricType())
                        .value(r.getValue())
                        .unit(r.getUnit())
                        .recordedAt(r.getRecordedAt())
                        .build())
                .toList();
    }
}
