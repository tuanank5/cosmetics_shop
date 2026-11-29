"""Exercise the packaged SSR application with a cookie jar on the CART-01 fixture."""
import http.cookiejar
import json
import os
from html.parser import HTMLParser
from pathlib import Path
import sys
from urllib.parse import urlencode, urlsplit
from urllib.request import build_opener, HTTPCookieProcessor

site = sys.argv[1]
assert urlsplit(site).hostname == "127.0.0.1"
client = build_opener(HTTPCookieProcessor(http.cookiejar.CookieJar()))


class Fields(HTMLParser):
    def __init__(self, html):
        super().__init__()
        self.values = {}
        self.feed(html)

    def handle_starttag(self, tag, attrs):
        attrs = dict(attrs)
        if tag == "input" and "name" in attrs:
            self.values[attrs["name"]] = attrs.get("value", "")


def request(route, form=None):
    data = urlencode(form).encode() if form is not None else None
    with client.open(site + route, data=data, timeout=15) as response:
        assert response.status == 200
        return urlsplit(response.url).path, response.read().decode("utf-8")


_, html = request("/products")
assert "/products/fixture-a" in html
_, html = request("/products/fixture-a")
request("/cart/items", {"variant": "1", "_csrf": Fields(html).values["_csrf"]})
_, html = request("/cart")
assert Fields(html).values["quantity"] == "1"
route, html = request("/checkout")
assert route == "/login"
route, html = request("/login", {"username": "buyer@example.invalid",
                                 "password": os.environ["CART01_FIXTURE_PASS"],
                                 "_csrf": Fields(html).values["_csrf"]})
assert route == "/checkout" and "data-checkout-total" in html
assert Fields(html).values["addressId"] == "1"
for rejected in (False, True):
    _, html = request("/chat")
    marker = "base@example.invalid"
    question = "Đổi trả trong bao lâu?" + (" " + marker if rejected else "")
    _, html = request("/chat", {"cauHoi": question, "_csrf": Fields(html).values["_csrf"]})
    assert "Vui lòng bỏ dữ liệu cá nhân" in html if rejected else "7 ngày" in html
    if rejected:
        assert marker not in html

evidence = {"transport": "HTTP, cookie jar and SSR forms", "profile": "dev",
            "jarSha256": os.environ["BASE_JAR_HASH"],
            "passed": ["catalog", "product", "guest cart", "checkout login redirect",
                       "form login", "customer checkout quote", "FAQ", "D35 rejection"]}
Path(os.environ["BASE_QA"], "http-smoke.json").write_text(json.dumps(evidence, indent=2) + "\n", encoding="utf-8")
