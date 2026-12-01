import assert from 'node:assert/strict';
import { spawn } from 'node:child_process';
import { mkdir, mkdtemp, readFile, writeFile } from 'node:fs/promises';
import { join, resolve } from 'node:path';
import { setTimeout as delay } from 'node:timers/promises';

const site = process.argv[2];
assert.equal(new URL(site).hostname, '127.0.0.1');
const output = 'docs/ui/screenshots/07-STAFF-CHAT';
await mkdir(output,{recursive:true});
async function until(check, label) {
  for (let i = 0; i < 120; i++) {
    const value = await Promise.resolve().then(check).catch(() => null);
    if (value) return value;
    await delay(150);
  }
  throw new Error('Chrome did not reach ' + label);
}

function session(response) {
  return response.headers.getSetCookie().map(value => value.split(';', 1)[0]).find(value => value.startsWith('JSESSIONID='));
}


async function browser(account) {
  const profile = await mkdtemp(resolve('target','staff-chrome-'));
  const chrome = spawn('C:/Program Files/Google/Chrome/Application/chrome.exe',[
    '--headless=new','--no-first-run','--remote-debugging-port=0','--user-data-dir='+profile,'about:blank'
  ],{stdio:'ignore',windowsHide:true});
  const port = await until(async () => (await readFile(join(profile,'DevToolsActivePort'),'utf8')).split('\n')[0].trim(),'Chrome');
  const tabs = await (await fetch('http://127.0.0.1:'+port+'/json/list')).json();
  const socket = new WebSocket(tabs.find(tab => tab.type==='page').webSocketDebuggerUrl);
  await new Promise(done => socket.addEventListener('open',done,{once:true}));
  let id = 0;
  const pending = new Map();
  const frames = [];
  socket.addEventListener('message',({data}) => {
    const event = JSON.parse(data);
    if(event.method==='Network.webSocketFrameReceived') frames.push(event.params.response.payloadData);
    pending.get(event.id)?.(event);
    pending.delete(event.id);
  });
  const cdp = (method,params={}) => new Promise((done,reject) => {
    pending.set(++id,msg => msg.error ? reject(new Error(msg.error.message)) : done(msg.result));
    socket.send(JSON.stringify({id,method,params}));
  });
  const evaluate = async expression => {
    const result = await cdp('Runtime.evaluate',{expression,awaitPromise:true,returnByValue:true});
    if(result.exceptionDetails) throw new Error(result.exceptionDetails.exception?.description || result.exceptionDetails.text);
    return result.result.value;
  };
  await cdp('Network.enable');
  await cdp('Page.enable');
  const login = await fetch(site + '/login');
  const csrf = (await login.text()).match(/name="_csrf" value="([^"]+)"/)?.[1];
  const auth = await fetch(site+'/login',{
    method:'POST',redirect:'manual',headers:{cookie:session(login)},
    body:new URLSearchParams({username:account+'@example.invalid',password:process.env.CART01_FIXTURE_PASS,_csrf:csrf})
  });
  assert.equal(auth.status,302);
  assert.ok(!auth.headers.get('location').includes('/login?error'));
  const cookie = session(auth);
  await cdp('Network.setCookie',{name:'JSESSIONID',value:cookie.slice('JSESSIONID='.length),url:site,httpOnly:true});
  await cdp('Page.addScriptToEvaluateOnNewDocument',{source:`window.WebSocket = class extends WebSocket {
      constructor(...args){super(...args); window.supportQaSocket=this;}
    };`});
  const navigate = async path => {
    await cdp('Page.navigate',{url:site+path});
    await until(()=>evaluate('location.pathname === '+JSON.stringify(path)+" && document.readyState==='complete'"),path);
  };
  return {cdp,evaluate,navigate,cookie,frames,close(){socket.close();chrome.kill();}};
}

