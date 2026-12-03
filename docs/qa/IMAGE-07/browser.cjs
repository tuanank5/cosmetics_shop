const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { chromium } = require(process.env.IMAGE07_PLAYWRIGHT);

const [baseURL, slug, product, skuA, skuB] = process.argv.slice(2);
const admin = '/admin/catalog/products';
const edit = admin + '/' + product + '/edit';
const detail = '/products/' + slug;
const screenshots = process.env.QA_SCREENSHOT_DIR || path.resolve(__dirname, '../../ui/screenshots/IMAGE-07');
const widths = [1440, 390];
const fixture = i => ({
  name: 'image-' + i + '.png',
  mimeType: 'image/png',
  buffer: Buffer.from(process.env['IMAGE07_QA_IMAGE_' + i], 'base64'),
});
const result = { browser: process.env.QA_CHROMIUM_CHANNEL || 'Edge', widths, checks: [] };
let stage = 'launch';

async function checkBrowser() {
  const profile = process.env.QA_RUN_DIR ? path.join(process.env.QA_RUN_DIR,'image-profile') : path.resolve(__dirname, '../../../target/image07-browser/runtime');
  fs.mkdirSync(profile, { recursive: true });
  fs.mkdirSync(screenshots, { recursive: true });
  const context = await chromium.launchPersistentContext(profile, {
    channel: process.env.QA_CHROMIUM_CHANNEL || 'msedge',
    headless: true,
    baseURL,
    viewport: { width: 1440, height: 900 },
    acceptDownloads: false,
    env: { ...process.env, TEMP: profile, TMP: profile },
  });
  try {
    const page = context.pages()[0];
    const errors = [];
    page.on('pageerror', error => errors.push(error.name));
    await context.route('**/*', route => {
      const url = new URL(route.request().url());
      if (url.protocol === 'blob:') return route.continue();
      if (url.origin !== baseURL) return route.abort();
      return route.continue();
    });
    const save = async () => {
      await page.locator('.catalog-form button[type=submit]').click();
      await page.waitForURL(url => url.pathname === admin, { timeout: 8000 });
    };
    const visible = sel => page.locator(sel).waitFor({ state: 'visible' });
    const fits = async () => assert.ok(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth));

    stage = 'login';
    await page.goto('/login');
    await page.locator('[name=username]').fill(process.env.IMAGE07_QA_USER);
    await page.locator('[name=password]').fill(process.env.IMAGE07_QA_PASS);
    await page.locator('form[action="/login"] button[type=submit]').click();
    await page.goto(edit);
    assert.equal(new URL(page.url()).pathname, edit);

    stage = 'preview and validation';
    const inputs = page.locator('[data-gallery-file]');
    const previews = page.locator('[data-gallery-preview]');
    assert.equal(await inputs.count(), 3);
    await inputs.first().setInputFiles({ ...fixture(0), buffer: Buffer.alloc(2 * 1024 * 1024 + 1) });
    assert.match(await page.locator('[data-gallery-feedback]').first().innerText(), /2 MB/);
    await inputs.first().setInputFiles({ ...fixture(0), buffer: Buffer.from('invalid PNG') });
    await page.getByText('Nội dung tập tin không phải ảnh hợp lệ.', { exact: true }).waitFor();
    for (let i = 0; i < 3; i++) await inputs.nth(i).setInputFiles(fixture(i));
    for (let i = 0; i < 3; i++) {
      await previews.nth(i).waitFor({ state: 'visible' });
      await page.waitForFunction(index => document.querySelectorAll('[data-gallery-preview]')[index].naturalWidth > 0, i);
    }
    await page.locator('[name=galleryPrimary][value="2"]').check();
    await page.locator('[data-gallery-position]').last().selectOption('1');
    assert.equal(await page.locator('[data-gallery-position]').first().inputValue(), '3');
    result.checks.push('3 previews, invalid content, oversize, reorder, representative selection');

    stage = 'submit multipart form';
    await save();
    await page.goto(edit);
    assert.equal(await page.locator('[data-gallery-preview][src]').count(), 3);
    assert.equal(await page.locator('[name=galleryPrimary]:checked').inputValue(), '0');
    for (const width of widths) {
      await page.setViewportSize({ width, height: 900 });
      await fits();
      await page.locator('[data-admin-gallery]').evaluate(el => {
        el.scrollIntoView({ block: 'start' });
        window.scrollBy(0, -80);
      });
      if(process.env.QA_SCREENSHOTS !== 'false')await page.screenshot({ path: path.join(screenshots, 'admin-' + width + '.png') });
    }
    result.checks.push('Actual authenticated multipart POST, persisted order and primary');

    stage = 'storefront responsive and SKU isolation';
    const main = page.locator('[data-gallery-main]');
    const buttons = page.locator('[data-gallery-thumb]');
    const urls = [];
    for (const [index, width] of widths.entries()) {
      await page.setViewportSize({ width, height: 900 });
      await page.goto(detail + '?variant=' + [skuA, skuB][index]);
      await visible('[data-gallery-thumbs]');
      await fits();
      assert.equal(await buttons.count(), 3);
      assert.equal(await buttons.first().getAttribute('aria-pressed'), 'true');
      assert.equal(await page.locator('.pdp-sku-photo img').getAttribute('src'),
        ['/product-images/DEMO-026/main.png', '/product-images/DEMO-026-B/main.png'][index]);
      urls.push(await main.getAttribute('src'));
      if(process.env.QA_SCREENSHOTS !== 'false')await page.screenshot({ path: path.join(screenshots, 'storefront-' + width + '.png') });
    }
    assert.equal(urls[0], urls[1]);
    result.checks.push('Same 3 shared photos with both Vanicream URLs isolated per selected SKU');

    stage = 'keyboard, click and image fallback';
    await buttons.first().focus();
    await buttons.first().press('ArrowRight');
    assert.equal(await buttons.nth(1).getAttribute('aria-pressed'), 'true');
    await buttons.last().click();
    assert.equal(await buttons.last().getAttribute('aria-pressed'), 'true');
    await buttons.last().press('Home');
    assert.equal(await main.getAttribute('src'), urls[0]);
    const failedUrl = '/uploads/product/00000000-0000-4000-8000-000000000000.png';
    await buttons.nth(1).evaluate((button, url) => { button.dataset.url = url; }, failedUrl);
    const failedImage = page.waitForResponse(response => new URL(response.url()).pathname === failedUrl && response.status() === 404);
    await buttons.nth(1).click();
    await failedImage;
    await page.waitForFunction(url => document.querySelector('[data-gallery-main]').getAttribute('src') === url, urls[0]);
    assert.equal(await buttons.first().getAttribute('aria-pressed'), 'true');
    result.checks.push('ArrowRight, Home, click, and fallback to representative after a missing image returned HTTP 404');

    stage = 'delete secondary image';
    await page.goto(edit);
    await page.locator('[data-gallery-remove]').last().check();
    await save();
    await page.goto(detail);
    assert.equal(await buttons.count(), 2);
    const catalog = await page.goto('/products?q=Vanicream');
    assert.equal(catalog.status(), 200);
    assert.deepEqual(errors, []);
    result.checks.push('Secondary photo removal and catalog regression');
    fs.writeFileSync(process.env.QA_EVIDENCE_DIR ? path.join(process.env.QA_EVIDENCE_DIR,'image-browser.json') : path.join(__dirname,'browser.json'), JSON.stringify(result, null, 2) + '\n');
  } finally {
    await context.close();
  }
}

checkBrowser().catch(() => {
  // Browser traces may include generated fixture credentials or CSRF tokens.
  console.error('IMAGE-07 browser QA failed at ' + stage);
  process.exitCode = 1;
});
