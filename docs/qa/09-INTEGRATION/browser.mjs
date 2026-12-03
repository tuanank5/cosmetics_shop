import assert from 'node:assert/strict';
import { spawn } from 'node:child_process';
import { mkdir, mkdtemp, readFile, writeFile } from 'node:fs/promises';
import { join, resolve } from 'node:path';
import { setTimeout as delay } from 'node:timers/promises';

const site = process.argv[2];
const timeout=setTimeout(()=>{console.error('QA timeout');process.exit(1);},90000);
timeout.unref();
assert.equal(new URL(site).hostname, '127.0.0.1');
const output = 'docs/ui/screenshots/09-INTEGRATION';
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
  console.log('QA staff browser');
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

  console.log('QA widgets');
  const widths=[320,360,390,768,1024,1280,1440,1920];
  const publicUi=await browser('buyer'); browsers.push(publicUi);
  await publicUi.navigate('/products');
  for(const width of widths) {
    await publicUi.cdp('Emulation.setDeviceMetricsOverride',{width,height:900,deviceScaleFactor:1,mobile:false});
    const bothFit=await publicUi.evaluate(`(() => {
      const a=document.querySelector('.assistant-launch').getBoundingClientRect();
      const b=document.querySelector('.contact-launch').getBoundingClientRect();
      return a.left>=b.right && a.right<=innerWidth && b.left>=0;
    })()`);
    assert.equal(bothFit,true,'launcher layout '+width);
  }
  await publicUi.cdp('Emulation.setDeviceMetricsOverride',{width:390,height:900,deviceScaleFactor:1,mobile:false});
  await publicUi.evaluate("document.querySelector('.contact-launch').click()");
  assert.equal(await publicUi.evaluate("document.querySelector('dialog[open]').id"),'contact-panel');
  await publicUi.evaluate("document.querySelector('[data-contact-close]').click()");
  await publicUi.evaluate("document.querySelector('.assistant-launch').click()");
  assert.equal(await publicUi.evaluate("document.querySelector('dialog[open]').id"),'assistant-panel');
  await publicUi.evaluate("document.querySelector('#assistant-question').value='Fixture Serum';document.querySelector('.assistant-compose').requestSubmit()");
  await until(()=>publicUi.evaluate("document.querySelector('.assistant-product')?.textContent.includes('100.000 ₫')"),'assistant catalog card in combined build');
  const shot=await publicUi.cdp('Page.captureScreenshot',{format:'webp',quality:75});
  await writeFile(join(output,'assistant-integrated.webp'),Buffer.from(shot.data,'base64'));
  for(const path of ['payment','warranty','returns','privacy']) assert.equal((await fetch(site+'/shop/'+path)).status,200);
  await publicUi.navigate('/checkout');
  assert.equal(await publicUi.evaluate("document.querySelector('.assistant-launch').classList.contains('assistant-launch--inline') && !document.querySelector('.contact-launch')"),true);
  assert.equal(await publicUi.evaluate("!!document.querySelector('input[name=maBaoGia]').value"),true);
  for(const path of ['/admin/vouchers','/admin/backups','/admin/users/1','/admin/orders/1']) {
    const res=await fetch(site+path,{headers:{cookie:admin.cookie},redirect:'manual'});
    assert.equal(res.status,200,path);
    assert.ok(!(await res.text()).includes('href="/admin/backups"'));
  }

  console.log('QA mailpit');
  const jar = () => {
    let cookie;
    return async (path, data) => {
      const r=await fetch(site+path,{headers:cookie?{cookie}:{},redirect:'manual',
        ...(data ? {method:'POST',body:new URLSearchParams(data)} : {})});
      cookie=session(r) || cookie;
      return r;
    };
  };
  const redirect = response => {
    const target=response.headers.get('location');
    if (!target) return null;
    const uri=new URL(target,site);
    assert.equal(uri.origin,site);
    return uri.pathname+uri.search;
  };
  const token = async r => (await r.text()).match(/name="_csrf" value="([^"]+)"/)?.[1];
  const mailpit=process.env.QA09_MAILPIT_URL;
  assert.equal(new URL(mailpit).hostname,'127.0.0.1');
  const mail = async subject => until(async () => {
    const data=await (await fetch(mailpit+'/api/v1/messages')).json();
    const msg=data.messages?.find(x=>x.Subject.includes(subject));
    if(!msg) return null;
    return (await (await fetch(mailpit+'/api/v1/message/'+msg.ID)).json()).Text;
  },'Mailpit message');
  const guest=jar();
  const email='qa-integration@example.invalid';
  const password=crypto.randomUUID();
  console.log('QA otp register');
  const signup=await token(await guest('/register'));
  assert.equal((await guest('/register',{_csrf:signup,email,hoTen:'Fixture Integration',matKhau:password,xacNhanMatKhau:password})).status,302);
  const otp=(await mail('Xác thực email đăng ký')).match(/\b[0-9]{6}\b/)?.[0];
  assert.ok(otp,'OTP absent');
  const otpToken=await token(await guest('/register'));
  assert.equal(redirect(await guest('/register/verify-otp',{_csrf:otpToken,otp})),'/login?registered');
  const loginToken=await token(await guest('/login'));
  assert.equal((await guest('/login',{_csrf:loginToken,username:email,password})).status,302);
  assert.equal((await guest('/account')).status,200);
  console.log('QA reset request');
  const adminPage=await fetch(site+'/admin/users/4',{headers:{cookie:admin.cookie}});
  const adminToken=await token(adminPage);
  assert.ok(adminToken);
  assert.equal((await fetch(site+'/admin/users/4/password-reset',{method:'POST',redirect:'manual',
    headers:{cookie:admin.cookie},body:new URLSearchParams({_csrf:adminToken,reason:'KHACH_YEU_CAU'})})).status,302);
  console.log('QA reset message');
  const resetText=await mail('Đặt lại mật khẩu');
  const link=new URL(resetText.split(/\r?\n/).find(line=>line.startsWith('http')));
  assert.equal(link.origin,site);
  assert.equal(link.pathname,'/reset-password');
  const reset=jar();
  assert.equal(redirect(await reset(link.pathname+link.search)),'/reset-password');
  const newPass=crypto.randomUUID();
  const resetCsrf=await token(await reset('/reset-password'));
  assert.equal(redirect(await reset('/reset-password',{_csrf:resetCsrf,matKhauMoi:newPass,xacNhan:newPass})),'/login?passwordChanged');
  assert.equal(redirect(await guest('/account')),'/login?inactive');
  await reset(link.pathname+link.search);
  assert.ok(!(await (await reset('/reset-password')).text()).includes('name="matKhauMoi"'));
  console.log('QA screenshots');
  await admin.cdp('Emulation.setDeviceMetricsOverride',{width:1440,height:900,deviceScaleFactor:1,mobile:false});
  await customer.cdp('Emulation.setDeviceMetricsOverride',{width:390,height:844,deviceScaleFactor:1,mobile:false});
  for (const [name,p] of [['admin',admin],['customer',customer]]) {
    const pic=await p.cdp('Page.captureScreenshot',{format:'webp',quality:76});
    await writeFile(join(output,name+'.webp'),Buffer.from(pic.data,'base64'));
  }
  await writeFile('docs/qa/09-INTEGRATION/browser.json',JSON.stringify({customerAdmin:true,stomp:true,ownership:true,durable:true,csrf:true,idempotency:true,reconnect:true,policyLinks:200,checkoutQuote:true,launcherWidths:widths,backupRoute:200,mailpitOtp:true,mailpitAdminReset:true,oldSessionRevoked:true,resetReplayRejected:true},null,2));
} finally {browsers.forEach(p=>p.close());}
