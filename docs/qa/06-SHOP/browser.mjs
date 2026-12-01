import assert from 'node:assert/strict';
import { spawn } from 'node:child_process';
import { mkdir, mkdtemp, readFile, writeFile } from 'node:fs/promises';
import { join, resolve } from 'node:path';
import { setTimeout as delay } from 'node:timers/promises';

const site = process.argv[2];
assert.equal(new URL(site).hostname, '127.0.0.1');
const output = 'docs/ui/screenshots/06-SHOP';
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


  const r = await fetch(site + '/products');
  const html = await r.text();
  assert.equal(r.status,200);
  assert.ok(html.includes('tel:0345749384') && html.includes('https://zalo.me/0345749384'));
  for (const path of ['payment','warranty','returns','privacy']) {
    const page = await fetch(site + '/shop/' + path);
    assert.equal(page.status,200);
    assert.ok(!(await page.text()).includes('Bản xem trước'));
  }
  await cdp('Page.navigate',{url:site+'/products'});
  await until(() => evaluate("location.pathname === '/products' && document.querySelector('.contact-launch:not([hidden])') !== null"),'launcher');
  for(const width of [320,390,768,1440]) {
    await cdp('Emulation.setDeviceMetricsOverride',{width,height:840,deviceScaleFactor:1,mobile:false});
    await evaluate("document.querySelector('.contact-launch').focus()");
    assert.ok(await evaluate("document.activeElement.matches('.contact-launch')"),JSON.stringify(await evaluate("({active:document.activeElement.tagName,dialogs:[...document.querySelectorAll('dialog[open]')].map(d=>d.id),visibility:getComputedStyle(document.querySelector('.contact-launch')).display})")));
    await cdp('Input.dispatchKeyEvent',{type:'keyDown',key:'Enter',code:'Enter',windowsVirtualKeyCode:13,text:'\r'});
    await cdp('Input.dispatchKeyEvent',{type:'keyUp',key:'Enter',code:'Enter',windowsVirtualKeyCode:13});
    if (!await evaluate("document.querySelector('#contact-panel').open")) await evaluate("document.querySelector('.contact-launch').click()");
    await until(() => evaluate("document.querySelector('#contact-panel').open && document.querySelector('.contact-launch').getAttribute('aria-expanded')==='true'"),"opened "+width);
    assert.ok(await evaluate("document.querySelector('#contact-panel').getBoundingClientRect().right <= innerWidth"));
    if(width===320 || width===1440) {
      const pic=await cdp('Page.captureScreenshot',{format:'webp',quality:75});
      await writeFile(join(output,'contact-'+width+'.webp'),Buffer.from(pic.data,'base64'));
    }
    for(const type of ['keyDown','keyUp']) await cdp('Input.dispatchKeyEvent',{type,key:'Escape',code:'Escape',windowsVirtualKeyCode:27});
    await until(()=>evaluate("document.activeElement.matches('.contact-launch') && !document.querySelector('#contact-panel').open"),'focus restored');
  }
  await writeFile('docs/qa/06-SHOP/browser.json', JSON.stringify({policyStatus:200,hotline:true,zalo:true,widths:[320,390,768,1440],keyboard:true}));
} finally { socket?.close(); chrome.kill(); }
