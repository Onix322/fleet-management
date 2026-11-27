package com.onix322.app.report.resource.model.impl.mapper;

import com.onix322.app.report.resource.model.impl.dao.ReportInspection;
import com.onix322.app.report.resource.model.impl.dto.ReportDto;
import com.onix322.app.vehicle.resource.model.impl.dao.Van;
import com.onix322.app.vehicle.resource.model.impl.dto.VehicleDto;
import com.onix322.mapping.MapStructConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(config = MapStructConfig.class)
public interface ReportMapper {

    ReportDto toReportDto(ReportInspection report);

    @Mapping(target = "vehicle", source = "vehicle", qualifiedByName = "vehicleToVan")
    ReportInspection toReportInspection(ReportDto reportDto);

    @Named("vehicleToVan")
    Van vehicleToVan(VehicleDto vehicleDto);
}
