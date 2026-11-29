// Run against the local demo only. The cart belongs to a fresh guest session.
const fs = require('node:fs');
const crypto = require('node:crypto');
const assert = require('node:assert/strict');
const base = 'http://127.0.0.1:18085';
const manifest = JSON.parse(fs.readFileSync('assets-raw/products/manifest.json','utf8').replace(/^\uFEFF/,''));
const out = {};
const save = () => fs.writeFileSync(__dirname + '/live.json', JSON.stringify(out,null,2));
(async () => {
  out.images = [];
  for (const {sku,sha256} of manifest) {
    const url = '/product-images/' + sku + '/main.png';
    const r = await fetch(base + url);
    assert.equal(r.status,200);
    assert.equal(r.headers.get('content-type').split(';')[0],'image/png');
    const b = Buffer.from(await r.arrayBuffer());
    assert.equal(b.subarray(0,8).toString('hex'),'89504e470d0a1a0a');
    assert.equal(crypto.createHash('sha256').update(b).digest('hex'),sha256);
    out.images.push(url);
  }
  out.denied = {};
  for (const path of ['/product-images/DEMO-999/main.png','/product-images/INVALID/main.png','/product-images/manifest.json','/product-images/contact-sheet.png']) {
    const r = await fetch(base + path,{redirect:'manual'});
    out.denied[path] = r.status;
    if(path.endsWith('main.png')) assert.equal(r.status,404);
    else assert.ok([302,403,404].includes(r.status));
  }
  save();
  const browser = await require(process.env.PLAYWRIGHT_CORE || 'playwright-core').chromium.launch({
    executablePath: process.env.CHROME_EXE, headless:true
  });
  try {
    const page = await browser.newPage();
    out.catalog = [];
    for(let n=0;n<3;n++){
      await page.goto(base+'/products?page='+n+'&size=12');
      for(const card of await page.locator('.product-tile').all()){
        const img=card.locator('[data-catalog-image]');
        await img.scrollIntoViewIfNeeded();
        const dims=await img.evaluate(async e=>{await e.decode();const r=e.parentElement.getBoundingClientRect();return [e.naturalWidth,e.naturalHeight,r.width,r.height]});
        assert.ok(dims[0]>0 && dims[0]===dims[1] && Math.abs(dims[2]-dims[3])<2);
        assert.ok(await card.locator('.image-illustration-badge').isVisible());
        assert.ok(await card.locator('[data-catalog-placeholder]').isHidden());
        const url=await img.getAttribute('src');
        const item=manifest.find(e=>url==='/product-images/'+e.sku+'/main.png');
        assert.ok(item && (await card.locator('.store-card').getAttribute('href')).includes('/demo-'+item.researchId.toLowerCase()));
        out.catalog.push(item.researchId);
      }
    }
    assert.equal(new Set(out.catalog).size,31);
    await page.goto(base+'/products/demo-r026');
    out.variants=[];
    for(const [sku,label,price,stock] of [['DEMO-026','16 oz','410.000','4'],['DEMO-026-B','4 oz','245.000','2']]){
      await page.getByRole('button').filter({has:page.locator('.pdp-option-name',{hasText:label})}).click();
      const expected='/product-images/'+sku+'/main.png';
      const img=page.locator('[data-sku-image]');
      assert.equal(await img.getAttribute('src'),expected);
      await img.evaluate(e=>e.decode());
      assert.ok(await page.locator('.pdp-media .image-illustration-badge').isVisible());
      assert.ok((await page.locator('.pdp-price').innerText()).includes(price));
      assert.ok((await page.locator('.pdp-offer .badge').innerText()).includes('Còn '+stock+' '));
      out.variants.push({sku,label,price,stock});
      await page.locator('form[action="/cart/items"] button').click();
      await page.goto(base+'/cart');
      assert.equal(await page.locator('[data-sku="'+sku+'"] object').getAttribute('data'),expected);
      await page.goto(base+'/products/demo-r026');
    }
    out.cart=out.variants.map(v=>v.sku);
    await page.route('**/product-images/DEMO-026-B/main.png', route=>route.fulfill({status:404,body:''}));
    await page.reload();
    await page.locator('.pdp-media .store-placeholder').waitFor({state:'visible'});
    out.simulatedMissingImageFallback=true;
  } finally {save();await browser.close()}
})().catch(e=>{save();console.error(e.message);process.exitCode=1});
