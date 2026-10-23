package mr.foncier_api.entity.core;

import mr.foncier_api.enums.SourcePrix;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import mr.foncier_api.entity.base.BaseEntity;
import mr.foncier_api.entity.core.Quartier;
import mr.foncier_api.entity.core.Bien;
import mr.foncier_api.enums.TypeBien;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(
    name = "referentiel_prix",
    schema = "public",
    indexes = {
        @Index(name = "idx_ref_prix_quartier_type", columnList = "quartier_id, type_bien, date_observation")
    }
)
public class ReferentielPrix extends BaseEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quartier_id", nullable = false)
    private Quartier quartier;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type_bien", nullable = false, length = 30)
    private TypeBien typeBien;

    @NotNull
    @DecimalMin("0.01")
    @Column(name = "prix_m2", nullable = false, precision = 12, scale = 2)
    private BigDecimal prixM2;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false, length = 30)
    private SourcePrix source;

    @NotNull
    @Column(name = "date_observation", nullable = false)
    private LocalDate dateObservation;

    @NotNull
    @DecimalMin("0.00")
    @DecimalMax("1.00")
    @Column(name = "poids_fiabilite", nullable = false, precision = 3, scale = 2)
    private BigDecimal poidsFiabilite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bien_id")
    private Bien bien;
}
