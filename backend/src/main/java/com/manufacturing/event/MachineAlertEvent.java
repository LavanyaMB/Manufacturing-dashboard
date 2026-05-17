package com.manufacturing.event;

import com.manufacturing.enums.AlertSeverity;
import com.manufacturing.enums.MetricType;
import com.fasterxml.jackson.annotation.JsonProperty;


import lombok.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @NoArgsConstructor @AllArgsConstructor @Getter
@Setter
@Builder
public class MachineAlertEvent implements Serializable {
    private UUID alertId;
    private UUID machineId;
    @JsonProperty("machine_code")
    private String machineCode;
    private String machineName;
    private MetricType metricType;
    private Double actualValue;
    private Double thresholdValue;
    private AlertSeverity severity;
    private String message;
    private String supervisorEmail;

    private LocalDateTime timestamp;

    private LocalDateTime occurredAt;
    private Double value;
}
