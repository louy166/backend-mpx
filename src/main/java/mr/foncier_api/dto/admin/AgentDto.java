package mr.foncier_api.dto.admin;

import com.fasterxml.jackson.annotation.JsonProperty;
import mr.foncier_api.entity.Agent;
import mr.foncier_api.entity.Utilisateur;

import java.time.Instant;
import java.util.UUID;

public record AgentDto(
        @JsonProperty("id") UUID id,
        @JsonProperty("user_id") UUID userId,
        @JsonProperty("nom") String nom,
        @JsonProperty("prenom") String prenom,
        @JsonProperty("telephone") String telephone,
        @JsonProperty("email") String email,
        @JsonProperty("zone") String zone,
        @JsonProperty("type") String type,
        @JsonProperty("est_actif") boolean estActif,
        @JsonProperty("date_creation") Instant dateCreation
) {
    public static AgentDto fromEntity(Agent agent) {
        Utilisateur u = agent.getUtilisateur();
        return new AgentDto(
                agent.getId(),
                u != null ? u.getId() : null,
                u != null ? u.getNom() : null,
                u != null ? u.getPrenom() : null,
                u != null ? u.getTelephone() : null,
                u != null ? u.getEmail() : null,
                agent.getZone(),
                agent.getType() != null ? agent.getType().name() : null,
                agent.isEstActif(),
                agent.getCreeLe()
        );
    }
}
