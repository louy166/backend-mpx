package mr.foncier_api.entity.core;

import mr.foncier_api.enums.CategoriePartenaire;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import mr.foncier_api.entity.base.AuditableEntity;
import mr.foncier_api.entity.core.Utilisateur;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(
    name = "partenaire_pro",
    schema = "public",
    indexes = {
        @Index(name = "idx_partenaire_categorie_statut", columnList = "categorie, statut")
    }
)
public class PartenairePro extends AuditableEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false, unique = true)
    private Utilisateur utilisateur;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "categorie", nullable = false, length = 30)
    private CategoriePartenaire categorie;

    @Column(name = "specialite", length = 120)
    private String specialite;

    @Column(name = "zone_intervention", length = 120)
    private String zoneIntervention;

    /**
     * EX-250 / EX-282 : Un professionnel ne peut être saisi qu'après enregistrement de sa convention signée.
     */
    @NotNull
    @Column(name = "convention_id", nullable = false)
    private UUID conventionId;

    /**
     * EX-280 (MUST) : Le système empêche techniquement le calcul et la facturation d'une commission d'apport
     * pour les catégories notaire agréé et avocat.
     */
    @Builder.Default
    @Column(name = "commission_apport_autorisee", nullable = false)
    private boolean commissionApportAutorisee = false;

    @Column(name = "taux_commission_apport", precision = 5, scale = 2)
    private BigDecimal tauxCommissionApport;

    @NotBlank
    @Builder.Default
    @Column(name = "statut", nullable = false, length = 20)
    private String statut = "en_attente";

    @Column(name = "note_evaluation", precision = 3, scale = 2)
    private BigDecimal noteEvaluation;

    @PrePersist
    @PreUpdate
    private void appliquerVerrouDeontologique() {
        if (categorie == CategoriePartenaire.notaire_agree || categorie == CategoriePartenaire.avocat) {
            this.commissionApportAutorisee = false;
            this.tauxCommissionApport = BigDecimal.ZERO;
        }
    }
}
