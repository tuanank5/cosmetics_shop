const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { chromium } = require(path.resolve('target/fi02-browser/node_modules/playwright-core'));

async function check() {
  const browser = await chromium.launch({ channel: 'chrome' });
  const results = [];
  try {
    for (const width of [1440, 768, 390]) {
      const context = await browser.newContext({ viewport: { width, height: 900 } });
      const page = await context.newPage();
      const errors = [];
      const maps = [];
      page.on('pageerror', error => errors.push(error.message));
      page.on('request', request => {
        if (request.url().startsWith('https://www.google.com/maps')) maps.push(request.url());
      });
      for (const route of ['/products', '/cart', '/login']) {
        const response = await page.goto('http://127.0.0.1:58565' + route);
        assert.equal(response.status(), 200);
        const overflow = await page.evaluate(() => document.documentElement.scrollWidth - innerWidth);
        assert.ok(overflow <= 1, route + ' overflow ' + overflow);
      }
      assert.equal(maps.length, 0);
      await page.goto('http://127.0.0.1:58565/products');
      await page.locator('.footer-map-load').click();
      await page.locator('.footer-map-frame').waitFor();
      assert.equal((await context.cookies()).some(c => c.name === 'beautyshop_analytics'), false);
      await page.goto('http://127.0.0.1:58565/analytics/privacy');
      for (const choice of ['on', 'off']) {
        await Promise.all([
          page.waitForNavigation(),
          page.locator('form.analytics-choices button[value="' + choice + '"]').first().click()
        ]);
        const cookie = (await context.cookies()).find(c => c.name === 'beautyshop_analytics');
        assert.ok(cookie?.httpOnly);
        if (choice === 'off') assert.equal(cookie.value, 'off');
        else assert.match(cookie.value, /^[a-f0-9-]{36}$/);
      }
      assert.deepEqual(errors, []);
      results.push({width, routes: ['/products','/cart','/login'], mapClick: true, consentAndWithdrawal: true});
      await context.close();
    }
    const report = process.argv[2] === 'analytics' ? 'browser-pr-47.json' : 'browser-final.json';
    fs.writeFileSync(path.join(__dirname, report), JSON.stringify(results, null, 2));
  } finally { await browser.close(); }
}
check().catch(error => { console.error(error); process.exitCode = 1; });
