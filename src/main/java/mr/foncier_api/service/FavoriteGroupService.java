package mr.foncier_api.service;

import lombok.RequiredArgsConstructor;
import mr.foncier_api.dto.favorite.FavoriteGroupDto;
import mr.foncier_api.dto.favorite.FavoriteGroupRequestDto;
import mr.foncier_api.entity.Bien;
import mr.foncier_api.entity.GroupeFavori;
import mr.foncier_api.entity.GroupeFavoriBien;
import mr.foncier_api.entity.Utilisateur;
import mr.foncier_api.exception.BusinessException;
import mr.foncier_api.exception.ErrorCode;
import mr.foncier_api.repository.BienRepository;
import mr.foncier_api.repository.GroupeFavoriBienRepository;
import mr.foncier_api.repository.GroupeFavoriRepository;
import mr.foncier_api.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service métier de gestion des groupes de favoris utilisateur (§2).
 */
@Service
@RequiredArgsConstructor
public class FavoriteGroupService {

    private final GroupeFavoriRepository groupeFavoriRepository;
    private final GroupeFavoriBienRepository groupeFavoriBienRepository;
    private final BienRepository bienRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final FavoriteService favoriteService;

    @Transactional(readOnly = true)
    public List<FavoriteGroupDto> listMyGroups(UUID userId) {
        getActiveUserOrThrow(userId);
        List<GroupeFavori> groups = groupeFavoriRepository.findByUtilisateurIdOrderByCreeLeDesc(userId);
        if (groups.isEmpty()) {
            return List.of();
        }
        List<UUID> groupIds = groups.stream().map(GroupeFavori::getId).toList();
        Map<UUID, Long> counts = new HashMap<>();
        for (Object[] row : groupeFavoriBienRepository.countActiveBiensByGroupeIds(groupIds)) {
            UUID gid = (UUID) row[0];
            Long count = ((Number) row[1]).longValue();
            counts.put(gid, count);
        }
        return groups.stream()
                .map(g -> FavoriteGroupDto.fromEntity(g, counts.getOrDefault(g.getId(), 0L)))
                .toList();
    }

    @Transactional
    public FavoriteGroupDto createGroup(UUID userId, FavoriteGroupRequestDto dto) {
        Utilisateur user = getActiveUserOrThrow(userId);
        String nom = dto.nom().trim();

        if (groupeFavoriRepository.existsByUtilisateurIdAndNomIgnoreCase(userId, nom)) {
            throw new BusinessException(
                    ErrorCode.CONFLICT,
                    "Un groupe de favoris portant ce nom existe déjà",
                    "توجد بالفعل مجموعة مفضلات بهذا الاسم",
                    Map.of("nom", List.of("Nom déjà utilisé"))
            );
        }

        GroupeFavori groupe = GroupeFavori.builder()
                .utilisateur(user)
                .nom(nom)
                .build();
        GroupeFavori saved = groupeFavoriRepository.save(groupe);
        return FavoriteGroupDto.fromEntity(saved, 0L);
    }

    @Transactional
    public FavoriteGroupDto renameGroup(UUID userId, UUID groupId, FavoriteGroupRequestDto dto) {
        getActiveUserOrThrow(userId);
        GroupeFavori groupe = getOwnedGroupOrThrow(userId, groupId);
        String nom = dto.nom().trim();

        if (groupeFavoriRepository.existsByUtilisateurIdAndNomIgnoreCaseAndIdNot(userId, nom, groupId)) {
            throw new BusinessException(
                    ErrorCode.CONFLICT,
                    "Un autre groupe de favoris porte déjà ce nom",
                    "توجد بالفعل مجموعة مفضلات أخرى بهذا الاسم",
                    Map.of("nom", List.of("Nom déjà utilisé"))
            );
        }

        groupe.setNom(nom);
        GroupeFavori saved = groupeFavoriRepository.save(groupe);
        long count = groupeFavoriBienRepository.countByGroupeIdAndBienEstArchiveFalse(saved.getId());
        return FavoriteGroupDto.fromEntity(saved, count);
    }

    @Transactional
    public void deleteGroup(UUID userId, UUID groupId) {
        getActiveUserOrThrow(userId);
        GroupeFavori groupe = getOwnedGroupOrThrow(userId, groupId);
        groupeFavoriBienRepository.deleteByGroupeId(groupe.getId());
        groupeFavoriRepository.delete(groupe);
    }

    @Transactional
    public FavoriteGroupDto addPropertyToGroup(UUID userId, UUID groupId, UUID propertyId) {
        getActiveUserOrThrow(userId);
        GroupeFavori groupe = getOwnedGroupOrThrow(userId, groupId);
        Bien bien = bienRepository.findByIdAndEstArchiveFalse(propertyId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.NOT_FOUND,
                        "Bien immobilier introuvable",
                        "العقار غير موجود"
                ));

        if (!groupeFavoriBienRepository.existsByGroupeIdAndBienId(groupId, propertyId)) {
            groupeFavoriBienRepository.save(GroupeFavoriBien.builder()
                    .groupe(groupe)
                    .bien(bien)
                    .build());
            favoriteService.addFavorite(userId, propertyId);
        }

        long count = groupeFavoriBienRepository.countByGroupeIdAndBienEstArchiveFalse(groupId);
        return FavoriteGroupDto.fromEntity(groupe, count);
    }

    @Transactional
    public FavoriteGroupDto removePropertyFromGroup(UUID userId, UUID groupId, UUID propertyId) {
        getActiveUserOrThrow(userId);
        GroupeFavori groupe = getOwnedGroupOrThrow(userId, groupId);
        groupeFavoriBienRepository.findByGroupeIdAndBienId(groupId, propertyId)
                .ifPresent(item -> {
                    groupeFavoriBienRepository.delete(item);
                    groupeFavoriBienRepository.flush();
                });

        long count = groupeFavoriBienRepository.countByGroupeIdAndBienEstArchiveFalse(groupId);
        return FavoriteGroupDto.fromEntity(groupe, count);
    }

    private GroupeFavori getOwnedGroupOrThrow(UUID userId, UUID groupId) {
        return groupeFavoriRepository.findByIdAndUtilisateurId(groupId, userId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.NOT_FOUND,
                        "Groupe de favoris introuvable",
                        "مجموعة المفضلات غير موجودة"
                ));
    }

    private Utilisateur getActiveUserOrThrow(UUID userId) {
        if (userId == null) {
            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED,
                    "Token manquant ou expiré",
                    "الرمز مفقود أو منتهي الصلاحية"
            );
        }
        Utilisateur user = utilisateurRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.UNAUTHORIZED,
                        "Utilisateur introuvable",
                        "المستخدم غير موجود"
                ));
        if (!user.isEstActif()) {
            throw new BusinessException(
                    ErrorCode.FORBIDDEN,
                    "Ce compte a été suspendu",
                    "تم تعليق هذا الحساب"
            );
        }
        return user;
    }
}
