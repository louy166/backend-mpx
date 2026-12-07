package mr.foncier_api.service.admin;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import mr.foncier_api.dto.admin.TitreFoncierDto;
import mr.foncier_api.dto.common.PageResponse;
import mr.foncier_api.entity.Bien;
import mr.foncier_api.entity.Document;
import mr.foncier_api.enums.CategorieDocument;
import mr.foncier_api.enums.TypeTitreFoncier;
import mr.foncier_api.exception.BusinessException;
import mr.foncier_api.exception.ErrorCode;
import mr.foncier_api.repository.BienRepository;
import mr.foncier_api.repository.DocumentRepository;
import mr.foncier_api.service.CityService;
import mr.foncier_api.service.FileStorageService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Service admin de consultation des titres fonciers enregistrés (§10).
 */
@Service
@RequiredArgsConstructor
public class AdminTitreFoncierService {

    private final BienRepository bienRepository;
    private final DocumentRepository documentRepository;
    private final FileStorageService fileStorageService;
    private final CityService cityService;

    @Transactional(readOnly = true)
    public PageResponse<TitreFoncierDto> listTitresFonciers(String typeTitre, String q, int page, int perPage) {
        int safePage = Math.max(1, page);
        int safePerPage = Math.min(100, Math.max(1, perPage));
        PageRequest pageable = PageRequest.of(safePage - 1, safePerPage, Sort.by(Sort.Direction.DESC, "creeLe"));

        TypeTitreFoncier parsedType = (typeTitre != null && !typeTitre.isBlank()) ? parseTypeTitre(typeTitre) : null;

        Specification<Bien> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isFalse(root.get("estArchive")));
            predicates.add(cb.isNotNull(root.get("titreFoncier")));
            predicates.add(cb.notEqual(cb.trim(root.get("titreFoncier")), ""));

            if (parsedType != null) {
                predicates.add(cb.equal(root.get("typeTitre"), parsedType));
            }
            if (q != null && !q.isBlank()) {
                String pattern = "%" + q.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("titreFoncier")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("titre"), "")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("reference"), "")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Bien> result = bienRepository.findAll(spec, pageable);
        return PageResponse.from(result.map(this::toDto));
    }

    @Transactional(readOnly = true)
    public TitreFoncierDto getByReference(String reference) {
        if (reference == null || reference.isBlank()) {
            throw new BusinessException(
                    ErrorCode.VALIDATION_ERROR,
                    "La référence du titre foncier est requise",
                    "مرجع السند العقاري مطلوب"
            );
        }
        List<Bien> matches = bienRepository.findByTitreFoncierIgnoreCaseAndEstArchiveFalse(reference.trim());
        if (matches.isEmpty()) {
            throw new BusinessException(
                    ErrorCode.NOT_FOUND,
                    "Titre foncier introuvable : " + reference,
                    "السند العقاري غير موجود"
            );
        }
        return toDto(matches.get(0));
    }

    private TitreFoncierDto toDto(Bien bien) {
        List<Document> docs = documentRepository.findByBienIdAndEstArchiveFalseOrderByDeposeLeDesc(bien.getId())
                .stream()
                .filter(d -> d.getCategorie() == CategorieDocument.titre_foncier)
                .toList();
        String villeAr = (bien.getVilleAr() != null && !bien.getVilleAr().isBlank())
                ? bien.getVilleAr()
                : cityService.resolveVilleAr(bien.getVille());
        return TitreFoncierDto.fromEntity(bien, docs, doc -> fileStorageService.buildPublicUrl(doc.getCleStockage()), villeAr);
    }

    private TypeTitreFoncier parseTypeTitre(String raw) {
        try {
            return TypeTitreFoncier.valueOf(raw.trim().toLowerCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessException(
                    ErrorCode.VALIDATION_ERROR,
                    "Type de titre foncier invalide : " + raw,
                    "نوع السند العقاري غير صالح",
                    Map.of("type_titre", List.of("Valeurs acceptées: titre_foncier, permis_occuper, concession, autre"))
            );
        }
    }
}
