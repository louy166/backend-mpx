package mr.foncier_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import mr.foncier_api.entity.base.AuditableEntity;
import mr.foncier_api.enums.TypeAgent;

/**
 * Profil Agent de terrain ou Négociateur géré exclusivement dans le back-office admin (§8).
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(
    name = "agent",
    schema = "public",
    indexes = {
        @Index(name = "idx_agent_utilisateur_id", columnList = "utilisateur_id", unique = true),
        @Index(name = "idx_agent_type_zone", columnList = "type, zone")
    }
)
public class Agent extends AuditableEntity {

    @NotNull
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false, unique = true)
    private Utilisateur utilisateur;

    @NotBlank
    @Column(name = "zone", nullable = false, length = 150)
    private String zone;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 30)
    private TypeAgent type;

    @Builder.Default
    @Column(name = "est_actif", nullable = false)
    private boolean estActif = true;
}
