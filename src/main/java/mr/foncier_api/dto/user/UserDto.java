package mr.foncier_api.dto.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import mr.foncier_api.entity.Utilisateur;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Objet User complet retourné par POST /auth/verify-otp et GET /users/me (Contrat API §2, §3 & Back-office §9).
 */
public record UserDto(
        @JsonProperty("id") UUID id,
        @JsonProperty("telephone") String telephone,
        @JsonProperty("nom") String nom,
        @JsonProperty("prenom") String prenom,
        @JsonProperty("email") String email,
        @JsonProperty("role") String role,
        @JsonProperty("role_id") UUID roleId,
        @JsonProperty("permissions") List<String> permissions,
        @JsonProperty("photo_url") String photoUrl,
        @JsonProperty("nni") String nni,
        @JsonProperty("kyc_verifie") boolean kycVerifie,
        @JsonProperty("statut_kyc") String statutKyc,
        @JsonProperty("est_actif") boolean estActif,
        @JsonProperty("date_inscription") Instant dateInscription,
        @JsonProperty("derniere_connexion") Instant derniereConnexion,
        @JsonProperty("plan") String plan,
        @JsonProperty("langue") String langue
) {
    public static UserDto fromEntity(Utilisateur u) {
        UUID roleId = u.getRoleRef() != null ? u.getRoleRef().getId() : null;
        List<String> permissions = (u.getRoleRef() != null && u.getRoleRef().getPermissions() != null)
                ? u.getRoleRef().getPermissions()
                : List.of();

        return new UserDto(
                u.getId(),
                u.getTelephone(),
                u.getNom(),
                u.getPrenom(),
                u.getEmail(),
                u.getRole() != null ? u.getRole() : "particulier",
                roleId,
                permissions,
                u.getPhotoUrl(),
                u.getNni(),
                u.isKycVerifie(),
                u.getStatutKyc() != null ? u.getStatutKyc().name() : "non_verifie",
                u.isEstActif(),
                u.getCreeLe(),
                u.getDernierAcces(),
                u.getPlan(),
                u.getLangue() != null ? u.getLangue().name() : "fr"
        );
    }
}
