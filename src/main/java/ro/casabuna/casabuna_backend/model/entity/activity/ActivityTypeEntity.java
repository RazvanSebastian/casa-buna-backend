package ro.casabuna.casabuna_backend.model.entity.activity;

import jakarta.persistence.*;
import lombok.*;
import ro.casabuna.casabuna_backend.model.entity.BaseEntity;
import ro.casabuna.casabuna_backend.model.dto.activity.AccumulationPeriod;

@Entity
@Table(name = "activity_types")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActivityTypeEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @SequenceGenerator(name = "activity_types_seq", sequenceName = "activity_types_seq", allocationSize = 1)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "points_per_completion", nullable = false)
    private Integer pointsPerCompletion;

    // Only applies when accumulationPeriod != NONE. Maximum number of activities that earn points within the accumulation period.
    @Column(name = "max_accumulated_activities")
    private Integer maxAccumulatedActivities;

    @Column(name = "accumulation_period")
    @Enumerated(EnumType.STRING)
    private AccumulationPeriod accumulationPeriod;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ActivityTypeEntity other)) return false;
        return getId() != null && getId().equals(other.getId());
    }

    @Override
    public int hashCode() {
        return ActivityTypeEntity.class.hashCode();
    }
}
