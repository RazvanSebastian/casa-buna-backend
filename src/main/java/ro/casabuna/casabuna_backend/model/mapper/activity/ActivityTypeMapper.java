package ro.casabuna.casabuna_backend.model.mapper.activity;

import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import ro.casabuna.casabuna_backend.model.dto.activity.ActivityTypeResponseDto;
import ro.casabuna.casabuna_backend.model.dto.activity.CreateActivityTypeDto;
import ro.casabuna.casabuna_backend.model.dto.activity.UpdateActivityTypeDto;
import ro.casabuna.casabuna_backend.model.entity.activity.ActivityTypeEntity;

@Mapper(componentModel = "spring")
public interface ActivityTypeMapper {

    ActivityTypeResponseDto toDto(ActivityTypeEntity entity);

    ActivityTypeEntity toEntity(CreateActivityTypeDto dto);

    void updateEntityFromDto(UpdateActivityTypeDto dto, @MappingTarget ActivityTypeEntity entity);
}
