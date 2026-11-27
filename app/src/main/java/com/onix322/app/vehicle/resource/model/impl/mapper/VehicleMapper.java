package com.onix322.app.vehicle.resource.model.impl.mapper;

import com.onix322.app.image.resource.model.impl.dao.ImageProfile;
import com.onix322.app.image.resource.model.impl.dto.ImageProfileDto;
import com.onix322.app.vehicle.resource.model.impl.dao.Van;
import com.onix322.app.vehicle.resource.model.impl.dto.VanAddDto;
import com.onix322.app.vehicle.resource.model.impl.dto.VanSummaryDto;
import com.onix322.app.vehicle.resource.model.impl.dto.VanUpdateDto;
import com.onix322.app.vehicle.resource.model.impl.dto.VehicleMotorizedDto;
import com.onix322.mapping.MapStructConfig;
import org.mapstruct.AfterMapping;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(config = MapStructConfig.class)
public interface VehicleMapper {

    VehicleMotorizedDto toVehicleMotorizedDto(Van van);

    @Mapping(target = "ownershipType", source = "details.ownType")
    @Mapping(target = "totalMileage", source = "details.totalMileage")
    @Mapping(target = "imageProfileDto", source = "images", qualifiedByName = "firstImage")
    VanSummaryDto toVanSummaryDto(Van van);

    Van toVan(VanAddDto vanDto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    void updateVan(VanUpdateDto vanDto, @MappingTarget Van van);

    /**
     * Create mapping with the domain rule applied: child image identifiers are
     * database-generated, so client-provided ids are discarded.
     */
    default Van toNewVan(VanAddDto vanDto) {
        Van van = toVan(vanDto);
        if (van.getImages() != null) {
            van.getImages().forEach(image -> image.setId(null));
        }
        return van;
    }

    @AfterMapping
    default void linkChildren(@MappingTarget Van van) {
        if (van.getDetails() != null) {
            van.getDetails().setVehicle(van);
        }
        if (van.getImages() != null) {
            van.getImages().forEach(image -> image.setVehicle(van));
        }
    }

    @Named("firstImage")
    default ImageProfileDto firstImage(List<ImageProfile> images) {
        if (images == null || images.isEmpty()) {
            return null;
        }
        return ImageProfileDto.builder()
                .id(images.getFirst().getId())
                .build();
    }
}
