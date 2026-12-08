package com.onix322.app.file.resource;

import com.onix322.app.file.resource.model.FileDownload;
import com.onix322.app.image.resource.model.ImageAbstract;
import com.onix322.app.image.resource.model.impl.dao.ImageReport;
import com.onix322.app.image.resource.model.impl.dto.ImageGetRawDto;
import com.onix322.app.file.resource.model.FileUpload;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.io.File;
import java.util.UUID;

@Path("/upload")
public class FileController {

    private final FileService service;

    @Inject
    public FileController(FileService service) {
        this.service = service;
    }

    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public Response uploadImage(FileUpload file) {
        String imageReport = service.upload(file);
        return Response.ok(imageReport).build();
    }

    @GET
    @Path("/raw/{id}") // TODO replace API from "/raw/{id}" to an empty path because it's not needed
    @Produces({"image/jpeg", "image/png", "image/webp", "image/gif",
            MediaType.APPLICATION_OCTET_STREAM})
    public Response download(@PathParam("id") UUID id) {
        FileDownload fileDownload = service.download(id);
        if (fileDownload.getStream() == null) {
            throw new NotFoundException("Image data not available");
        }
        String originalName = fileDownload.getName() == null
                ? id.toString()
                : fileDownload.getName();
        String fileName = originalName.replaceAll("[^A-Za-z0-9._-]", "_");
        return Response.ok(fileDownload.getStream())
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + fileName + "\"")
                .build();
    }
}
