import assert from 'node:assert/strict';
import { spawn } from 'node:child_process';
import { mkdir, readFile, writeFile } from 'node:fs/promises';
import path from 'node:path';

const [base, scratch, executable] = process.argv.slice(2);
assert.equal(new URL(base).hostname, '127.0.0.1');
const profile = path.join(scratch, 'chrome');
const chrome = spawn(executable, [
  '--headless', '--remote-debugging-port=0', '--no-first-run', '--disable-extensions',
  '--disable-background-networking', '--user-data-dir=' + profile, 'about:blank',
], { windowsHide: true, stdio: 'ignore' });
const checks = [];
let socket;

async function until(check, timeout = 15000) {
  const deadline = Date.now() + timeout;
  for (;;) {
    try { return await check(); }
    catch (error) {
      if (Date.now() >= deadline) throw error;
      await new Promise(resolve => setTimeout(resolve, 100));
    }
  }
}

try {
  const port = await until(async () => (await readFile(path.join(profile, 'DevToolsActivePort'), 'utf8')).split('\n')[0]);
  const { Browser, webSocketDebuggerUrl } = await (await fetch(`http://127.0.0.1:${port}/json/version`)).json();
  socket = new WebSocket(webSocketDebuggerUrl);
  await new Promise((resolve, reject) => {
    socket.addEventListener('open', resolve, { once: true });
    socket.addEventListener('error', reject, { once: true });
  });
  let sequence = 0;
  const pending = new Map();
  socket.addEventListener('message', event => {
    const { id, result, error } = JSON.parse(event.data);
    pending.get(id)?.(error, result);
  });
  function call(method, params = {}, sessionId, timeout = 15000) {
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
      socket.send(JSON.stringify({ id, method, params, sessionId }));
    });
  }
  async function tab(route = '') {
    const { targetId } = await call('Target.createTarget', { url: 'about:blank' });
    const { sessionId } = await call('Target.attachToTarget', { targetId, flatten: true });
    await call('Network.enable', {}, sessionId);
    await call('Network.setBlockedURLs', {
      urlPatterns: [{ urlPattern: base + '/*', block: false }, { urlPattern: 'http*://*', block: true }],
    }, sessionId);
    if (route) await go(sessionId, route);
    return sessionId;
  }
  async function evalAt(id, expression) {
    const result = await call('Runtime.evaluate', { expression, returnByValue: true, awaitPromise: true }, id);
    assert.ok(!result.exceptionDetails, 'Biểu thức kiểm thử trình duyệt bị lỗi');
    return result.result.value;
  }
  async function ready(id, route) {
    await until(async () => assert.equal(await evalAt(id, 'location.pathname + "|" + document.readyState'), `${route}|complete`), 30000);
  }
  async function go(id, route) {
    const navigation = await call('Page.navigate', { url: base + route }, id, 45000);
    assert.ok(!navigation.errorText, navigation.errorText);
    await ready(id, route);
  }
  async function badge(id, expected) {
    await until(async () => assert.deepEqual(await evalAt(id, `(() => {
      const b = document.querySelector('[data-wishlist-badge]');
      return b && [b.textContent, getComputedStyle(b).display === 'none', b.closest('a').getAttribute('aria-label')];
    })()`), expected === null ? null : [String(expected), expected === 0, `${expected} sản phẩm yêu thích`]));
  }
  async function login(id, account) {
    const email = process.env[`WISH03_FIXTURE_${account.toUpperCase()}`];
    assert.ok(email && process.env.WISH03_FIXTURE_PASS, 'Thiếu thông tin đăng nhập tạm thời của fixture');
    await evalAt(id, `(() => {
      const form = document.querySelector('form[action="/login"]');
      form.elements.username.value = ${JSON.stringify(email)};
      form.elements.password.value = ${JSON.stringify(process.env.WISH03_FIXTURE_PASS)};
      setTimeout(() => form.requestSubmit(), 0);
      return true;
    })()`);
    await until(async () => assert.ok(await evalAt(id, 'location.pathname !== "/login" && document.readyState === "complete"')));
  }
  const submit = (id, product) => evalAt(id, `document.querySelector('form[data-wishlist-id="${product}"]').requestSubmit()`);

  const a = await tab('/products');
  await badge(a, null);
  assert.equal(await evalAt(a, `document.querySelector('.header-utilities a[href="/account/wishlist"]') !== null`), true);
  await evalAt(a, `setTimeout(() => document.querySelector('.header-utilities a[href="/account/wishlist"]').click(), 0); true`);
  await ready(a, '/login');
  await login(a, 'a');
  await ready(a, '/account/wishlist');
  await badge(a, 0);
  await go(a, '/products');
  await submit(a, 1);
  await badge(a, 1);
  await submit(a, 2);
  await badge(a, 2);
  await evalAt(a, 'window.beforeQaReload = true');
  await call('Page.reload', {}, a);
  await ready(a, '/products');
  await until(async () => assert.equal(await evalAt(a, 'typeof beforeQaReload'), 'undefined'));
  await badge(a, 2);
  checks.push('Guest login flow, owner A, add 0→1→2 and reload');

  const screenshots = 'docs/ui/screenshots/WISH-03';
  await mkdir(screenshots, { recursive: true });
  for (const width of [1440, 390]) {
    await call('Emulation.setDeviceMetricsOverride', { width, height: 900, deviceScaleFactor: 1, mobile: false }, a);
    const layout = await evalAt(a, `(() => {
      const badges = ['[data-wishlist-badge]', '[data-cart-link] .cart-count', '#notify-unread'].map(s => document.querySelector(s));
      const boxes = badges.map(b => b.getBoundingClientRect());
      const overlaps = (x, y) => x.left < y.right && y.left < x.right && x.top < y.bottom && y.top < x.bottom;
      return {
        counts: badges.map(b => b.textContent),
        fits: boxes.every(b => b.width > 0 && b.height > 0 && b.left >= 0 && b.right <= innerWidth),
        overlaps: boxes.some((b, i) => boxes.slice(i + 1).some(c => overlaps(b, c))),
        width: innerWidth,
      };
    })()`);
    assert.deepEqual(layout, { counts: ['2', '3', '1'], fits: true, overlaps: false, width });
    const height = await evalAt(a, `Math.ceil(document.querySelector('header').getBoundingClientRect().bottom)`);
    const { data } = await call('Page.captureScreenshot', {
      format: 'webp', quality: 80, clip: { x: 0, y: 0, width, height, scale: 1 },
    }, a);
    await writeFile(`${screenshots}/header-${width}.webp`, Buffer.from(data, 'base64'));
    checks.push(`Header fits at ${width}px with wishlist, cart and notification badges visible`);
  }

  const second = await tab('/cart');
  await badge(second, 2);
  await call('Page.bringToFront', {}, a);
  // Exercise the BroadcastChannel path for two visible windows without triggering focus on the receiver.
  await evalAt(second, `Object.defineProperty(document, 'hidden', { configurable: true, get: () => false }); true`);
  await submit(a, 1);
  await badge(a, 1);
  await badge(second, 1);
  await evalAt(second, 'delete document.hidden');
  await submit(a, 2);
  await badge(a, 0);
  await call('Page.bringToFront', {}, second);
  await badge(second, 0);
  await call('Page.bringToFront', {}, a);
  checks.push('Remove 2→1→0 and sync a header-only tab through BroadcastChannel and focus');

  await evalAt(a, `(() => {
    const original = window.fetch;
    window.qaPosts = 0;
    window.fetch = async (url, options) => {
      if (options?.method !== 'POST') return original(url, options);
      window.qaPosts++;
      const response = await original(url, options);
      if (new URL(url).pathname.endsWith('/1')) await new Promise(resolve => { window.qaReleaseFirst = resolve; });
      return response;
    };
    document.querySelector('form[data-wishlist-id="1"]').requestSubmit();
    document.querySelector('form[data-wishlist-id="1"]').requestSubmit();
  })()`);
  await until(async () => assert.equal(await evalAt(a, 'typeof qaReleaseFirst'), 'function'));
  await submit(a, 2);
  await until(async () => assert.equal(await evalAt(a, `document.querySelector('form[data-wishlist-id="2"] button').getAttribute('aria-pressed')`), 'true'));
  await evalAt(a, 'qaReleaseFirst()');
  await badge(a, 2);
  assert.equal(await evalAt(a, 'qaPosts'), 2);
  checks.push('Rapid duplicate submit produces one POST and out-of-order success responses converge to 2');

  await evalAt(a, `document.querySelector('form[data-wishlist-id="1"] [name="_csrf"]').value = 'invalid'`);
  await submit(a, 1);
  await until(async () => assert.match(await evalAt(a, `document.querySelector('[data-wishlist-feedback]').textContent`), /Chưa thể xác nhận/));
  await badge(a, 2);
  checks.push('CSRF 403 preserves confirmed count');

  await go(a, '/products');
  await evalAt(a, `(() => {
    const original = window.fetch;
    window.fetch = async (url, options) => {
      const response = await original(url, options);
      if (options?.method === 'POST') throw new TypeError('QA drops the response after commit');
      return response;
    };
  })()`);
  await submit(a, 1);
  await badge(a, 1);
  assert.match(await evalAt(a, `document.querySelector('[data-wishlist-feedback]').textContent`), /Đã đọc lại trạng thái/);
  checks.push('Lost POST response reconciles confirmed heart state and count');

  await evalAt(a, `setTimeout(() => document.querySelector('.header-utilities form[action="/logout"]').requestSubmit(), 0); true`);
  await ready(a, '/');
  await badge(a, null);
  await call('Page.bringToFront', {}, second);
  await until(async () => assert.equal(await evalAt(second, `document.querySelector('[data-wishlist-badge]').hidden`), true));
  await call('Page.bringToFront', {}, a);
  await go(a, '/login');
  await login(a, 'b');
  await badge(a, 0);
  checks.push('Logout hides prior count in both tabs and account B starts with 0');

  await writeFile('docs/qa/WISH-03/browser-results.json', JSON.stringify({ browser: Browser, checks }, null, 2) + '\n');
  for (const check of checks) console.log('PASS ' + check);
} finally {
  socket?.close();
  chrome.kill();
}
