package ro.casabuna.casabuna_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import ro.casabuna.casabuna_backend.model.entity.activity.ActivityTypeEntity;

import java.util.List;

@Repository
public interface ActivityTypeRepository extends JpaRepository<ActivityTypeEntity, Long>, JpaSpecificationExecutor<ActivityTypeEntity> {

    List<ActivityTypeEntity> findAllByIsActiveTrueOrderByNameAscIdAsc();
}
