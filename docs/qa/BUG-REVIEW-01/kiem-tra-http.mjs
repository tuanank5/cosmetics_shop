import assert from 'node:assert/strict';

const { REVIEW_QA_PORT, REVIEW_QA_PASSWORD, REVIEW_QA_PHASE } = process.env;
const base = 'http://127.0.0.1:' + REVIEW_QA_PORT;
const path = '/admin/reviews?status=CHO_DUYET&stars=5&page=0';
const login = await fetch(base + '/login');
const csrf = (await login.text()).match(/name="_csrf" value="([^"]+)"/)?.[1];
assert.ok(csrf);
const session = response => response.headers.getSetCookie().map(value => value.split(';')[0])
  .find(value => value.startsWith('JSESSIONID='));
const auth = await fetch(base + '/login', {
  method: 'POST', redirect: 'manual', headers: { cookie: session(login) },
  body: new URLSearchParams({ username: 'review-admin@example.invalid', password: REVIEW_QA_PASSWORD, _csrf: csrf })
});
assert.equal(auth.status, 302);
assert.ok(session(auth) && !auth.headers.get('location').includes('/login?error'));
const get = (uri, cookie = session(auth)) => fetch(base + uri, { headers: { cookie }, redirect: 'manual' });
const list = await get(path);
const html = await list.text();
assert.equal(list.status, 200);
const orphan = '/admin/orders/122?review=65f000000000000000000122&reviewStatus=CHO_DUYET&reviewStars=5&reviewPage=0';
const invalid = await get(orphan);
assert.equal(invalid.status, 404);
if (REVIEW_QA_PHASE === 'before') {
  assert.ok(html.includes('/admin/orders/122?review='), html.includes('kho đánh giá không phản hồi') ? 'Mongo unavailable' : 'Expected orphan href');
  console.log(JSON.stringify({ phase: 'before', reviews: 200, orphanHrefRendered: true, clickedOrphan: invalid.status }));
} else {
  assert.ok(!html.includes('/admin/orders/122'));
  assert.ok(html.includes('Không tìm thấy đơn mua trong database hiện tại'));
  assert.ok(html.includes('Đơn #122'));
  const href = html.match(/href="(\/admin\/orders\/\d+\?review=[^"]+)"[^>]*>Xem đơn mua<\/a>/)?.[1]?.replaceAll('&amp;', '&');
  assert.ok(href, 'Verified purchase link');
  const order = await get(href);
  const detail = await order.text();
  assert.equal(order.status, 200);
  const back = detail.match(/href="(\/admin\/reviews\?focus=[^"]+)"/)?.[1]?.replaceAll('&amp;', '&');
  assert.ok(back && back.includes('status=CHO_DUYET&stars=5&page=0#review-'));
  const returned = await get(back);
  assert.equal(returned.status, 200);
  assert.ok((await returned.text()).includes('data-review-return-focus="true"'));
  const guest = await get(href, '');
  assert.equal(guest.status, 302);
  const browser = Boolean(process.env.REVIEW_QA_CHROME);
  if (browser) await verifyBrowser(href);
  console.log(JSON.stringify({ phase: 'after', reviews: 200, orphanHrefRendered: false, orphanMessage: true,
    directMissingOrder: invalid.status, validOrder: order.status, returnToFilteredReview: returned.status, guest: guest.status, browser }));
}


async function verifyBrowser(expected) {
  const { spawn } = await import('node:child_process');
  const { mkdir, mkdtemp, readFile, writeFile } = await import('node:fs/promises');
  const { join, resolve } = await import('node:path');
  const { setTimeout: delay } = await import('node:timers/promises');
  const evidence = 'docs/ui/screenshots/BUG-REVIEW-01';
  await mkdir(evidence, { recursive: true });
  const profile = await mkdtemp(resolve('target', 'bug-review-01-chrome-'));
  const chrome = spawn(process.env.REVIEW_QA_CHROME, [
    '--headless=new', '--disable-gpu', '--no-first-run', '--remote-debugging-port=0', '--user-data-dir=' + profile, 'about:blank'
  ], { stdio: 'ignore', windowsHide: true });
  async function waitFor(check, stage) {
    for (let i = 0; i < 100; i++) {
      const result = await check().catch(() => null);
      if (result) return result;
      await delay(150);
    }
    throw new Error('Chrome did not reach ' + stage);
  }

  let socket;
  try {
    const port = await waitFor(async () => (await readFile(join(profile, 'DevToolsActivePort'), 'utf8')).split('\n')[0].trim(), 'DevTools');
    socket = await waitFor(async () => {
      const [tab] = await (await fetch('http://127.0.0.1:' + port + '/json/list')).json();
      const ws = new WebSocket(tab.webSocketDebuggerUrl);
      return new Promise(done => {
        ws.addEventListener('open', () => done(ws), { once: true });
        ws.addEventListener('error', () => done(null), { once: true });
      });
    }, 'WebSocket');
    let id = 0;
    const pending = new Map();
    socket.addEventListener('message', ({ data }) => {
      const message = JSON.parse(data);
      const request = pending.get(message.id);
      if (!request) return;
      pending.delete(message.id);
      if (message.error) request.reject(new Error(message.error.message));
      else request.done(message.result);
    });
    const cdp = (method, params = {}) => new Promise((done, reject) => {
      pending.set(++id, { done, reject });
      socket.send(JSON.stringify({ id, method, params }));
    });
    const evalPage = async expression => (await cdp('Runtime.evaluate', { expression, returnByValue: true })).result.value;
    const screenshot = async name => {
      const shot = await cdp('Page.captureScreenshot', { format: 'png' });
      await writeFile(join(evidence, name + '.png'), Buffer.from(shot.data, 'base64'));
    };
    await cdp('Page.enable');
    await cdp('Network.enable');
    await cdp('Network.setCookie', { name: 'JSESSIONID', value: session(auth).slice('JSESSIONID='.length), url: base, httpOnly: true });
    await cdp('Emulation.setDeviceMetricsOverride', { width: 1280, height: 900, deviceScaleFactor: 1, mobile: false });
    await cdp('Page.navigate', { url: base + path });
    await waitFor(() => evalPage("document.readyState === 'complete' && !!document.querySelector('.admin-review-list')"), 'review list');
    assert.ok(await evalPage("document.querySelector('.admin-review-list summary').textContent.includes('Không tìm thấy đơn mua')"));
    await evalPage("document.querySelector('.admin-review-list summary').click()");
    await screenshot('review-hop-le-va-mo-coi');
    await evalPage("document.querySelector('.admin-review-list a[href^=\"/admin/orders/\"]').click()");
    await waitFor(() => evalPage("document.readyState === 'complete' && !!document.querySelector('.admin-detail-head')"), 'order detail');
    assert.equal(await evalPage('location.pathname + location.search'), expected);
    await screenshot('chi-tiet-don-tu-danh-gia');
    await evalPage("document.querySelector('a[href^=\"/admin/reviews?focus=\"]').click()");
    await waitFor(() => evalPage("document.readyState === 'complete' && !!document.querySelector('[data-review-return-focus=true]')"), 'filtered reviews');
  } finally {
    socket?.close();
    chrome.kill();
  }
}
