"""Build the route and test inventories from SourceInventory.tsv and sanitized JUnit CSV."""
import argparse
import csv
import json
import re
from collections import Counter, defaultdict
from pathlib import Path

ROOT = Path("docs/testing")

def cell(value):
    return str(value).replace("|", "&#124;").replace("\n", " ") or "—"

def table(headings, rows):
    line = lambda values: "| " + " | ".join(cell(value) for value in values) + " |"
    return "\n".join([line(headings), line(["---"] * len(headings)), *map(line, rows)]) + "\n"

def code(value):
    return f"\x60{value}\x60" if value else ""

def source_link(file, line, text):
    return f"[{text}](../../{file}#L{line})"

def access(uri):
    if uri.startswith(("/admin", "/live-support/api/admin/")):
        return "ADMIN"
    if uri.startswith(("/account", "/checkout", "/orders", "/payment/momo/mock", "/live-support/api/customer/")):
        return "CUSTOMER"
    if uri.startswith(("/live-support/api/", "/support/")) or uri == "/chat/reset":
        return "CUSTOMER, ADMIN"
    if uri.startswith(("/analytics/consent", "/analytics/events")):
        return "Guest, CUSTOMER"
    return "Công khai"

def statuses(verb, uri, response, hints):
    if uri == "/payment/momo/ipn":
        return "204, 400, 401 (xác thực IPN), 404, 409, 413, 415, 429; 403 nếu MoMo tắt và thiếu CSRF"
    if uri == "/admin/vouchers/scope-preview":
        return "200, 400 (phạm vi sai), 406 nếu Accept không tương thích"
    if response == "redirect":
        default = "302"
    elif response == "HTML / PRG":
        default = "200 (form), 302"
    elif response == "HTTP / rỗng":
        default = ""
    else:
        default = "200"
    http = {"OK": 200, "CREATED": 201, "ACCEPTED": 202, "NO_CONTENT": 204, "FOUND": 302,
            "BAD_REQUEST": 400, "UNAUTHORIZED": 401, "FORBIDDEN": 403, "NOT_FOUND": 404,
            "CONFLICT": 409, "GONE": 410, "PAYLOAD_TOO_LARGE": 413, "UNSUPPORTED_MEDIA_TYPE": 415,
            "TOO_MANY_REQUESTS": 429, "SERVICE_UNAVAILABLE": 503, "INTERNAL_SERVER_ERROR": 500,
            "ResponseEntity.ok": 200, "ResponseEntity.noContent": 204, "ResponseEntity.badRequest": 400,
            "ResponseEntity.notFound": 404, "ResponseEntity.created": 201, "ResponseEntity.accepted": 202}
    explicit = sorted({http[hint] for hint in hints.split(", ") if hint in http})
    extra = ", ".join(str(status) for status in explicit if str(status) not in default)
    media_error = "406 nếu Accept không tương thích" if response == "JSON" else ""
    return "; ".join(x for x in [default, extra, media_error] if x) or "Theo ResponseEntity"

def needs(uri, role, signature):
    data = []
    if role != "Công khai":
        data.append("phiên " + role)
    if uri.startswith("/payment/momo/ipn"):
        data.append("giao dịch mock/sandbox, HMAC")
    if "{" in uri:
        if uri.startswith(("/orders/", "/admin/orders/")):
            data.append("đơn của phiên khi CUSTOMER; trạng thái phù hợp")
        elif uri.startswith("/products/"):
            data.append("slug công khai; SKU hoạt động nếu chọn")
        else:
            data.append("giá trị path hoặc bản ghi tương ứng")
    if re.search(r"Multipart(File|HttpServletRequest)", signature):
        data.append("tệp tổng hợp đúng định dạng/dung lượng")
    if uri.startswith("/checkout"):
        data.append("địa chỉ chính chủ, SKU còn tồn, báo giá hợp lệ khi đặt")
    if "/vouchers" in uri:
        data.append("voucher/phạm vi tổng hợp")
    if uri == "/admin/dashboard":
        data.append("kỳ theo ngày Việt Nam; giao dịch PAID để đối chiếu")
    if uri.startswith("/live-support"):
        data.append("cuộc hội thoại theo phiên")
    return "; ".join(data) or "tham số theo chữ ký, nếu có"

