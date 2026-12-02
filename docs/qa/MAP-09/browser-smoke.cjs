const assert = require('node:assert/strict');
const fs = require('node:fs/promises');
const path = require('node:path');
const { chromium } = require(process.env.MAP09_PLAYWRIGHT || 'playwright-core');

const origin = new URL(process.argv[2]);
assert.equal(origin.hostname, '127.0.0.1');
const screenshots = path.resolve(__dirname, '../../ui/screenshots/MAP-09');
const isMap = url => new URL(url).hostname === 'www.google.com' && new URL(url).pathname.startsWith('/maps');

async function main() {
  await fs.mkdir(screenshots, { recursive: true });
  const browser = await chromium.launch({ channel: 'chrome' });
  const results = [];
  try {
    for (const width of [1440, 390]) {
      for (const colorScheme of ['light', 'dark']) {
        const context = await browser.newContext({ viewport: { width, height: 900 }, colorScheme });
        const page = await context.newPage();
        const mapRequests = [];
        const errors = [];
        page.on('request', request => { if (isMap(request.url())) mapRequests.push(request.url()); });
        page.on('pageerror', error => errors.push(error.message));
        assert.equal((await page.goto(new URL('/products', origin).href)).status(), 200);

        const footer = page.locator('.site-footer');
        const map = footer.getByRole('region', { name: 'Bản đồ' });
        const link = map.getByRole('link', { name: 'Mở Google Maps' });
        const load = map.getByRole('button', { name: 'Xem bản đồ tại đây' });
        await load.scrollIntoViewIfNeeded();
        assert.equal(await map.locator('iframe').count(), 0);
        assert.equal(mapRequests.length, 0);
        assert.match(await map.innerText(), /Vị trí tham khảo \/ địa chỉ demo\s+12 Nguyễn Văn Bảo, Gò Vấp, TP\. Hồ Chí Minh, Việt Nam/);
        const target = new URL(await link.getAttribute('href'));
        assert.equal(target.origin, 'https://www.google.com');
        assert.equal(target.searchParams.get('query_place_id'), 'ChIJMW9T77PedDERexVWybe4e4s');

        const contact = await footer.getByRole('region', { name: 'Liên hệ' }).boundingBox();
        const location = await map.boundingBox();
        if (width === 1440) {
          assert.ok(location.x >= contact.x + contact.width && location.y === contact.y);
        } else {
          assert.ok(location.y >= contact.y + contact.height && location.x === contact.x);
        }

        const contactButton = page.getByRole('button', { name: 'Liên hệ', exact: true });
        const assistant = page.getByRole('button', { name: 'Mở trợ lý BeautyShop AI' });
        const contactButtonBox = await contactButton.boundingBox();
        const assistantBox = await assistant.boundingBox();
        assert.ok(contactButtonBox.x + contactButtonBox.width <= assistantBox.x);
        await contactButton.click();
        assert.ok(await page.getByRole('dialog', { name: 'Liên hệ BeautyShop' }).isVisible());
        await page.keyboard.press('Escape');
        await assistant.click();
        assert.ok(await page.getByRole('dialog', { name: 'BeautyShop AI' }).isVisible());
        await page.keyboard.press('Escape');
        assert.equal(mapRequests.length, 0);

        const blocked = colorScheme === 'dark';
        if (blocked) await page.route(url => isMap(url.href), route => route.abort('blockedbyclient'));
        const outcome = blocked
          ? page.waitForEvent('requestfailed', request => isMap(request.url()))
          : page.waitForResponse(response => isMap(response.url()) && response.status() === 200);
        await load.press('Enter');
        const frame = map.locator('iframe');
        assert.equal(await frame.getAttribute('title'), 'Google Maps: Đại học Công nghiệp TP.HCM, 12 Nguyễn Văn Bảo');
        assert.equal(await frame.getAttribute('loading'), 'lazy');
        assert.equal(await frame.getAttribute('referrerpolicy'), 'no-referrer');
        assert.ok(!new URL(await frame.getAttribute('src')).searchParams.has('key'));
        const frameBox = await frame.boundingBox();
        assert.ok(frameBox.width <= location.width && frameBox.height === 192);
        assert.ok(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth));
        const embedResponse = await outcome;
        assert.ok(await link.isVisible());
        assert.equal(await load.count(), 0);
        assert.deepEqual(errors, []);
        if (!blocked) {
          const embedHtml = await embedResponse.text();
          assert.ok(embedHtml.includes('ChIJMW9T77PedDERexVWybe4e4s'));
          assert.ok(embedHtml.includes('12 Nguyễn Văn Bảo'));
          await page.frameLocator('.footer-map-frame').locator('canvas:visible, a[href*="google.com/maps"]:visible').first()
            .waitFor({ state: 'visible' });
          await page.evaluate(() => window.scrollTo({ top: document.documentElement.scrollHeight, behavior: 'instant' }));
          const start = await (width === 1440 ? footer.locator('.footer-grid') : footer.locator('.footer-contact')).boundingBox();
          const last = await map.boundingBox();
          const y = Math.floor(start.y);
          const height = Math.ceil(last.y + last.height) - y;
          assert.ok(y >= 0 && y + height <= 900);
          await page.screenshot({ clip: { x: 0, y, width, height }, path: path.join(screenshots, `footer-${width}.png`) });
        } else {
          await context.route(url => url.href === target.href, route => route.fulfill({ body: 'Google Maps fallback' }));
          const popupEvent = page.waitForEvent('popup');
          await link.click();
          const popup = await popupEvent;
          await popup.waitForURL(target.href);
          await popup.close();
        }
        const result = { width, colorScheme, requestsBeforeClick: 0, embed: blocked ? 'blocked; fallback opened' : 'live Google Maps; verified IUH place ID' };
        results.push(result);
        console.error(JSON.stringify(result));
        await context.close();
      }
    }

    const context = await browser.newContext({ javaScriptEnabled: false });
    const page = await context.newPage();
    let mapRequests = 0;
    page.on('request', request => { if (isMap(request.url())) mapRequests++; });
    for (const route of ['/login', '/cart', '/products/fixture-a']) {
      assert.equal((await page.goto(new URL(route, origin).href)).status(), 200);
      assert.equal(await page.locator('.footer-map iframe').count(), 0);
      assert.ok(await page.getByRole('link', { name: 'Mở Google Maps' }).isVisible());
      assert.equal(await page.getByRole('button', { name: 'Xem bản đồ tại đây' }).count(), 0);
    }
    assert.equal(mapRequests, 0);
    await context.close();

    for (const [username, route] of [
      [process.env.MAP09_BUYER_USERNAME, '/checkout'],
      [process.env.MAP09_ADMIN_USERNAME, '/admin/catalog/products']
    ]) {
      assert.ok(username && process.env.MAP09_FIXTURE_PASSWORD, 'Missing credentials for the local browser fixture');
      const signedIn = await browser.newPage();
      const requests = [];
      signedIn.on('request', request => { if (isMap(request.url())) requests.push(request.url()); });
      await signedIn.goto(new URL('/login', origin).href);
      await signedIn.locator('#username').fill(username);
      await signedIn.locator('#password').fill(process.env.MAP09_FIXTURE_PASSWORD);
      await signedIn.locator('form[action="/login"] button[type="submit"]').click();
      const rendered = await signedIn.goto(new URL(route, origin).href);
      assert.equal(rendered.status(), 200);
      assert.equal(new URL(signedIn.url()).pathname, route);
      if (route === '/checkout') {
        assert.ok(await signedIn.getByRole('region', { name: 'Bản đồ' }).isVisible());
        assert.equal(await signedIn.locator('.footer-map iframe').count(), 0);
        assert.ok(await signedIn.locator('[data-checkout-total]').isVisible());
      } else {
        assert.ok(await signedIn.locator('.admin-footer').isVisible());
        assert.equal(await signedIn.locator('.footer-map, script[src$="/footer-map.js"]').count(), 0);
      }
      assert.deepEqual(requests, []);
      await signedIn.close();
    }
    console.log(JSON.stringify({ chrome: browser.version(), results, regressions: ['contact', 'assistant', 'login', 'cart', 'product', 'checkout', 'admin'], javascriptDisabledFallback: true }, null, 2));
  } finally {
    await browser.close();
  }
}

main().catch(error => {
  console.error(error);
  process.exitCode = 1;
});
