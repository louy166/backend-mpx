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
import mr.foncier_api.entity.base.AuditableEntity;

/**
 * Pièce confidentielle de la salle de données MPX Capital (B11, EX-006, EX-426).
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(
    name = "capital_dataroom_doc",
    schema = "capital",
    indexes = {
        @Index(name = "idx_capital_doc_mandat", columnList = "mandat_id")
    }
)
public class CapitalDataRoomDoc extends AuditableEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mandat_id", nullable = false)
    private CapitalMandat mandat;

    @NotBlank
    @Column(name = "titre", nullable = false, length = 255)
    private String titre;

    @NotBlank
    @Column(name = "cle_stockage", nullable = false, length = 500)
    private String cleStockage;

    @NotBlank
    @Column(name = "empreinte_sha256", nullable = false, length = 64)
    private String empreinteSha256;

    @Builder.Default
    @Column(name = "telechargement_autorise", nullable = false)
    private boolean telechargementAutorise = false;
}
