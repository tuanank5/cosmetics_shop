import assert from 'node:assert/strict';
import { spawn } from 'node:child_process';
import { mkdir, mkdtemp, readFile, writeFile } from 'node:fs/promises';
import { join, resolve } from 'node:path';
import { setTimeout as delay } from 'node:timers/promises';

const site = process.argv[2];
assert.equal(new URL(site).hostname, '127.0.0.1');
const output = 'docs/ui/screenshots/08-ADMIN-UX';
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


const admin = await browser('admin');
try {
  const routes=['/admin/backups','/admin/vouchers','/admin/users/1','/admin/orders/1','/admin/returns/1'];
  const checks = [];
  for (const path of routes) {
    const response=await fetch(site+path,{headers:{cookie:admin.cookie},redirect:'manual'});
    assert.equal(response.status,200,path);
    const html=await response.text();
    if(path!=='/admin/backups') assert.ok(!html.includes('href="/admin/backups"'),'backup menu hidden');
    checks.push({path,http:response.status});
  }
  const buyer=await browser('buyer');
  try { assert.equal((await fetch(site+'/admin/backups',{headers:{cookie:buyer.cookie},redirect:'manual'})).status,403); }
  finally {buyer.close();}
  for(const width of [320,390,768,1440]) {
    await admin.cdp('Emulation.setDeviceMetricsOverride',{width,height:900,deviceScaleFactor:1,mobile:false});
    await admin.navigate('/admin/returns/1');
    assert.ok(await admin.evaluate("document.querySelector('.admin-return-actions').scrollWidth <= document.querySelector('.admin-return-actions').clientWidth+1"), 'return actions overflow '+width);
    if(width===390 || width===1440) {
      const pic=await admin.cdp('Page.captureScreenshot',{format:'webp',quality:75});
      await writeFile(join(output,'return-'+width+'.webp'),Buffer.from(pic.data,'base64'));
    }
  }
  await writeFile('docs/qa/08-ADMIN-UX/browser.json',JSON.stringify({checks,backupCustomer:403,widths:[320,390,768,1440]},null,2));
} finally {admin.close();}
