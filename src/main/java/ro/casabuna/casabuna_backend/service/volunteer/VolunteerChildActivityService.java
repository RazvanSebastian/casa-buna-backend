package ro.casabuna.casabuna_backend.service.volunteer;

import ro.casabuna.casabuna_backend.model.dto.activity.ChildActivityResponseDto;
import ro.casabuna.casabuna_backend.model.dto.activity.CreateChildActivityDto;

public interface VolunteerChildActivityService {

   ChildActivityResponseDto create(CreateChildActivityDto dto, Long volunteerId);

    void cancel(Long id, Long volunteerId);
}
