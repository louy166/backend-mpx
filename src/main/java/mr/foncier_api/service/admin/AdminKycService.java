package mr.foncier_api.service.admin;

import lombok.RequiredArgsConstructor;
import mr.foncier_api.dto.admin.AdminKycDecisionRequestDto;
import mr.foncier_api.dto.admin.AdminKycDetailDto;
import mr.foncier_api.dto.common.PageResponse;
import mr.foncier_api.entity.Document;
import mr.foncier_api.entity.Utilisateur;
import mr.foncier_api.enums.CategorieDocument;
import mr.foncier_api.enums.StatutKyc;
import mr.foncier_api.enums.StatutVerificationDocument;
import mr.foncier_api.exception.BusinessException;
import mr.foncier_api.exception.ErrorCode;
import mr.foncier_api.repository.DocumentRepository;
import mr.foncier_api.repository.UtilisateurRepository;
import mr.foncier_api.service.AuditService;
import mr.foncier_api.service.NotificationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service admin de modération KYC (§6).
 */
@Service
@RequiredArgsConstructor
public class AdminKycService {

    private final UtilisateurRepository utilisateurRepository;
    private final DocumentRepository documentRepository;
    private final NotificationService notificationService;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public PageResponse<AdminKycDetailDto> listKycSubmissions(String statutFilter, int page, int perPage) {
        int safePage = Math.max(1, page);
        int safePerPage = Math.min(100, Math.max(1, perPage));
        PageRequest pageable = PageRequest.of(safePage - 1, safePerPage);

        Page<Utilisateur> result;
        if (statutFilter != null && !statutFilter.isBlank()) {
            StatutKyc statut = parseStatutFilter(statutFilter);
            result = utilisateurRepository.findByStatutKycAndEstArchiveFalseOrderByKycSoumisLeDesc(statut, pageable);
        } else {
            result = utilisateurRepository.findByStatutKycNotAndEstArchiveFalseOrderByKycSoumisLeDesc(
                    StatutKyc.non_verifie,
                    pageable
            );
        }

        return PageResponse.from(result.map(AdminKycDetailDto::fromEntity));
    }

    @Transactional(readOnly = true)
    public AdminKycDetailDto getKycDetail(UUID userId) {
        Utilisateur user = utilisateurRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.NOT_FOUND,
                        "Utilisateur introuvable",
                        "المستخدم غير موجود"
                ));
        return AdminKycDetailDto.fromEntity(user);
    }

    @Transactional
    public AdminKycDetailDto reviewKyc(UUID adminId, String adminRole, UUID userId, AdminKycDecisionRequestDto dto) {
        Utilisateur user = utilisateurRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.NOT_FOUND,
                        "Utilisateur introuvable",
                        "المستخدم غير موجود"
                ));

        String decision = dto.statut().trim().toLowerCase();
        if (!"approuve".equals(decision) && !"refuse".equals(decision)) {
            throw new BusinessException(
                    ErrorCode.VALIDATION_ERROR,
                    "Décision KYC invalide : " + dto.statut(),
                    "قرار KYC غير صالح",
                    Map.of("statut", List.of("Valeurs acceptées: approuve, refuse"))
            );
        }

        if ("refuse".equals(decision) && (dto.motifRefus() == null || dto.motifRefus().isBlank())) {
            throw new BusinessException(
                    ErrorCode.VALIDATION_ERROR,
                    "Le motif de refus est obligatoire en cas de rejet KYC",
                    "سبب الرفض مطلوب عند رفض التحقق من الهوية",
                    Map.of("motif_refus", List.of("Ce champ est requis lors d'un refus"))
            );
        }

        boolean approved = "approuve".equals(decision);
        user.setKycVerifie(approved);
        user.setStatutKyc(approved ? StatutKyc.approuve : StatutKyc.refuse);
        user.setKycMotifRefus(approved ? null : dto.motifRefus().trim());
        user.setKycVerifieLe(Instant.now());
        user.setKycVerifiePar(adminId);

        Utilisateur saved = utilisateurRepository.save(user);

        List<Document> userDocs = documentRepository.findByUtilisateurId(userId);
        StatutVerificationDocument docStatus = approved
                ? StatutVerificationDocument.valide
                : StatutVerificationDocument.rejete;
        for (Document doc : userDocs) {
            if (doc.getCategorie() == CategorieDocument.piece_identite) {
                doc.setStatutVerification(docStatus);
                documentRepository.save(doc);
            }
        }

        notificationService.createNotification(
                saved,
                approved ? "Vérification KYC approuvée" : "Vérification KYC refusée",
                approved
                        ? "Votre identité a été vérifiée avec succès. Vous pouvez désormais publier vos biens immobiliers."
                        : "Votre demande KYC a été refusée. Motif : " + saved.getKycMotifRefus(),
                "kyc",
                Map.of("statut", saved.getStatutKyc().name())
        );

        Map<String, Object> auditDetails = new LinkedHashMap<>();
        auditDetails.put("statut", saved.getStatutKyc().name());
        if (saved.getKycMotifRefus() != null) {
            auditDetails.put("motif_refus", saved.getKycMotifRefus());
        }
        auditService.record(
                adminId,
                adminRole,
                approved ? "KYC_APPROVE" : "KYC_REJECT",
                "utilisateur",
                userId,
                auditDetails
        );

        return AdminKycDetailDto.fromEntity(saved);
    }

    private StatutKyc parseStatutFilter(String raw) {
        try {
            return StatutKyc.valueOf(raw.trim().toLowerCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessException(
                    ErrorCode.VALIDATION_ERROR,
                    "Statut KYC invalide : " + raw,
                    "حالة KYC غير صالحة",
                    Map.of("statut", List.of("Valeurs acceptées: en_attente, approuve, refuse"))
            );
        }
    }
}
