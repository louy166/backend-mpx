package mr.foncier_api.repository;

import mr.foncier_api.entity.Bien;
import mr.foncier_api.enums.StatutBien;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BienRepository extends JpaRepository<Bien, UUID>, JpaSpecificationExecutor<Bien>, BienRepositoryCustom {

    @EntityGraph(attributePaths = {"proprietaire", "typeBienRef"})
    Optional<Bien> findByIdAndEstArchiveFalse(UUID id);

    @EntityGraph(attributePaths = {"proprietaire", "typeBienRef"})
    Page<Bien> findByProprietaireIdAndEstArchiveFalseOrderByCreeLeDesc(UUID proprietaireId, Pageable pageable);

    @EntityGraph(attributePaths = {"proprietaire", "typeBienRef"})
    Page<Bien> findByProprietaireIdAndStatutAndEstArchiveFalseOrderByCreeLeDesc(
            UUID proprietaireId,
            StatutBien statut,
            Pageable pageable
    );

    long countByEstArchiveFalse();

    long countByStatutAndEstArchiveFalse(StatutBien statut);

    long countByStatutInAndEstArchiveFalse(Collection<StatutBien> statuts);

    long countByProprietaireIdAndEstArchiveFalse(UUID proprietaireId);

    long countByTypeIgnoreCaseAndEstArchiveFalse(String type);

    @EntityGraph(attributePaths = {"proprietaire", "typeBienRef"})
    @Query("SELECT b FROM Bien b WHERE b.estArchive = false AND b.titreFoncier IS NOT NULL AND TRIM(b.titreFoncier) <> '' ORDER BY b.creeLe DESC")
    Page<Bien> findWithTitreFoncier(Pageable pageable);

    @EntityGraph(attributePaths = {"proprietaire", "typeBienRef"})
    List<Bien> findByTitreFoncierIgnoreCaseAndEstArchiveFalse(String titreFoncier);

    @Query(value = "SELECT nextval('public.seq_bien_reference')", nativeQuery = true)
    Long getNextReferenceSequenceValue();

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Bien b SET b.vues = b.vues + 1 WHERE b.id = :id")
    void incrementVues(@Param("id") UUID id);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Bien b SET b.deverrouillages = b.deverrouillages + 1 WHERE b.id = :id")
    void incrementDeverrouillages(@Param("id") UUID id);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Bien b SET b.favoris = b.favoris + 1 WHERE b.id = :id")
    void incrementFavoris(@Param("id") UUID id);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Bien b SET b.favoris = CASE WHEN b.favoris > 0 THEN b.favoris - 1 ELSE 0 END WHERE b.id = :id")
    void decrementFavoris(@Param("id") UUID id);
}
