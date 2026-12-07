package mr.foncier_api.controller.admin;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mr.foncier_api.dto.admin.RoleDto;
import mr.foncier_api.dto.admin.RoleRequestDto;
import mr.foncier_api.service.admin.AdminRoleService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Contrôleur Admin — CRUD des rôles et profils métier (§9).
 */
@RestController
@RequestMapping({"/admin/roles", "/v1/admin/roles"})
@RequiredArgsConstructor
public class AdminRoleController {

    private final AdminRoleService adminRoleService;

    @GetMapping
    public ResponseEntity<List<RoleDto>> listRoles() {
        return ResponseEntity.ok(adminRoleService.listRoles());
    }

    @PostMapping
    public ResponseEntity<RoleDto> createRole(
            Authentication authentication,
            @Valid @RequestBody RoleRequestDto dto
    ) {
        RoleDto created = adminRoleService.createRole(
                extractUserId(authentication),
                extractRole(authentication),
                dto
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RoleDto> updateRole(
            Authentication authentication,
            @PathVariable("id") UUID id,
            @Valid @RequestBody RoleRequestDto dto
    ) {
        return ResponseEntity.ok(adminRoleService.updateRole(
                extractUserId(authentication),
                extractRole(authentication),
                id,
                dto
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteRole(
            Authentication authentication,
            @PathVariable("id") UUID id
    ) {
        adminRoleService.deleteRole(extractUserId(authentication), extractRole(authentication), id);
        return ResponseEntity.ok(Map.of("message", "Rôle supprimé"));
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
