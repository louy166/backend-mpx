package mr.foncier_api.controller;

import lombok.RequiredArgsConstructor;
import mr.foncier_api.dto.admin.PropertyTypeDto;
import mr.foncier_api.service.PropertyTypeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Contrôleur public listant les types de biens actifs (pour pickers mobile, §1).
 */
@RestController
@RequestMapping({"/property-types", "/v1/property-types"})
@RequiredArgsConstructor
public class PropertyTypeController {

    private final PropertyTypeService propertyTypeService;

    @GetMapping
    public ResponseEntity<List<PropertyTypeDto>> listActivePropertyTypes() {
        return ResponseEntity.ok(propertyTypeService.listActiveTypes());
    }
}
