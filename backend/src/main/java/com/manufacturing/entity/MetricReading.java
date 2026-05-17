package com.manufacturing.entity;

import com.manufacturing.enums.MetricType;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity @Table(name = "metric_readings")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MetricReading {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "machine_id", nullable = false)
    private Machine machine;

    @Enumerated(EnumType.STRING)
    @Column(name = "metric_type", nullable = false)
    private MetricType metricType;

    @Column(nullable = false)
    private Double value;

    private String unit;

    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;

    @PrePersist protected void onCreate() { if (recordedAt == null) recordedAt = LocalDateTime.now(); }
}
