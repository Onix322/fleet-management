package com.onix322;

import java.awt.*;
import java.util.Map;

/**
 * Implementation-agnostic view of image metadata: directory -> tag -> value.
 */
public interface ImageMetadata {
    Map<String, String> getEntries();
    Dimension getDimensions();
    AspectRatio getAspectRatio();
}
