package ro.casabuna.casabuna_backend.model.dto.activity;

import ro.casabuna.casabuna_backend.model.dto.AuditableDto;

import java.time.LocalDateTime;

public record ActivityTypeResponseDto(
        Long id,
        String name,
        String description,
        Integer pointsPerCompletion,
        Integer maxAccumulatedActivities,
        AccumulationPeriod accumulationPeriod,
        Boolean isActive,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long createdByUserId,
        Long lastModifiedByUserId
) implements AuditableDto {
}
