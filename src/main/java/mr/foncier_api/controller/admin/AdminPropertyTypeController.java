package mr.foncier_api.controller.admin;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mr.foncier_api.dto.admin.PropertyTypeDto;
import mr.foncier_api.dto.admin.PropertyTypeRequestDto;
import mr.foncier_api.service.PropertyTypeService;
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
 * Contrôleur Admin — CRUD des types de biens (§1).
 */
@RestController
@RequestMapping({"/admin/property-types", "/v1/admin/property-types"})
@RequiredArgsConstructor
public class AdminPropertyTypeController {

    private final PropertyTypeService propertyTypeService;

    @GetMapping
    public ResponseEntity<List<PropertyTypeDto>> listPropertyTypes() {
        return ResponseEntity.ok(propertyTypeService.listAllTypes());
    }

    @PostMapping
    public ResponseEntity<PropertyTypeDto> createPropertyType(
            Authentication authentication,
            @Valid @RequestBody PropertyTypeRequestDto dto
    ) {
        PropertyTypeDto created = propertyTypeService.createType(
                extractUserId(authentication),
                extractRole(authentication),
                dto
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PropertyTypeDto> updatePropertyType(
            Authentication authentication,
            @PathVariable("id") UUID id,
            @Valid @RequestBody PropertyTypeRequestDto dto
    ) {
        return ResponseEntity.ok(propertyTypeService.updateType(
                extractUserId(authentication),
                extractRole(authentication),
                id,
                dto
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deletePropertyType(
            Authentication authentication,
            @PathVariable("id") UUID id
    ) {
        propertyTypeService.deleteType(extractUserId(authentication), extractRole(authentication), id);
        return ResponseEntity.ok(Map.of("message", "Type de bien supprimé"));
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
