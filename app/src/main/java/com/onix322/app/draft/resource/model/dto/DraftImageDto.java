package com.onix322.app.draft.resource.model.dto;

import com.onix322.app.image.util.InspectionPerimeter;
import lombok.*;

import java.net.URI;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DraftImageDto {
    private UUID id;
    private URI path;
    private String name;
    private InspectionPerimeter inspectionPerimeter;
    private Double width;
    private Double height;
    private Integer aspectRatioWidth;
    private Integer aspectRatioHeight;
}
