// Chạy trên ứng dụng loopback và tài khoản Admin QA riêng.
const assert = require('node:assert/strict');
const {chromium} = require(process.env.QA_PLAYWRIGHT || 'playwright-core');
const fs = require('node:fs');
const path = require('node:path');
(async () => {
  const browser = await chromium.launch({executablePath: process.env.QA_BROWSER, headless: true});
  try {
    const context = await browser.newContext({baseURL: process.env.QA_URL});
    const page = await context.newPage();
    await page.goto('/login');
    await page.locator('[name=username]').fill(process.env.QA_EMAIL);
    await page.locator('[name=password]').fill(process.env.QA_PASSWORD);
    await Promise.all([page.waitForNavigation(), page.locator('form.login-card button[type=submit]').click()]);
    const folder = path.resolve(__dirname,'../../ui/screenshots/VOUCHER-SCOPE-01');
    fs.mkdirSync(folder,{recursive:true});
    if (process.env.QA_BASELINE === 'true') {
      await page.setViewportSize({width:1440,height:900});
      await page.goto('/admin/vouchers/new');
      const group = page.locator('[data-picker=sanPham]');
      await group.scrollIntoViewIfNeeded();
      assert.equal(await page.locator('[data-scope-preview]').count(), 0);
      await page.screenshot({path:path.join(folder,'before.png')});
      return;
    }
    page.on('pageerror', error => console.error(error.name, error.message));
    page.on('response', response => { if (response.url().endsWith('/scope-preview')) console.log('HTTP preview', response.status()); });
    const status = page.locator('[data-scope-preview] [role=status]');
    for (const [name,width,route] of [['create',1440,'new'],['tablet',768,'new'],['edit',390,process.env.QA_VOUCHER+'/edit']]) {
      await page.setViewportSize({width,height:900});
      await page.goto('/admin/vouchers/'+route);
      assert.equal(new URL(page.url()).pathname, '/admin/vouchers/'+route);
      await status.filter({hasText:'biến thể'}).waitFor();
      assert.equal(await page.locator('[data-products-list] li').count() <= 20,true);
      const picker = page.locator('[data-picker=thuongHieu]');
      await picker.locator('summary').click();
      await picker.getByRole('option').first().click();
      await picker.getByRole('button',{name:'Xong',exact:true}).click();
      await status.filter({hasText:'biến thể'}).waitFor();
      assert.ok(await picker.locator('input[type=hidden]').inputValue());
      const panel = page.locator('[data-scope-preview]');
      assert.ok(await panel.evaluate(el=>el.scrollWidth<=el.clientWidth+1));
      await panel.screenshot({path:path.join(folder,name+'.png')});
    }
    await page.route('**/scope-preview',route=>route.abort());
    await page.locator('[name=gioiHanSuDung]').fill('37');
    const group=page.locator('[data-picker=danhMuc]');
    await group.locator('summary').click();
    await group.getByRole('option').first().click();
    await status.filter({hasText:'Chưa tải được'}).waitFor();
    assert.equal(await page.locator('[name=gioiHanSuDung]').inputValue(),'37');
    assert.ok(await group.locator('input[type=hidden]').inputValue());
    const noJs=await browser.newContext({javaScriptEnabled:false,baseURL:process.env.QA_URL,storageState:await context.storageState()});
    const edit=await noJs.newPage();
    await edit.goto('/admin/vouchers/'+process.env.QA_VOUCHER+'/edit');
    assert.ok(await edit.locator('form.catalog-form').isVisible());
    assert.ok(await edit.locator('noscript').last().textContent());
    await edit.locator('[name=gioiHanSuDung]').fill('41');
    const originalScope = await edit.locator('[name=thuongHieu]').inputValue();
    await edit.locator('[name=giaTriGiam]').fill('101');
    await edit.locator('[name=loaiGiamGia]').selectOption('PERCENT');
    await edit.locator('form.catalog-form button[type=submit]').click();
    await edit.getByText('Phần trăm giảm phải từ 1 đến 100.').waitFor();
    assert.equal(await edit.locator('[name=gioiHanSuDung]').inputValue(), '41');
    assert.equal(await edit.locator('[name=thuongHieu]').inputValue(), originalScope);
    console.log('PASS create/edit, desktop/tablet/mobile, picker, bounded list, request failure, form without JavaScript');
  } finally { await browser.close(); }
})().catch(error=>{console.error(error.message);process.exitCode=1;});
