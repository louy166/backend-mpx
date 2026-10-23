package mr.foncier_api.entity.capital;

import mr.foncier_api.entity.core.Mandat;
import mr.foncier_api.enums.TypeOperationCapital;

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
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import mr.foncier_api.entity.base.AuditableEntity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Mandat haut de bilan et financement bancaire dans le schéma cloisonné "capital" (EX-350 à EX-360).
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(
    name = "capital_mandat",
    schema = "capital",
    indexes = {
        @Index(name = "idx_capital_mandat_reference", columnList = "reference", unique = true),
        @Index(name = "idx_capital_mandat_charge_statut", columnList = "charge_affaires_id, statut")
    }
)
public class CapitalMandat extends AuditableEntity {

    @NotBlank
    @Column(name = "reference", nullable = false, unique = true, length = 30)
    private String reference;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "diagnostic_id", nullable = false)
    private CapitalDiagnostic diagnostic;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 40)
    private TypeOperationCapital type;

    @NotNull
    @DecimalMin("0.01")
    @Column(name = "montant_cible", nullable = false, precision = 15, scale = 2)
    private BigDecimal montantCible;

    @NotNull
    @DecimalMin("0.00")
    @Column(name = "retainer_forfait", nullable = false, precision = 12, scale = 2)
    private BigDecimal retainerForfait;

    @NotNull
    @DecimalMin("0.00")
    @Column(name = "commission_succes_pourcent", nullable = false, precision = 5, scale = 2)
    private BigDecimal commissionSuccesPourcent;

    @NotBlank
    @Builder.Default
    @Column(name = "statut", nullable = false, length = 30)
    private String statut = "preparation";

    @NotNull
    @Column(name = "charge_affaires_id", nullable = false)
    private UUID chargeAffairesId;

    /**
     * EX-355 (MUST) : Tout dossier clos sans succès enregistre son coût, pour le calcul de rentabilité de la ligne.
     */
    @Column(name = "cout_dossier_perdu", precision = 12, scale = 2)
    private BigDecimal coutDossierPerdu;

    @Column(name = "montant_decaisse_effectif", precision = 15, scale = 2)
    private BigDecimal montantDecaisseEffectif;

    @Column(name = "date_cloture")
    private Instant dateCloture;

    @PrePersist
    @PreUpdate
    private void verifierReglesCapital() {
        if (("echec".equalsIgnoreCase(statut) || "abandonne".equalsIgnoreCase(statut))
                && coutDossierPerdu == null) {
            throw new IllegalStateException("EX-355 : Tout dossier Capital clos sans succès doit enregistrer son coût.");
        }
    }
}
