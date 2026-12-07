package mr.foncier_api.service.admin;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import mr.foncier_api.dto.admin.AgentDto;
import mr.foncier_api.dto.admin.AgentStatsDto;
import mr.foncier_api.dto.admin.CreateAgentRequestDto;
import mr.foncier_api.dto.admin.UpdateAgentRequestDto;
import mr.foncier_api.dto.common.PageResponse;
import mr.foncier_api.dto.mission.MissionDto;
import mr.foncier_api.entity.Agent;
import mr.foncier_api.entity.Document;
import mr.foncier_api.entity.MissionTerrain;
import mr.foncier_api.entity.Role;
import mr.foncier_api.entity.Utilisateur;
import mr.foncier_api.enums.StatutMandat;
import mr.foncier_api.enums.StatutMissionTerrain;
import mr.foncier_api.enums.TypeAgent;
import mr.foncier_api.exception.BusinessException;
import mr.foncier_api.exception.ErrorCode;
import mr.foncier_api.repository.AgentRepository;
import mr.foncier_api.repository.DocumentRepository;
import mr.foncier_api.repository.MandatRepository;
import mr.foncier_api.repository.MissionTerrainRepository;
import mr.foncier_api.repository.RoleRepository;
import mr.foncier_api.repository.UtilisateurRepository;
import mr.foncier_api.service.AuditService;
import mr.foncier_api.service.FileStorageService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Service admin de gestion exclusive des agents de terrain et négociateurs (§8).
 */
@Service
@RequiredArgsConstructor
public class AdminAgentService {

