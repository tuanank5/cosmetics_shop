const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { webkit } = require(process.env.BASE_PLAYWRIGHT);
const [baseURL, order, unpaid, preview] = process.argv.slice(2);
assert.equal(new URL(baseURL).hostname, '127.0.0.1');

let step = 'launch';
(async () => {
  const browser = await webkit.launch();
  try {
    async function login(user, viewport, javaScriptEnabled) {
      const context = await browser.newContext({ baseURL, viewport, javaScriptEnabled });
      await context.route('**/*', route => new URL(route.request().url()).origin === baseURL
        ? route.continue() : route.abort());
      const page = await context.newPage();
      page.setDefaultTimeout(10000);
      await page.goto('/login');
      await page.locator('#username').fill(user);
      await page.locator('#password').fill(process.env.REFUND_PASS);
      await Promise.all([page.waitForNavigation(), page.locator('form[action="/login"] button[type="submit"]').click()]);
      return page;
    }

    step = 'admin login';
    const admin = await login(process.env.REFUND_ADMIN, { width: 1280, height: 800 }, true);
    step = 'cod unpaid';
    const unpaidPath = '/admin/orders/' + unpaid + '/refunds';
    assert.equal((await admin.goto(unpaidPath)).status(), 200);
    assert.equal(await admin.getByRole('button', { name: 'Ghi nhận yêu cầu hoàn' }).count(), 0);
    step = 'open from order detail';
    const adminPath = '/admin/orders/' + order + '/refunds';
    await admin.goto('/admin/orders/' + order);
    await admin.getByRole('link', { name: 'Yêu cầu hoàn tiền' }).click();
    assert.equal(new URL(admin.url()).pathname, adminPath);
    step = 'csrf denied and submit';
    const form = admin.locator('form[action$="/refunds"]');
    assert.equal(await form.locator('[name=_csrf]').count(), 1);
    const blocked = await admin.request.post(adminPath, { form: {
      maLan: await form.locator('[name=maLan]').inputValue(),
      khoa: await form.locator('[name=khoa]').inputValue()
    } });
    assert.equal(blocked.status(), 403);
    await Promise.all([admin.waitForNavigation(), form.getByRole('button').click()]);
    assert.equal(new URL(admin.url()).pathname, adminPath);
    assert.equal(await admin.getByText('Đang chờ xử lý và đối soát', { exact: true }).count(), 1);
    assert.equal(await admin.locator('form[action$="/refunds"]').count(), 0);
    step = 'mobile customer no JavaScript';
    const customer = await login(process.env.REFUND_CUSTOMER, { width: 390, height: 844 }, false);
    await customer.goto('/orders/' + order);
    await customer.getByRole('link', { name: 'Yêu cầu hoàn tiền' }).click();
    assert.equal(await customer.getByText('Đang chờ xử lý và đối soát', { exact: true }).count(), 1);
    assert.equal(await customer.locator('form[action$="/refunds"]').count(), 0);
    step = 'other customer';
    const other = await login(process.env.REFUND_OTHER, { width: 390, height: 844 }, false);
    assert.equal((await other.goto('/orders/' + order + '/refunds')).status(), 404);
    step = 'eligible return and verify with the same admin';
    const previewPath = '/admin/orders/' + preview + '/refunds';
    assert.equal((await admin.goto(previewPath)).status(), 200);
    assert.equal(await admin.locator('form[action$="/refunds"]').count(), 0);
    const returns = admin.getByRole('region', { name: 'Điều kiện hoàn hàng trả' });
    assert.match(await returns.innerText(), /Đối chiếu 2\/2/);
    assert.match(await returns.innerText(), /115[.,]000/);
    assert.match(await returns.innerText(), /15[.,]000/);
    const cod = admin.locator('form[action$="/verify-cod"]');
    assert.equal(await cod.locator('[name=_csrf]').count(), 1);
    await Promise.all([admin.waitForNavigation(), cod.getByRole('button').click()]);
    assert.equal(new URL(admin.url()).pathname, previewPath);
    assert.equal(await cod.count(), 0);
    const result = admin.getByRole('region', { name: 'Trạng thái yêu cầu' });
    assert.match(await result.innerText(), /Đã hoàn tiền/);
    step = 'order ledger';
    await admin.goto('/admin/orders/' + preview);
    const ledger = admin.getByRole('region', { name: 'Sổ hoàn tiền' });
    assert.match(await ledger.innerText(), /QA-WEB-/);
    assert.match(await ledger.innerText(), /115[.,]000/);
    await customer.goto('/orders/' + preview + '/refunds');
    assert.doesNotMatch(await customer.locator('main').innerText(), /QA-WEB-/);
    step = 'cash dashboard';
    await admin.goto('/admin/dashboard');
    const summary = admin.getByRole('region', {name:'Dòng tiền theo kỳ và tháng'});
    const shots = process.env.QA_SCREENSHOT_DIR || path.resolve(__dirname, '../../ui/screenshots/02-REFUND');
    fs.mkdirSync(shots, {recursive:true});
    for (const width of [320,768,1920]) {
      await admin.setViewportSize({width,height:900});
      assert.match(await summary.innerText(), /Thực thu ròng/);
      const bounds=await summary.boundingBox();
      assert.ok(bounds.width <= width, 'table exceeds viewport');
      if(process.env.QA_SCREENSHOTS !== 'false')await summary.screenshot({path:path.join(shots,'dong-tien-'+width+'.png')});
    }
    console.log('[REFUND WebKit] PASS Admin SSR/PRG, CSRF, COD unpaid, ownership, full RETURN and same-Admin fixture verification');
  } finally {
    await browser.close();
  }
})().catch(() => {
  console.error('[REFUND WebKit] FAIL ' + step);
  process.exitCode = 1;
});
