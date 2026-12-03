package com.beautyshop.service;

import com.beautyshop.dto.BienTheSanPham_Form;
import com.beautyshop.repository.CapNhatSku_Repository;
import com.beautyshop.repository.CapNhatSku_Repository.Snapshot;
import jakarta.validation.Validator;
import java.io.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
@PreAuthorize("hasRole('ADMIN')")
public class CapNhatSkuExcel_Service {
    public static final List<String> HEADER=List.of("product_code","sku","variant_name","price_vnd","on_hand","active","version");
    private final CapNhatSku_Repository repository;
    private final CatalogXlsx_Reader reader;
    private final BienTheSanPham_Service variants;
    private final Validator validator;
    private final SuKienQuanTri_Service audit;
    public CapNhatSkuExcel_Service(CapNhatSku_Repository repository,CatalogXlsx_Reader reader,BienTheSanPham_Service variants,Validator validator,SuKienQuanTri_Service audit) {
        this.repository=repository;this.reader=reader;this.variants=variants;this.validator=validator;this.audit=audit;
    }
    public record Change(Snapshot before,String name,BigDecimal price,int onHand,boolean active) {
        public boolean changed(){return !name.equals(before.name()) || price.compareTo(before.price())!=0 || onHand!=before.onHand() || active!=before.active();}
    }
    public record Preview(UUID id,long actor,Instant expires,List<Change> rows,List<String> errors) {
        public boolean valid(){return !rows.isEmpty() && errors.isEmpty();}
    }
    public static String version(Snapshot s) {
        return ChiMucVector_Repository.hash(String.join("\n",Long.toString(s.product()),Long.toString(s.variant()),s.code(),s.sku(),s.name(),s.price().toPlainString(),Integer.toString(s.onHand()),Integer.toString(s.reserved()),Boolean.toString(s.active())));
    }

    @Transactional(readOnly=true)
    public byte[] template(String code) {
        if(code.length()>40 || !code.matches("[A-Za-z0-9_-]*"))throw new IllegalArgumentException("Mã SP không hợp lệ.");
        var rows=repository.template(code);
        if(rows.size()>300)throw new IllegalArgumentException("Có hơn 300 SKU. Hãy chọn mã sản phẩm cụ thể.");
        try(var book=new XSSFWorkbook();var out=new ByteArrayOutputStream()) {
            var sheet=book.createSheet("UPDATE_SKU");var header=sheet.createRow(0);
            for(int c=0;c<HEADER.size();c++)header.createCell(c).setCellValue(HEADER.get(c));
            int i=1;for(var s:rows) {
                var row=sheet.createRow(i++);
                row.createCell(0).setCellValue(s.code());row.createCell(1).setCellValue(s.sku());row.createCell(2).setCellValue(s.name());
                row.createCell(3).setCellValue(s.price().doubleValue());row.createCell(4).setCellValue(s.onHand());
                row.createCell(5).setCellValue(s.active());row.createCell(6).setCellValue(version(s));
            }
            var instructions=book.createSheet("INSTRUCTIONS");
            instructions.createRow(0).createCell(0).setCellValue("UPDATE: chỉ sửa tên biến thể, giá VND nguyên, tồn thực tế và active. Giữ mã SP, SKU, version; không thêm/xóa SKU hoặc sửa lịch sử đơn.");
            instructions.createRow(1).createCell(0).setCellValue("Tối đa 300 SKU. Tải mẫu mới khi có thay đổi kho/giá. Preview trước khi xác nhận, mọi dòng cùng transaction.");
            book.write(out);return out.toByteArray();
        }catch(IOException ex){throw new IllegalStateException("Chưa thể tạo mẫu cập nhật.");}
    }

