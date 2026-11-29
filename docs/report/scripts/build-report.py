"""Build the report chapters, editable figures, traceability, and combined Markdown."""
from collections import Counter, defaultdict, namedtuple
import csv
from datetime import date
import json
from pathlib import Path
import re
import shutil

from PIL import Image
from diagrams import activity, associations, navigation, sequence, use_cases

REPORT = Path(__file__).resolve().parents[1]
ROOT = REPORT.parents[1]
QA = ROOT / "docs/qa/REPORT-01"
JAVA = ROOT / "src/main/java/com/beautyshop"
DIAGRAMS = REPORT / "assets/diagrams"
SHOTS = REPORT / "assets/screenshots"
DIAGRAMS.mkdir(parents=True, exist_ok=True)
SHOTS.mkdir(parents=True, exist_ok=True)


def psv(name, fields):
    with (REPORT / "scripts" / name).open(encoding="utf-8") as source:
        rows = (line.rstrip("\r\n|") for line in source if not line.startswith("#") and line.strip())
        columns = fields.split()
        Record = namedtuple(name.split(".")[0].replace("-", "_"), columns)
        return [Record(*(r + [""] * (len(columns)-len(r)))) for r in csv.reader(rows, delimiter="|", quoting=csv.QUOTE_NONE)]


def table(headers, rows):
    def row(values):
        return "| " + " | ".join(str(v or "—").replace("|", r"\|").replace("\n", " ") for v in values) + " |"
    return "\n".join([row(headers), row(["---"]*len(headers)), *(row(line) for line in rows)])


def code(prefix, ids):
    return ", ".join(f"{prefix}-{int(n):03d}" for n in ids.split(",") if n)


def index_md(name, body):
    (REPORT / name).write_text(body.rstrip() + "\n", encoding="utf-8")


requirements = psv("requirements.psv", "id name actor priority criteria status")
ucs = psv("use-cases.psv", "id group fr name actor secondary route controller service store pre input action1 response1 action2 response2 output exception rules test level")
screens = psv("screens.psv", "id name route actor template uc components current old")
schema = json.loads((QA / "schema-metadata.json").read_text(encoding="utf-8"))
captures = json.loads((QA / "screenshots.json").read_text(encoding="utf-8-sig"))
uc_by_id = {uc.id: uc for uc in ucs}
fr_by_id = {fr.id: fr for fr in requirements}
screen_by_uc = defaultdict(list)
for screen in screens:
    for uid in screen.uc.split(","):
        assert uid in uc_by_id, uid
        screen_by_uc[uid].append(f"MH-{int(screen.id):03d}")
assert len(uc_by_id) == len(ucs) and len(fr_by_id) == len(requirements)
for uc in ucs:
    assert all(fr in fr_by_id for fr in uc.fr.split(",")), uc
    assert all(any((ROOT / "src/test/java").rglob(t + ".java")) for t in uc.test.split(",")), uc.test

source_level = {
    "A": "AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện",
    "G": "Bằng chứng G1–G6/DATA-01 trên fixture [7, 9]",
    "I": "Code và test liên quan; xem checkpoint khi có [4, 6–9]",
    "M": "P10 có mô phỏng; Sandbox thật BLOCKED [6]",
    "N": "Maven REPORT-01 có test liên quan [10]; phạm vi assertion theo lớp",
    "P": "Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6]",
    "R": "P10 FAQ và RAG với Ollama mô phỏng [6]",
}

nfr = [
    ("NFR-001", "Hiệu năng", "Mục tiêu P95 catalog dưới 2 giây có điều kiện tải theo SRS.", "Chạy tải với dataset, concurrency và percentile xác định.", "NOT RUN"),
    ("NFR-002", "Bảo mật", "BCrypt, CSRF, quyền backend, ownership, upload được kiểm.", "MockMvc, HTTP fixture SEC-01, AUTH-03; kiểm HTTPS khi có host.", "Có test fixture; HTTPS công khai chưa nghiệm thu"),
    ("NFR-003", "Dễ dùng", "Tiếng Việt, phản hồi form, responsive và ưu tiên mobile.", "Ảnh chụp và thao tác bàn phím/no-JS ở UI-01C, UI-01P.", "Đã ghi ở checkpoint; chưa audit toàn tuyến"),
    ("NFR-004", "Tương thích", "JDK 21, MVC HTML, MariaDB dev/prod; giao diện dùng trình duyệt.", "Chạy package, HTTP local; ghi cỡ viewport và Chrome.", "Maven/Chrome local quan sát được; chưa kiểm ma trận trình duyệt"),
    ("NFR-005", "Toàn vẹn", "Snapshot, tiền DECIMAL/BigDecimal, kiểm tồn và thao tác lặp.", "Kiểm transaction/isolation, voucher và DDL V1–V7.", "Bằng chứng P10/DATA-01; metadata local [10]"),
    ("NFR-006", "Bảo trì", "Monolith MVC tách tầng, cấu hình theo profile, migration tăng phiên bản.", "Đối chiếu POM, source, mapping; biên dịch và package.", "Build thành công; chưa định lượng chi phí bảo trì"),
    ("NFR-007", "Triển khai", "Artifact JAR, cấu hình qua môi trường, backup và phục hồi.", "Lặp build, di chuyển DB trống và phục hồi vào đích riêng.", "JAR mới; P10/DATA-01 có restore fixture; host công khai BLOCKED"),
]

