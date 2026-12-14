package com.onix322.app.draft.resource.controller;

import com.onix322.app.draft.resource.model.dto.DraftVanDto;
import com.onix322.app.draft.resource.model.dto.DraftVanGetDto;
import com.onix322.app.draft.resource.service.DraftVanService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/draft")
public class DraftVanController {

    private final DraftVanService draftVanService;

    @Inject
    public DraftVanController(DraftVanService draftVanService) {
        this.draftVanService = draftVanService;
    }

    @GET
    public String getDraft() {
        return "Draft";
    }

    @GET
    @Path("/all")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAll() {
        return Response.ok(draftVanService.getAll()).build();
    }

    @POST
    @Path("/create")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public DraftVanGetDto create(DraftVanDto draftVanDto) {
        return this.draftVanService.create(draftVanDto);
    }

    @DELETE
    public String deleteDraft() {
        return "Draft";
    }

    @PATCH
    public String patchDraft() {
        return "Draft";
    }
}
