package com.onix322.app.image.resource.model.impl.dto;

import lombok.*;

import java.net.URI;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
public class ImageProfileUpdateDto {
    private URI path;
}
