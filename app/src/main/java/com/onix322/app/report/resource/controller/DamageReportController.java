package com.onix322.app.report.resource.controller;

import com.onix322.app.report.resource.service.DamageReportService;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.AllArgsConstructor;

import java.util.UUID;

@Path("/report/damage")
@AllArgsConstructor(onConstructor_ = @Inject)
@Singleton
public class DamageReportController {

    private final DamageReportService damageReportService;

    @GET
    @Path("/all")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAll() {
        return Response.ok(this.damageReportService.getAllDamageReports()).build();
    }

    @POST
    @Path("/from-draft/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response createFromDraft(@PathParam("id") UUID id) {
        return Response.status(Response.Status.CREATED)
                .entity(this.damageReportService.createFromDraft(id))
                .build();
    }
}
