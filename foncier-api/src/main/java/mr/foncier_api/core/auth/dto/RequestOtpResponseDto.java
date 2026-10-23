package mr.foncier_api.core.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RequestOtpResponseDto(
        @JsonProperty("message") String message,
        @JsonProperty("expires_in") int expiresIn
) {
}
