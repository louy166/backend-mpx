package mr.foncier_api.dto.admin;

import com.fasterxml.jackson.annotation.JsonProperty;
import mr.foncier_api.entity.PropertyType;

import java.util.UUID;

public record PropertyTypeDto(
        @JsonProperty("id") UUID id,
        @JsonProperty("code") String code,
        @JsonProperty("nom_fr") String nomFr,
        @JsonProperty("nom_ar") String nomAr,
        @JsonProperty("icone") String icone,
        @JsonProperty("actif") boolean actif
) {
    public static PropertyTypeDto fromEntity(PropertyType entity) {
        return new PropertyTypeDto(
                entity.getId(),
                entity.getCode(),
                entity.getNomFr(),
                entity.getNomAr(),
                entity.getIcone(),
                entity.isActif()
        );
    }
}
