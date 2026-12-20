package com.onix322.app.report.resource.service;

import com.onix322.app.draft.resource.model.dao.DraftInspectionImage;
import com.onix322.app.draft.resource.model.dao.DraftReportInspection;
import com.onix322.app.draft.resource.reposiotry.DraftRepository;
import com.onix322.app.draft.util.DraftStatus;
import com.onix322.app.file.resource.FileService;
import com.onix322.app.report.resource.model.impl.dao.ReportInspection;
import com.onix322.app.report.resource.model.impl.dto.ReportSummaryDto;
import com.onix322.app.report.resource.model.impl.dto.ReportUpdateDto;
import com.onix322.app.report.resource.model.impl.mapper.ReportMapper;
import com.onix322.app.report.resource.repository.ReportRepository;
import com.onix322.http.exception.client.BadRequestException;
import com.onix322.http.exception.client.ConflictException;
import com.onix322.http.exception.client.NotFoundException;
import jakarta.inject.Inject;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class InspectionReportService extends ReportService<ReportInspection> {
    private final ReportMapper mapper;
    private final DraftRepository<DraftReportInspection> draftRepository;
    private final FileService fileService;

    @Inject
    public InspectionReportService(ReportRepository<ReportInspection> reportRepository,
                                   ReportMapper mapper,
                                   DraftRepository<DraftReportInspection> draftRepository,
                                   FileService fileService) {
        super(reportRepository);
        this.mapper = mapper;
        this.draftRepository = draftRepository;
        this.fileService = fileService;
    }

    public ReportSummaryDto createFromDraft(UUID id) {
        if (id == null) {
            throw new BadRequestException("Draft id is required");
        }
        DraftReportInspection draft = draftRepository.find(id)
                .orElseThrow(() -> new NotFoundException("Draft not found"));
        if (draft.getDraftStatus() == DraftStatus.FINALIZED) {
            throw new ConflictException("Draft is already finalized");
        }
        validateDraft(draft);
        moveImages(draft);
        ReportInspection report = mapper.toReportInspectionFromDraft(draft);
        ReportInspection saved = super.create(report);
        return mapper.toReportSummaryDto(saved);
    }

    private void validateDraft(DraftReportInspection draft) {
        List<String> missing = new ArrayList<>();
        if (draft.getTitle() == null || draft.getTitle().isBlank()) {
            missing.add("title");
        }
        if (draft.getVehicle() == null) {
            missing.add("vehicle");
        }
        if (!missing.isEmpty()) {
            throw new BadRequestException("Draft is incomplete: " + String.join(", ", missing));
        }
    }

    private void moveImages(DraftReportInspection draft) {
        if (draft.getImages() == null) {
            return;
        }
        for (DraftInspectionImage image : draft.getImages()) {
            Path source = Path.of(image.getPath());
            if (!Files.exists(source)) {
                throw new NotFoundException("Draft image file not found: " + image.getId());
            }
            Path target = fileService.storagePath(
                    "report",
                    draft.getId(),
                    image.getId() + FileService.extension(image.getName()));
            fileService.move(source.toFile(), target);
            image.setPath(target.toFile().toURI());
        }
    }

    public ReportSummaryDto update(UUID id, ReportUpdateDto reportDto) {
        if (id == null || reportDto == null) {
            throw new BadRequestException("Report id and body are required");
        }
        ReportInspection report = super.getById(id);
        mapper.updateReportInspection(reportDto, report);
        ReportInspection updated = super.update(id, report);
        return mapper.toReportSummaryDto(updated);
    }

    public ReportSummaryDto getSummaryById(UUID id) {
        if (id == null) {
            throw new BadRequestException("Report id is required");
        }
        ReportInspection report = super.getById(id);
        return mapper.toReportSummaryDto(report);
    }

    public List<ReportSummaryDto> getAllInspections() {
        return super.getAll().stream().map(mapper::toReportSummaryDto).collect(Collectors.toList());
    }
}
