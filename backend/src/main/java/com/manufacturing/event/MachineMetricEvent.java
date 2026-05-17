package com.manufacturing.event;

import com.manufacturing.enums.MetricType;
import com.manufacturing.enums.MachineStatus;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class MachineMetricEvent {
    private UUID machineId;
    private String machineCode;
    private String machineName;
    private MetricType metricType;
    private Double value;
    private String unit;
    private MachineStatus machineStatus;
    private LocalDateTime timestamp;
}
