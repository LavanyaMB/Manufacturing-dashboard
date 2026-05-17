package com.manufacturing.controller;

import com.manufacturing.entity.Machine;
import com.manufacturing.enums.MachineStatus;
import com.manufacturing.service.MachineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/machines")
@RequiredArgsConstructor
@Tag(name = "Machines")
@SecurityRequirement(name = "bearerAuth")
public class MachineController {

    private final MachineService machineService;

    @Operation(summary = "Get all active machines")
    @GetMapping
    public ResponseEntity<List<Machine>> getAllMachines() {
        return ResponseEntity.ok(machineService.getAllActiveMachines());
    }

    @Operation(summary = "Get machine by ID")
    @GetMapping("/{id}")
    public ResponseEntity<Machine> getMachine(@PathVariable UUID id) {
        return ResponseEntity.ok(machineService.getMachineById(id));
    }

    @Operation(summary = "Update machine status")
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERVISOR')")
    public ResponseEntity<Machine> updateStatus(@PathVariable UUID id, @RequestParam MachineStatus status) {
        return ResponseEntity.ok(machineService.updateMachineStatus(id, status));
    }
}
