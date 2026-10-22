package mr.foncier_api.capital.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import mr.foncier_api.common.entity.AuditableEntity;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Filtre d'entrée MPX Capital (B11) : aucun dossier instruit sans diagnostic préalable facturé.
 * Schéma "capital" strictement étanche (EX-354, EX-360).
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(
    name = "capital_diagnostic",
    schema = "capital",
    indexes = {
        @Index(name = "idx_capital_diag_reference", columnList = "reference", unique = true)
    }
)
public class CapitalDiagnostic extends AuditableEntity {

    @NotBlank
    @Column(name = "reference", nullable = false, unique = true, length = 30)
    private String reference;

    @NotBlank
    @Column(name = "raison_sociale", nullable = false, length = 255)
    private String raisonSociale;

    @NotBlank
    @Column(name = "secteur", nullable = false, length = 100)
    private String secteur;

    @NotNull
    @DecimalMin("0.01")
    @Column(name = "montant_envisage", nullable = false, precision = 15, scale = 2)
    private BigDecimal montantEnvisage;

    @NotNull
    @DecimalMin("0.00")
    @Column(name = "forfait_diagnostic", nullable = false, precision = 12, scale = 2)
    private BigDecimal forfaitDiagnostic;

    @Builder.Default
    @Column(name = "forfait_regle", nullable = false)
    private boolean forfaitRegle = false;

    @NotBlank
    @Builder.Default
    @Column(name = "statut", nullable = false, length = 30)
    private String statut = "en_attente_paiement";

    @NotNull
    @Column(name = "charge_affaires_id", nullable = false)
    private UUID chargeAffairesId;
}
