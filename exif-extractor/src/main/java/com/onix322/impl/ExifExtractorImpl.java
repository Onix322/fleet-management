package com.onix322.impl;

import com.drew.imaging.ImageMetadataReader;
import com.drew.imaging.ImageProcessingException;
import com.drew.metadata.Directory;
import com.drew.metadata.Metadata;
import com.drew.metadata.Tag;
import com.onix322.AspectRatio;
import com.onix322.ExifExtractor;
import com.onix322.ImageMetadata;
import jakarta.inject.Singleton;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

@Singleton
public class ExifExtractorImpl implements ExifExtractor {

    protected ExifExtractorImpl() {
    }

    //
    // This is the most generic approach.  It will transparently determine the file type and invoke the appropriate
    // readers.  In most cases, this is the most appropriate usage.  This will handle JPEG, TIFF, GIF, BMP and RAW
    // (CRW/CR2/NEF/RW2/ORF) files and extract whatever metadata is available and understood.
    //
    @Override
    public ImageMetadata extract(File file) {
        try {
            Metadata metadata = ImageMetadataReader.readMetadata(file);
            Map<String, String> properties = toEntries(metadata);
            Dimension dimension = mapDimensions(properties.get("image_width"), properties.get("image_height"));
            AspectRatio aspectRatio = dimension == null
                    ? null
                    : AspectRatio.of(dimension.width, dimension.height);

            return ImageMetadataImpl.builder()
                    .entries(properties)
                    .dimensions(dimension)
                    .aspectRatio(aspectRatio)
                    .build();
        } catch (ImageProcessingException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static Map<String, String> toEntries(Metadata source) {
        Map<String, String> properties = new LinkedHashMap<>();
        for (Directory directory : source.getDirectories()) {
            for (Tag tag : directory.getTags()) {
                properties.putIfAbsent(normalize(tag.getTagName()), format(directory.getObject(tag.getTagType()), tag.getDescription()));
            }
        }
        return properties;
    }

    private static String format(Object value, String description) {
        if (value instanceof Date date) {
            return DateTimeFormatter.ISO_OFFSET_DATE_TIME
                    .format(date.toInstant().atZone(ZoneId.systemDefault()));
        }
        return description;
    }

    private static String normalize(String key) {
        return key.toLowerCase(Locale.ROOT).replaceAll("\\s+", "_");
    }

    private static Dimension mapDimensions(String width, String height) {
        if (width == null || height == null) {
            return null;
        }
        return new Dimension(parsePixels(width), parsePixels(height));
    }

    /**
     * Tag descriptions are not always plain numbers: EXIF/JPEG report "640 pixels",
     * while PNG/WebP report "640".
     */
    private static int parsePixels(String value) {
        String digits = value.replaceAll("\\D.*", "");
        return digits.isEmpty() ? 0 : Integer.parseInt(digits);
    }
}
