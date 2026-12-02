package com.onix322.app.image.resource.service;

import com.onix322.app.image.resource.model.impl.dao.ImageProfile;
import com.onix322.app.image.resource.model.impl.dto.*;
import com.onix322.app.image.resource.model.impl.mapper.ImageProfileMapper;
import com.onix322.app.image.resource.repository.ImageRepository;
import com.onix322.app.vehicle.resource.model.impl.VehicleAbstract;
import com.onix322.app.vehicle.resource.model.impl.dao.Van;
import com.onix322.app.vehicle.resource.service.VehicleService;
import com.onix322.http.exception.client.BadRequestException;
import com.onix322.http.exception.client.NotFoundException;
import com.onix322.http.exception.server.InternalServerErrorException;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.io.File;
import java.nio.file.Files;
import java.util.List;
import java.util.UUID;

@Singleton
public class ImageProfileService extends ImageService<ImageProfile> {

    private final VehicleService<VehicleAbstract> vehicleService;
    private final ImageProfileMapper mapper;

    @Inject
    public ImageProfileService(ImageRepository<ImageProfile> imageRepository,
                               VehicleService<VehicleAbstract> vehicleService,
                               ImageProfileMapper mapper) {
        super(imageRepository);
        this.vehicleService = vehicleService;
        this.mapper = mapper;
    }

    public ImageSummaryDto create(ImageProfileCreateDto dto) {
        if (dto == null) {
            throw new BadRequestException("Image profile cannot be null");
        }
        if (dto.getVehicleId() == null) {
            throw new BadRequestException("Vehicle id is required");
        }
        if (!vehicleService.exists(dto.getVehicleId())) {
            throw new NotFoundException("Vehicle does not exist");
        }

        ImageProfile image = mapper.toEntity(dto);
        Van vehicle = new Van();
        vehicle.setId(dto.getVehicleId());
        image.setVehicle(vehicle);
        return mapper.toDto(super.create(image));
    }

    public ImageSummaryDto update(UUID id, ImageProfileUpdateDto dto) {
        if (id == null || dto == null) {
            throw new BadRequestException("Image id and body are required");
        }
        ImageProfile image = super.getById(id);
        mapper.updateEntity(dto, image);
        return mapper.toDto(super.update(id, image));
    }

    public ImageProfileDto getProfileById(UUID id) {
        if (id == null) {
            throw new BadRequestException("Image id is required");
        }
        ImageProfile imageProfile = super.getById(id);
        if (imageProfile == null) {
            throw new NotFoundException("Image profile does not exist");
        }

        return mapper.toProfileDto(imageProfile);
    }

    public ImageGetRawDto getRawImage(UUID id) {
        if (id == null) {
            throw new BadRequestException("Image id is required");
        }
        ImageProfile imageProfile = super.getById(id);
        if (imageProfile == null) {
            throw new NotFoundException("Image profile does not exist");
        }

        File file = new File(imageProfile.getPath());

        if (!Files.exists(file.toPath().normalize().toAbsolutePath())) {
            throw new NotFoundException("Image file not found on the server");
        }

        return mapper.toRawImageDto(imageProfile, file, file.getName());
    }

    public List<ImageSummaryDto> getAllProfiles() {
        return super.getAll().stream().map(mapper::toDto).toList();
    }
}
