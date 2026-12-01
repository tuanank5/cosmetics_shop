const assert = require('node:assert/strict');
const { webkit } = require(process.env.BASE_PLAYWRIGHT);
const [baseURL, customer] = process.argv.slice(2);
assert.equal(new URL(baseURL).hostname, '127.0.0.1');
let step = 'launch';
(async () => {
  const browser = await webkit.launch();
  try {
    async function login(user, width, javaScriptEnabled) {
      const context = await browser.newContext({ baseURL, viewport: { width, height: 840 }, javaScriptEnabled });
      await context.route('**/*', route => new URL(route.request().url()).origin === baseURL ? route.continue() : route.abort());
      const page = await context.newPage();
      page.setDefaultTimeout(10000);
      await page.goto('/login');
      await page.locator('#username').fill(user);
      await page.locator('#password').fill(process.env.NOTIFY_PASS);
      await Promise.all([page.waitForNavigation(), page.locator('form[action="/login"] button[type="submit"]').click()]);
      return page;
    }
    step = 'compose';
    const admin = await login(process.env.NOTIFY_ADMIN, 1280, true);
    const chu = await login(process.env.NOTIFY_CUSTOMER, 390, false);
    step = 'open composer';
    await admin.goto('/admin/notifications');
    step = 'enter title';
    await admin.getByLabel('Tiêu đề').fill('Thông báo fixture WebKit');
    step = 'enter content or audience';
    await admin.getByLabel('Nội dung', { exact: true }).fill('Nội dung thử nghiệm.');
    await admin.locator('select[name=destinationMode]').selectOption('catalog');
    await admin.getByLabel('Nhóm người nhận').selectOption('SELECTED');
    const picker = admin.locator('[data-picker=khach]');
    step = 'open recipient picker';
    await picker.locator('summary').click();
    step = 'search recipient';
    await picker.getByRole('combobox').fill(process.env.NOTIFY_CUSTOMER);
    step = 'select recipient';
    await picker.locator(`[role=option][data-value="${customer}"]`).click();
    await picker.getByRole('button', { name: 'Xong', exact: true }).click();
    step = 'submit composer';
    assert.equal(await picker.locator('input[name=danhSachMa]').inputValue(), customer);
    const invalid = await admin.locator('main form :invalid').evaluateAll(nodes => nodes.map(node => node.name || node.type));
    if (invalid.length) throw Error('Invalid fields ' + invalid.join(','));
    await Promise.all([admin.waitForNavigation(), admin.getByRole('button', { name: 'Xem trước thông báo' }).click()]);
    step = 'preview recipient count';
    assert.equal(await admin.getByText('1 khách hàng', { exact: true }).count(), 1);
    step = 'send PRG';
    await Promise.all([admin.waitForNavigation(), admin.getByRole('button', { name: 'Xác nhận gửi' }).click()]);
    assert.equal(await admin.getByRole('heading', { name: 'Thông báo đã gửi' }).count(), 1);
    step = 'mobile inbox and two tabs';
    await chu.goto('/account/notifications');
    assert.equal((await chu.locator('#notify-unread').innerText()).trim(), '1');
    await chu.getByRole('link', { name: 'Thông báo fixture WebKit' }).click();
    const second = await chu.context().newPage();
    await second.goto(chu.url());
    await Promise.all([chu.waitForNavigation(), chu.getByRole('button', { name: 'Đánh dấu đã đọc' }).click()]);
    await Promise.all([second.waitForNavigation(), second.getByRole('button', { name: 'Đánh dấu đã đọc' }).click()]);
    assert.equal(await second.getByText('Đã đọc', { exact: true }).count(), 1);
    assert.equal(await second.locator('#notify-unread').count(), 0);
    await second.getByRole('link', { name: 'Xem sản phẩm' }).click();
    assert.equal(new URL(second.url()).pathname, '/products');
    console.log('[NOTIFY WebKit] PASS compose, preview, send, mobile no-JS, two-tab read and internal destination');
  } finally {
    await browser.close();
  }
})().catch(error => {
  console.error('[NOTIFY WebKit] FAIL ' + step + ' (' + error.name + ')' + (error.message.startsWith('Invalid fields ') ? error.message : ''));
  process.exitCode = 1;
});
