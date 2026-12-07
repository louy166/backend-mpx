package mr.foncier_api.service.admin;

import lombok.RequiredArgsConstructor;
import mr.foncier_api.dto.admin.RoleDto;
import mr.foncier_api.dto.admin.RoleRequestDto;
import mr.foncier_api.entity.Role;
import mr.foncier_api.exception.BusinessException;
import mr.foncier_api.exception.ErrorCode;
import mr.foncier_api.repository.RoleRepository;
import mr.foncier_api.repository.UtilisateurRepository;
import mr.foncier_api.service.AuditService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service admin de gestion dynamique des rôles et permissions (§9).
 */
@Service
@RequiredArgsConstructor
public class AdminRoleService {

    private final RoleRepository roleRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public List<RoleDto> listRoles() {
        return roleRepository.findAllByOrderByNomAsc().stream()
                .map(RoleDto::fromEntity)
                .toList();
    }

    @Transactional
    public RoleDto createRole(UUID adminId, String adminRole, RoleRequestDto dto) {
        String nom = dto.nom().trim().toLowerCase();
        if (roleRepository.existsByNomIgnoreCase(nom)) {
            throw new BusinessException(
                    ErrorCode.CONFLICT,
                    "Un rôle portant ce nom existe déjà",
                    "يوجد دور بهذا الاسم بالفعل",
                    Map.of("nom", List.of("Nom de rôle déjà utilisé"))
            );
        }

        List<String> permissions = sanitizePermissions(dto.permissions());
        Role saved = roleRepository.save(Role.builder()
                .nom(nom)
                .description(dto.description() != null ? dto.description().trim() : null)
                .permissions(permissions)
                .estSysteme(false)
                .build());

        auditService.record(adminId, adminRole, "ROLE_CREATE", "role", saved.getId(),
                Map.of("nom", nom, "permissions", permissions));

        return RoleDto.fromEntity(saved);
    }

    @Transactional
    public RoleDto updateRole(UUID adminId, String adminRole, UUID id, RoleRequestDto dto) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.NOT_FOUND,
                        "Rôle introuvable",
                        "الدور غير موجود"
                ));

        String nom = dto.nom().trim().toLowerCase();
        if (roleRepository.existsByNomIgnoreCaseAndIdNot(nom, id)) {
            throw new BusinessException(
                    ErrorCode.CONFLICT,
                    "Un autre rôle porte déjà ce nom",
                    "يوجد دور آخر بهذا الاسم بالفعل",
                    Map.of("nom", List.of("Nom de rôle déjà utilisé"))
            );
        }

        if (!role.isEstSysteme()) {
            role.setNom(nom);
        }
        if (dto.description() != null) {
            role.setDescription(dto.description().trim());
        }
        if (dto.permissions() != null) {
            role.setPermissions(sanitizePermissions(dto.permissions()));
        }

        Role saved = roleRepository.save(role);
        auditService.record(adminId, adminRole, "ROLE_UPDATE", "role", saved.getId(),
                Map.of("nom", saved.getNom(), "permissions", saved.getPermissions()));

        return RoleDto.fromEntity(saved);
    }

    @Transactional
    public void deleteRole(UUID adminId, String adminRole, UUID id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.NOT_FOUND,
                        "Rôle introuvable",
                        "الدور غير موجود"
                ));

        if (role.isEstSysteme()) {
            throw new BusinessException(
                    ErrorCode.FORBIDDEN,
                    "Impossible de supprimer un rôle système protégé",
                    "لا يمكن حذف دور نظام محمي"
            );
        }

        long assignedCount = utilisateurRepository.countByRoleRefIdAndEstArchiveFalse(id)
                + utilisateurRepository.countByRoleIgnoreCaseAndEstArchiveFalse(role.getNom());
        if (assignedCount > 0) {
            throw new BusinessException(
                    ErrorCode.CONFLICT,
                    "Impossible de supprimer ce rôle car il est encore assigné à des utilisateurs",
                    "لا يمكن حذف هذا الدور لأنه لا يزال معيناً لمستخدمين"
            );
        }

        String nom = role.getNom();
        roleRepository.delete(role);

        auditService.record(adminId, adminRole, "ROLE_DELETE", "role", id, Map.of("nom", nom));
    }

    private List<String> sanitizePermissions(List<String> raw) {
        if (raw == null || raw.isEmpty()) {
            return List.of();
        }
        return raw.stream()
                .filter(p -> p != null && !p.isBlank())
                .map(p -> p.trim().toLowerCase())
                .distinct()
                .toList();
    }
}
