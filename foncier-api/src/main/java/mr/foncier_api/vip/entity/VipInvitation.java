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
 * Invitation nominative à usage unique vers l'Espace VIP (expiration sous 14 jours, M10 / B10).
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(
    name = "vip_invitation",
    schema = "vip",
    indexes = {
        @Index(name = "idx_vip_invitation_token", columnList = "token_hash", unique = true)
    }
)
public class VipInvitation extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actif_id")
    private VipActif actif;

    @NotBlank
    @Column(name = "invite_nom", nullable = false, length = 150)
    private String inviteNom;

    @NotBlank
    @Column(name = "qualite_invite", nullable = false, length = 150)
    private String qualiteInvite;

    @NotBlank
    @Column(name = "motif_invitation", nullable = false, columnDefinition = "text")
    private String motifInvitation;

    @NotBlank
    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @NotNull
    @Column(name = "emise_par", nullable = false)
    private UUID emisePar;

    @NotNull
    @Column(name = "expire_le", nullable = false)
    private Instant expireLe;

    @Column(name = "utilisee_le")
    private Instant utiliseeLe;

    @NotBlank
    @Builder.Default
    @Column(name = "statut", nullable = false, length = 20)
    private String statut = "active";
}
