package ro.casabuna.casabuna_backend.model.dto.activity;

public record CreateActivityTypeDto(
        String name,
        String description,
        Integer pointsPerCompletion,
        Integer maxAccumulatedActivities,
        AccumulationPeriod accumulationPeriod,
        Boolean isActive
) {
}
