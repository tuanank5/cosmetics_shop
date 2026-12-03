package com.beautyshop.service;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.*;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.streaming.SheetDataWriter;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class BaoCaoExcel_Writer {
    public static final int MAX_ROWS=10_000;
    private static final ZoneId ZONE=ZoneId.of("Asia/Ho_Chi_Minh");
    public enum Kieu { TEXT, SO, VND, UTC, NGAY, DIA_PHUONG }
    public record Cot(String key,String label,Kieu kieu) {}
    public record Bang(String name,List<Cot> columns,List<Map<String,Object>> rows) {}
    public static Cot text(String key,String label){return new Cot(key,label,Kieu.TEXT);}
    public static Cot number(String key,String label){return new Cot(key,label,Kieu.SO);}
    public static Cot money(String key,String label){return new Cot(key,label,Kieu.VND);}
    public static Cot utc(String key,String label){return new Cot(key,label,Kieu.UTC);}
    public static Cot date(String key,String label){return new Cot(key,label,Kieu.NGAY);}
    public static Cot local(String key,String label){return new Cot(key,label,Kieu.DIA_PHUONG);}

    /** Row spill files stay in the application workspace, including on Windows. */
    private static final class Workbook extends SXSSFWorkbook {
        Workbook(){super(100);}
        @Override protected SheetDataWriter createSheetDataWriter() throws IOException {
            return new SheetDataWriter(){
                @Override protected File createTempFile() throws IOException {
                    Path directory=Path.of("runtime-private/exports").toAbsolutePath().normalize();
                    Files.createDirectories(directory);
                    return Files.createTempFile(directory,"report-",".xml").toFile();
                }
            };
        }
    }

    public byte[] write(String title,Map<String,String> metadata,List<Bang> tables) {
        if(tables.stream().mapToLong(t->t.rows().size()).sum()>MAX_ROWS)throw tooLarge();
        try(var book=new Workbook();var out=new ByteArrayOutputStream()) {
            var formats=book.createDataFormat();
            var textStyle=book.createCellStyle();textStyle.setDataFormat(formats.getFormat("@"));
            var moneyStyle=book.createCellStyle();moneyStyle.setDataFormat(formats.getFormat("#,##0 \"₫\";[Red]-#,##0 \"₫\""));
            var timeStyle=book.createCellStyle();timeStyle.setDataFormat(formats.getFormat("dd/mm/yyyy hh:mm:ss"));
            var dateStyle=book.createCellStyle();dateStyle.setDataFormat(formats.getFormat("dd/mm/yyyy"));
            var header=book.createCellStyle();var font=book.createFont();font.setBold(true);header.setFont(font);
            var info=book.createSheet("Thông tin");
            put(info.createRow(0).createCell(0),title,textStyle);
            put(info.createRow(1).createCell(0),"Tạo lúc · Asia/Ho_Chi_Minh",textStyle);
            var created=info.getRow(1).createCell(1);created.setCellValue(LocalDateTime.now(ZONE));created.setCellStyle(timeStyle);
            int index=2;
            for(var entry:metadata.entrySet()) {
                var row=info.createRow(index++);put(row.createCell(0),entry.getKey(),textStyle);put(row.createCell(1),entry.getValue(),textStyle);
            }
            info.setColumnWidth(0,36*256);info.setColumnWidth(1,90*256);
            for(var table:tables) {
                var sheet=book.createSheet(table.name());var labels=sheet.createRow(0);
                for(int c=0;c<table.columns().size();c++) {
                    var column=table.columns().get(c);var cell=labels.createCell(c);put(cell,column.label(),header);
                    sheet.setColumnWidth(c,(column.kieu()==Kieu.TEXT?30:22)*256);
                }
                int rowIndex=1;
                for(var source:table.rows()) {
                    var row=sheet.createRow(rowIndex++);
                    for(int c=0;c<table.columns().size();c++) {
                        var column=table.columns().get(c);var value=source.get(column.key());var cell=row.createCell(c);
                        if(value==null)continue;
                        switch(column.kieu()) {
                            case TEXT -> put(cell,value.toString(),textStyle);
                            case SO,VND -> {
                                var decimal=new BigDecimal(value.toString());var numeric=decimal.doubleValue();
                                // Excel keeps only 15 significant digits; preserve larger totals exactly as text.
                                if(decimal.stripTrailingZeros().precision()>15||!Double.isFinite(numeric)
                                    ||decimal.compareTo(BigDecimal.valueOf(numeric))!=0) {
                                    var exact=decimal.toPlainString();if(exact.length()>32767)throw tooLarge();
                                    cell.setCellValue(exact);cell.setCellStyle(textStyle);
                                } else {
                                    cell.setCellValue(numeric);if(column.kieu()==Kieu.VND)cell.setCellStyle(moneyStyle);
                                }
                            }
                            case NGAY -> {cell.setCellValue(value instanceof LocalDate d?d:LocalDate.parse(value.toString()));cell.setCellStyle(dateStyle);}
                            case UTC,DIA_PHUONG -> {
                                var time=value instanceof java.sql.Timestamp t?t.toLocalDateTime():value instanceof LocalDateTime t?t:
                                    value instanceof Instant t?LocalDateTime.ofInstant(t,ZoneOffset.UTC):LocalDateTime.parse(value.toString().replace(' ','T'));
                                if(column.kieu()==Kieu.UTC)time=time.atOffset(ZoneOffset.UTC).atZoneSameInstant(ZONE).toLocalDateTime();
                                cell.setCellValue(time);cell.setCellStyle(timeStyle);
                            }
                        }
                    }
                }
                sheet.createFreezePane(0,1);
                sheet.setAutoFilter(new CellRangeAddress(0,Math.max(0,rowIndex-1),0,table.columns().size()-1));
            }
            // Avoid POI's second template temp file; only the bounded streaming row files are used.
            book.writeAvoidingTempFiles(new FilterOutputStream(out){
                private int size;
                @Override public void write(int b)throws IOException {if(++size>20_000_000)throw new IOException("Report limit");out.write(b);}
                @Override public void write(byte[] b,int off,int len)throws IOException {if((size+=len)>20_000_000)throw new IOException("Report limit");out.write(b,off,len);}
            });
            return out.toByteArray();
        } catch(IOException ex) {throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Chưa thể tạo tệp Excel.");}
    }

    private static void put(Cell cell,String value,CellStyle style) {
        if(value.length()>32767)throw tooLarge();
        String clean=value.replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]"," ");
        if(clean.matches("(?s)^[\\s\\p{Cc}\\uFEFF]*[=+@-].*"))clean="'"+clean;
        cell.setCellValue(clean);cell.setCellStyle(style);
    }
    public static ResponseStatusException tooLarge(){return new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,"Báo cáo vượt giới hạn 10.000 dòng. Hãy thu hẹp bộ lọc.");}
}
