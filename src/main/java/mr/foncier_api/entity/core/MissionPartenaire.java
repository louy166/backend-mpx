package mr.foncier_api.entity.core;

import mr.foncier_api.enums.CategoriePartenaire;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
import mr.foncier_api.entity.base.BaseEntity;
import mr.foncier_api.entity.core.Bien;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(
    name = "mission_partenaire",
    schema = "public",
    indexes = {
        @Index(name = "idx_mission_partenaire_reference", columnList = "reference", unique = true),
        @Index(name = "idx_mission_partenaire_id_statut", columnList = "partenaire_id, statut")
    }
)
public class MissionPartenaire extends BaseEntity {

    @NotBlank
    @Column(name = "reference", nullable = false, unique = true, length = 30)
    private String reference;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "partenaire_id", nullable = false)
    private PartenairePro partenaire;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bien_id", nullable = false)
    private Bien bien;

    @NotBlank
    @Column(name = "objet_mission", nullable = false, columnDefinition = "text")
    private String objetMission;

    @NotNull
    @Column(name = "date_echeance", nullable = false)
    private LocalDate dateEcheance;

    @NotBlank
    @Builder.Default
    @Column(name = "statut", nullable = false, length = 30)
    private String statut = "assignee";

    @Column(name = "livrable_document_id")
    private UUID livrableDocumentId;

    @Column(name = "honoraires_partenaire", precision = 12, scale = 2)
    private BigDecimal honorairesPartenaire;

    @Column(name = "commission_mpx", precision = 12, scale = 2)
    private BigDecimal commissionMpx;

    @PrePersist
    @PreUpdate
    private void verifierCommissionApport() {
        if (partenaire != null
                && (partenaire.getCategorie() == CategoriePartenaire.notaire_agree
                    || partenaire.getCategorie() == CategoriePartenaire.avocat)
                && commissionMpx != null
                && commissionMpx.compareTo(BigDecimal.ZERO) > 0) {
            throw new IllegalStateException("EX-280 : Interdiction absolue de commission d'apport pour un notaire agréé ou un avocat.");
        }
    }
}
