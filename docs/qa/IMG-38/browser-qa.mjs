// Real local Spring Boot pages in an isolated headless Chrome, using built-in CDP.
// No fixture HTML, library installation, database writes or existing browser profile.
import fs from 'node:fs';
import path from 'node:path';
import { spawn } from 'node:child_process';
import { fileURLToPath } from 'node:url';

const qa = path.dirname(fileURLToPath(import.meta.url));
const repo = path.resolve(qa, '../../..');
const runtime = path.join(qa, 'runtime');
const shots = path.join(repo, 'docs/ui/screenshots/IMG-38');
const base = process.argv[2] || 'http://127.0.0.1:18091';
const chrome = process.env.CHROME_EXE || 'C:/Program Files/Google/Chrome/Application/chrome.exe';
const inProcess = process.env.BS_CHROME_IN_PROCESS === '1';
fs.mkdirSync(runtime, { recursive: true }); fs.mkdirSync(shots, { recursive: true });
const stderr = fs.openSync(path.join(qa, 'chrome.log'), 'w');
const proc = spawn(chrome, ['--headless=new', '--disable-gpu', ...(inProcess ? ['--single-process', '--in-process-gpu', '--no-sandbox'] : []), '--no-first-run', '--no-default-browser-check',
  '--disable-extensions', '--disable-breakpad', '--disable-crash-reporter', '--remote-debugging-port=9348',
  `--user-data-dir=${path.join(runtime, inProcess ? 'chrome-in-process' : 'chrome')}`, `--disk-cache-dir=${path.join(runtime, inProcess ? 'cache-in-process' : 'cache')}`, 'about:blank'],
  { windowsHide: true, stdio: ['ignore', 'ignore', stderr], env: { ...process.env, TEMP: runtime, TMP: runtime } });