def api_inventory(records):
    rows = []
    for _, file, line, controller, handler, verb, uri, annotations, kind, params, calls, hints, consumes, produces, headers, conditions in records:
        role = access(uri)
        if uri.startswith("/cart") and verb == "POST":
            role = "Guest, CUSTOMER"
        if uri.startswith("/live-support/api/") and "/customer/" not in uri and "/admin/" not in uri:
            role = "CUSTOMER, ADMIN"
        auth = "Không bắt buộc; phiên tùy chọn" if role in {"Công khai", "Guest, CUSTOMER"} else "JSESSIONID"
        if uri == "/payment/momo/ipn":
            auth = "HMAC MoMo"
        elif uri == "/promo/unsubscribe":
            auth = "Token hủy đăng ký cho POST"
        method_security = re.search(r'@PreAuthorize\("(.*?)"\)', annotations)
        if method_security:
            role += " · " + method_security.group(1)
        csrf = "Có" if verb in {"POST", "PUT", "PATCH", "DELETE"} else "—"
        if uri == "/payment/momo/ipn":
            csrf = "Miễn khi MoMo bật; HMAC"
        if "Multipart" in params or "MULTIPART" in consumes:
            payload = "multipart/form-data"
        elif "@RequestBody" in params or "APPLICATION_JSON" in consumes:
            payload = "application/json"
        elif verb == "GET":
            payload = "query / path" if "RequestParam" in params or "PathVariable" in params else "Không body"
        elif "@RequestParam" in params or "@ModelAttribute" in params:
            payload = "form-urlencoded / tham số"
        else:
            payload = "Không body bắt buộc; xem chữ ký"
        request_notes = "; ".join(f"{key}={val}" for key, val in [("consumes", consumes), ("headers", headers), ("params", conditions)] if val)
        if 'ResponseEntity<Void>' == kind:
            format_, media = "HTTP / rỗng", "không body"
            if uri == "/payment/momo/ipn":
                media = "body rỗng của handler; JSON lỗi khi xác thực thất bại nếu Accept yêu cầu"
        elif "Resource" in kind or "byte[]" in kind or "StreamingResponseBody" in kind or uri.endswith(".csv"):
            format_, media = "Tệp", ("text/csv" if uri.endswith(".csv") else "theo Content-Type thực tế")
        elif "ResponseBody" in annotations or "@RestController" in annotations or "ResponseEntity<" in kind:
            format_, media = "JSON", "application/json"
        elif "redirect:" in hints and re.search(r"(^|, )(?!redirect:)[a-z]+/[a-z]", hints):
            format_, media = "HTML / PRG", "text/html hoặc Location"
        elif "redirect:" in hints:
            format_, media = "redirect", "Location"
        elif kind == "String":
            format_, media = "HTML", "text/html"
        else:
            format_, media = "Theo handler", produces or "theo handler"
        if produces:
            media = produces
        rows.append([code(verb), code(uri), source_link(file, line, f"{controller}.{handler}"), role, auth,
            csrf, payload + (f" ({request_notes})" if request_notes else ""),
            code(params), f"{format_} · {media} · {code(kind)}",
            statuses(verb, uri, format_, hints) + (f" · {code(hints)}" if hints else ""),
            code(calls), needs(uri, role, params)])
    for verb, uri, handler, role, auth, csrf, payload, response, result, data in [
        ("POST", "/login", "UsernamePasswordAuthenticationFilter → LoginSuccess_Handler", "Guest", "Tài khoản/mật khẩu → JSESSIONID", "Có", "form username, password, _csrf", "redirect, cookie JSESSIONID", "302 đến đích hoặc /login?error", "tài khoản hoạt động"),
        ("POST", "/logout", "LogoutFilter", "Phiên xác thực", "JSESSIONID", "Có", "form _csrf", "redirect /?logout", "302", "phiên đã đăng nhập"),
        ("GET", "/oauth2/authorization/{registrationId}", "OAuth2AuthorizationRequestRedirectFilter", "Công khai", "Khởi tạo OAuth theo phiên", "—", "path provider", "redirect", "302 nếu cấu hình provider", "Google/GitHub cấu hình"),
        ("GET", "/login/oauth2/code/{registrationId}", "OAuth2LoginAuthenticationFilter", "Công khai", "OAuth code và state trong phiên", "—", "query code, state hoặc error", "redirect, cookie phiên", "302 thành công/lỗi", "OAuth đã khởi tạo trong phiên"),
        ("GET", "/live-support-socket", "HoTroSocket_Config (WebSocket handshake)", "CUSTOMER, ADMIN", "JSESSIONID", "HTTP GET không; STOMP CONNECT có", "Upgrade WebSocket", "WebSocket/STOMP", "101 khi upgrade hợp lệ; 401 chưa đăng nhập", "Origin hợp lệ, phiên có quyền"),
    ]:
        rows.append([code(verb), code(uri), handler, role, auth, csrf, payload, "—", response, result, "Spring Security / WebSocket", data])
    rows.sort(key=lambda row: (row[1], row[0]))
    headers = ["HTTP", "URI", "Controller và handler", "Quyền", "Xác thực", "CSRF", "Request Content-Type", "Đầu vào Java", "Phản hồi / kiểu Java", "HTTP và nhánh trong mã", "Dependency gọi trực tiếp", "Dữ liệu QA"]
    intro = f"""# Kiểm kê endpoint BeautyShop

{len(records)} mapping MVC sau khi tách alias và điều kiện phân tuyến. Bảng có thêm năm entry point Spring Security/WebSocket. Các bản ghi trùng URI có thể được chọn bằng header, HTTP method hoặc tham số. Đọc từ controller hiện tại, kể cả các controller ngoài package \x60controller\x60. Tài nguyên tĩnh do Spring Boot phục vụ nằm ngoài bảng.

Ứng dụng xác thực qua Form Login, cookie \x60JSESSIONID\x60 và SecurityContext trong session. Guest hoạt động ẩn danh, kể cả khi có session giỏ. CSRF dùng token của phiên hiện hành, cần lấy lại sau login. IPN MoMo dùng HMAC khi module bật. Live-support API chưa xác thực trả 401. Các trang được bảo vệ chuyển khách chưa xác thực đến \x60/login\x60. Sai vai trò hay thiếu/sai CSRF trả 403. Path hoặc query sai kiểu thường trả 400. Với thao tác theo đơn/địa chỉ, Service còn có thể trả 404 nếu bản ghi thiếu hoặc thuộc người khác.

Cột HTTP tổng hợp nhánh thấy trực tiếp trong handler và status mặc định theo kiểu phản hồi. Service, resolver, Security và lỗi hạ tầng có thể phát sinh status bổ sung. POST form có thể render lỗi HTTP 200, hoặc redirect 302 với flash lỗi. Các ca HTTP thực chạy và status quan sát được nằm trong [TEST_CASES.md](TEST_CASES.md).

"""
    (ROOT / "API_INVENTORY.md").write_text(intro + table(headers, rows), encoding="utf-8")