integrity = [
    ("RT-01", "Tài khoản", "Email duy nhất và chuẩn hóa trước tra cứu", "DB + service", "V1; NguoiDung_Service.chuanHoaEmail", "Có"),
    ("RT-02", "OAuth và reset", "Duy nhất provider/subject và user/provider; reset token băm dùng một lần", "DB + service", "V7; MatKhau_Service.datLai; OAuth2ThaoTac", "Có; provider thật còn chờ"),
    ("RT-03", "SKU", "Mã SKU duy nhất, tồn khả dụng không âm; tồn giữ không vượt tồn thực", "DB + service", "V1; TonKho_Service; BienTheSanPham_Service", "Có"),
    ("RT-04", "Sản phẩm, nhóm, SKU, đơn", "FK tồn tại; không bỏ lịch sử sản phẩm/SKU đã ngừng", "DB + service", "V1; DanhMucSanPhamThuongHieu_Service.remove", "Có"),
    ("RT-05", "Giỏ và trừ kho", "Mục giỏ duy nhất theo SKU, chống gộp và trừ COD lặp", "DB + transaction", "V1–V3; GioHang_Service.gopSauDangNhap; TonKho_Service", "Có"),
    ("RT-06", "Tiền và voucher", "Tính BigDecimal, snapshot; giới hạn lượt, tổng phí sau giảm", "DB + service", "V1; DonHang_Service; PhieuGiamGia_Service; ShippingFee_Policy", "Có"),
    ("RT-07", "Đơn và thanh toán", "Chuyển trạng thái theo điều kiện; đối soát trước giải phóng nếu chưa rõ", "Service + transaction", "DonHang_Service.chuyenAdmin; ThanhToanMomo_Service", "COD có bằng chứng P10; MoMo mock"),
    ("RT-08", "Đơn, địa chỉ, yêu cầu đổi trả", "Kiểm quyền sở hữu theo phiên và ID", "Security, repository và service", "Security_Config; QuyenDonHang_Service; DiaChiNguoiDung_Service; SauMua_Service", "Có"),
    ("RT-09", "Review", "Đơn DELIVERED, đúng chủ dòng, một document/dòng; kiểm phiên bản", "SQL + service + index Mongo", "SauMua_Service; MongoDanhGia_Store; DanhGia_Document", "Có"),
    ("RT-10", "Đổi trả", "Hạn 7 ngày, không vượt số lượng có thể yêu cầu", "DTO, repository và service", "DoiTra_Form; SauMua_Service.yeuCau", "Có; xử lý kho/tiền thủ công"),
    ("RT-11", "Địa chỉ mặc định", "Duy trì một mặc định khi vẫn còn địa chỉ", "Service/khóa đối tượng", "DiaChiNguoiDung_Service.luu, xoa; D26", "Có; không gán constraint unique cho cờ boolean"),
]

table_counter = Counter()
figure_counter = Counter()


def tab(chapter, title, headers, lines):
    table_counter[chapter] += 1
    return f"**Bảng {chapter}.{table_counter[chapter]}. {title}**\n\n" + table(headers, lines)


def fig(chapter, directory, path, title):
    figure_counter[chapter] += 1
    caption = f"Hình {chapter}.{figure_counter[chapter]}. {title}"
    return f"![{caption}](assets/{directory}/{path})"


def uc_spec(uc):
    uid = code("UC", uc.id)
    base = f"### {uid}. {uc.name}"
    groups = [
        base,
        f"**Mục tiêu:** {uc.output}. **Kích hoạt:** {uc.action1}. **Tác nhân:** {uc.actor}"
        + (f"; phối hợp {uc.secondary}." if uc.secondary else "."),
        f"**Điều kiện trước:** {uc.pre}. **Dữ liệu:** {uc.input}.",
        f"**Điều kiện sau:** {uc.output}. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.",
        tab(2, "Luồng chính " + uid, ("Bước","Actor","System"), [
            ("B1", uc.action1, uc.response1), ("B2", uc.action2, uc.response2),
        ]),
        f"**Ngoại lệ và luồng thay thế:** {uc.exception}. **Kiểm tra và quy tắc:** {uc.rules}.",
        f"**Truy vết:** {code('FR',uc.fr)} · {', '.join(screen_by_uc[uc.id]) or 'tác vụ nền'} · `{uc.route}`. "
        f"`{uc.controller}` → `{uc.service}` → {uc.store}. {source_level[uc.level]}. "
        f"Ca thiết kế {code('TC',uc.id)}. Test repo: {uc.test.replace(',', ', ')}.",
    ]
    for label, render in (("activity", activity), ("sequence", sequence)):
        name = f"uc-{int(uc.id):03d}-{label}"
        render(DIAGRAMS / name, uc)
        kind = "Hoạt động" if label == "activity" else "Tuần tự"
        groups.append(fig(2, "diagrams", name+".png", f"{kind} {uid} – {uc.name}"))
    return "\n\n".join(groups)


