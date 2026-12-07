package mr.foncier_api.service;

import lombok.RequiredArgsConstructor;
import mr.foncier_api.dto.city.CityDto;
import mr.foncier_api.dto.city.CityRequestDto;
import mr.foncier_api.entity.Ville;
import mr.foncier_api.exception.BusinessException;
import mr.foncier_api.exception.ErrorCode;
import mr.foncier_api.repository.VilleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service métier de gestion des villes bilingues FR/AR (§4).
 */
@Service
@RequiredArgsConstructor
public class CityService {

    private final VilleRepository villeRepository;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public List<CityDto> listPublicCities() {
        return villeRepository.findByActifTrueOrderByNomFrAsc().stream()
                .map(CityDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CityDto> listAllCities() {
        return villeRepository.findAllByOrderByNomFrAsc().stream()
                .map(CityDto::fromEntity)
                .toList();
    }

    @Transactional
    public CityDto createCity(UUID adminId, String adminRole, CityRequestDto dto) {
        String nomFr = dto.nomFr().trim();
        String nomAr = dto.nomAr().trim();

        if (villeRepository.existsByNomFrIgnoreCase(nomFr)) {
            throw new BusinessException(
                    ErrorCode.CONFLICT,
                    "Une ville portant ce nom existe déjà",
                    "توجد مدينة بهذا الاسم بالفعل",
                    Map.of("nom_fr", List.of("Nom déjà utilisé"))
            );
        }

        Ville saved = villeRepository.save(Ville.builder()
                .nomFr(nomFr)
                .nomAr(nomAr)
                .actif(dto.actif() == null || dto.actif())
                .build());

        auditService.record(adminId, adminRole, "CITY_CREATE", "ville", saved.getId(),
                Map.of("nom_fr", nomFr, "nom_ar", nomAr));

        return CityDto.fromEntity(saved);
    }

    @Transactional
    public CityDto updateCity(UUID adminId, String adminRole, UUID id, CityRequestDto dto) {
        Ville ville = villeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.NOT_FOUND,
                        "Ville introuvable",
                        "المدينة غير موجودة"
                ));

        String nomFr = dto.nomFr().trim();
        String nomAr = dto.nomAr().trim();
        if (villeRepository.existsByNomFrIgnoreCaseAndIdNot(nomFr, id)) {
            throw new BusinessException(
                    ErrorCode.CONFLICT,
                    "Une autre ville porte déjà ce nom",
                    "توجد مدينة أخرى بهذا الاسم بالفعل",
                    Map.of("nom_fr", List.of("Nom déjà utilisé"))
            );
        }

        ville.setNomFr(nomFr);
        ville.setNomAr(nomAr);
        if (dto.actif() != null) {
            ville.setActif(dto.actif());
        }
        Ville saved = villeRepository.save(ville);

        auditService.record(adminId, adminRole, "CITY_UPDATE", "ville", saved.getId(),
                Map.of("nom_fr", nomFr, "nom_ar", nomAr, "actif", saved.isActif()));

        return CityDto.fromEntity(saved);
    }

    @Transactional
    public void deleteCity(UUID adminId, String adminRole, UUID id) {
        Ville ville = villeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.NOT_FOUND,
                        "Ville introuvable",
                        "المدينة غير موجودة"
                ));

        String nomFr = ville.getNomFr();
        villeRepository.delete(ville);

        auditService.record(adminId, adminRole, "CITY_DELETE", "ville", id,
                Map.of("nom_fr", nomFr));
    }

    @Transactional(readOnly = true)
    public String resolveVilleAr(String nomFr) {
        if (nomFr == null || nomFr.isBlank()) {
            return null;
        }
        return villeRepository.findByNomFrIgnoreCase(nomFr.trim())
                .map(Ville::getNomAr)
                .orElse(null);
    }
}
