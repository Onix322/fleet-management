package com.onix322.app.image.resource.controller;

import com.onix322.app.image.resource.model.impl.dto.ImageGetRawDto;
import com.onix322.app.image.resource.model.impl.dto.ImageProfileCreateDto;
import com.onix322.app.image.resource.model.impl.dto.ImageProfileDto;
import com.onix322.app.image.resource.model.impl.dto.ImageProfileUpdateDto;
import com.onix322.app.image.resource.service.ImageProfileService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.UUID;

@Path("/image/profile")
public class ImageProfileController {

    private final ImageProfileService service;

    @Inject
    public ImageProfileController(ImageProfileService service) {
        this.service = service;
    }

    @POST
    @Path("/create")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response create(ImageProfileCreateDto imageProfile) {
        return Response.status(Response.Status.CREATED)
                .entity(service.create(imageProfile))
                .build();
    }

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response update(@PathParam("id") UUID id, ImageProfileUpdateDto imageProfile) {
        return Response.ok(service.update(id, imageProfile)).build();
    }

    @DELETE
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response delete(@PathParam("id") UUID id) {
        return Response.status(Response.Status.OK)
                .entity(service.delete(id))
                .build();
    }

    @GET
    @Path("/all")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAll() {
        return Response.ok(service.getAllProfiles()).build();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getById(@PathParam("id") UUID id) {
        return Response.ok(service.getProfileById(id)).build();
    }

    @GET
    @Path("/raw/{id}")
    @Produces({"image/jpeg", "image/png", "image/webp", "image/gif",
            MediaType.APPLICATION_OCTET_STREAM})
    public Response getRawImage(@PathParam("id") UUID id) {
        ImageGetRawDto imageProfile = service.getRawImage(id);
        if (imageProfile.getData() == null) {
            throw new NotFoundException("Image data not available");
        }
        String originalName = imageProfile.getName() == null
                ? id.toString()
                : imageProfile.getName();
        String fileName = originalName.replaceAll("[^A-Za-z0-9._-]", "_");
        return Response.ok(imageProfile.getData(), imageProfile.getContentType())
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + fileName + "\"")
                .build();
    }
}
