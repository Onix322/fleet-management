package com.onix322.app.report.resource.model.impl.mapper;

import com.onix322.app.common.dto.ReportVehicleDto;
import com.onix322.app.image.resource.model.impl.dao.ImageReport;
import com.onix322.app.image.resource.model.impl.dto.ImageReportDto;
import com.onix322.app.image.resource.model.impl.mapper.ImageMapper;
import com.onix322.app.report.resource.model.impl.dao.ReportDamage;
import com.onix322.app.report.resource.model.impl.dao.ReportInspection;
import com.onix322.app.report.resource.model.impl.dto.DamageReportAddDto;
import com.onix322.app.report.resource.model.impl.dto.ReportAddDto;
import com.onix322.app.report.resource.model.impl.dto.ReportSummaryDto;
import com.onix322.app.report.resource.model.impl.dto.ReportUpdateDto;
import com.onix322.app.vehicle.resource.model.impl.VehicleAbstract;
import com.onix322.app.vehicle.resource.model.impl.VehicleMotorized;
import com.onix322.app.vehicle.resource.model.impl.dto.VehicleDto;
import com.onix322.app.vehicle.resource.model.impl.mapper.VehicleMapper;
import com.onix322.mapping.MapperConfig;
import org.mapstruct.*;

@Mapper(config = MapperConfig.class, uses = {VehicleMapper.class, ImageMapper.class})
public interface ReportMapper {


    @Mapping(target = "vehicle", source = "vehicle", qualifiedByName = "toVehicle")
    @Mapping(target = "images", source = "images")
    ReportInspection toReportInspection(ReportAddDto reportDto);

    @Mapping(target = "vehicle", source = "vehicle", qualifiedByName = "toVehicle")
    @Mapping(target = "images", source = "images")
    ReportDamage toReportDamage(DamageReportAddDto reportDto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vehicle", source = "vehicle", qualifiedByName = "toVehicle")
    void updateReportInspection(ReportUpdateDto reportDto, @MappingTarget ReportInspection report);

    @Named("toVehicle")
    VehicleMotorized toVehicleMotorized(VehicleDto vehicleDto);

    @Mapping(target = "vehicle", source = "vehicle", qualifiedByName = "toReportVehicleDto")
    ReportSummaryDto toReportSummaryDto(ReportInspection report);

    @Named("toReportVehicleDto")
    default ReportVehicleDto toReportVehicleDto(VehicleAbstract vehicleDto) {
        ReportVehicleDto.ReportVehicleDtoBuilder builder = ReportVehicleDto.builder();
        builder.vehicleId(vehicleDto.getId());
        builder.totalMileage(vehicleDto.getTotalMileage());
        if (vehicleDto instanceof VehicleMotorized motorized) {
            builder.licensePlate(motorized.getLicensePlate());
            builder.vin(motorized.getVin());
            return builder.build();
        }
        return builder.build();
    };

    ImageReportDto toImageReportDto(ImageReport imageReport);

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
