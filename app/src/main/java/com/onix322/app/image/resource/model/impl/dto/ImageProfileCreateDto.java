package com.onix322.app.image.resource.model.impl.dto;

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
}
