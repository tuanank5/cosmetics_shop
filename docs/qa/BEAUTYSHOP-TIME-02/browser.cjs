const assert = require('node:assert/strict');
const { chromium } = require(process.env.TIME02_PLAYWRIGHT);
(async () => {
  const browser = await chromium.launch({channel:'chrome'});
  try {
    for (const width of [1440,390]) {
      const ctx = await browser.newContext({baseURL:'http://127.0.0.1:58567',timezoneId:'America/Los_Angeles',viewport:{width,height:900}});
      const page = await ctx.newPage();
      await page.goto('/login');
      await page.locator('#username').fill('time-admin@example.invalid');
      await page.locator('#password').fill(process.env.TIME02_LOGIN);
      await Promise.all([page.waitForURL(url => url.pathname !== '/login'),page.locator('form[action="/login"] button[type=submit]').click()]);
      await page.goto('/admin/vouchers');
      const times = page.locator('tr').filter({hasText:'TIME02'}).locator('time');
      await times.first().waitFor();
      assert.deepEqual(await times.allTextContents(), ['03/12/2026 04:29:55','01/01/2027 03:15:00']);
      assert.equal(await times.first().getAttribute('datetime'),'2026-12-02T21:29:55Z');
      await times.first().scrollIntoViewIfNeeded();
      await page.screenshot({path:'docs/ui/screenshots/BEAUTYSHOP-TIME-02/voucher-'+width+'.png'});
      console.log('PASS width '+width+' browser America/Los_Angeles; UTC 21:29:55 displayed 04:29:55; year boundary verified');
      await ctx.close();
    }
  } finally { await browser.close(); }
})().catch(e => {console.error(e.name, e.message.split('\n')[0]);process.exitCode=1;});
