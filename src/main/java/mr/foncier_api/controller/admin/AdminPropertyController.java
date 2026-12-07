package mr.foncier_api.controller.admin;

import lombok.RequiredArgsConstructor;
import mr.foncier_api.dto.common.PageResponse;
import mr.foncier_api.dto.property.PropertySummaryDto;
import mr.foncier_api.service.admin.AdminPropertyService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Contrôleur Admin — Liste transversale de toutes les annonces (§A).
 */
@RestController
@RequestMapping({"/admin/properties", "/v1/admin/properties"})
@RequiredArgsConstructor
public class AdminPropertyController {

    private final AdminPropertyService adminPropertyService;

    @GetMapping
    public ResponseEntity<PageResponse<PropertySummaryDto>> listAllProperties(
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "type", required = false) String type,
            @RequestParam(name = "ville", required = false) String ville,
            @RequestParam(name = "owner_id", required = false) UUID ownerId,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "per_page", defaultValue = "20") int perPage
    ) {
        return ResponseEntity.ok(
                adminPropertyService.listAllProperties(status, type, ville, ownerId, page, perPage)
        );
    }
}
