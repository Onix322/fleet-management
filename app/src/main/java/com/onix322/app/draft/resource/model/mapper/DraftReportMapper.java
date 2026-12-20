package com.onix322.app.draft.resource.model.mapper;

import com.onix322.app.draft.resource.model.dao.DraftDamageImage;
import com.onix322.app.draft.resource.model.dao.DraftInspectionImage;
import com.onix322.app.draft.resource.model.dao.DraftReportDamage;
import com.onix322.app.draft.resource.model.dao.DraftReportInspection;
import com.onix322.app.draft.resource.model.dto.DraftImageDto;
import com.onix322.app.draft.resource.model.dto.DraftReportDto;
import com.onix322.app.draft.resource.model.dto.DraftReportGetDto;
import com.onix322.mapping.MapperConfig;
import org.mapstruct.*;

@Mapper(config = MapperConfig.class)
public interface DraftReportMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "draftStatus", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "vehicle", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "report", ignore = true)
    DraftReportInspection toDraftReportInspection(DraftReportDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "draftStatus", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "vehicle", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "report", ignore = true)
    DraftReportDamage toDraftReportDamage(DraftReportDto dto);

    @Mapping(target = "vehicleId", source = "vehicle.id")
    DraftReportGetDto toDraftReportGetDto(DraftReportInspection draft);

    @Mapping(target = "vehicleId", source = "vehicle.id")
    DraftReportGetDto toDraftReportGetDto(DraftReportDamage draft);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "draftStatus", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "vehicle", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "report", ignore = true)
    void updateDraftReportInspection(DraftReportDto dto, @MappingTarget DraftReportInspection draft);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "draftStatus", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "vehicle", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "report", ignore = true)
    void updateDraftReportDamage(DraftReportDto dto, @MappingTarget DraftReportDamage draft);

    DraftImageDto toDraftImageDto(DraftInspectionImage image);

    DraftImageDto toDraftImageDto(DraftDamageImage image);
}
