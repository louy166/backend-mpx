package mr.foncier_api.entity.core;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import mr.foncier_api.entity.base.BaseEntity;
import mr.foncier_api.entity.core.Utilisateur;

import java.time.Instant;

/**
 * Exigence EX-212 (MUST) : Toute interaction — appel, message, visite, offre — est horodatée et rattachée au lead.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(
    name = "lead_interaction",
    schema = "public",
    indexes = {
        @Index(name = "idx_lead_interaction_lead_id", columnList = "lead_id, horodatage")
    }
)
public class LeadInteraction extends BaseEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lead_id", nullable = false)
    private Lead lead;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "auteur_id", nullable = false)
    private Utilisateur auteur;

    @NotBlank
    @Column(name = "type", nullable = false, length = 30)
    private String type;

    @NotBlank
    @Column(name = "compte_rendu", nullable = false, columnDefinition = "text")
    private String compteRendu;

    @NotNull
    @Builder.Default
    @Column(name = "horodatage", nullable = false, updatable = false)
    private Instant horodatage = Instant.now();
}