def class_details():
    purposes = {
        "NguoiDung": "Tài khoản, thông tin xác thực, trạng thái và phiên bản phiên.",
        "DanhTinhOAuth": "Tách định danh OAuth theo provider/subject khỏi tài khoản.",
        "YeuCauDatLaiMatKhau": "Lưu hash, thời điểm hết hạn, dùng token và phiên bản đối chiếu.",
        "NhatKyQuanTri": "Ghi dấu hành động và thông tin tương quan theo đối tượng.",
        "DiaChiNguoiDung": "Một địa chỉ nhận hàng thuộc Customer.",
        "DanhMuc": "Nhóm catalog gắn với sản phẩm; kế thừa thuộc tính slug/trạng thái.",
        "ThuongHieu": "Hãng gắn với sản phẩm; kế thừa thuộc tính slug/trạng thái.",
        "SanPham": "Dữ liệu hiển thị và quan hệ với hãng, danh mục và biến thể.",
        "BienTheSanPham": "Đơn vị SKU, giá, tồn, ảnh và thông tin lô minh họa.",
        "MucDanhMucSanPhamThuongHieu": "Mapped superclass dùng chung trường slug và trạng thái.",
        "DanhGia_Document": "Document nội dung đánh giá, trạng thái, phiên bản và tham chiếu nghiệp vụ.",
    }
    attribute_notes = {
        "matKhauBam":"Mật khẩu đã băm; có thể rỗng với OAuth.",
        "maChiTietDonHang":"Định danh dòng đơn ở SQL và khóa nghiệp vụ duy nhất của review.",
        "soSao":"Điểm sao theo validator review.",
        "hienThi":"Trạng thái công khai sau xử lý duyệt.",
        "phienBan":"Phiên bản dùng cho sửa/duyệt đồng thời.",
        "nguoiDung":"Tài khoản cha trong ánh xạ quan hệ.",
        "sanPham":"Sản phẩm cha của biến thể.",
        "dangHoatDong":"Bản ghi được dùng theo trạng thái hoạt động.",
        "ngayDuyet":"Thời điểm duyệt có thể trống.",
        "tokenBam":"Giá trị token đã băm.",
        "soLuongTamGiu":"Phần tồn đang giữ; dùng khi tính khả dụng.",
        "soLuongTrongKho":"Tồn vật lý của SKU.",
    }
    model_blocks = []
    cols = {(x["table_name"], x["column_name"]): x for x in schema["columns"]}
    def snake(name):
        return re.sub(r"(?<!^)(?=[A-Z])", "_", name).lower()
    for name, purpose in purposes.items():
        f = JAVA / "model" / (name + ".java")
        contents = f.read_text(encoding="utf-8")
        collection = name == "DanhGia_Document"
        base = re.search(r'@Table\(name = "([^"]+)"',contents)
        sql_name = base.group(1) if base else ""
        attrs = []
        for match in re.finditer(r'((?:^[ \t]*@[^\n]+\n|^[ \t]*//[^\n]*\n)*)^[ \t]*private\s+(?!static\b|final\b)(\w+(?:\[\])?)\s+(\w+)\s*;', contents, re.M):
            notes, typ, field = match.groups()
            mapping = re.search(r'@(?:Column|JoinColumn)\(name = "([^"]+)"',notes)
            column = mapping.group(1) if mapping else snake(field)
            col = cols.get((sql_name,column))
            required = ("Có" if col["is_nullable"] == "NO" else "Nullable") if col else ("Giá trị nguyên thủy" if typ in ("int","boolean","long") else "Theo mapping/luồng ghi")
            markers = "PK" if "@Id" in notes else ""
            constraint = " · ".join(x for x in (markers, column if col else "BSON" if collection else "Ánh xạ lớp", col["column_type"] if col else "") if x)
            meaning = attribute_notes.get(field) or re.sub(r"(?<!^)(?=[A-Z])", " ", field).lower().capitalize() + "."
            attrs.append((field,typ,required,constraint,meaning))
        model_blocks.append(f"#### {name}\n\n{purpose} Nguồn `{f.relative_to(ROOT).as_posix()}`.\n\n"
                            + tab(3, f"Thuộc tính {name}", ("Tên","Kiểu Java","Bắt buộc","Ánh xạ","Ý nghĩa"),attrs))
    methods = [
        ("CuaHang_Service","chiTiet","slug, variant","Chọn SKU đang hoạt động; slug không hợp lệ dẫn tới 404."),
        ("NguoiDung_Service","dangKyDaXacThuc","email, hoTen, matKhauBam","Chuẩn hóa email, đánh dấu xác minh; chặn trùng."),
        ("GioHang_Service","gopSauDangNhap","maNguoiDung, gio","Gộp theo snapshot idempotent, kiểm khả dụng."),
        ("DonHang_Service","datCOD","maNguoiDung, maDiaChi, maVoucher","Giao tác đặt COD hoặc rollback khi vi phạm."),
        ("DonHang_Service","datMomo","maNguoiDung, maDiaChi, maVoucher","Đặt đơn chờ thanh toán và giữ tài nguyên."),
        ("DonHang_Service","huyCustomer","maDon","Kiểm phạm vi và trạng thái trước hủy."),
        ("ThanhToanMomo_Service","nhanIPN","ipn, gateway","Cập nhật theo đối chiếu IPN hợp lệ và trạng thái."),
        ("PhieuGiamGia_Service","xemTruoc","ma, tamTinh","Tính giảm hợp lệ cho báo giá."),
        ("TonKho_Service","deductCOD","maDonHang, maBienThe, soLuong","Chốt tồn SKU và bút toán chống lặp."),
        ("SauMua_Service","luuDanhGia","maNguoiDung, maMuc, form, sua","Kiểm đơn đã giao và sở hữu trước ghi Mongo."),
        ("SauMua_Service","yeuCau","maNguoiDung, maDon, form","Kiểm hạn và số lượng đổi trả."),
        ("MatKhau_Service","datLai","token, password","Xác minh, tiêu thụ token và thay credential."),
        ("ThongKe_Service","tongQuan","ky, nguongTon","Tính KPI kỳ hiện tại và kỳ so sánh."),
        ("TuVan_Service","hoi","cauHoi","Tra FAQ hoặc RAG tùy cấu hình."),
        ("TuVanDaService","tuVan","request","Xử lý DTO tư vấn da và đọc catalog/cổng được cấu hình."),
    ]
    methods_rows=[]
    for cls,name,params,role in methods:
        file = next(JAVA.rglob(cls+".java"))
        src = file.read_text(encoding="utf-8")
        match = re.search(r"public\s+([\w.<>]+)\s+"+name+r"\s*\(([^)]*)\)",src)
        assert match, (cls,name)
        result, args = match.groups()
        methods_rows.append((f"{cls}.{name}({' '.join(args.split())})",params,result,role))
    model_blocks.append("#### DTO và phương thức nghiệp vụ\n\n"
                        "Các DTO `Checkout_Form`, `DanhGia_Form`, `DoiTra_Form`, `MatKhauMoi_Form` và `TuVanDaRequest` đi qua các lớp MVC tương ứng; validation trường độc lập với ràng buộc giao dịch. `DonHang_Repository.Don`, `ChiTiet` và `GioHang_Repository.MucGio` là record trả dữ liệu JDBC.\n\n"
                        + tab(3,"Chữ ký phương thức chính",("Chữ ký","Tham số","Trả về","Xử lý và quy tắc"),methods_rows))
    return "\n\n".join(model_blocks)


