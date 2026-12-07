package mr.foncier_api.service.admin;

import lombok.RequiredArgsConstructor;
import mr.foncier_api.dto.admin.AdminDashboardStatsDto;
import mr.foncier_api.enums.SensTransaction;
import mr.foncier_api.enums.StatutAbonnement;
import mr.foncier_api.enums.StatutBien;
import mr.foncier_api.enums.StatutKyc;
import mr.foncier_api.enums.StatutTransactionFinanciere;
import mr.foncier_api.repository.AbonnementRepository;
import mr.foncier_api.repository.BienRepository;
import mr.foncier_api.repository.TransactionFinanciereRepository;
import mr.foncier_api.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

/**
 * Service de statistiques globales du tableau de bord admin (§A).
 */
@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private final UtilisateurRepository utilisateurRepository;
    private final BienRepository bienRepository;
    private final AbonnementRepository abonnementRepository;
    private final TransactionFinanciereRepository transactionFinanciereRepository;

    @Transactional(readOnly = true)
    public AdminDashboardStatsDto getGlobalStats() {
        long totalUsers = utilisateurRepository.countByEstArchiveFalse();
        long totalProperties = bienRepository.countByEstArchiveFalse();
        long activeSubscriptions = abonnementRepository.countByStatutAndDateFinGreaterThanEqual(
                StatutAbonnement.actif,
                LocalDate.now()
        );

        Instant startOfMonth = LocalDate.now(ZoneOffset.UTC)
                .withDayOfMonth(1)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant();
        BigDecimal revenusMois = transactionFinanciereRepository.sumMontantTtcSince(
                StatutTransactionFinanciere.paye,
                SensTransaction.encaissement,
                startOfMonth
        );
        if (revenusMois == null) {
            revenusMois = BigDecimal.ZERO;
        }

        long kycEnAttente = utilisateurRepository.countByStatutKycAndEstArchiveFalse(StatutKyc.en_attente);
        long annoncesEnAttente = bienRepository.countByStatutInAndEstArchiveFalse(
                List.of(StatutBien.soumis, StatutBien.en_verification)
        );

        return new AdminDashboardStatsDto(
                totalUsers,
                totalProperties,
                activeSubscriptions,
                revenusMois,
                kycEnAttente,
                annoncesEnAttente
        );
    }
}
