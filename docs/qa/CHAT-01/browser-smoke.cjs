const assert = require('node:assert/strict');
const { mkdir } = require('node:fs/promises');
const { createServer } = require('node:http');
const path = require('node:path');
const { chromium } = require(process.env.CHAT01_PLAYWRIGHT || 'playwright-core');

const site = new URL(process.argv[2]);
assert.equal(site.hostname, '127.0.0.1');
const accounts = JSON.parse(process.env.CHAT01_USERS);
const legacyId = process.env.CHAT01_LEGACY_ID;
const output = path.resolve(__dirname, '../../ui/screenshots/CHAT-01');
const api = '/live-support/api';
const roomTopic = '/topic/live-support/room/';
const inboxTopic = '/topic/live-support/inbox';

async function login(browser, account, viewport) {
  const context = await browser.newContext({ baseURL: site.href, viewport });
  await context.addInitScript(() => {
    const NativeWebSocket = window.WebSocket;
    window.WebSocket = class extends NativeWebSocket {
      constructor(url, options) {
        super(url, options);
        if (String(url).includes('/live-support-socket')) window.chatFixtureSocket = this;
      }
    };
  });
  const page = await context.newPage();
  await page.goto('/login');
  await page.locator('#username').fill(account.username);
  await page.locator('#password').fill(account.password);
  await Promise.all([
    page.waitForURL(url => url.pathname !== '/login'),
    page.locator('form[action="/login"] button[type=submit]').click()
  ]);
  return { context, page };
}

async function message(page, text) {
  await page.getByLabel('Tin nhắn', { exact: true }).fill(text);
  await page.getByRole('button', { name: 'Gửi tin' }).click();
}

async function visibleMessage(page, text) {
  const payload = page.locator('.support-feed li').filter({ hasText: text });
  await payload.waitFor({ state: 'visible' });
  return payload;
}

async function token(page) {
  return page.locator('[data-live-support]').evaluate(el => [el.dataset.csrfHeader, el.dataset.csrfToken]);
}

async function checkSocket(page, frame, credentials, next) {
  return page.evaluate(({ frame, credentials, next }) => new Promise((done, fail) => {
    const url = new URL(frame);
    const ws = new WebSocket(url, ['v12.stomp']);
    let opened = false;
    let connected = false;
    let rejected = false;
    const budget = setTimeout(() => { ws.close(); fail(new Error('Timed out waiting for authorization result')); }, 8000);
    ws.onopen = () => {
      opened = true;
      ws.send('CONNECT\naccept-version:1.2\nheart-beat:0,0\n'
        + (credentials ? credentials.join(':') + '\n' : '') + '\n\0');
    };
    ws.onmessage = event => {
      if (event.data.startsWith('CONNECTED')) {
        connected = true;
        if (next) ws.send(next);
      }
      if (event.data.startsWith('ERROR')) {
        rejected = true;
        ws.close();
      }
    };
    ws.onclose = () => {
      clearTimeout(budget);
      done({ opened, connected, rejected });
    };
  }), { frame, credentials, next });
}

function watchRefresh(page, destination) {
  const sockets = [];
  page.on('websocket', ws => {
    if (!ws.url().includes('/live-support-socket')) return;
    ws.on('framereceived', ({ payload }) => {
      if (typeof payload === 'string' && payload.startsWith('MESSAGE')
          && payload.includes('destination:' + destination + '\n')) sockets.push('refresh');
    });
  });
  return sockets;
}

