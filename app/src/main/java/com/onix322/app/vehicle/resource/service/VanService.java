package com.onix322.app.vehicle.resource.service;

import com.onix322.app.draft.resource.model.dao.DraftImage;
import com.onix322.app.draft.resource.model.dao.DraftVan;
import com.onix322.app.draft.resource.reposiotry.DraftRepository;
import com.onix322.app.draft.util.DraftStatus;
import com.onix322.app.file.resource.FileService;
import com.onix322.app.vehicle.resource.model.impl.dao.Van;
import com.onix322.app.vehicle.resource.model.impl.dto.*;
import com.onix322.app.vehicle.resource.model.impl.mapper.VehicleMapper;
import com.onix322.app.vehicle.resource.repository.VehicleRepository;
import com.onix322.http.exception.client.BadRequestException;
import com.onix322.http.exception.client.ConflictException;
import com.onix322.http.exception.client.NotFoundException;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.validation.constraints.NotNull;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Singleton
public class VanService extends VehicleService<Van> {

    private final VehicleMapper vanMapper;
    private final DraftRepository<DraftVan> draftRepository;
    private final FileService fileService;

    @Inject
    public VanService(VehicleRepository<Van> vanRepository,
                      VehicleMapper vanMapper,
                      DraftRepository<DraftVan> draftRepository,
                      FileService fileService) {
        super(vanRepository);
        this.vanMapper = vanMapper;
        this.draftRepository = draftRepository;
        this.fileService = fileService;
    }

    public VanPageDto createFromDraft(@NotNull UUID id) {
        if (id == null) {
            throw new BadRequestException("Id cannot be null");
        }
        DraftVan draft = draftRepository.find(id)
                .orElseThrow(() -> new NotFoundException("Draft not found"));
        if (draft.getDraftStatus() == DraftStatus.FINALIZED) {
            throw new ConflictException("Draft is already finalized");
        }

        validateDraft(draft);
        moveImages(draft);

        Van van = vanMapper.toVanFromDraft(draft);
        Van saved = repository.save(van);
        return vanMapper.toVanPageDto(saved);
    }

    public VehicleMotorizedDto update(UUID id, VanUpdateDto vanDto) {
        if (vanDto == null || id == null) {
            throw new BadRequestException("VanDto must not be null and must have an id");
        }
        Van van = super.getById(id);
        vanMapper.updateVan(vanDto, van);
        Van updatedVan = super.update(id, van);
        return vanMapper.toVehicleMotorizedDto(updatedVan);
    }

    public List<VanGetAllDto> getAllVans() {
        return super.getAll()
                .stream()
                .map(vanMapper::toVanSummaryDto)
                .toList();
    }

    public VanPageDto getVanPage(UUID id) {
        if (id == null) {
            throw new BadRequestException("Id cannot be null");
        }
        Van van = super.getById(id);
        return vanMapper.toVanPageDto(van);
    }

    public VanPageDto getVanPageByVin(String vin) {
        if (vin == null || vin.isBlank()) {
            throw new BadRequestException("VIN is required");
        }
        Van van = repository.findByVin(vin.trim())
                .orElseThrow(() -> new NotFoundException("Vehicle not found"));
        return vanMapper.toVanPageDto(van);
    }

    private void validateDraft(DraftVan draft) {
        List<String> missing = new ArrayList<>();
        if (draft.getBrand() == null || draft.getBrand().isBlank()) {
            missing.add("brand");
        }
        if (draft.getOwnType() == null) {
            missing.add("ownType");
        }
        if (draft.getOperationalStatus() == null) {
            missing.add("operationalStatus");
        }
        if (draft.getVin() == null || draft.getVin().isBlank()) {
            missing.add("vin");
        }
        if (draft.getLicensePlate() == null || draft.getLicensePlate().isBlank()) {
            missing.add("licensePlate");
        }
        if (draft.getImages() == null || draft.getImages().isEmpty()) {
            missing.add("images");
        }
        if (!missing.isEmpty()) {
            throw new BadRequestException("Draft is incomplete: " + String.join(", ", missing));
        }
    }

    private void moveImages(DraftVan draft) {
        for (DraftImage image : draft.getImages()) {
            Path source = Path.of(image.getPath());
            if (!Files.exists(source)) {
                throw new NotFoundException("Draft image file not found: " + image.getId());
            }
            Path target = fileService.storagePath(
                    "vehicle",
                    draft.getId(),
                    image.getId() + FileService.extension(image.getName()));
            fileService.move(source.toFile(), target);
            image.setPath(target.toFile().toURI());
        }
    }
}
