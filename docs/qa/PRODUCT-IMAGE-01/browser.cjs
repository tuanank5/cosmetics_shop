const { chromium } = require(process.env.PRODUCT_IMAGE_PLAYWRIGHT);
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');

const [baseURL, slug, category, brand] = process.argv.slice(2);
const root = '/admin/catalog/products';
const widths = [375, 768, 1440];
const png = Buffer.from(process.env.PRODUCT_IMAGE_QA_PNG, 'base64');
const fixture = { name: 'fixture.png', mimeType: 'image/png', buffer: png };
let stage = 'launch';

async function verify() {
  const browser = await chromium.launch({ channel: process.env.QA_CHROMIUM_CHANNEL || 'msedge' });
  try {
    const context = await browser.newContext({ baseURL });
    await context.route('**/*', route => new URL(route.request().url()).origin === baseURL
      ? route.continue() : route.abort());
    const page = await context.newPage();
    const errors = [];
    page.on('pageerror', error => errors.push(error.name));
    stage = 'sign-in';
    await page.goto('/login');
    await page.locator('[name=username]').fill(process.env.PRODUCT_IMAGE_QA_USER);
    await page.locator('[name=password]').fill(process.env.PRODUCT_IMAGE_QA_PASS);
    await page.locator('form[action="/login"] button[type=submit]').click();
    await page.goto(root + '/new');
    assert.ok(page.url().endsWith(root + '/new'));

    stage = 'preview';
    const upload = page.locator('[data-gallery-file]').first();
    await upload.setInputFiles({ ...fixture, buffer: Buffer.alloc(2 * 1024 * 1024 + 1) });
    assert.match(await page.locator('[data-gallery-feedback]').first().innerText(), /2 MB/);
    await upload.setInputFiles({ ...fixture, buffer: Buffer.from('invalid image fixture') });
    await page.locator('[data-gallery-feedback]').filter({hasText: 'không phải ảnh hợp lệ'}).waitFor();
    await upload.setInputFiles(fixture);
    await page.waitForFunction(() => {
      const image = document.querySelector('[data-gallery-preview]');
      return !image.hidden && image.naturalWidth > 0;
    });
    stage = 'responsive';
    for (const width of widths) {
      await page.setViewportSize({ width, height: 900 });
      assert.ok(await upload.evaluate(input => {
        const box = input.getBoundingClientRect();
        return box.width > 0 && box.left >= 0 && box.right <= window.innerWidth;
      }));
      assert.ok(await page.evaluate(() => document.documentElement.scrollWidth <= window.innerWidth));
    }
    stage = 'multipart';
    await page.locator('#name').fill('Fixture ảnh sản phẩm');
    await page.locator('#slug').fill(slug);
    await page.locator('#categoryId').selectOption(category);
    await page.locator('#brandId').selectOption(brand);
    await page.locator('.catalog-form button[type=submit]').click();
    await page.waitForURL(url => url.pathname === root);
    stage = 'catalog search';
    await page.reload();
    await page.goto(root + '?q=' + slug);
    await page.getByRole('row').filter({ hasText: slug }).locator('a[href*="/edit"]').click();
    stage = 'persisted preview';
    const image = page.locator('[data-gallery-preview][src^="/uploads/product/"]');
    await image.waitFor();
    const url = await image.getAttribute('src');
    assert.match(url, /^\/uploads\/product\/[a-f0-9-]+\.png$/);
    stage = 'persisted image HTTP';
    assert.equal((await context.request.get(url)).status(), 200);
    stage = 'size limit';
    const token = await page.locator('.catalog-form input[name="_csrf"]').inputValue();
    const revision = await page.locator('[name=galleryRevision]').inputValue();
    const oversized = await context.request.post(new URL(page.url()).pathname, {
      headers: { 'X-CSRF-TOKEN': token },
      multipart: {
        name: 'Fixture', slug: 'fixture-' + slug, categoryId: category, brandId: brand, galleryRevision: revision,
        'gallerySlots[0].file': { name: 'fixture.png', mimeType: 'image/png', buffer: Buffer.alloc(2 * 1024 * 1024 + 1) },
      }
    });
    assert.equal(oversized.status(), 200);
    assert.match(await oversized.text(), /ảnh vượt quá 2 MB/);
    stage = 'check deletion';
    await page.locator('[data-gallery-remove]').check();
    stage = 'save deletion';
    await page.locator('.catalog-form button[type=submit]').click();
    await page.waitForURL(target => target.pathname === root);
    stage = 'read deleted image';
    assert.equal((await context.request.get(url)).status(), 404);
    assert.deepEqual(errors, []);
    fs.writeFileSync(process.env.PRODUCT_IMAGE_QA_RESULTS || path.join(__dirname, 'browser.json'),
      JSON.stringify({ browser: process.env.QA_CHROMIUM_CHANNEL || 'Edge', widths, preview: true, clientValidation: true,
        multipartUpload: true, reload: true, oversizedRejected: true, deletion: true }, null, 2) + '\n');
  } finally {
    await browser.close();
  }
}

verify().catch(() => {
  // Chi tiết yêu cầu có thể chứa token CSRF hoặc mật khẩu fixture.
  console.error('Product image browser QA failed at ' + stage);
  process.exitCode = 1;
});
