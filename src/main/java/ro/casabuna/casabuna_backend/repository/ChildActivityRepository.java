package ro.casabuna.casabuna_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ro.casabuna.casabuna_backend.model.entity.activity.ChildActivityEntity;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface ChildActivityRepository extends JpaRepository<ChildActivityEntity, Long>, JpaSpecificationExecutor<ChildActivityEntity> {

    @Query("SELECT COUNT(ca) FROM ChildActivityEntity ca WHERE ca.child.id = :childId AND ca.activityType.id = :activityTypeId AND ca.completedAt >= :startDate")
    long countByChildIdAndActivityTypeIdAndCompletedAtAfter(@Param("childId") Long childId, @Param("activityTypeId") Long activityTypeId, @Param("startDate") LocalDateTime startDate);

    @Query("SELECT ca FROM ChildActivityEntity ca JOIN FETCH ca.activityType WHERE ca.id = :id AND ca.volunteer.id = :volunteerId")
    Optional<ChildActivityEntity> findByIdAndVolunteerId(@Param("id") Long id, @Param("volunteerId") Long volunteerId);
}
