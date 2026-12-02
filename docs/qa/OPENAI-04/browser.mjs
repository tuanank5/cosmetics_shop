import {spawn} from 'node:child_process';
import {mkdir, writeFile, mkdtemp} from 'node:fs/promises';
import path from 'node:path';
import {once} from 'node:events';

const base = new URL(process.argv[2]);
if (base.hostname !== '127.0.0.1') throw Error('Local QA only');
const phase = process.argv[3];
if (!['before', 'after'].includes(phase)) throw Error('Expected before or after');
const directory = 'docs/ui/screenshots/OPENAI-04';
await mkdir(directory, {recursive:true});
const profile = await mkdtemp(path.resolve('target/edge-openai04-'));
const edge = spawn(process.env.EDGE_PATH || 'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',
  ['--headless=new','--disable-gpu','--no-first-run','--remote-debugging-port=0','--user-data-dir='+profile,'about:blank'],
  {stdio:['ignore','ignore','pipe'],windowsHide:true});
const timeout = setTimeout(() => { edge.kill(); process.exit(1); }, 45000);
let socket;
try {
  let output = '';
  while (!output.match(/DevTools listening on (ws:\/\/[^\s]+)/)) output += (await once(edge.stderr,'data'))[0];
  const endpoint = new URL(output.match(/DevTools listening on (ws:\/\/[^\s]+)/)[1]);
  const tabs = await (await fetch('http://'+endpoint.host+'/json/list')).json();
  socket = new WebSocket(tabs.find(tab => tab.type === 'page').webSocketDebuggerUrl);
  await once(socket,'open');
  let sequence = 0;
  const requests = new Map();
  socket.addEventListener('message', ({data}) => {
    const message = JSON.parse(data);
    requests.get(message.id)?.(message);
    requests.delete(message.id);
  });
  async function send(method, params={}) {
    const id = ++sequence;
    const result = new Promise(resolve => requests.set(id,resolve));
    socket.send(JSON.stringify({id,method,params}));
    const message = await result;
    if (message.error) throw Error(message.error.message);
    return message.result;
  }
  async function evaluate(expression) {
    return (await send('Runtime.evaluate',{expression,returnByValue:true})).result.value;
  }
  async function waitFor(expression) {
    for (let i=0;i<100;i++) {
      if (await evaluate(expression)) return;
      await new Promise(resolve => setTimeout(resolve,100));
    }
    throw Error('Page condition failed: '+expression);
  }
  for (const width of phase === 'before' ? [1440] : [1440, 390]) {
    await send('Emulation.setDeviceMetricsOverride',{width,height:920,deviceScaleFactor:1,mobile:false});
    await send('Page.navigate',{url:base.href});
    await waitFor("location.pathname === '/chat' && document.querySelector('[data-chat-form]') && !document.querySelector('[data-chat-answer]') && document.readyState === 'complete'");
    await evaluate("document.querySelector('#cauHoi').value='Tôi có làn da dầu, dễ nổi mụn. BeautyShop hiện có sản phẩm nào phù hợp?';document.querySelector('[data-chat-form]').requestSubmit()");
    const expected = phase === 'before' ? 'Chưa đủ thông tin' : 'Daily Facial Cleanser';
    await waitFor("document.querySelector('[data-chat-answer]')?.innerText.includes(" + JSON.stringify(expected) + ")");
    const cardCount = await evaluate("document.querySelectorAll('.assistant-product').length");
    if (cardCount !== (phase === 'before' ? 0 : 2)) throw Error('Unexpected product count');
    if (!await evaluate('document.documentElement.scrollWidth <= innerWidth')) throw Error('Horizontal overflow');
    await evaluate("document.querySelector('[data-chat-answer]').scrollIntoView({block:'start'})");
    const clip = await evaluate(`(() => {
      const footer = document.querySelector('footer')?.getBoundingClientRect();
      const height = footer?.top > 0 ? Math.min(innerHeight, Math.floor(footer.top)) : innerHeight;
      return {x:scrollX, y:scrollY, width:document.documentElement.clientWidth, height, scale:1};
    })()`);
    const image = await send('Page.captureScreenshot',{format:'webp',quality:75,clip});
    await writeFile(path.join(directory,phase+'-'+width+'.webp'),Buffer.from(image.data,'base64'));
    console.log('PASS phase='+phase+' width='+width+' cards='+cardCount);
  }
  if (phase === 'after') {
    await evaluate("document.querySelector('.assistant-product form').requestSubmit()");
    await waitFor("location.pathname === '/cart' && document.body.innerText.includes('Daily Facial Cleanser')");
    console.log('PASS cart accepts the selected live variant');
  }
} finally {
  clearTimeout(timeout);
  socket?.close();
  edge.kill();
}
