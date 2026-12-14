package com.onix322.app.file.resource;

import com.onix322.ExifExtractor;
import com.onix322.app.file.resource.model.FileDownload;
import com.onix322.app.file.resource.model.FileUpload;
import com.onix322.config.Configuration;
import com.onix322.http.exception.client.BadRequestException;
import jakarta.inject.Inject;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

public class FileService {

    private final Configuration configuration;

    @Inject
    public FileService(Configuration configuration) {
        this.configuration = configuration;
    }

    public File upload(FileUpload fileUpload) {
        if (fileUpload == null) {
            throw new BadRequestException("File upload is required");
        }
        if (fileUpload.getData() == null || fileUpload.getData().length == 0) {
            throw new BadRequestException("File is empty");
        }
        if (fileUpload.getDraftId() == null) {
            throw new BadRequestException("Draft id is required");
        }

        Path directory = storageRoot().resolve("draft");
        String fileName = fileUpload.getDraftId() + "_" + System.currentTimeMillis()
                + extension(fileUpload.getFileName());
        Path target = directory.resolve(fileName);

        try {
            Files.createDirectories(directory);
            Files.write(target, fileUpload.getData());
            return target.toFile();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public FileDownload download(UUID id) {
        // stub
        return null;
    }

    public void move(File file, Path to) {
        try {
            Files.createDirectories(to.getParent());
            Files.move(file.toPath(), to, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void copy(File file, Path to) {
        try {
            Files.createDirectories(to.getParent());
            Files.copy(file.toPath(), to, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void delete(File file) {
        if (file == null) {
            return;
        }
        try {
            Files.deleteIfExists(file.toPath());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public Path storagePath(String scope, UUID key, String fileName) {
        return storageRoot().resolve(scope).resolve(key.toString()).resolve(fileName);
    }

    public static String extension(String name) {
        if (name == null) {
            return "";
        }
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot == name.length() - 1) {
            return "";
        }
        return name.substring(dot).replaceAll("[^A-Za-z0-9.]", "");
    }

    private Path storageRoot() {
        return Path.of(configuration.getProperty("storage.location", String.class));
    }
}
