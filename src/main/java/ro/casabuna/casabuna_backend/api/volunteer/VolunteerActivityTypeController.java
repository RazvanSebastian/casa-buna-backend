package ro.casabuna.casabuna_backend.api.volunteer;

import lombok.AllArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.*;
import ro.casabuna.casabuna_backend.model.dto.activity.ActivityTypeResponseDto;
import ro.casabuna.casabuna_backend.model.query.PageQuery;
import ro.casabuna.casabuna_backend.service.admin.ActivityTypeAdministrationService;

import java.util.List;

@RestController
@RequestMapping("/api/volunteer/activity-types")
@AllArgsConstructor
public class VolunteerActivityTypeController {

    private final ActivityTypeAdministrationService activityTypeAdministrationService;

    @GetMapping("/{id}")
    public ActivityTypeResponseDto findById(@PathVariable Long id) {
        return activityTypeAdministrationService.findById(id);
    }

    @GetMapping
    public PagedModel<ActivityTypeResponseDto> findAll(
            @ModelAttribute PageQuery pageQuery,
            @RequestParam(required = false) String name
    ) {
        return activityTypeAdministrationService.findAll(pageQuery, name);
    }

    @GetMapping("/available")
    public List<ActivityTypeResponseDto> findAllAvailable() {
        return activityTypeAdministrationService.findAllAvailable();
    }
}
