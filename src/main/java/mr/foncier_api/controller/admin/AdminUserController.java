package mr.foncier_api.controller.admin;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mr.foncier_api.dto.admin.AdminUpdateUserRequestDto;
import mr.foncier_api.dto.admin.AssignRoleRequestDto;
import mr.foncier_api.dto.admin.CreateTestUserRequestDto;
import mr.foncier_api.dto.common.PageResponse;
import mr.foncier_api.dto.user.UserDto;
import mr.foncier_api.service.admin.AdminUserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

/**
 * Contrôleur Admin — Gestion des utilisateurs, assignation de rôle et utilisateurs fictifs (§A & §9).
 */
@RestController
@RequestMapping({"/admin/users", "/v1/admin/users"})
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    @GetMapping
    public ResponseEntity<PageResponse<UserDto>> listUsers(
            @RequestParam(name = "role", required = false) String role,
            @RequestParam(name = "kyc", required = false) String kyc,
            @RequestParam(name = "plan", required = false) String plan,
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "per_page", defaultValue = "20") int perPage
    ) {
        return ResponseEntity.ok(adminUserService.listUsers(role, kyc, plan, q, page, perPage));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUserDetail(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(adminUserService.getUserDetail(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDto> updateUser(
            Authentication authentication,
            @PathVariable("id") UUID id,
            @Valid @RequestBody AdminUpdateUserRequestDto dto
    ) {
        return ResponseEntity.ok(adminUserService.updateUser(
                extractUserId(authentication),
                extractRole(authentication),
                id,
                dto
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deactivateUser(
            Authentication authentication,
            @PathVariable("id") UUID id
    ) {
        adminUserService.deactivateUser(extractUserId(authentication), extractRole(authentication), id);
        return ResponseEntity.ok(Map.of("message", "Utilisateur désactivé"));
    }

    @PutMapping("/{id}/role")
    public ResponseEntity<UserDto> assignRole(
            Authentication authentication,
            @PathVariable("id") UUID id,
            @Valid @RequestBody AssignRoleRequestDto dto
    ) {
        return ResponseEntity.ok(adminUserService.assignRole(
                extractUserId(authentication),
                extractRole(authentication),
                id,
                dto
        ));
    }

    @PostMapping("/test")
    public ResponseEntity<UserDto> createTestUser(
            Authentication authentication,
            @Valid @RequestBody CreateTestUserRequestDto dto
    ) {
        UserDto created = adminUserService.createTestUser(
                extractUserId(authentication),
                extractRole(authentication),
                dto
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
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
