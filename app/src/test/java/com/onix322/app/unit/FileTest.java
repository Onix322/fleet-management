package com.onix322.app.unit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
public class FileTest {

    @Test
    void testFile() throws IOException {
        File file = new File("src/test/resources/fixtures/Maz341_1.jpeg");
        assertTrue(file.exists());

        Map<String, Object> attributes = Files.readAttributes(file.toPath(), "*");
        System.out.println(attributes);
    }
}
