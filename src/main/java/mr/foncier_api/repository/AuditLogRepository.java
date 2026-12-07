package mr.foncier_api.repository;

import mr.foncier_api.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {

    Page<AuditLog> findByActionOrderByCreeLeDesc(String action, Pageable pageable);

    Page<AuditLog> findByCibleTypeAndCibleIdOrderByCreeLeDesc(String cibleType, UUID cibleId, Pageable pageable);
}
