package mr.foncier_api.dto.admin;

import com.fasterxml.jackson.annotation.JsonProperty;
import mr.foncier_api.entity.Role;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RoleDto(
        @JsonProperty("id") UUID id,
        @JsonProperty("nom") String nom,
        @JsonProperty("description") String description,
        @JsonProperty("permissions") List<String> permissions,
        @JsonProperty("est_systeme") boolean estSysteme,
        @JsonProperty("date_creation") Instant dateCreation
) {
    public static RoleDto fromEntity(Role role) {
        return new RoleDto(
                role.getId(),
                role.getNom(),
                role.getDescription(),
                role.getPermissions() != null ? role.getPermissions() : List.of(),
                role.isEstSysteme(),
                role.getCreeLe()
        );
    }
}
