package com.onix322.app.report.resource.controller;

import com.onix322.app.report.resource.model.impl.dao.ReportDamage;
import com.onix322.app.report.resource.model.impl.dto.DamageReportAddDto;
import com.onix322.app.report.resource.model.impl.mapper.ReportMapper;
import com.onix322.app.report.resource.service.ReportService;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.AllArgsConstructor;

@Path("/report/damage")
@AllArgsConstructor(onConstructor_ = @Inject)
@Singleton
public class DamageReportController {

    private final ReportService<ReportDamage> damageReportService;
    private final ReportMapper reportMapper;

    @GET
    @Path("/all")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAll() {
        return Response.ok(this.damageReportService.getAll()).build();
    }

    @POST
    @Path("/create")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response create(DamageReportAddDto reportDamage) {
        ReportDamage entity = this.reportMapper.toReportDamage(reportDamage);
        return Response.ok(this.damageReportService.create(entity)).build();
    }
}