package mr.foncier_api.dto.admin;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AgentStatsDto(
        @JsonProperty("missions_total") long missionsTotal,
        @JsonProperty("missions_completees") long missionsCompletees,
        @JsonProperty("mandats_actifs") long mandatsActifs,
        @JsonProperty("taux_completion") double tauxCompletion
) {
}
