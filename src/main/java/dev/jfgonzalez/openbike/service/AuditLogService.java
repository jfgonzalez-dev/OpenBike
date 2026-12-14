package dev.jfgonzalez.openbike.service;

import java.util.List;

import org.springframework.stereotype.Service;

import dev.jfgonzalez.openbike.model.AccionEnum;
import dev.jfgonzalez.openbike.model.AuditLog;
import dev.jfgonzalez.openbike.model.Usuario;
import dev.jfgonzalez.openbike.repository.AuditLogRepository;

@Service
public class AuditLogService {
    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(Usuario usuario, AccionEnum accion, String detalles) {
        AuditLog auditLog = new AuditLog();
        auditLog.setUsuario(usuario);
        auditLog.setAccion(accion);
        auditLog.setDetalles(detalles);
        auditLogRepository.save(auditLog);
    }

    public List<AuditLog> getLogs() {
        return auditLogRepository.findAllByOrderByFechaHoraDesc();
    }
}
