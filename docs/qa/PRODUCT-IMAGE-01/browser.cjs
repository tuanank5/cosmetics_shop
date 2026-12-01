const { chromium } = require(process.env.PRODUCT_IMAGE_PLAYWRIGHT);
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');

const [baseURL, slug, category, brand] = process.argv.slice(2);
const root = '/admin/catalog/products';
const widths = [375, 768, 1440];
const png = Buffer.from('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jfN4AAAAASUVORK5CYII=', 'base64');
const fixture = { name: 'fixture.png', mimeType: 'image/png', buffer: png };
let stage = 'launch';

async function verify() {
  const browser = await chromium.launch({ channel: 'msedge' });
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
    const upload = page.locator('#hinhAnh');
    const preview = page.locator('[data-sku-preview]');
    await upload.setInputFiles({ ...fixture, buffer: Buffer.alloc(2 * 1024 * 1024 + 1) });
    assert.match(await page.locator('[data-upload-feedback]').innerText(), /2 MB/);
    await upload.setInputFiles({ ...fixture, buffer: Buffer.from('invalid image fixture') });
    await page.locator('[data-upload-feedback]').filter({hasText: 'không phải ảnh hợp lệ'}).waitFor();
    await upload.setInputFiles(fixture);
    await page.waitForFunction(() => {
      const image = document.querySelector('[data-sku-preview]');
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
    stage = 'reload';
    await page.reload();
    await page.goto(root + '?q=' + slug);
    await page.locator('main a[href*="/edit"]').first().click();
    const image = page.locator('.catalog-form .admin-thumbnail img');
    await image.waitFor();
    const url = await image.getAttribute('src');
    assert.match(url, /^\/uploads\/sku\/[a-f0-9-]+\.png$/);
    assert.equal((await context.request.get(url)).status(), 200);
    stage = 'size limit';
    const token = await page.locator('.catalog-form input[name="_csrf"]').inputValue();
    const oversized = await context.request.post(root + '/new', {
      headers: { 'X-CSRF-TOKEN': token },
      multipart: { hinhAnh: { name: 'fixture.png', mimeType: 'image/png', buffer: Buffer.alloc(2 * 1024 * 1024 + 1) } }
    });
    assert.equal(oversized.status(), 413);
    stage = 'check deletion';
    await page.locator('input[name="xoaHinhAnh"]').check();
    stage = 'save deletion';
    await page.locator('.catalog-form button[type=submit]').click();
    await page.waitForURL(target => target.pathname === root);
    stage = 'read deleted image';
    assert.equal((await context.request.get(url)).status(), 404);
    assert.deepEqual(errors, []);
    fs.writeFileSync(path.join(__dirname, 'browser.json'),
      JSON.stringify({ browser: 'Edge', widths, preview: true, clientValidation: true,
        multipartUpload: true, reload: true, oversizedStatus: 413, deletion: true }, null, 2) + '\n');
  } finally {
    await browser.close();
  }
}

verify().catch(() => {
  // Chi tiết yêu cầu có thể chứa token CSRF hoặc mật khẩu fixture.
  console.error('Product image browser QA failed at ' + stage);
  process.exitCode = 1;
});
