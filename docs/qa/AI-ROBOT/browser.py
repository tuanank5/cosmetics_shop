"""Chạy qua run.ps1 với Chrome, Python Playwright và ffmpeg của Playwright."""
import json
import os
import sys
from pathlib import Path

from playwright.sync_api import expect, sync_playwright

site = sys.argv[1]
assert site == "http://127.0.0.1:18436"
images = Path("docs/ui/screenshots/AI-ROBOT")
results = {}
widths = [320, 390, 768, 1024, 1440]


def viewport_fits(page):
    assert page.evaluate("document.documentElement.scrollWidth <= innerWidth")


def shot(page, name):
    page.screenshot(path=images / (name + ".webp"), type="webp", quality=78)


with sync_playwright() as pw:
    browser = pw.chromium.launch(channel="chrome")
    ctx = browser.new_context(viewport={"width": 390, "height": 780},
                              record_video_dir="target/robot-video",
                              record_video_size={"width": 390, "height": 780})
    page = ctx.new_page()
    errors = []
    posts = []
    page.on("pageerror", lambda error: errors.append(str(error)))
    page.on("console", lambda msg: errors.append(msg.text) if msg.type == "error" else None)
    page.on("request", lambda req: posts.append(req.method) if req.url == site + "/chat" and req.method == "POST" else None)
    launch = page.locator(".assistant-launch")
    panel = page.locator("#assistant-panel")
    field = panel.locator("textarea")
    page.goto(site)
    expect(launch).to_have_count(1)
    expect(panel).to_have_count(1)
    robot = launch.locator(".robot-float")
    transform = robot.evaluate("e => getComputedStyle(e).transform")
    page.wait_for_function("(initial) => getComputedStyle(document.querySelector('.assistant-launch .robot-float')).transform !== initial", arg=transform)
    page.wait_for_function("getComputedStyle(document.querySelector('.assistant-launch .robot-eyes')).transform.split(',')[3] < .8", polling=20)
    launch.hover()
    expect(launch.locator(".robot-arm-right")).to_have_css("animation-name", "robot-wave")
    shot(page, "robot-storefront")
    launch.click()
    expect(panel).to_have_attribute("data-state", "greeting")
    expect(field).to_be_focused()
    field.fill("Sản phẩm bán chạy nhất")
    # Quan sát hai lần submit cùng lượt JS để bắt race trước khi GET CSRF xong.
    assert field.evaluate("""e => { e.form.requestSubmit(); e.form.requestSubmit();
        return e.closest('dialog').dataset.state; }""") == "thinking"
    expect(panel).to_have_attribute("data-state", "speaking")
    expect(panel.locator(".robot-mouth")).to_have_css("animation-name", "robot-talk")
    expect(panel).to_have_attribute("data-state", "idle")
    assert len(posts) == 1
    field.fill("Fixture Serum")
    field.press("Enter")
    expect(panel).to_have_attribute("data-state", "error")
    expect(panel.locator(".chat-service-notice")).to_be_visible()
    card = panel.locator(".assistant-product").first
    expect(card).to_contain_text("Fixture Brand")
    expect(card).to_contain_text("100.000")
    assert card.locator("img").evaluate("e => e.complete && e.naturalWidth > 0")
    expect(card.locator("a").first).to_have_attribute("href", "/products/fixture-a?variant=1")
    assert len(posts) == 2
    shot(page, "robot-product")
    page.keyboard.press("Escape")
    expect(launch).to_be_focused()
    video = page.video
    ctx.close()
    video.save_as(images / "robot-demo.webm")
    results["demo"] = ["idle", "blink", "hover", "greeting", "thinking", "speaking", "idle", "product", "single POST"]

    ctx = browser.new_context()
    page = ctx.new_page()
    page.on("pageerror", lambda error: errors.append(str(error)))
    page.on("console", lambda msg: errors.append(msg.text) if msg.type == "error" else None)
    launch = page.locator(".assistant-launch")
    panel = page.locator("#assistant-panel")
    field = panel.locator("textarea")
    page.goto(site + "/products")
    for width in widths:
        page.set_viewport_size({"width": width, "height": 850})
        viewport_fits(page)
        expect(launch).to_have_count(1)
        contact = page.locator(".contact-launch")
        assert contact.bounding_box()["x"] + contact.bounding_box()["width"] < launch.bounding_box()["x"]
        contact.click()
        expect(page.locator("#contact-panel")).to_be_visible()
        page.keyboard.press("Escape")
        expect(contact).to_have_attribute("aria-expanded", "false")
        launch.focus()
        page.keyboard.press("Space" if width == 320 else "Enter")
        expect(launch).to_have_attribute("aria-expanded", "true")
        expect(field).to_be_focused()
        viewport_fits(page)
        assert panel.evaluate("e => e.scrollWidth <= e.clientWidth")
        page.keyboard.press("Shift+Enter")
        assert "\n" in field.input_value()
        field.fill("")
        if width in (320, 1440):
            shot(page, f"chat-{width}")
        panel.locator("[data-assistant-close]").click()
        expect(launch).to_be_focused()
        expect(launch).to_have_attribute("aria-expanded", "false")
    results["widths"] = widths
    page.emulate_media(reduced_motion="reduce")
    assert launch.evaluate("e => e.getAnimations({subtree:true}).length") == 0
    launch.click()
    expect(field).to_be_focused()
    # Backend thật trả lỗi validation khi vượt giới hạn 500 ký tự.
    field.evaluate("e => e.value = 'x'.repeat(501)")
    field.press("Enter")
    expect(panel).to_have_attribute("data-state", "error")
    expect(panel.locator("[data-assistant-error]")).not_to_be_empty()
    field.fill("Fixture Serum")
    panel.locator("[data-assistant-retry]").click()
    expect(panel.locator(".assistant-product").first).to_be_visible()
    results["retryAfterValidation"] = True
    for path in ["/cart", "/products/fixture-a"]:
        page.goto(site + path)
        expect(launch).to_have_css("position", "static")
    page.goto(site + "/login")
    page.locator('[name=username]').fill("buyer@example.invalid")
    page.locator('[name=password]').fill(os.environ["CART01_FIXTURE_PASS"])
    page.locator('form:has(#password) [type=submit]').click()
    page.goto(site + "/checkout")
    assert page.url.endswith("/checkout")
    expect(launch).to_have_css("position", "static")
    launch.click()
    panel.locator(".assistant-prompts button").first.click()
    expect(panel.locator("article.assistant-reply")).to_be_visible()
    results["checkoutInlineAndChip"] = True
    page.goto(site + "/chat")
    expect(launch).to_have_count(0)
    ctx.clear_cookies()
    page.goto(site + "/login")
    page.locator('[name=username]').fill("admin@example.invalid")
    page.locator('[name=password]').fill(os.environ["CART01_FIXTURE_PASS"])
    page.locator('form:has(#password) [type=submit]').click()
    page.wait_for_url("**/admin/**")
    page.goto(site + "/admin/dashboard")
    assert page.url.endswith("/admin/dashboard")
    expect(page.locator("main")).to_be_visible()
    expect(launch).to_have_count(0)
    expect(panel).to_have_count(0)
    results["adminDashboard"] = True
    assert not errors, errors
    results["consoleErrors"] = errors
    browser.close()
Path("docs/qa/AI-ROBOT/browser.json").write_text(json.dumps(results, indent=2), encoding="utf8")
