package com.manufacturing.controller;

import com.manufacturing.entity.Alert;
import com.manufacturing.service.AlertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import com.manufacturing.entity.User;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
@Tag(name = "Alerts")
@SecurityRequirement(name = "bearerAuth")
public class AlertController {

    private final AlertService alertService;

    @Operation(summary = "Get unacknowledged alerts")
    @GetMapping
    public ResponseEntity<Page<Alert>> getUnacknowledged(Pageable pageable) {
        return ResponseEntity.ok(alertService.getUnacknowledgedAlerts(pageable));
    }

    @Operation(summary = "Count unacknowledged alerts")
    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> countUnacknowledged() {
        return ResponseEntity.ok(Map.of("count", alertService.countUnacknowledgedAlerts()));
    }

    @Operation(summary = "Acknowledge an alert")
    @PatchMapping("/{id}/acknowledge")
    public ResponseEntity<Alert> acknowledge(@PathVariable UUID id,
                                              @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(alertService.acknowledgeAlert(id, user.getId()));
    }
}
