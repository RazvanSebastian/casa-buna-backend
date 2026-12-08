package ro.casabuna.casabuna_backend.model.entity.activity;

import jakarta.persistence.*;
import lombok.*;
import ro.casabuna.casabuna_backend.model.entity.BaseEntity;
import ro.casabuna.casabuna_backend.model.entity.UserEntity;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "points_summaries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PointsSummaryEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @SequenceGenerator(name = "points_summaries_seq", sequenceName = "points_summaries_seq", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "child_id", nullable = false, unique = true)
    private UserEntity child;

    @Column(name = "total_points", nullable = false)
    private Integer totalPoints;

    @Column(name = "last_calculated_at", nullable = false)
    private LocalDateTime lastCalculatedAt;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PointsSummaryEntity other)) return false;
        return getId() != null && getId().equals(other.getId());
    }

    @Override
    public int hashCode() {
        return PointsSummaryEntity.class.hashCode();
    }
}
