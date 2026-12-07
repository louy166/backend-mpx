package mr.foncier_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import mr.foncier_api.entity.base.BaseEntity;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Journal d'audit des actions sensibles (KYC, rôles, suppressions/désactivations).
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(
    name = "audit_log",
    schema = "public",
    indexes = {
        @Index(name = "idx_audit_log_acteur", columnList = "acteur_id"),
        @Index(name = "idx_audit_log_action", columnList = "action"),
        @Index(name = "idx_audit_log_cible", columnList = "cible_type, cible_id")
    }
)
public class AuditLog extends BaseEntity {

    @Column(name = "acteur_id")
    private UUID acteurId;

    @Column(name = "acteur_role", length = 50)
    private String acteurRole;

    @NotBlank
    @Column(name = "action", nullable = false, length = 80)
    private String action;

    @Column(name = "cible_type", length = 60)
    private String cibleType;

    @Column(name = "cible_id")
    private UUID cibleId;

    @Builder.Default
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "details", columnDefinition = "jsonb")
    private Map<String, Object> details = new HashMap<>();

    @Column(name = "ip_adresse", length = 64)
    private String ipAdresse;
}
