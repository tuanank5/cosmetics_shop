// Event-lifecycle unit tests for the actual script. This is not browser/render QA.
import { test } from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import vm from 'node:vm';

const source = fs.readFileSync('src/main/resources/static/js/product-card-3d.js', 'utf8');
function fixture() {
  const events = () => ({ handlers: new Map(), addEventListener(k,fn) { this.handlers.set(k,fn); }, emit(k,e={}) { this.handlers.get(k)?.(e); } });
  const styles = new Map(), classes = new Set(), frames = new Map();
  const card = { ...events(), style:{setProperty:(k,v)=>styles.set(k,v),removeProperty:k=>styles.delete(k)},
    classList:{add:k=>classes.add(k),remove:k=>classes.delete(k),contains:k=>classes.has(k)},
    focused:false,rootFocused:false,broken:false,
    matches(){return this.rootFocused;},
    querySelector(s){return s===':focus-visible'?this.focused:this.broken;},
    getBoundingClientRect(){return {left:100,top:100,width:300,height:500};} };
  const desktop={...events(),matches:true},reduced={...events(),matches:false};
  const document={...events(),hidden:false,querySelectorAll:()=>[card]};
  const window={...events()}; let next=0;
  vm.runInNewContext(source,{document,window,matchMedia:q=>q.includes('reduced')?reduced:desktop,
    requestAnimationFrame:fn=>{frames.set(++next,fn);return next;},cancelAnimationFrame:id=>frames.delete(id)});
  const move=(x,y,extra={})=>card.emit('pointermove',{pointerType:'mouse',buttons:0,clientX:x,clientY:y,target:{closest:()=>null},...extra});
  const flush=()=>{const pending=[...frames.values()];frames.clear();pending.forEach(fn=>fn());};
  const reset=()=>{assert.equal(frames.size,0);assert.equal(styles.size,0);assert.equal(classes.has('is-tilting'),false);};
  return {card,styles,classes,frames,desktop,reduced,document,window,move,flush,reset};
}
test('idle is silent; coalesces moves and uses the latest point within a single frame',()=>{
  const f=fixture();f.reset();f.move(100,100);f.move(250,350);assert.equal(f.frames.size,1);f.flush();
  assert.equal(f.styles.get('--bs-tilt-x'),'0.00deg');assert.equal(f.styles.get('--bs-tilt-y'),'0.00deg');
  assert.equal(f.styles.get('--bs-pointer-x'),'50.0%');assert.equal(f.frames.size,0);
});
test('angles clamp to six degrees and lighting stays inside 0..100%',()=>{
  const f=fixture();f.move(-999,9999);f.flush();
  assert.equal(f.styles.get('--bs-tilt-x'),'-6.00deg');assert.equal(f.styles.get('--bs-tilt-y'),'-6.00deg');
  assert.equal(f.styles.get('--bs-pointer-x'),'0.0%');assert.equal(f.styles.get('--bs-pointer-y'),'100.0%');
});
for(const event of ['pointerleave','pointercancel','pointerdown','focusin','error']) test(`${event} cancels queued work and clears the previous angle`,()=>{
  const f=fixture();f.move(150,150);f.flush();f.move(200,200);f.card.emit(event);f.reset();
});
test('touch, pressed buttons and wishlist controls do not tilt',()=>{
  const f=fixture();for(const extra of [{pointerType:'touch'},{buttons:1},{target:{closest:()=>({})}}]){f.move(200,200,extra);f.reset();}
});
test('reduced motion and leaving desktop mode reset existing motion',()=>{
  const f=fixture();f.move(200,200);f.flush();f.reduced.matches=true;f.reduced.emit('change');f.reset();
  f.move(200,200);f.reset();f.reduced.matches=false;f.desktop.matches=false;f.desktop.emit('change');f.move(200,200);f.reset();
});
test('keyboard focus, video playback and unavailable image prevent a draw',()=>{
  const f=fixture();f.card.focused=true;f.move(200,200);f.flush();f.reset();f.card.focused=false;
  f.card.rootFocused=true;f.move(200,200);f.flush();f.reset();f.card.rootFocused=false;
  f.classes.add('is-preview-playing');f.move(200,200);f.flush();f.reset();f.classes.delete('is-preview-playing');
  f.card.broken=true;f.move(200,200);f.flush();f.reset();
});
test('page hide, window blur, resize and hidden document clear state',()=>{
  const f=fixture();for(const name of ['pagehide','blur','resize']){f.move(200,200);f.flush();f.window.emit(name);f.reset();}
  f.move(200,200);f.flush();f.document.hidden=true;f.document.emit('visibilitychange');f.reset();
});
