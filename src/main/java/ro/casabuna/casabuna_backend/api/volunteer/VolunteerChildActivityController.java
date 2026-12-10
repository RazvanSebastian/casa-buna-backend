package ro.casabuna.casabuna_backend.api.volunteer;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import ro.casabuna.casabuna_backend.access.CurrentUser;
import ro.casabuna.casabuna_backend.model.dto.activity.ChildActivityCreateResponseDto;
import ro.casabuna.casabuna_backend.model.dto.activity.ChildActivityCancelResponseDto;
import ro.casabuna.casabuna_backend.model.dto.activity.ChildActivityHistoryResponseDto;
import ro.casabuna.casabuna_backend.model.dto.activity.CreateChildActivityDto;
import ro.casabuna.casabuna_backend.model.dto.team.member.TeamChildDto;
import ro.casabuna.casabuna_backend.service.volunteer.VolunteerChildActivityService;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/volunteer/child-activity")
@AllArgsConstructor
public class VolunteerChildActivityController {

    private final VolunteerChildActivityService volunteerChildActivityService;
    private final CurrentUser currentUser;

    @PostMapping
    public ChildActivityCreateResponseDto create(@Valid @RequestBody CreateChildActivityDto dto) {
        return volunteerChildActivityService.create(dto, currentUser.get().id());
    }

    @GetMapping("/history")
    public ChildActivityHistoryResponseDto findHistory(
            @RequestParam Long childId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth month
    ) {
        return volunteerChildActivityService.findHistory(childId, month, currentUser.get().id());
    }

    @GetMapping("/assigned-children")
    public List<TeamChildDto> findAssignedChildren() {
        return volunteerChildActivityService.findAssignedChildren(currentUser.get().id());
    }

    @DeleteMapping("/{id}/child/{childId}")
    public ChildActivityCancelResponseDto cancel(@PathVariable Long id, @PathVariable Long childId) {
        return volunteerChildActivityService.cancel(id, currentUser.get().id(), childId);
    }
}
