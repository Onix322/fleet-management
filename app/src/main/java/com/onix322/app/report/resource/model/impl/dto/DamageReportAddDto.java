package com.onix322.app.report.resource.model.impl.dto;

import com.onix322.app.image.resource.model.impl.dto.ImageReportDto;
import com.onix322.app.vehicle.resource.model.impl.dto.VehicleDto;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DamageReportAddDto {
    private String title;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String status;
    private String type;
    private List<ImageReportDto> images;
    private VehicleDto vehicle;
}
