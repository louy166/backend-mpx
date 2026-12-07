package mr.foncier_api.service.admin;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import mr.foncier_api.dto.common.PageResponse;
import mr.foncier_api.dto.property.PropertySummaryDto;
import mr.foncier_api.entity.Bien;
import mr.foncier_api.enums.StatutBien;
import mr.foncier_api.exception.BusinessException;
import mr.foncier_api.exception.ErrorCode;
import mr.foncier_api.repository.BienRepository;
import mr.foncier_api.service.CityService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service admin listant toutes les annonces quel que soit leur statut (§A).
 */
@Service
@RequiredArgsConstructor
public class AdminPropertyService {

    private final BienRepository bienRepository;
    private final CityService cityService;

    @Transactional(readOnly = true)
    public PageResponse<PropertySummaryDto> listAllProperties(
            String status,
            String type,
            String ville,
            UUID ownerId,
            int page,
            int perPage
    ) {
        int safePage = Math.max(1, page);
        int safePerPage = Math.min(100, Math.max(1, perPage));
        PageRequest pageable = PageRequest.of(safePage - 1, safePerPage, Sort.by(Sort.Direction.DESC, "creeLe"));

        StatutBien parsedStatus = (status != null && !status.isBlank()) ? parseStatutBien(status) : null;

        Specification<Bien> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isFalse(root.get("estArchive")));

            if (parsedStatus != null) {
                predicates.add(cb.equal(root.get("statut"), parsedStatus));
            }
            if (type != null && !type.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("type")), type.trim().toLowerCase()));
            }
            if (ville != null && !ville.isBlank()) {
                predicates.add(cb.equal(cb.lower(cb.coalesce(root.get("ville"), "")), ville.trim().toLowerCase()));
            }
            if (ownerId != null) {
                predicates.add(cb.equal(root.get("proprietaire").get("id"), ownerId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Bien> result = bienRepository.findAll(spec, pageable);
        Page<PropertySummaryDto> dtoPage = result.map(b -> {
            String villeAr = (b.getVilleAr() != null && !b.getVilleAr().isBlank())
                    ? b.getVilleAr()
                    : cityService.resolveVilleAr(b.getVille());
            return PropertySummaryDto.fromEntity(b, true, false, null, villeAr);
        });
        return PageResponse.from(dtoPage);
    }

    private StatutBien parseStatutBien(String raw) {
        try {
            return StatutBien.valueOf(raw.trim().toLowerCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessException(
                    ErrorCode.VALIDATION_ERROR,
                    "Statut de bien invalide : " + raw,
                    "حالة العقار غير صالحة",
                    Map.of("status", List.of("Statut inconnu"))
            );
        }
    }
}
