const assert = require('node:assert/strict');
const path = require('node:path');
const {chromium} = require(process.env.CHAT01_PLAYWRIGHT);

async function session(browser, user, width) {
  const context = await browser.newContext({baseURL: 'http://127.0.0.1:58564', viewport: {width, height: 900}});
  const page = await context.newPage();
  await page.goto('/login');
  await page.locator('#username').fill(user);
  await page.locator('#password').fill(process.env.CHAT_QA_PASSWORD);
  await Promise.all([page.waitForURL(url => url.pathname !== '/login'), page.locator('form[action="/login"] button[type=submit]').click()]);
  return page;
}
async function send(page, text) {
  await page.locator('#live-text').fill(text);
  await page.getByRole('button',{name:'Gửi tin', exact:true}).click();
}
(async () => {
  const browser = await chromium.launch({channel:'chrome'});
  try {
    const buyer = await session(browser, 'buyer@example.invalid', 390);
    const staff = await session(browser, 'staff@example.invalid', 1440);
    await buyer.goto('/account/live-support');
    await buyer.getByRole('button',{name:'Bắt đầu chat với Admin'}).click();
    await buyer.getByText('Đã kết nối trực tiếp').waitFor();
    const room = await buyer.locator('[data-live-room]').getAttribute('data-room');
    await staff.goto('/admin/live-support/' + room);
    await staff.getByText('Đã kết nối trực tiếp').waitFor();
    await send(buyer, 'QA hỏi về sản phẩm');
    await staff.locator('.support-feed').getByText('QA hỏi về sản phẩm').waitFor();
    await send(staff, 'QA trả lời khách hàng');
    await buyer.locator('.support-feed').getByText('QA trả lời khách hàng').waitFor();
    await buyer.reload();
    await buyer.locator('.support-feed').getByText('QA trả lời khách hàng').waitFor();
    for(const [page,width] of [[buyer,390],[buyer,768],[staff,1440]]) {
      await page.setViewportSize({width,height:900});
      assert.ok(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth));
      await page.screenshot({path:path.resolve('docs/ui/screenshots/BEAUTYSHOP-TAKEOVER-03/chat-' + width + '.png')});
    }
    console.log('PASS chat two-way, WebSocket, history after refresh, overflow 390/768/1440');
  } finally {await browser.close();}
})().catch(e => {console.error(e.name + ': ' + e.message.split('\n')[0]);process.exitCode=1;});
