package ro.casabuna.casabuna_backend.model.mapper.activity;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ro.casabuna.casabuna_backend.model.dto.activity.ChildActivityResponseDto;
import ro.casabuna.casabuna_backend.model.entity.activity.ChildActivityEntity;

@Mapper(componentModel = "spring")
public interface ChildActivityMapper {

    @Mapping(source = "child.id", target = "childId")
    @Mapping(source = "volunteer.id", target = "volunteerId")
    @Mapping(source = "activityType.id", target = "activityTypeId")
    @Mapping(source = "activityType.name", target = "activityTypeName")
    ChildActivityResponseDto toDto(ChildActivityEntity entity);
}
