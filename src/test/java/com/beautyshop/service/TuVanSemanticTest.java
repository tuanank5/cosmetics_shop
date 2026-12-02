package com.beautyshop.service;

import com.beautyshop.ai.AiMetrics;
import com.beautyshop.ai.RagProvider;
import com.beautyshop.repository.DanhGia_Store;
import com.beautyshop.repository.TriThuc_Repository;
import com.beautyshop.repository.TriThuc_Repository.TheSanPham;
import java.math.BigDecimal;
import java.net.SocketTimeoutException;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.FutureTask;
import java.util.concurrent.RejectedExecutionException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class TuVanSemanticTest {
    private final TriThuc_Repository catalog = mock(TriThuc_Repository.class);
    private final ChiMucVector_Repository vector = mock(ChiMucVector_Repository.class);
    private final EmbeddingModel embedding = mock(EmbeddingModel.class);
    private final ChatModel model = mock(ChatModel.class);
    private final ObjectProvider<RagProvider> provider = mock();
    private final KhoTriThuc_Service kho = new KhoTriThuc_Service(catalog, Set.of());
    private final AiMetrics metrics = new AiMetrics();
    private final ExecutorService worker = mock(ExecutorService.class);
    private final TuVan_Service service = new TuVan_Service(kho, provider, metrics, null, vector, catalog,
        mock(DanhGia_Store.class), true, worker);

    private final List<TheSanPham> catalogFixture = List.of(
        product(1, "VAN-4", "Moisturizing Cream", "Vanicream", "Da khô, da nhạy cảm", 245000, 5),
        product(2, "CER-1", "Moisturizing Cream", "CeraVe", "Da khô", 355000, 5),
        product(3, "OIL-1", "Fresh Face Wash", "Fixture A", "Da dầu", 199000, 3),
        product(4, "OIL-2", "Daily Facial Cleanser", "Fixture B", "Da dầu, da nhạy cảm", 250000, 4),
        product(5, "OIL-3", "Foaming Face Wash", "Fixture C", "Da dầu", 180000, 0),
        product(6, "UNK-1", "Moisture Cream", "Fixture D", null, 200000, 4),
        product(7, "OIL-4", "Daily Hydration Cream", "Fixture E", "Da dầu", 350000, 5));

    @BeforeEach void fixture() {
        when(worker.submit(org.mockito.ArgumentMatchers.<Callable<Object>>any())).thenAnswer(invocation -> {
            var task = new FutureTask<>(invocation.<Callable<Object>>getArgument(0));
            task.run();
            return task;
        });
        when(catalog.bienTheCongKhai()).thenReturn(catalogFixture);
        when(catalog.theCongKhai()).thenReturn(catalogFixture);
        when(catalog.sanPhamCongKhai()).thenReturn(catalogFixture.stream().map(sp -> new TriThuc_Repository.SanPham(
            sp.slug(), sp.name(), sp.brand(), sp.id() >= 3 && sp.id() <= 5 ? "Làm sạch" : "Dưỡng ẩm")).toList());
        when(provider.getIfAvailable()).thenReturn(new RagProvider(embedding, model));
        when(vector.hoatDong()).thenReturn(true);
        when(vector.soDoan()).thenReturn(7);
        when(vector.cheDo()).thenReturn("json");
        var hits = new double[]{0.32, 0.34, 0.41, 0.47, 0.60, 0.91, 0.33};
        var candidates = kho.tatCa().stream().map(source -> {
            int i = Integer.parseInt(source.slug().substring(8)) - 1;
            var hash = ChiMucVector_Repository.hash(source.tieuDe() + "\n" + source.noiDung());
            return new ChiMucVector_Repository.KetQua(source.ma() + ":0", hash, hits[i]);
        }).toList();
        when(vector.search(any())).thenReturn(candidates);
        when(embedding.embed(anyString())).thenReturn(new float[1536]);
        when(model.call(anyString())).thenReturn("0");
    }

    @AfterEach void cleanup() { service.dongWorker(); }

    @Test void findsTheNamedVanicreamAndUsesTheRequestedSku() {
        assertThat(service.hoi("Vanicream Moisturizing Cream giá bao nhiêu?").products())
            .extracting(TheSanPham::sku).containsExactly("VAN-4");
        assertThat(service.hoi("VAN-4 còn hàng không?").products()).extracting(TheSanPham::sku).containsExactly("VAN-4");
    }

    @ParameterizedTest
    @ValueSource(strings = {"Tôi có làn da dầu, dễ nổi mụn. BeautyShop hiện có những sản phẩm nào phù hợp với loại da dầu của tôi?",
        "Co san pham nao cho da nhon?", "Da mặt đổ dầu nên chọn gì?"})
    void equivalentVietnameseQuestionsRankEligibleProductsBelowOldThreshold(String text) {
        when(model.call(anyString())).thenReturn("1,2,3");
        var answer = service.hoi(text);
        assertThat(answer.products()).extracting(TheSanPham::sku).containsExactly("OIL-2", "OIL-1", "OIL-4");
        assertThat(answer.productReasons()).hasSize(3).allSatisfy((id, reason) -> assertThat(reason).contains("Da dầu"));
        assertThat(answer.getCitations()).hasSize(3);
        verify(embedding).embed(contains("Loại da: da dầu"));
        verify(model).call(argThat((String prompt) -> !prompt.contains("Moisture Cream") && !prompt.contains("Foaming Face Wash")));
    }

    @Test void distinguishesDrySensitiveUseAndCombinedNeeds() {
        assertThat(service.hoi("Da khô chọn gì?").products()).extracting(TheSanPham::sku).containsExactly("CER-1", "VAN-4");
        assertThat(service.hoi("Có gì cho da dễ kích ứng?").products()).extracting(TheSanPham::sku).containsExactly("OIL-2", "VAN-4");
        assertThat(service.hoi("Cần cấp ẩm").products()).extracting(TheSanPham::sku).containsExactly("UNK-1", "CER-1", "OIL-4");
        assertThat(service.hoi("Sữa rửa mặt cho da nhờn dưới 250k").products()).extracting(TheSanPham::sku).containsExactly("OIL-1");
    }

    @ParameterizedTest
    @ValueSource(strings = {"Tôi cần sản phẩm cho da dầu.", "Da thường, da dầu nên dùng sản phẩm nào?",
        "Da dầu dễ nổi mụn nên dùng gì?", "Da dau mun dung san pham nao de giam mun?",
        "Da hay đổ dầu và dễ nổi mụn chọn gì?", "Da dầu nên dùng gì để giảm mụn?"})
    void onlySuggestsDocumentedSkinMatch(String question) {
        var verified = product(8, "QA05-OIL", "Fixture Face Wash", "QA05", "Da thường, da dầu", 430000, 9);
        when(catalog.bienTheCongKhai()).thenReturn(List.of(verified, catalogFixture.get(4), catalogFixture.get(5)));
        var answer = service.hoi(question);
        assertThat(answer.products()).containsExactly(verified);
        assertThat(answer.productReasons().get(8L)).contains("Da thường, da dầu");
        if (NhuCauTuVan.tu(question).contains("mun")) {
            assertThat(answer.noiDung()).contains("chưa có căn cứ").doesNotContain("giúp giảm mụn");
        }
    }

    @Test void bothSkinTypesBudgetAndUnsupportedClaim() {
        assertThat(service.hoi("Tôi có da khô và nhạy cảm.").products()).extracting(TheSanPham::sku).containsExactly("VAN-4");
        assertThat(service.hoi("Sản phẩm dưỡng ẩm dưới 300.000 đồng.").products()).extracting(TheSanPham::sku)
            .containsExactlyInAnyOrder("VAN-4","UNK-1");
        var unsupported = service.hoi("Sản phẩm nào giúp giảm mụn?");
        assertThat(unsupported.products()).isEmpty();
        assertThat(unsupported.noiDung()).contains("chưa có bằng chứng");
    }

    @Test void appliesBudgetBoundsAndSelectsLiveVariants() {
        assertThat(service.hoi("Có sản phẩm dưới 200.000đ?").products()).extracting(TheSanPham::sku).containsExactly("OIL-1");
        assertThat(service.hoi("Tìm mỹ phẩm từ 200 đến 250 nghìn.").products())
            .extracting(TheSanPham::sku).containsExactly("UNK-1", "OIL-2", "VAN-4");
        assertThat(service.hoi("Tìm sản phẩm cho da dầu trên 250k").products())
            .extracting(TheSanPham::sku).containsExactly("OIL-4");
        var replacement = new TheSanPham(3, "OIL-1-B", "Fresh Face Wash", "Fixture A", null,
            new BigDecimal("190000"), 2, "fixture-3", 31, "15 ml", "Da dầu");
        when(model.call(anyString())).thenAnswer(invocation -> {
            when(catalog.bienTheCongKhai()).thenReturn(List.of(replacement));
            return "1";
        });
        assertThat(service.hoi("Fresh Face Wash dưới 250k").products()).containsExactly(replacement);
    }

    @Test void failsClosedForUnsupportedQuestionsAndStockChanges() {
        for (String text : List.of("Quỹ đạo Sao Hải Vương?", "Sản phẩm nào giúp giảm mụn?",
                "Kem kiềm dầu cho da dầu", "Kem dưỡng dành cho da dầu không chứa retinol?", "Có gì cho da dễ nổi mụn?")) {
            assertThat(service.hoi(text).products()).isEmpty();
        }
        verifyNoInteractions(model);
        assertThat(service.hoi("OIL-3").products()).singleElement().satisfies(sp -> assertThat(sp.availability()).isZero());
        when(model.call(anyString())).thenAnswer(invocation -> {
            when(catalog.bienTheCongKhai()).thenReturn(List.of());
            return "1";
        });
        assertThat(service.hoi("Sữa rửa mặt cho da dầu").products()).isEmpty();
        verify(model).call(contains("Câu hỏi: Sữa rửa mặt cho da dầu"));
        assertThat(metrics.snapshot().busy()).isZero();
    }

    @Test void rejectedWorkerFallsBackToCurrentVerifiedCatalog() {
        doThrow(new RejectedExecutionException("fixture worker busy"))
            .when(worker).submit(org.mockito.ArgumentMatchers.<Callable<Object>>any());
        var answer = service.hoi("Sữa rửa mặt cho da dầu dưới 220k");
        assertThat(answer.aiKhongKhaDung()).isTrue();
        assertThat(answer.products()).extracting(TheSanPham::sku).containsExactly("OIL-1");
        assertThat(metrics.snapshot().busy()).isOne();
        assertThat(metrics.snapshot().deadline()).isZero();
        assertThat(metrics.snapshot().workerErrors()).isZero();
        verifyNoInteractions(model, embedding);
    }

    @ParameterizedTest
    @ValueSource(strings = {"401", "429", "timeout"})
    void fallsBackToVerifiedCatalogOnProviderFailure(String kind) {
        RuntimeException error = switch (kind) {
            case "401" -> HttpClientErrorException.create(org.springframework.http.HttpStatus.UNAUTHORIZED, "fixture", null, null, null);
            case "429" -> HttpClientErrorException.create(org.springframework.http.HttpStatus.TOO_MANY_REQUESTS, "fixture", null, null, null);
            default -> new ResourceAccessException("fixture", new SocketTimeoutException());
        };
        when(model.call(anyString())).thenThrow(error);
        var answer = service.hoi("Sữa rửa mặt cho da dầu dưới 220k");
        assertThat(answer.aiKhongKhaDung()).isTrue();
        assertThat(answer.products()).extracting(TheSanPham::sku).containsExactly("OIL-1");
    }

    @ParameterizedTest
    @ValueSource(strings = {"1,1", "1,6", "1,2,3,4", "SKU tự tạo", "1,0"})
    void rejectsDuplicateOutOfRangeOrInventedModelSelections(String reply) {
        when(model.call(anyString())).thenReturn(reply);
        assertThat(service.hoi("Sữa rửa mặt cho da dầu").products()).isEmpty();
    }

    private static TheSanPham product(long id, String sku, String name, String brand, String skin, int price, int stock) {
        return new TheSanPham(id, sku, name, brand, null, new BigDecimal(price), stock, "fixture-" + id, id, "30 ml", skin);
    }
}
