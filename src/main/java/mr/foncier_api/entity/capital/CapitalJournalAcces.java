package mr.foncier_api.entity.capital;

import mr.foncier_api.entity.core.Mandat;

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
import mr.foncier_api.entity.base.BaseEntity;
import org.hibernate.annotations.Immutable;

import java.time.Instant;
import java.util.UUID;

/**
 * EX-364 & EX-426 (MUST) : Journal d'accès immuable aux salles de données MPX Capital.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Immutable
@Entity
@Table(
    name = "capital_journal_acces",
    schema = "capital",
    indexes = {
        @Index(name = "idx_capital_journal_mandat_horodatage", columnList = "mandat_id, horodatage")
    }
)
public class CapitalJournalAcces extends BaseEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mandat_id", nullable = false, updatable = false)
    private CapitalMandat mandat;

    @NotNull
    @Column(name = "contrepartie_id", nullable = false, updatable = false)
    private UUID contrepartieId;

    @Column(name = "document_id", updatable = false)
    private UUID documentId;

    @NotBlank
    @Column(name = "action", nullable = false, updatable = false, length = 40)
    private String action;

    @NotBlank
    @Column(name = "adresse_ip", nullable = false, updatable = false, length = 45)
    private String adresseIp;

    @NotNull
    @Builder.Default
    @Column(name = "horodatage", nullable = false, updatable = false)
    private Instant horodatage = Instant.now();
}
