import assert from 'node:assert/strict';
import {spawn} from 'node:child_process';
import {mkdir,mkdtemp,readFile,writeFile} from 'node:fs/promises';
import {resolve,join} from 'node:path';
import {setTimeout as delay} from 'node:timers/promises';

const site=process.argv[2];
assert.equal(new URL(site).hostname,'127.0.0.1');
const task=process.env.MASTER_QA_TASK || 'BEAUTYSHOP-MASTER-UPGRADE';
assert.match(task,/^[A-Z0-9-]+$/);
const qa=resolve('docs/qa',task);
const screenshots=resolve('docs/ui/screenshots',task);
await mkdir(join(qa,'runtime'),{recursive:true});
await mkdir(screenshots,{recursive:true});
const profile=await mkdtemp(join(qa,'runtime/chrome-'));
async function until(check,label) {
  for(let i=0;i<120;i++) {const value=await check().catch(()=>null);if(value)return value;await delay(100);}
  throw new Error('Timed out: '+label);
}
let chrome;
let sockets=[];
async function launch(directory=profile) {
  chrome=spawn('C:/Program Files/Google/Chrome/Application/chrome.exe',[
    '--headless=new','--disable-gpu','--no-first-run','--remote-debugging-port=0','--user-data-dir='+directory,'about:blank'
  ],{stdio:'ignore',windowsHide:true});
  const port=await until(async()=>{
    const p=(await readFile(join(directory,'DevToolsActivePort'),'utf8')).split('\n')[0];
    return (await fetch('http://127.0.0.1:'+p+'/json/list')).ok && p;
  },'Chrome');
  const tabs=await (await fetch('http://127.0.0.1:'+port+'/json/list')).json();
  return {port,tab:await connect(tabs.find(t=>t.type==='page').webSocketDebuggerUrl)};
}
async function connect(url) {
  const socket=new WebSocket(url);sockets.push(socket);
  await new Promise((done,reject)=>{socket.addEventListener('open',done,{once:true});socket.addEventListener('error',reject,{once:true});});
  let id=0;const pending=new Map();
  socket.addEventListener('close',()=>{for(const request of pending.values())request.reject(new Error('Chrome closed'));pending.clear();});
  socket.addEventListener('message',({data})=>{
    const message=JSON.parse(data),request=pending.get(message.id);if(!request)return;
    pending.delete(message.id);message.error?request.reject(new Error(message.error.message)):request.done(message.result);
  });
  const cdp=(method,params={})=>new Promise((done,reject)=>{
    const requestId=++id;
    const timeout=setTimeout(()=>{pending.delete(requestId);reject(new Error('CDP timeout: '+method));},10000);
    pending.set(requestId,{done:value=>{clearTimeout(timeout);done(value);},reject:error=>{clearTimeout(timeout);reject(error);}});
    socket.send(JSON.stringify({id:requestId,method,params}));
  });
  const evaluate=async(expression)=>{
    const result=await cdp('Runtime.evaluate',{expression,returnByValue:true,awaitPromise:true});
    if(result.exceptionDetails)throw new Error(result.exceptionDetails.text);return result.result.value;
  };
  await cdp('Page.enable');
  const navigate=async(path)=>{
    const previous=await evaluate('performance.timeOrigin');
    await cdp('Page.navigate',{url:site+path});
    await until(()=>evaluate('performance.timeOrigin !== '+previous+' && document.readyState === "complete" && location.pathname === '+JSON.stringify(path.split('?')[0].split('#')[0])),'page '+path);
  };
  return {cdp,evaluate,navigate};
}
const checks=[];
async function businessUi(tab) {
  const env=process.env, pages=[];
  const login=async(email)=>{
    await tab.navigate('/login');
    await tab.evaluate('document.querySelector("#username").value='+JSON.stringify(email)+';document.querySelector("#password").value='+JSON.stringify(env.MASTER_UI_PASSWORD)+';document.querySelector("#username").form.requestSubmit()');
    await until(()=>tab.evaluate('location.pathname!=="/login" && document.readyState==="complete"'),'login');
  };
  const verifyPage=async(path,label)=>{
    await tab.navigate(path);
    assert.equal(await tab.evaluate('!!document.querySelector("main h1") && !document.title.includes("500")'),true,label);
    for(const width of [390,768,1440]){
      await tab.cdp('Emulation.setDeviceMetricsOverride',{width,height:900,deviceScaleFactor:1,mobile:false});
      const overflow=await tab.evaluate('document.documentElement.scrollWidth-innerWidth');
      assert.ok(overflow<=1,label+' overflow '+width+'px: '+overflow);
      pages.push({page:label,width,overflow});
    }
  };
  await login(env.MASTER_UI_ADMIN);
  await verifyPage('/admin/orders','admin-orders');
  await verifyPage('/admin/catalog/products','admin-products');
  await verifyPage('/admin/analytics','admin-analytics');
  await verifyPage('/admin/catalog/products/update','sku-update');
  const {root}=await tab.cdp('DOM.getDocument');
  const {nodeId}=await tab.cdp('DOM.querySelector',{nodeId:root.nodeId,selector:'#update-file'});
  await tab.cdp('DOM.setFileInputFiles',{nodeId,files:[env.MASTER_UI_FILE]});
  await tab.evaluate('document.querySelector("#update-file").form.requestSubmit()');
  await until(()=>tab.evaluate('!!document.querySelector("#update-preview")'),'preview');
  await tab.evaluate('document.querySelector("form[action$=confirm]").requestSubmit()');
  await until(()=>tab.evaluate('document.body.textContent.includes("Đã ghi nhận lô cập nhật")'),'confirm');
  await verifyPage('/admin/orders/'+env.MASTER_UI_ORDER,'admin-order-detail');
  await tab.evaluate('document.querySelector("[name=maVanDon]").value="QA-0001";document.querySelector("[name=donViVanChuyen]").value="QA";document.querySelector("[name=maVanDon]").form.requestSubmit()');
  await until(()=>tab.evaluate('document.querySelector("#shipment-title")?.parentElement.textContent.includes("QA-0001")'),'shipment');
  await tab.evaluate('document.querySelector("form[action$=logout]").requestSubmit()');
  await until(()=>tab.evaluate('!location.pathname.startsWith("/admin")'),'logout');
  await login(env.MASTER_UI_BUYER);
  await verifyPage('/orders/'+env.MASTER_UI_ORDER,'customer-order');
  assert.equal(await tab.evaluate('document.querySelector("#shipment-title").parentElement.textContent.includes("QA-0001")'),true);
  await verifyPage('/products','products');
  await verifyPage('/products/'+env.MASTER_UI_PRODUCT,'product-detail');
  await verifyPage('/cart','cart');
  await writeFile(join(qa,'business-browser.json'),JSON.stringify({status:'PASS',browser:'isolated Chrome',pages,actions:['admin login','preview and confirm SKU','update shipment','customer login and read own shipment']},null,2));
}
try {
  let {port,tab}=await launch();
  if(process.env.MASTER_UI_ADMIN) {
    await businessUi(tab);
  } else {
  await tab.navigate('/products');
  assert.equal(await tab.evaluate('!!document.querySelector(".analytics-notice")'),true);
  await tab.evaluate('document.querySelector(".analytics-notice a").click()');
  await until(()=>tab.evaluate('location.pathname === "/analytics/privacy" && document.readyState === "complete"'),'privacy from banner');
  assert.equal(await tab.evaluate('document.querySelector("input[name=returnTo]").value'),'/products');
  await tab.evaluate('document.querySelector("button[value=on]").click()');
  await until(()=>tab.evaluate('location.pathname === "/products" && document.readyState === "complete" && !document.querySelector(".analytics-notice")'),'return after consent');
  checks.push('banner consent returns to products and disappears');
  await tab.navigate('/analytics/privacy');
  assert.equal(await tab.evaluate('document.querySelector("details.analytics-change").open'),false);
  const widths=[];
  for(const width of [390,768,1440]) {
    await tab.cdp('Emulation.setDeviceMetricsOverride',{width,height:900,deviceScaleFactor:1,mobile:false});
    const state=await tab.evaluate('({overflow:document.documentElement.scrollWidth>innerWidth,hidden:!document.querySelector(".analytics-change button").checkVisibility(),status:document.querySelector("#analytics").textContent.includes("Lựa chọn hiện tại là đồng ý.")})');
    const image=await tab.cdp('Page.captureScreenshot',{format:'webp',quality:75,captureBeyondViewport:true});
    await writeFile(join(screenshots,'analytics-'+width+'.webp'),Buffer.from(image.data,'base64'));
    assert.equal(state.overflow,false);assert.equal(state.hidden,true);assert.equal(state.status,true);
    widths.push({width,...state});
  }
  const ax=await tab.cdp('Accessibility.getFullAXTree');
  assert.ok(ax.nodes.some(n=>n.role?.value==='DisclosureTriangle' && n.name?.value.includes('Thay đổi lựa chọn')));
  checks.push('accessibility tree exposes named disclosure control');
  await tab.evaluate('document.querySelector(".analytics-change summary").focus()');
  assert.equal(await tab.evaluate('document.activeElement.matches(".analytics-change summary")'),true);
  await tab.cdp('Input.dispatchKeyEvent',{type:'keyDown',key:'Enter',code:'Enter',windowsVirtualKeyCode:13,text:'\r'});
  await tab.cdp('Input.dispatchKeyEvent',{type:'keyUp',key:'Enter',code:'Enter',windowsVirtualKeyCode:13});
  await until(()=>tab.evaluate('document.querySelector("details.analytics-change").open'),'keyboard disclosure');
  const target=await (await fetch('http://127.0.0.1:'+port+'/json/new?'+encodeURIComponent(site+'/analytics/privacy'),{method:'PUT'})).json();
  const second=await connect(target.webSocketDebuggerUrl);
  await second.navigate('/analytics/privacy');
  await tab.evaluate('document.querySelector("button[value=off]").click()');
  await until(()=>tab.evaluate('document.readyState === "complete" && document.querySelector("#analytics").textContent.includes("Lựa chọn hiện tại là từ chối.")'),'withdrawal');
  await second.navigate('/analytics/privacy');
  assert.equal(await second.evaluate('document.querySelector("#analytics").textContent.includes("Lựa chọn hiện tại là từ chối.")'),true);
  checks.push('keyboard opens choice; withdrawal shared by two tabs');
  await tab.navigate('/products');
  assert.equal(await tab.evaluate('!!document.querySelector(".analytics-notice")'),false);
  await tab.navigate('/analytics/privacy');
  await tab.evaluate('document.querySelector(".analytics-change summary").click()');
  assert.equal(await tab.evaluate('document.querySelector(".analytics-change button[value=on]").checkVisibility()'),true);
  await tab.evaluate('document.querySelector(".analytics-change button[value=on]").click()');
  await until(()=>tab.evaluate('document.readyState === "complete" && document.querySelector("#analytics").textContent.includes("Lựa chọn hiện tại là đồng ý.")'),'accept again');
  assert.equal(await tab.evaluate('document.body.textContent.includes("Đã lưu lựa chọn đo lường của bạn.")'),true);
  await tab.navigate('/analytics/privacy');
  assert.equal(await tab.evaluate('document.querySelector("details.analytics-change").open'),false);
  // Graceful browser shutdown flushes the persistent choice without reading cookies/profile data.
  await tab.cdp('Browser.close').catch(()=>{});
  await new Promise(done=>chrome.exitCode!==null?done():chrome.once('exit',done));
  sockets.forEach(s=>s.close());sockets=[];
  ({tab}=await launch());
  await tab.navigate('/analytics/privacy');
  assert.equal(await tab.evaluate('document.querySelector("#analytics").textContent.includes("Lựa chọn hiện tại là đồng ý.")'),true);
  checks.push('direct success hides form; refresh and browser restart retain choice');
  await tab.cdp('Browser.close').catch(()=>{});
  await new Promise(done=>chrome.exitCode!==null?done():chrome.once('exit',done));
  sockets.forEach(s=>s.close());sockets=[];
  ({tab}=await launch(await mkdtemp(join(qa,'runtime/chrome-decline-'))));
  await tab.navigate('/products');
  assert.equal(await tab.evaluate('!!document.querySelector(".analytics-notice")'),true);
  await tab.evaluate('document.querySelector(".analytics-notice a").click()');
  await until(()=>tab.evaluate('location.pathname === "/analytics/privacy" && document.readyState === "complete"'),'initial decline form');
  await tab.evaluate('document.querySelector("button[value=off]").click()');
  await until(()=>tab.evaluate('location.pathname === "/products" && document.readyState === "complete" && !document.querySelector(".analytics-notice")'),'initial decline saved');
  await tab.navigate('/analytics/privacy');
  assert.equal(await tab.evaluate('document.querySelector("#analytics").textContent.includes("Lựa chọn hiện tại là từ chối.") && !document.querySelector("details.analytics-change").open'),true);
  checks.push('first-visit refusal hides notice and persists on direct privacy navigation');
  await writeFile(join(qa,'analytics-browser.json'),JSON.stringify({status:'PASS',browser:'isolated headless Chrome',widths,checks},null,2));
  }
} finally {sockets.forEach(s=>s.close());chrome?.kill();}
