package mr.foncier_api.vip.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import mr.foncier_api.common.entity.BaseEntity;
import org.hibernate.annotations.Immutable;

import java.time.Instant;
import java.util.UUID;

/**
 * EX-192 (MUST) : Accord de confidentialité signé électroniquement et archivé avant toute consultation VIP.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Immutable
@Entity
@Table(
    name = "vip_nda",
    schema = "vip",
    indexes = {
        @Index(name = "idx_vip_nda_acquereur", columnList = "acquereur_vip_id, signe_le")
    }
)
public class VipNda extends BaseEntity {

    @NotNull
    @Column(name = "acquereur_vip_id", nullable = false, updatable = false)
    private UUID acquereurVipId;

    @NotBlank
    @Column(name = "empreinte_document_sha256", nullable = false, updatable = false, length = 64)
    private String empreinteDocumentSha256;

    @NotBlank
    @Column(name = "adresse_ip", nullable = false, updatable = false, length = 45)
    private String adresseIp;

    @NotBlank
    @Column(name = "empreinte_appareil", nullable = false, updatable = false, length = 255)
    private String empreinteAppareil;

    @NotNull
    @Builder.Default
    @Column(name = "signe_le", nullable = false, updatable = false)
    private Instant signeLe = Instant.now();
}
