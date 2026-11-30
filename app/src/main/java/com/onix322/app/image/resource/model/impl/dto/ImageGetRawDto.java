package com.onix322.app.image.resource.model.impl.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ImageGetRawDto {
    private byte[] data;
    private String name;
    private String contentType;
}
