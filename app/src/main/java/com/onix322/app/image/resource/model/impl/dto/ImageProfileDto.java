package com.onix322.app.image.resource.model.impl.dto;

import com.onix322.app.image.util.InspectionPerimeter;
import lombok.*;

import java.net.URI;
import java.nio.file.Files;
import java.util.UUID;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class ImageProfileDto {
    private UUID id;
    private URI path;
    private String name;
    private InspectionPerimeter inspectionPerimeter;
    private Double width;
    private Double height;
    private Integer aspectRatioHeight;
    private Integer aspectRatioWidth;
}
