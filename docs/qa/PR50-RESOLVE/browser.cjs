const assert = require('node:assert/strict');
const { chromium: webkit } = require(process.env.BASE_PLAYWRIGHT);
const [baseURL, order] = process.argv.slice(2);
assert.equal(new URL(baseURL).hostname, '127.0.0.1');
let step = 'launch';

(async () => {
  const browser = await webkit.launch({channel:'chrome'});
  try {
    async function login(user, viewport, javaScriptEnabled) {
      const context = await browser.newContext({baseURL, viewport, javaScriptEnabled});
      await context.route('**/*', route => new URL(route.request().url()).origin === baseURL
        ? route.continue() : route.abort());
      const page = await context.newPage();
      page.setDefaultTimeout(10000);
      await page.goto('/login');
      await page.locator('#username').fill(user);
      await page.locator('#password').fill(process.env.RETURN_PASS);
      await Promise.all([page.waitForNavigation(), page.locator('form[action="/login"] button[type="submit"]').click()]);
      return page;
    }
    const admin = await login(process.env.RETURN_ADMIN, {width: 1440, height: 800}, true);
    const customer = await login(process.env.RETURN_CUSTOMER, {width: 390, height: 844}, true);
    const errors = [];
    for (const page of [admin, customer]) page.on('pageerror', e => errors.push(e.name));
    step = 'checkout';
    await customer.goto('/cart');
    await customer.evaluate(async sku => {
      const token = document.querySelector('input[name="_csrf"]').value;
      const body = new URLSearchParams({variant:sku,quantity:'1',_csrf:token});
      await fetch('/cart/items',{method:'POST',body});
    }, process.env.PR50_SKU);
    for(const width of [1440,390]) {
      await customer.setViewportSize({width,height:900});
      await customer.goto('/checkout');
      assert.equal(await customer.locator('[name=ship]').count(),0);
      await customer.locator('details').filter({hasText:'Xem điều kiện'}).locator('summary').click();
      await customer.locator('[data-select-voucher]').first().click();
      await customer.waitForFunction(() => document.querySelector('[data-quote-region]')?.dataset.quoteValid === 'true' && document.querySelector('#voucher').value.length > 0);
      step = 'voucher UTC text';
      assert.ok((await customer.locator('[data-voucher-options]').textContent()).includes('01/01/2031 04:29:55'));
      assert.equal(await customer.locator('[name=voucherMode]').first().inputValue(),'MANUAL');
      await customer.screenshot({path:'docs/ui/screenshots/PR50-RESOLVE/checkout-'+width+'.png'});
      assert.ok(await customer.evaluate(() => document.documentElement.scrollWidth <= innerWidth+1));
    }
    step = 'customer request';
    const opened = await customer.goto('/orders/' + order + '/returns/new');
    assert.equal(opened.status(), 200);
    const quantity = customer.locator('input[name^="soLuong"]');
    step = 'customer quantity ' + new URL(customer.url()).pathname + ' fields=' + await quantity.count()
      + ' visible=' + await quantity.first().isVisible();
    await quantity.fill('3');
    step = 'customer reason';
    await customer.locator('[name=lyDo]').fill('Kiểm tra hai đợt nhận hàng');
    step = 'customer submit';
    await Promise.all([customer.waitForNavigation(), customer.locator('form.catalog-form button[type=submit]').click()]);
    const path = new URL(customer.url()).pathname;
    assert.match(path, /^\/account\/returns\/\d+$/);
    const id = path.split('/').pop();
    const submit = async (action, button) => {
      step = action;
      const form = admin.locator('form[action$="/' + action + '"]');
      await Promise.all([admin.waitForNavigation(), form.locator(button || 'button').click()]);
      assert.ok((await admin.locator('main').innerText()).includes('Đã ghi nhận thao tác'));
    };
    await admin.goto('/admin/returns/' + id);
    await submit('status','button[value="APPROVED"]');
    for (const state of ['CONTACTED','RECEIVED','EXCHANGED','COMPLETED']) {
      const form=admin.locator('form[action$="/exchange"]');
      await form.locator('[name=ghiChu]').fill('Xác nhận xử lý thực tế fixture');
      await submit('exchange','button[value="'+state+'"]');
    }
    await customer.reload();
    for(const [page,width] of [[customer,390],[admin,1440]]) {
      await page.setViewportSize({width,height:900});
      assert.equal(await page.locator('#return-items').count(),1);
      assert.ok(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth+1));
      await page.screenshot({path:'docs/ui/screenshots/PR50-RESOLVE/return-'+width+'.png'});
    }
    assert.deepEqual(errors,[]);
    assert.ok((await customer.locator('main').innerText()).includes('Đã hoàn tất'));
    console.log('[RETURN WebKit] PASS');
  } finally { await browser.close(); }
})().catch(error => {
  console.error('Browser failed at ' + step + ' (' + error.name + ') ' + error.message.split('\n')[0]);
  process.exitCode = 1;
});
