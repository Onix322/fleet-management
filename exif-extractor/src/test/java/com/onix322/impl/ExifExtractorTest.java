package com.onix322.impl;

import com.onix322.AspectRatio;
import com.onix322.ExifExtractor;
import com.onix322.ImageMetadata;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class ExifExtractorTest {

    @TempDir
    Path tempDir;

    private ExifExtractor exifExtractor;

    @BeforeEach
    void setUp() {
        exifExtractor = new ExifExtractorImpl();
    }

    @Test
    void extractsDimensionsAndAspectRatioFromJpeg() throws IOException {
        File file = image(tempDir.resolve("photo.jpg"), "jpg", 640, 480);

        ImageMetadata metadata = exifExtractor.extract(file);

        assertEquals(640, metadata.getDimensions().width);
        assertEquals(480, metadata.getDimensions().height);
        assertEquals(new AspectRatio(4, 3), metadata.getAspectRatio());
        assertEquals("image/jpeg", metadata.getEntries().get("detected_mime_type"));
        assertFalse(metadata.getEntries().isEmpty());
    }

    @Test
    void extractsDimensionsAndAspectRatioFromPng() throws IOException {
        File file = image(tempDir.resolve("photo.png"), "png", 1920, 1080);

        ImageMetadata metadata = exifExtractor.extract(file);

        assertEquals(1920, metadata.getDimensions().width);
        assertEquals(1080, metadata.getDimensions().height);
        assertEquals(new AspectRatio(16, 9), metadata.getAspectRatio());
        assertEquals("image/png", metadata.getEntries().get("detected_mime_type"));
    }

    @Test
    void normalizesEntryKeys() {
        File file = assertDoesNotThrow(() -> image(tempDir.resolve("keys.jpg"), "jpg", 100, 50));

        ImageMetadata metadata = exifExtractor.extract(file);

        assertTrue(metadata.getEntries().keySet().stream()
                        .allMatch(key -> key.equals(key.toLowerCase())),
                "all keys must be lower case");
        assertTrue(metadata.getEntries().containsKey("image_width"));
        assertTrue(metadata.getEntries().containsKey("detected_mime_type"));
    }

    @Test
    void failsOnMissingFile() {
        File missing = tempDir.resolve("missing.jpg").toFile();

        RuntimeException exception = assertThrows(RuntimeException.class, () -> exifExtractor.extract(missing));
        assertTrue(exception.getCause() instanceof IOException);
    }

    /**
     * Drop real phone files (heic, dng, jpeg) into src/test/resources/fixtures to verify them.
     * The test is skipped when the directory is empty or missing.
     */
    @Test
    void extractsRealFixturesWhenPresent() throws IOException {
        Path fixtures = Path.of("src/test/resources/fixtures");
        assumeTrue(Files.isDirectory(fixtures), "no fixtures directory");

        List<Path> files;
        try (Stream<Path> stream = Files.list(fixtures)) {
            files = stream.filter(Files::isRegularFile).toList();
        }
        assumeTrue(!files.isEmpty(), "no fixtures present");

        for (Path fixture : files) {
            ImageMetadata metadata = exifExtractor.extract(fixture.toFile());

            assertTrue(metadata.getDimensions().width > 0, "width missing for " + fixture.getFileName());
            assertTrue(metadata.getDimensions().height > 0, "height missing for " + fixture.getFileName());
            assertTrue(metadata.getAspectRatio().value() > 0, "aspect ratio missing for " + fixture.getFileName());
        }
    }

    private static File image(Path path, String format, int width, int height) throws IOException {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        assertTrue(ImageIO.write(image, format, path.toFile()), "cannot write " + format);
        return path.toFile();
    }

    @Test
    void printMetadataFromFixtures() throws IOException {
        Path fixtures = Path.of("src/test/resources/fixtures");
        assumeTrue(Files.isDirectory(fixtures), "no fixtures directory");

        List<Path> files;
        try (Stream<Path> stream = Files.list(fixtures)) {
            files = stream.filter(Files::isRegularFile).toList();
        }
        assumeTrue(!files.isEmpty(), "no fixtures present");

        for (Path fixture : files) {
            ImageMetadata metadata = exifExtractor.extract(fixture.toFile());
            System.out.println(metadata);
        }
    }
}