table_purpose = {
    "nguoi_dung": "Tài khoản và trạng thái xác thực", "dia_chi_nguoi_dung":"Địa chỉ nhận của Customer",
    "danh_muc":"Phân nhóm catalog", "thuong_hieu":"Hãng mỹ phẩm", "san_pham":"Sản phẩm cha",
    "bien_the_san_pham":"SKU bán, giá và tồn", "gio_hang":"Giỏ lưu DB", "chi_tiet_gio_hang":"SKU và lượng trong giỏ",
    "phieu_giam_gia":"Chính sách voucher và bộ đếm", "don_hang":"Đơn, snapshot địa chỉ và tổng tiền",
    "chi_tiet_don_hang":"Các dòng đơn và snapshot SKU", "tam_giu_phieu_giam_gia":"Lượt voucher đang giữ theo đơn",
    "tam_giu_ton_kho":"Lượng SKU giữ theo đơn", "lan_thanh_toan":"Lần thanh toán và tham chiếu cổng",
    "van_chuyen":"Theo dõi giao hàng", "danh_gia":"Dữ liệu SQL lịch sử, nội dung hiện hành ở MongoDB",
    "san_pham_yeu_thich":"Ghép người dùng và sản phẩm", "yeu_cau_doi_tra":"Yêu cầu đổi trả",
    "chi_tiet_doi_tra":"Dòng hàng và lượng đề nghị", "bai_viet_faq":"Nguồn FAQ",
    "ghi_nhan_tru_kho_cod":"Bút toán trừ tồn COD chống lặp", "ghi_nhan_gop_gio_hang":"Mã gộp giỏ chống lặp",
    "danh_tinh_oauth":"Danh tính provider liên kết", "yeu_cau_dat_lai_mat_khau":"Token khôi phục đã băm",
    "nhat_ky_quan_tri":"Nhật ký hành động xác thực/quản trị",
}


def data_dictionary():
    groups = defaultdict(list)
    for record in schema["columns"]:
        groups[record["table_name"]].append(record)
    assert set(groups) == set(table_purpose), set(groups)^set(table_purpose)
    blocks = [tab(3,"Lịch sử Flyway trên schema local",("Phiên bản","Mô tả nguồn","Thành công"),[
        (r["version"],r["description"],r["success"]) for r in schema["migrations"]])]
    for name, fields in groups.items():
        idx = defaultdict(list)
        mode = {}
        by_col = defaultdict(list)
        for i in schema["indexes"]:
            if i["table_name"] != name:
                continue
            idx[i["index_name"]].append(i["column_name"])
            mode[i["index_name"]] = "PK" if i["index_name"] == "PRIMARY" else "UNIQUE" if i["non_unique"] == "0" else "INDEX"
            by_col[i["column_name"]].append(mode[i["index_name"]])
        links = defaultdict(list)
        for fk in schema["foreign_keys"]:
            if fk["table_name"] == name:
                links[fk["column_name"]].append(f"FK {fk['referenced_table_name']}.{fk['referenced_column_name']}")
        checks = [f"`{k['check_clause']}`" for k in schema["checks"] if k["table_name"] == name]
        rows = [(r["column_name"],r["column_type"],r["is_nullable"],r["column_default"],
                 ", ".join(dict.fromkeys(by_col[r["column_name"]] + links[r["column_name"]] + ([r["extra"]] if r["extra"] else []))),
                 re.sub(r"^ma_", "mã ",r["column_name"]).replace("_"," ").capitalize()) for r in fields]
        listing = "; ".join(f"{mode[key]} `{key}({', '.join(values)})`" for key,values in idx.items())
        blocks.append(f"#### {name}\n\n{table_purpose[name]}.\n\n" +
                      tab(3,f"Từ điển {name}",("Cột","Kiểu","Nullable","Mặc định","Khóa / index","Ý nghĩa"),rows)
                      + "\n\n" + "**Cấu trúc index:** " + listing + "." + (" **CHECK:** "+ "; ".join(checks)+"." if checks else ""))
    blocks.append("#### Collection đánh giá\n\n"
                  "`danh_gia` ở MongoDB có `_id`, các mã đơn/dòng đơn/người dùng/sản phẩm/SKU, tên hiển thị, sao, nội dung, cờ hiển thị, thời điểm tạo/cập nhật/duyệt và phiên bản. "
                  "Chỉ mục unique theo `maChiTietDonHang` được kiểm điều kiện trước ghi; chỉ mục đọc theo người dùng và các truy vấn danh sách theo mapping/store. "
                  "Đặc tả kiểu Java ở mục 3.1.2. Redis giữ challenge/ngưỡng xác thực có thời hạn trong hạ tầng; không biểu diễn bằng bảng MariaDB.")
    return "\n\n".join(blocks)


