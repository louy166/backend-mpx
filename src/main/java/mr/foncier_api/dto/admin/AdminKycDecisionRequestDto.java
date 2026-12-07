package mr.foncier_api.dto.admin;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record AdminKycDecisionRequestDto(
        @NotBlank(message = "Le champ statut est requis")
        @JsonProperty("statut")
        String statut,

        @JsonProperty("motif_refus")
        String motifRefus
) {
}
