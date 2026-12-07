package mr.foncier_api.repository;

import mr.foncier_api.entity.Agent;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AgentRepository extends JpaRepository<Agent, UUID>, JpaSpecificationExecutor<Agent> {

    @Override
    @EntityGraph(attributePaths = {"utilisateur"})
    Optional<Agent> findById(UUID id);

    @EntityGraph(attributePaths = {"utilisateur"})
    Optional<Agent> findByUtilisateurId(UUID utilisateurId);

    boolean existsByUtilisateurId(UUID utilisateurId);
}
