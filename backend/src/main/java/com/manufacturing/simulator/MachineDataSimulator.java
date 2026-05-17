package com.manufacturing.simulator;

import com.manufacturing.entity.Machine;
import com.manufacturing.entity.MetricReading;
import com.manufacturing.enums.MetricType;
import com.manufacturing.event.MachineMetricEvent;
import com.manufacturing.repository.MachineRepository;
import com.manufacturing.repository.MetricReadingRepository;
import com.manufacturing.service.AlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.*;

@Component @RequiredArgsConstructor @Slf4j
@ConditionalOnProperty(name = "app.simulator.enabled", havingValue = "true")
public class MachineDataSimulator {

    private final MachineRepository machineRepository;
    private final MetricReadingRepository metricReadingRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final AlertService alertService;
    private final Random random = new Random();

    private static final Map<MetricType, double[]> METRIC_RANGES = Map.of(
        MetricType.TEMPERATURE, new double[]{60.0, 120.0},
        MetricType.PRESSURE,    new double[]{1.0, 10.0},
        MetricType.RPM,         new double[]{500.0, 3000.0},
        MetricType.OEE,         new double[]{70.0, 99.0},
        MetricType.VIBRATION,   new double[]{0.1, 5.0}
    );

    private static final Map<MetricType, String> METRIC_UNITS = Map.of(
        MetricType.TEMPERATURE, "°C",
        MetricType.PRESSURE,    "bar",
        MetricType.RPM,         "rpm",
        MetricType.OEE,         "%",
        MetricType.VIBRATION,   "mm/s"
    );

    @Scheduled(fixedRateString = "${app.simulator.interval-ms:2000}")
    public void simulateMetrics() {
        List<Machine> machines = machineRepository.findByIsActiveTrue();
        if (machines.isEmpty()) return;

        for (Machine machine : machines) {
            for (MetricType metricType : MetricType.values()) {
                double value = generateValue(metricType);
                LocalDateTime now = LocalDateTime.now();

                MetricReading reading = MetricReading.builder()
                        .machine(machine)
                        .metricType(metricType)
                        .value(value)
                        .unit(METRIC_UNITS.get(metricType))
                        .recordedAt(now)
                        .build();
                metricReadingRepository.save(reading);

                MachineMetricEvent event = MachineMetricEvent.builder()
                        .machineId(machine.getId())
                        .machineCode(machine.getCode())
                        .machineName(machine.getName())
                        .metricType(metricType)
                        .value(value)
                        .unit(METRIC_UNITS.get(metricType))
                        .machineStatus(machine.getStatus())
                        .timestamp(now)
                        .build();

                messagingTemplate.convertAndSend("/topic/machines/" + machine.getId(), event);
                messagingTemplate.convertAndSend("/topic/machines", event);

                alertService.checkThreshold(machine, metricType, value);
            }
        }
        log.debug("Simulated metrics for {} machines", machines.size());
    }

    private double generateValue(MetricType metricType) {
        double[] range = METRIC_RANGES.get(metricType);
        double base = range[0] + (range[1] - range[0]) * random.nextDouble();
        // occasionally spike beyond threshold to trigger alerts
        if (random.nextDouble() < 0.05) base = range[1] * 1.15;
        return Math.round(base * 100.0) / 100.0;
    }
}
