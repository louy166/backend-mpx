package mr.foncier_api.repository;

import mr.foncier_api.entity.PropertyType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PropertyTypeRepository extends JpaRepository<PropertyType, UUID> {

    List<PropertyType> findAllByOrderByNomFrAsc();

    List<PropertyType> findByActifTrueOrderByNomFrAsc();

    Optional<PropertyType> findByCodeIgnoreCase(String code);

    Optional<PropertyType> findByNomFrIgnoreCase(String nomFr);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, UUID id);

    boolean existsByNomFrIgnoreCaseAndIdNot(String nomFr, UUID id);
}
