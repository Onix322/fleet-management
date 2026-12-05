package com.onix322.app.image.resource.controller;

import com.onix322.app.image.resource.model.impl.dto.ImageGetRawDto;
import com.onix322.app.image.resource.service.ImageReportService;
import com.onix322.app.image.resource.service.ImageService;
import com.onix322.http.exception.client.NotFoundException;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.UUID;

@Path("/image/report")
public class ImageReportController {

    @Inject
    private ImageReportService service;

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
