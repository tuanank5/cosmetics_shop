import assert from 'node:assert/strict';
import { spawn } from 'node:child_process';
import { mkdir, mkdtemp, readFile, writeFile } from 'node:fs/promises';
import { join, resolve } from 'node:path';
import { setTimeout as delay } from 'node:timers/promises';

const base = process.argv[2];
assert.equal(new URL(base).hostname, '127.0.0.1');
const screenshots = 'docs/ui/screenshots/UI-PAYMENT-01';
await mkdir(screenshots, { recursive: true });
const profile = await mkdtemp(resolve('target', 'ui-payment-01-chrome-'));
const chrome = spawn(process.env.PAYMENT_QA_CHROME || 'C:/Program Files/Google/Chrome/Application/chrome.exe', [
  '--headless=new', '--disable-gpu', '--no-first-run', '--remote-debugging-port=0',
  '--user-data-dir=' + profile, 'about:blank'
], { stdio: 'ignore', windowsHide: true });

async function until(check, stage) {
  for (let attempt = 0; attempt < 120; attempt++) {
    const value = await check().catch(() => null);
    if (value) return value;
    await delay(150);
  }
  throw new Error('Chrome did not reach ' + stage);
}

function cookie(response) {
  return response.headers.getSetCookie().map(value => value.split(';', 1)[0])
    .find(value => value.startsWith('JSESSIONID='));
}

async function login(role) {
  const page = await fetch(base + '/login');
  const token = (await page.text()).match(/name="_csrf" value="([^"]+)"/)?.[1];
  assert.ok(token);
  const signedIn = await fetch(base + '/login', {
    method: 'POST', redirect: 'manual', headers: { cookie: cookie(page) },
    body: new URLSearchParams({ username: role + '@example.invalid', password: process.env.CART01_FIXTURE_PASS, _csrf: token })
  });
  assert.equal(signedIn.status, 302);
  assert.ok(cookie(signedIn) && !signedIn.headers.get('location').includes('/login?error'));
  return cookie(signedIn);
}

