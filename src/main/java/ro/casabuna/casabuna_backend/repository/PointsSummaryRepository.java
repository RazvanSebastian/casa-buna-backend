package ro.casabuna.casabuna_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import ro.casabuna.casabuna_backend.model.entity.activity.PointsSummaryEntity;

import java.util.Optional;

@Repository
public interface PointsSummaryRepository extends JpaRepository<PointsSummaryEntity, Long>, JpaSpecificationExecutor<PointsSummaryEntity> {

    Optional<PointsSummaryEntity> findByChildId(Long childId);
}
