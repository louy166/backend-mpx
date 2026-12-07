package mr.foncier_api.repository;

import mr.foncier_api.entity.Utilisateur;
import mr.foncier_api.enums.StatutKyc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, UUID>, JpaSpecificationExecutor<Utilisateur> {

    @EntityGraph(attributePaths = {"roleRef"})
    Optional<Utilisateur> findByTelephone(String telephone);

    @EntityGraph(attributePaths = {"roleRef"})
    Optional<Utilisateur> findByEmail(String email);

    @EntityGraph(attributePaths = {"roleRef"})
    Optional<Utilisateur> findByEmailIgnoreCase(String email);

    @Override
    @EntityGraph(attributePaths = {"roleRef"})
    Optional<Utilisateur> findById(UUID id);

    boolean existsByTelephone(String telephone);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, UUID id);

    long countByEstArchiveFalse();

    long countByStatutKycAndEstArchiveFalse(StatutKyc statutKyc);

    long countByRoleIgnoreCaseAndEstArchiveFalse(String role);

    long countByRoleRefIdAndEstArchiveFalse(UUID roleRefId);

    Page<Utilisateur> findByStatutKycAndEstArchiveFalseOrderByKycSoumisLeDesc(StatutKyc statutKyc, Pageable pageable);

    Page<Utilisateur> findByStatutKycNotAndEstArchiveFalseOrderByKycSoumisLeDesc(StatutKyc excludedStatut, Pageable pageable);
}
