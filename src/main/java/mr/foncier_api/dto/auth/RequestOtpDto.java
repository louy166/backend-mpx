package mr.foncier_api.dto.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;

public record RequestOtpDto(
        @Pattern(regexp = "^(\\+222\\d{8})?$", message = "Format invalide, attendu: +222XXXXXXXX")
        @JsonProperty("telephone")
        String telephone,

        @Email(message = "Format d'adresse email invalide")
        @JsonProperty("email")
        String email
) {
    public RequestOtpDto(String telephone) {
        this(telephone, null);
    }

    @AssertTrue(message = "Le champ telephone ou email est requis")
    public boolean isContactProvided() {
        boolean hasPhone = telephone != null && !telephone.isBlank();
        boolean hasEmail = email != null && !email.isBlank();
        return hasPhone || hasEmail;
    }
}
