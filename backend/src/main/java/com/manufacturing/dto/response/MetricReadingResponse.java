package com.manufacturing.dto.response;
import com.manufacturing.enums.MetricType;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;
@Data @Builder
public class MetricReadingResponse {
    private UUID machineId;
    private String machineCode;
    private String machineName;
    private MetricType metricType;
    private Double value;
    private String unit;
    private LocalDateTime recordedAt;
}
