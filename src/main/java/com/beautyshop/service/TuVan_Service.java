package com.beautyshop.service;

import org.springframework.security.access.prepost.PreAuthorize;
import com.beautyshop.ai.RagProvider;
import com.beautyshop.ai.AiMetrics;
import com.beautyshop.service.KhoTriThuc_Service.Nguon;
import com.beautyshop.service.KhoTriThuc_Service.SanPham;
import jakarta.annotation.PreDestroy;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import com.beautyshop.repository.TriThuc_Repository.TheSanPham;

@Service
public class TuVan_Service {
    private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger(TuVan_Service.class);
    private static final String THIEU_NGUON = "Chưa đủ thông tin đã kiểm nguồn để trả lời câu hỏi này.";
    private static final String FAQ_LABEL = "Trả lời từ câu hỏi thường gặp";
    private static final String RAG_LABEL = "Tư vấn AI từ thông tin cửa hàng đã kiểm tra";
    private static final String CATALOG_LABEL = "Gợi ý từ danh mục đã kiểm tra";
    private static final int CHUNK = 550;
    private static final Pattern BIEN_THE = Pattern.compile("(?U)\\s+");
    private static final Set<String> TU_DEM = Set.of("toi", "ban", "cho", "the", "nao", "sao", "gi", "bao", "nhieu",
        "o", "cua", "co", "va", "la", "duoc", "mot", "cach", "nhu", "hay", "ve", "coi", "xem", "shop");

    private final ChiMucVector_Repository vector;
    private final com.beautyshop.repository.TriThuc_Repository catalog;
    private final com.beautyshop.repository.DanhGia_Store reviews;
    private final AiMetrics metrics;
    private final SuKienQuanTri_Service audit;
    private final boolean enabled;
    private final KhoTriThuc_Service kho;
    private final ObjectProvider<RagProvider> provider;
    private final AtomicBoolean dangNap = new AtomicBoolean();
    private final ThreadPoolExecutor worker = new ThreadPoolExecutor(2, 2, 0, TimeUnit.SECONDS, new SynchronousQueue<>());
    private volatile ChiMuc chiMuc;

    TuVan_Service(KhoTriThuc_Service kho, ObjectProvider<RagProvider> provider,
                  AiMetrics metrics, SuKienQuanTri_Service audit, ChiMucVector_Repository vector,
                  com.beautyshop.repository.TriThuc_Repository catalog, com.beautyshop.repository.DanhGia_Store reviews,
                  @Value("${app.ai.enabled:false}") boolean enabled) {
        this.vector = vector;
        this.catalog = catalog;
        this.reviews = reviews;
        this.metrics = metrics;
        this.audit = audit;
        this.enabled = enabled;
        this.kho = kho;
        this.provider = provider;
    }

    public boolean daCauHinh() { return enabled && provider.getIfAvailable() != null; }

