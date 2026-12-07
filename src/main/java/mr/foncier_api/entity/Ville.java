package mr.foncier_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import mr.foncier_api.entity.base.BaseEntity;

/**
 * Référentiel des villes bilingues FR / AR (§4).
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(
    name = "ville",
    schema = "public",
    indexes = {
        @Index(name = "idx_ville_nom_fr", columnList = "nom_fr", unique = true),
        @Index(name = "idx_ville_actif", columnList = "actif")
    }
)
public class Ville extends BaseEntity {

    @NotBlank
    @Column(name = "nom_fr", nullable = false, unique = true, length = 100)
    private String nomFr;

    @NotBlank
    @Column(name = "nom_ar", nullable = false, length = 100)
    private String nomAr;

    @Builder.Default
    @Column(name = "actif", nullable = false)
    private boolean actif = true;
}