def category(file, owner, annotation):
    folder = Path(file).parent.name
    if "Migration" in owner or "Collation" in owner or "Schema_MariaDb" in owner:
        return "Database/Migration"
    if owner == "ThongKeServiceTest":
        return "Integration"
    if folder == "repository" or "DataJpaTest" in annotation:
        return "Repository"
    if "MariaDb" in owner or folder == "integration" or "Mongo_Test" in owner or "SpringBootTest" in annotation:
        return "Integration"
    if folder == "security" or "SecurityTest" in owner:
        return "Security"
    if "WebMvcTest" in annotation or folder == "controller" and owner not in {"BoLocDonKhachTest"} or folder == "admin" or owner == "AiMetricsHttpTest":
        return "Controller"
    if folder in {"service", "analytics"}:
        return "Unit Service"
    return "Khác"

def counts(results):
    if not results:
        return "Chưa chạy/chưa có lượt riêng trong XML"
    return ", ".join(f"{results[key]} {key}" for key in ("PASS", "FAIL", "SKIP") if results[key])

def read_run(path):
    data = defaultdict(Counter)
    if path and path.exists():
        with path.open(encoding="utf-8-sig", newline="") as file:
            for row in csv.DictReader(file):
                # Surefire appends the argument index for parameterized invocations.
                name = re.split(r"[\[(]", row["Method"])[0]
                data[(row["Class"].split(".")[-1].split("$")[-1], name)][row["Result"]] += 1
    return data

