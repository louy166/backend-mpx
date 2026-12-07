package mr.foncier_api.dto.admin;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AssignRoleRequestDto(
        @NotNull(message = "Le champ role_id est requis")
        @JsonProperty("role_id")
        UUID roleId
) {
}
