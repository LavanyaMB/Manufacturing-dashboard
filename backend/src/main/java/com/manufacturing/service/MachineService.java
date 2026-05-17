package com.manufacturing.service;

import com.manufacturing.entity.Machine;
import com.manufacturing.enums.MachineStatus;
import com.manufacturing.repository.MachineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service @RequiredArgsConstructor
public class MachineService {

    private final MachineRepository machineRepository;

    @Cacheable(value = "machines")
    public List<Machine> getAllActiveMachines() {
        return machineRepository.findByIsActiveTrue();
    }

    public Machine getMachineById(UUID id) {
        return machineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Machine not found: " + id));
    }

    @Transactional
    @CacheEvict(value = "machines", allEntries = true)
    public Machine createMachine(Machine machine) {
        return machineRepository.save(machine);
    }

    @Transactional
    @CacheEvict(value = "machines", allEntries = true)
    public Machine updateMachineStatus(UUID id, MachineStatus status) {
        Machine machine = getMachineById(id);
        machine.setStatus(status);
        return machineRepository.save(machine);
    }
}
