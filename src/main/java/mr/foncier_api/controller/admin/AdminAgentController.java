package mr.foncier_api.controller.admin;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mr.foncier_api.dto.admin.AgentDto;
import mr.foncier_api.dto.admin.AgentStatsDto;
import mr.foncier_api.dto.admin.CreateAgentRequestDto;
import mr.foncier_api.dto.admin.UpdateAgentRequestDto;
import mr.foncier_api.dto.common.PageResponse;
import mr.foncier_api.dto.mission.MissionDto;
import mr.foncier_api.service.admin.AdminAgentService;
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
 * Contrôleur Admin — Gestion exclusive des agents de terrain et négociateurs (§8).
 */
@RestController
@RequestMapping({"/admin/agents", "/v1/admin/agents"})
@RequiredArgsConstructor
public class AdminAgentController {

    private final AdminAgentService adminAgentService;

    @GetMapping
    public ResponseEntity<PageResponse<AgentDto>> listAgents(
            @RequestParam(name = "type", required = false) String type,
            @RequestParam(name = "zone", required = false) String zone,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "per_page", defaultValue = "20") int perPage
    ) {
        return ResponseEntity.ok(adminAgentService.listAgents(type, zone, page, perPage));
    }

    @PostMapping
    public ResponseEntity<AgentDto> createAgent(
            Authentication authentication,
            @Valid @RequestBody CreateAgentRequestDto dto
    ) {
        AgentDto created = adminAgentService.createAgent(
                extractUserId(authentication),
                extractRole(authentication),
                dto
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AgentDto> updateAgent(
            Authentication authentication,
            @PathVariable("id") UUID id,
            @Valid @RequestBody UpdateAgentRequestDto dto
    ) {
        return ResponseEntity.ok(adminAgentService.updateAgent(
                extractUserId(authentication),
                extractRole(authentication),
                id,
                dto
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deactivateAgent(
            Authentication authentication,
            @PathVariable("id") UUID id
    ) {
        adminAgentService.deactivateAgent(extractUserId(authentication), extractRole(authentication), id);
        return ResponseEntity.ok(Map.of("message", "Agent désactivé"));
    }

    @GetMapping("/{id}/missions")
    public ResponseEntity<PageResponse<MissionDto>> getAgentMissions(
            @PathVariable("id") UUID id,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "per_page", defaultValue = "20") int perPage
    ) {
        return ResponseEntity.ok(adminAgentService.getAgentMissions(id, page, perPage));
    }

    @GetMapping("/{id}/stats")
    public ResponseEntity<AgentStatsDto> getAgentStats(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(adminAgentService.getAgentStats(id));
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
