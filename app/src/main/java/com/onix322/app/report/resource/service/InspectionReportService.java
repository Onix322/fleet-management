package com.onix322.app.report.resource.service;

import com.onix322.app.report.resource.model.impl.dao.ReportInspection;
import com.onix322.app.report.resource.model.impl.dto.ReportAddDto;
import com.onix322.app.report.resource.model.impl.dto.ReportSummaryDto;
import com.onix322.app.report.resource.model.impl.dto.ReportUpdateDto;
import com.onix322.app.report.resource.model.impl.mapper.ReportMapper;
import com.onix322.app.report.resource.repository.ReportRepository;
import com.onix322.http.exception.client.BadRequestException;
import jakarta.inject.Inject;

import java.util.UUID;

public class InspectionReportService extends ReportService<ReportInspection> {
    private final ReportMapper mapper;

    @Inject
    public InspectionReportService(ReportRepository<ReportInspection> reportRepository, ReportMapper mapper) {
        super(reportRepository);
        this.mapper = mapper;
    }

    public ReportSummaryDto create(ReportAddDto reportInspectionDto) {
        if (reportInspectionDto == null) {
            throw new IllegalArgumentException("ReportInspection cannot be null");
        }
        ReportInspection reportInspection = mapper.toReportInspection(reportInspectionDto);
        ReportInspection savedReport = super.create(reportInspection);
        return mapper.toReportSummaryDto(savedReport);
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
}
