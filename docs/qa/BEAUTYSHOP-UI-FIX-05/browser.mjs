import { spawn } from 'node:child_process';
import { randomUUID } from 'node:crypto';
import { mkdirSync, writeFileSync } from 'node:fs';
import { resolve } from 'node:path';

const base = 'http://127.0.0.1:18106';
const debug = 'http://127.0.0.1:9365';
const profile = resolve('target', 'ui-fix-05-edge-' + randomUUID());
const shotDir = resolve('docs/ui/screenshots/BEAUTYSHOP-UI-FIX-05');
const qaDir = resolve('docs/qa/BEAUTYSHOP-UI-FIX-05');
mkdirSync(shotDir, { recursive: true });
mkdirSync(qaDir, { recursive: true });
await fetch(base + '/login');
const browser = spawn(process.env.UI_FIX_EDGE, [
  '--headless=new', '--remote-debugging-port=9365', '--user-data-dir=' + profile,
  '--no-first-run', '--disable-background-networking', '--disable-sync', 'about:blank'
], { stdio: 'ignore', windowsHide: true });
const sleep = ms => new Promise(r => setTimeout(r, ms));
const results = [];
function check(name, value) {
  results.push({ name, result: value ? 'PASS' : 'FAIL' });
  if (!value) throw new Error(name);
}
async function until(fn, label, attempts = 100) {
  for (let i = 0; i < attempts; i++) {
    try { const value = await fn(); if (value) return value; } catch {}
    await sleep(150);
  }
  throw new Error('Timed out: ' + label);
}
let ws;
try {
  const target = await until(async () => (await (await fetch(debug + '/json/list')).json()).find(x => x.type === 'page'), 'Chrome startup');
  ws = new WebSocket(target.webSocketDebuggerUrl);
  await new Promise((resolve, reject) => { ws.onopen = resolve; ws.onerror = reject; });
  let id = 0;
  const pending = new Map();
  const issues = [];
  ws.onmessage = e => {
    const msg = JSON.parse(e.data);
    if (msg.method === 'Runtime.exceptionThrown') issues.push(msg.params.exceptionDetails.text);
    if (!pending.has(msg.id)) return;
    const { resolve, reject } = pending.get(msg.id);
    pending.delete(msg.id);
    if (msg.error) reject(new Error(msg.error.message));
    else resolve(msg.result);
  };
  function send(method, params = {}) {
    return new Promise((resolve, reject) => {
      pending.set(++id, { resolve, reject });
      ws.send(JSON.stringify({ id, method, params }));
    });
  }
  async function ev(expression) {
    const value = await send('Runtime.evaluate', { expression, returnByValue: true, awaitPromise: true });
    if (value.exceptionDetails) throw new Error('Browser expression failed');
    return value.result.value;
  }
  async function go(path, selector) {
    await send('Page.navigate', { url: base + path });
    await until(() => ev('location.pathname === ' + JSON.stringify(path) +
      ' && document.readyState === "complete" && !!document.querySelector(' + JSON.stringify(selector) + ')'), path);
  }
  await send('Page.enable');
  await send('Runtime.enable');
  await send('Network.enable');
  async function login(username, selector) {
    await send('Network.clearBrowserCookies');
    await go('/login', '#username');
    await ev(`document.querySelector('#username').value = ${JSON.stringify(username)};
      document.querySelector('#password').value = ${JSON.stringify(process.env.UI_FIX_BROWSER_PASS)};
      document.querySelector('form[action="/login"]').requestSubmit(); true`);
    await until(() => ev('location.pathname !== "/login" && document.readyState === "complete"'), selector);
  }
  async function viewport(width) {
    await send('Emulation.setDeviceMetricsOverride', { width, height: 850, deviceScaleFactor: 1, mobile: false });
  }
  async function checkPage(path, selector, width, image) {
    await go(path, selector);
    check(path + ' ' + width + ' no page overflow', await ev('document.documentElement.scrollWidth <= innerWidth + 1'));
    check(path + ' ' + width + ' visible heading', await ev('document.querySelector("main h1").getBoundingClientRect().width > 0'));
    if (image) {
      const shot = await send('Page.captureScreenshot', { format: 'webp', quality: 78 });
      writeFileSync(resolve(shotDir, image + '-' + width + '.webp'), Buffer.from(shot.data, 'base64'));
    }
  }
  const returnId = process.env.UI_FIX_RETURN_ID;
  await login(process.env.UI_FIX_ADMIN, 'admin login');
  for (const width of [1440, 768, 390]) {
    await viewport(width);
    await checkPage('/admin/support', '.support-rooms', width, width === 390 ? 'support-inbox' : null);
    await checkPage('/admin/support/' + returnId, '[data-support-room]', width, width !== 768 ? 'support-room' : null);
    check('room inbox layout ' + width, await ev(`(getComputedStyle(document.querySelector('.support-inbox')).display === 'none') === ${width === 390}`));
    await checkPage('/admin/returns/' + returnId, '#return-items', width, width === 1440 ? 'admin-return' : null);
  }
  await login(process.env.UI_FIX_CUSTOMER, 'customer login');
  for (const width of [1440, 768, 390]) {
    await viewport(width);
    await checkPage('/account/returns/' + returnId, '#return-items', width, width === 390 ? 'customer-return' : null);
    await checkPage('/checkout', '#voucher', width, width !== 768 ? 'checkout' : null);
    check('checkout controls ' + width, await ev(`(() => {
      const input = document.querySelector('#voucher').getBoundingClientRect();
      const button = document.querySelector('.checkout-voucher-field button').getBoundingClientRect();
      return !document.querySelector('[name=ship]') && Math.abs(input.top - button.top) <= 1
        && Math.abs(input.height - button.height) <= 1 && input.right <= button.left;
    })()`));
    await checkPage('/chat', '#cauHoi', width, width !== 768 ? 'chat' : null);
  }
  await go('/account/support/' + returnId, '[data-support-room]');
  await until(() => ev('document.querySelector("[data-support-status]").textContent.includes("trực tiếp")'), 'support socket');
  const message = 'QA ' + randomUUID();
  await ev(`document.querySelector('#support-text').value = ${JSON.stringify(message)};
    const form = document.querySelector('[data-support-form]');
    form.requestSubmit(); form.requestSubmit(); true`);
  const messageCount = `Array.from(document.querySelectorAll('.support-feed p')).filter(p => p.textContent === ${JSON.stringify(message)}).length`;
  await until(() => ev(messageCount), 'customer support send');
  await go('/account/support/' + returnId, '[data-support-room]');
  await until(() => ev(messageCount), 'persisted support message');
  check('support message sent once and restored', await ev(messageCount) === 1);
  await go('/chat', '#cauHoi');
  await ev(`document.querySelector('#cauHoi').value = 'COD'; document.querySelector('[data-chat-form]').requestSubmit(); true`);
  await until(() => ev('!!document.querySelector("[data-chat-answer]")'), 'chat reply');
  check('successful chat clears textarea', await ev(`document.querySelector('#cauHoi').value === ''
    && document.querySelector('.chat-message--user').textContent.includes('COD')`));
  await ev(`document.querySelector('.chat-reset').requestSubmit(); true`);
  await until(() => ev('document.readyState === "complete" && !document.querySelector("[data-chat-answer]")'), 'chat reset');
  check('chat reset cleared conversation', await ev('document.querySelector("#cauHoi").value === ""'));
  await login(process.env.UI_FIX_ADMIN, 'admin login after customer send');
  await go('/admin/support/' + returnId, '[data-support-room]');
  await until(() => ev(messageCount), 'admin receives support message');
  check('admin sees the customer message in the selected room', await ev(messageCount) === 1);
  check('browser JS errors', issues.length === 0);
} catch (error) {
  console.error(error.message);
  process.exitCode = 1;
} finally {
  writeFileSync(resolve(qaDir, 'browser.json'), JSON.stringify(results, null, 2) + '\n');
  ws?.close();
  browser.kill();
}
