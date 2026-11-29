package com.onix322.app.image.resource.model.impl.dto;

import lombok.*;

import java.net.URI;
import java.util.UUID;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class ImageProfileDto {
    private UUID id;
    private URI path;
}
