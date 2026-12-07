package mr.foncier_api.controller;

import lombok.RequiredArgsConstructor;
import mr.foncier_api.dto.city.CityDto;
import mr.foncier_api.service.CityService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Contrôleur public des villes (pickers mobile, §4).
 */
@RestController
@RequestMapping({"/cities", "/v1/cities"})
@RequiredArgsConstructor
public class CityController {

    private final CityService cityService;

    @GetMapping
    public ResponseEntity<List<CityDto>> listPublicCities() {
        return ResponseEntity.ok(cityService.listPublicCities());
    }
}
