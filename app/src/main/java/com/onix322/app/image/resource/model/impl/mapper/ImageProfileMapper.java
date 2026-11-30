package com.onix322.app.image.resource.model.impl.mapper;

import com.onix322.app.image.resource.model.impl.dao.ImageProfile;
import com.onix322.app.image.resource.model.impl.dto.*;
import com.onix322.mapping.MapperConfig;
import jakarta.ws.rs.core.MediaType;
import org.mapstruct.*;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;

@Mapper(config = MapperConfig.class)
public interface ImageProfileMapper {

    ImageSummaryDto toDto(ImageProfile imageProfile);

    @Mapping(target = "data", source = "file", qualifiedByName = "getFileBytes")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "contentType", source = "file", qualifiedByName = "probeContentType")
    ImageGetRawDto toRawImageDto(ImageProfile imageProfile, File file, String name);

    @Mapping(target = "name", source = "path", qualifiedByName = "fileName")
    ImageProfileDto toProfileDto(ImageProfile imageProfile);

    @Named("getFileBytes")
    default byte[] getFileBytes(File file) {
        try {
            return Files.readAllBytes(file.toPath().toAbsolutePath().normalize());
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read image file: " + file, e);
        }
    }

    @Named("probeContentType")
    default String probeContentType(File file) {
        try {
            String contentType = Files.probeContentType(file.toPath());
            return contentType != null ? contentType : MediaType.APPLICATION_OCTET_STREAM;
        } catch (IOException e) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }

    @Named("fileName")
    default String fileName(URI path) {
        if (path == null) {
            return null;
        }
        Path filePath = Path.of(path.getPath());
        Path name = filePath.getFileName();
        return name != null ? name.toString() : null;
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vehicle", ignore = true)
    @Mapping(target = "details", ignore = true)
    ImageProfile toEntity(ImageProfileCreateDto dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vehicle", ignore = true)
    @Mapping(target = "details", ignore = true)
    void updateEntity(ImageProfileUpdateDto dto, @MappingTarget ImageProfile imageProfile);
}
