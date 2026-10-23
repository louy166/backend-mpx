package mr.foncier_api.entity.core;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import mr.foncier_api.entity.base.BaseEntity;
import org.locationtech.jts.geom.Polygon;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(name = "referentiel_quartier", schema = "public")
public class Quartier extends BaseEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "commune_id", nullable = false)
    private Commune commune;

    @NotBlank
    @Column(name = "code", nullable = false, unique = true, length = 30)
    private String code;

    @NotBlank
    @Column(name = "nom_fr", nullable = false, length = 120)
    private String nomFr;

    @NotBlank
    @Column(name = "nom_ar", nullable = false, length = 120)
    private String nomAr;

    @Column(name = "polygone", columnDefinition = "geography(Polygon,4326)")
    private Polygon polygone;
}
