package com.onix322.app.file.resource.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@AllArgsConstructor
@Builder
@Getter
public class FileUpload {
    private UUID draftId;
    private String fileName;
    private byte[] data;
}
