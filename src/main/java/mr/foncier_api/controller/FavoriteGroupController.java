package mr.foncier_api.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mr.foncier_api.dto.favorite.FavoriteGroupDto;
import mr.foncier_api.dto.favorite.FavoriteGroupRequestDto;
import mr.foncier_api.service.FavoriteGroupService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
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
 * Contrôleur des groupes de favoris utilisateur (§2).
 */
@RestController
@RequestMapping({"/users/me/favorite-groups", "/v1/users/me/favorite-groups"})
@RequiredArgsConstructor
public class FavoriteGroupController {

    private final FavoriteGroupService favoriteGroupService;

    @GetMapping
    public ResponseEntity<List<FavoriteGroupDto>> listGroups(Authentication authentication) {
        return ResponseEntity.ok(favoriteGroupService.listMyGroups(extractUserId(authentication)));
    }

    @PostMapping
    public ResponseEntity<FavoriteGroupDto> createGroup(
            Authentication authentication,
            @Valid @RequestBody FavoriteGroupRequestDto dto
    ) {
        FavoriteGroupDto created = favoriteGroupService.createGroup(extractUserId(authentication), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{groupId}")
    public ResponseEntity<FavoriteGroupDto> renameGroup(
            Authentication authentication,
            @PathVariable("groupId") UUID groupId,
            @Valid @RequestBody FavoriteGroupRequestDto dto
    ) {
        return ResponseEntity.ok(favoriteGroupService.renameGroup(extractUserId(authentication), groupId, dto));
    }

    @DeleteMapping("/{groupId}")
    public ResponseEntity<Map<String, String>> deleteGroup(
            Authentication authentication,
            @PathVariable("groupId") UUID groupId
    ) {
        favoriteGroupService.deleteGroup(extractUserId(authentication), groupId);
        return ResponseEntity.ok(Map.of("message", "Groupe de favoris supprimé"));
    }

    @PostMapping("/{groupId}/properties/{propertyId}")
    public ResponseEntity<FavoriteGroupDto> addPropertyToGroup(
            Authentication authentication,
            @PathVariable("groupId") UUID groupId,
            @PathVariable("propertyId") UUID propertyId
    ) {
        return ResponseEntity.ok(
                favoriteGroupService.addPropertyToGroup(extractUserId(authentication), groupId, propertyId)
        );
    }

    @DeleteMapping("/{groupId}/properties/{propertyId}")
    public ResponseEntity<FavoriteGroupDto> removePropertyFromGroup(
            Authentication authentication,
            @PathVariable("groupId") UUID groupId,
            @PathVariable("propertyId") UUID propertyId
    ) {
        return ResponseEntity.ok(
                favoriteGroupService.removePropertyFromGroup(extractUserId(authentication), groupId, propertyId)
        );
    }

    private UUID extractUserId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof UUID uuid) {
            return uuid;
        }
        return null;
    }
}
