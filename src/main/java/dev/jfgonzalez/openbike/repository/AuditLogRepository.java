package dev.jfgonzalez.openbike.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.jfgonzalez.openbike.model.AuditLog;

public interface AuditLogRepository extends JpaRepository<AuditLog,Long> {
    List<AuditLog> findAllByOrderByFechaHoraDesc();
}
