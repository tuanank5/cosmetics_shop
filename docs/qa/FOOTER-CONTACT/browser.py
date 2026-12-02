"""Chrome smoke test. Arguments: before|after|configured, local origin."""
import io
import json
from pathlib import Path
import sys
from PIL import Image
from playwright.sync_api import sync_playwright

mode, origin = sys.argv[1:]
shots = Path("docs/ui/screenshots/FOOTER-CONTACT")
shots.mkdir(parents=True, exist_ok=True)

def capture(locator, name):
    image = Image.open(io.BytesIO(locator.screenshot(animations="disabled")))
    image.save(shots / f"{name}.webp", quality=83)

with sync_playwright() as playwright:
    browser = playwright.chromium.launch(channel="chrome")
    page = browser.new_page(reduced_motion="reduce")
    errors = []
    page.on("pageerror", lambda error: errors.append(str(error)))
    page.on("console", lambda msg: errors.append(msg.text) if msg.type == "error" else None)
    results = []
    for width in ([390, 1440] if mode == "before" else [320, 390, 768, 1024, 1440]):
        page.set_viewport_size({"width": width, "height": 900})
        response = page.goto(origin + "/products")
        assert response.status == 200
        footer = page.locator(".site-footer")
        footer.scroll_into_view_if_needed()
        if mode != "configured" and width in [390, 1440]:
            capture(footer, f"{mode}-{width}")
        if mode == "before":
            continue
        columns = page.locator(".footer-grid").evaluate(
            "el => getComputedStyle(el).gridTemplateColumns.split(' ').length")
        assert columns == (4 if width >= 1200 else 2 if width >= 600 else 1)
        assert page.evaluate("document.documentElement.scrollWidth <= innerWidth")
        assert footer.locator('a[href="#"]').count() == 0
        assert footer.locator('.zalo-icon').first.evaluate("el => el.complete && el.naturalWidth > 0")
        button = page.locator(".contact-launch")
        ai = page.locator(".assistant-launch")
        assert button.count() == 1 and ai.count() == 1
        b, a = button.bounding_box(), ai.bounding_box()
        assert b["width"] >= 44 and b["height"] >= 44 and b["x"] + b["width"] <= a["x"]
        button.focus()
        page.keyboard.press("Enter")
        panel = page.locator("#contact-panel")
        assert panel.is_visible() and panel.locator("button").evaluate("el => el === document.activeElement")
        assert panel.locator('[href="tel:0345749384"]').count() == 1
        assert panel.locator('[href="https://zalo.me/0345749384"]').count() == 1
        external = panel.locator('a[target="_blank"]').evaluate_all("els => els.map(el => el.href)")
        assert all(link.startswith("https://") for link in external)
        assert any("google.com/maps/" in link for link in external) == (mode == "configured")
        for domain in ["facebook.com/", "instagram.com/", "m.me/"]:
            assert any(domain in link for link in external) == (mode == "configured")
        if mode == "after" and width == 390:
            capture(panel, "contact-390")
        page.keyboard.press("Escape")
        assert button.evaluate("el => el === document.activeElement")
        button.click()
        page.mouse.click(width - 5, 5)
        assert not panel.is_visible()
        button.click()
        panel.locator("button").click()
        ai.click()
        assert page.locator("#assistant-panel").is_visible()
        page.keyboard.press("Escape")
        results.append({"width": width, "columns": columns, "external": len(external)})
    if mode != "before":
        links = page.locator(".policy-links a").evaluate_all("els => els.map(el => el.pathname)")
        assert len(links) == len(set(links)) == 9
        for path in [*links, "/shop/contact", "/cart", "/login", "/"]:
            assert page.goto(origin + path).status == 200, path
            if path.startswith("/shop/"):
                assert page.url == origin + path, page.url
        page.locator(".contact-launch").click()
        assert page.locator("#contact-panel").is_visible()
        assert not errors, errors
    print(json.dumps({"mode": mode, "viewports": results, "consoleErrors": errors}, ensure_ascii=True))
