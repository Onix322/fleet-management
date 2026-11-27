package com.onix322.app.report.resource.model.impl.dto;

import com.onix322.app.image.resource.model.impl.dto.ImageReportDto;
import com.onix322.app.vehicle.resource.model.impl.dto.VehicleDto;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportUpdateDto {
    private ReportDetailsDto details;
    private List<ImageReportDto> images;
    private VehicleDto vehicle;
}
