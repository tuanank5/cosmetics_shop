package com.beautyshop.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
class AnhMinhHoa_Advice {
    private final Set<String> urls;

    AnhMinhHoa_Advice(ObjectMapper mapper, @Value("${beautyshop.product-images.directory:./assets-raw/products}") String directory)
            throws IOException {
        var file = Path.of(directory, "manifest.json");
        var minhHoa = new HashSet<String>();
        if (Files.isRegularFile(file)) {
            for (var entry : mapper.readTree(file.toFile())) {
                String sku = entry.path("sku").asText();
                if ("AI_ILLUSTRATION".equals(entry.path("status").asText())
                        && sku.matches("DEMO-[0-9]{3}(?:-[A-Z])?")
                        && entry.path("image").asText().equals("assets-raw/products/" + sku + "/main.png")) {
                    minhHoa.add("/product-images/" + sku + "/main.png");
                }
            }
        }
        urls = Set.copyOf(minhHoa);
    }

    @ModelAttribute("urlAnhMinhHoa")
    Set<String> urlAnhMinhHoa() {
        return urls;
    }
}