def build_figures():
    use_cases(DIAGRAMS / "use-case")
    diagrams = {
        "class-catalog": ("Lớp catalog và biến thể", [
            "DanhMuc\n@Entity","SanPham\n@Entity","ThuongHieu\n@Entity","BienTheSanPham\n@Entity",
            "MucDanhMucSanPhamThuongHieu\n@MappedSuperclass"], [(0,1,"1 – 0..*"),(1,2,"0..* – 1"),(1,3,"1 – 0..*"),(0,4,"kế thừa"),(1,4,"kế thừa"),(2,4,"kế thừa")], True),
        "class-auth": ("Lớp xác thực và hồ sơ", ["NguoiDung\n@Entity","DanhTinhOAuth\n@Entity","DiaChiNguoiDung\n@Entity","YeuCauDatLaiMatKhau\n@Entity","NhatKyQuanTri\n@Entity"],
                       [(0,1,"1 – 0..*"),(0,2,"1 – 0..*"),(0,3,"1 – 0..*")], False),
        "class-mvc": ("Lớp xử lý COD theo tầng", ["Checkout_Controller\nMVC","DonHang_Service\nNghiệp vụ","DonHang_Repository\nJDBC","Checkout_Form\nDTO","TonKho_Service\nNghiệp vụ","PhieuGiamGia_Service\nNghiệp vụ"],
                       [(0,1,"phụ thuộc"),(1,2,"phụ thuộc"),(0,3,"nhận form"),(1,4,"trừ tồn"),(1,5,"tính giảm")], False),
        "eer-catalog": ("EER catalog và sổ địa chỉ", ["Danh mục\nPK ma_danh_muc","Sản phẩm\nPK ma_san_pham","Thương hiệu\nPK ma_thuong_hieu","Biến thể\nPK ma_bien_the","Địa chỉ\nPK ma_dia_chi","Tài khoản\nPK ma_nguoi_dung"],
                       [(0,1,"1 – 0..*"),(1,2,"0..* – 1"),(1,3,"1 – 0..*"),(4,5,"0..* – 1")], False),
        "eer-order": ("EER đơn hàng và thanh toán", ["Tài khoản\nPK ma_nguoi_dung","Đơn hàng\nPK ma_don_hang","Voucher\nPK ma_phieu_giam_gia","Dòng đơn\nPK ma_chi_tiet_don_hang","Lần thanh toán\nPK ma_lan_thanh_toan","Yêu cầu đổi trả\nPK ma_yeu_cau"],
                       [(0,1,"1 – 0..*"),(1,2,"0..* – 0..1"),(1,3,"1 – 0..*"),(1,4,"1 – 0..*"),(1,5,"1 – 0..*")], False),
    }
    for filename,(title,nodes,links,subtype) in diagrams.items():
        if filename == "eer-order":
            key = next(i["column_name"] for i in schema["indexes"] if i["table_name"] == "yeu_cau_doi_tra" and i["index_name"] == "PRIMARY")
            nodes[-1] = f"Yêu cầu đổi trả\nPK {key}"
        associations(DIAGRAMS / filename,title,nodes,links,subtype)
    nav = [
        ("nav-guest","Điều hướng Guest","Guest · GET /",
         (("/products","/login","/chat · /tu-van-da"),("/products/{slug}","/register · /forgot-password","Gửi form tư vấn"),("/cart","Đăng nhập sau đăng ký/xác minh","Phản hồi tư vấn")),
         (((0,0),(0,1),(0,2)),((0,0),(1,1),(2,2)),((0,0),(1,1),(2,2)))),
        ("nav-customer","Điều hướng Customer","Customer · phiên hợp lệ",
         (("/account","/cart","/orders"),("/account/addresses · /account/security","/checkout","/orders/{id}"),("Lưu hoặc quay lại hồ sơ","Xác nhận COD hoặc MoMo","Đánh giá hoặc đổi trả nếu hợp lệ")),
         (((0,0),(0,1),(0,2)),((0,0),(1,1),(2,2)),((0,0),(1,1),(2,2)))),
        ("nav-admin","Điều hướng Admin","Admin · /admin → /admin/dashboard",
         (("/admin/catalog","/admin/orders","/admin/users"),("Sản phẩm → biến thể","Đơn → chi tiết","Tài khoản → chi tiết và hỗ trợ"),("Lưu hoặc ngừng SKU","Chuyển trạng thái khi hợp lệ","Gửi link hỗ trợ khi đủ điều kiện")),
         (((0,0),(0,1),(0,2)),((0,0),(1,1),(2,2)),((0,0),(1,1),(2,2)))),
    ]
    for name,title,initial,levels,transitions in nav:
        navigation(DIAGRAMS / name,title,initial,levels,transitions)
    return diagrams,nav


def screen_sections():
    blocks=[]
    live = {a["screen"] for a in captures if a["image"] and a["http"] == 200}
    for screen in screens:
        mid = code("MH",screen.id)
        blocks.append(f"### {mid}. {screen.name}\n\n**Truy cập:** `{screen.route}` · {screen.actor}. "
                      f"**Mục đích và tương tác:** {screen.components}\n\n"
                      f"**Nguồn:** `src/main/resources/templates/{screen.template + '.html' if screen.id != '36' else screen.template}`. "
                      f"**Use case:** {code('UC',screen.uc)}.")
        source, origin = None, None
        if screen.current in live:
            source = ROOT / "docs/ui/screenshots/REPORT-01" / (screen.current+".png")
            origin = "REPORT-01, 26/11/2026, Chrome headless 1366 × 1024, HTTP 200"
        elif screen.old and screen.id in ("03","32"):
            source = ROOT / "docs/ui/screenshots" / screen.old
            origin = "checkpoint "+screen.old.split("/")[0]+" ngày 26/11/2026, không đồng nhất phiên REPORT-01"
        if source and source.is_file():
            name = mid.lower()+".png"
            with Image.open(source) as image:
                image.convert("RGB").save(SHOTS / name, optimize=True)
            blocks.append(fig(3,"screenshots",name,f"{screen.name} ({origin})"))
        else:
            blocks.append(f"[CẦN BỔ SUNG: ảnh thật {mid} ở phiên nghiệm thu với điều kiện truy cập tương ứng.]")
    return "\n\n".join(blocks)


def route_table():
    return table(("UC","HTTP / route","Xử lý","Màn hình"),[
        (code("UC",u.id),u.route,u.controller,", ".join(screen_by_uc[u.id])) for u in ucs])


def traceability():
    return table(("FR","UC","Màn hình / API","Service / dữ liệu","TC / mức"),[
        (code("FR",u.fr),code("UC",u.id),", ".join(screen_by_uc[u.id])+" · "+u.route,
         u.service+" · "+u.store,code("TC",u.id)+": NOT RUN cho ca thủ công; "+source_level[u.level]) for u in ucs
    ] + [("FR-001","UC-001, UC-002","MH-001–003","Catalog demo","TC-056, P10"),
         ("FR-019","—","—","Ý tưởng ngoài MVP","NOT RUN – chưa hiện thực")])


