package mr.foncier_api.dto.admin;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Size;

public record UpdateAgentRequestDto(
        @Size(max = 150)
        @JsonProperty("zone")
        String zone,

        @JsonProperty("type")
        String type,

        @JsonProperty("est_actif")
        Boolean estActif
) {
}
