package ro.casabuna.casabuna_backend.model.dto.activity;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CreateChildActivityDto(
        @NotNull(message = "Child id is required")
        @Positive(message = "Child id must be positive")
        Long childId,

        @NotNull(message = "Activity type id is required")
        @Positive(message = "Activity type id must be positive")
        Long activityTypeId,

        @NotNull(message = "Completed at is required")
        @PastOrPresent(message = "Completed at cannot be in the future")
        LocalDateTime completedAt,

        @Size(max = 255, message = "Notes must not exceed 255 characters")
        String notes
) {
}
