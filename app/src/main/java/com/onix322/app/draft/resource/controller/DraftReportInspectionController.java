package com.onix322.app.draft.resource.controller;

import com.onix322.app.draft.resource.model.dao.DraftInspectionImage;
import com.onix322.app.draft.resource.model.dto.DraftReportDto;
import com.onix322.app.draft.resource.service.DraftReportInspectionService;
import com.onix322.app.file.resource.model.FileUpload;
import com.onix322.app.image.util.InspectionPerimeter;
import com.onix322.http.exception.client.BadRequestException;
import com.onix322.http.exception.client.NotFoundException;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.UUID;

@Path("/draft/report/inspection")
public class DraftReportInspectionController {

    private final DraftReportInspectionService draftService;

    @Inject
    public DraftReportInspectionController(DraftReportInspectionService draftService) {
        this.draftService = draftService;
    }

    @GET
    @Path("/all")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAll() {
        return Response.ok(draftService.getAll()).build();
    }

    @POST
    @Path("/create")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response create(DraftReportDto draftReportDto) {
        return Response.status(Response.Status.CREATED)
                .entity(this.draftService.create(draftReportDto))
                .build();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response get(@PathParam("id") UUID id) {
        return Response.ok(draftService.get(id)).build();
    }

    @PATCH
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response update(@PathParam("id") UUID id, DraftReportDto draftReportDto) {
        return Response.ok(draftService.update(id, draftReportDto)).build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") UUID id) {
        draftService.delete(id);
        return Response.noContent().build();
    }

    @POST
    @Path("/{id}/images")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response uploadImage(@PathParam("id") UUID id,
                                @FormDataParam("file") InputStream stream,
                                @FormDataParam("file") FormDataContentDisposition fileMeta,
                                @FormDataParam("inspectionPerimeter") InspectionPerimeter perimeter) {
        if (stream == null) {
            throw new BadRequestException("File is required");
        }
        byte[] data;
        try {
            data = stream.readAllBytes();
        } catch (IOException e) {
            throw new BadRequestException("Cannot read uploaded file", e);
        }
        FileUpload upload = FileUpload.builder()
                .draftId(id)
                .fileName(fileMeta != null ? fileMeta.getFileName() : null)
                .data(data)
                .build();
        return Response.status(Response.Status.CREATED)
                .entity(draftService.addImage(id, upload, perimeter))
                .build();
    }

    @DELETE
    @Path("/{id}/images/{imageId}")
    public Response deleteImage(@PathParam("id") UUID id, @PathParam("imageId") UUID imageId) {
        draftService.deleteImage(id, imageId);
        return Response.noContent().build();
    }

    @GET
    @Path("/{id}/images/{imageId}/raw")
    @Produces({"image/jpeg", "image/png", "image/webp", "image/gif",
            MediaType.APPLICATION_OCTET_STREAM})
    public Response getRawImage(@PathParam("id") UUID id, @PathParam("imageId") UUID imageId) {
        DraftInspectionImage image = draftService.getImage(id, imageId);
        java.nio.file.Path path = java.nio.file.Path.of(image.getPath());
        if (!Files.exists(path)) {
            throw new NotFoundException("Image file not found on the server");
        }
        try {
            String contentType = Files.probeContentType(path);
            String name = image.getName() == null ? imageId.toString() : image.getName();
            String fileName = name.replaceAll("[^A-Za-z0-9._-]", "_");
            return Response.ok(Files.newInputStream(path),
                            contentType != null ? contentType : MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                    .build();
        } catch (IOException e) {
            throw new NotFoundException("Image file not found on the server");
        }
    }
}
