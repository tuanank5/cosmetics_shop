import assert from 'node:assert/strict';
import { spawn } from 'node:child_process';
import { mkdir, mkdtemp, readFile, writeFile } from 'node:fs/promises';
import { join, resolve } from 'node:path';
import { setTimeout as delay } from 'node:timers/promises';

const { VOUCHER_QA_CHROME, VOUCHER_QA_BASE, VOUCHER_QA_ADMIN_PASSWORD } = process.env;
const out = 'docs/ui/screenshots/UI-VOUCHER-01';
await mkdir(out, { recursive: true });
const profile = await mkdtemp(resolve('target', 'ui-voucher-01-chrome-'));
const chrome = spawn(VOUCHER_QA_CHROME, [
  '--headless=new', '--disable-gpu', '--no-first-run', '--remote-debugging-port=0',
  '--user-data-dir=' + profile, 'about:blank'
], { stdio: 'ignore', windowsHide: true });

async function until(callback, stage) {
  for (let attempt = 0; attempt < 100; attempt++) {
    const value = await callback().catch(() => false);
    if (value) return value;
    await delay(150);
  }
  throw new Error('Chromium did not reach ' + stage);
}

let ws;
try {
  const login = await fetch(VOUCHER_QA_BASE + '/login');
  const token = (await login.text()).match(/name="_csrf" value="([^"]+)"/)?.[1];
  assert.ok(token, 'Login CSRF input');
  const sessionCookie = response => response.headers.getSetCookie()
    .map(cookie => cookie.split(';', 1)[0]).find(cookie => cookie.startsWith('JSESSIONID='));
  const signedIn = await fetch(VOUCHER_QA_BASE + '/login', {
    method: 'POST', headers: { cookie: sessionCookie(login) ?? '' },
    body: new URLSearchParams({ username: 'voucher-ui-admin@example.invalid', password: VOUCHER_QA_ADMIN_PASSWORD, _csrf: token }),
    redirect: 'manual'
  });
  assert.equal(signedIn.status, 302);
  assert.ok(!signedIn.headers.get('location').includes('/login?error'), 'Admin fixture authentication');
  const session = sessionCookie(signedIn)?.slice('JSESSIONID='.length);
  assert.ok(session, 'Authenticated session');

  const port = await until(async () => (await readFile(join(profile, 'DevToolsActivePort'), 'utf8')).split('\n')[0].trim(), 'DevTools');
  ws = await until(async () => {
    const tabs = await (await fetch('http://127.0.0.1:' + port + '/json/list')).json();
    const tab = tabs.find(target => target.type === 'page');
    if (!tab) return false;
    const socket = new WebSocket(tab.webSocketDebuggerUrl);
    return await new Promise(done => {
      socket.addEventListener('open', () => done(socket), { once: true });
      socket.addEventListener('error', () => done(false), { once: true });
    });
  }, 'DevTools connection');

  let id = 0;
  const pending = new Map();
  ws.addEventListener('message', ({ data }) => {
    const message = JSON.parse(data);
    const request = pending.get(message.id);
    if (!request) return;
    pending.delete(message.id);
    if (message.error) request.reject(new Error(message.error.message));
    else request.done(message.result);
  });
  const cdp = (method, params = {}) => new Promise((done, reject) => {
    pending.set(++id, { done, reject });
    ws.send(JSON.stringify({ id, method, params }));
  });
  const evaluate = async expression => {
    const result = await cdp('Runtime.evaluate', { expression, returnByValue: true });
    if (result.exceptionDetails) throw new Error(result.exceptionDetails.text);
    return result.result.value;
  };
  const resize = (width, height) => cdp('Emulation.setDeviceMetricsOverride', { width, height, deviceScaleFactor: 1, mobile: false });
  async function capture(name, width, height) {
    const shot = await cdp('Page.captureScreenshot', {
      format: 'png', captureBeyondViewport: true, clip: { x: 0, y: 0, width, height, scale: 1 }
    });
    await writeFile(join(out, name + '.png'), Buffer.from(shot.data, 'base64'));
  }

  await cdp('Page.enable');
  await cdp('Network.enable');
  await cdp('Network.setCookie', { name: 'JSESSIONID', value: session, url: VOUCHER_QA_BASE, httpOnly: true });
  const results = [];
  for (const width of [375, 768, 1440]) {
    await resize(width, 900);
    await cdp('Page.navigate', { url: VOUCHER_QA_BASE + '/admin/vouchers?q=01122099' });
    await until(() => evaluate("document.readyState === 'complete' && !!document.querySelector('.admin-voucher-list__table')"), 'voucher list');
    const state = await evaluate(`(() => {
      const table = document.querySelector('.admin-voucher-list__table');
      const region = table.parentElement;
      region.scrollLeft = region.scrollWidth;
      const actions = table.querySelector('.admin-voucher-list__actions form').parentElement;
      const controls = [...actions.querySelectorAll('a, button')];
      const bounds = region.getBoundingClientRect();
      const controlsFit = controls.every(control => {
        const rect = control.getBoundingClientRect();
        return rect.left >= bounds.left && rect.right <= bounds.right && rect.height >= 44;
      });
      const [edit, remove, notify] = controls.map(control => control.getBoundingClientRect());
      const actionsSeparated = edit.right <= remove.left && Math.max(edit.bottom, remove.bottom) <= notify.top;
      const form = actions.querySelector('form');
      form.requestSubmit();
      const dialog = document.querySelector('[data-confirm-dialog]');
      const confirmedContext = dialog.open && dialog.querySelector('[data-confirm-message]').textContent.includes('GG01122099');
      dialog.querySelector('[data-confirm-cancel]').click();
      return {
        viewport: innerWidth, pageFits: document.documentElement.scrollWidth === document.documentElement.clientWidth,
        tableScroll: region.scrollLeft > 0, controlsFit, actionsSeparated, confirmedContext,
        cancelled: !dialog.open && !form.dataset.submitting,
        columns: [...table.querySelectorAll('thead th[scope=col]')].map(item => item.textContent),
        badges: [...table.querySelectorAll('.admin-badge')].map(item => item.textContent)
      };
    })()`);
    assert.equal(state.viewport, width);
    assert.ok(state.pageFits && state.controlsFit && state.actionsSeparated && state.confirmedContext && state.cancelled);
    assert.equal(state.tableScroll, width < 1440);
    assert.equal(state.columns.length, 8);
    assert.deepEqual(state.badges.toSorted(), ['Chưa bắt đầu', 'Đang hiệu lực', 'Đã hết hạn', 'Đã tắt'].toSorted());
    await evaluate('document.activeElement.blur(); window.scrollTo(0, 0)');
    const { cssContentSize } = await cdp('Page.getLayoutMetrics');
    const height = Math.ceil(cssContentSize.height);
    await resize(width, height);
    if (width === 375) await capture('voucher-375-thao-tac', width, height);
    await evaluate("document.querySelector('.admin-voucher-list__table').parentElement.scrollLeft = 0");
    await capture('voucher-' + width, width, height);
    results.push(state);
  }
  await writeFile('docs/qa/UI-VOUCHER-01/responsive.json', JSON.stringify(results, null, 2) + '\n');
} finally {
  ws?.close();
  chrome.kill();
}
