package ro.casabuna.casabuna_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ro.casabuna.casabuna_backend.model.entity.activity.ChildActivityEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ChildActivityRepository extends JpaRepository<ChildActivityEntity, Long>, JpaSpecificationExecutor<ChildActivityEntity> {

    @Query("""
            SELECT COUNT(ca) FROM ChildActivityEntity ca
            WHERE ca.child.id = :childId
              AND ca.activityType.id = :activityTypeId
              AND ca.status = ro.casabuna.casabuna_backend.model.dto.activity.ChildActivityStatus.ACTIVE
              AND ca.completedAt >= :startDate
              AND ca.completedAt < :endDate
            """)
    long countActiveByChildIdAndActivityTypeIdAndCompletedAtBetween(
            @Param("childId") Long childId,
            @Param("activityTypeId") Long activityTypeId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    @Query("""
            SELECT ca FROM ChildActivityEntity ca
            JOIN FETCH ca.activityType
            WHERE ca.id = :id
              AND ca.child.id = :childId
              AND ca.volunteer.id = :volunteerId
              AND ca.status = ro.casabuna.casabuna_backend.model.dto.activity.ChildActivityStatus.ACTIVE
            """)
    Optional<ChildActivityEntity> findActiveByIdAndVolunteerIdAndChildId(
            @Param("id") Long id,
            @Param("volunteerId") Long volunteerId,
            @Param("childId") Long childId
    );

    @Query("""
            SELECT ca FROM ChildActivityEntity ca
            JOIN FETCH ca.activityType
            WHERE ca.child.id = :childId
              AND ca.volunteer.id = :volunteerId
              AND ca.completedAt >= :startDate
              AND ca.completedAt < :endDate
            ORDER BY ca.completedAt ASC, ca.id ASC
            """)
    List<ChildActivityEntity> findAllByChildIdAndVolunteerIdAndCompletedAtBetween(
            @Param("childId") Long childId,
            @Param("volunteerId") Long volunteerId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}
