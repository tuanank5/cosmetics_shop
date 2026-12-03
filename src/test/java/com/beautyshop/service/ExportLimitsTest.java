package com.beautyshop.service;

import com.beautyshop.dto.BoLocXuatExcel;
import com.beautyshop.security.PhienNguoiDung;
import java.io.ByteArrayInputStream;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static com.beautyshop.service.BaoCaoExcel_Writer.*;

class ExportLimitsTest {
    private Set<Path> spill()throws Exception {
        var directory=Path.of("runtime-private/exports");
        if(!Files.isDirectory(directory))return Set.of();
        try(var files=Files.list(directory)){return new HashSet<>(files.toList());}
    }
    @Test void tenThousandRowsAcceptedAndOversizeOutputCleansSpillFiles()throws Exception {
        var writer=new BaoCaoExcel_Writer();var before=spill();
        byte[] bytes=writer.write("Boundary",Map.of(),List.of(new Bang("Data",List.of(text("code","SKU")),Collections.nCopies(10_000,Map.of("code","00001")))));
        try(var book=new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            assertThat(book.getSheet("Data").getLastRowNum()).isEqualTo(10_000);
        }
        var random=new Random(34);var rows=new ArrayList<Map<String,Object>>();
        for(int i=0;i<1000;i++) {
            var source=new byte[22_500];random.nextBytes(source);
            rows.add(Map.of("code",Base64.getEncoder().encodeToString(source)));
        }
        assertThatThrownBy(()->writer.write("Large",Map.of(),List.of(new Bang("Data",List.of(text("code","SKU")),rows))))
            .isInstanceOfSatisfying(ResponseStatusException.class,e->assertThat(e.getStatusCode().value()).isEqualTo(503));
        assertThat(spill()).isEqualTo(before);
    }
    @Test void twoExportsProceedThirdIsRejectedAndSlotsRecoverAfterFailure()throws Exception {
        var repo=mock(com.beautyshop.repository.BaoCaoExcel_Repository.class);
        var audit=mock(SuKienQuanTri_Service.class);var writer=mock(BaoCaoExcel_Writer.class);
        var actor=mock(PhienNguoiDung.class);
        when(audit.phienAdminHieuLuc()).thenReturn(actor);
        when(audit.batDau(any(),anyString(),anyLong())).thenReturn(new SuKienQuanTri_Service.SuKien(1,SuKienQuanTri_Service.HanhDong.REPORT_EXPORT,"REPORT_USERS",1L,UUID.randomUUID()));
        var entered=new CountDownLatch(2);var release=new CountDownLatch(1);
        when(writer.write(anyString(),anyMap(),anyList())).thenAnswer(call->{entered.countDown();assertThat(release.await(10,TimeUnit.SECONDS)).isTrue();return new byte[]{1};});
        var service=new XuatExcel_Service(repo,null,null,null,null,null,writer,audit);
        var filter=new BoLocXuatExcel(Map.of());
        try(var pool=Executors.newFixedThreadPool(2)) {
            var a=pool.submit(()->service.export("users",filter,false));
            var b=pool.submit(()->service.export("users",filter,false));
            try {
                assertThat(entered.await(10,TimeUnit.SECONDS)).isTrue();
                assertThatThrownBy(()->service.export("users",filter,false))
                    .isInstanceOfSatisfying(ResponseStatusException.class,e->assertThat(e.getStatusCode().value()).isEqualTo(429));
            } finally {release.countDown();}
            assertThat(a.get(10,TimeUnit.SECONDS).bytes()).containsExactly(1);
            assertThat(b.get(10,TimeUnit.SECONDS).bytes()).containsExactly(1);
        }
        when(writer.write(anyString(),anyMap(),anyList())).thenThrow(new IllegalStateException("fixture"));
        assertThatThrownBy(()->service.export("users",filter,false)).isInstanceOf(IllegalStateException.class);
        doReturn(new byte[]{2}).when(writer).write(anyString(),anyMap(),anyList());
        assertThat(service.export("users",filter,false).bytes()).containsExactly(2);
    }
}
