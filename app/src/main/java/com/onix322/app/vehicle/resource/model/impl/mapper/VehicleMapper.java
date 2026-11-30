package com.onix322.app.vehicle.resource.model.impl.mapper;

import com.onix322.app.image.resource.model.impl.mapper.ImageProfileMapper;
import com.onix322.app.vehicle.resource.model.impl.VehicleMotorized;
import com.onix322.app.vehicle.resource.model.impl.dao.Van;
import com.onix322.app.vehicle.resource.model.impl.dto.*;
import com.onix322.mapping.MapperConfig;
import org.mapstruct.AfterMapping;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(config = MapperConfig.class, uses = ImageProfileMapper.class)
public interface VehicleMapper {

    VehicleMotorizedDto toVehicleMotorizedDto(Van van);

    VehicleMotorized toVehicleMotorized(VehicleDto vehicleDto);

    @Mapping(target = "ownershipType", source = "details.ownType")
    @Mapping(target = "totalMileage", source = "details.totalMileage")
    VanGetAllDto toVanSummaryDto(Van van);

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

    @Mapping(target = "profileImages", source = "images")
    @Mapping(target = "status", source = "operationalStatus")
    VanPageDto toVanPageDto(Van van);

    @AfterMapping
    default void linkChildren(@MappingTarget Van van) {
        if (van.getDetails() != null) {
            van.getDetails().setVehicle(van);
        }
        if (van.getImages() != null) {
            van.getImages().forEach(image -> image.setVehicle(van));
        }
    }

}
