package com.onix322.app.image.resource.service;

import com.onix322.app.image.resource.model.impl.dao.ImageReport;
import com.onix322.app.image.resource.model.impl.dto.ImageGetRawDto;
import com.onix322.app.image.resource.model.impl.mapper.ImageMapper;
import com.onix322.app.image.resource.repository.ImageRepository;
import com.onix322.http.exception.client.BadRequestException;
import com.onix322.http.exception.client.NotFoundException;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.io.File;
import java.nio.file.Files;
import java.util.UUID;

@Singleton
public class ImageReportService extends ImageService<ImageReport> {

    private final ImageMapper mapper;

    @Inject
    public ImageReportService(ImageRepository<ImageReport> imageRepository, ImageMapper mapper) {
        super(imageRepository);
        this.mapper = mapper;
    }

    public ImageGetRawDto getRawImage(UUID id) {
        if (id == null) {
            throw new BadRequestException("Image id is required");
        }
        ImageReport imageProfile = super.getById(id);
        if (imageProfile == null) {
            throw new NotFoundException("Image profile does not exist");
        }

        File file = new File(imageProfile.getPath());

        if (!Files.exists(file.toPath().normalize().toAbsolutePath())) {
            throw new NotFoundException("Image file not found on the server");
        }

        return mapper.toRawImageDto(imageProfile, file, file.getName());
    }
}
