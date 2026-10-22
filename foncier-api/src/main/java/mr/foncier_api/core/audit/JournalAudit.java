package mr.foncier_api.core.audit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import mr.foncier_api.common.entity.BaseEntity;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * EX-260 & EX-416 (MUST) : Les journaux d'audit sont non modifiables et conservés au minimum 3 ans.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Immutable
@Entity
@Table(
    name = "journal_audit",
    schema = "public",
    indexes = {
        @Index(name = "idx_journal_audit_recherche", columnList = "utilisateur_id, ressource, horodatage"),
        @Index(name = "idx_journal_audit_action", columnList = "action, horodatage")
    }
)
public class JournalAudit extends BaseEntity {

    @Column(name = "utilisateur_id", updatable = false)
    private UUID utilisateurId;

    @NotBlank
    @Column(name = "adresse_ip", nullable = false, updatable = false, length = 45)
    private String adresseIp;

    @NotBlank
    @Column(name = "action", nullable = false, updatable = false, length = 100)
    private String action;

    @NotBlank
    @Column(name = "ressource", nullable = false, updatable = false, length = 100)
    private String ressource;

    @Column(name = "ressource_id", updatable = false, length = 100)
    private String ressourceId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "donnees_avant", updatable = false, columnDefinition = "jsonb")
    private Map<String, Object> donneesAvant;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "donnees_apres", updatable = false, columnDefinition = "jsonb")
    private Map<String, Object> donneesApres;

    @NotNull
    @Builder.Default
    @Column(name = "horodatage", nullable = false, updatable = false)
    private Instant horodatage = Instant.now();
}
