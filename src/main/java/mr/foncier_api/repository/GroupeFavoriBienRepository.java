package mr.foncier_api.repository;

import mr.foncier_api.entity.GroupeFavoriBien;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GroupeFavoriBienRepository extends JpaRepository<GroupeFavoriBien, UUID> {

    boolean existsByGroupeIdAndBienId(UUID groupeId, UUID bienId);

    Optional<GroupeFavoriBien> findByGroupeIdAndBienId(UUID groupeId, UUID bienId);

    long countByGroupeIdAndBienEstArchiveFalse(UUID groupeId);

    void deleteByGroupeId(UUID groupeId);

    @Query("""
            SELECT gfb.groupe.id, COUNT(gfb)
            FROM GroupeFavoriBien gfb
            WHERE gfb.groupe.id IN :groupeIds AND gfb.bien.estArchive = false
            GROUP BY gfb.groupe.id
            """)
    List<Object[]> countActiveBiensByGroupeIds(@Param("groupeIds") Collection<UUID> groupeIds);
}
