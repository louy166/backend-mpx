package mr.foncier_api.service;

import lombok.RequiredArgsConstructor;
import mr.foncier_api.dto.admin.PropertyTypeDto;
import mr.foncier_api.dto.admin.PropertyTypeRequestDto;
import mr.foncier_api.entity.PropertyType;
import mr.foncier_api.exception.BusinessException;
import mr.foncier_api.exception.ErrorCode;
import mr.foncier_api.repository.BienRepository;
import mr.foncier_api.repository.PropertyTypeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Service métier de gestion des types de biens immobiliers (§1).
 */
@Service
@RequiredArgsConstructor
public class PropertyTypeService {

    private final PropertyTypeRepository propertyTypeRepository;
    private final BienRepository bienRepository;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public List<PropertyTypeDto> listActiveTypes() {
        return propertyTypeRepository.findByActifTrueOrderByNomFrAsc().stream()
                .map(PropertyTypeDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PropertyTypeDto> listAllTypes() {
        return propertyTypeRepository.findAllByOrderByNomFrAsc().stream()
                .map(PropertyTypeDto::fromEntity)
                .toList();
    }

    @Transactional
    public PropertyTypeDto createType(UUID adminId, String adminRole, PropertyTypeRequestDto dto) {
        String nomFr = dto.nomFr().trim();
        String nomAr = dto.nomAr().trim();
        String code = toSlug(nomFr);

        if (propertyTypeRepository.findByCodeIgnoreCase(code).isPresent()
                || propertyTypeRepository.findByNomFrIgnoreCase(nomFr).isPresent()) {
            throw new BusinessException(
                    ErrorCode.CONFLICT,
                    "Un type de bien portant ce nom existe déjà",
                    "يوجد نوع عقار بهذا الاسم بالفعل",
                    Map.of("nom_fr", List.of("Type de bien déjà existant"))
            );
        }

        PropertyType saved = propertyTypeRepository.save(PropertyType.builder()
                .code(code)
                .nomFr(nomFr)
                .nomAr(nomAr)
                .icone(dto.icone() != null ? dto.icone().trim() : null)
                .actif(dto.actif() == null || dto.actif())
                .build());

        auditService.record(adminId, adminRole, "PROPERTY_TYPE_CREATE", "type_bien", saved.getId(),
                Map.of("code", code, "nom_fr", nomFr, "nom_ar", nomAr));

        return PropertyTypeDto.fromEntity(saved);
    }

    @Transactional
    public PropertyTypeDto updateType(UUID adminId, String adminRole, UUID id, PropertyTypeRequestDto dto) {
        PropertyType entity = propertyTypeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.NOT_FOUND,
                        "Type de bien introuvable",
                        "نوع العقار غير موجود"
                ));

        String nomFr = dto.nomFr().trim();
        String nomAr = dto.nomAr().trim();
        if (propertyTypeRepository.existsByNomFrIgnoreCaseAndIdNot(nomFr, id)) {
            throw new BusinessException(
                    ErrorCode.CONFLICT,
                    "Un autre type de bien porte déjà ce nom",
                    "يوجد نوع عقار آخر بهذا الاسم بالفعل",
                    Map.of("nom_fr", List.of("Nom déjà utilisé"))
            );
        }

        entity.setNomFr(nomFr);
        entity.setNomAr(nomAr);
        if (dto.icone() != null) {
            entity.setIcone(dto.icone().trim());
        }
        if (dto.actif() != null) {
            entity.setActif(dto.actif());
        }

        PropertyType saved = propertyTypeRepository.save(entity);

        auditService.record(adminId, adminRole, "PROPERTY_TYPE_UPDATE", "type_bien", saved.getId(),
                Map.of("code", saved.getCode(), "nom_fr", nomFr, "actif", saved.isActif()));

        return PropertyTypeDto.fromEntity(saved);
    }

    @Transactional
    public void deleteType(UUID adminId, String adminRole, UUID id) {
        PropertyType entity = propertyTypeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.NOT_FOUND,
                        "Type de bien introuvable",
                        "نوع العقار غير موجود"
                ));

        long usages = bienRepository.countByTypeIgnoreCaseAndEstArchiveFalse(entity.getCode());
        if (usages > 0) {
            throw new BusinessException(
                    ErrorCode.CONFLICT,
                    "Impossible de supprimer ce type de bien car " + usages + " annonce(s) l'utilisent. Désactivez-le plutôt.",
                    "لا يمكن حذف نوع العقار هذا لأنه مستخدم في إعلانات نشطة"
            );
        }

        String code = entity.getCode();
        propertyTypeRepository.delete(entity);

        auditService.record(adminId, adminRole, "PROPERTY_TYPE_DELETE", "type_bien", id,
                Map.of("code", code));
    }

    private String toSlug(String input) {
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        String slug = normalized.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
        return slug.isEmpty() ? "type_" + UUID.randomUUID().toString().substring(0, 8) : slug;
    }
}
