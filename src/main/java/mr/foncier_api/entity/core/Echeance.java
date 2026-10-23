package mr.foncier_api.entity.core;

import mr.foncier_api.enums.ModePaiement;
import mr.foncier_api.enums.StatutEcheance;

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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import mr.foncier_api.entity.base.BaseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(
    name = "echeance",
    schema = "public",
    indexes = {
        @Index(name = "idx_echeance_bail_periode", columnList = "bail_id, periode", unique = true),
        @Index(name = "idx_echeance_statut_date", columnList = "statut, date_echeance")
    }
)
public class Echeance extends BaseEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bail_id", nullable = false)
    private Bail bail;

    @NotBlank
    @Pattern(regexp = "^\\d{4}-\\d{2}$")
    @Column(name = "periode", nullable = false, length = 7)
    private String periode;

    @NotNull
    @DecimalMin("0.00")
    @Column(name = "montant_du", nullable = false, precision = 12, scale = 2)
    private BigDecimal montantDu;

    @NotNull
    @Builder.Default
    @DecimalMin("0.00")
    @Column(name = "montant_encaisse", nullable = false, precision = 12, scale = 2)
    private BigDecimal montantEncaisse = BigDecimal.ZERO;

    @NotNull
    @Column(name = "date_echeance", nullable = false)
    private LocalDate dateEcheance;

    @Column(name = "date_encaissement")
    private LocalDate dateEncaissement;

    @NotNull
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private StatutEcheance statut = StatutEcheance.attendue;

    @Enumerated(EnumType.STRING)
    @Column(name = "mode_paiement", length = 20)
    private ModePaiement modePaiement;

    @Column(name = "justificatif_id")
    private UUID justificatifId;
}
