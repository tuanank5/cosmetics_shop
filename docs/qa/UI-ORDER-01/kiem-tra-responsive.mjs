import assert from 'node:assert/strict';
import { spawn } from 'node:child_process';
import { mkdir, mkdtemp, readFile, writeFile } from 'node:fs/promises';
import { join, resolve } from 'node:path';
import { setTimeout as delay } from 'node:timers/promises';

const site = process.argv[2];
assert.equal(new URL(site).hostname, '127.0.0.1');
const output = 'docs/ui/screenshots/UI-ORDER-01';
await mkdir(output, { recursive: true });
const profile = await mkdtemp(resolve('target', 'ui-order-01-chrome-'));
const chrome = spawn(process.env.ORDER_QA_CHROME || 'C:/Program Files/Google/Chrome/Application/chrome.exe', [
  '--headless=new', '--disable-gpu', '--no-first-run', '--remote-debugging-port=0',
  '--user-data-dir=' + profile, 'about:blank'
], { stdio: 'ignore', windowsHide: true });

async function until(check, label) {
  for (let i = 0; i < 120; i++) {
    const value = await check().catch(() => null);
    if (value) return value;
    await delay(150);
  }
  throw new Error('Chrome did not reach ' + label);
}

function session(response) {
  return response.headers.getSetCookie().map(value => value.split(';', 1)[0]).find(value => value.startsWith('JSESSIONID='));
}