const browsers = [];
try {
  const customer=await browser('buyer'); browsers.push(customer);
  const admin=await browser('admin'); browsers.push(admin);
  await customer.navigate('/account/support/1');
  await admin.navigate('/admin/support/1');
  const live = p => p.evaluate("document.querySelector('[data-support-status]').textContent.includes('Đã kết nối trực tiếp')");
  await until(()=>live(customer),'Customer WebSocket');
  await until(()=>live(admin),'Admin WebSocket');
  const send = (p,text) => p.evaluate(`document.querySelector('#support-text').value=${JSON.stringify(text)};document.querySelector('[data-support-form]').requestSubmit();`);
  await send(customer,'Hộp sản phẩm bị móp <b>fixture</b>');
  await until(()=>admin.frames.some(f=>f.startsWith('MESSAGE')),'notice STOMP');
  await until(()=>admin.evaluate("document.querySelector('.support-feed').textContent.includes('<b>fixture</b>') && !document.querySelector('.support-feed b')"),'Admin sees text');
  await send(admin,'Cửa hàng đã nhận yêu cầu.');
  await until(()=>customer.evaluate("document.querySelector('.support-feed').textContent.includes('đã nhận yêu cầu')"),'Customer sees reply');
  await customer.evaluate('window.supportQaSocket.close()');
  await until(()=>live(customer).then(v=>!v),'disconnect');
  await send(admin,'Kiểm tra đồng bộ sau kết nối lại.');
  await until(()=>customer.evaluate("document.querySelector('.support-feed').textContent.includes('đồng bộ')"),'sync');
  await customer.navigate('/account/support/1');
  await until(()=>customer.evaluate("document.querySelectorAll('.support-feed li').length === 3"),'durable history');
  const same = await customer.evaluate(`(async()=>{
    const form=document.querySelector('[data-support-form]');
    const csrf=form.querySelector('[name=_csrf]').value;
    const post=()=>fetch(form.action,{method:'POST',body:new URLSearchParams({_csrf:csrf,requestId:'fcb1bba6-76da-4200-a6e1-885721d265aa',text:'Tin gửi lại fixture'})});
    const a=await Promise.all([post(),post()]);
    const rows=await Promise.all(a.map(r=>r.json()));
    return rows[0].id===rows[1].id;
  })()`);
  assert.equal(same,true);
  const other=await browser('other'); browsers.push(other);
  assert.equal((await fetch(site+'/support/1/messages',{headers:{cookie:other.cookie}})).status,404);
  assert.equal((await fetch(site+'/support/1/messages',{redirect:'manual'})).status,302);
  assert.equal((await fetch(site+'/support/1/messages',{method:'POST',headers:{cookie:customer.cookie}})).status,403);
  await other.navigate('/products');
  await other.evaluate(`(() => {
    const ws=new WebSocket(location.origin.replace(/^http/,'ws')+'/support-socket',['v12.stomp']);
    ws.onopen=()=>ws.send('CONNECT\\naccept-version:1.2\\n\\n\\0');
    ws.onmessage=e=>{
      if(e.data.startsWith('CONNECTED')) ws.send('SUBSCRIBE\\nid:qa\\ndestination:/topic/support/1\\n\\n\\0');
      if(e.data.startsWith('ERROR')) window.denied=true;
    };
  })()`);
  await until(()=>other.evaluate('window.denied===true'),'wrong owner subscription refused');
  await admin.cdp('Emulation.setDeviceMetricsOverride',{width:1440,height:900,deviceScaleFactor:1,mobile:false});
  await customer.cdp('Emulation.setDeviceMetricsOverride',{width:390,height:844,deviceScaleFactor:1,mobile:false});
  for (const [name,p] of [['admin',admin],['customer',customer]]) {
    const pic=await p.cdp('Page.captureScreenshot',{format:'webp',quality:76});
    await writeFile(join(output,name+'.webp'),Buffer.from(pic.data,'base64'));
  }
  await writeFile('docs/qa/07-STAFF-CHAT/browser.json',JSON.stringify({customerAdmin:true,stomp:true,ownership:true,durable:true,csrf:true,idempotency:true,reconnect:true},null,2));
} finally {browsers.forEach(p=>p.close());}