def test_plan():
    sections=[]
    detailed=[]
    for u in ucs:
        detailed.append((code("TC",u.id),code("FR",u.fr)+" / "+code("UC",u.id),
            f"{u.name}; kiểm luồng hợp lệ và biên lỗi ghi tại UC.",
            u.pre,u.input,f"B1: {u.action1}. B2: {u.action2}. Lặp với điều kiện ngoại lệ.",
            u.output+". Nhánh lỗi: "+u.exception+".",
            "Chưa thu kết quả của ca thủ công này.","NOT RUN",u.test+" (lớp liên quan)"))
    field_names=("TC","FR / UC","Mục tiêu","Tiền điều kiện","Dữ liệu vào","Các bước",
                 "Kỳ vọng","Thực tế","Trạng thái","Bằng chứng")
    for row in detailed:
        tc, fr, aim, pre, inp, steps, exp, obs, status, ev = row
        sections.append((tc, tab(3, "Chi tiết "+tc, ("Trường","Nội dung"),zip(field_names[1:],row[1:]))))
    historical=[
        ("042","06 / 004","Gộp giỏ một lần","P10, Customer có giỏ; Guest có snapshot","Cùng SKU trong hai giỏ","Thêm, đăng nhập, kiểm giỏ và nạp lại","Gộp một lần","Gộp đúng một lần","PASS lịch sử","P10 TC01"),
        ("043","08 / 017","Tranh SKU cuối","Hai Customer trong fixture","Tồn khả dụng 1","Đặt COD đồng thời","Một đơn thành công","Một đơn, tồn 0; bên thua giữ giỏ","PASS lịch sử","P10 TC03"),
        ("044","12 / 016","Biên miễn phí giao","Đơn fixture P10","510.000 đồng, 10% trần 20.000","Áp mã và so phí sau giảm","Tổng 515.000 đồng","515.000 đồng; test biên 499.999/500.000","PASS lịch sử","P10 TC12"),
        ("045","13 / 020","Giới hạn sở hữu","Hai Customer","ID đơn người khác","Mở chi tiết và gửi hủy","404","Cả hai trả 404","PASS lịch sử","P10 TC13"),
        ("046","09 / 019","IPN lặp trên mock","Attempt mock hợp lệ","Hai payload thành công giống nhau","Gửi IPN hai lần","Không chốt lặp","204 qua cả hai; tồn và voucher đúng một lần","PASS lịch sử mock","P10 TC07"),
        ("047","10 / 019","Cổng chưa rõ sau TTL","Đơn giữ tồn mock","Trạng thái chưa rõ rồi hết hạn","Đối soát ở hai thời điểm","Chưa rõ thì giữ; hết hạn thì giải phóng","Giữ rồi giải phóng khi mock xác nhận hết hạn","PASS lịch sử mock","P10 TC09"),
        ("048","17 / 025","Đổi trả quá hạn","Fixture đã giao","Ngày thứ tám","Gửi yêu cầu","Từ chối","Hiện giới hạn 7 ngày","PASS lịch sử","P10 TC16"),
        ("049","03 / 029","Sai MIME/phần mở rộng","Phiên Admin và SKU fixture","HTML tên .png; PNG tên .html","Upload qua form","Từ chối hai tổ hợp","Từ chối; ảnh hợp lệ có nosniff","PASS lịch sử","P10 TC19"),
        ("050","05 / 003","OTP thực với SMTP/Redis","Redis/SMTP thật","Email fixture","Gửi, nhận, nhập OTP","Tạo CUSTOMER đã xác minh","Không có kết quả thật; Redis local lỗi ở AUTH-03","BLOCKED","AUTH-03 [8]"),
        ("051","05 / 006","OAuth thật","Client OAuth và tài khoản test","Consent Google/GitHub","Theo redirect và callback thật","Customer có phiên, subject đúng","AUTH-03 chỉ có callback/HTTP mock và redirect đầu","BLOCKED","AUTH-03 [8]"),
        ("052","09 / 018–019","Sandbox MoMo thật","Merchant và IPN HTTPS","Đơn fixture và trả kết quả thực","Thanh toán, nhận IPN và đối soát","Chốt sau xác minh","Thiếu merchant/IPN công khai","BLOCKED","P10 [6]"),
        ("053","18 / 039","RAG Ollama thật","Ollama/model đã nạp","Hỏi trong/ngoài dữ liệu","Gửi câu hỏi và kiểm nguồn","Trả lời có nguồn và từ chối ngoài phạm vi","P10 môi trường thiếu Ollama/model","BLOCKED","P10 [6]"),
        ("054","04,05,06,18,22 / 001,004,015,039,041","Smoke HTTP công khai","App loopback đang chạy","8 đường dẫn GET","GET từng trang, chụp viewport Chrome","200, ảnh tải được","8/8 HTTP 200 và 8 ảnh tạo thành công","PASS mới","REPORT-01 screenshots.json"),
        ("055","NFR-001 / 001","Hiệu năng P95","Fixture và kịch bản tải xác định","Catalog và bộ truy vấn lọc","Đo phân phối độ trễ","So với ngưỡng SRS","Chưa đo tải","NOT RUN","Kế hoạch"),
        ("056","01 / 001–002","Catalog demo có thể tái tạo","Schema P10 riêng","Seed catalog demo","Nạp hai lần và kiểm số lượng","Không nhân bản dữ liệu","31 sản phẩm, 32 SKU, 8 hãng, 6 nhóm, 1 voucher","PASS lịch sử","P10 mục catalog"),
        ("057","16 / 023,024,036","Kho đánh giá và sự cố","Fixture SQL và Mongo riêng","Cùng dòng đơn, index chưa hợp lệ hoặc kho tắt","Kiểm trùng và fallback","Một đánh giá; báo unavailable khi cần","DATA-01 ghi nhận ràng buộc và phục hồi kho","PASS lịch sử","DATA-01 [9]"),
    ]
    for id,link,*rest in historical:
        left, right = link.split(" / ")
        left = code("FR",left) if left[0].isdigit() else left
        right = re.sub(r"\d+", lambda m:code("UC",m.group()), right)
        rows=[(field,val) for field,val in zip(field_names[1:],(left+" / "+right,*rest))]
        tc=code("TC",id)
        sections.append((tc,tab(3,"Chi tiết "+tc,("Trường","Nội dung"),rows)))
    summary="**Danh mục tình huống báo cáo:** 57 ca, gồm 42 NOT RUN, 4 BLOCKED, 10 PASS lịch sử (2 ca mock) và 1 PASS mới. "
    summary+="Các mã REPORT-01 độc lập với mã gốc P10. Thuộc phạm vi PASS mới chỉ có smoke GET; các luồng POST và quyền sở hữu chưa chạy lại bằng kịch bản thủ công trong đợt soạn. Bộ Maven và kết quả fixture nguồn ghi riêng."
    return summary+"\n\n"+"\n\n".join(f"#### {cid}\n\n{detail}" for cid,detail in sections)


