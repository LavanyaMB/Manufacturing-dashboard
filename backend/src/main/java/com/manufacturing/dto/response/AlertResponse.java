package com.manufacturing.dto.response;
import com.manufacturing.enums.AlertSeverity;
import com.manufacturing.enums.MetricType;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;
@Data @Builder
public class AlertResponse {
    private UUID id;
    private UUID machineId;
    private String machineName;
    private String machineCode;
    private MetricType metricType;
    private Double value;
    private Double threshold;
    private AlertSeverity severity;
    private String message;
    private boolean isResolved;
    private LocalDateTime createdAt;
}
