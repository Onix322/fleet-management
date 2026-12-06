package com.onix322;

import java.io.File;

public interface ExifExtractor {

    ImageMetadata extract(File file);

}
