package com.beautyshop.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.NOT_FOUND;

/** Serves only the fixed main image for a known demo SKU; no directory listing or manifest access. */
@RestController
class AnhSanPham_Controller {
    private static final Pattern SKU_DEMO = Pattern.compile("DEMO-[0-9]{3}(?:-[A-Z])?");
    private final Path imageRoot;

    AnhSanPham_Controller(@Value("${beautyshop.product-images.directory:./assets-raw/products}") String directory) {
        try {
            this.imageRoot = Path.of(directory).toRealPath();
            if (!Files.isDirectory(this.imageRoot)) throw new IllegalArgumentException("Product image path is not a directory");
        } catch (IOException e) {
            throw new IllegalStateException("Product image directory is unavailable", e);
        }
    }

    @GetMapping(value = "/product-images/{sku}/{filename:.+}", produces = MediaType.IMAGE_PNG_VALUE)
    ResponseEntity<Resource> image(@PathVariable String sku, @PathVariable String filename) {
        if (!SKU_DEMO.matcher(sku).matches()) throw new ResponseStatusException(NOT_FOUND);
        if (!filename.matches("(?:main|front|side|detail)\\.png")) throw new ResponseStatusException(NOT_FOUND);
        try {
            Path candidate = imageRoot.resolve(sku).resolve(filename).normalize();
            if (!candidate.startsWith(imageRoot) || !Files.isRegularFile(candidate)) throw new ResponseStatusException(NOT_FOUND);
            Path realFile = candidate.toRealPath();
            if (!realFile.startsWith(imageRoot) || !Files.isRegularFile(realFile)) throw new ResponseStatusException(NOT_FOUND);
            return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(new FileSystemResource(realFile));
        } catch (IOException e) {
            throw new ResponseStatusException(NOT_FOUND);
        }
    }
}
