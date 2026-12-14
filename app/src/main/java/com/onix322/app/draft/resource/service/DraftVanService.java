package com.onix322.app.draft.resource.service;

import com.onix322.ExifExtractor;
import com.onix322.ImageMetadata;
import com.onix322.app.draft.resource.model.dao.DraftImage;
import com.onix322.app.draft.resource.model.dao.DraftVan;
import com.onix322.app.draft.resource.model.dto.DraftImageDto;
import com.onix322.app.draft.resource.model.dto.DraftVanDto;
import com.onix322.app.draft.resource.model.dto.DraftVanGetDto;
import com.onix322.app.draft.resource.model.mapper.DraftMapper;
import com.onix322.app.draft.resource.reposiotry.DraftRepository;
import com.onix322.app.draft.util.DraftStatus;
import com.onix322.app.file.resource.FileService;
import com.onix322.app.file.resource.model.FileUpload;
import com.onix322.app.image.util.InspectionPerimeter;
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
public class DraftVanService extends DraftService<DraftVan> {

    private final DraftRepository<DraftVan> draftRepository;
    private final DraftMapper draftMapper;
    private final FileService fileService;
    private final ExifExtractor exifExtractor;

    @Inject
    public DraftVanService(@Named("storage.location") String storageLocation,
                           DraftRepository<DraftVan> draftRepository,
                           DraftMapper draftMapper,
                           FileService fileService,
                           ExifExtractor exifExtractor) {
        super(storageLocation, draftRepository);
        this.draftRepository = draftRepository;
        this.draftMapper = draftMapper;
        this.fileService = fileService;
        this.exifExtractor = exifExtractor;
    }

    public DraftVanGetDto create(DraftVanDto draftVanDto) {
        if (draftVanDto == null) {
            throw new BadRequestException("draft parameter cannot be null");
        }

        DraftVan draftVan = draftMapper.toDraftVan(draftVanDto);
        draftVan.setDraftStatus(DraftStatus.IN_PROGRESS);
        draftVan.setCreatedAt(Instant.now());
        draftVan.setImages(new ArrayList<>());
        return draftMapper.toDraftVanGetDto(super.create(draftVan));
    }

    public DraftVanGetDto get(UUID id) {
        return draftMapper.toDraftVanGetDto(requireDraft(id));
    }

    public List<DraftVanGetDto> getAll() {
        return super.getAllDrafts()
                .stream()
                .map(draftMapper::toDraftVanGetDto)
                .toList();
    }

    public DraftVanGetDto update(UUID id, DraftVanDto draftVanDto) {
        DraftVan draftVan = requireDraft(id);
        requireEditable(draftVan);
        if (draftVanDto == null) {
            throw new BadRequestException("draft body is required");
        }
        draftMapper.updateDraftVan(draftVanDto, draftVan);
        return draftMapper.toDraftVanGetDto(draftRepository.save(draftVan));
    }

    public Boolean delete(UUID id) {
        DraftVan draftVan = requireDraft(id);
        if (draftVan.getImages() != null) {
            draftVan.getImages().forEach(image -> fileService.delete(new File(image.getPath())));
        }
        return draftRepository.delete(id);
    }

    public DraftImageDto addImage(UUID draftId, FileUpload fileUpload, InspectionPerimeter perimeter) {
        DraftVan draftVan = requireDraft(draftId);
        requireEditable(draftVan);
        if (fileUpload == null) {
            throw new BadRequestException("file is required");
        }
        if (!Objects.equals(draftId, fileUpload.getDraftId())) {
            throw new BadRequestException("draft id does not match the upload target");
        }
        if (perimeter == null) {
            throw new BadRequestException("inspection perimeter is required");
        }
        boolean duplicate = draftVan.getImages() != null && draftVan.getImages().stream()
                .anyMatch(image -> perimeter == image.getInspectionPerimeter());
        if (duplicate) {
            throw new ConflictException("Draft already has an image for " + perimeter);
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

        DraftImage image = new DraftImage();
        image.setPath(file.toURI());
        image.setName(fileUpload.getFileName() != null ? fileUpload.getFileName() : file.getName());
        image.setWidth((double) metadata.getDimensions().width);
        image.setHeight((double) metadata.getDimensions().height);
        image.setAspectRatioWidth(metadata.getAspectRatio().width());
        image.setAspectRatioHeight(metadata.getAspectRatio().height());
        image.setInspectionPerimeter(perimeter);
        image.setDraft(draftVan);

        draftVan.getImages().add(image);
        DraftVan saved = draftRepository.save(draftVan);
        DraftImage savedImage = saved.getImages().stream()
                .filter(candidate -> perimeter == candidate.getInspectionPerimeter())
                .findFirst()
                .orElse(image);
        return draftMapper.toDraftImageDto(savedImage);
    }

    public void deleteImage(UUID draftId, UUID imageId) {
        DraftVan draftVan = requireDraft(draftId);
        requireEditable(draftVan);
        DraftImage image = requireImage(draftVan, imageId);
        draftVan.getImages().remove(image);
        draftRepository.save(draftVan);
        fileService.delete(new File(image.getPath()));
    }

    public DraftImage getImage(UUID draftId, UUID imageId) {
        return requireImage(requireDraft(draftId), imageId);
    }

    private DraftVan requireDraft(UUID id) {
        if (id == null) {
            throw new BadRequestException("draft id is required");
        }
        return draftRepository.find(id)
                .orElseThrow(() -> new NotFoundException("Draft not found"));
    }

    private DraftImage requireImage(DraftVan draftVan, UUID imageId) {
        if (imageId == null || draftVan.getImages() == null) {
            throw new NotFoundException("Draft image not found");
        }
        return draftVan.getImages().stream()
                .filter(image -> Objects.equals(imageId, image.getId()))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Draft image not found"));
    }

    private void requireEditable(DraftVan draftVan) {
        if (draftVan.getDraftStatus() == DraftStatus.FINALIZED) {
            throw new ConflictException("Draft is already finalized");
        }
    }
}
