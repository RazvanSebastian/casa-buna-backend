package ro.casabuna.casabuna_backend.model.dto.activity;

public record ChildActivityCreateResponseDto(
        ChildActivityResponseDto activity,
        Integer totalAccumulatedPoints
) {
}
