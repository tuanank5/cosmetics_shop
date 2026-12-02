import assert from 'node:assert/strict';
import { spawn } from 'node:child_process';
import { mkdir, readFile, writeFile } from 'node:fs/promises';
import path from 'node:path';

const [base, scratch, executable] = process.argv.slice(2);
assert.equal(new URL(base).hostname, '127.0.0.1');
const profile = path.join(scratch, 'chrome');
const chrome = spawn(executable, ['--headless', '--remote-debugging-port=0', '--no-first-run', '--disable-extensions',
  '--disable-background-networking', `--user-data-dir=${profile}`, 'about:blank'], { windowsHide: true, stdio: 'ignore' });
const checks = [];
let socket;

async function until(check, timeout = 25000) {
  const deadline = Date.now() + timeout;
  for (;;) {
    try { return await check(); }
    catch (failure) {
      if (Date.now() >= deadline) throw failure;
      await new Promise(resolve => setTimeout(resolve, 140));
    }
  }
}

try {
  const port = await until(async () => (await readFile(path.join(profile, 'DevToolsActivePort'), 'utf8')).split('\n')[0]);
  const devtools = `http://127.0.0.1:${port}`;
  const { Browser } = await (await fetch(`${devtools}/json/version`)).json();
  const [tab] = (await (await fetch(`${devtools}/json/list`)).json()).filter(target => target.type === 'page');
  socket = new WebSocket(tab.webSocketDebuggerUrl);
  await new Promise((resolve, reject) => {
    socket.addEventListener('open', resolve, { once: true });
    socket.addEventListener('error', reject, { once: true });
  });
  let sequence = 0;
  const pending = new Map();
  const sends = [];
  socket.addEventListener('message', event => {
    const msg = JSON.parse(event.data);
    pending.get(msg.id)?.(msg.error, msg.result);
    if (msg.method === 'Network.responseReceived' && msg.params.response.url.startsWith(`${base}/analytics/events/`)) {
      sends.push(msg.params.response.status);
    }
  });
  function call(method, params = {}, timeout = 20000) {
    const id = ++sequence;
    return new Promise((resolve, reject) => {
      const timer = setTimeout(() => {
        pending.delete(id);
        reject(new Error(`${method} timed out`));
      }, timeout);
      pending.set(id, (error, result) => {
        clearTimeout(timer);
        pending.delete(id);
        if (error) reject(new Error(`${method}: ${error.message}`));
        else resolve(result);
      });
      socket.send(JSON.stringify({ id, method, params }));
    });
  }
  async function evaluate(expression) {
    const result = await call('Runtime.evaluate', { expression, returnByValue: true, awaitPromise: true });
    assert.ok(!result.exceptionDetails, 'Browser check could not evaluate its assertion');
    return result.result.value;
  }
  async function ready(route) {
    await until(async () => assert.equal(await evaluate('location.pathname + "|" + document.readyState'), `${route}|complete`));
  }
  async function go(route) {
    const result = await call('Page.navigate', { url: base + route }, 50000);
    assert.ok(!result.errorText, result.errorText);
    await ready(route.split('?')[0]);
  }
  async function submit(selector, route, buttonSelector) {
    await evaluate(`(() => {
      const form = document.querySelector(${JSON.stringify(selector)});
      const button = ${buttonSelector ? `form.querySelector(${JSON.stringify(buttonSelector)})` : 'undefined'};
      window.trackQaBeforeSubmit = true;
      setTimeout(() => form.requestSubmit(button), 0);
      return true;
    })()`);
    await ready(route);
    await until(async () => assert.equal(await evaluate('typeof trackQaBeforeSubmit'), 'undefined'));
  }
  async function login() {
    await go('/login');
    const email = process.env.TRACK04_FIXTURE_ADMIN;
    const password = process.env.TRACK04_FIXTURE_PASS;
    assert.ok(email && password, 'Missing generated browser fixture credentials');
    await evaluate(`(() => {
      const form = document.querySelector('form[action="/login"]');
      form.elements.username.value = ${JSON.stringify(email)};
      form.elements.password.value = ${JSON.stringify(password)};
      setTimeout(() => form.requestSubmit(), 0);
      return true;
    })()`);
    await until(async () => assert.ok(await evaluate('location.pathname !== "/login" && document.readyState === "complete"')));
  }
  async function viewport(width) {
    await call('Emulation.setDeviceMetricsOverride', { width, height: 900, deviceScaleFactor: 1, mobile: false });
    await until(async () => assert.equal(await evaluate('innerWidth'), width));
  }
  const screenshots = 'docs/ui/screenshots/TRACK-04';
  await mkdir(screenshots, { recursive: true });
  async function capture(name) {
    const { data } = await call('Page.captureScreenshot', { format: 'webp', quality: 78 });
    await writeFile(`${screenshots}/${name}.webp`, Buffer.from(data, 'base64'));
  }

  await call('Network.enable');
  await call('Network.setBlockedURLs', { urlPatterns: [
    { urlPattern: base + '/*', block: false }, { urlPattern: 'http*://*', block: true },
  ] });
  await go('/products');
  for (const width of [1440, 390]) {
    await viewport(width);
    assert.equal(await evaluate(`(() => {
      const notice = document.querySelector('.analytics-notice');
      const bounds = notice.getBoundingClientRect();
      return bounds.left >= 0 && bounds.right <= innerWidth && bounds.top >= 0 && bounds.bottom <= innerHeight
        && notice.querySelectorAll('button').length === 2 && !document.querySelector('[data-analytics-widgets]');
    })()`), true);
    await capture(`consent-${width}`);
  }
  assert.deepEqual(sends, []);
  await submit('.analytics-notice form', '/analytics/privacy', 'button[value="off"]');
  await go('/products');
  assert.equal(await evaluate(`!!document.querySelector('.analytics-notice,[data-analytics-widgets]')`), false);
  checks.push('Consent choices are visible at 1440px and 390px, with no collection script before consent or after refusal');

  await go('/analytics/privacy');
  await submit('#analytics form', '/analytics/privacy', 'button[value="on"]');
  await go('/products/serum-fixture');
  assert.equal(await evaluate(`!!document.querySelector('[data-analytics-widgets]')`), true);
  await evaluate(`document.querySelector('.assistant-launch').click()`);
  await until(() => assert.ok(sends.includes(202)));
  checks.push('Guest can opt in from privacy settings and opening an assistant emits a first-party signal');

  await login();
  await until(async () => {
    await go('/admin/analytics');
    assert.ok(await evaluate(`document.querySelector('[data-analytics-daily]')?.tBodies[0].rows.length > 0`));
  });
  assert.equal(await evaluate(`document.querySelector('[data-analytics-funnel]') !== null && document.body.textContent.includes('Serum fixture')`), true);
  for (const width of [1440, 390]) {
    await viewport(width);
    assert.equal(await evaluate('document.documentElement.scrollWidth <= innerWidth'), true);
    await capture(`dashboard-${width}`);
  }
  checks.push('Admin can read daily counts, a funnel and top products at 1440px and 390px');

  await submit('.header-utilities form[action="/logout"]', '/');
  await go('/analytics/privacy');
  await submit('#analytics form', '/analytics/privacy', 'button[value="off"]');
  await go('/products');
  assert.equal(await evaluate(`!!document.querySelector('.analytics-notice,[data-analytics-widgets]')`), false);
  await login();
  await go('/admin/analytics');
  assert.equal(await evaluate(`document.body.textContent.includes('Chưa có dữ liệu đo lường trong kỳ.')`), true);
  checks.push('Withdrawal removes the browser’s existing events and Admin sees the empty state');

  await writeFile('docs/qa/TRACK-04/browser-results.json', JSON.stringify({ browser: Browser, checks }, null, 2) + '\n');
  for (const check of checks) console.log('PASS ' + check);
} finally {
  socket?.close();
  chrome.kill();
}
