const { webkit, chromium } = require(process.env.BASE_PLAYWRIGHT);
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const [baseURL] = process.argv.slice(2);
const results = [], errors = [];
const record = name => results.push(name);
async function run(engine) {
  const browser = engine === 'chrome' ? await chromium.launch({channel:'chrome'}) : await webkit.launch();
  const shots = path.resolve(__dirname,'../../ui/screenshots/UI-05');
  fs.mkdirSync(shots,{recursive:true});
  async function login(role) {
    const ctx = await browser.newContext({baseURL,viewport:{width:1440,height:900}});
    const p = await ctx.newPage();
    p.setDefaultTimeout(6000);
    p.on('pageerror', e => errors.push(e.name));
    await p.goto('/login');
    await p.locator('[name=username]').fill(process.env['NOTIFY_'+role]);
    await p.locator('[name=password]').fill(process.env.NOTIFY_PASS);
    await Promise.all([p.waitForNavigation(),p.locator('form[action="/login"] button[type=submit]').click()]);
    return p;
  }
  try {
    const p = await login('CUSTOMER');
    for (const width of [1440,768,390,360]) {
      await p.setViewportSize({width,height:800});
      await p.goto('/account');
      assert.equal(await p.locator('.account-links a').count(),5);
      assert(await p.locator('#account-email').evaluate(el=>el.readOnly));
      assert(await p.evaluate(()=>document.documentElement.scrollWidth<=innerWidth));
      await p.goto('/orders');
      assert(await p.locator('.order-filter').evaluate(el=>getComputedStyle(el).backgroundColor==='rgb(25, 25, 29)'));
      await p.goto('/');
      if (width === 1440) {
        assert.equal(await p.evaluate(() => scrollY), 0);
        if (engine === 'chrome') await p.screenshot({path:path.join(shots,'home-top-1440.png')});
      }
      for (const y of [0,500,1500,500]) {
        await p.evaluate(y=>window.scrollTo({top:y,behavior:'instant'}),y);
        await p.waitForTimeout(100);
        assert.equal(await p.evaluate(() => Math.round(scrollY)), y);
        assert(await p.locator('.site-header').evaluate(el=>Math.abs(el.getBoundingClientRect().top)<2));
      }
      record('account/orders/header '+width);
      if (engine === 'chrome' && (width===1440 || width===390)) await p.screenshot({path:path.join(shots,'home-scroll-'+width+'.png')});
    }
    await p.goto('/orders');
    await p.locator('.order-filter input[type=checkbox]').first().check();
    await p.locator('.order-filter [name=q]').fill('QAEMPTY');
    await p.locator('[name=sort]').selectOption({index:1});
    await p.locator('[name=fromDate]').fill('2026-01-01');
    await p.locator('[name=toDate]').fill('2026-12-31');
    const invalid = await p.locator('.order-filter :invalid').evaluateAll(els=>els.map(el=>[el.name,el.value,el.validationMessage]));
    assert.deepEqual(invalid,[]);
    await p.locator('.order-filter button').click();
    await p.waitForURL(url => url.searchParams.get('q') === 'QAEMPTY', {timeout:6000});
    await p.locator('.order-filter a').click();
    await p.waitForURL(url => url.pathname === '/orders' && !url.searchParams.has('q'));
    await p.goto('/products');
    const summary=p.locator('.header-menu > summary');
    if(await summary.isVisible()) {
      const menu = p.locator('.header-menu');
      const wasOpen = await menu.evaluate(el => el.open);
      await summary.click();
      assert.equal(await menu.evaluate(el => el.open), !wasOpen);
      await summary.click();
      assert.equal(await menu.evaluate(el => el.open), wasOpen);
    }
    record('mobile menu and orders filter, sorting, dates and reset');
    if (engine === 'chrome') {
      await p.setViewportSize({width:1440,height:1080});
      await p.goto('/?home=opening');
      const chapters = p.locator('.home-carousel-pagination button');
      await chapters.nth(1).click();
      await p.waitForFunction(() => document.querySelector('[data-home-carousel]').dataset.activeSlide === '2');
      assert(await p.locator('.site-header').evaluate(el => Math.abs(el.getBoundingClientRect().top)<2));
      record('desktop carousel chapter change under sticky header');
      const session = await p.context().newCDPSession(p);
      await session.send('Emulation.setPageScaleFactor', {pageScaleFactor:1.5});
      await p.evaluate(() => window.scrollTo({top:500,behavior:'instant'}));
      assert(await p.evaluate(() => visualViewport.scale >= 1.49 &&
        Math.abs(document.querySelector('.site-header').getBoundingClientRect().top) < 2));
      await session.send('Emulation.setPageScaleFactor', {pageScaleFactor:1});
      await session.detach();
      record('visual viewport zoom 150% with sticky header');
    }
    await p.setViewportSize({width:1440,height:900});
    await p.goto('/products');
    const productName = (await p.locator('main a.store-card h3').first().innerText()).trim();
    await p.locator('#header-search').fill(productName);
    await p.locator('#header-search').press('Enter');
    await p.waitForURL(url => url.pathname === '/products' && url.searchParams.get('q') === productName);
    const product = p.locator('main a.store-card[href*="/products/"]').first();
    await product.click();
    await p.waitForURL(url => url.pathname.startsWith('/products/'));
    await p.locator('.site-header [data-cart-link]').click();
    await p.waitForURL(url => url.pathname === '/cart');
    await p.locator('.site-header a[href="/account/wishlist"]').click();
    await p.waitForURL(url => url.pathname === '/account/wishlist');
    record('desktop search to product detail, cart and wishlist');
    const a=await login('ADMIN');
    await a.goto('/admin/vouchers/new');
    for (const kind of ['sanPham','danhMuc','thuongHieu']) {
      const g=a.locator('[data-picker='+kind+']');
      await g.locator('input[type=search]').focus();
      await g.locator('.admin-picker-options').last().locator('button').first().click();
      assert(await g.locator('input[type=hidden]').inputValue());
      await g.locator('.admin-picker-options').first().locator('button').first().click();
      assert.equal(await g.locator('input[type=hidden]').inputValue(),'');
    }
    record('voucher select and remove across three dimensions');
    const products = a.locator('[data-picker=sanPham]');
    await products.locator('input[type=search]').focus();
    const available = products.locator('.admin-picker-options').last().locator('button:not(:disabled)');
    await available.first().click();
    await available.first().click();
    const ids = await products.locator('input[type=hidden]').inputValue();
    const code = 'QA'+Date.now();
    await a.locator('[name=maApDung]').fill(code);
    await a.locator('[name=loaiGiamGia]').selectOption('FIXED');
    await a.locator('[name=giaTriGiam]').fill('1000');
    await a.locator('[name=donToiThieu]').fill('0');
    await a.locator('[name=gioiHanSuDung]').fill('10');
    await a.locator('[name=batDauLuc]').fill('2026-01-01T00:00');
    await a.locator('[name=ketThucLuc]').fill('2027-01-01T00:00');
    await a.locator('main button[type=submit]').click();
    await a.waitForURL(url => url.pathname === '/admin/vouchers');
    await a.goto('/admin/vouchers?q='+code);
    await a.locator('main a[href*="/edit"]').first().click();
    await a.waitForFunction(()=>document.querySelector('[data-picker=sanPham] .admin-picker-options button')?.textContent?.includes(' #'));
    assert.deepEqual((await products.locator('input[type=hidden]').inputValue()).split(',').sort(),ids.split(',').sort());
    record('voucher creation and edit hydrate both selected products');
    await a.goto('/admin/notifications');
    await a.setViewportSize({width:390,height:844});
    await a.locator('[name=tieuDe]').fill('QA preview');
    await a.locator('[name=noiDung]').fill('QA');
    await a.locator('[name=kieuNguoiNhan]').selectOption('SELECTED');
    assert(await a.locator('[data-all-active-note]').isHidden());
    assert(await a.evaluate(()=>document.documentElement.scrollWidth<=innerWidth));
    for(const kind of ['khach','dich']) {
      if(kind==='dich') await a.locator('[name=destinationMode]').selectOption('product');
      const g=a.locator('[data-picker='+kind+']');
      await g.locator('input[type=search]').focus();
      await g.locator('.admin-picker-options').last().locator(kind==='khach'?'input[type=checkbox]':'button').first().click();
    }
    await a.locator('main button[type=submit]').click();
    await a.waitForURL(/notifications\/[a-f0-9-]{36}$/);
    assert(await a.locator('main').innerText().then(t=>t.includes('1 khách hàng')));
    assert(await a.locator('main a[href^="/products/"]').isVisible());
    record('notification preview one selected fixture and product');
    assert.equal(errors.length,0);
  } finally {
    fs.writeFileSync(path.join(__dirname,engine === 'chrome' ? 'chrome.json' : 'browser.json'),JSON.stringify({engine,results,errors},null,2));
    await browser.close();
  }
}
(async () => {
  await run('webkit');
  console.log('[NOTIFY WebKit] PASS');
  results.length = 0;
  await run('chrome');
})().catch(e=>{console.error(e.message);process.exitCode=1});
