package mr.foncier_api.dto.admin;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PropertyTypeRequestDto(
        @NotBlank(message = "Le champ nom_fr est requis")
        @Size(max = 100)
        @JsonProperty("nom_fr")
        String nomFr,

        @NotBlank(message = "Le champ nom_ar est requis")
        @Size(max = 100)
        @JsonProperty("nom_ar")
        String nomAr,

        @Size(max = 100)
        @JsonProperty("icone")
        String icone,

        @JsonProperty("actif")
        Boolean actif
) {
}
