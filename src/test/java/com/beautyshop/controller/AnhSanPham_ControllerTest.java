package com.beautyshop.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.server.ResponseStatusException;

class AnhSanPham_ControllerTest {
    @TempDir Path tempDir;

    @Test
    void servesOnlyExistingSkuMainAsPng() throws Exception {
        Path image = Files.createDirectories(tempDir.resolve("DEMO-001")).resolve("main.png");
        Files.write(image, new byte[] {1, 2, 3});
        var response = new AnhSanPham_Controller(tempDir.toString()).image("DEMO-001", "main.png");
        assertEquals(MediaType.IMAGE_PNG, response.getHeaders().getContentType());
        Resource body = response.getBody();
        assertEquals(image.toRealPath(), body.getFile().toPath());
    }

    @Test
    void servesOnlyNamedAngleFilesAndRejectsOtherPaths() throws Exception {
        Path image = Files.createDirectories(tempDir.resolve("DEMO-003")).resolve("front.png");
        Files.write(image, new byte[] {1, 2, 3});
        var controller = new AnhSanPham_Controller(tempDir.toString());
        assertEquals(MediaType.IMAGE_PNG, controller.image("DEMO-003", "front.png").getHeaders().getContentType());
        assertEquals(404, assertThrows(ResponseStatusException.class, () -> controller.image("DEMO-003", "manifest.json")).getStatusCode().value());
    }

    @Test
    void rejectsUnknownSkuAndMissingImage() throws Exception {
        var controller = new AnhSanPham_Controller(tempDir.toString());
        assertEquals(404, assertThrows(ResponseStatusException.class, () -> controller.image("../../secret", "main.png")).getStatusCode().value());
        Files.createDirectories(tempDir.resolve("DEMO-002"));
        assertEquals(404, assertThrows(ResponseStatusException.class, () -> controller.image("DEMO-002", "main.png")).getStatusCode().value());
    }

}
