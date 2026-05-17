package com.manufacturing.dto.response;
import com.manufacturing.enums.MachineStatus;
import lombok.*;
import java.util.UUID;
@Data @Builder
public class MachineResponse {
    private UUID id;
    private String name;
    private String code;
    private String type;
    private String location;
    private MachineStatus status;
    private long activeAlerts;
}
