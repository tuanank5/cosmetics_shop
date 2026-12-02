package com.beautyshop.service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;
import java.util.zip.CRC32;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import org.springframework.web.multipart.MultipartFile;

final class AnhCatalogUpload {
    private static final Pattern TEN_CAM = Pattern.compile("[\\p{Cntrl}<>:\"/\\\\|?*]");
    private static final byte[] PNG = {(byte) 137, 80, 78, 71, 13, 10, 26, 10};
    private static final int GIOI_HAN_CHIEU = 2048;
    static final int GIOI_HAN_BYTE = 2 * 1024 * 1024;

    private AnhCatalogUpload() {}

    static Anh doc(MultipartFile tapTin) {
        String ten = Objects.toString(tapTin.getOriginalFilename(), "").toLowerCase(Locale.ROOT);
        if (ten.length() > 255 || ten.startsWith(".") || !ten.equals(ten.strip()) || TEN_CAM.matcher(ten).find()
                || tapTin.getSize() > GIOI_HAN_BYTE) {
            throw new IllegalArgumentException("Tên tệp không hợp lệ hoặc ảnh vượt quá 2 MB.");
        }
        try (var nguon = tapTin.getInputStream()) {
            byte[] duLieu = nguon.readNBytes(GIOI_HAN_BYTE + 1);
            if (duLieu.length > GIOI_HAN_BYTE) {
                throw new IllegalArgumentException("Ảnh vượt quá 2 MB.");
            }
            String dinhDang = dinhDang(duLieu);
            String mime = "png".equals(dinhDang) ? "image/png" : "image/jpeg";
            boolean dungDuoi = ten.endsWith("." + dinhDang) || ("jpg".equals(dinhDang) && ten.endsWith(".jpeg"));
            if (!dungDuoi || !mime.equalsIgnoreCase(tapTin.getContentType())) {
                throw new IllegalArgumentException("Nội dung, đuôi tệp và kiểu ảnh PNG hoặc JPEG phải khớp.");
            }
            return new Anh(dinhDang, docAnh(duLieu, dinhDang));
        } catch (IOException exception) {
            throw new IllegalArgumentException("Không thể đọc ảnh đã chọn.", exception);
        }
    }

    private static String dinhDang(byte[] duLieu) {
        if (Arrays.equals(duLieu, 0, Math.min(duLieu.length, PNG.length), PNG, 0, PNG.length)) {
            kiemTraPng(duLieu);
            return "png";
        }
        int cuoi = duLieu.length - 1;
        if (cuoi >= 4 && duLieu[0] == (byte) 0xff && duLieu[1] == (byte) 0xd8 && duLieu[2] == (byte) 0xff
                && duLieu[cuoi - 1] == (byte) 0xff && duLieu[cuoi] == (byte) 0xd9) {
            return "jpg";
        }
        throw anhHong();
    }

    private static void kiemTraPng(byte[] duLieu) {
        var input = ByteBuffer.wrap(duLieu).position(PNG.length);
        var crc = new CRC32();
        while (input.remaining() >= 12) {
            int doDai = input.getInt();
            int batDau = input.position();
            int loai = input.getInt();
            if (doDai < 0 || doDai > input.remaining() - Integer.BYTES) throw anhHong();
            input.position(input.position() + doDai);
            crc.reset();
            crc.update(duLieu, batDau, Integer.BYTES + doDai);
            if (crc.getValue() != Integer.toUnsignedLong(input.getInt())) throw anhHong();
            if (loai == 0x49454e44 && doDai == 0 && !input.hasRemaining()) return; // IEND
        }
        throw anhHong();
    }

    private static BufferedImage docAnh(byte[] duLieu, String dinhDang) throws IOException {
        try (var input = new MemoryCacheImageInputStream(new ByteArrayInputStream(duLieu))) {
            var readers = ImageIO.getImageReadersByFormatName(dinhDang);
            if (!readers.hasNext()) throw new IOException("Thiếu bộ đọc ảnh.");
            var reader = readers.next();
            try {
                var canhBao = new AtomicBoolean();
                reader.addIIOReadWarningListener((nguon, noiDung) -> canhBao.set(true));
                reader.setInput(input, true, true);
                int rong = reader.getWidth(0);
                int cao = reader.getHeight(0);
                if (rong < 1 || cao < 1 || rong > GIOI_HAN_CHIEU || cao > GIOI_HAN_CHIEU) {
                    throw new IllegalArgumentException("Ảnh phải có kích thước tối đa 2048 × 2048 px.");
                }
                BufferedImage anh = reader.read(0);
                if (canhBao.get()) throw anhHong();
                return anh;
            } finally {
                reader.dispose();
            }
        }
    }

    private static IllegalArgumentException anhHong() {
        return new IllegalArgumentException("Tệp hỏng hoặc không phải ảnh PNG/JPEG hợp lệ.");
    }

    record Anh(String dinhDang, BufferedImage hinh) {}
}
