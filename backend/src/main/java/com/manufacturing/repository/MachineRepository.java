package com.manufacturing.repository;

import com.manufacturing.entity.Machine;
import com.manufacturing.enums.MachineStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MachineRepository extends JpaRepository<Machine, UUID> {
    List<Machine> findByIsActiveTrue();
    List<Machine> findByStatus(MachineStatus status);
    Optional<Machine> findByCode(String code);
}
