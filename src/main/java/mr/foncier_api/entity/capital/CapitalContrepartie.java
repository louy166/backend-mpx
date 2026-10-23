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

import java.time.Instant;

/**
 * EX-351 (MUST) : Toute approche de contrepartie est nominative, datée et journalisée.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(
    name = "capital_contrepartie",
    schema = "capital",
    indexes = {
        @Index(name = "idx_capital_contrepartie_mandat", columnList = "mandat_id, statut_approche")
    }
)
public class CapitalContrepartie extends BaseEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mandat_id", nullable = false)
    private CapitalMandat mandat;

    @NotBlank
    @Column(name = "entite_nom", nullable = false, length = 200)
    private String entiteNom;

    @NotBlank
    @Column(name = "contact_nom", nullable = false, length = 150)
    private String contactNom;

    @NotBlank
    @Column(name = "canal_approche", nullable = false, length = 50)
    private String canalApproche;

    @NotBlank
    @Builder.Default
    @Column(name = "statut_approche", nullable = false, length = 40)
    private String statutApproche = "contacte";

    @NotNull
    @Builder.Default
    @Column(name = "date_contact", nullable = false)
    private Instant dateContact = Instant.now();
}
