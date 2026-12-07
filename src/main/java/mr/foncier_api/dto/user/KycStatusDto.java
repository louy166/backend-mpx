package mr.foncier_api.dto.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import mr.foncier_api.entity.Utilisateur;

import java.time.Instant;

/**
 * Statut KYC détaillé retourné par GET /v1/users/me/kyc-status (§6).
 */
public record KycStatusDto(
        @JsonProperty("statut") String statut,
        @JsonProperty("date_soumission") Instant dateSoumission,
        @JsonProperty("motif_refus") String motifRefus
) {
    public static KycStatusDto fromEntity(Utilisateur user) {
        return new KycStatusDto(
                user.getStatutKyc() != null ? user.getStatutKyc().name() : "non_verifie",
                user.getKycSoumisLe(),
                user.getKycMotifRefus()
        );
    }
}
