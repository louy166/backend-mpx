package mr.foncier_api.vip.entity;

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
import mr.foncier_api.common.entity.BaseEntity;

import java.time.Instant;
import java.util.UUID;

/**
 * EX-192 & EX-291 (MUST) : Toute habilitation VIP est nominative, soumise à accord de confidentialité,
 * limitée dans le temps et révocable immédiatement.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(
    name = "vip_habilitation",
    schema = "vip",
    indexes = {
        @Index(name = "idx_vip_hab_actif_acquereur", columnList = "actif_id, acquereur_vip_id", unique = true)
    }
)
public class VipHabilitation extends BaseEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "actif_id", nullable = false)
    private VipActif actif;

    @NotNull
    @Column(name = "acquereur_vip_id", nullable = false)
    private UUID acquereurVipId;

    @Builder.Default
    @Column(name = "nda_signe", nullable = false)
    private boolean ndaSigne = false;

    @Column(name = "nda_empreinte_sha256", length = 64)
    private String ndaEmpreinteSha256;

    @Column(name = "nda_signe_le")
    private Instant ndaSigneLe;

    @Builder.Default
    @Column(name = "autorise_telechargement", nullable = false)
    private boolean autoriseTelechargement = false;

    @NotNull
    @Column(name = "accorde_par", nullable = false)
    private UUID accordePar;

    @NotNull
    @Column(name = "expire_le", nullable = false)
    private Instant expireLe;

    @Column(name = "revoque_le")
    private Instant revoqueLe;

    @Column(name = "motif_revocation", length = 255)
    private String motifRevocation;

    @NotBlank
    @Builder.Default
    @Column(name = "statut", nullable = false, length = 20)
    private String statut = "active";
}
