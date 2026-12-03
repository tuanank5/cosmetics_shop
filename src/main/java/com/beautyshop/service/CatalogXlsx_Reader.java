package com.beautyshop.service;

import com.beautyshop.dto.NhapCatalog_Dto.BienTheNhap;
import com.beautyshop.dto.NhapCatalog_Dto.DongBaoCao;
import com.beautyshop.dto.NhapCatalog_Dto.SanPhamNhap;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class CatalogXlsx_Reader {
    public static final int SO_SAN_PHAM = 100;
    public static final int SO_BIEN_THE = 300;
    private static final int GIOI_HAN_TEP = 2 * 1024 * 1024;
    private static final int GIOI_HAN_MO_NEN = 12 * 1024 * 1024;
    private static final int GIOI_HAN_MOT_PHAN = 6 * 1024 * 1024;
    private static final int NGUONG_TY_LE = 256 * 1024;
    private static final int MAX_PARTS = 64;
    private static final String MIME_XLSX = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    private static final Set<String> MIME = Set.of("", MIME_XLSX, "application/octet-stream", "application/zip", "application/vnd.ms-excel");
    private static final Set<String> SHEETS = Set.of("PRODUCTS", "VARIANTS", "INSTRUCTIONS");
    private static final Set<String> XML_CAM = Set.of("externalReferences", "definedName", "formula", "formula1", "formula2");
    private static final Pattern PART = Pattern.compile(
        "\\[Content_Types\\]\\.xml|_rels/\\.rels|docProps/(?:app|core|custom)\\.xml|"
        + "xl/(?:workbook\\.xml|_rels/workbook\\.xml\\.rels|styles\\.xml|sharedStrings\\.xml|"
        + "theme/theme[0-9]+\\.xml|worksheets/sheet[0-9]+\\.xml)");
    private static final Pattern REF = Pattern.compile("[a-zA-Z0-9][a-zA-Z0-9_-]{0,63}");
    private static final Pattern NHOM_CHAM = Pattern.compile("[1-9][0-9]{0,2}(?:\\.[0-9]{3})+(?:,0+)?");
    private static final Pattern NHOM_PHAY = Pattern.compile("[1-9][0-9]{0,2}(?:,[0-9]{3})+(?:\\.0+)?");
    private static final Pattern NHOM_CACH = Pattern.compile("[1-9][0-9]{0,2}(?: [0-9]{3})+(?:[.,]0+)?");
    private static final List<String> SP = List.of("product_ref", "name", "category_id", "brand_id",
        "description", "ingredients", "usage_guide", "skin_type_tags", "active");
    private static final List<String> SP_VI = List.of("Mã sản phẩm trong tệp", "Tên sản phẩm", "ID danh mục", "ID thương hiệu",
        "Mô tả", "Thành phần", "Cách dùng", "Loại da phù hợp", "Hoạt động");
    private static final List<String> BT = List.of("product_ref", "variant_ref", "variant_name", "price_vnd", "stock_qty", "active");
    private static final List<String> BT_VI = List.of("Mã sản phẩm trong tệp", "Mã biến thể trong tệp", "Tên biến thể",
        "Giá (VNĐ)", "Tồn kho", "Hoạt động");

    public record DuLieu(String bam, List<SanPhamNhap> sanPham, List<BienTheNhap> bienThe, List<DongBaoCao> loi) {}
    public record TepAnToan(String bam,byte[] bytes) {}

    public DuLieu doc(MultipartFile tep) {
        var file=docGoiAnToan(tep);
        try(var sach=new XSSFWorkbook(new ByteArrayInputStream(file.bytes()))) {
            return docSach(file.bam(),sach);
        } catch(IllegalArgumentException ex){throw ex;}
        catch(IOException | RuntimeException ex){throw new IllegalArgumentException("Cấu trúc workbook XLSX không hợp lệ.",ex);}
    }

    /** Shared package/XML protection; CREATE and UPDATE validate their own sheet contracts afterwards. */
    public TepAnToan docGoiAnToan(MultipartFile tep) {
        String ten = Objects.toString(tep.getOriginalFilename(), "").toLowerCase(Locale.ROOT);
        String mime = Objects.toString(tep.getContentType(), "").split(";", 2)[0].strip().toLowerCase(Locale.ROOT);
        if (tep.isEmpty() || tep.getSize() > GIOI_HAN_TEP || !ten.endsWith(".xlsx") || !MIME.contains(mime)) {
            throw new IllegalArgumentException("Chọn tệp .xlsx tối đa 2 MiB.");
        }
        try (var in = tep.getInputStream()) {
            byte[] raw = in.readNBytes(GIOI_HAN_TEP + 1);
            if (raw.length > GIOI_HAN_TEP) throw new IllegalArgumentException("Tệp vượt quá 2 MiB.");
            byte[] anToan = goiXlsx(raw);
            return new TepAnToan(bam(raw),anToan);
        } catch (IOException | XMLStreamException exception) {
            throw new IllegalArgumentException("Không thể đọc cấu trúc XLSX an toàn.", exception);
        }
    }

    private byte[] goiXlsx(byte[] raw) throws IOException, XMLStreamException {
        var factory = XMLInputFactory.newDefaultFactory();
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
        factory.setXMLResolver((publicId, systemId, baseUri, namespace) -> { throw new XMLStreamException("External resource"); });
        var cacPhan = new HashSet<String>();
        var dungLuong = new ByteArrayOutputStream();
        int tong = 0;
        try (var zip = new ZipInputStream(new ByteArrayInputStream(raw));
             var sach = new ZipOutputStream(dungLuong)) {
            for (ZipEntry muc; (muc = zip.getNextEntry()) != null;) {
                String ten = muc.getName();
                if (!PART.matcher(ten).matches() || !cacPhan.add(ten) || cacPhan.size() > MAX_PARTS) {
                    throw new IllegalArgumentException("Workbook có cấu trúc, ảnh nhúng, macro hoặc liên kết không được hỗ trợ.");
                }
                int max = Math.min(GIOI_HAN_MOT_PHAN, GIOI_HAN_MO_NEN - tong);
                byte[] xml = zip.readNBytes(max + 1);
                if (xml.length > max || (xml.length >= NGUONG_TY_LE && muc.getCompressedSize() > 0
                        && xml.length > muc.getCompressedSize() * 100L)) {
                    throw new IllegalArgumentException("Workbook vượt giới hạn giải nén an toàn.");
                }
                tong += xml.length;
                kiemTraXml(factory, xml, ten);
                // Only the parts verified from the input stream are passed to the workbook library.
                sach.putNextEntry(new ZipEntry(ten));
                sach.write(xml);
                sach.closeEntry();
            }
        }
        if (!cacPhan.containsAll(Set.of("[Content_Types].xml", "_rels/.rels", "xl/workbook.xml", "xl/_rels/workbook.xml.rels"))) {
            throw new IllegalArgumentException("Thiếu cấu trúc workbook XLSX.");
        }
        return dungLuong.toByteArray();
    }

    private void kiemTraXml(XMLInputFactory factory, byte[] xml, String ten) throws XMLStreamException {
        var doc = factory.createXMLStreamReader(new ByteArrayInputStream(xml));
        int soO = 0;
        int soDong = 0;
        int doSau = 0;
        boolean sheet = ten.startsWith("xl/worksheets/");
        try {
            while (doc.hasNext()) {
                int event = doc.next();
                if (event == XMLStreamConstants.DTD || event == XMLStreamConstants.ENTITY_REFERENCE) {
                    throw new IllegalArgumentException("Workbook chứa DTD hoặc thực thể XML.");
                }
                if (event == XMLStreamConstants.END_ELEMENT) doSau--;
                if (event != XMLStreamConstants.START_ELEMENT) continue;
                if (++doSau > 64 || doc.getAttributeCount() > 64) {
                    throw new IllegalArgumentException("Cấu trúc XML của workbook vượt giới hạn an toàn.");
                }
                String tag = doc.getLocalName();
                if (sheet && (("c".equals(tag) && ++soO > 5000) || ("row".equals(tag) && ++soDong > SO_BIEN_THE + 1))) {
                    throw new IllegalArgumentException("Sheet vượt giới hạn hàng hoặc ô.");
                }
                if (XML_CAM.contains(tag)) {
                    throw new IllegalArgumentException("Không nhận công thức, tên vùng hoặc liên kết nhúng.");
                }
                if ("Relationship".equals(tag)) {
                    var dich = URI.create(Objects.toString(doc.getAttributeValue(null, "Target"), ""));
                    if ("External".equalsIgnoreCase(doc.getAttributeValue(null, "TargetMode")) || dich.isAbsolute()
                            || dich.getRawAuthority() != null || dich.getRawPath() == null
                            || !dich.getRawPath().equals(dich.getPath()) || dich.getRawPath().contains("..")
                            || dich.getRawFragment() != null || dich.getRawQuery() != null) {
                        throw new IllegalArgumentException("Không nhận liên kết ngoài workbook.");
                    }
                }
                String loai = Objects.toString(doc.getAttributeValue(null, "ContentType"), "").toLowerCase(Locale.ROOT);
                if (loai.contains("macroenabled") || loai.contains("vbaproject")) {
                    throw new IllegalArgumentException("Không nhận workbook có macro.");
                }
            }
        } finally {
            doc.close();
        }
    }

    private DuLieu docSach(String bam, XSSFWorkbook sach) {
        if (sach.getSheet("PRODUCTS") == null || sach.getSheet("VARIANTS") == null) {
            throw new IllegalArgumentException("Workbook phải có hai sheet PRODUCTS và VARIANTS.");
        }
        for (int i = 0; i < sach.getNumberOfSheets(); i++) {
            if (!SHEETS.contains(sach.getSheetName(i)) || sach.isSheetHidden(i) || sach.isSheetVeryHidden(i)) {
                throw new IllegalArgumentException("Sheet phải hiển thị và có tên đúng mẫu.");
            }
        }
        var sp = sach.getSheet("PRODUCTS");
        var bt = sach.getSheet("VARIANTS");
        var huongDan = sach.getSheet("INSTRUCTIONS");
        if (huongDan != null) {
            for (var row : huongDan) {
                for (var cell : row) {
                    if (cell.getCellType() == CellType.FORMULA) throw new IllegalArgumentException("Không nhận công thức trong INSTRUCTIONS.");
                }
            }
        }
        kiemTraSheet(sp, SP, SP_VI, SO_SAN_PHAM);
        kiemTraSheet(bt, BT, BT_VI, SO_BIEN_THE);
        List<SanPhamNhap> sanPham = new ArrayList<>();
        List<BienTheNhap> bienThe = new ArrayList<>();
        List<DongBaoCao> loi = new ArrayList<>();
        for (var row : sp) {
            var dong = (XSSFRow) row;
            if (dong.getRowNum() == 0 || trong(dong)) continue;
            try {
                kiemTraDong(dong, SP.size());
                String ten = chuoi(dong, 1);
                sanPham.add(new SanPhamNhap(dong.getRowNum() + 1, ref(dong, 0), ten, slug(ten),
                    ma(dong, 2, "ID danh mục"), ma(dong, 3, "ID thương hiệu"),
                    tuyChon(dong, 4), tuyChon(dong, 5), tuyChon(dong, 6), tuyChon(dong, 7), hoatDong(dong, 8)));
            } catch (IllegalArgumentException exception) {
                loi.add(loi(sp, dong, 0, exception.getMessage()));
            }
        }
        for (var row : bt) {
            var dong = (XSSFRow) row;
            if (dong.getRowNum() == 0 || trong(dong)) continue;
            try {
                kiemTraDong(dong, BT.size());
                var ton = so(dong, 4, "Tồn kho", false);
                if (ton.compareTo(BigDecimal.valueOf(Integer.MAX_VALUE)) > 0) throw new IllegalArgumentException("Tồn kho vượt giới hạn số nguyên.");
                bienThe.add(new BienTheNhap(dong.getRowNum() + 1, ref(dong, 1), ref(dong, 0), chuoi(dong, 2),
                    so(dong, 3, "Giá (VNĐ)", true), ton.intValueExact(), hoatDong(dong, 5)));
            } catch (IllegalArgumentException exception) {
                loi.add(loi(bt, dong, 1, exception.getMessage()));
            }
        }
        return new DuLieu(bam, sanPham, bienThe, loi);
    }

    private void kiemTraSheet(XSSFSheet sheet, List<String> keys, List<String> nhan, int gioiHan) {
        if (sheet.getLastRowNum() > gioiHan) throw new IllegalArgumentException(sheet.getSheetName() + " vượt giới hạn " + gioiHan + " dòng.");
        var header = sheet.getRow(0);
        if (header == null) throw new IllegalArgumentException("Thiếu hàng tiêu đề " + sheet.getSheetName() + ".");
        kiemTraDong(header, keys.size());
        for (int i = 0; i < keys.size(); i++) {
            String tieuDe = chuoi(header, i);
            if (!keys.get(i).equals(tieuDe) && !nhan.get(i).equals(tieuDe)) {
                throw new IllegalArgumentException("Tiêu đề và thứ tự cột " + sheet.getSheetName() + " phải theo mẫu.");
            }
        }
    }

    private void kiemTraDong(XSSFRow dong, int soCot) {
        for (var o : dong) {
            if (o.getCellType() == CellType.FORMULA) throw new IllegalArgumentException("Không nhận ô công thức.");
            if (o.getColumnIndex() >= soCot && o.getCellType() != CellType.BLANK) {
                throw new IllegalArgumentException("Dòng có cột ngoài mẫu.");
            }
        }
    }

    private boolean trong(XSSFRow dong) {
        for (var o : dong) {
            if (o.getCellType() != CellType.BLANK
                    && (o.getCellType() != CellType.STRING || !o.getStringCellValue().isBlank())) return false;
        }
        return true;
    }

    private DongBaoCao loi(XSSFSheet sheet, XSSFRow dong, int cot, String lyDo) {
        String ref = "";
        try {
            ref = ref(dong, cot);
        } catch (IllegalArgumentException ignored) {
            // Invalid references are not copied into the report.
        }
        return new DongBaoCao(sheet.getSheetName(), dong.getRowNum() + 1, ref, "—", "—", "Lỗi", lyDo);
    }

    private static String chuoi(XSSFRow dong, int cot) {
        XSSFCell o = dong.getCell(cot);
        if (o == null || o.getCellType() == CellType.BLANK) return "";
        if (o.getCellType() != CellType.STRING) throw new IllegalArgumentException("Cột " + (cot + 1) + " phải là văn bản.");
        return o.getStringCellValue().strip();
    }

    private static String tuyChon(XSSFRow dong, int cot) {
        String value = chuoi(dong, cot);
        return value.isEmpty() ? null : value;
    }

    private static String ref(XSSFRow dong, int cot) {
        var o = dong.getCell(cot);
        String value = o != null && o.getCellType() == CellType.NUMERIC
            ? so(dong, cot, "Mã trong tệp", false).toPlainString() : chuoi(dong, cot);
        if (!REF.matcher(value).matches()) throw new IllegalArgumentException("Mã trong tệp phải dài 1–64 ký tự, gồm chữ không dấu, số, _ hoặc -.");
        return value.toLowerCase(Locale.ROOT);
    }

    private static Long ma(XSSFRow dong, int cot, String nhan) {
        var value = so(dong, cot, nhan, false);
        if (value.signum() <= 0 || value.compareTo(BigDecimal.valueOf(Long.MAX_VALUE)) > 0) {
            throw new IllegalArgumentException(nhan + " phải là số nguyên dương hợp lệ.");
        }
        return value.longValueExact();
    }

    private static boolean hoatDong(XSSFRow dong, int cot) {
        var o = dong.getCell(cot);
        if (o != null && o.getCellType() == CellType.BOOLEAN) return o.getBooleanCellValue();
        String value = o != null && o.getCellType() == CellType.NUMERIC
            ? so(dong, cot, "Hoạt động", false).toPlainString() : chuoi(dong, cot).toLowerCase(Locale.ROOT);
        return switch (value) {
            case "true", "1", "có" -> true;
            case "false", "0", "không" -> false;
            default -> throw new IllegalArgumentException("Hoạt động phải là Có/Không, TRUE/FALSE hoặc 1/0.");
        };
    }

    private static BigDecimal so(XSSFRow dong, int cot, String nhan, boolean tien) {
        var o = dong.getCell(cot);
        try {
            if (o == null || o.getCellType() == CellType.BLANK) throw new NumberFormatException();
            String value;
            if (o.getCellType() == CellType.NUMERIC && !DateUtil.isCellDateFormatted(o)) {
                value = o.getRawValue();
            } else {
                value = chuoi(dong, cot).replace('\u00a0', ' ').replace('\u202f', ' ');
                if (tien) value = value.replaceFirst("(?iu)\\s*(?:₫|đ|VND)$", "").strip();
                if (value.length() > 48) throw new NumberFormatException();
                if (NHOM_CHAM.matcher(value).matches()) value = value.replace(".", "").replace(',', '.');
                else if (NHOM_PHAY.matcher(value).matches()) value = value.replace(",", "");
                else if (NHOM_CACH.matcher(value).matches()) value = value.replace(" ", "").replace(',', '.');
                else if (value.matches("[0-9]+(?:[.,]0+)?")) value = value.replace(',', '.');
                else throw new NumberFormatException();
            }
            if (value == null || value.length() > 48) throw new NumberFormatException();
            BigDecimal so = new BigDecimal(value);
            if (so.signum() == 0) return BigDecimal.ZERO;
            long chuSo = (long) so.precision() - so.scale();
            if (so.signum() < 0 || chuSo > (tien ? 15 : 19) || so.stripTrailingZeros().scale() > 0) throw new NumberFormatException();
            return so.setScale(0);
        } catch (ArithmeticException | IllegalArgumentException exception) {
            throw new IllegalArgumentException(nhan + " phải là số nguyên không âm hợp lệ.", exception);
        }
    }

    static String slug(String ten) {
        String value = Normalizer.normalize(ten.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
            .replaceAll("\\p{M}+", "").replace('đ', 'd').replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        return value.length() > 190 ? value.substring(0, 190).replaceFirst("-$", "") : value;
    }

    private String bam(byte[] file) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(file));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
