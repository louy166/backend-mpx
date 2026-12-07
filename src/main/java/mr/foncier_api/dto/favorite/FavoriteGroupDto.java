package mr.foncier_api.dto.favorite;

import com.fasterxml.jackson.annotation.JsonProperty;
import mr.foncier_api.entity.GroupeFavori;

import java.time.Instant;
import java.util.UUID;

public record FavoriteGroupDto(
        @JsonProperty("id") UUID id,
        @JsonProperty("nom") String nom,
        @JsonProperty("nombre_biens") long nombreBiens,
        @JsonProperty("date_creation") Instant dateCreation
) {
    public static FavoriteGroupDto fromEntity(GroupeFavori groupe, long nombreBiens) {
        return new FavoriteGroupDto(
                groupe.getId(),
                groupe.getNom(),
                nombreBiens,
                groupe.getCreeLe()
        );
    }
}
