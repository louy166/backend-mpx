package mr.foncier_api.dto.admin;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record RoleRequestDto(
        @NotBlank(message = "Le champ nom est requis")
        @Size(max = 60)
        @JsonProperty("nom")
        String nom,

        @JsonProperty("description")
        String description,

        @JsonProperty("permissions")
        List<String> permissions
) {
}