async function main() {
  await mkdir(output, { recursive: true });
  const browser = await chromium.launch({ channel: 'chrome' });
  const otherOrigin = createServer((request, response) => response.end('CHAT-01 origin fixture'));
  try {
    await new Promise(resolve => otherOrigin.listen(0, '127.0.0.1', resolve));
    const [a, b, staffA, staffB] = await Promise.all([
      login(browser, accounts.customerA, { width: 390, height: 900 }),
      login(browser, accounts.customerB, { width: 1440, height: 900 }),
      login(browser, accounts.adminA, { width: 1440, height: 900 }),
      login(browser, accounts.adminB, { width: 1440, height: 900 })
    ]);
    const guest = await browser.newContext({ baseURL: site.href });
    const mobile = a.page;
    const admin = staffA.page;
    const second = staffB.page;

    await mobile.goto('/products');
    await mobile.getByRole('button', { name: 'Liên hệ', exact: true }).click();
    await mobile.getByRole('dialog', { name: 'Liên hệ BeautyShop' }).getByRole('link', { name: 'Chat với Admin' }).click();
    await mobile.getByRole('button', { name: 'Bắt đầu chat với Admin' }).click();
    await mobile.getByText('Đã kết nối trực tiếp').waitFor();
    const room = await mobile.locator('[data-live-room]').getAttribute('data-room');
    assert.ok(room);
    const mobileEvents = watchRefresh(mobile, roomTopic + room);
    // The page already connected, so register the listener on the next connection.
    await mobile.reload();
    await mobile.getByText('Đã kết nối trực tiếp').waitFor();
    const inboxEvents = watchRefresh(second, inboxTopic);
    await second.goto('/admin/live-support');
    await second.getByText('Đã kết nối trực tiếp').waitFor();
    const roomLink = 'Cuộc chat ' + room.slice(0, 8);
    await second.getByRole('link', { name: roomLink }).waitFor();
    await message(mobile, 'QA · Khách cần tư vấn');
    await mobile.waitForFunction(() => document.querySelector('.support-feed').textContent.includes('Khách cần tư vấn'));
    await second.waitForFunction(() => document.querySelector('[data-live-unread]').textContent === '1');
    assert.ok(inboxEvents.length > 0);
    await admin.goto('/admin/live-support/' + room);
    await admin.getByText('Đã kết nối trực tiếp').waitFor();
    await visibleMessage(admin, 'QA · Khách cần tư vấn');
    await admin.waitForFunction(() => document.querySelector('[data-live-unread]').textContent === '0');
    assert.equal(await second.locator('[data-live-unread]').textContent(), '1');

    await second.getByRole('link', { name: roomLink }).click();
    await second.getByText('Đã kết nối trực tiếp').waitFor();
    const xss = '<img src=x onerror=window.chatFixtureXss=1>';
    const beforeReply = mobileEvents.length;
    await Promise.all([message(admin, xss), message(second, 'QA · Phản hồi thứ hai')]);
    for (const text of [xss, 'QA · Phản hồi thứ hai']) {
      assert.equal(await (await visibleMessage(mobile, text)).locator('strong').textContent(), 'Admin');
    }
    assert.ok(mobileEvents.length > beforeReply);
    assert.equal(await mobile.locator('.support-feed img').count(), 0);
    assert.equal(await mobile.evaluate(() => window.chatFixtureXss), undefined);
    assert.equal(await mobile.locator('[data-live-audit]').count(), 0);
    const customerHistory = await a.context.request.get(api + '/customer/' + room + '/messages');
    const adminHistory = await staffA.context.request.get(api + '/admin/' + room + '/messages');
    const customerItems = (await customerHistory.json()).tin;
    for (const item of customerItems) assert.deepEqual(Object.keys(item).sort(), ['id', 'ngay', 'text', 'tuAdmin']);
    const actors = (await adminHistory.json()).tin.filter(row => row.tuAdmin).map(row => row.maNguoiGui);
    assert.equal(new Set(actors).size, 2);
    await admin.getByText('Nhật ký nội bộ', { exact: true }).click();
    for (const actor of actors) await admin.locator('[data-live-senders]').getByText('Admin #' + actor).waitFor();

    await a.context.setOffline(true);
    await mobile.evaluate(() => window.chatFixtureSocket.close());
    await mobile.getByText('Đang kết nối lại', { exact: false }).waitFor();
    await message(admin, 'QA · Tin trong lúc mất kết nối');
    await visibleMessage(admin, 'QA · Tin trong lúc mất kết nối');
    assert.equal(await mobile.locator('.support-feed').getByText('QA · Tin trong lúc mất kết nối').count(), 0);
    await a.context.setOffline(false);
    await mobile.getByText('Đã kết nối trực tiếp').waitFor();
    await visibleMessage(mobile, 'QA · Tin trong lúc mất kết nối');

    await admin.getByRole('button', { name: 'Đánh dấu đã xử lý' }).click();
    await mobile.getByRole('button', { name: 'Mở lại cuộc chat' }).waitFor();
    assert.ok(!(await mobile.getByRole('button', { name: 'Gửi tin' }).isVisible()));
    await second.selectOption('#live-filter', 'DA_XU_LY');
    await second.getByRole('button', { name: 'Lọc' }).click();
    await second.getByRole('link', { name: roomLink }).waitFor();
    await mobile.getByRole('button', { name: 'Mở lại cuộc chat' }).click();
    await mobile.getByRole('button', { name: 'Gửi tin' }).waitFor();
    await admin.locator('[data-live-events]').getByText('Đã xử lý → Mới', { exact: false }).waitFor();

    const wsUrl = new URL('/live-support-socket', site);
    wsUrl.protocol = 'ws:';
    const csrfA = await token(mobile);
    await b.page.goto('/account/live-support');
    await b.page.getByRole('button', { name: 'Bắt đầu chat với Admin' }).click();
    await b.page.getByText('Đã kết nối trực tiếp').waitFor();
    const csrfB = await token(b.page);
    const sub = destination => 'SUBSCRIBE\nid:test\ndestination:' + destination + '\n\n\0';
    for (const [credentials, next, connected] of [
      [null, null, false],
      [csrfA, null, false],
      [csrfB, sub(roomTopic + room), true],
      [csrfB, sub(inboxTopic), true],
      [csrfB, 'SEND\ndestination:' + roomTopic + room + '\n\nqa\0', true]
    ]) {
      const result = await checkSocket(b.page, wsUrl.href, credentials, next);
      assert.deepEqual(result, { opened: true, connected, rejected: true });
    }
    const foreignPage = await b.context.newPage();
    await foreignPage.goto('http://127.0.0.1:' + otherOrigin.address().port);
    assert.equal((await checkSocket(foreignPage, wsUrl.href, csrfB, null)).opened, false);
    assert.equal((await guest.request.get(api + '/customer/' + room + '/messages')).status(), 401);
    assert.equal((await guest.request.get('/live-support-socket')).status(), 401);
    assert.equal((await b.context.request.get(api + '/customer/' + room + '/messages')).status(), 404);
    assert.equal((await b.context.request.get(api + '/admin/inbox')).status(), 403);

    for (const [page, width] of [[mobile, 390], [admin, 1440]]) {
      assert.equal(page.viewportSize().width, width);
      assert.ok(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth));
      if (width === 390) {
        await page.getByRole('button', { name: 'Gửi tin' }).scrollIntoViewIfNeeded();
      } else {
        await page.evaluate(() => window.scrollTo({ top: 0, behavior: 'instant' }));
      }
      await page.screenshot({ path: path.join(output, 'room-' + width + '.png') });
    }
    assert.ok(await mobile.locator('.assistant-launch--inline').count());
    assert.ok(await mobile.locator('[data-cart-link]').isVisible());

    assert.equal((await mobile.goto('/account/support/' + legacyId)).status(), 200);
    assert.equal((await admin.goto('/admin/support/' + legacyId)).status(), 200);
    assert.equal((await b.page.goto('/account/support/' + legacyId)).status(), 404);
    await mobile.getByText('Đã kết nối trực tiếp').waitFor();
    await admin.getByText('Đã kết nối trực tiếp').waitFor();
    await message(mobile, 'QA · Chỉ trong phòng đổi hàng');
    await visibleMessage(admin, 'QA · Chỉ trong phòng đổi hàng');
    await mobile.goto('/account/live-support');
    await visibleMessage(mobile, 'QA · Khách cần tư vấn');
    assert.equal(await mobile.locator('.support-feed').getByText('QA · Chỉ trong phòng đổi hàng').count(), 0);

    console.log(JSON.stringify({
      chrome: browser.version(), widths: [1440, 390], isolatedSessions: 5,
      cases: ['contact to customer room', 'two admins replying together', 'private admin audit', 'per-admin unread',
        'reconnect and catch-up', 'resolve and reopen', 'inbox filter', 'XSS rendered as text', 'guest API rejection',
        'cross-room and admin WebSocket ACL', 'missing and mismatched CSRF', 'foreign origin', 'direct SEND denied',
        'customer and admin legacy exchange chat', 'mobile cart and assistant']
    }, null, 2));
  } finally {
    otherOrigin.close();
    await browser.close();
  }
}

main().catch(error => { console.error(error.stack); process.exitCode = 1; });
