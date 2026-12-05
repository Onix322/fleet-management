package com.onix322.app.image.resource.model.impl.dto;

import com.onix322.app.image.util.InspectionPerimeter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.net.URI;
import java.util.UUID;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ImageReportDto {
    private UUID id;
    private UUID reportId;
    private URI path;
    private String name;
    private InspectionPerimeter inspectionPerimeter;
    private Integer aspectRatioHeight;
    private Integer aspectRatioWidth;
    private Integer height;
    private Integer width;
}
