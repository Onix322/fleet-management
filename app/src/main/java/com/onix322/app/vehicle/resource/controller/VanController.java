package com.onix322.app.vehicle.resource.controller;

import com.onix322.app.vehicle.resource.model.impl.dto.VanAddDto;
import com.onix322.app.vehicle.resource.model.impl.dto.VanUpdateDto;
import com.onix322.app.vehicle.resource.service.VanService;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.UUID;

@Path("/vehicle/van")
@Singleton
public class VanController {

    private final VanService vanService;

    @Inject
    public VanController(VanService vanService) {
        this.vanService = vanService;
    }

    @POST
    @Path("/from-draft/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response createFromDraft(@PathParam("id") UUID id) {
        return Response.status(Response.Status.CREATED)
                .entity(vanService.createFromDraft(id))
                .build();
    }

    @GET
    @Path("/all")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAll() {
        return Response.ok(vanService.getAllVans())
                .build();
    }

    @GET
    @Path("/vin/{vin}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getVanPageByVin(@PathParam("vin") String vin) {
        return Response.ok(vanService.getVanPageByVin(vin)).build();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getVanPage(@PathParam("id") UUID id) {
        return Response.ok(vanService.getVanPage(id))
                .build();
    }

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response update(@PathParam("id") UUID id, VanUpdateDto van) {
        return Response.ok(vanService.update(id, van))
                .build();
    }

    @DELETE
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response delete(@PathParam("id") UUID id) {
        return Response.ok(vanService.delete(id))
                .build();

    }
}
