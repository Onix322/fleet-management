package com.onix322.app.report.resource.service;

import com.onix322.app.draft.resource.model.dao.DraftDamageImage;
import com.onix322.app.draft.resource.model.dao.DraftReportDamage;
import com.onix322.app.draft.resource.reposiotry.DraftRepository;
import com.onix322.app.draft.util.DraftStatus;
import com.onix322.app.file.resource.FileService;
import com.onix322.app.report.resource.model.impl.dao.ReportDamage;
import com.onix322.app.report.resource.model.impl.dto.ReportSummaryDto;
import com.onix322.app.report.resource.model.impl.mapper.ReportMapper;
import com.onix322.app.report.resource.repository.ReportRepository;
import com.onix322.http.exception.client.BadRequestException;
import com.onix322.http.exception.client.ConflictException;
import com.onix322.http.exception.client.NotFoundException;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Singleton
public class DamageReportService extends ReportService<ReportDamage> {

    private final ReportMapper mapper;
    private final DraftRepository<DraftReportDamage> draftRepository;
    private final FileService fileService;

    @Inject
    public DamageReportService(ReportRepository<ReportDamage> reportRepository,
                               ReportMapper mapper,
                               DraftRepository<DraftReportDamage> draftRepository,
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
        DraftReportDamage draft = draftRepository.find(id)
                .orElseThrow(() -> new NotFoundException("Draft not found"));
        if (draft.getDraftStatus() == DraftStatus.FINALIZED) {
            throw new ConflictException("Draft is already finalized");
        }
        validateDraft(draft);
        moveImages(draft);
        ReportDamage report = mapper.toReportDamageFromDraft(draft);
        ReportDamage saved = super.create(report);
        return mapper.toReportSummaryDto(saved);
    }

    public List<ReportSummaryDto> getAllDamageReports() {
        return super.getAll().stream()
                .map(mapper::toReportSummaryDto)
                .toList();
    }

    private void validateDraft(DraftReportDamage draft) {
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

    private void moveImages(DraftReportDamage draft) {
        if (draft.getImages() == null) {
            return;
        }
        for (DraftDamageImage image : draft.getImages()) {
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
}
