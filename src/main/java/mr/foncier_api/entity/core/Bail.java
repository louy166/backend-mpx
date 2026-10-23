package mr.foncier_api.entity.core;

import mr.foncier_api.enums.StatutBail;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import mr.foncier_api.entity.base.AuditableEntity;
import mr.foncier_api.entity.core.Bien;
import mr.foncier_api.entity.core.Utilisateur;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(
    name = "bail",
    schema = "public",
    indexes = {
        @Index(name = "idx_bail_reference", columnList = "reference", unique = true),
        @Index(name = "idx_bail_bien_statut", columnList = "bien_id, statut"),
        @Index(name = "idx_bail_proprietaire_id", columnList = "proprietaire_id"),
        @Index(name = "idx_bail_locataire_id", columnList = "locataire_id")
    }
)
public class Bail extends AuditableEntity {

    @NotBlank
    @Column(name = "reference", nullable = false, unique = true, length = 30)
    private String reference;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bien_id", nullable = false)
    private Bien bien;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "proprietaire_id", nullable = false)
    private Utilisateur proprietaire;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "locataire_id", nullable = false)
    private Utilisateur locataire;

    @NotNull
    @DecimalMin("0.00")
    @Column(name = "loyer", nullable = false, precision = 12, scale = 2)
    private BigDecimal loyer;

    @NotNull
    @Builder.Default
    @DecimalMin("0.00")
    @Column(name = "charges", nullable = false, precision = 12, scale = 2)
    private BigDecimal charges = BigDecimal.ZERO;

    @NotNull
    @Builder.Default
    @DecimalMin("0.00")
    @Column(name = "depot_garantie", nullable = false, precision = 12, scale = 2)
    private BigDecimal depotGarantie = BigDecimal.ZERO;

    @NotNull
    @Min(1)
    @Max(31)
    @Builder.Default
    @Column(name = "jour_echeance", nullable = false)
    private Integer jourEcheance = 5;

    @NotNull
    @DecimalMin("0.00")
    @Column(name = "taux_gestion", nullable = false, precision = 5, scale = 2)
    private BigDecimal tauxGestion;

    @NotNull
    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @NotNull
    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    @NotNull
    @Builder.Default
    @Min(0)
    @Column(name = "preavis_jours", nullable = false)
    private Integer preavisJours = 90;

    @NotNull
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private StatutBail statut = StatutBail.brouillon;

    @Column(name = "etat_des_lieux_entree_id")
    private UUID etatDesLieuxEntreeId;

    @Column(name = "etat_des_lieux_sortie_id")
    private UUID etatDesLieuxSortieId;
}
