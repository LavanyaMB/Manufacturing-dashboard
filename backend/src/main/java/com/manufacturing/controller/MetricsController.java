package com.manufacturing.controller;

import com.manufacturing.dto.response.MetricReadingResponse;
import com.manufacturing.enums.MetricType;
import com.manufacturing.service.MetricsService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/api/metrics")
@RequiredArgsConstructor
@Tag(name = "Metrics")
public class MetricsController {

    private final MetricsService metricsService;

    @GetMapping("/machine/{machineId}/latest")
    public ResponseEntity<List<MetricReadingResponse>> getLatest(@PathVariable UUID machineId) {
        return ResponseEntity.ok(metricsService.getLatestMetrics(machineId));
    }

    @GetMapping("/machine/{machineId}")
    public ResponseEntity<List<MetricReadingResponse>> getRecent(
            @PathVariable UUID machineId,
            @RequestParam MetricType metricType,
            @RequestParam(defaultValue = "30") int minutes) {
        return ResponseEntity.ok(metricsService.getRecentMetrics(machineId, metricType, minutes));
    }
}
