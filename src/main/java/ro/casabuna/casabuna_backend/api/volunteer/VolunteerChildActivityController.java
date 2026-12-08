package ro.casabuna.casabuna_backend.api.volunteer;

import jakarta.websocket.server.PathParam;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ro.casabuna.casabuna_backend.access.CurrentUser;
import ro.casabuna.casabuna_backend.model.dto.activity.ChildActivityResponseDto;
import ro.casabuna.casabuna_backend.model.dto.activity.CreateChildActivityDto;
import ro.casabuna.casabuna_backend.service.volunteer.VolunteerChildActivityService;

@RestController
@RequestMapping("/api/volunteer/child-activities")
@AllArgsConstructor
public class VolunteerChildActivityController {

    private final VolunteerChildActivityService volunteerChildActivityService;
    private final CurrentUser currentUser;

    @PostMapping
    public ChildActivityResponseDto create(@RequestBody CreateChildActivityDto dto) {
        return volunteerChildActivityService.create(dto, currentUser.get().id());
    }

    @DeleteMapping("/{id}")
    public void cancel(@PathVariable Long id) {
        volunteerChildActivityService.cancel(id, currentUser.get().id());
    }
}
