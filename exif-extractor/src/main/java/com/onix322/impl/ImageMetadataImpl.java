package com.onix322.impl;

import com.onix322.AspectRatio;
import com.onix322.ImageMetadata;
import lombok.*;

import java.awt.*;
import java.util.Map;

@Builder
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@ToString
public class ImageMetadataImpl implements ImageMetadata {
    private final Map<String, String> entries;
    private Dimension dimensions;
    private AspectRatio aspectRatio;
}
