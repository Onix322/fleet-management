package com.onix322.app.file.resource;

import com.onix322.ExifExtractor;
import com.onix322.ImageMetadata;
import com.onix322.app.file.resource.model.FileDownload;
import com.onix322.app.file.resource.model.FileUpload;
import com.onix322.config.Configuration;
import com.onix322.http.exception.client.BadRequestException;
import jakarta.inject.Inject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

public class FileService {

    private final Configuration configuration;
    private final ExifExtractor exifExtractor;

    @Inject
    public FileService(Configuration configuration, ExifExtractor exifExtractor) {
        this.configuration = configuration;
        this.exifExtractor = exifExtractor;
    }

    public File upload(FileUpload fileUpload) {
        if (fileUpload == null) {
            throw new BadRequestException("File upload is required");
        }
        if (fileUpload.getData() == null) {
            throw new BadRequestException("File is required");
        }

        if (fileUpload.getData().length == 0) {
            throw new BadRequestException("File is empty");
        }

        if (fileUpload.getDraftId() == null) {
            throw new BadRequestException("Draft id is required");
        }

        // 1. capture bytes
        byte[] fileData = fileUpload.getData();

        // 2. create a file
        String storageLocation = configuration.getProperty("storage.location", String.class) + File.pathSeparator + "draft";

        String fileName = fileUpload.getDraftId() + "_" + System.currentTimeMillis();
        File file = new File(storageLocation + File.pathSeparator + fileName);

        // 3. save it in storage draft
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(fileData);
            return file;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public FileDownload download(UUID id) {
        // stub
        return null;
    }

    public void move(File file, Path to) {
        // stub
    }

    public void copy(File file, Path to) {
        // stub
    }
}
