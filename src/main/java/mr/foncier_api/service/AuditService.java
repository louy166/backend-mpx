package mr.foncier_api.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mr.foncier_api.entity.AuditLog;
import mr.foncier_api.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Service de journalisation d'audit pour les actions sensibles du back-office (KYC, rôles, suppressions/désactivations).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    @Transactional(propagation = Propagation.REQUIRED)
    public void record(
            UUID acteurId,
            String acteurRole,
            String action,
            String cibleType,
            UUID cibleId,
            Map<String, Object> details
    ) {
        record(acteurId, acteurRole, action, cibleType, cibleId, details, null);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void record(
            UUID acteurId,
            String acteurRole,
            String action,
            String cibleType,
            UUID cibleId,
            Map<String, Object> details,
            String ipAdresse
    ) {
        AuditLog entry = AuditLog.builder()
                .acteurId(acteurId)
                .acteurRole(acteurRole)
                .action(action)
                .cibleType(cibleType)
                .cibleId(cibleId)
                .details(details != null ? new HashMap<>(details) : new HashMap<>())
                .ipAdresse(ipAdresse)
                .build();
        auditLogRepository.save(entry);
        log.info("[AUDIT] action={} acteur={} ({}) cible={}:{}", action, acteurId, acteurRole, cibleType, cibleId);
    }
}
