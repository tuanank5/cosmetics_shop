"""Hồi quy trên fixture dev loopback của FINAL-INTEGRATION."""
import json
import os
import re
import sys
import uuid
from pathlib import Path
from urllib.request import urlopen

from playwright.sync_api import expect, sync_playwright

site = sys.argv[1]
assert site == "http://127.0.0.1:18409"
results = []


def passed(name):
    results.append(name)
    Path("docs/qa/FINAL-INTEGRATION/commerce.json").write_text(
        json.dumps(results, ensure_ascii=False, indent=2), encoding="utf8")


def login(page, email, password):
    page.goto(site + "/login")
    page.locator("#username").fill(email)
    page.locator("#password").fill(password)
    page.locator("form:has(#password) button[type=submit]").click()
    assert "/login" not in page.url


with sync_playwright() as pw:
    browser = pw.chromium.launch(channel="chrome")
    buyer = browser.new_page()
    login(buyer, "buyer@example.invalid", os.environ["CART01_FIXTURE_PASS"])
    buyer.goto(site + "/checkout")
    buyer.locator("[name=payment][value=MOMO]").check()
    buyer.locator("[data-place-order]").click()
    buyer.wait_for_url("**/payment/momo/mock/*")
    buyer.locator("button[value='0']").click()
    buyer.wait_for_url("**/orders/*")
    order = buyer.url.split("/")[-1]
    assert order.isdigit()
    passed("MoMo mock checkout and callback")
    buyer.locator("form[action$='/reorder'] button").click()
    buyer.wait_for_url("**/cart**")
    expect(buyer.locator("main")).to_contain_text("Fixture Serum")
    passed("Reorder from order history")
    buyer.goto(site + "/checkout")
    buyer.locator("#voucher").fill("FINAL10")
    buyer.locator("[data-checkout-form] button[type=submit]").click()
    expect(buyer.locator("#checkout-order [name=voucher]")).to_have_value("FINAL10")
    buyer.locator("[name=payment][value=COD]").check()
    buyer.locator("[data-place-order]").click()
    buyer.wait_for_url("**/orders/*")
    assert buyer.url.split("/")[-1] != order
    expect(buyer.locator("main")).to_contain_text("COD")
    passed("Checkout COD with server-confirmed voucher")
    admin = browser.new_page()
    login(admin, "admin@example.invalid", os.environ["CART01_FIXTURE_PASS"])
    admin.goto(site + "/admin/orders/901/refunds")
    admin.locator("form:has([name=maLan]) button").click()
    expect(admin.locator("main")).to_contain_text("Yêu cầu hoàn đã được ghi nhận")
    passed("Create refund request for fixture payment pending refund")
    admin.goto(site + "/admin/returns/1")
    admin.locator("button[value=APPROVED]").click()
    for status in ["CONTACTED", "RECEIVED", "EXCHANGED", "COMPLETED"]:
        form = admin.locator("form[action$='/exchange']")
        form.locator("textarea").fill("Xác nhận trên fixture QA")
        form.locator("button[value=" + status + "]").click()
    expect(admin.locator("form[action$='/exchange']")).to_have_count(0)
    passed("Approve and complete physical exchange")
    admin.goto(site + "/admin/catalog/products/1/variants/1/edit")
    stock = admin.locator("[name=soLuongTrongKho]")
    stock.fill("15")
    admin.locator("form:has([name=soLuongTrongKho]) button[type=submit]").click()
    admin.goto(site + "/admin/catalog/products/1/variants/1/edit")
    expect(stock).to_have_value("15")
    passed("Admin edit SKU stock")
    admin.goto(site + "/admin/vouchers/new")
    expect(admin.locator("[data-scope-preview] [role=status]")).to_contain_text("biến thể")
    passed("Admin voucher scope preview")
    admin.goto(site + "/admin/users")
    assert admin.url.endswith("/admin/users")
    passed("Admin account management")
    guest = browser.new_page()
    guest.goto(site + "/register")
    email = "final-" + uuid.uuid4().hex[:10] + "@example.invalid"
    password = uuid.uuid4().hex
    guest.locator("[name=hoTen]").fill("Fixture")
    guest.locator("[name=email]").fill(email)
    guest.locator("#matKhau").fill(password)
    guest.locator("#xacNhanMatKhau").fill(password)
    guest.locator("form:has(#matKhau) button[type=submit]").click()
    expect(guest.locator("#otp")).to_be_visible()
    mail = "http://127.0.0.1:18326/api/v1/"
    messages = json.load(urlopen(mail + "messages", timeout=5))["messages"]
    msg = next(m for m in messages if any(t["Address"] == email for t in m["To"]))
    body = json.load(urlopen(mail + "message/" + msg["ID"], timeout=5))["Text"]
    guest.locator("#otp").fill(re.search(r"\b\d{6}\b", body).group())
    guest.locator("form:has(#otp) button[type=submit]").click()
    guest.wait_for_url("**/login?registered")
    login(guest, email, password)
    passed("Chrome register, Mailpit OTP and sign in")
    browser.close()
