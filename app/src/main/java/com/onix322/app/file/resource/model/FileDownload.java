package com.onix322.app.file.resource.model;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class FileDownload {
    private byte[] stream;
    private String name;
}