let socket;
try {
  const login = await fetch(site + '/login');
  const token = (await login.text()).match(/name="_csrf" value="([^"]+)"/)?.[1];
  assert.ok(token);
  const auth = await fetch(site + '/login', {
    method: 'POST', redirect: 'manual', headers: { cookie: session(login) },
    body: new URLSearchParams({ username: 'admin@example.invalid', password: process.env.CART01_FIXTURE_PASS, _csrf: token })
  });
  assert.equal(auth.status, 302);
  const authorized = session(auth);
  assert.ok(authorized && !auth.headers.get('location').includes('/login?error'));

  const port = await until(async () => (await readFile(join(profile, 'DevToolsActivePort'), 'utf8')).split('\n')[0].trim(), 'DevTools');
  socket = await until(async () => {
    const tabs = await (await fetch('http://127.0.0.1:' + port + '/json/list')).json();
    const connection = new WebSocket(tabs.find(tab => tab.type === 'page').webSocketDebuggerUrl);
    return new Promise(done => {
      connection.addEventListener('open', () => done(connection), { once: true });
      connection.addEventListener('error', () => done(null), { once: true });
    });
  }, 'WebSocket');

  let id = 0;
  const pending = new Map();
  const consoleErrors = [];
  socket.addEventListener('message', ({ data }) => {
    const { id, result, error, method, params } = JSON.parse(data);
    if (method === 'Runtime.exceptionThrown') consoleErrors.push(params.exceptionDetails.text);
    if (method === 'Runtime.consoleAPICalled' && params.type === 'error') consoleErrors.push('console.error');
    if (method === 'Log.entryAdded' && params.entry.level === 'error') consoleErrors.push(params.entry.text);
    const request = pending.get(id);
    if (!request) return;
    pending.delete(id);
    if (error) request.reject(new Error(error.message));
    else request.done(result);
  });
  const cdp = (method, params = {}) => new Promise((done, reject) => {
    pending.set(++id, { done, reject });
    socket.send(JSON.stringify({ id, method, params }));
  });
  const evaluate = async expression => {
    const result = await cdp('Runtime.evaluate', { expression, returnByValue: true, awaitPromise: true });
    if (result.exceptionDetails) throw new Error(result.exceptionDetails.exception?.description || result.exceptionDetails.text);
    return result.result.value;
  };

  await cdp('Page.enable');
  await cdp('Network.enable');
  await cdp('Log.enable');
  await cdp('Runtime.enable');
  await cdp('Network.setCookie', { name: 'JSESSIONID', value: authorized.slice('JSESSIONID='.length), url: site, httpOnly: true });
  await cdp('Browser.grantPermissions', { origin: site, permissions: ['clipboardReadWrite', 'clipboardSanitizedWrite'] });

  const fixtures = [
    [401, 'PACKING', 'UNPAID'], [402, 'DELIVERED', 'PAID'], [403, 'CANCELLED', 'UNPAID'],
    [404, 'PENDING_PAYMENT', 'PENDING'], [405, 'DELIVERED', 'PAID'], [406, 'PENDING_CONFIRMATION', 'UNPAID']
  ];
  const results = [];
  for (const width of [375, 768, 1440]) {
    await cdp('Emulation.setDeviceMetricsOverride', { width, height: 950, deviceScaleFactor: 1, mobile: width === 375 });
    for (const [fixture, orderStatus, paymentStatus] of fixtures) {
      const path = `/admin/orders/${fixture}`;
      const url = `${site}${path}?qaWidth=${width}`;
      assert.ok(!(await cdp('Page.navigate', { url })).errorText);
      await until(() => evaluate(`location.href === ${JSON.stringify(url)} && document.readyState === 'complete' && !!document.querySelector('.admin-order-detail__info')`), path);
      const state = await evaluate(`(() => {
        const info = document.querySelector('.admin-order-detail__info');
        const [overview, shipping] = info.querySelectorAll('table');
        const names = table => [...table.querySelectorAll('tbody th[scope=row]')].map(cell => cell.textContent.trim());
        return {
          viewport: innerWidth, columns: getComputedStyle(info).gridTemplateColumns.split(' ').length,
          fits: document.documentElement.scrollWidth === document.documentElement.clientWidth &&
            [overview, shipping].every(table => table.scrollWidth <= table.clientWidth + 1),
          headings: [...overview.querySelectorAll('thead th[scope=col]')].map(cell => cell.textContent.trim()),
          overview: names(overview), shipping: names(shipping),
          addressSnapshot: [...shipping.querySelectorAll('tbody td')].slice(0, 3).map(cell => cell.textContent.trim()),
          orderAndPayment: [...overview.querySelectorAll('[data-status]')].map(badge => badge.dataset.status),
          deliveryTimes: [...shipping.querySelectorAll('time')].map(time => time.textContent.trim()),
          orderTimes: [...overview.querySelectorAll('time')].map(time => time.textContent.trim()),
          shippingBadge: shipping.querySelector('[data-status]')?.dataset.status ?? null,
          paymentMethod: overview.querySelector('tbody tr:nth-child(5) td').textContent.trim(),
          mock: [...document.querySelectorAll('.notice')].some(p => p.textContent.includes('MÔ PHỎNG - KHÔNG THU TIỀN')),
          refund: document.querySelector('.payment-history__footer a').getAttribute('href'),
          product: document.querySelector('.admin-table--items tbody th').textContent.trim(),
          total: document.querySelector('.admin-totals-final').textContent.trim(),
          actions: [...document.querySelectorAll('.admin-order-actions button[name=status]')].map(button => button.value),
          reconcile: !!document.querySelector('form[action$="/momo/reconcile"]'),
          copyAvailable: !document.querySelector('[data-copy-order]').hidden
        };
      })()`);
      const delivered = fixture === 402;
      assert.equal(state.viewport, width);
      assert.equal(state.columns, width === 1440 ? 2 : 1);
      assert.equal(state.fits, true, `Viewport ${width} fixture ${fixture}`);
      assert.deepEqual(state.headings, ['Trường thông tin', 'Giá trị']);
      assert.deepEqual(state.overview, ['Mã đơn', 'Khách hàng', 'Ngày đặt (giờ VN)', 'Trạng thái đơn',
        'Phương thức thanh toán', 'Trạng thái thanh toán', ...(delivered ? ['Ngày giao (giờ VN)'] : [])]);
      assert.deepEqual(state.shipping, ['Người nhận', 'Số điện thoại', 'Địa chỉ giao hàng',
        ...(delivered ? ['Trạng thái vận chuyển', 'Ngày gửi hàng (giờ VN)', 'Hoàn tất giao (giờ VN)'] : [])]);
      assert.equal(state.addressSnapshot[0], 'Fixture Receiver');
      assert.equal(state.addressSnapshot[1], '0000000000');
      assert.equal(state.addressSnapshot[2], fixture === 403 ? 'A'.repeat(180) : delivered
        ? '12 Duong Kiem Thu, Phuong Mau, Thanh pho Mau' : 'Fixture Address');
      delete state.addressSnapshot;
      assert.deepEqual(state.orderAndPayment, [orderStatus, paymentStatus]);
      assert.equal(state.shippingBadge, delivered ? 'DELIVERED' : null);
      assert.deepEqual(state.deliveryTimes, delivered ? ['02/01/2099 17:00', '03/01/2099 03:30'] : []);
      assert.deepEqual(state.orderTimes, delivered ? ['02/01/2099 03:00', '03/01/2099 03:30'] : ['02/01/2099 03:00']);
      assert.equal(state.paymentMethod, fixture === 404 ? 'MoMo' : 'Thanh toán khi nhận hàng (COD)');
      assert.equal(state.mock, fixture === 404);
      assert.equal(state.refund, path + '/refunds');
      assert.equal(state.product, 'Fixture Serum');
      assert.match(state.total, /125\.000\s*₫/);
      assert.deepEqual(state.actions, fixture === 401 ? ['SHIPPING'] : fixture === 406 ? ['CONFIRMED', 'CANCELLED'] : []);
      assert.equal(state.reconcile, fixture === 404);
      assert.equal(state.copyAvailable, true);
      if (delivered || (width === 1440 && [401, 404].includes(fixture))) {
        const clip = await evaluate(`(() => {
          const start = document.querySelector('.admin-detail-head').getBoundingClientRect();
          const end = document.querySelector('.admin-order-detail__info').getBoundingClientRect();
          return { x: Math.floor(end.x + scrollX), y: Math.floor(start.y + scrollY),
            width: Math.floor(end.width), height: Math.ceil(end.bottom - start.y), scale: 1 };
        })()`);
        const shot = await cdp('Page.captureScreenshot', { format: 'webp', quality: 88, captureBeyondViewport: true, clip });
        const label = delivered ? 'da-giao' : fixture === 401 ? 'dang-dong-goi' : 'momo-mock';
        await writeFile(join(output, `${label}-${width}.webp`), Buffer.from(shot.data, 'base64'));
        if (delivered && width === 1440) {
          const point = await evaluate(`(() => {
            const bounds = document.querySelector('[data-copy-order]').getBoundingClientRect();
            return { x: bounds.x + bounds.width / 2, y: bounds.y + bounds.height / 2 };
          })()`);
          await cdp('Input.dispatchMouseEvent', { type: 'mousePressed', ...point, button: 'left', clickCount: 1 });
          await cdp('Input.dispatchMouseEvent', { type: 'mouseReleased', ...point, button: 'left', clickCount: 1 });
          await until(() => evaluate("document.querySelector('[data-order-copy-status]').textContent === 'Đã sao chép mã đơn hàng.'"), 'clipboard feedback');
          assert.equal(await evaluate('navigator.clipboard.readText()'), 'QA-DELIVERED');
          state.clipboardVerified = true;
        }
      }
      results.push({ fixture, ...state });
    }
  }
  assert.deepEqual(consoleErrors, []);
  await writeFile('docs/qa/UI-ORDER-01/responsive.json', JSON.stringify({ results, consoleErrors }, null, 2) + '\n');
  console.log(`Chrome passed ${results.length} Admin order views.`);
} finally {
  socket?.close();
  chrome.kill();
}
