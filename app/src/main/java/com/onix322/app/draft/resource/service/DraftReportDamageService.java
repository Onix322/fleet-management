package com.onix322.app.draft.resource.service;

import com.onix322.ExifExtractor;
import com.onix322.ImageMetadata;
import com.onix322.app.draft.resource.model.dao.DraftDamageImage;
import com.onix322.app.draft.resource.model.dao.DraftReportDamage;
import com.onix322.app.draft.resource.model.dto.DraftImageDto;
import com.onix322.app.draft.resource.model.dto.DraftReportDto;
import com.onix322.app.draft.resource.model.dto.DraftReportGetDto;
import com.onix322.app.draft.resource.model.mapper.DraftReportMapper;
import com.onix322.app.draft.resource.reposiotry.DraftRepository;
import com.onix322.app.draft.util.DraftStatus;
import com.onix322.app.file.resource.FileService;
import com.onix322.app.file.resource.model.FileUpload;
import com.onix322.app.image.util.InspectionPerimeter;
import com.onix322.app.vehicle.resource.model.impl.VehicleAbstract;
import com.onix322.app.vehicle.resource.repository.VehicleRepository;
import com.onix322.http.exception.client.BadRequestException;
import com.onix322.http.exception.client.ConflictException;
import com.onix322.http.exception.client.NotFoundException;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.inject.Singleton;

import java.io.File;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Singleton
public class DraftReportDamageService extends DraftService<DraftReportDamage> {

    private final DraftRepository<DraftReportDamage> draftRepository;
    private final DraftReportMapper draftMapper;
    private final FileService fileService;
    private final ExifExtractor exifExtractor;
    private final VehicleRepository<VehicleAbstract> vehicleRepository;

    @Inject
    public DraftReportDamageService(@Named("storage.location") String storageLocation,
                                    DraftRepository<DraftReportDamage> draftRepository,
                                    DraftReportMapper draftMapper,
                                    FileService fileService,
                                    ExifExtractor exifExtractor,
                                    VehicleRepository<VehicleAbstract> vehicleRepository) {
        super(storageLocation, draftRepository);
        this.draftRepository = draftRepository;
        this.draftMapper = draftMapper;
        this.fileService = fileService;
        this.exifExtractor = exifExtractor;
        this.vehicleRepository = vehicleRepository;
    }

    public DraftReportGetDto create(DraftReportDto dto) {
        if (dto == null) {
            throw new BadRequestException("draft parameter cannot be null");
        }
        if (dto.getVehicleId() == null) {
            throw new BadRequestException("vehicleId is required");
        }
        DraftReportDamage draft = draftMapper.toDraftReportDamage(dto);
        draft.setDraftStatus(DraftStatus.IN_PROGRESS);
        draft.setCreatedAt(Instant.now());
        draft.setImages(new ArrayList<>());
        draft.setVehicle(resolveVehicle(dto.getVehicleId()));
        return draftMapper.toDraftReportGetDto(super.create(draft));
    }

    public DraftReportGetDto get(UUID id) {
        return draftMapper.toDraftReportGetDto(requireDraft(id));
    }

    public List<DraftReportGetDto> getAll() {
        return super.getAllDrafts()
                .stream()
                .map(draftMapper::toDraftReportGetDto)
                .toList();
    }

    public DraftReportGetDto update(UUID id, DraftReportDto dto) {
        DraftReportDamage draft = requireDraft(id);
        requireEditable(draft);
        if (dto == null) {
            throw new BadRequestException("draft body is required");
        }
        draftMapper.updateDraftReportDamage(dto, draft);
        if (dto.getVehicleId() != null) {
            draft.setVehicle(resolveVehicle(dto.getVehicleId()));
        }
        return draftMapper.toDraftReportGetDto(draftRepository.save(draft));
    }

    public Boolean delete(UUID id) {
        DraftReportDamage draft = requireDraft(id);
        requireEditable(draft);
        if (draft.getImages() != null) {
            draft.getImages().forEach(image -> fileService.delete(new File(image.getPath())));
        }
        return draftRepository.delete(id);
    }

    public DraftImageDto addImage(UUID draftId, FileUpload fileUpload, InspectionPerimeter perimeter) {
        DraftReportDamage draft = requireDraft(draftId);
        requireEditable(draft);
        if (fileUpload == null) {
            throw new BadRequestException("file is required");
        }
        if (!Objects.equals(draftId, fileUpload.getDraftId())) {
            throw new BadRequestException("draft id does not match the upload target");
        }
        if (perimeter == null) {
            throw new BadRequestException("inspection perimeter is required");
        }
        File file = fileService.upload(fileUpload);
        ImageMetadata metadata;
        try {
            metadata = exifExtractor.extract(file);
        } catch (RuntimeException e) {
            fileService.delete(file);
            throw new BadRequestException("Cannot read image metadata", e);
        }
        if (metadata.getDimensions() == null || metadata.getAspectRatio() == null) {
            fileService.delete(file);
            throw new BadRequestException("Image dimensions could not be determined");
        }

        DraftDamageImage image = new DraftDamageImage();
        image.setPath(file.toURI());
        image.setName(fileUpload.getFileName() != null ? fileUpload.getFileName() : file.getName());
        image.setWidth((double) metadata.getDimensions().width);
        image.setHeight((double) metadata.getDimensions().height);
        image.setAspectRatioWidth(metadata.getAspectRatio().width());
        image.setAspectRatioHeight(metadata.getAspectRatio().height());
        image.setInspectionPerimeter(perimeter);
        image.setDraft(draft);

        draft.getImages().add(image);
        DraftReportDamage saved = draftRepository.save(draft);
        DraftDamageImage savedImage = saved.getImages().stream()
                .filter(candidate -> Objects.equals(candidate.getPath(), image.getPath()))
                .findFirst()
                .orElse(image);
        return draftMapper.toDraftImageDto(savedImage);
    }

    public void deleteImage(UUID draftId, UUID imageId) {
        DraftReportDamage draft = requireDraft(draftId);
        requireEditable(draft);
        DraftDamageImage image = requireImage(draft, imageId);
        draft.getImages().remove(image);
        draftRepository.save(draft);
        fileService.delete(new File(image.getPath()));
    }

    public DraftDamageImage getImage(UUID draftId, UUID imageId) {
        return requireImage(requireDraft(draftId), imageId);
    }

    private VehicleAbstract resolveVehicle(UUID vehicleId) {
        if (vehicleId == null) {
            return null;
        }
        return vehicleRepository.find(vehicleId)
                .orElseThrow(() -> new NotFoundException("Vehicle not found"));
    }

    private DraftReportDamage requireDraft(UUID id) {
        if (id == null) {
            throw new BadRequestException("draft id is required");
        }
        return draftRepository.find(id)
                .orElseThrow(() -> new NotFoundException("Draft not found"));
    }

    private DraftDamageImage requireImage(DraftReportDamage draft, UUID imageId) {
        if (imageId == null || draft.getImages() == null) {
            throw new NotFoundException("Draft image not found");
        }
        return draft.getImages().stream()
                .filter(image -> Objects.equals(imageId, image.getId()))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Draft image not found"));
    }

    private void requireEditable(DraftReportDamage draft) {
        if (draft.getDraftStatus() == DraftStatus.FINALIZED) {
            throw new ConflictException("Draft is already finalized");
        }
    }
}
