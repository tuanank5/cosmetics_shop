import assert from 'node:assert/strict';
import { spawn } from 'node:child_process';
import { mkdir, mkdtemp, readFile, writeFile } from 'node:fs/promises';
import { join, resolve } from 'node:path';
import { setTimeout as delay } from 'node:timers/promises';

const site = process.argv[2];
assert.equal(new URL(site).hostname, '127.0.0.1');
const output = 'docs/ui/screenshots/05-AI-CHATBOX';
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

  async function loginAs(account) {
  const login = await fetch(site + '/login');
  const token = (await login.text()).match(/name="_csrf" value="([^"]+)"/)?.[1];
  assert.ok(token);
  const auth = await fetch(site + '/login', {
    method: 'POST', redirect: 'manual', headers: { cookie: session(login) },
    body: new URLSearchParams({ username: account, password: process.env.CART01_FIXTURE_PASS, _csrf: token })
  });
  assert.equal(auth.status, 302);
  const authorized = session(auth);
  assert.ok(authorized && !auth.headers.get('location').includes('/login?error'));

    await cdp('Network.setCookie', {name:'JSESSIONID', value:authorized.slice('JSESSIONID='.length), url:site, httpOnly:true});
  }

  const widths = [320,360,390,768,1280,1440];
  const results = [];
  const selector = '.assistant-product[data-product-id="1"]';
  async function navigate(path) {
    const url = site + path;
    await cdp('Page.navigate',{url});
    await until(() => evaluate("location.href === " + JSON.stringify(url) + " && document.readyState === 'complete'"),path);
  }
  async function snap(name) {
    const pic = await cdp('Page.captureScreenshot',{format:'webp',quality:76});
    await writeFile(join(output,name + '.webp'),Buffer.from(pic.data,'base64'));
  }
  async function key(key,code,keyCode) {
    for (const type of ['keyDown','keyUp']) await cdp('Input.dispatchKeyEvent',{type,key,code,windowsVirtualKeyCode:keyCode});
  }
  for (const role of ['guest','buyer','admin']) {
    if (role !== 'guest') await loginAs(role + '@example.invalid');
    await navigate('/products?qaRole='+role);
    await evaluate("document.querySelector('.assistant-launch').focus()");
    await key('Enter','Enter',13);
    try {
      await until(() => evaluate("document.activeElement.id === 'assistant-question'"),role+' focus');
    } catch (error) {
      console.log(await evaluate("({path:location.pathname,focus:document.activeElement.tagName,open:document.querySelector('#assistant-panel')?.open})"));
      throw error;
    }
    await evaluate("document.querySelector('#assistant-question').value='Fixture Serum'");
    await key('Enter','Enter',13);
    await until(() => evaluate("!!document.querySelector('#assistant-panel " + selector + "')"),role+' product');
    const state = await evaluate(`(() => {
      const card=document.querySelector('#assistant-panel ${selector}');
      const link=card.querySelector('a'),image=card.querySelector('img');
      return {text:card.textContent, url:link.pathname + link.search,image:image.getAttribute('src'),
        loaded:image.complete && image.naturalWidth>0, canAdd:!!card.querySelector('form'), count:document.querySelectorAll('#assistant-panel .assistant-product').length};
    })()`);
    assert.ok(state.text.includes('100.000 ₫') && state.text.includes('FIXTURE-A') && state.text.includes('Còn hàng'));
    assert.equal(state.url,'/products/fixture-a?variant=1');
    assert.equal(state.image,'/product-images/DEMO-026-B/main.png');
    assert.equal(state.count,1);
    assert.ok(!state.text.includes('HIDDEN-QA'));
    assert.equal(state.canAdd,role !== 'admin');
    assert.equal((await fetch(site+state.url)).status,200);
    assert.equal((await fetch(site+state.image)).status,200);
    if (role === 'guest') {
      for(const width of widths) {
        await cdp('Emulation.setDeviceMetricsOverride',{width,height:850,deviceScaleFactor:1,mobile:false});
        assert.ok(await evaluate("document.querySelector('#assistant-panel').scrollWidth <= document.querySelector('#assistant-panel').clientWidth + 1"),'width '+width);
        if([320,390,1440].includes(width)) await snap('products-'+width);
      }
    }
    await key('Escape','Escape',27);
    assert.ok(await evaluate("document.activeElement.matches('.assistant-launch') && !document.querySelector('dialog#assistant-panel').open"));
    results.push({role,priceVnd:100000,id:1,url:state.url,image:state.image,canAdd:state.canAdd});
  }
  await navigate('/chat');
  await evaluate("document.querySelector('[data-chat-form] textarea').value='Fixture Serum';document.querySelector('[data-chat-form]').requestSubmit()");
  await until(() => evaluate("!!document.querySelector('[data-chat-answer] .assistant-product')"),'full page card');
  await snap('full-chat');
  const result = await evaluate(`(async () => {
    const f = document.querySelector('[data-chat-form]');
    const data = new FormData(f);
    data.set('cauHoi','Fixture Cream');
    const response = await fetch(f.action,{method:'POST',body:data});
    const doc = new DOMParser().parseFromString(await response.text(),'text/html');
    return doc.querySelector('.assistant-product[data-product-id="2"] img')?.getAttribute('src');
  })()`);
  assert.equal(result,'/img/brand/beautyshop-mark.svg');
  await navigate('/products?qaRole=retry');
  await evaluate("document.querySelector('.assistant-launch').click();document.querySelector('#assistant-question').value='Fixture Serum'");
  await cdp('Network.emulateNetworkConditions',{offline:true,latency:0,downloadThroughput:0,uploadThroughput:0});
  await evaluate("document.querySelector('.assistant-compose').requestSubmit()");
  await until(() => evaluate("!document.querySelector('[data-assistant-retry]').hidden"),'retry shown');
  await cdp('Network.emulateNetworkConditions',{offline:false,latency:0,downloadThroughput:-1,uploadThroughput:-1});
  await evaluate("document.querySelector('[data-assistant-retry]').click()");
  await until(() => evaluate("!!document.querySelector('#assistant-panel .assistant-product')"),'retry recovered');
  await writeFile('docs/qa/05-AI-CHATBOX/browser.json',JSON.stringify({widths,results,fullPage:true},null,2));
} finally {socket?.close();chrome.kill();}
