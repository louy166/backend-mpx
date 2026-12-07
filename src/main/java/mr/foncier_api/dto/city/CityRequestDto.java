package mr.foncier_api.dto.city;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CityRequestDto(
        @NotBlank(message = "Le champ nom_fr est requis")
        @Size(max = 100)
        @JsonProperty("nom_fr")
        String nomFr,

        @NotBlank(message = "Le champ nom_ar est requis")
        @Size(max = 100)
        @JsonProperty("nom_ar")
        String nomAr,

        @JsonProperty("actif")
        Boolean actif
) {
}
