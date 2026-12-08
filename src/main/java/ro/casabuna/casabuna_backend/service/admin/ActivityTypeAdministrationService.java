package ro.casabuna.casabuna_backend.service.admin;

import org.springframework.data.web.PagedModel;
import ro.casabuna.casabuna_backend.model.dto.activity.ActivityTypeResponseDto;
import ro.casabuna.casabuna_backend.model.dto.activity.CreateActivityTypeDto;
import ro.casabuna.casabuna_backend.model.dto.activity.UpdateActivityTypeDto;
import ro.casabuna.casabuna_backend.model.query.PageQuery;

import java.util.List;

public interface ActivityTypeAdministrationService {

    ActivityTypeResponseDto create(CreateActivityTypeDto dto);

    ActivityTypeResponseDto findById(Long id);

    PagedModel<ActivityTypeResponseDto> findAll(PageQuery pageQuery, String name);

    List<ActivityTypeResponseDto> findAllAvailable();

    ActivityTypeResponseDto update(Long id, UpdateActivityTypeDto dto);

    void delete(Long id);
}