def tests_inventory(records, baseline, integration):
    baseline, integration = read_run(baseline), read_run(integration)
    rows, types = [], defaultdict(lambda: [0, 0, 0, Counter(), Counter()])
    files = defaultdict(set)
    test_text = {file: Path(file).read_text(encoding="utf-8-sig") for file in {r[1] for r in records}}
    for _, file, line, owner, method, annotation, class_annotations, method_annotations, expected in records:
        kind = category(file, owner, class_annotations)
        stat = types[kind]
        stat[0] += annotation == "Test"
        stat[1] += annotation == "ParameterizedTest"
        stat[2] += annotation not in {"Test", "ParameterizedTest"}
        files[kind].add(file)
        stat[3].update(baseline[(owner, method)])
        stat[4].update(integration[(owner, method)])
        content = test_text[file]
        components = list(dict.fromkeys(re.findall(r"\b(\w+_(?:Controller|Service|Repository|Policy|Config))\b", content)))
        if not components:
            components = [owner.removesuffix("Test").rstrip("_")]
        postman = "Có, qua HTTP trên fixture" if (
            "perform(" in content and kind in {"Integration", "Controller", "Security"}) else (
            "Gián tiếp qua HTTP nếu có luồng công khai" if kind in {"Unit Service", "Repository"} else "Không tương đương trực tiếp")
        status = counts(baseline[(owner, method)])
        if integration[(owner, method)]:
            status += "; MariaDB: " + counts(integration[(owner, method)])
        rows.append([
            len(rows) + 1, source_link(file, line, Path(file).name), code(method) + f" (@{annotation})",
            ", ".join(components[:12]), kind, method,
            status, postman, code(expected)
        ])
    summary = table(["Loại chính", "File", "@Test", "@ParameterizedTest", "Annotation khác", "Maven mặc định", "MariaDB chọn lọc"],
        [[kind, len(files[kind]), a, b, c, counts(d), counts(e)] for kind, (a,b,c,d,e) in sorted(types.items())])
    intro = f"""# Kiểm kê test theo phương thức

{len(set(row[1].split("#L")[0] for row in rows))} file có phương thức JUnit. Mỗi hàng trỏ đến mã nguồn và trích tối đa ba dòng assertion trực tiếp. Tên phương thức mô tả kịch bản. Đọc \x60@BeforeEach\x60, fixture và assertion còn lại tại link khi bảo vệ.

Mỗi file được xếp vào một loại chính. MockMvc trong \x60@SpringBootTest\x60 được tính vào Integration. Thống kê Service chạy SQL thật trên H2 nằm ở Integration. Controller có test bảo mật riêng được xếp Security. Cột MariaDB là lần chạy chọn lọc cùng lớp, vì vậy có thể lặp lại phương thức được báo SKIP ở lượt mặc định. Tổng theo loại lấy từ tên phương thức ghép được qua Surefire. Xem [TEST_SUMMARY.md](TEST_SUMMARY.md) cho tổng từ runner, kể cả dynamic test hoặc invocation chưa ghép.

"""
    source = Path("src/main/java/com/beautyshop")
    direct_gaps = {}
    for suffix, folder in [("Service", "service"), ("Controller", "controller")]:
        classes = list((source / folder).rglob(f"*_{suffix}.java"))
        direct_gaps[suffix] = sorted(file.stem for file in classes if not any(
            re.search(r"\b" + re.escape(file.stem) + r"\b", content) for content in test_text.values()
        ))
    gaps = """\n## Khoảng trống về kiểm thử trực tiếp\n\nDanh sách dưới đây dựa trên tên lớp xuất hiện trong file JUnit. Một lớp vẫn có thể được gọi gián tiếp qua route, Spring context hoặc Service khác. Độ phủ chín UC đã được đối chiếu theo ca cụ thể trong [UC_TEST_COVERAGE.md](UC_TEST_COVERAGE.md).\n\n"""
    for suffix, classes in direct_gaps.items():
        gaps += f"- {suffix} chưa tìm thấy tham chiếu trực tiếp ({len(classes)}) — " + ", ".join(map(code, classes)) + ".\n"
    (ROOT / "TEST_INVENTORY.md").write_text(intro + summary + gaps + "\n## Từng phương thức\n\n" + table(
        ["STT", "File test", "Phương thức", "Thành phần xuất hiện trong file", "Loại", "Kịch bản", "Trạng thái chạy", "Postman scenario", "Assertion trong mã"], rows), encoding="utf-8")

