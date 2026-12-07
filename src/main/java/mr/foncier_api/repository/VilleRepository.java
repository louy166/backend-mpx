package mr.foncier_api.repository;

import mr.foncier_api.entity.Ville;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VilleRepository extends JpaRepository<Ville, UUID> {

    List<Ville> findAllByOrderByNomFrAsc();

    List<Ville> findByActifTrueOrderByNomFrAsc();

    Optional<Ville> findByNomFrIgnoreCase(String nomFr);

    boolean existsByNomFrIgnoreCase(String nomFr);

    boolean existsByNomFrIgnoreCaseAndIdNot(String nomFr, UUID id);
}
