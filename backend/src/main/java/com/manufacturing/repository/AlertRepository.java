package com.manufacturing.repository;

import com.manufacturing.entity.Alert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;

public interface AlertRepository extends JpaRepository<Alert, UUID> {
    Page<Alert> findByMachineIdOrderByCreatedAtDesc(UUID machineId, Pageable pageable);
    @Query("SELECT a FROM Alert a JOIN FETCH a.machine WHERE a.isAcknowledged = false ORDER BY a.createdAt DESC")
    Page<Alert> findByIsAcknowledgedFalseOrderByCreatedAtDesc(Pageable pageable);
    long countByIsAcknowledgedFalse();
}