    @Transactional(readOnly=true)
    public Preview preview(MultipartFile file) {
        var safe=reader.docGoiAnToan(file);var rows=new ArrayList<Change>();var errors=new ArrayList<String>();var seen=new HashSet<String>();
        try(var book=new XSSFWorkbook(new ByteArrayInputStream(safe.bytes()))) {
            if(book.getNumberOfSheets()>2 || book.getSheet("UPDATE_SKU")==null)throw new IllegalArgumentException("Cần mẫu UPDATE_SKU riêng; không dùng tệp CREATE hoặc export.");
            for(var sheet:book) {
                if(!Set.of("UPDATE_SKU","INSTRUCTIONS").contains(sheet.getSheetName()))throw new IllegalArgumentException("Sheet không thuộc hợp đồng UPDATE.");
                for(var row:sheet)for(var cell:row)if(cell.getCellType()==CellType.FORMULA)throw new IllegalArgumentException("UPDATE chỉ nhận giá trị tĩnh, không nhận công thức.");
            }
            var sheet=book.getSheet("UPDATE_SKU");var header=sheet.getRow(0);
            if(header==null || header.getLastCellNum()!=HEADER.size())throw new IllegalArgumentException("Header UPDATE không hợp lệ.");
            for(int c=0;c<HEADER.size();c++)if(!HEADER.get(c).equals(text(header.getCell(c))))throw new IllegalArgumentException("Header UPDATE không hợp lệ.");
            if(sheet.getLastRowNum()>300)throw new IllegalArgumentException("Tối đa 300 SKU.");
            for(int i=1;i<=sheet.getLastRowNum();i++) {
                try {
                    var row=sheet.getRow(i);if(row==null || row.getLastCellNum()>HEADER.size())throw new IllegalArgumentException("Dòng trống hoặc dư cột.");
                    String code=text(row.getCell(0)),sku=text(row.getCell(1));
                    if(!seen.add(sku))throw new IllegalArgumentException("SKU trùng trong tệp.");
                    var before=repository.find(code,sku);
                    if(!version(before).equals(text(row.getCell(6))))throw new IllegalArgumentException("SKU đã thay đổi sau khi tải mẫu; hãy tải mẫu mới.");
                    var change=new Change(before,text(row.getCell(2)).strip(),decimal(row.getCell(3)),decimal(row.getCell(4)).intValueExact(),bool(row.getCell(5)));
                    var form=form(change);
                    if(!validator.validate(form).isEmpty() || change.onHand()<before.reserved())throw new IllegalArgumentException("Tên/giá/tồn không hợp lệ hoặc tồn thấp hơn lượng giữ.");
                    if(before.active() && !change.active() && variants.demDonCuaBienThe(before.variant())>0)
                        throw new IllegalArgumentException("SKU còn đơn hoặc nghĩa vụ cần xử lý, chưa thể ngừng bán.");
                    rows.add(change);
                }catch(RuntimeException ex){errors.add("Dòng "+(i+1)+": "+(ex.getClass()==IllegalArgumentException.class?ex.getMessage():"Giá trị hoặc cấu trúc không hợp lệ."));}
            }
        }catch(IOException ex){throw new IllegalArgumentException("Không đọc được workbook UPDATE.");}
        if(rows.isEmpty())errors.add("Tệp không có SKU hợp lệ.");
        return new Preview(UUID.randomUUID(),SuKienQuanTri_Service.phienAdmin().getMaNguoiDung(),Instant.now().plusSeconds(900),List.copyOf(rows),List.copyOf(errors));
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public int apply(Preview preview) {
        var admin=audit.phienAdminHieuLuc();
        if(preview==null || preview.actor()!=admin.getMaNguoiDung() || !preview.valid())throw conflict();
        String hash=ChiMucVector_Repository.hash(preview.rows().toString());
        var receipt=repository.receipt(preview.id());
        if(receipt.isPresent())return receipt(receipt.get(),preview,hash);
        if(!preview.expires().isAfter(Instant.now()))throw conflict();
        var ordered=preview.rows().stream().sorted(Comparator.comparingLong(c->c.before().variant())).toList();
        ordered.forEach(c->repository.lock(c.before().variant()));
        receipt=repository.receipt(preview.id());
        if(receipt.isPresent())return receipt(receipt.get(),preview,hash);
        for(var c:ordered)if(!version(c.before()).equals(version(repository.find(c.before().code(),c.before().sku()))))throw conflict();
        for(var c:ordered) {
            var form=form(c);var errors=new BeanPropertyBindingResult(form,"form");
            variants.luu(c.before().product(),c.before().variant(),form,errors);
            if(errors.hasErrors())throw new IllegalArgumentException("Lô cập nhật bị hủy: "+errors.getAllErrors().getFirst().getDefaultMessage());
        }
        repository.receipt(preview.id(),admin.getMaNguoiDung(),hash,ordered.size());return ordered.size();
    }
    private static int receipt(CapNhatSku_Repository.Receipt receipt,Preview p,String hash) {
        if(receipt.actor()!=p.actor() || !receipt.hash().equals(hash))throw conflict();return receipt.count();
    }
    private static BienTheSanPham_Form form(Change c) {
        var f=new BienTheSanPham_Form();f.setTenBienThe(c.name());f.setGiaBan(c.price());f.setSoLuongTrongKho(c.onHand());f.setDangHoatDong(c.active());return f;
    }
    private static String text(Cell cell) {
        if(cell==null || cell.getCellType()!=CellType.STRING)throw new IllegalArgumentException("Mã/tên/phiên bản phải là text.");return cell.getStringCellValue();
    }
    private static BigDecimal decimal(Cell cell) {
        if(cell==null)throw new IllegalArgumentException("Thiếu số.");
        if(cell.getCellType()==CellType.NUMERIC)return new BigDecimal(((org.apache.poi.xssf.usermodel.XSSFCell)cell).getRawValue()).setScale(0,java.math.RoundingMode.UNNECESSARY);
        if(cell.getCellType()==CellType.STRING && cell.getStringCellValue().matches("[0-9]{1,15}"))return new BigDecimal(cell.getStringCellValue());
        throw new IllegalArgumentException("Cần số nguyên không âm.");
    }
    private static boolean bool(Cell cell) {
        if(cell!=null && cell.getCellType()==CellType.BOOLEAN)return cell.getBooleanCellValue();
        String value=text(cell);if(!Set.of("true","false").contains(value))throw new IllegalArgumentException("active phải là true/false.");return Boolean.parseBoolean(value);
    }
    private static ResponseStatusException conflict(){return new ResponseStatusException(HttpStatus.CONFLICT,"Bản xem trước đã thay đổi hoặc hết hạn. Hãy tải lại mẫu và xem trước.");}
}
