package com.onix322.app.report.resource.model.impl.mapper;

import com.onix322.app.details.resource.model.imp.dao.ReportDetails;
import com.onix322.app.image.resource.model.impl.dao.ImageReport;
import com.onix322.app.image.resource.model.impl.dto.ImageReportDto;
import com.onix322.app.image.resource.model.impl.mapper.ImageProfileMapper;
import com.onix322.app.report.resource.model.impl.dao.ReportInspection;
import com.onix322.app.report.resource.model.impl.dto.*;
import com.onix322.app.vehicle.resource.model.impl.VehicleMotorized;
import com.onix322.app.vehicle.resource.model.impl.dto.VehicleDto;
import com.onix322.mapping.MapperConfig;
import org.mapstruct.*;

@Mapper(config = MapperConfig.class, uses = ImageProfileMapper.class)
public interface ReportMapper {

    ReportSummaryDto toReportDto(ReportInspection report);

    @Mapping(target = "details.id", ignore = true)
    @Mapping(target = "vehicle", source = "vehicle", qualifiedByName = "toVehicle")
    @Mapping(target = "images", source = "images")
    ReportInspection toReportInspection(ReportAddDto reportDto);

    ReportSummaryDto toReportSummaryDto(ReportInspection report);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "details", ignore = true)
    @Mapping(target = "vehicle", source = "vehicle", qualifiedByName = "toVehicle")
    void updateReportInspection(ReportUpdateDto reportDto, @MappingTarget ReportInspection report);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "report", ignore = true)
    void updateReportDetails(ReportDetailsDto detailsDto, @MappingTarget ReportDetails details);

    @Named("toVehicle")
    VehicleMotorized toVehicleMotorized(VehicleDto vehicleDto);

    ImageReportDto toImageReportDto(ImageReport imageReport);

    ImageReport toImageReport(ImageReportDto imageReportDto);

    @AfterMapping
    default void linkChildren(@MappingTarget ReportInspection report) {
        if (report.getDetails() != null) {
            report.getDetails().setReport(report);
        }
        if (report.getImages() != null) {
            report.getImages().forEach(image -> image.setReport(report));
        }
    }

    @AfterMapping
    default void applyDetails(ReportUpdateDto reportDto, @MappingTarget ReportInspection report) {
        if (reportDto.getDetails() == null) {
            return;
        }
        if (report.getDetails() == null) {
            report.setDetails(new ReportDetails());
        }
        updateReportDetails(reportDto.getDetails(), report.getDetails());
        report.getDetails().setReport(report);
    }
}
