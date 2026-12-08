package ro.casabuna.casabuna_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import ro.casabuna.casabuna_backend.model.entity.activity.PointsTransactionEntity;

@Repository
public interface PointsTransactionRepository extends JpaRepository<PointsTransactionEntity, Long>, JpaSpecificationExecutor<PointsTransactionEntity> {
}
