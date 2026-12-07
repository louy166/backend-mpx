package mr.foncier_api.dto.admin;

import com.fasterxml.jackson.annotation.JsonProperty;
import mr.foncier_api.entity.Utilisateur;

import java.time.Instant;
import java.util.UUID;

public record AdminKycDetailDto(
        @JsonProperty("user_id") UUID userId,
        @JsonProperty("nom") String nom,
        @JsonProperty("prenom") String prenom,
        @JsonProperty("nni") String nni,
        @JsonProperty("photo_recto_url") String photoRectoUrl,
        @JsonProperty("photo_verso_url") String photoVersoUrl,
        @JsonProperty("photo_selfie_url") String photoSelfieUrl,
        @JsonProperty("statut") String statut,
        @JsonProperty("date_soumission") Instant dateSoumission,
        @JsonProperty("motif_refus") String motifRefus
) {
    public static AdminKycDetailDto fromEntity(Utilisateur u) {
        return new AdminKycDetailDto(
                u.getId(),
                u.getNom(),
                u.getPrenom(),
                u.getNni(),
                u.getKycRectoUrl(),
                u.getKycVersoUrl(),
                u.getKycSelfieUrl(),
                u.getStatutKyc() != null ? u.getStatutKyc().name() : "non_verifie",
                u.getKycSoumisLe(),
                u.getKycMotifRefus()
        );
    }
}
