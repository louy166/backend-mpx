package mr.foncier_api.service.admin;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import mr.foncier_api.dto.admin.AdminUpdateUserRequestDto;
import mr.foncier_api.dto.admin.AssignRoleRequestDto;
import mr.foncier_api.dto.admin.CreateTestUserRequestDto;
import mr.foncier_api.dto.common.PageResponse;
import mr.foncier_api.dto.user.UserDto;
import mr.foncier_api.entity.Role;
import mr.foncier_api.entity.Utilisateur;
import mr.foncier_api.enums.Langue;
import mr.foncier_api.enums.StatutKyc;
import mr.foncier_api.exception.BusinessException;
import mr.foncier_api.exception.ErrorCode;
import mr.foncier_api.repository.FormuleAbonnementRepository;
import mr.foncier_api.repository.RoleRepository;
import mr.foncier_api.repository.UtilisateurRepository;
import mr.foncier_api.service.AuditService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Service admin de gestion transversale des utilisateurs (§A & §9).
 */
@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final FormuleAbonnementRepository formuleAbonnementRepository;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public PageResponse<UserDto> listUsers(
            String role,
            String kyc,
            String plan,
            String q,
            int page,
            int perPage
    ) {
        int safePage = Math.max(1, page);
        int safePerPage = Math.min(100, Math.max(1, perPage));
        PageRequest pageable = PageRequest.of(safePage - 1, safePerPage, Sort.by(Sort.Direction.DESC, "creeLe"));

        Specification<Utilisateur> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isFalse(root.get("estArchive")));

            if (role != null && !role.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("role")), role.trim().toLowerCase()));
            }
            if (kyc != null && !kyc.isBlank()) {
                String k = kyc.trim().toLowerCase();
                if ("true".equals(k) || "verifie".equals(k)) {
                    predicates.add(cb.isTrue(root.get("kycVerifie")));
                } else if ("false".equals(k)) {
                    predicates.add(cb.isFalse(root.get("kycVerifie")));
                } else {
                    StatutKyc statutKyc = parseStatutKyc(k);
                    predicates.add(cb.equal(root.get("statutKyc"), statutKyc));
                }
            }
            if (plan != null && !plan.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("plan")), plan.trim().toLowerCase()));
            }
            if (q != null && !q.isBlank()) {
                String pattern = "%" + q.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(cb.coalesce(root.get("nom"), "")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("prenom"), "")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("telephone"), "")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("email"), "")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("nni"), "")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Utilisateur> result = utilisateurRepository.findAll(spec, pageable);
        return PageResponse.from(result.map(UserDto::fromEntity));
    }

    @Transactional(readOnly = true)
    public UserDto getUserDetail(UUID id) {
        Utilisateur user = getUserOrThrow(id);
        return UserDto.fromEntity(user);
    }

    @Transactional
    public UserDto updateUser(UUID adminId, String adminRole, UUID id, AdminUpdateUserRequestDto dto) {
        Utilisateur user = getUserOrThrow(id);
        Map<String, Object> changes = new LinkedHashMap<>();

        if (dto.role() != null && !dto.role().isBlank()) {
            String normalizedRole = dto.role().trim().toLowerCase();
            Role roleEntity = roleRepository.findByNomIgnoreCase(normalizedRole).orElse(null);
            applyRole(user, normalizedRole, roleEntity);
            changes.put("role", normalizedRole);
        }

        if (dto.statut() != null && !dto.statut().isBlank()) {
            String s = dto.statut().trim().toLowerCase();
            if ("actif".equals(s) || "active".equals(s) || "true".equals(s)) {
                user.setEstActif(true);
                changes.put("statut", "actif");
            } else if ("inactif".equals(s) || "suspendu".equals(s) || "desactive".equals(s) || "false".equals(s)) {
                user.setEstActif(false);
                changes.put("statut", "inactif");
            } else {
                throw new BusinessException(
                        ErrorCode.VALIDATION_ERROR,
                        "Statut utilisateur invalide : " + dto.statut(),
                        "حالة المستخدم غير صالحة",
                        Map.of("statut", List.of("Valeurs acceptées: actif, inactif, suspendu"))
                );
            }
        }

        if (dto.plan() != null && !dto.plan().isBlank()) {
            String cleanPlan = dto.plan().trim().toLowerCase();
            if (formuleAbonnementRepository.findByCodeIgnoreCase(cleanPlan).isEmpty()) {
                throw new BusinessException(
                        ErrorCode.VALIDATION_ERROR,
                        "Plan d'abonnement inconnu : " + dto.plan(),
                        "خطة الاشتراك غير معروفة",
                        Map.of("plan", List.of("Plan inexistant"))
                );
            }
            user.setPlan(cleanPlan);
            changes.put("plan", cleanPlan);
        }

        Utilisateur saved = utilisateurRepository.save(user);
        auditService.record(adminId, adminRole, "USER_UPDATE", "utilisateur", saved.getId(), changes);
        return UserDto.fromEntity(saved);
    }

    @Transactional
    public void deactivateUser(UUID adminId, String adminRole, UUID id) {
        Utilisateur user = getUserOrThrow(id);
        user.setEstActif(false);
        utilisateurRepository.save(user);
        auditService.record(adminId, adminRole, "USER_DEACTIVATE", "utilisateur", id,
                Map.of("telephone", user.getTelephone() != null ? user.getTelephone() : "",
                        "email", user.getEmail() != null ? user.getEmail() : ""));
    }

    @Transactional
    public UserDto assignRole(UUID adminId, String adminRole, UUID userId, AssignRoleRequestDto dto) {
        Utilisateur user = getUserOrThrow(userId);
        Role roleEntity = roleRepository.findById(dto.roleId())
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.NOT_FOUND,
                        "Rôle introuvable",
                        "الدور غير موجود"
                ));

        String previousRole = user.getRole();
        applyRole(user, roleEntity.getNom(), roleEntity);
        Utilisateur saved = utilisateurRepository.save(user);

        auditService.record(adminId, adminRole, "USER_ROLE_ASSIGN", "utilisateur", saved.getId(),
                Map.of("previous_role", previousRole != null ? previousRole : "",
                        "new_role", roleEntity.getNom(),
                        "role_id", roleEntity.getId().toString()));

        return UserDto.fromEntity(saved);
    }

    @Transactional
    public UserDto createTestUser(UUID adminId, String adminRole, CreateTestUserRequestDto dto) {
        String phone = dto.telephone().trim();
        if (utilisateurRepository.existsByTelephone(phone)) {
            throw new BusinessException(
                    ErrorCode.CONFLICT,
                    "Ce numéro de téléphone est déjà utilisé",
                    "رقم الهاتف هذا مستخدم بالفعل",
                    Map.of("telephone", List.of("Numéro déjà utilisé"))
            );
        }
        String email = dto.email() != null && !dto.email().isBlank() ? dto.email().trim().toLowerCase() : null;
        if (email != null && utilisateurRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessException(
                    ErrorCode.CONFLICT,
                    "Cette adresse email est déjà utilisée",
                    "عنوان البريد الإلكتروني هذا مستخدم بالفعل",
                    Map.of("email", List.of("Email déjà utilisé"))
            );
        }

        String roleName = (dto.role() != null && !dto.role().isBlank()) ? dto.role().trim().toLowerCase() : "particulier";
        Role roleEntity = roleRepository.findByNomIgnoreCase(roleName).orElse(null);
        boolean kycVerified = Boolean.TRUE.equals(dto.kycVerifie());

        Utilisateur created = Utilisateur.builder()
                .nom(dto.nom().trim())
                .prenom(dto.prenom().trim())
                .telephone(phone)
                .email(email)
                .role(roleName)
                .roleRef(roleEntity)
                .roles(new String[]{roleName})
                .plan("gratuit")
                .langue(Langue.fr)
                .kycVerifie(kycVerified)
                .statutKyc(kycVerified ? StatutKyc.approuve : StatutKyc.non_verifie)
                .kycVerifieLe(kycVerified ? Instant.now() : null)
                .kycVerifiePar(kycVerified ? adminId : null)
                .estActif(true)
                .build();

        Utilisateur saved = utilisateurRepository.save(created);
        auditService.record(adminId, adminRole, "USER_TEST_CREATE", "utilisateur", saved.getId(),
                Map.of("telephone", phone, "role", roleName, "kyc_verifie", kycVerified));

        return UserDto.fromEntity(saved);
    }

    private void applyRole(Utilisateur user, String roleName, Role roleEntity) {
        user.setRole(roleName);
        user.setRoleRef(roleEntity);
        Set<String> rolesSet = new LinkedHashSet<>();
        if (user.getRoles() != null) {
            rolesSet.addAll(Arrays.asList(user.getRoles()));
        }
        rolesSet.add(roleName);
        user.setRoles(rolesSet.toArray(new String[0]));
    }

    private Utilisateur getUserOrThrow(UUID id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.NOT_FOUND,
                        "Utilisateur introuvable",
                        "المستخدم غير موجود"
                ));
    }

    private StatutKyc parseStatutKyc(String raw) {
        try {
            return StatutKyc.valueOf(raw.trim().toLowerCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessException(
                    ErrorCode.VALIDATION_ERROR,
                    "Statut KYC invalide : " + raw,
                    "حالة KYC غير صالحة",
                    Map.of("kyc", List.of("Valeurs acceptées: non_verifie, en_attente, approuve, refuse"))
            );
        }
    }
}