def cases_inventory(records, baseline, integration, newman):
    baseline, integration = read_run(baseline), read_run(integration)
    index = {(r[3], r[4]): r for r in records}
    with Path("docs/qa/QA-WWW/case-notes.psv").open(encoding="utf-8", newline="") as file:
        java_rows = []
        for uc, precondition, steps, expected, ref in list(csv.reader(file, delimiter="|"))[1:]:
            key = tuple(ref.split("::"))
            _, source, line, owner, method, _, annotations, *_ = index[key]
            status = integration[key] or baseline[key]
            java_rows.append([uc, precondition, steps, expected, counts(status), category(source, owner, annotations),
                source_link(source, line, f"{owner}.{method}")])
    path = Path("postman/CosmeticsShop.postman_collection.json")
    collection = json.loads(path.read_text(encoding="utf-8"))
    executions = {}
    if newman and newman.exists():
        executions = {item["request"]: item for item in json.loads(newman.read_text(encoding="utf-8"))["executions"]}
    postman_rows = []
    for folder in collection["item"]:
        for item in folder["item"]:
            request = item["request"]
            exec_lines = next(event["script"]["exec"] for event in item["event"] if event["listen"] == "test")
            checks = re.findall(r"""pm\.test\((?:"([^"]+)"|'([^']+)')""", "\n".join(exec_lines))
            actual = executions.get(item["name"])
            if actual:
                result_names = {"passed": "PASS", "failed": "FAIL", "skipped": "SKIP"}
                assertion_counts = Counter(result_names[assertion["result"]] for assertion in actual["assertions"])
                status = f"HTTP {actual['status']}; {counts(assertion_counts)}"
            else:
                status = "SKIP / chưa có lượt chạy"
            depend = sorted(set(re.findall(r"{{(\w+)}}", json.dumps(request, ensure_ascii=False))) - {"baseUrl"})
            body = request.get("body", {})
            data = ", ".join(field["key"] for field in body.get("urlencoded", [])) or body.get("mode", "")
            postman_rows.append([len(postman_rows) + 1, folder["name"], item["name"],
                "Fixture QA" + ("; " + ", ".join(depend) if depend else ""), code(f'{request["method"]} {request["url"]}'),
                data, request["description"], "; ".join(a or b for a, b in checks), status])
    intro = """# Kịch bản và kết quả thực tế

Các ca Java dưới đây là những ca trọng tâm để trình bày. [Kiểm kê đầy đủ từng phương thức](TEST_INVENTORY.md) có nguồn, loại và kết quả của toàn bộ bộ test. Các request Newman chạy trên MariaDB mới, tài khoản tổng hợp và MoMo mock. Mỗi request giữ vị trí trong [collection](../../postman/CosmeticsShop.postman_collection.json) theo thứ tự của bảng.

## Java

"""
    out = intro + table(["UC", "Điều kiện đầu vào", "Các bước", "Kết quả mong đợi", "Kết quả thực tế", "Loại", "Vị trí"], java_rows)
    out += "\n## HTTP bằng Newman\n\n" + table(["STT", "Folder", "Request", "Điều kiện", "HTTP", "Body",
        "Mục đích/bước", "Kiểm tra mong đợi", "Quan sát thực tế"], postman_rows)
    (ROOT / "TEST_CASES.md").write_text(out, encoding="utf-8")

parser = argparse.ArgumentParser()
parser.add_argument("tsv", type=Path)
parser.add_argument("--baseline", type=Path)
parser.add_argument("--integration", type=Path)
parser.add_argument("--newman", type=Path)
args = parser.parse_args()
with args.tsv.open(encoding="utf-8", newline="") as file:
    records = list(csv.reader(file, delimiter="\t", quoting=csv.QUOTE_NONE))
api_inventory([r for r in records if r[0] == "api"])
tests = [r for r in records if r[0] == "test"]
tests_inventory(tests, args.baseline, args.integration)
cases_inventory(tests, args.baseline, args.integration, args.newman)