    private final AgentRepository agentRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final MissionTerrainRepository missionTerrainRepository;
    private final MandatRepository mandatRepository;
    private final DocumentRepository documentRepository;
    private final FileStorageService fileStorageService;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public PageResponse<AgentDto> listAgents(String type, String zone, int page, int perPage) {
        int safePage = Math.max(1, page);
        int safePerPage = Math.min(100, Math.max(1, perPage));
        PageRequest pageable = PageRequest.of(safePage - 1, safePerPage, Sort.by(Sort.Direction.DESC, "creeLe"));

        TypeAgent parsedType = (type != null && !type.isBlank()) ? parseTypeAgent(type) : null;

        Specification<Agent> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isFalse(root.get("estArchive")));
            if (parsedType != null) {
                predicates.add(cb.equal(root.get("type"), parsedType));
            }
            if (zone != null && !zone.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("zone")), "%" + zone.trim().toLowerCase() + "%"));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Agent> result = agentRepository.findAll(spec, pageable);
        return PageResponse.from(result.map(AgentDto::fromEntity));
    }

    @Transactional
    public AgentDto createAgent(UUID adminId, String adminRole, CreateAgentRequestDto dto) {
        Utilisateur user = utilisateurRepository.findById(dto.userId())
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.NOT_FOUND,
                        "Utilisateur introuvable",
                        "المستخدم غير موجود"
                ));

        if (agentRepository.existsByUtilisateurId(user.getId())) {
            throw new BusinessException(
                    ErrorCode.CONFLICT,
                    "Cet utilisateur est déjà enregistré comme agent",
                    "هذا المستخدم مسجل كوكيل بالفعل",
                    Map.of("user_id", List.of("Agent déjà existant pour cet utilisateur"))
            );
        }

        TypeAgent typeAgent = parseTypeAgent(dto.type());
        String cleanZone = dto.zone().trim();

        Agent saved = agentRepository.save(Agent.builder()
                .utilisateur(user)
                .zone(cleanZone)
                .type(typeAgent)
                .estActif(true)
                .build());

        syncUserAgentRole(user, typeAgent);

        auditService.record(adminId, adminRole, "AGENT_CREATE", "agent", saved.getId(),
                Map.of("user_id", user.getId().toString(), "zone", cleanZone, "type", typeAgent.name()));

        return AgentDto.fromEntity(saved);
    }

    @Transactional
    public AgentDto updateAgent(UUID adminId, String adminRole, UUID id, UpdateAgentRequestDto dto) {
        Agent agent = getAgentOrThrow(id);

        if (dto.zone() != null && !dto.zone().isBlank()) {
            agent.setZone(dto.zone().trim());
        }
        if (dto.type() != null && !dto.type().isBlank()) {
            TypeAgent newType = parseTypeAgent(dto.type());
            agent.setType(newType);
            if (agent.getUtilisateur() != null) {
                syncUserAgentRole(agent.getUtilisateur(), newType);
            }
        }
        if (dto.estActif() != null) {
            agent.setEstActif(dto.estActif());
        }

        Agent saved = agentRepository.save(agent);
        auditService.record(adminId, adminRole, "AGENT_UPDATE", "agent", saved.getId(),
                Map.of("zone", saved.getZone(), "type", saved.getType().name(), "est_actif", saved.isEstActif()));

        return AgentDto.fromEntity(saved);
    }

    @Transactional
    public void deactivateAgent(UUID adminId, String adminRole, UUID id) {
        Agent agent = getAgentOrThrow(id);
        agent.setEstActif(false);
        agentRepository.save(agent);

        auditService.record(adminId, adminRole, "AGENT_DEACTIVATE", "agent", id,
                Map.of("user_id", agent.getUtilisateur() != null ? agent.getUtilisateur().getId().toString() : ""));
    }

    @Transactional(readOnly = true)
    public PageResponse<MissionDto> getAgentMissions(UUID id, int page, int perPage) {
        Agent agent = getAgentOrThrow(id);
        int safePage = Math.max(1, page);
        int safePerPage = Math.min(100, Math.max(1, perPage));
        PageRequest pageable = PageRequest.of(safePage - 1, safePerPage);

        Page<MissionTerrain> missions = missionTerrainRepository.findByAgentIdOrderByDatePlanifieeDesc(
                agent.getUtilisateur().getId(),
                pageable
        );

        Page<MissionDto> dtoPage = missions.map(m -> {
            List<Document> docs = m.getBien() != null
                    ? documentRepository.findByBienIdAndEstArchiveFalseOrderByDeposeLeDesc(m.getBien().getId())
                    : List.of();
            return MissionDto.fromEntity(m, docs, doc -> fileStorageService.buildPublicUrl(doc.getCleStockage()));
        });
        return PageResponse.from(dtoPage);
    }

    @Transactional(readOnly = true)
    public AgentStatsDto getAgentStats(UUID id) {
        Agent agent = getAgentOrThrow(id);
        UUID userId = agent.getUtilisateur().getId();

        long missionsTotal = missionTerrainRepository.countByAgentId(userId);
        long missionsCompletees = missionTerrainRepository.countByAgentIdAndStatut(userId, StatutMissionTerrain.terminee);
        long mandatsActifs = mandatRepository.countByAgentIdAndStatutAndEstArchiveFalse(userId, StatutMandat.actif);
        double tauxCompletion = missionsTotal > 0
                ? Math.round(((double) missionsCompletees / missionsTotal) * 10000.0) / 100.0
                : 0.0;

        return new AgentStatsDto(missionsTotal, missionsCompletees, mandatsActifs, tauxCompletion);
    }

    private void syncUserAgentRole(Utilisateur user, TypeAgent typeAgent) {
        String targetRole = (typeAgent == TypeAgent.terrain) ? "agent_terrain" : "negociateur";
        Role roleEntity = roleRepository.findByNomIgnoreCase(targetRole).orElse(null);
        user.setRole(targetRole);
        user.setRoleRef(roleEntity);
        Set<String> rolesSet = new LinkedHashSet<>();
        if (user.getRoles() != null) {
            rolesSet.addAll(Arrays.asList(user.getRoles()));
        }
        rolesSet.add(targetRole);
        user.setRoles(rolesSet.toArray(new String[0]));
        utilisateurRepository.save(user);
    }

    private Agent getAgentOrThrow(UUID id) {
        return agentRepository.findById(id)
                .filter(a -> !a.isEstArchive())
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.NOT_FOUND,
                        "Agent introuvable",
                        "الوكيل غير موجود"
                ));
    }

    private TypeAgent parseTypeAgent(String raw) {
        try {
            return TypeAgent.valueOf(raw.trim().toLowerCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessException(
                    ErrorCode.VALIDATION_ERROR,
                    "Type d'agent invalide : " + raw,
                    "نوع الوكيل غير صالح",
                    Map.of("type", List.of("Valeurs acceptées: terrain, negociateur"))
            );
        }
    }
}
