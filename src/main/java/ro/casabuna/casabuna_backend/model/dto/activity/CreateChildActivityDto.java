package ro.casabuna.casabuna_backend.model.dto.activity;

import java.time.LocalDateTime;

public record CreateChildActivityDto(
        Long childId,
        Long teamId,
        Long activityTypeId,
        LocalDateTime completedAt,
        String notes
) {
}
