package mr.foncier_api.repository;

import mr.foncier_api.entity.GroupeFavori;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GroupeFavoriRepository extends JpaRepository<GroupeFavori, UUID> {

    List<GroupeFavori> findByUtilisateurIdOrderByCreeLeDesc(UUID utilisateurId);

    Optional<GroupeFavori> findByIdAndUtilisateurId(UUID id, UUID utilisateurId);

    boolean existsByUtilisateurIdAndNomIgnoreCase(UUID utilisateurId, String nom);

    boolean existsByUtilisateurIdAndNomIgnoreCaseAndIdNot(UUID utilisateurId, String nom, UUID id);
}
