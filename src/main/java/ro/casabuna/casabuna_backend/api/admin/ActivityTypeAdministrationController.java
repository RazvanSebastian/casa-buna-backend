package ro.casabuna.casabuna_backend.api.admin;

import lombok.AllArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.*;
import ro.casabuna.casabuna_backend.model.dto.activity.ActivityTypeResponseDto;
import ro.casabuna.casabuna_backend.model.dto.activity.CreateActivityTypeDto;
import ro.casabuna.casabuna_backend.model.dto.activity.UpdateActivityTypeDto;
import ro.casabuna.casabuna_backend.model.query.PageQuery;
import ro.casabuna.casabuna_backend.service.admin.ActivityTypeAdministrationService;

@RestController
@RequestMapping("/api/admin/activity-types")
@AllArgsConstructor
public class ActivityTypeAdministrationController {

    private final ActivityTypeAdministrationService activityTypeAdministrationService;

    @PostMapping
    public ActivityTypeResponseDto create(@RequestBody CreateActivityTypeDto dto) {
        return activityTypeAdministrationService.create(dto);
    }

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

    @PutMapping("/{id}")
    public ActivityTypeResponseDto update(@PathVariable Long id, @RequestBody UpdateActivityTypeDto dto) {
        return activityTypeAdministrationService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        activityTypeAdministrationService.delete(id);
    }
}
