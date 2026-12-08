package ro.casabuna.casabuna_backend.model.dto.activity;

import ro.casabuna.casabuna_backend.model.dto.AuditableDto;

import java.time.LocalDateTime;

public record ChildActivityResponseDto(
        Long id,
        Long childId,
        Long volunteerId,
        Long activityTypeId,
        String activityTypeName,
        Long teamId,
        LocalDateTime completedAt,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long createdByUserId,
        Long lastModifiedByUserId
) implements AuditableDto {
}