    @PreAuthorize("hasRole('ADMIN')")
    public TrangThai trangThai() {
        var hienTai = chiMuc;
        return new TrangThai(enabled, provider.getIfAvailable() != null, vector.hoatDong() ? vector.soDoan() : hienTai == null ? 0 : hienTai.fragments().size(),
            hienTai == null ? null : hienTai.capNhat(), dangNap.get(), metrics.snapshot());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void napLai() {
        var event = audit.batDau(SuKienQuanTri_Service.HanhDong.AI_REINDEX, "AI_INDEX", 1L);
        var ai = provider.getIfAvailable();
        if (ai == null) {
            throw new IllegalStateException("Tư vấn AI đang tắt. Khách vẫn có thể tra cứu câu hỏi thường gặp.");
        }
        if (!dangNap.compareAndSet(false, true)) {
            throw new IllegalStateException("Đang nạp lại dữ liệu.");
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCompletion(int status) { dangNap.set(false); }
        });
        try {
            if (vector.hoatDong()) vector.khoaDoiSoat();
            var previous = chiMuc;
            var nguon = kho.tatCa();
            var moi = gioiHan(() -> metrics.duringIndex(() -> taoChiMuc(ai, nguon)), 30);
            if (vector.hoatDong()) vector.apply(moi.thayDoi());
            audit.thanhCong(event, 1L, previous == null ? 0 : previous.fragments().size(), moi.fragments().size());
            TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override public void afterCommit() { chiMuc = moi; }
                });
        } catch (KhongKhaDung exception) {
            throw new IllegalStateException("Không thể làm mới nguồn tư vấn. Vui lòng kiểm tra dịch vụ AI và thử lại.");
        }
    }

    public TraLoi hoi(String cauHoi) {
        if (!NoiDungTuVan.choPhep(cauHoi, 500)) {
            return new TraLoi("Hướng dẫn", "Chỉ hỗ trợ câu hỏi chung về sản phẩm và mua sắm. "
                + "Vui lòng bỏ dữ liệu cá nhân. BeautyShop không tư vấn chẩn đoán hoặc điều trị.", null, null, null, null, true);
        }
        var q = NoiDungTuVan.chuanHoa(cauHoi);
        if (q.contains("ban chay") || q.contains("yeu thich nhat") || q.contains("danh gia cao")) return xepHang(q);
        var hienTai = chiMuc;
        var ai = provider.getIfAvailable();
        if (ai == null || hienTai == null && !vector.hoatDong()) {
            return duPhong(cauHoi);
        }
        try {
            return gioiHan(() -> tuVan(ai, hienTai, cauHoi), 12);
        } catch (KhongKhaDung exception) {
            return duPhong(cauHoi);
        }
    }

    private ChiMuc taoChiMuc(RagProvider ai, List<Nguon> nguon) {
        var fragments = new LinkedHashMap<String, Doan>();
        var documents = documents(nguon, fragments);
        var store = SimpleVectorStore.builder(ai.embedding()).build();
        ChiMucVector_Repository.ThayDoi thayDoi = null;
        if (vector.hoatDong()) {
            thayDoi = vector.prepare(documents, ai.embedding());
        } else if (!documents.isEmpty()) {
            store.add(documents);
        }
        return new ChiMuc(store, Map.copyOf(fragments), Instant.now(),thayDoi);
    }

    List<Document> documents(String slug) {
        var sources = kho.tatCa().stream().filter(n -> slug.equals(n.slug())).toList();
        return documents(sources, new LinkedHashMap<>());
    }

    private List<Document> documents(List<Nguon> nguon, Map<String, Doan> fragments) {
        var documents = new ArrayList<Document>();
        var cards = catalog.theCongKhai().stream().collect(Collectors.toMap(p -> p.slug(), p -> p));
        for (var muc : nguon) {
            int index = 0;
            for (String doan : chiaDoan(muc.noiDung())) {
                String id = muc.ma() + ":" + index++;
                fragments.put(id, new Doan(muc, doan));
                var metadata = new LinkedHashMap<String, Object>();
                metadata.put("source", muc.url());
                if (muc.slug() != null) {
                    var card = cards.get(muc.slug());
                    if (card == null) continue;
                    metadata.put("slug", muc.slug());
                    metadata.put("sku", card.sku());
                }
                if (muc.capNhat() != null) {
                    metadata.put("updated_at", muc.capNhat().toString());
                }
                documents.add(new Document(id, noiDungEmbedding(fragments.get(id)), metadata));
            }
        }
        return documents;
    }

    private void themDoan(Map<String, Doan> fragments, Nguon nguon) {
        var chunks = chiaDoan(nguon.noiDung());
        for (int i = 0; i < chunks.size(); i++) fragments.put(nguon.ma() + ":" + i, new Doan(nguon, chunks.get(i)));
    }

    private static String noiDungEmbedding(Doan doan) { return doan.nguon().tieuDe() + "\n" + doan.noiDung(); }

    private TraLoi tuVan(RagProvider ai, ChiMuc index, String cauHoi) {
        var traCuu = timSanPham(cauHoi);
        var faq = kho.faq();
        boolean persistent = vector.hoatDong();
        boolean daNap = persistent ? vector.soDoan() > 0 : index != null;
        var hienHanh = new LinkedHashMap<String, Doan>();
        faq.forEach(nguon -> themDoan(hienHanh, nguon));
        traCuu.catalog().forEach(sp -> themDoan(hienHanh, sp.nguon()));
        kho.daDuyet().forEach(nguon -> themDoan(hienHanh, nguon));
        var diem = new LinkedHashMap<String, Double>();
        int soVector = 0;
        if (daNap) {
            String query = traCuu.nhuCau().embedding(cauHoi);
            if (persistent) {
                var ketQua = vector.search(ai.embedding().embed(query));
                soVector = ketQua.size();
                for (var row : ketQua) {
                    var doan = hienHanh.get(row.id());
                    if (doan != null && ChiMucVector_Repository.hash(noiDungEmbedding(doan)).equals(row.hash())) {
                        diem.put(row.id(), row.diem());
                    }
                }
            } else {
                var ketQua = index.store().similaritySearch(SearchRequest.builder().query(query).topK(16).build());
                soVector = ketQua.size();
                for (var row : ketQua) {
                    var cu = index.fragments().get(row.getId());
                    if (cu != null && cu.equals(hienHanh.get(row.getId())) && row.getScore() != null) {
                        diem.put(row.getId(), row.getScore());
                    }
                }
            }
        }
        String mode = daNap ? persistent ? vector.cheDo() : "memory" : "catalog_keyword";
        LOG.info("AI retrieval={} intent={} vector_candidates={} rejected_stale_or_unpublished={} scores={} below_055={}",
            mode, traCuu.nhanTieuChi(), soVector, soVector - diem.size(),
            diem.values().stream().map(value -> Math.round(value * 1000) / 1000.0).toList(),
            diem.values().stream().filter(value -> value < 0.55).count());

        var faqTrung = timFaq(cauHoi, faq);
        if (!uuTienFaq(traCuu, faqTrung) && traCuu.laTimSanPham()) {
            return chonSanPham(ai, cauHoi, traCuu, hienHanh, diem);
        }
        var tuHoi = tuKhoa(cauHoi);
        var doan = hienHanh.entrySet().stream().filter(e -> e.getValue().nguon().slug() == null)
            .filter(e -> !tuHoi.isEmpty() && diemTuKhoa(tuHoi, e.getValue().nguon().tieuDe()) >= nguongTuKhoa(tuHoi))
            .sorted(java.util.Comparator.<Map.Entry<String, Doan>>comparingDouble(e -> {
                double score = diem.getOrDefault(e.getKey(), 0.0);
                return score >= 0.55 ? score : 0;
            }).reversed().thenComparing(java.util.Comparator.comparingLong(
                (Map.Entry<String, Doan> e) -> diemTuKhoa(tuHoi, e.getValue().nguon().tieuDe())).reversed()))
            .limit(4).map(Map.Entry::getValue).toList();
        LOG.info("AI faq candidates={} rejected_title={}", doan.size(),
            hienHanh.values().stream().filter(d -> d.nguon().slug() == null).count() - doan.size());
        if (doan.isEmpty()) return thieuNguon(RAG_LABEL);
        var prompt = new StringBuilder("Chọn đúng một số thứ tự hoặc 0 nếu thiếu thông tin.\n");
        for (int i = 0; i < doan.size(); i++) {
            prompt.append("Đoạn ").append(i + 1).append(": ").append(doan.get(i).noiDung()).append('\n');
        }
        String luaChon = goiModel(ai, prompt, cauHoi);
        if (luaChon == null || !luaChon.matches("[1-4]") || Integer.parseInt(luaChon) > doan.size()) {
            LOG.info("AI selection=faq status=rejected");
            return thieuNguon(RAG_LABEL);
        }
        var chon = doan.get(Integer.parseInt(luaChon) - 1);
        return coNguon(RAG_LABEL, chon.nguon(), chon.noiDung());
    }

    private TraLoi chonSanPham(RagProvider ai, String cauHoi, TraCuu traCuu,
            Map<String, Doan> doan, Map<String, Double> diem) {
        var ungVien = ungVien(traCuu);
        if (ungVien.isEmpty()) return traSanPham(RAG_LABEL, traCuu, List.of());
        var diemTheoSanPham = new LinkedHashMap<String, Double>();
        diem.forEach((id, score) -> diemTheoSanPham.merge("product:" + doan.get(id).nguon().slug(), score, Math::max));
        var xepHang = ungVien.stream().sorted(java.util.Comparator.comparingDouble((SanPham sp) ->
            diemTheoSanPham.getOrDefault(sp.nguon().ma(), -2.0)).reversed()).limit(6).toList();
        var prompt = new StringBuilder("""
            Chọn tối đa 3 sản phẩm khác nhau thực sự phù hợp. Trả các số thứ tự cách nhau bằng dấu phẩy,
            hoặc 0 nếu thiếu bằng chứng. Chỉ dựa trên dữ liệu, không suy diễn công dụng hoặc tạo nội dung.
            """);
        for (int i = 0; i < xepHang.size(); i++) {
            var sp = xepHang.get(i);
            prompt.append("Sản phẩm ").append(i + 1).append(": ").append(sp.nguon().noiDung())
                .append(". Giá VND: ").append(sp.the().priceVnd())
                .append(". Khả dụng: ").append(sp.the().availability()).append('\n');
        }
        String luaChon = goiModel(ai, prompt, cauHoi);
        var chiSo = luaChon != null && luaChon.matches("[1-6](?:\\s*,\\s*[1-6]){0,2}")
            ? Arrays.stream(luaChon.split(",")).map(String::strip).map(Integer::parseInt).toList() : List.<Integer>of();
        boolean hopLe = !chiSo.isEmpty() && Set.copyOf(chiSo).size() == chiSo.size()
            && chiSo.stream().allMatch(i -> i <= xepHang.size());
        boolean modelTuChoi = "0".equals(luaChon);
        LOG.info("AI selection=product status={} selected={}", hopLe ? "valid" : modelTuChoi ? "zero" : "invalid", chiSo.size());
        if (!hopLe && !modelTuChoi) return thieuNguon(RAG_LABEL);

        var chon = hopLe ? chiSo.stream().map(i -> xepHang.get(i - 1)).toList() : xepHang.stream().limit(3).toList();
        var moiNhat = timSanPham(cauHoi);
        var theoSlug = ungVien(moiNhat).stream().collect(Collectors.toMap(sp -> sp.the().slug(), sp -> sp));
        var hopLeHienTai = chon.stream().map(sp -> theoSlug.get(sp.the().slug()))
            .filter(java.util.Objects::nonNull).toList();
        LOG.info("AI selected_products={} rejected_revalidation={}", hopLeHienTai.size(), chon.size() - hopLeHienTai.size());
        return traSanPham(modelTuChoi ? CATALOG_LABEL : RAG_LABEL, moiNhat, hopLeHienTai);
    }

    private String goiModel(RagProvider ai, StringBuilder prompt, String cauHoi) {
        if (Thread.currentThread().isInterrupted()) throw new KhongKhaDung();
        String response = ai.chat().call(prompt.append("\nCâu hỏi: ").append(cauHoi).toString());
        return response == null ? null : response.strip();
    }

    private TraCuu timSanPham(String cauHoi) {
        var products = kho.sanPham(catalog.bienTheCongKhai());
        var nhuCau = NhuCauTuVan.doc(cauHoi);
        var trungSku = products.stream().filter(nhuCau::dungSku).toList();
        if (!trungSku.isEmpty()) {
            return new TraCuu(NhuCauTuVan.doc(NhuCauTuVan.boTen(cauHoi, trungSku.getFirst().the().sku())),
                trungSku, products, "sku");
        }
        var trungTen = products.stream().filter(nhuCau::dungTen).toList();
        if (trungTen.isEmpty()) return new TraCuu(nhuCau, products, products, "criteria");
        var trungHang = trungTen.stream().filter(nhuCau::dungThuongHieu).toList();
        if (!trungHang.isEmpty()) trungTen = trungHang;
        var ten = trungTen.stream().max(java.util.Comparator.comparingInt(sp -> sp.the().name().length())).orElseThrow().the().name();
        var dungTen = trungTen.stream().filter(sp -> NhuCauTuVan.tu(sp.the().name()).equals(NhuCauTuVan.tu(ten))).toList();
        return new TraCuu(NhuCauTuVan.doc(NhuCauTuVan.boTen(cauHoi, ten)), dungTen, products, "name");
    }

    private List<SanPham> ungVien(TraCuu traCuu) {
        var daChon = new LinkedHashMap<String, SanPham>();
        var loai = new java.util.TreeMap<String, Integer>();
        var brands = traCuu.products().stream().filter(traCuu.nhuCau()::dungThuongHieu)
            .map(sp -> sp.the().brand()).collect(Collectors.toSet());
        for (var sp : traCuu.products()) {
            String lyDo = !brands.isEmpty() && !brands.contains(sp.the().brand()) ? "brand"
                : traCuu.nhuCau().lyDoLoai(sp, traCuu.traCuuCuThe());
            if (lyDo != null) loai.merge(lyDo, 1, Integer::sum);
            else daChon.putIfAbsent(sp.the().slug(), sp);
        }
        LOG.info("AI catalog intent={} sku_candidates={} eligible_products={} rejected={}",
            traCuu.nhanTieuChi(), traCuu.products().size(), daChon.size(), loai);
        return List.copyOf(daChon.values());
    }

    private TraLoi traSanPham(String nhan, TraCuu traCuu, List<SanPham> chon) {
        if (chon.isEmpty()) {
            String lyDo = traCuu.nhuCau().hieuQuaVoiMun()
                ? "Catalog chưa có bằng chứng đã kiểm tra về công dụng đối với mụn để đề xuất sản phẩm theo yêu cầu."
                : "Chưa tìm thấy sản phẩm có đủ thông tin catalog và đáp ứng các điều kiện bạn hỏi.";
            return thieuNguon(nhan).voiThe(THIEU_NGUON + " " + lyDo, List.of(), null, Map.of());
        }
        var lyDo = chon.stream().collect(Collectors.toMap(sp -> sp.the().id(), traCuu.nhuCau()::lyDo));
        var the = chon.stream().map(SanPham::the).toList();
        String text = traCuu.nhuCau().deNoiMun() || traCuu.nhuCau().hieuQuaVoiMun()
            ? "Các gợi ý dựa trên loại da ghi trong catalog. BeautyShop chưa có căn cứ ở đây để xác nhận hiệu quả đối với mụn."
            : "Sản phẩm khớp với thông tin bạn hỏi trong danh mục BeautyShop.";
        return thieuNguon(nhan).voiThe(text, the, null, lyDo);
    }

    private TraLoi duPhong(String question) {
        var faq = timFaq(question, kho.faq()).voiAiKhongKhaDung();
        var traCuu = timSanPham(question);
        if (uuTienFaq(traCuu, faq) || !traCuu.laTimSanPham()) return faq;
        LOG.info("AI retrieval=catalog_fallback intent={}", traCuu.nhanTieuChi());
        return traSanPham(CATALOG_LABEL, traCuu, ungVien(traCuu).stream().limit(3).toList()).voiAiKhongKhaDung();
    }

    private boolean uuTienFaq(TraCuu traCuu, TraLoi faq) {
        return faq.url() != null && !traCuu.traCuuCuThe() && traCuu.nhuCau().loaiDa().isEmpty()
            && traCuu.nhuCau().congDung().isEmpty() && !traCuu.nhuCau().deNoiMun();
    }

    private record TraCuu(NhuCauTuVan nhuCau, List<SanPham> products, List<SanPham> catalog, String loai) {
        boolean traCuuCuThe() { return !loai.equals("criteria"); }
        boolean laTimSanPham() { return traCuuCuThe() || nhuCau.coTieuChi() || nhuCau.thieuChungCu(); }
        String nhanTieuChi() { return traCuuCuThe() ? loai + (nhuCau.coTieuChi() ? "+" + nhuCau.loaiTieuChi() : "") : nhuCau.loaiTieuChi(); }
    }

    private TraLoi xepHang(String question) {
        var all = catalog.theCongKhai();
        var byId = all.stream().collect(Collectors.toMap(p -> p.id(), p -> p));
        List<Long> ids;
        String criteria;
        if (question.contains("ban chay")) {
            criteria = "Số lượng bán trong đơn đã thu tiền trong 30 ngày qua";
            ids = catalog.banChay();
        } else if (question.contains("yeu thich nhat")) {
            criteria = "Số lượt trong danh sách yêu thích hiện tại";
            ids = catalog.yeuThich();
        } else {
            criteria = "Điểm trung bình từ ít nhất 3 đánh giá đã duyệt";
            try {
                ids = reviews.tomTatNhieu(byId.keySet(),null).entrySet().stream()
                    .filter(e -> e.getValue().soLuong() >= 3)
                    .sorted(java.util.Comparator.<Map.Entry<Long,com.beautyshop.repository.DanhGia_Store.TomTatDanhGia>>
                        comparingDouble(e -> (double)e.getValue().tongSao()/e.getValue().soLuong()).reversed()
                        .thenComparingLong(Map.Entry::getKey)).map(Map.Entry::getKey).toList();
            } catch (org.springframework.dao.DataAccessException unavailable) { ids = List.of(); }
        }
        var cards = ids.stream().map(byId::get).filter(java.util.Objects::nonNull).limit(5).toList();
        return thieuNguon(FAQ_LABEL).voiThe(cards.isEmpty() ? "Chưa đủ dữ liệu để xếp hạng. " + criteria : criteria, cards, criteria);
    }

    private TraLoi timFaq(String cauHoi, List<Nguon> faq) {
        Set<String> tuKhoa = tuKhoa(cauHoi);
        if (tuKhoa.isEmpty()) {
            return thieuNguon(FAQ_LABEL);
        }
        Nguon totNhat = null;
        long diemCao = 0;
        for (var muc : faq) {
            long diem = diemTuKhoa(tuKhoa, muc.tieuDe());
            if (diem > diemCao) {
                diemCao = diem;
                totNhat = muc;
            }
        }
        if (totNhat == null || diemCao < nguongTuKhoa(tuKhoa)) {
            return thieuNguon(FAQ_LABEL);
        }
        return coNguon(FAQ_LABEL, totNhat, chiaDoan(totNhat.noiDung()).stream().findFirst().orElse(""));
    }

    private long diemTuKhoa(Set<String> tuHoi, String tieuDe) {
        var tuNguon = tuKhoa(tieuDe);
        return tuHoi.stream().filter(tuNguon::contains).count();
    }

    private int nguongTuKhoa(Set<String> tuHoi) {
        return Math.max(1, Math.min(tuHoi.size(), Math.max(2, (tuHoi.size() + 1) / 2)));
    }

    private Set<String> tuKhoa(String text) {
        return Arrays.stream(NoiDungTuVan.chuanHoa(text).split("[^a-z0-9]+"))
            .filter(tu -> tu.length() > 1 && !TU_DEM.contains(tu)).collect(Collectors.toSet());
    }

    private List<String> chiaDoan(String text) {
        var doan = new ArrayList<String>();
        var dangViet = new StringBuilder();
        for (String tu : BIEN_THE.split(text.strip())) {
            if (tu.isEmpty()) {
                continue;
            }
            if (!dangViet.isEmpty() && dangViet.length() + tu.length() + 1 > CHUNK) {
                doan.add(dangViet.toString());
                dangViet.setLength(0);
            }
            if (tu.length() > CHUNK) {
                for (int start = 0; start < tu.length();) {
                    int end = Math.min(tu.length(), start + CHUNK);
                    if (end < tu.length() && Character.isHighSurrogate(tu.charAt(end - 1))) {
                        end--;
                    }
                    doan.add(tu.substring(start, end));
                    start = end;
                }
            } else {
                if (!dangViet.isEmpty()) {
                    dangViet.append(' ');
                }
                dangViet.append(tu);
            }
        }
        if (!dangViet.isEmpty()) {
            doan.add(dangViet.toString());
        }
        return doan;
    }

    private <T> T gioiHan(Callable<T> tacVu, int giay) {
        final java.util.concurrent.Future<T> future;
        try {
            future = worker.submit(tacVu);
        } catch (RejectedExecutionException exception) {
            metrics.workerFailed(AiMetrics.WorkerFailure.BUSY);
            throw new KhongKhaDung();
        }
        try {
            return future.get(giay, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            metrics.workerFailed(AiMetrics.WorkerFailure.ERROR);
            future.cancel(true);
            Thread.currentThread().interrupt();
            throw new KhongKhaDung();
        } catch (ExecutionException | TimeoutException exception) {
            Throwable cause = exception instanceof ExecutionException ? exception.getCause() : exception;
            LOG.warn("AI worker failure type={}", cause.getClass().getSimpleName());
            metrics.workerFailed(exception instanceof TimeoutException ? AiMetrics.WorkerFailure.TIMEOUT : AiMetrics.WorkerFailure.ERROR);
            future.cancel(true);
            throw new KhongKhaDung();
        }
    }

    @PreDestroy
    void dongWorker() { worker.shutdownNow(); }

    private TraLoi thieuNguon(String nhan) { return new TraLoi(nhan, THIEU_NGUON, null, null, null, null); }

    private TraLoi coNguon(String nhan, Nguon nguon, String noiDung) {
        return new TraLoi(nhan, noiDung, nguon.tieuDe(), nguon.url(), null, null);
    }

    public record TraLoi(String nhan, String noiDung, String tieuDeNguon, String url, BigDecimal gia, Integer khaDung,
                         boolean tuChoi, boolean aiKhongKhaDung,
                         List<com.beautyshop.repository.TriThuc_Repository.TheSanPham> products, String rankingCriteria,
                         Instant rankingDate, Map<Long, String> productReasons) {
        public String getMode() { return RAG_LABEL.equals(nhan) ? "RAG" : CATALOG_LABEL.equals(nhan) ? "CATALOG" : "FAQ"; }
        public List<String> getCitations() {
            if (url != null) return List.of(url);
            return products.stream().map(p -> p.getProductUrl()).toList();
        }
        public TraLoi(String nhan,String noiDung,String tieuDeNguon,String url,BigDecimal gia,Integer khaDung,
                      boolean tuChoi,boolean aiKhongKhaDung) {
            this(nhan,noiDung,tieuDeNguon,url,gia,khaDung,tuChoi,aiKhongKhaDung,List.of(),null,null,Map.of());
        }
        TraLoi voiThe(String text,List<com.beautyshop.repository.TriThuc_Repository.TheSanPham> cards,String criteria) {
            return voiThe(text, cards, criteria, Map.of());
        }

        TraLoi voiThe(String text,List<TheSanPham> cards,String criteria,Map<Long, String> reasons) {
            return new TraLoi(nhan,text,tieuDeNguon,url,gia,khaDung,tuChoi,aiKhongKhaDung,cards,criteria,
                criteria == null ? null : Instant.now(), reasons);
        }
        public TraLoi(String nhan, String noiDung, String tieuDeNguon, String url, BigDecimal gia, Integer khaDung) {
            this(nhan, noiDung, tieuDeNguon, url, gia, khaDung, false);
        }

        public TraLoi(String nhan, String noiDung, String tieuDeNguon, String url, BigDecimal gia, Integer khaDung,
                      boolean tuChoi) {
            this(nhan, noiDung, tieuDeNguon, url, gia, khaDung, tuChoi, false);
        }

        private TraLoi voiAiKhongKhaDung() {
            return new TraLoi(nhan, noiDung, tieuDeNguon, url, gia, khaDung, tuChoi, true,
                products, rankingCriteria, rankingDate, productReasons);
        }
    }
    public record TrangThai(boolean aiEnabled, boolean coProvider, int soDoan, Instant capNhat, boolean dangNap,
                            AiMetrics.Snapshot metrics) {}
    private record Doan(Nguon nguon, String noiDung) {}
    private record ChiMuc(SimpleVectorStore store, Map<String, Doan> fragments, Instant capNhat, ChiMucVector_Repository.ThayDoi thayDoi) {}
    private static final class KhongKhaDung extends RuntimeException {}
}
