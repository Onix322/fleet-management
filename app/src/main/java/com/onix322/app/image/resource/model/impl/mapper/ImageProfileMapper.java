package com.onix322.app.image.resource.model.impl.mapper;

import com.onix322.app.image.resource.model.impl.dao.ImageProfile;
import com.onix322.app.image.resource.model.impl.dto.ImageProfileCreateDto;
import com.onix322.app.image.resource.model.impl.dto.ImageProfileDto;
import com.onix322.app.image.resource.model.impl.dto.ImageProfileUpdateDto;
import com.onix322.mapping.MapperConfig;
import org.mapstruct.*;

@Mapper(config = MapperConfig.class)
public interface ImageProfileMapper {

    ImageProfileDto toDto(ImageProfile imageProfile);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vehicle", ignore = true)
    @Mapping(target = "details", ignore = true)
    ImageProfile toEntity(ImageProfileCreateDto dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vehicle", ignore = true)
    @Mapping(target = "details", ignore = true)
    void updateEntity(ImageProfileUpdateDto dto, @MappingTarget ImageProfile imageProfile);
}
