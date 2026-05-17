package com.manufacturing.dto.request;

import com.manufacturing.enums.AlertSeverity;
import com.manufacturing.enums.MetricType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ThresholdRequest {
    @NotNull private MetricType metricType;
    private Double minValue;
    private Double maxValue;
    @NotNull private AlertSeverity severity;
}
