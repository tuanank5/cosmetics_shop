const assert = require('node:assert/strict');
const { writeFile } = require('node:fs/promises');
const path = require('node:path');
const { webkit } = require(process.env.BASE_PLAYWRIGHT || 'playwright-core');

async function main() {
  const baseURL = process.argv[2];
  assert.equal(new URL(baseURL).hostname, '127.0.0.1');
  const browser = await webkit.launch();
  const checks = [];
  try {
    const context = await browser.newContext({ baseURL });
    const page = await context.newPage();
    await page.goto('/products');
    await page.locator('a[href*="/products/fixture-a"]').first().click();
    const [cartWrite] = await Promise.all([
      page.waitForResponse(response => new URL(response.url()).pathname === '/cart/items' && response.request().method() === 'POST'),
      page.locator('form[action="/cart/items"] button').click()
    ]);
    assert.ok([302,303].includes(cartWrite.status()), 'Unexpected cart POST status ' + cartWrite.status());
    await page.waitForURL(url => url.pathname === '/cart');
    assert.equal(await page.locator('input[name=quantity]').first().inputValue(), '1');
    await page.goto('/checkout');
    await page.waitForURL('**/login');
    await page.locator('#username').fill('buyer@example.invalid');
    await page.locator('#password').fill(process.env.CART01_FIXTURE_PASS);
    await page.locator('form[action="/login"] button[type=submit]').click();
    await page.waitForURL(url => url.pathname === '/checkout');
    assert.equal(await page.locator('#checkout-order [name=addressId]').inputValue(), '1');
    assert.ok(await page.locator('[data-checkout-total]').isVisible());
    assert.ok(await page.locator('[data-place-order]').isEnabled());
    await context.close();
    checks.push('catalog → PDP → guest cart → login → customer checkout quote');

    for (const [width,height] of [[390,850],[768,900],[1366,950],[1920,1080]]) {
      for (const javaScriptEnabled of [true,false]) {
        const chat = await browser.newContext({ baseURL, viewport: { width, height }, javaScriptEnabled });
        const tab = await chat.newPage();
        const allowed = 'Đổi trả trong bao lâu?';
        const marker = javaScriptEnabled ? 'base@example.invalid' : '000 000 0000';
        for (const rejected of [false,true]) {
          await tab.goto('/chat');
          await tab.locator('#cauHoi').fill(rejected ? allowed + ' ' + marker : allowed);
          await tab.locator('#chat-composer button[type=submit]').click();
          const answer = await tab.locator('[data-chat-answer]').innerText();
          assert.ok(answer.includes(rejected ? 'Vui lòng bỏ dữ liệu cá nhân' : '7 ngày'));
          assert.equal(await tab.locator('#cauHoi').inputValue(), rejected ? '' : allowed);
          if (rejected) assert.ok(!(await tab.content()).includes(marker));
        }
        checks.push({ width, javaScriptEnabled, faq: 'PASS', rejectedHtml: 'PASS' });
        await chat.close();
      }
    }
    const evidence = { engine: 'WebKit', version: browser.version(), profile: 'dev',
      jarSha256: process.env.BASE_JAR_HASH, checks };
    await writeFile(path.join(process.env.BASE_QA, 'browser.json'), JSON.stringify(evidence, null, 2) + '\n');
  } finally {
    await browser.close();
  }
}
main().catch(error => { console.error(error.message); process.exitCode = 1; });
