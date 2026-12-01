import assert from 'node:assert/strict';
import { spawn } from 'node:child_process';
import { mkdir, mkdtemp, readFile, writeFile } from 'node:fs/promises';
import { join, resolve } from 'node:path';
import { setTimeout as delay } from 'node:timers/promises';

const { UI_USER_CHROME, UI_USER_BASE, UI_USER_ADMIN_PASSWORD, UI_USER_CUSTOMER_ID } = process.env;
const evidence = 'docs/ui/screenshots/UI-USER-01';
const checks = 'docs/qa/UI-USER-01';
await mkdir(evidence, { recursive: true });
const profile = await mkdtemp(resolve('target', 'ui-user-01-chrome-'));
const chrome = spawn(UI_USER_CHROME, [
  '--headless=new', '--disable-gpu', '--no-first-run', '--remote-debugging-port=0',
  '--user-data-dir=' + profile, 'about:blank'
], { stdio: 'ignore', windowsHide: true });

async function until(callback, stage) {
  for (let attempt = 0; attempt < 100; attempt++) {
    const value = await callback().catch(() => false);
    if (value) return value;
    await delay(150);
  }
  throw new Error('Chromium did not reach ' + stage + ' (exit: ' + chrome.exitCode + ')');
}

let ws;
try {
  const login = await fetch(UI_USER_BASE + '/login');
  const loginHtml = await login.text();
  const token = loginHtml.match(/name="_csrf" value="([^"]+)"/)?.[1];
  assert.ok(token, 'Login CSRF input');
  const sessionCookies = response => response.headers.getSetCookie()
    .map(cookie => cookie.split(';', 1)[0]).filter(cookie => cookie.startsWith('JSESSIONID='));
  const signedIn = await fetch(UI_USER_BASE + '/login', {
    method: 'POST',
    headers: { cookie: sessionCookies(login).join('; ') },
    body: new URLSearchParams({ username: 'ui-admin@example.invalid', password: UI_USER_ADMIN_PASSWORD, _csrf: token }),
    redirect: 'manual'
  });
  assert.equal(signedIn.status, 302);
  assert.ok(!signedIn.headers.get('location').includes('/login?error'), 'Admin fixture authentication');
  const [, session] = sessionCookies(signedIn).at(-1)?.split('=') ?? [];
  assert.ok(session, 'Authenticated session');

  const port = await until(async () => (await readFile(join(profile, 'DevToolsActivePort'), 'utf8')).split('\n')[0].trim(), 'DevTools');
  const response = await fetch('http://127.0.0.1:' + port + '/json/list');
  const [tab] = await response.json();
  ws = new WebSocket(tab.webSocketDebuggerUrl);
  await new Promise((resolve, reject) => {
    ws.addEventListener('open', resolve, { once: true });
    ws.addEventListener('error', reject, { once: true });
  });

  let id = 0;
  const pending = new Map();
  ws.addEventListener('message', ({ data }) => {
    const message = JSON.parse(data);
    const request = pending.get(message.id);
    if (!request) return;
    pending.delete(message.id);
    if (message.error) request.reject(new Error(message.error.message));
    else request.resolve(message.result);
  });
  const cdp = (method, params = {}) => new Promise((resolve, reject) => {
    pending.set(++id, { resolve, reject });
    ws.send(JSON.stringify({ id, method, params }));
  });
  const evaluate = async expression => {
    const result = await cdp('Runtime.evaluate', { expression, returnByValue: true });
    if (result.exceptionDetails) throw new Error(result.exceptionDetails.text);
    return result.result.value;
  };

  await cdp('Network.enable');
  await cdp('Page.enable');
  await cdp('Network.setCookie', { name: 'JSESSIONID', value: session, url: UI_USER_BASE, httpOnly: true });
  const url = UI_USER_BASE + '/admin/users/' + UI_USER_CUSTOMER_ID
    + '?q=Fixture&active=true&role=CUSTOMER&page=0&fromList=true';
  const results = [];
  for (const width of [375, 768, 1440]) {
    await cdp('Emulation.setDeviceMetricsOverride', { width, height: 1000, deviceScaleFactor: 1, mobile: false });
    await cdp('Page.navigate', { url });
    await until(() => evaluate("document.readyState === 'complete' && !!document.querySelector('.admin-user-detail__history')"), 'admin detail');;
    await evaluate("document.getElementById('reason').value = 'KHACH_YEU_CAU'");
    const state = await evaluate(`(() => {
      const root = document.documentElement;
      const title = document.querySelector('h1').textContent;
      const facts = [...document.querySelectorAll('.admin-user-detail__facts section')].map(node => node.getBoundingClientRect());
      const history = document.querySelector('.admin-user-detail__history').parentElement;
      const details = history.querySelector('details');
      const initialDisclosure = details.open;
      details.querySelector('summary').click();
      const expandedDisclosure = details.open && details.querySelector('code').offsetHeight > 0;
      details.querySelector('summary').click();
      if (history.scrollWidth > history.clientWidth) history.scrollLeft = history.scrollWidth;
      const historyScroll = history.scrollLeft > 0;
      history.scrollLeft = 0;
      const form = document.querySelector('.admin-user-detail__reset form');
      form.requestSubmit();
      const dialog = document.querySelector('[data-confirm-dialog]');
      const confirmation = dialog.open;
      dialog.querySelector('[data-confirm-cancel]').click();
      return {
        title, viewport: window.innerWidth, contentWidth: root.clientWidth, pageFits: root.scrollWidth === root.clientWidth, tablesSideBySide: facts[0].top === facts[1].top,
        historyFits: history.scrollWidth === history.clientWidth, historyScroll,
        initialDisclosure, expandedDisclosure, confirmation, cancelled: !dialog.open && !form.dataset.submitting,
        backVerified: document.querySelector('.back-link').hash.startsWith('#admin-row-')
      };
    })()`);
    assert.equal(state.title, 'Khách hàng Fixture');
    assert.equal(state.viewport, width);
    assert.ok(state.pageFits && state.expandedDisclosure && state.confirmation && state.cancelled && state.backVerified);
    assert.equal(state.initialDisclosure, false);
    assert.equal(state.tablesSideBySide, width >= 768);
    assert.equal(state.historyFits, width >= 768);
    assert.equal(state.historyScroll, width === 375);
    await evaluate("document.querySelector('.admin-user-detail__reset form').reset(); document.activeElement.blur(); window.scrollTo(0, 0)");
    const metrics = await cdp('Page.getLayoutMetrics');
    const height = Math.ceil(metrics.cssContentSize.height);
    await cdp('Emulation.setDeviceMetricsOverride', { width, height, deviceScaleFactor: 1, mobile: false });
    const shot = await cdp('Page.captureScreenshot', {
      format: 'png', captureBeyondViewport: true,
      clip: { x: 0, y: 0, width, height, scale: 1 }
    });
    await writeFile(join(evidence, 'chi-tiet-' + width + '.png'), Buffer.from(shot.data, 'base64'));
    results.push(state);
  }
  await writeFile(join(checks, 'responsive.json'), JSON.stringify(results, null, 2) + '\n');
} finally {
  ws?.close();
  chrome.kill();
}
