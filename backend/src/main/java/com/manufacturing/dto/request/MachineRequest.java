package com.manufacturing.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class MachineRequest {
    @NotBlank private String name;
    @NotBlank private String code;
    @NotBlank private String type;
    private String location;
}
