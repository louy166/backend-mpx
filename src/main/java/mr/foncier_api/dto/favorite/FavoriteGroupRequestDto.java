package mr.foncier_api.dto.favorite;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FavoriteGroupRequestDto(
        @NotBlank(message = "Le nom du groupe est requis")
        @Size(max = 120, message = "Le nom du groupe ne doit pas dépasser 120 caractères")
        @JsonProperty("nom")
        String nom
) {
}
