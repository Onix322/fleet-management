package com.onix322.app.image.resource.model.impl.dto;

import com.onix322.app.image.util.InspectionPerimeter;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.net.URI;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ImageSummaryDto {
    private UUID id;
    private URI path;
    private InspectionPerimeter inspectionPerimeter;
}
