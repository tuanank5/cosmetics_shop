"""Exercise an isolated Docker team demo. Credentials and OTP remain in memory."""

import argparse
from http.cookiejar import CookieJar
import json
import os
import re
import secrets
import subprocess
import time
import uuid
from urllib.error import HTTPError
from urllib.parse import quote, urlencode, urlsplit
from urllib.request import (
    build_opener, HTTPRedirectHandler, HTTPCookieProcessor, ProxyHandler,
)


class NoRedirect(HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        return None


def field(html, name):
    match = re.search(r'name="' + re.escape(name) + r'"[^>]*\svalue="([^"]+)"', html)
    assert match, f"Missing form field {name}"
    return match[1]


def session(origin):
    opener = build_opener(ProxyHandler({}), HTTPCookieProcessor(CookieJar()), NoRedirect())

    def request(path, expected=200, *, form=None, page=None):
        data = None
        if form is not None:
            data = urlencode({**form, "_csrf": field(page, "_csrf")}).encode()
        try:
            response = opener.open(origin + path, data, timeout=20)
        except HTTPError as error:
            response = error
        with response:
            assert response.code == expected, f"{path}: expected {expected}, got {response.code}"
            if expected == 302:
                return urlsplit(response.headers["Location"])
            return response.read()

    return request


def text(request, path):
    return request(path).decode("utf-8")


def signup(request, mail, label):
    email = f"docker-qa-{label}-{secrets.token_hex(6)}@example.test"
    password = secrets.token_urlsafe(24)
    request("/register", 302, page=text(request, "/register"),
            form={"hoTen": "Docker QA", "email": email, "matKhau": password, "xacNhanMatKhau": password})
    for _ in range(30):
        messages = json.loads(mail("/api/v1/messages"))["messages"] or []
        message = next((m for m in messages if any(r["Address"] == email for r in m["To"])), None)
        if message:
            body = json.loads(mail("/api/v1/message/" + quote(message["ID"])))["Text"]
            otp = re.search(r"\b[0-9]{6}\b", body)
            assert otp, "OTP missing from Mailpit body"
            break
        time.sleep(1)
    else:
        raise AssertionError("OTP mail did not reach Mailpit")
    registered = request("/register/verify-otp", 302, page=text(request, "/register"), form={"otp": otp[0]})
    assert (registered.path, registered.query) == ("/login", "registered")
    login(request, email, password)
    request("/account")
    return email, password


def login(request, email, password):
    return request("/login", 302, page=text(request, "/login"), form={"username": email, "password": password})


def compose_exec(project, service, *args):
    return subprocess.check_output(
        ["docker", "compose", "--env-file", ".env.team", "-p", project, "-f", "compose.team.yml",
         "exec", "-T", service, *args], encoding="utf-8", timeout=25,
    ).strip()


def sql(project, query):
    return compose_exec(project, "mariadb", "sh", "-ec",
                        'MYSQL_PWD="$MARIADB_PASSWORD" exec mariadb --no-defaults -h mariadb --protocol=tcp '
                        '-u "$MARIADB_USER" -D "$MARIADB_DATABASE" -BN -e "$1"', "sql", query)


def mongo_reviews(project):
    db = sql(project, "SELECT DATABASE()")
    assert re.fullmatch(r"beautyshop_demo_team(?:_[a-z0-9]+)?", db)
    return compose_exec(project, "mongodb", "mongosh", "--quiet", db, "--eval",
                        'db.danh_gia.countDocuments({noiDung: "Docker QA review"})')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--project", required=True)
    parser.add_argument("--after-restart", action="store_true")
    args = parser.parse_args()
    project = args.project
    assert project.startswith("beautyshop_team_"), "Use an isolated QA project"
    web = f"http://127.0.0.1:{int(os.getenv('TEAM_APP_PORT', '8081'))}"
    mail = session(f"http://127.0.0.1:{int(os.getenv('TEAM_MAILPIT_PORT', '8025'))}")
    guest = session(web)
    home = text(guest, "/")
    assert all(marker in home for marker in ('site-footer', 'assistant-robot', '/shop/payment'))
    if os.getenv("TEAM_GOOGLE_MAPS_URL"):
        assert "www.google.com/maps" in home, "Configured Google Maps link is missing"
    for path in ("/products", "/login", "/register", "/shop/payment", "/shop/contact",
                 "/js/assistant.js", "/img/brand/beautyshop-wordmark.svg",
                 "/chat?" + urlencode({"cauHoi": "Chính sách đổi trả"})):
        guest(path)
    assert re.search(r'href="(/css/[^"]+\.css[^"]*)"', home), "Missing stylesheet"
    guest(re.search(r'href="(/css/[^"]+\.css[^"]*)"', home)[1])
    answer = guest("/chat", page=text(guest, "/chat"), form={"cauHoi": "Chính sách đổi trả"})
    assert b"data-chat-answer" in answer, "Assistant did not return an answer"
    product_page = "/products/demo-r026"
    image = re.search(r'src="(/product-images/DEMO-026(?:-B)?/main\.png)"', text(guest, product_page))
    assert image, "Product template is missing the selected SKU image"
    assert guest(image[1]).startswith(b"\x89PNG\r\n\x1a\n")
    print("PASS public pages, static assets, product image, footer and assistant FAQ")

    if args.after_restart:
        assert mongo_reviews(project) == "1", "MongoDB review disappeared after restart"
        assert len(json.loads(mail("/api/v1/messages"))["messages"]) >= 2, "Mailpit lost OTP messages"
        return

    buyer = session(web)
    signup(buyer, mail, "buyer")
    buyer("/admin/dashboard", 403)
    pending_admin = session(web)
    admin_email, admin_password = signup(pending_admin, mail, "admin")
    pending_admin("/logout", 302, page=text(pending_admin, "/account"), form={})
    updated = sql(project, "START TRANSACTION; UPDATE nguoi_dung SET vai_tro='ADMIN' WHERE "
                  f"email='{admin_email}' AND kich_hoat AND ngay_xac_minh_email IS NOT NULL AND vai_tro='CUSTOMER'; "
                  "SELECT ROW_COUNT(); COMMIT;")
    assert updated == "1", "Admin role not assigned"
    admin = session(web)
    assert login(admin, admin_email, admin_password).path == "/admin/dashboard"
    admin("/admin/dashboard")
    print("PASS Redis and Mailpit registration OTP, Customer login and Admin role")

    product, variant, stock = sql(project, "SELECT ma_san_pham,ma_bien_the,so_luong_trong_kho "
                                 "FROM bien_the_san_pham WHERE sku='DEMO-026'").split("\t")
    buyer(f"/account/wishlist/{product}", 302, page=text(buyer, product_page), form={})
    assert product_page in text(buyer, "/account/wishlist")
    print("PASS wishlist write and read")
    buyer("/cart/items", 302, page=text(buyer, product_page), form={"variant": variant, "quantity": 1})
    address_path = "/account/addresses/new"
    buyer(address_path, 302, page=text(buyer, address_path),
          form={"tenNguoiNhan": "Docker QA", "soDienThoai": "0900000000",
                "diaChiChiTiet": "Docker QA demo address", "laMacDinh": "true"})
    checkout = text(buyer, "/checkout")
    inputs = {"addressId": field(checkout, "addressId"), "voucher": "DEMO10", "ship": ""}
    priced = buyer("/checkout/quote", page=checkout, form=inputs).decode("utf-8")
    order = buyer("/checkout", 302, page=priced,
                  form={**inputs, "payment": "COD", "maBaoGia": field(priced, "maBaoGia")}).path
    assert re.fullmatch(r"/orders/[0-9]+", order)
    order_id = int(order.rsplit("/", 1)[1])
    assert sql(project, f"SELECT trang_thai,so_tien_giam FROM don_hang WHERE ma_don_hang={order_id}") == "PENDING_CONFIRMATION\t41000"
    assert sql(project, f"SELECT so_luong_trong_kho FROM bien_the_san_pham WHERE ma_bien_the={int(variant)}") == str(int(stock) - 1)
    admin_order = "/admin" + order
    for status in ("CONFIRMED", "PACKING", "SHIPPING", "DELIVERED"):
        admin(admin_order + "/status", 302, page=text(admin, admin_order), form={"status": status})
    assert sql(project, f"SELECT trang_thai FROM lan_thanh_toan WHERE ma_don_hang={order_id}") == "PAID"
    print("PASS COD, DEMO10, stock deduction and Admin delivery")

    item = sql(project, f"SELECT ma_chi_tiet_don_hang FROM chi_tiet_don_hang WHERE ma_don_hang={order_id}")
    review = f"/orders/items/{int(item)}/review"
    buyer(review, 302, page=text(buyer, review), form={"soSao": "5", "noiDung": "Docker QA review"})
    assert "Docker QA review" in text(buyer, review)
    assert mongo_reviews(project) == "1", "Review was not stored in MongoDB"
    print("PASS review write and read through the app and MongoDB")

    return_form = order + "/returns/new"
    case_path = buyer(return_form, 302, page=text(buyer, return_form),
                      form={"loai": "DOI_HANG", "lyDo": "Docker QA exchange", f"soLuong[{item}]": 1}).path
    assert re.fullmatch(r"/account/returns/[0-9]+", case_path)
    room = "/support/" + case_path.rsplit("/", 1)[1]
    for member, role in ((buyer, "account"), (admin, "admin")):
        member(room + "/messages", page=text(member, "/" + role + room),
               form={"requestId": str(uuid.uuid4()), "text": "Docker QA " + role})
    assert len(json.loads(buyer(room + "/messages"))) == len(json.loads(admin(room + "/messages"))) == 2
    print("PASS Customer/Admin support messages and shared history via HTTP")


if __name__ == "__main__":
    main()