def build():
    d,nav = build_figures()
    part = {}
    part["FR_TABLE"] = tab(1,"Yêu cầu chức năng",("Mã","Tên","Tác nhân","Ưu tiên","Yêu cầu / quy tắc","Hiện thực"),[
        (code("FR",r.id),r.name,r.actor,r.priority,r.criteria,r.status) for r in requirements])
    part["NFR_TABLE"] = tab(1,"Yêu cầu phi chức năng",("Mã","Nhóm","Mục tiêu","Cách kiểm","Kết quả"),nfr)
    part["USE_DIAGRAM"] = fig(2,"diagrams","use-case.png","Use case tổng quát theo nhóm nghiệp vụ")
    part["UC_LIST"] = tab(2,"Danh sách use case",("Mã","Mục tiêu","Tác nhân","FR","Trạng thái"),[
        (code("UC",u.id),u.name+" · "+u.output,u.actor,code("FR",u.fr),"Có code; "+source_level[u.level]) for u in ucs])
    part["UC_SPECS"] = "\n\n".join(uc_spec(u) for u in ucs)
    part["CLASS_DIAGRAMS"] = "\n\n".join(fig(3,"diagrams",key+".png",item[0]) for key,item in d.items() if key.startswith("class"))
    part["CLASS_DETAILS"] = class_details()
    part["ER_DIAGRAMS"] = "\n\n".join(fig(3,"diagrams",key+".png",item[0]) for key,item in d.items() if key.startswith("eer"))
    part["SCHEMA"] = data_dictionary()
    part["INTEGRITY"] = tab(3,"Các ràng buộc toàn vẹn",("Mã","Đối tượng","Quy tắc","Nơi thực thi","Bằng chứng","Trạng thái"),integrity)
    part["NAV_DIAGRAMS"] = "\n\n".join(fig(3,"diagrams",key+".png",title) for key,title,*_ in nav)
    part["SCREENS"] = screen_sections()
    part["TESTS"] = test_plan()
    part["ENV"] = table(("Biến (nhóm)","Ví dụ và cách dùng"),[
        ("SPRING_PROFILES_ACTIVE, DB_URL, DB_USER, DB_PASSWORD","dev; jdbc:mariadb://localhost:3306/beautyshop_demo; user và mật khẩu theo môi trường"),
        ("MONGODB_URI","mongodb://127.0.0.1:27017/beautyshop_demo trong demo tách biệt"),
        ("AUTH_PUBLIC_URL, REDIS_HOST, REDIS_PORT, REDIS_USERNAME, REDIS_PASSWORD, REDIS_SSL_ENABLED",
         "http://localhost:8080; 127.0.0.1:6379; thông tin đăng nhập và TLS theo môi trường"),
        ("MAIL_HOST, MAIL_PORT, MAIL_USERNAME, MAIL_PASSWORD, MAIL_FROM, MAIL_SMTP_AUTH, MAIL_SMTP_STARTTLS",
         "Mailpit ở 127.0.0.1:1025 với auth/TLS false cho môi trường mô phỏng có kiểm soát"),
        ("GOOGLE_CLIENT_ID, GOOGLE_CLIENT_SECRET, GITHUB_CLIENT_ID, GITHUB_CLIENT_SECRET","Chỉ cấp theo provider trong biến môi trường"),
        ("MOMO_ENABLED, MOMO_MODE, MOMO_PARTNER_CODE, MOMO_ACCESS_KEY, MOMO_SECRET_KEY, MOMO_REDIRECT_URL, MOMO_IPN_URL",
         "Tắt mặc định hoặc dùng mode mock trong fixture; Sandbox thật cần thông số riêng"),
        ("AI_ENABLED, AI_PROVIDER, OLLAMA_BASE_URL, OLLAMA_CHAT_MODEL, OLLAMA_EMBED_MODEL","FAQ ở mặc định; bật Ollama theo hướng dẫn P09"),
        ("P01_MARIADB_TEST, P23_MONGO_TEST","Bật cho suite tích hợp khi có fixture cô lập đã cấu hình"),
    ])
    part["ROUTES"] = route_table()
    supplemental = table(("NFR","UC và màn hình","Lớp / kho","Kiểm chứng"),[
        ("NFR-001","UC-001 · MH-002","CuaHang_Repository","TC-055 NOT RUN"),
        ("NFR-002","UC-003–011, 019–021, 027–038","Security_Config, QuyenDonHang_Service, MongoDanhGia_Store","P10 TC08/13/19, SEC-01, AUTH-03; TC-050–052 BLOCKED"),
        ("NFR-003","UC-001–004, 015, 038","Templates/CSS/JS","P10 TC20, UI-01C/P; TC-054 smoke"),
        ("NFR-004","UC-001, 004, 015, 039, 041","Spring MVC, Thymeleaf, MariaDB","TC-054 PASS, Maven build"),
        ("NFR-005","UC-015–025, 029–031, 034–037","DonHang_Service, TonKho_Service, MongoDanhGia_Store","TC-042–049 và TC-057 lịch sử"),
        ("NFR-006","Nhóm MVC/Service/Repository xuyên UC","pom.xml, V1–V7 và source","Maven test/package REPORT-01 PASS"),
        ("NFR-007","UC-017, 023, 038","MariaDB, MongoDB, Flyway","JAR mới, restore lịch sử DATA-01; host BLOCKED"),
    ])
    part["TRACE"] = traceability()+"\n\n"+supplemental
    index_md("MA_TRAN_TRUY_VET.md","# Ma trận truy vết BeautyShop\n\n"+part["TRACE"])
    raw_dir=REPORT/"chapters"
    merged=[]
    for chapter in sorted(raw_dir.glob("[0-9][0-9]-*.md")):
        template=REPORT/"scripts"/"chapter-templates"/chapter.name
        if template.exists():
            source=template.read_text(encoding="utf-8")
        else:
            source=chapter.read_text(encoding="utf-8")
            if "{{" in source:
                template.parent.mkdir(parents=True,exist_ok=True)
                shutil.copyfile(chapter,template)
        content=re.sub(r"\{\{([A-Z_]+)\}\}",lambda m:part[m.group(1)],source)
        content=re.sub(r"(?<=\])\(assets/", "(../assets/",content)
        chapter.write_text(content,encoding="utf-8")
        merged.append(content.replace("](../assets/","](assets/"))
    titles=[line.lstrip("# ") for body in merged for line in body.splitlines() if re.match(r"^#{1,3}\s",line) and not re.match(r"^### (UC|MH)-",line)]
    captions=[m.group(1) for body in merged for m in re.finditer(r"!\[([^\]]+)\]",body)]
    tables=[m.group(1) for body in merged for m in re.finditer(r"^\*\*(Bảng [^*]+)\*\*$",body,re.M)]
    front="# BÁO CÁO ĐỒ ÁN\n\n## Website bán mỹ phẩm đa thương hiệu — BeautyShop\n\n"
    front+="[CẦN BỔ SUNG: tên trường, khoa, lớp, giảng viên, tên đề tài chính thức và thông tin thành viên.]\n\n"
    front+="Nhóm theo vai trò A–D · 26/11/2026 · main 38fb1ca + thay đổi working tree AUTH-03.\n\n"
    fields={"MỤC LỤC": titles, "DANH MỤC CÁC HÌNH VẼ":captions, "DANH MỤC CÁC BẢNG BIỂU":tables}
    for name,items in fields.items():
        front += "# "+name+"\n\n"+"\n".join("- "+i for i in items)+"\n\n"
    index_md("BAO_CAO_TONG_HOP.md",front+"\n\n".join(merged))
    runtime = [
        ("REPORT-01", "2026-11-26, main 38fb1ca + working tree", "JDK 21, Maven offline", "305 ca, 243 đạt, 0 lỗi, 62 bỏ qua; package thành công."),
        ("P10", "2026-11-19, 448225d + P08–P10", "MariaDB cô lập, Chrome, một số mock", "Báo cáo gốc 49 test, 0 lỗi, 0 skip và TC01–20."),
        ("G1–G6", "2026-11-26, 6368b67 + diff", "Các fixture theo từng checkpoint", "SEC-01 đến UI-01P. Xem sổ triển khai."),
        ("AUTH-03", "2026-11-26, working tree", "MariaDB fixture, OAuth/OTP mô phỏng", "21/21 ca chọn lọc đạt; hạ tầng ngoài chưa xác minh."),
        ("DATA-01", "2026-11-26, 6368b67 + diff", "MariaDB 12.2.2 / MongoDB 6.0", "22/22 ca fixture; 8/8 Mongo-off; thử restore riêng."),
    ]
    evidence = table(("Nhóm chức năng","Yêu cầu gốc","Controller / hàm thực hiện","Kho / tích hợp","Trạng thái","Mức kiểm chứng / hạn chế"),[
        (u.name,code("FR",u.fr),u.controller+" / "+u.service,u.store,"Có",source_level[u.level])
        for u in ucs
    ]+[("Cá nhân hóa / sentiment / dự báo","FR-019","Chưa tìm thấy thực thi yêu cầu","—","Ngoài MVP","NOT RUN")])
    current="# Hiện trạng và nguồn\n\nNgày kiểm tra 26/11/2026. Nhánh `main`, HEAD `38fb1ca300ce9903db033da13ee4105588ea394a`, có working tree AUTH-03 và tài liệu chưa commit trước khi soạn. Không dùng Git để suy phân công.\n\n"
    current+="**Phạm vi đọc.** README, SRS v1.1, Business Rules, ERD v5, D25–D34, hướng dẫn deployment, biểu mẫu/route, service, Spring Security, repository JPA/JDBC, model Mongo, DTO/validation, advice lỗi, V1–V7, fixture, P10 và báo cáo AUTH-02/03, G1–G6. Bằng chứng chi tiết theo lớp ở Chương 2–3.\n\n"
    current+="**Đọc kết quả theo mốc.** \n\n"+table(("Nguồn","Thời điểm","Môi trường","Kết quả"),runtime)+"\n\n## Bảng hiện trạng\n\n"+evidence
    current+="\n\n## Điểm cần phân biệt\n\n- SRS mô tả Form Login nền. D33–D34 và source bổ sung OTP, OAuth và khôi phục theo phiên.\n- ERD SQL giữ bảng đánh giá V1. Từ DATA-01, MongoDB xử lý nội dung hiện hành.\n- SRS nói quản trị FAQ; mã hiện có nạp lại nguồn ở `/admin/ai`, chưa xác định màn CRUD FAQ.\n- Catalog, giỏ, wishlist và đơn đã có mức nền. Các gói cải tiến cùng tên CART-01 đến QA-01 còn chờ trong sổ triển khai.\n- Dashboard P10 và dashboard kỳ hiện tại khác phạm vi. Chỉ báo số liệu của mốc đã quan sát.\n- Không tìm thấy hai file mẫu dưới tên quy chuẩn hay tên gốc trong workspace hoặc lịch sử Git.\n"
    index_md("HIEN_TRANG_VA_NGUON.md",current)
    print(f"{len(requirements)} FR, {len(ucs)} UC, {len(screens)} screens, {len(captions)} figures, {len(tables)} numbered tables, {len(table_purpose)} SQL tables")


if __name__ == "__main__":
    build()
