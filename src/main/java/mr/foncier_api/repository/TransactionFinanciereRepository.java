package mr.foncier_api.repository;

import mr.foncier_api.entity.TransactionFinanciere;
import mr.foncier_api.enums.SensTransaction;
import mr.foncier_api.enums.StatutTransactionFinanciere;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Repository
public interface TransactionFinanciereRepository extends JpaRepository<TransactionFinanciere, UUID> {

    @EntityGraph(attributePaths = {"bien"})
    Page<TransactionFinanciere> findByTiersIdAndEstArchiveFalseOrderByCreeLeDesc(UUID tiersId, Pageable pageable);

    @Query("""
            SELECT COALESCE(SUM(t.montantTtc), 0)
            FROM TransactionFinanciere t
            WHERE t.estArchive = false
              AND t.statut = :statut
              AND t.sens = :sens
              AND t.creeLe >= :since
            """)
    BigDecimal sumMontantTtcSince(
            @Param("statut") StatutTransactionFinanciere statut,
            @Param("sens") SensTransaction sens,
            @Param("since") Instant since
    );

    @Query(value = "SELECT nextval('public.seq_transaction_reference')", nativeQuery = true)
    Long getNextReferenceSequenceValue();
}
