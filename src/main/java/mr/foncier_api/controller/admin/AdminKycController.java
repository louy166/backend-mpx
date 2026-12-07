package mr.foncier_api.controller.admin;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mr.foncier_api.dto.admin.AdminKycDecisionRequestDto;
import mr.foncier_api.dto.admin.AdminKycDetailDto;
import mr.foncier_api.dto.common.PageResponse;
import mr.foncier_api.service.admin.AdminKycService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Contrôleur Admin — Modération des dossiers KYC (§6).
 */
@RestController
@RequestMapping({"/admin/kyc", "/v1/admin/kyc"})
@RequiredArgsConstructor
public class AdminKycController {

    private final AdminKycService adminKycService;

    @GetMapping
    public ResponseEntity<PageResponse<AdminKycDetailDto>> listKyc(
            @RequestParam(name = "statut", required = false) String statut,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "per_page", defaultValue = "20") int perPage
    ) {
        return ResponseEntity.ok(adminKycService.listKycSubmissions(statut, page, perPage));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<AdminKycDetailDto> getKycDetail(@PathVariable("userId") UUID userId) {
        return ResponseEntity.ok(adminKycService.getKycDetail(userId));
    }

    @PatchMapping("/{userId}")
    public ResponseEntity<AdminKycDetailDto> reviewKyc(
            Authentication authentication,
            @PathVariable("userId") UUID userId,
            @Valid @RequestBody AdminKycDecisionRequestDto dto
    ) {
        return ResponseEntity.ok(adminKycService.reviewKyc(
                extractUserId(authentication),
                extractRole(authentication),
                userId,
                dto
        ));
    }

    private UUID extractUserId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof UUID uuid) {
            return uuid;
        }
        return null;
    }

    private String extractRole(Authentication authentication) {
        if (authentication == null || authentication.getAuthorities() == null) {
            return null;
        }
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            String auth = authority.getAuthority();
            if (auth != null && auth.startsWith("ROLE_")) {
                return auth.substring(5).toLowerCase();
            }
        }
        return null;
    }
}
