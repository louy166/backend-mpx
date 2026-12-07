package mr.foncier_api.dto.admin;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateAgentRequestDto(
        @NotNull(message = "Le champ user_id est requis")
        @JsonProperty("user_id")
        UUID userId,

        @NotBlank(message = "Le champ zone est requis")
        @Size(max = 150)
        @JsonProperty("zone")
        String zone,

        @NotBlank(message = "Le champ type est requis")
        @JsonProperty("type")
        String type
) {
}
