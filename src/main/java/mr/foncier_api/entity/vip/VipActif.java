package mr.foncier_api.entity.vip;

import mr.foncier_api.enums.CategorieActifVip;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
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
import java.util.UUID;

/**
 * EX-019 / EX-360 (MUST) : Réside dans le schéma distinct "vip".
 * Aucune clé étrangère ne relie cette table au périmètre immobilier public.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(
    name = "vip_actif",
    schema = "vip",
    indexes = {
        @Index(name = "idx_vip_actif_reference", columnList = "reference", unique = true),
        @Index(name = "idx_vip_actif_statut_categorie", columnList = "statut, categorie")
    }
)
public class VipActif extends AuditableEntity {

    @NotBlank
    @Column(name = "reference", nullable = false, unique = true, length = 30)
    private String reference;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "categorie", nullable = false, length = 30)
    private CategorieActifVip categorie;

    @NotBlank
    @Column(name = "libelle_anonymise", nullable = false, length = 255)
    private String libelleAnonymise;

    @NotBlank
    @Column(name = "description_confidentielle", nullable = false, columnDefinition = "text")
    private String descriptionConfidentielle;

    /**
     * Seuil VIP : 60 000 000 MRU par défaut.
     */
    @NotNull
    @DecimalMin("0.01")
    @Column(name = "valeur_estimee", nullable = false, precision = 15, scale = 2)
    private BigDecimal valeurEstimee;

    @NotNull
    @Column(name = "responsable_id", nullable = false)
    private UUID responsableId;

    /**
     * EX-196 (MUST) : Obligatoire pour les catégories maritime, minier et agricole.
     */
    @Column(name = "avis_juridique_doc_id")
    private UUID avisJuridiqueDocId;

    @NotBlank
    @Builder.Default
    @Column(name = "statut", nullable = false, length = 30)
    private String statut = "instruction";

    /**
     * EX-293 (MUST) : La clôture d'une opération VIP exige la saisie du prix réellement conclu.
     */
    @Column(name = "prix_conclu", precision = 15, scale = 2)
    private BigDecimal prixConclu;

    @PrePersist
    @PreUpdate
    private void verifierReglesVip() {
        if ((categorie == CategorieActifVip.maritime
                || categorie == CategorieActifVip.minier
                || categorie == CategorieActifVip.agricole)
                && "actif".equalsIgnoreCase(statut)
                && avisJuridiqueDocId == null) {
            throw new IllegalStateException("EX-196 : Un actif maritime, minier ou agricole ne peut être publié sans avis juridique enregistré.");
        }
        if ("clos".equalsIgnoreCase(statut)
                && (prixConclu == null || prixConclu.compareTo(BigDecimal.ZERO) <= 0)) {
            throw new IllegalStateException("EX-293 : La clôture d'une opération VIP exige la saisie du prix réellement conclu.");
        }
    }
}