const sleep = ms => new Promise(r => setTimeout(r, ms));
const result = { base, checks: [], exceptions: [], consoleErrors: [], screenshots: [] };
let ws, id = 0, pending = new Map(), lastUrl;
const check = (name, pass, detail) => {
  result.checks.push({ name, pass: !!pass, detail });
  console.log(`${pass ? 'PASS' : 'FAIL'} ${name}`);
};
const send = (method, params = {}) => new Promise((resolve, reject) => {
  const key = ++id;
  const timer = setTimeout(() => { pending.delete(key); reject(new Error(`${method} timed out`)); }, 12000);
  pending.set(key, message => { clearTimeout(timer); message.error ? reject(new Error(message.error.message)) : resolve(message.result); });
  ws.send(JSON.stringify({ id: key, method, params }));
});
const ev = async expression => {
  const r = await send('Runtime.evaluate', { expression, returnByValue: true, awaitPromise: true });
  if (r.exceptionDetails) throw new Error(r.exceptionDetails.exception?.description || r.exceptionDetails.text);
  return r.result.value;
};
const go = async url => {
  await send('Page.navigate', { url: 'about:blank' }); await sleep(100);
  lastUrl = new URL(url, base).href;
  await send('Page.navigate', { url: lastUrl });
  for (let i = 0; i < 40; i++) {
    if (await ev(`location.href === ${JSON.stringify(lastUrl)} && document.readyState === 'complete'`)) break;
    await sleep(250);
  }
  await sleep(500);
};
const viewport = async (width, height, touch = false) => {
  await send('Emulation.setDeviceMetricsOverride', { width, height, deviceScaleFactor: 1, mobile: touch });
  await send('Emulation.setTouchEmulationEnabled', { enabled: touch });
};
const move = (x, y) => send('Input.dispatchMouseEvent', { type: 'mouseMoved', x, y });
const click = async selector => {
  const p = await ev(`(() => { const el=document.querySelector(${JSON.stringify(selector)}); const r=el.getBoundingClientRect(); return {x:r.x+r.width/2,y:r.y+r.height/2}; })()`);
  await move(p.x, p.y);
  await send('Input.dispatchMouseEvent', { type: 'mousePressed', x: p.x, y: p.y, button: 'left', clickCount: 1 });
  await send('Input.dispatchMouseEvent', { type: 'mouseReleased', x: p.x, y: p.y, button: 'left', clickCount: 1 });
};
const shot = async name => {
  const r = await send('Page.captureScreenshot', { format: 'webp', quality: 78 });
  const relative = `docs/ui/screenshots/IMG-38/${name}.webp`;
  fs.writeFileSync(path.join(repo, relative), Buffer.from(r.data, 'base64'));
  result.screenshots.push(relative);
};
const state = `(() => {
  const c=document.querySelector('[data-bs-product-3d]'); const s=c.querySelector('.bs-product-3d__surface');
  const m=c.querySelector('.bs-product-3d__media'); const a=c.querySelector('.bs-product-3d__accordion');
  const panels=[...c.querySelectorAll('.bs-product-3d__panel')]; const r=c.getBoundingClientRect();
  return {width:innerWidth, overflow:document.documentElement.scrollWidth>innerWidth,
    fine:matchMedia('(hover:hover) and (pointer:fine)').matches, tilt:c.classList.contains('is-tilting'),
    x:c.style.getPropertyValue('--bs-tilt-x'),y:c.style.getPropertyValue('--bs-tilt-y'),
    transform:getComputedStyle(s).transform,rootTransform:getComputedStyle(c).transform,
    rect:{x:r.x,y:r.y,width:r.width,height:r.height}, panels:panels.map(p=>({w:p.getBoundingClientRect().width,display:getComputedStyle(p).display})),
    light:getComputedStyle(m,'::after').opacity,mediaDepth:getComputedStyle(m).transform,
    image:c.querySelector('[data-catalog-image]')?.naturalWidth,
    title:!!c.querySelector('h3')?.textContent.trim(), price:!!c.querySelector('.money')?.textContent.trim(),
    badge:!!c.querySelector('.badge'),wishlist:!!c.querySelector('.product-wishlist'),ai:!!c.querySelector('.image-illustration-badge'),
    groupHidden:!!a?.hidden,fallback:!c.querySelector('[data-catalog-placeholder]').hidden};
})()`;
try {
  let version;
  for (let n = 0; n < 35; n++) {
    try { version = await (await fetch('http://127.0.0.1:9348/json/version', { signal: AbortSignal.timeout(500) })).json(); break; }
    catch { await sleep(200); }
  }
  if (!version) throw new Error('Headless Chrome did not expose its local debugging endpoint.');
  result.browser = version.Browser;
  const targets = await (await fetch('http://127.0.0.1:9348/json/list')).json();
  const target = targets.find(t => t.type === 'page');
  ws = new WebSocket(target.webSocketDebuggerUrl);
  await new Promise((resolve, reject) => { const timer=setTimeout(()=>reject(new Error('Chrome connection timed out')),8000); ws.onopen=()=>{clearTimeout(timer);resolve();}; ws.onerror=reject; });
  ws.onmessage = event => {
    const m = JSON.parse(event.data);
    if (m.id && pending.has(m.id)) { pending.get(m.id)(m); pending.delete(m.id); }
    if (m.method === 'Runtime.exceptionThrown') result.exceptions.push(m.params.exceptionDetails.exception?.description || m.params.exceptionDetails.text);
    if (m.method === 'Runtime.consoleAPICalled' && m.params.type === 'error') result.consoleErrors.push(m.params.args.map(a => a.value || a.description).join(' '));
  };
  await send('Page.enable'); await send('Runtime.enable'); await send('Network.enable');
  for (const width of [1440, 1280]) {
    await viewport(width, 900); await go('/products');
    await ev(`document.querySelector('[data-bs-product-3d]').scrollIntoView({block:'center'})`); await move(2, 2); await sleep(650);
    const before = await ev(state);
    check(`desktop ${width}: equal panels, real image and preserved metadata`, !before.overflow && before.fine && before.panels.length === 3 &&
      Math.max(...before.panels.map(p=>p.w))-Math.min(...before.panels.map(p=>p.w))<2 && before.image>0 && before.title && before.price && before.badge && before.wishlist && before.ai, before);
    if (width === 1440) await shot('3d-before-hover-1440');
    const point = await ev(`(() => {const r=document.querySelectorAll('.bs-product-3d__panel')[1].getBoundingClientRect();return{x:r.x+r.width/2,y:r.y+r.height*.42};})()`);
    await move(point.x, point.y); await sleep(850);
    const after = await ev(state);
    check(`desktop ${width}: hovered panel expands, bounded 3D tilt and gold light`, after.panels[1].w>before.panels[1].w*1.5 &&
      after.tilt && /matrix3d/.test(after.transform) && Math.abs(parseFloat(after.x))<=6 && Math.abs(parseFloat(after.y))<=6 && Number(after.light)>.9 &&
      after.rootTransform === 'none' && Math.abs(after.rect.y-before.rect.y)<1 && Math.abs(after.rect.height-before.rect.height)<1, after);
    if (width === 1440) await shot('3d-after-hover-1440');
    await move(2, 2); await sleep(650); const reset = await ev(state);
    check(`desktop ${width}: leave clears tilt and lighting`, !reset.tilt && !reset.x && !reset.y && Number(reset.light)===0, reset);
  }
  for (const [w,h] of [[768,1024],[390,844],[320,800]]) {
    await viewport(w,h,true); await go('/products'); const s=await ev(state);
    check(`touch ${w}: one complete image, no tilt or overflow`, !s.overflow && s.panels.filter(p=>p.display!=='none').length===1 && !s.tilt && s.transform==='none' && s.image>0 && s.wishlist,s);
    if(w===390 || w===768) await shot(`3d-touch-${w}`);
  }
  await viewport(1440,900); await go('/products');
  await send('Emulation.setEmulatedMedia',{features:[{name:'prefers-reduced-motion',value:'reduce'}]});
  const reduced=await ev(state);
  check('reduced motion: one full image and no transform',reduced.panels.filter(p=>p.display!=='none').length===1 && reduced.transform==='none' && !reduced.tilt,reduced);
  await send('Emulation.setEmulatedMedia',{features:[]});
  await send('Emulation.setScriptExecutionDisabled',{value:true});
  await go('/products'); const nojs=await ev(state);
  check('no JavaScript: real images, metadata, native controls and routes survive',nojs.image>0 && nojs.title && nojs.price && nojs.wishlist && !nojs.overflow,nojs);
  await send('Emulation.setScriptExecutionDisabled',{value:false});
  await go('/products');
  await ev(`document.querySelector('.bs-product-3d__choice').focus()`);
  await send('Input.dispatchKeyEvent',{type:'keyDown',key:'ArrowRight',code:'ArrowRight',windowsVirtualKeyCode:39});
  await send('Input.dispatchKeyEvent',{type:'keyUp',key:'ArrowRight',code:'ArrowRight',windowsVirtualKeyCode:39}); await sleep(650);
  const keyboard=await ev(`(() => {const a=document.activeElement;const p=a.closest('.bs-product-3d__panel');return{radio:a.type==='radio',checked:a.checked,focus:a.matches(':focus-visible'),outline:getComputedStyle(p).outlineWidth,tilt:a.closest('[data-bs-product-3d]').classList.contains('is-tilting')};})()`);
  check('keyboard: arrow selects native radio, visible focus and stable card',keyboard.radio && keyboard.checked && keyboard.focus && keyboard.outline==='3px' && !keyboard.tilt,keyboard);
  await shot('3d-keyboard-1440');
  await go('/products'); await click('.bs-product-3d .product-wishlist'); await sleep(650);
  check('actual guest wishlist click opens login',await ev(`location.pathname==='/login'`));
  await go('/products'); const href=await ev(`document.querySelector('.bs-product-3d .store-card').getAttribute('href')`);
  await click('.bs-product-3d .store-card'); await sleep(750);
  check('actual detail link opens the matching product',await ev(`location.pathname===${JSON.stringify(href.split('?')[0])} && !!document.querySelector('h1')`));
  await go('/#home-products');
  check('real home renders featured, popular and all products',await ev(`['home-featured','home-popular','home-all-products'].every(id=>document.getElementById(id)?.querySelector('[data-bs-product-3d]'))`));
  await shot('3d-home-products-1440');
  // Inject a real network error, without changing data or using placeholder fixture HTML.
  await send('Network.setCacheDisabled',{cacheDisabled:true});
  await go('/products'); const imageUrl=await ev(`document.querySelector('[data-catalog-image]').src`);
  await send('Network.setBlockedURLs',{urls:[imageUrl]}); await go('/products');
  const broken=await ev(state);
  check('blocked front photo uses the SKU main image',!broken.fallback && !broken.groupHidden && broken.image > 0 && broken.title && broken.wishlist && await ev("document.querySelector('[data-catalog-image]').currentSrc.endsWith('/main.png')"),broken);
  await shot('3d-image-fallback-1440'); await send('Network.setBlockedURLs',{urls:[]});
  check('no uncaught exceptions or console.error on tested real pages',result.exceptions.length===0 && result.consoleErrors.length===0,
    {exceptions:result.exceptions,consoleErrors:result.consoleErrors});
} catch (error) {
  result.blocked = error.message;
  check('browser QA completes',false,error.message);
} finally {
  result.passed=result.checks.filter(c=>c.pass).length; result.failed=result.checks.filter(c=>!c.pass).length;
  result.status=result.blocked?'BLOCKED_ENVIRONMENT':(result.failed?'FAIL':'PASS');
  result.finishedAt=new Date().toISOString();
  fs.writeFileSync(path.join(qa,'browser-results.json'),JSON.stringify(result,null,2)+'\n');
  if(ws?.readyState===WebSocket.OPEN) { try {await send('Browser.close');} catch {} ws.close(); }
  proc.kill(); fs.closeSync(stderr);
  process.exitCode=result.failed?1:0;
}
