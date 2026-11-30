package com.beautyshop.service;

import com.beautyshop.dto.AnhTheSanPham_Dto;
import com.beautyshop.dto.AnhTheSanPham_Dto.NguonAnh;
import com.beautyshop.repository.CuaHang_Repository;
import java.util.Set;
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AnhTheSanPham_Service {
    private static final Logger log = LoggerFactory.getLogger(AnhTheSanPham_Service.class);
    private final CuaHang_Repository cuaHangRepository;

    private final Set<String> boAnh;

    public AnhTheSanPham_Service(CuaHang_Repository cuaHangRepository,
            @Value("${beautyshop.product-images.directory:./assets-raw/products}") String directory,
            ObjectMapper mapper) throws IOException {
        var root = Path.of(directory);
        var manifest = root.resolve("manifest.json");
        var skuDayDu = new HashSet<String>();
        if (Files.isRegularFile(manifest)) {
            for (var entry : mapper.readTree(manifest.toFile())) {
                String sku = entry.path("sku").asText();
                if (sku.matches("DEMO-[0-9]{3}(?:-[A-Z])?") && List.of("front", "side", "detail").stream()
                        .allMatch(view -> entry.path("views").has(view) &&
                            Files.isRegularFile(root.resolve(sku).resolve(view + ".png")))) {
                    skuDayDu.add(sku);
                }
            }
        }
        this.boAnh = Set.copyOf(skuDayDu);
        this.cuaHangRepository = cuaHangRepository;
    }

    /** One batch query for the currently visible cards; never changes the purchase selection. */
    public Map<Long, AnhTheSanPham_Dto> anhThe(Collection<Long> maSanPham) {
        var ma = maSanPham.stream().filter(Objects::nonNull).distinct().toList();
        if (ma.isEmpty()) return Map.of();
        try {
            Map<Long, List<NguonAnh>> theoSanPham = new LinkedHashMap<>();
            for (var anh : cuaHangRepository.timAnhThe(ma)) {
                String url = anh.getUrlHinhAnh();
                if (url != null) theoSanPham.computeIfAbsent(anh.getMaSanPham(), k -> new ArrayList<>())
                    .add(new NguonAnh(url, anh.getTenBienThe() + " · " + anh.getSku(), anh.getSku()));
            }
            Map<Long, AnhTheSanPham_Dto> ketQua = new LinkedHashMap<>();
            theoSanPham.forEach((id, anh) -> {
                var nguon = anh.getFirst();
                boolean dayDu = boAnh.contains(nguon.sku()) && nguon.url().equals("/product-images/" + nguon.sku() + "/main.png");
                ketQua.put(id, dayDu ? AnhTheSanPham_Dto.boAnhSku(nguon) : AnhTheSanPham_Dto.tu(anh));
            });
            return ketQua;
        } catch (DataAccessException exception) {
            log.warn("Khong doc duoc anh the theo lo; giu anh chinh cua catalog.");
            return Map.of();
        }
    }
}