let socket;
try {
  const port = await until(async () => (await readFile(join(profile, 'DevToolsActivePort'), 'utf8')).split('\n')[0].trim(), 'DevTools');
  socket = await until(async () => {
    const targets = await (await fetch('http://127.0.0.1:' + port + '/json/list')).json();
    const connection = new WebSocket(targets.find(target => target.type === 'page').webSocketDebuggerUrl);
    return await new Promise(done => {
      connection.addEventListener('open', () => done(connection), { once: true });
      connection.addEventListener('error', () => done(null), { once: true });
    });
  }, 'DevTools connection');

  const pending = new Map();
  const errors = [];
  let id = 0;
  socket.addEventListener('message', ({ data }) => {
    const message = JSON.parse(data);
    const { method, params } = message;
    if (method === 'Runtime.exceptionThrown') errors.push(params.exceptionDetails.text);
    if (method === 'Runtime.consoleAPICalled' && params.type === 'error') errors.push('console.error');
    if (method === 'Log.entryAdded' && params.entry.level === 'error') errors.push(params.entry.text);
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
  const evaluate = async expression => {
    const result = await cdp('Runtime.evaluate', { expression, returnByValue: true });
    if (result.exceptionDetails) throw new Error(result.exceptionDetails.exception?.description || result.exceptionDetails.text);
    return result.result.value;
  };
  const navigate = async (path, selector) => {
    assert.ok(!(await cdp('Page.navigate', { url: base + path })).errorText);
    await until(() => evaluate(`location.pathname + location.search === ${JSON.stringify(path)} &&
      document.readyState === 'complete' && !!document.querySelector(${JSON.stringify(selector)})`), path);
  };
  async function capture(name) {
    const clip = await evaluate(`(() => {
      const rect = document.querySelector('.payment-history').getBoundingClientRect();
      return { x: Math.floor(rect.x + scrollX), y: Math.floor(rect.y + scrollY),
        width: Math.floor(rect.width), height: Math.ceil(rect.height), scale: 1 };
    })()`);
    const shot = await cdp('Page.captureScreenshot', { format: 'webp', quality: 88, captureBeyondViewport: true, clip });
    await writeFile(join(screenshots, name + '.webp'), Buffer.from(shot.data, 'base64'));
  }

  await cdp('Page.enable');
  await cdp('Runtime.enable');
  await cdp('Network.enable');
  await cdp('Log.enable');
  const other = await login('other');
  assert.equal((await fetch(base + '/orders/301', { headers: { cookie: other }, redirect: 'manual' })).status, 404);
  const results = [];
  for (const [role, order] of [['admin', '/admin/orders/301'], ['buyer', '/orders/301']]) {
    const admin = role === 'admin';
    const session = await login(role);
    await cdp('Network.setCookie', { name: 'JSESSIONID', value: session.slice('JSESSIONID='.length), url: base, httpOnly: true });
    for (const width of [375, 768, 1440]) {
      await cdp('Emulation.setDeviceMetricsOverride', { width, height: 950, deviceScaleFactor: 1, mobile: width === 375 });
      await cdp('Emulation.setTouchEmulationEnabled', { enabled: width === 375 });
      await navigate(order + '?uiPaymentQa=' + width, '.payment-history__table');
      const state = await evaluate(`(() => {
        const history = document.querySelector('.payment-history');
        const table = history.querySelector('table');
        const region = table.parentElement;
        const badges = [...table.querySelectorAll('.payment-history__badge')];
        return {
          viewport: innerWidth, pageFits: document.documentElement.scrollWidth === document.documentElement.clientWidth,
          tableScrolls: region.scrollWidth > region.clientWidth, regionNamed: !!region.getAttribute('aria-labelledby') && region.tabIndex === 0,
          scrollHint: getComputedStyle(history.querySelector('.payment-history__scroll-hint')).display !== 'none',
          columns: [...table.querySelectorAll('thead th[scope=col]')].map(th => th.textContent.trim()),
          rows: [...table.querySelectorAll('tbody th[scope=row]')].map(th => th.textContent.trim()),
          statuses: badges.map(badge => badge.dataset.status),
          badgeColors: new Set(badges.map(badge => getComputedStyle(badge).backgroundColor)).size,
          amount: table.querySelector('td.num').textContent.trim(), amountAlign: getComputedStyle(table.querySelector('td.num')).textAlign,
          date: table.querySelector('[data-status=PAID]').closest('tr').querySelectorAll('time')[1].textContent.trim(),
          refundPath: history.querySelector('.payment-history__footer a').getAttribute('href'),
          gatewayRefInHtml: history.innerHTML.includes('78012345'), details: history.querySelectorAll('details').length
        };
      })()`);
      assert.equal(state.viewport, width);
      assert.ok(state.pageFits && state.regionNamed, JSON.stringify(state));
      assert.equal(state.tableScrolls, width < 1440);
      assert.equal(state.scrollHint, state.tableScrolls);
      const columns = ['Lần', 'Mã thanh toán', 'Phương thức', 'Số tiền', 'Trạng thái', 'Ngày tạo', 'Ngày thanh toán'];
      if (admin) columns.push('Chi tiết');
      assert.deepEqual(state.columns, columns);
      assert.deepEqual(state.rows, ['1', '2', '3', '4', '5']);
      assert.deepEqual(state.statuses, ['FAILED', 'PAID', 'REFUND_PENDING', 'REFUNDED', 'UNPAID']);
      assert.equal(state.badgeColors, 5);
      assert.match(state.amount, /^150\.000\s*₫$/);
      assert.equal(state.amountAlign, 'right');
      assert.equal(state.date, '28/11/2026 03:05:00');
      assert.equal(state.refundPath, order + '/refunds');
      assert.equal(state.gatewayRefInHtml, admin);
      assert.equal(state.details, admin ? 5 : 0);
      if (admin || width === 375) await capture(role + '-' + width);
      if (admin) {
        const summary = '.payment-history tbody tr:nth-child(2) summary';
        const control = await evaluate(`(() => {
          const control = document.querySelector(${JSON.stringify(summary)});
          const scroll = control.closest('.payment-history__scroll');
          scroll.scrollLeft = scroll.scrollWidth;
          control.focus();
          const { left, top, width, height } = control.getBoundingClientRect();
          return { x: left + width / 2, y: top + height / 2, focused: document.activeElement === control };
        })()`);
        const { x, y, focused } = control;
        assert.equal(focused, true);
        if (width === 375) {
          await cdp('Input.dispatchTouchEvent', { type: 'touchStart', touchPoints: [{ x, y }] });
          await cdp('Input.dispatchTouchEvent', { type: 'touchEnd', touchPoints: [] });
        } else {
          await cdp('Input.dispatchMouseEvent', { type: 'mousePressed', x, y, button: 'left', clickCount: 1 });
          await cdp('Input.dispatchMouseEvent', { type: 'mouseReleased', x, y, button: 'left', clickCount: 1 });
        }
        await until(() => evaluate(`document.querySelector(${JSON.stringify(summary)}).parentElement.open`), 'payment details');
        const expanded = await evaluate(`(() => {
          const detail = document.querySelector(${JSON.stringify(summary)}).parentElement;
          const scroll = detail.closest('.payment-history__scroll');
          scroll.scrollLeft = scroll.scrollWidth;
          const region = scroll.getBoundingClientRect();
          const bounds = detail.getBoundingClientRect();
          return { open: detail.open, hasReference: detail.innerText.includes('78012345'),
            fits: bounds.left >= region.left - 2 && bounds.right <= region.right + 2,
            pageFits: document.documentElement.scrollWidth === document.documentElement.clientWidth };
        })()`);
        assert.deepEqual(expanded, { open: true, hasReference: true, fits: true, pageFits: true }, `Admin details at ${width}px`);
        state.expanded = expanded;
        if (width === 375) {
          assert.ok(await evaluate("document.querySelector('.payment-history__scroll').scrollLeft > 0"));
          await capture('admin-375-chi-tiet');
        }
      }
      results.push({ role, ...state });
    }
    await navigate(order.replace(/301$/, '303'), '.payment-history__empty');
    assert.equal(await evaluate("document.querySelector('.payment-history__table') === null"), true);
  }
  assert.deepEqual(errors, []);
  await writeFile('docs/qa/UI-PAYMENT-01/responsive.json', JSON.stringify({ results, emptyState: true, otherCustomer: 404, consoleErrors: errors }, null, 2) + '\n');
  console.log('Chrome desktop and mobile payment history passed.');
} finally {
  socket?.close();
  chrome.kill();
}
