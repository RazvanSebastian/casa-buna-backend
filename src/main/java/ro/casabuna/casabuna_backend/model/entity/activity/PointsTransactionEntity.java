package ro.casabuna.casabuna_backend.model.entity.activity;

import jakarta.persistence.*;
import lombok.*;
import ro.casabuna.casabuna_backend.model.entity.UserEntity;
import ro.casabuna.casabuna_backend.model.dto.activity.TransactionType;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "points_transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PointsTransactionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @SequenceGenerator(name = "points_transactions_seq", sequenceName = "points_transactions_seq", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "child_activity_id")
    private ChildActivityEntity childActivity;

    @Column(name = "child_id", nullable = false)
    private Long childId;

    @Column(name = "volunteer_id")
    private Long volunteerId;

    @Column(name = "activity_type_id", nullable = false)
    private Long activityTypeId;

    @Column(name = "team_id")
    private Long teamId;

    @Column(name = "points_awarded", nullable = false)
    private Integer pointsAwarded;

    @Column(name = "transaction_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private TransactionType transactionType;

    @Column(name = "effective_at", nullable = false)
    private LocalDateTime effectiveAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by_user_id", updatable = false)
    private Long createdByUserId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PointsTransactionEntity other)) return false;
        return getId() != null && getId().equals(other.getId());
    }

    @Override
    public int hashCode() {
        return PointsTransactionEntity.class.hashCode();
    }
}
