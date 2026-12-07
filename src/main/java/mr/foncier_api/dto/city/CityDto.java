package mr.foncier_api.dto.city;

import com.fasterxml.jackson.annotation.JsonProperty;
import mr.foncier_api.entity.Ville;

import java.util.UUID;

public record CityDto(
        @JsonProperty("id") UUID id,
        @JsonProperty("nom_fr") String nomFr,
        @JsonProperty("nom_ar") String nomAr,
        @JsonProperty("actif") boolean actif
) {
    public static CityDto fromEntity(Ville ville) {
        return new CityDto(
                ville.getId(),
                ville.getNomFr(),
                ville.getNomAr(),
                ville.isActif()
        );
    }
}
