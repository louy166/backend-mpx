package mr.foncier_api.vip.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import mr.foncier_api.common.entity.BaseEntity;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Manifestation d'intérêt sur un actif VIP avec capacité de financement déclarée obligatoire (M10 / B10).
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(
    name = "vip_interet",
    schema = "vip",
    indexes = {
        @Index(name = "idx_vip_interet_actif_statut", columnList = "actif_id, statut")
    }
)
public class VipInteret extends BaseEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "actif_id", nullable = false)
    private VipActif actif;

    @NotNull
    @Column(name = "acquereur_vip_id", nullable = false)
    private UUID acquereurVipId;

    @NotNull
    @DecimalMin("0.01")
    @Column(name = "capacite_financement_declaree", nullable = false, precision = 15, scale = 2)
    private BigDecimal capaciteFinancementDeclaree;

    @NotBlank
    @Column(name = "calendrier_envisage", nullable = false, length = 150)
    private String calendrierEnvisage;

    @Column(name = "commentaire", columnDefinition = "text")
    private String commentaire;

    @NotBlank
    @Builder.Default
    @Column(name = "statut", nullable = false, length = 30)
    private String statut = "manifestation_interet";
}
