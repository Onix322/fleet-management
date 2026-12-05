package com.onix322.app.image.resource.model.impl.dto;

import com.onix322.app.image.util.InspectionPerimeter;
import lombok.*;

import java.net.URI;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
public class ImageProfileCreateDto {
    private URI path;
    private UUID vehicleId;
    private InspectionPerimeter inspectionPerimeter;
    private Integer aspectRatioHeight;
    private Integer aspectRatioWidth;
    private Integer height;
    private Integer width;
}
