package ro.casabuna.casabuna_backend.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ro.casabuna.casabuna_backend.model.entity.activity.PointsSummaryEntity;

import java.util.Optional;

@Repository
public interface PointsSummaryRepository extends JpaRepository<PointsSummaryEntity, Long>, JpaSpecificationExecutor<PointsSummaryEntity> {

    Optional<PointsSummaryEntity> findByChildId(Long childId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT summary FROM PointsSummaryEntity summary WHERE summary.child.id = :childId")
    Optional<PointsSummaryEntity> findByChildIdForUpdate(@Param("childId") Long childId);
}
