// Real HTTP regression against the local MariaDB-backed demo; no browser or payment mock.
// Usage: node docs/qa/IMG-38/verify-http.mjs [http://127.0.0.1:18091]
// Only guest-session cart writes are made. Cookies and CSRF tokens stay in memory.
import fs from 'node:fs';
import path from 'node:path';
import { createHash } from 'node:crypto';
import { fileURLToPath } from 'node:url';

const qa = path.dirname(fileURLToPath(import.meta.url));
const repo = path.resolve(qa, '../../..');
const base = process.argv[2] || 'http://127.0.0.1:18091';
const checks = [];
const cookies = new Map();
const decode = value => value.replaceAll('&amp;', '&');
const attr = (html, name) => html.match(new RegExp(`\\b${name}="([^"]*)"`))?.[1];
const cards = html => [...html.matchAll(/<article\b[^>]*class="product-tile(?: [^"]*)?"[\s\S]*?<\/article>/g)].map(m => m[0]);
function check(name, pass, detail) {
  checks.push({ name, pass: !!pass, detail });
  console.log(`${pass ? 'PASS' : 'FAIL'} ${name}`);
}
async function request(url, options = {}) {
  const response = await fetch(new URL(decode(url), base), {
    ...options, redirect: 'manual', signal: AbortSignal.timeout(15000),
    headers: { cookie: [...cookies].map(([k, v]) => `${k}=${v}`).join('; '), ...options.headers }
  });
  for (const value of response.headers.getSetCookie()) {
    const [name, ...rest] = value.split(';')[0].split('=');
    cookies.set(name, rest.join('='));
  }
  return response;
}
async function page(url) {
  const response = await request(url);
  check(`GET ${url}`, response.status === 200, { status: response.status });
  return response.text();
}
try {
  const home = await page('/');
  check('home renders shared cards', cards(home).length === 21, { count: cards(home).length });
  const catalog = [];
  for (let i = 0; i < 3; i++) catalog.push(...cards(await page(`/products?page=${i}&size=12`)));
  const slugs = catalog.map(c => decode(attr(c.match(/<a\b[^>]*class="store-card"[^>]*>/)?.[0] || '', 'href') || '')).map(h => h.split('?')[0]);
  check('pagination preserves all 31 products without duplicates', catalog.length === 31 && new Set(slugs).size === 31,
    { cards: catalog.length, unique: new Set(slugs).size });
  check('all catalog cards have image, illustration label and hidden fallback', catalog.every(c =>
    /data-catalog-image/.test(c) && /Ảnh minh họa/.test(c) && /data-catalog-placeholder[^>]*hidden/.test(c)));
  for (const card of [...catalog,...cards(home)]) {
    const sku = card.match(/data-main="\/product-images\/(DEMO-[A-Z0-9-]+)\/main.png"/)?.[1];
    const prefix = '/product-images/'+sku+'/';
    check('three views of '+sku, sku && ['front','side','detail'].every(v => card.includes(prefix+v+'.png')) &&
      [...card.matchAll(/class="bs-product-3d__panel /g)].length === 3);
  }
  for (const entry of JSON.parse(fs.readFileSync(path.join(repo,'assets-raw/products/manifest.json'),'utf8').replace(/^\uFEFF/,''))) {
    for (const name of ['main','front','side','detail']) {
      const url = '/product-images/'+entry.sku+'/'+name+'.png';
      const get = await request(url), head = await request(url,{method:'HEAD'});
      const bytes = Buffer.from(await get.arrayBuffer());
      check(url,get.status === 200 && head.status === 200 && get.headers.get('content-type')?.split(';')[0] === 'image/png' && head.headers.get('content-type')?.split(';')[0] === 'image/png' &&
        createHash('sha256').update(bytes).digest('hex') === (name==='main'?entry.sha256:entry.views[name].sha256));
    }
  }
  for (const file of ['manifest.json','other.png']) check('reject '+file,(await request('/product-images/DEMO-003/'+file)).status === 404);
  const groupNames = catalog.map(c => c.match(/name="(bs-product-accordion-[^"]+)"/)?.[1]);
  check('native crop groups are independent per catalog product', groupNames.every(Boolean) && new Set(groupNames).size === 31);
  check('each card has one selected default crop', catalog.every(c =>
    [...c.matchAll(/<input[^>]*type="radio"[^>]*checked[^>]*>/g)].length === 1));
  check('crop controls are outside the product link', catalog.every(c => {
    const link = c.match(/<a\b[^>]*class="store-card"[\s\S]*?<\/a>/)?.[0] || '';
    return /Xem sản phẩm/.test(link) && !/<input|<button|<label|<fieldset/.test(link);
  }));
  const homeNames = cards(home).map(c => c.match(/name="(bs-product-accordion-[^"]+)"/)?.[1]);
  check('home sections use independent crop groups for repeated products', homeNames.every(Boolean) && new Set(homeNames).size === homeNames.length);
  check('return hashes target the whole card', catalog.every(c => /<article[^>]*id="catalog-product-\d+"/.test(c)));
  const search = await page('/products?q=Vanicream');
  check('search renders matching shared cards', cards(search).length > 0 && cards(search).every(c => /Vanicream/.test(c)),
    { count: cards(search).length });
  const empty = await page('/products?q=UI02-no-product-7c923');
  check('empty search has no product cards', cards(empty).length === 0 && /Không tìm thấy sản phẩm phù hợp/.test(empty));
  const sorted = await page('/products?sort=priceAsc');
  const prices = cards(sorted).map(c => Number(c.match(/class="money"[^>]*>([^<]+)/)?.[1].replace(/\D/g, '')));
  check('price sorting remains ascending', prices.length > 1 && prices.every((p, i) => Number.isFinite(p) && (!i || p >= prices[i - 1])), { prices });
  const brandField = sorted.match(/<select[^>]*name="brand"[\s\S]*?<\/select>/)?.[0];
  const brand = brandField?.match(/<option[^>]*value="([^"\s]+)"/)?.[1];
  if (!brand) throw new Error('No brand filter found in rendered catalog.');
  const filtered = await page(`/products?brand=${encodeURIComponent(brand)}`);
  check('brand filter returns a subset of shared cards', cards(filtered).length > 0 && cards(filtered).length < 12,
    { brand, count: cards(filtered).length });

  const manifest = JSON.parse(fs.readFileSync(path.join(repo, 'assets-raw/products/manifest.json'), 'utf8').replace(/^\uFEFF/, ''));
  let validImages = 0;
  for (const entry of manifest) {
    const response = await request(`/product-images/${entry.sku}/main.png`);
    const bytes = Buffer.from(await response.arrayBuffer());
    if (response.status === 200 && response.headers.get('content-type')?.startsWith('image/png') &&
        createHash('sha256').update(bytes).digest('hex') === entry.sha256) validImages++;
  }
  check('all 32 IMG-35 PNG responses match manifest SHA-256', manifest.length === 32 && validImages === 32, { count: validImages });
  const source = catalog[0].match(/<form[^>]*action="([^\"]+\/source)"/)?.[1];
  if (!source) throw new Error('Guest wishlist source form missing.');
  const wishlist = await request(source + '?origin=catalog');
  check('guest wishlist action redirects to login', wishlist.status === 302 && /\/login/.test(wishlist.headers.get('location')));

  // Select each variant explicitly through the PDP, then submit its own existing cart form.
  const detail = await page('/products/demo-r026');
  const options = [...detail.matchAll(/<button[^>]*name="variant"[^>]*value="(\d+)"/g)].map(m => m[1]);
  if (options.length !== 2) throw new Error('Expected the demo product with two explicit variants.');
  for (const id of options) {
    const selected = await page(`/products/demo-r026?variant=${id}`);
    const form = selected.match(/<form[^>]*action="\/cart\/items"[\s\S]*?<\/form>/)?.[0];
    if (!form) throw new Error('Selected demo variant is unavailable; cart regression not run.');
    const sku = selected.match(/class="pdp-selection"[^>]*>[^<]*: (DEMO-[^<]+)/)?.[1];
    const tokenTag = form.match(/<input[^>]*name="_csrf"[^>]*>/)?.[0];
    const token = attr(tokenTag || '', 'value');
    if (!token || !sku) throw new Error('Selected SKU or CSRF field missing.');
    check(`PDP form keeps explicit variant ${id}`, attr(form.match(/<input[^>]*name="variant"[^>]*>/)?.[0] || '', 'value') === id);
    const response = await request('/cart/items', { method: 'POST',
      body: new URLSearchParams({ variant: id, _csrf: token }), headers: { 'content-type': 'application/x-www-form-urlencoded' } });
    const cart = await page('/cart');
    check(`guest cart accepts selected ${sku}`, response.status === 302 && cart.includes(`data-sku="${sku}"`) && cart.includes(`/product-images/${sku}/main.png`));
  }
  const noCsrf = await request('/cart/items', { method: 'POST', body: new URLSearchParams({ variant: options[0] }) });
  check('cart POST still requires CSRF', noCsrf.status === 403);
  const css = await (await request('/css/storefront.css')).text();
  check('server serves the current shared stylesheet', css === fs.readFileSync(path.join(repo, 'src/main/resources/static/css/storefront.css'), 'utf8'));
  const accordionCss = await (await request('/css/product-accordion.css')).text();
  check('server serves the current scoped accordion stylesheet', accordionCss === fs.readFileSync(path.join(repo, 'src/main/resources/static/css/product-accordion.css'), 'utf8'));
  const tiltScript = await (await request('/js/product-card-3d.js')).text();
  check('server serves the current tilt script', tiltScript === fs.readFileSync(path.join(repo, 'src/main/resources/static/js/product-card-3d.js'), 'utf8'));
} catch (error) {
  check('HTTP regression completes', false, String(error.message));
} finally {
  const result = { base, finishedAt: new Date().toISOString(), checks,
    passed: checks.filter(c => c.pass).length, failed: checks.filter(c => !c.pass).length,
    scope: 'Real Spring Boot + MariaDB HTTP; guest session only. No rendered browser checks or authenticated wishlist mutation.' };
  fs.writeFileSync(path.join(qa, 'http-results.json'), JSON.stringify(result, null, 2) + '\n');
  process.exitCode = result.failed ? 1 : 0;
}
