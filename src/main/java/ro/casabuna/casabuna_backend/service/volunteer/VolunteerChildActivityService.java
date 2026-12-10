package ro.casabuna.casabuna_backend.service.volunteer;

import ro.casabuna.casabuna_backend.model.dto.activity.ChildActivityCreateResponseDto;
import ro.casabuna.casabuna_backend.model.dto.activity.ChildActivityCancelResponseDto;
import ro.casabuna.casabuna_backend.model.dto.activity.ChildActivityHistoryResponseDto;
import ro.casabuna.casabuna_backend.model.dto.activity.CreateChildActivityDto;
import ro.casabuna.casabuna_backend.model.dto.team.member.TeamChildDto;

import java.time.YearMonth;
import java.util.List;

public interface VolunteerChildActivityService {

   ChildActivityCreateResponseDto create(CreateChildActivityDto dto, Long volunteerId);

    ChildActivityHistoryResponseDto findHistory(Long childId, YearMonth month, Long volunteerId);

    List<TeamChildDto> findAssignedChildren(Long volunteerId);

    ChildActivityCancelResponseDto cancel(Long id, Long volunteerId, Long childId);
}
