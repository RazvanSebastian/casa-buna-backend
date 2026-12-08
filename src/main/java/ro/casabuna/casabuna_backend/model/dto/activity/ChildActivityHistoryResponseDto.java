package ro.casabuna.casabuna_backend.model.dto.activity;

import java.util.List;

public record ChildActivityHistoryResponseDto(
        List<ChildActivityResponseDto> activities,
        Integer totalAccumulatedPoints
) {
}
