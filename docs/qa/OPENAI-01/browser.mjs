import {spawn} from 'node:child_process';
import {mkdir, writeFile, mkdtemp} from 'node:fs/promises';
import path from 'node:path';
import {once} from 'node:events';

const base = new URL(process.argv[2]);
if (base.hostname !== '127.0.0.1') throw Error('Local QA only');
const directory = 'docs/ui/screenshots/OPENAI-01';
await mkdir(directory, {recursive:true});
const profile = await mkdtemp(path.resolve('target/edge-openai01-'));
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
  for (const width of [390,1440]) {
    await send('Emulation.setDeviceMetricsOverride',{width,height:900,deviceScaleFactor:1,mobile:false});
    await send('Page.navigate',{url:base.href});
    await waitFor("document.querySelector('[data-chat-form]') && document.readyState === 'complete'");
    await evaluate("document.querySelector('#cauHoi').value='Đổi trả trong bao lâu?';document.querySelector('[data-chat-form]').requestSubmit()");
    await waitFor("document.querySelector('[data-chat-answer]')?.innerText.includes('7 ngày')");
    if (!await evaluate('document.documentElement.scrollWidth <= innerWidth')) throw Error('Horizontal overflow');
    await evaluate("document.querySelector('[data-chat-answer]').scrollIntoView({block:'center'})");
    const image = await send('Page.captureScreenshot',{format:'webp',quality:75});
    await writeFile(path.join(directory,'chat-'+width+'.webp'),Buffer.from(image.data,'base64'));
    console.log('PASS width='+width+' FAQ and layout');
  }
} finally {
  clearTimeout(timeout);
  socket?.close();
  edge.kill();
}
