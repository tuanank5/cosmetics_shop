package com.beautyshop.service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class AnhCatalogUploadTest {
    @Test
    void docPngVaJpegTheoNoiDung() throws Exception {
        var png = AnhCatalogUpload.doc(tep("Ảnh sản phẩm.PNG", "image/png", anh("png", 23)));
        var jpeg = AnhCatalogUpload.doc(tep("anh.jpeg", "image/jpeg", anh("jpg", 27)));
        assertThat(png.dinhDang()).isEqualTo("png");
        assertThat(png.hinh().getWidth()).isEqualTo(23);
        assertThat(jpeg.dinhDang()).isEqualTo("jpg");
        assertThat(jpeg.hinh().getWidth()).isEqualTo(27);
    }

    @Test
    void tuChoiGiaDangHongKichThuocVaTenTep() throws Exception {
        byte[] png = anh("png", 23);
        byte[] hongCrc = png.clone();
        hongCrc[hongCrc.length - 1] ^= 1;
        byte[] jpg = anh("jpg", 23);
        for (var upload : new MockMultipartFile[] {
                tep("anh.jpg", "image/jpeg", png), tep("anh.png", "image/jpeg", png),
                tep("anh.jpg", "image/jpeg", Arrays.copyOf(jpg, jpg.length - 2)),
                tep("anh.png", "image/png", hongCrc), tep("anh.png", "image/png", Arrays.copyOf(png, 30)),
                tep("anh.svg", "image/svg+xml", "<svg/>".getBytes(java.nio.charset.StandardCharsets.UTF_8)),
                tep("../anh.png", "image/png", png), tep("C:\\anh.png", "image/png", png),
                tep("anh\n.png", "image/png", png), tep("anh.png", "image/png", new byte[2 * 1024 * 1024 + 1]),
                tep("anh.png", "image/png", anh("png", 2049))}) {
            assertThatIllegalArgumentException().isThrownBy(() -> AnhCatalogUpload.doc(upload));
        }
    }

    private MockMultipartFile tep(String ten, String mime, byte[] duLieu) {
        return new MockMultipartFile("gallerySlots[0].file", ten, mime, duLieu);
    }

    private byte[] anh(String dinhDang, int rong) throws Exception {
        var output = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(rong, 10, BufferedImage.TYPE_INT_RGB), dinhDang, output);
        return output.toByteArray();
    }
}
