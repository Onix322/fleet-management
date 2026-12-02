package com.onix322.app.report.resource.model.impl.mapper;

import com.onix322.app.image.resource.model.impl.dao.ImageReport;
import com.onix322.app.image.resource.model.impl.dto.ImageReportDto;
import com.onix322.app.image.resource.model.impl.mapper.ImageProfileMapper;
import com.onix322.app.report.resource.model.impl.dao.ReportDamage;
import com.onix322.app.report.resource.model.impl.dao.ReportInspection;
import com.onix322.app.report.resource.model.impl.dto.*;
import com.onix322.app.vehicle.resource.model.impl.VehicleMotorized;
import com.onix322.app.vehicle.resource.model.impl.dto.VehicleDto;
import com.onix322.mapping.MapperConfig;
import org.mapstruct.*;

@Mapper(config = MapperConfig.class, uses = ImageProfileMapper.class)
public interface ReportMapper {

    ReportSummaryDto toReportDto(ReportInspection report);

    @Mapping(target = "vehicle", source = "vehicle", qualifiedByName = "toVehicle")
    @Mapping(target = "images", source = "images")
    ReportInspection toReportInspection(ReportAddDto reportDto);

    @Mapping(target = "vehicle", source = "vehicle", qualifiedByName = "toVehicle")
    @Mapping(target = "images", source = "images")
    ReportDamage toReportDamage(DamageReportAddDto reportDto);

    ReportSummaryDto toReportSummaryDto(ReportInspection report);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vehicle", source = "vehicle", qualifiedByName = "toVehicle")
    void updateReportInspection(ReportUpdateDto reportDto, @MappingTarget ReportInspection report);

    @Named("toVehicle")
    VehicleMotorized toVehicleMotorized(VehicleDto vehicleDto);

    ImageReportDto toImageReportDto(ImageReport imageReport);

    ImageReport toImageReport(ImageReportDto imageReportDto);

    @AfterMapping
    default void linkChildren(@MappingTarget ReportInspection report) {
        if (report.getImages() != null) {
            report.getImages().forEach(image -> image.setReport(report));
        }
    }

    @AfterMapping
    default void linkDamageChildren(@MappingTarget ReportDamage report) {
        if (report.getImages() != null) {
            report.getImages().forEach(image -> image.setReport(report));
        }
    }
}
