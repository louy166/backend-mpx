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
import org.hibernate.annotations.Immutable;

import java.time.Instant;
import java.util.UUID;

/**
 * EX-193 & EX-292 (MUST) : Journal nominatif des consultations de la salle de données VIP, non modifiable.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Immutable
@Entity
@Table(
    name = "vip_journal_acces",
    schema = "vip",
    indexes = {
        @Index(name = "idx_vip_journal_actif_horodatage", columnList = "actif_id, horodatage")
    }
)
public class VipJournalAcces extends BaseEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "actif_id", nullable = false, updatable = false)
    private VipActif actif;

    @NotNull
    @Column(name = "acquereur_id", nullable = false, updatable = false)
    private UUID acquereurId;

    @Column(name = "document_id", updatable = false)
    private UUID documentId;

    @NotBlank
    @Column(name = "action", nullable = false, updatable = false, length = 40)
    private String action;

    @NotBlank
    @Column(name = "adresse_ip", nullable = false, updatable = false, length = 45)
    private String adresseIp;

    @NotBlank
    @Column(name = "empreinte_appareil", nullable = false, updatable = false, length = 255)
    private String empreinteAppareil;

    @NotNull
    @Builder.Default
    @Column(name = "horodatage", nullable = false, updatable = false)
    private Instant horodatage = Instant.now();
}
