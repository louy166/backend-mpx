package mr.foncier_api.repository;

import mr.foncier_api.entity.core.Deverrouillage;
import mr.foncier_api.enums.NiveauDeverrouillage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface DeverrouillageRepository extends JpaRepository<Deverrouillage, UUID> {

    boolean existsByBienIdAndUtilisateurIdAndNiveau(
            UUID bienId,
            UUID utilisateurId,
            NiveauDeverrouillage niveau
    );
}
