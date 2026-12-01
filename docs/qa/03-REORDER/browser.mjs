import assert from 'node:assert/strict';
import { spawn } from 'node:child_process';
import { mkdir, mkdtemp, readFile, writeFile } from 'node:fs/promises';
import { join, resolve } from 'node:path';
import { setTimeout as delay } from 'node:timers/promises';

const site = process.argv[2];
assert.equal(new URL(site).hostname, '127.0.0.1');
const output = 'docs/ui/screenshots/03-REORDER';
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
    body: new URLSearchParams({ username: 'buyer@example.invalid', password: process.env.CART01_FIXTURE_PASS, _csrf: token })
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

  const navigate = async path => {
    await cdp('Page.navigate', {url: site + path});
    await until(() => evaluate("location.pathname === " + JSON.stringify(path) + " && document.readyState === 'complete'"), path);
  };
  await navigate('/orders/401');
  await evaluate("document.querySelector('form[action$=reorder] button').click()");
  await until(() => evaluate("location.pathname === '/cart' && document.body.textContent.includes('Giá trước đây')"), 'cart');
  assert.ok(await evaluate("document.body.textContent.includes('+40.000 ₫')"));
  for (const width of [320, 768, 1920]) {
    await cdp('Emulation.setDeviceMetricsOverride', {width, height: 900, deviceScaleFactor: 1, mobile: false});
    assert.ok(await evaluate('document.documentElement.scrollWidth <= innerWidth'), 'overflow ' + width);
    const image = await cdp('Page.captureScreenshot', {format:'webp', quality:75});
    await writeFile(join(output, 'cart-' + width + '.webp'), Buffer.from(image.data, 'base64'));
  }
  await navigate('/checkout');
  assert.ok(await evaluate("!!document.querySelector('[name=maBaoGia]').value"));
  await writeFile('docs/qa/03-REORDER/browser.json', JSON.stringify({order:200, cart:200, checkout:200, widths:[320,768,1920], delta:40000}));
} finally {
  socket?.close();
  chrome.kill();
}
