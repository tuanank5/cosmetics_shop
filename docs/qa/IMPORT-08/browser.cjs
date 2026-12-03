const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { chromium } = require(process.env.IMPORT08_PLAYWRIGHT);

const baseURL = process.argv[2];
const root = '/admin/catalog/products/import';
const repo = path.resolve(__dirname, '../../..');
const runtime = process.env.QA_RUN_DIR ? path.join(process.env.QA_RUN_DIR,'import-profile') : path.join(repo, 'target/import08-browser/profile');
const screenshots = process.env.QA_SCREENSHOT_DIR || path.join(repo, 'docs/ui/screenshots/IMPORT-08');
const fixture = {
  name: 'catalog-qa.xlsx',
  mimeType: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
  buffer: Buffer.from(process.env.IMPORT08_QA_XLSX, 'base64'),
};
const widths = [1440, 390];
let stage = 'launch';

async function main() {
  fs.mkdirSync(runtime, { recursive: true });
  fs.mkdirSync(screenshots, { recursive: true });
  const context = await chromium.launchPersistentContext(runtime, {
    channel: process.env.QA_CHROMIUM_CHANNEL || 'msedge',
    headless: true,
    baseURL,
    downloadsPath: runtime,
    acceptDownloads: true,
    viewport: { width: widths[0], height: 900 },
    env: { ...process.env, TEMP: runtime, TMP: runtime },
  });
  try {
    await context.route('**/*', route => new URL(route.request().url()).origin === baseURL ? route.continue() : route.abort());
    const page = context.pages()[0];
    const pageErrors = [];
    page.on('pageerror', error => pageErrors.push(error.name));
    const submitPreview = async () => {
      await page.locator('#catalog-xlsx').setInputFiles(fixture);
      await page.getByRole('button', { name: 'Xem trước', exact: true }).click();
      await page.getByRole('heading', { name: 'Bản xem trước', exact: true }).waitFor();
    };
    const screenshot = async (section, width) => {
      await page.setViewportSize({ width, height: 900 });
      assert.ok(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth));
      if (section === 'preview') await page.locator('[data-import-preview]').evaluate(el => el.scrollIntoView({ block: 'start' }));
      assert.ok(await page.locator('.catalog-import-table').evaluate(table => {
        const rows = [...table.querySelectorAll('tbody tr')];
        return rows.every(row => {
          const bottom = row.getBoundingClientRect().bottom;
          return [...row.children].every(cell => cell.getBoundingClientRect().bottom <= bottom + 1);
        });
      }));
      if(process.env.QA_SCREENSHOTS !== 'false')await page.screenshot({ path: path.join(screenshots, section + '-' + width + '.png') });
    };

    stage = 'login and catalog navigation';
    await page.goto('/login');
    await page.locator('[name=username]').fill(process.env.IMPORT08_QA_USER);
    await page.locator('[name=password]').fill(process.env.IMPORT08_QA_PASS);
    await page.locator('form[action="/login"] button[type=submit]').click();
    await page.goto('/admin/catalog/products');
    await page.getByRole('link', { name: 'Nhập Excel', exact: true }).click();
    assert.equal(new URL(page.url()).pathname, root);

    stage = 'XLSX template download';
    const download = page.waitForEvent('download');
    await page.getByRole('link', { name: 'Tải mẫu XLSX' }).click();
    assert.equal((await download).suggestedFilename(), 'mau-nhap-san-pham.xlsx');

    stage = 'multipart upload and preview';
    await submitPreview();
    assert.match(await page.locator('[data-import-preview]').innerText(), /Đọc được 1 sản phẩm và 2 biến thể/);
    assert.equal(await page.locator('.catalog-import-table tbody tr').count(), 3);
    assert.match(await page.locator('.catalog-import-table').innerText(), /Chưa có/);
    for (const width of widths) await screenshot('preview', width);
    assert.ok(await page.locator('.catalog-import-table').evaluate(el => el.scrollWidth <= el.clientWidth));

    stage = 'confirm and read result';
    await page.getByRole('button', { name: 'Xác nhận nhập toàn bộ' }).click();
    await page.waitForURL(url => url.pathname.startsWith(root + '/results/'));
    assert.match(await page.locator('main h1').innerText(), /Kết quả nhập Excel/);
    assert.match(await page.locator('main').innerText(), /Đã tạo 1 sản phẩm và 2 biến thể/);
    assert.match(await page.locator('.catalog-import-table').innerText(), /SP[0-9]{8}-[0-9]+-BT002/);
    const resultUrl = new URL(page.url()).pathname;
    for (const width of widths) await screenshot('result', width);
    const csv = await context.request.get(resultUrl + '/report');
    assert.equal(csv.status(), 200);
    assert.match(csv.headers()['content-type'], /^text\/csv/);
    assert.match(await csv.text(), /Mã trong tệp/);

    stage = 'retry returns the existing receipt';
    await page.getByRole('link', { name: 'Nhập tệp khác' }).click();
    await submitPreview();
    assert.match(await page.locator('[data-import-preview]').innerText(), /Tệp này đã được nhập/);
    assert.equal(await page.getByRole('button', { name: 'Xác nhận nhập toàn bộ' }).count(), 0);
    assert.equal(await page.getByRole('link', { name: 'Xem biên nhận' }).getAttribute('href'), resultUrl);
    assert.deepEqual(pageErrors, []);

    const evidence = {
      status: 'PASS',
      browser: 'Edge',
      widths,
      checks: ['Catalog entry point', 'XLSX template download', 'Multipart preview of 1 product/2 variants',
        'Whole-batch confirm', 'System SKU codes', 'CSV export', 'Duplicate upload returns original receipt'],
    };
    fs.writeFileSync(process.env.QA_EVIDENCE_DIR ? path.join(process.env.QA_EVIDENCE_DIR,'import-browser.json') : path.join(__dirname,'browser.json'), JSON.stringify(evidence, null, 2) + '\n');
  } finally {
    await context.close();
  }
}

main().catch(error => {
  // Browser errors can contain request data such as fixture credentials or CSRF tokens.
  console.error('IMPORT-08 browser QA failed at ' + stage + ' (' + error.name + ')');
  process.exitCode = 1;
});
