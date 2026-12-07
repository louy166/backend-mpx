package mr.foncier_api.controller.admin;

import lombok.RequiredArgsConstructor;
import mr.foncier_api.dto.admin.AdminDashboardStatsDto;
import mr.foncier_api.service.admin.AdminDashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Contrôleur Admin — Statistiques globales du dashboard (§A).
 */
@RestController
@RequestMapping({"/admin/dashboard", "/v1/admin/dashboard"})
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    @GetMapping("/stats")
    public ResponseEntity<AdminDashboardStatsDto> getGlobalStats() {
        return ResponseEntity.ok(adminDashboardService.getGlobalStats());
    }
}
