package mr.foncier_api.dto.admin;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AdminUpdateUserRequestDto(
        @JsonProperty("role") String role,
        @JsonProperty("statut") String statut,
        @JsonProperty("plan") String plan
) {
}
