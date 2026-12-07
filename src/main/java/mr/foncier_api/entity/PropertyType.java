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
 * Référentiel dynamique des types de biens immobiliers géré en back-office (§1).
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(
    name = "type_bien",
    schema = "public",
    indexes = {
        @Index(name = "idx_type_bien_code", columnList = "code", unique = true),
        @Index(name = "idx_type_bien_actif", columnList = "actif")
    }
)
public class PropertyType extends BaseEntity {

    @NotBlank
    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @NotBlank
    @Column(name = "nom_fr", nullable = false, unique = true, length = 100)
    private String nomFr;

    @NotBlank
    @Column(name = "nom_ar", nullable = false, length = 100)
    private String nomAr;

    @Column(name = "icone", length = 100)
    private String icone;

    @Builder.Default
    @Column(name = "actif", nullable = false)
    private boolean actif = true;
}
