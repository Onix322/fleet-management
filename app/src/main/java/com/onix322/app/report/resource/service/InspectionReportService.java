package com.onix322.app.report.resource.service;

import com.onix322.app.report.resource.model.impl.dao.ReportInspection;
import com.onix322.app.report.resource.model.impl.dto.ReportDto;
import com.onix322.app.report.resource.model.impl.mapper.ReportMapper;
import com.onix322.app.report.resource.repository.ReportRepository;
import jakarta.inject.Inject;

public class InspectionReportService extends ReportService<ReportInspection> {
    private final ReportMapper mapper;

    @Inject
    public InspectionReportService(ReportRepository<ReportInspection> reportRepository, ReportMapper mapper) {
        super(reportRepository);
        this.mapper = mapper;
    }

    public ReportDto create(ReportDto reportInspectionDto) {
        if (reportInspectionDto == null) {
            throw new IllegalArgumentException("ReportInspection cannot be null");
        }
        ReportInspection reportInspection = mapper.toReportInspection(reportInspectionDto);
        ReportInspection savedReport = super.create(reportInspection);
        return mapper.toReportDto(savedReport);
    }
}
