package mr.foncier_api.core.subscription;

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
import mr.foncier_api.core.user.Utilisateur;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * EX-185 : Un droit acquis à l'acte est permanent et survit à l'expiration de tout abonnement.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(
    name = "achat_acte",
    schema = "public",
    indexes = {
        @Index(name = "idx_achat_acte_utilisateur_ressource", columnList = "utilisateur_id, type_acte, ressource_id")
    }
)
public class AchatActe extends BaseEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    @NotBlank
    @Column(name = "type_acte", nullable = false, length = 40)
    private String typeActe;

    @Column(name = "ressource_id")
    private UUID ressourceId;

    @NotNull
    @DecimalMin("0.00")
    @Column(name = "montant", nullable = false, precision = 12, scale = 2)
    private BigDecimal montant;

    @NotNull
    @Builder.Default
    @Column(name = "paye_le", nullable = false)
    private Instant payeLe = Instant.now();
}
