const {chromium} = require(process.env.BASE_PLAYWRIGHT);
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
(async () => {
  const browser=await chromium.launch({channel:'chrome'});
  const results=[];
  const errors=[];
  async function login(role) {
    const ctx=await browser.newContext({baseURL:process.argv[2]});
    const page=await ctx.newPage();
    page.setDefaultTimeout(5000);
    page.on('pageerror',e=>errors.push(e.name));
    await page.goto('/login');
    await page.locator('[name=username]').fill(process.env['NOTIFY_'+role]);
    await page.locator('[name=password]').fill(process.env.NOTIFY_PASS);
    await Promise.all([page.waitForNavigation(),page.locator('form[action="/login"] button[type=submit]').click()]);
    return page;
  }
  try {
    const admin=await login('ADMIN'), customer=await login('CUSTOMER');
    for (const width of [1440,768,390]) {
      for (const [page,paths] of [[admin,['/admin/vouchers/new','/admin/users','/admin/notifications','/admin/backups']],
                                 [customer,['/account/notifications','/account/notification-preferences']]]) {
        await page.setViewportSize({width,height:900});
        for (const url of paths) {
          const res=await page.goto(url);
          assert.equal(res.status(),200,url);
          assert(await page.locator('main h1').isVisible());
          assert(await page.evaluate(()=>document.documentElement.scrollWidth<=innerWidth),url+' overflow');
          if (url==='/admin/backups' && width!==768) {
            const shots=path.resolve(__dirname,'../../ui/screenshots/ADMIN-PLUS');
            fs.mkdirSync(shots,{recursive:true});
            await page.screenshot({path:path.join(shots,'backup-'+width+'.png')});
          }
          if (url.endsWith('/new')) {
            const group=page.locator('[data-picker=nguoiDung]');
            await page.locator('[name=nhomKhach]').selectOption('SELECTED');
            await group.locator('summary').click();
            await group.locator('input[type=search]').press('ArrowDown');
            const first=group.getByRole('option').first();
            await first.focus(); await first.press('Enter');
            assert(await group.locator('input[type=hidden]').inputValue());
            await first.press('Escape');
            assert.equal(await group.locator('details').evaluate(el=>el.open),false);
          }
        }
      }
      results.push(width);
    }
    await admin.goto('/admin/vouchers/new');
    const group=admin.locator('[data-picker=sanPham]');
    await group.locator('summary').click();
    const rows=group.getByRole('option');
    await rows.first().click();
    await rows.nth(1).click();
    await rows.first().click();
    const selected=await group.locator('input[type=hidden]').inputValue();
    assert.ok(selected);
    await group.getByRole('button',{name:'Xong',exact:true}).click();
    const code='PLUS'+Date.now();
    for(const [field,value] of Object.entries({maApDung:code,giaTriGiam:'1000',donToiThieu:'0',gioiHanSuDung:'4',batDauLuc:'2026-01-01T00:00',ketThucLuc:'2099-01-01T00:00'}))
      await admin.locator('[name='+field+']').fill(value);
    await admin.locator('[name=loaiGiamGia]').selectOption('FIXED');
    await admin.locator('main button[type=submit]').click();
    await admin.waitForURL(url=>url.pathname==='/admin/vouchers');
    await admin.goto('/admin/vouchers?q='+code);
    await admin.locator('main a[href*="/edit"]').first().click();
    assert.equal(await group.locator('input[type=hidden]').inputValue(),selected);
    await group.locator('summary').click();
    await group.getByRole('button',{name:'Xóa tất cả'}).click();
    assert.equal(await group.locator('input[type=hidden]').inputValue(),'');
    assert.deepEqual(errors,[]);
    fs.writeFileSync(path.join(__dirname,'browser.json'),JSON.stringify({engine:'Chrome',widths:results,pages:6,errors},null,2));
    console.log('[NOTIFY WebKit] PASS'); // Marker expected by the shared fixture launcher.
  } finally {await browser.close();}
})().catch(error=>{console.error(error.message);process.exitCode=1;});
