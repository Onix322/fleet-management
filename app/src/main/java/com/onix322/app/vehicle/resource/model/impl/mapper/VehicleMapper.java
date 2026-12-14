package com.onix322.app.vehicle.resource.model.impl.mapper;

import com.onix322.app.draft.resource.model.dao.DraftImage;
import com.onix322.app.draft.resource.model.dao.DraftVan;
import com.onix322.app.draft.util.DraftStatus;
import com.onix322.app.image.resource.model.impl.dao.ImageProfile;
import com.onix322.app.image.resource.model.impl.mapper.ImageMapper;
import com.onix322.app.vehicle.resource.model.impl.VehicleAbstract;
import com.onix322.app.vehicle.resource.model.impl.VehicleMotorized;
import com.onix322.app.vehicle.resource.model.impl.dao.Van;
import com.onix322.app.vehicle.resource.model.impl.dto.*;
import com.onix322.mapping.MapperConfig;
import org.mapstruct.*;

@Mapper(config = MapperConfig.class, uses = ImageMapper.class)
public interface VehicleMapper {

    VehicleMotorizedDto toVehicleMotorizedDto(Van van);

    VehicleMotorized toVehicleMotorized(VehicleDto vehicleDto);

    @Mapping(target = "ownershipType", source = "ownType")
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
    @Mapping(target = "licensePlate", source = "licensePlate")
    VanPageDto toVanPageDto(Van van);

    VehicleDto toVehicleDto(Van van);

    @Mapping(target = "id", ignore = true)
    Van toVanFromDraft(DraftVan draftVan);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vehicle", ignore = true)
    ImageProfile toImageProfile(DraftImage draftImage);

    @Named("toVehicleDto")
    default VehicleDto toVehicleDto(VehicleAbstract vehicle) {
        return vehicle instanceof Van van ? toVehicleDto(van) : null;
    }

    @AfterMapping
    default void linkChildren(@MappingTarget Van van) {
        if (van.getImages() != null) {
            van.getImages().forEach(image -> image.setVehicle(van));
        }
    }

    @AfterMapping
    default void finalizingDraft(@MappingTarget Van van, DraftVan draftVan) {
        van.setDraft(draftVan);
        draftVan.setVan(van);
        draftVan.setDraftStatus(DraftStatus.FINALIZED);
    }
}
