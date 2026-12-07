package mr.foncier_api.controller.admin;

import lombok.RequiredArgsConstructor;
import mr.foncier_api.dto.admin.TitreFoncierDto;
import mr.foncier_api.dto.common.PageResponse;
import mr.foncier_api.service.admin.AdminTitreFoncierService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Contrôleur Admin — Consultation des titres fonciers enregistrés (§10).
 */
@RestController
@RequestMapping({"/admin/titres-fonciers", "/v1/admin/titres-fonciers"})
@RequiredArgsConstructor
public class AdminTitreFoncierController {

    private final AdminTitreFoncierService adminTitreFoncierService;

    @GetMapping
    public ResponseEntity<PageResponse<TitreFoncierDto>> listTitresFonciers(
            @RequestParam(name = "type_titre", required = false) String typeTitre,
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "per_page", defaultValue = "20") int perPage
    ) {
        return ResponseEntity.ok(adminTitreFoncierService.listTitresFonciers(typeTitre, q, page, perPage));
    }

    @GetMapping("/{reference}")
    public ResponseEntity<TitreFoncierDto> getTitreFoncier(@PathVariable("reference") String reference) {
        return ResponseEntity.ok(adminTitreFoncierService.getByReference(reference));
    }
}
