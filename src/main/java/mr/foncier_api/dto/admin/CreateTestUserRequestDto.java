package mr.foncier_api.dto.admin;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateTestUserRequestDto(
        @NotBlank(message = "Le champ nom est requis")
        @JsonProperty("nom")
        String nom,

        @NotBlank(message = "Le champ prenom est requis")
        @JsonProperty("prenom")
        String prenom,

        @NotBlank(message = "Le champ telephone est requis")
        @Pattern(regexp = "^\\+222\\d{8}$", message = "Format invalide, attendu: +222XXXXXXXX")
        @JsonProperty("telephone")
        String telephone,

        @Email(message = "Format d'adresse email invalide")
        @JsonProperty("email")
        String email,

        @JsonProperty("role")
        String role,

        @JsonProperty("kyc_verifie")
        Boolean kycVerifie
) {
}
