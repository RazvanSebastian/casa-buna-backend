package ro.casabuna.casabuna_backend.service.admin;

import lombok.AllArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.casabuna.casabuna_backend.exception.ResourceNotFound;
import ro.casabuna.casabuna_backend.model.dto.activity.ActivityTypeResponseDto;
import ro.casabuna.casabuna_backend.model.dto.activity.CreateActivityTypeDto;
import ro.casabuna.casabuna_backend.model.dto.activity.UpdateActivityTypeDto;
import ro.casabuna.casabuna_backend.model.entity.activity.ActivityTypeEntity;
import ro.casabuna.casabuna_backend.model.mapper.activity.ActivityTypeMapper;
import ro.casabuna.casabuna_backend.model.query.PageQuery;
import ro.casabuna.casabuna_backend.repository.ActivityTypeRepository;

import java.util.List;

@Service
@AllArgsConstructor
public class ActivityTypeAdministrationServiceImpl implements ActivityTypeAdministrationService {

    private final ActivityTypeRepository activityTypeRepository;
    private final ActivityTypeMapper activityTypeMapper;

    @Transactional
    @Override
    public ActivityTypeResponseDto create(CreateActivityTypeDto dto) {
        ActivityTypeEntity entity = activityTypeMapper.toEntity(dto);
        return activityTypeMapper.toDto(activityTypeRepository.save(entity));
    }

    @Transactional(readOnly = true)
    @Override
    public ActivityTypeResponseDto findById(Long id) {
        ActivityTypeEntity entity = activityTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("ActivityType not found with id: " + id));
        return activityTypeMapper.toDto(entity);
    }

    @Transactional(readOnly = true)
    @Override
    public PagedModel<ActivityTypeResponseDto> findAll(PageQuery pageQuery, String name) {
        var page = activityTypeRepository.findAll(pageQuery.toPageRequest());
        return new PagedModel<>(page.map(activityTypeMapper::toDto));
    }

    @Transactional(readOnly = true)
    @Override
    public List<ActivityTypeResponseDto> findAllAvailable() {
        return activityTypeRepository.findAllByIsActiveTrueOrderByNameAscIdAsc()
                .stream()
                .map(activityTypeMapper::toDto)
                .toList();
    }

    @Transactional
    @Override
    public ActivityTypeResponseDto update(Long id, UpdateActivityTypeDto dto) {
        ActivityTypeEntity entity = activityTypeRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFound("ActivityType not found with id: " + id));
        activityTypeMapper.updateEntityFromDto(dto, entity);
        return activityTypeMapper.toDto(activityTypeRepository.save(entity));
    }

    @Transactional
    @Override
    public void delete(Long id) {
        ActivityTypeEntity entity = activityTypeRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFound("ActivityType not found with id: " + id));
        activityTypeRepository.delete(entity);
    }
}
