package mr.foncier_api.controller.admin;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mr.foncier_api.dto.city.CityDto;
import mr.foncier_api.dto.city.CityRequestDto;
import mr.foncier_api.service.CityService;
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
 * Contrôleur Admin — CRUD des villes bilingues FR/AR (§4).
 */
@RestController
@RequestMapping({"/admin/cities", "/v1/admin/cities"})
@RequiredArgsConstructor
public class AdminCityController {

    private final CityService cityService;

    @GetMapping
    public ResponseEntity<List<CityDto>> listCities() {
        return ResponseEntity.ok(cityService.listAllCities());
    }

    @PostMapping
    public ResponseEntity<CityDto> createCity(
            Authentication authentication,
            @Valid @RequestBody CityRequestDto dto
    ) {
        CityDto created = cityService.createCity(extractUserId(authentication), extractRole(authentication), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CityDto> updateCity(
            Authentication authentication,
            @PathVariable("id") UUID id,
            @Valid @RequestBody CityRequestDto dto
    ) {
        return ResponseEntity.ok(cityService.updateCity(extractUserId(authentication), extractRole(authentication), id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteCity(
            Authentication authentication,
            @PathVariable("id") UUID id
    ) {
        cityService.deleteCity(extractUserId(authentication), extractRole(authentication), id);
        return ResponseEntity.ok(Map.of("message", "Ville supprimée"));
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
