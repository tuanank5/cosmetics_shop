const {webkit}=require(process.env.BASE_PLAYWRIGHT);
const assert=require('node:assert/strict');
const [origin,mode]=process.argv.slice(2);
assert.equal(new URL(origin).hostname,'127.0.0.1');
(async()=>{
 const browser=await webkit.launch();
 try {
  for(const width of (mode==='offline'?[390]:[1280,390])) {
   const ctx=await browser.newContext({baseURL:origin,javaScriptEnabled:false,viewport:{width,height:800}});
   await ctx.route('**/*',r=>new URL(r.request().url()).origin===origin?r.continue():r.abort());
   const p=await ctx.newPage();
   await p.goto('/login');
   await p.locator('#username').fill(process.env.FIXTURE_USER);
   await p.locator('#password').fill(process.env.FIXTURE_PASS);
   await Promise.all([p.waitForNavigation(),p.locator('form[action="/login"] button[type=submit]').click()]);
   let response=await p.goto('/account/chat-history');
   if(mode==='offline'){
    assert.equal(response.status(),503);assert.match(await p.locator('main').innerText(),/Chưa thể tải/);
   } else {
    assert.equal(response.status(),200);
    assert.match(await p.locator('main').innerText(),/Chưa có cuộc/);
    await p.getByRole('button',{name:'Tạo cuộc mới'}).click();
    await p.locator('#cauHoi').fill('Đổi trả trong bao lâu?');
    await p.locator('form[action="/chat"] button').click();
    await p.getByRole('link',{name:'Xem cuộc đang lưu'}).click();
    assert.match(await p.locator('main').innerText(),/Đổi trả trong bao lâu/);
    await p.getByRole('link',{name:'Danh sách cuộc tư vấn'}).click();
    await p.goBack(); assert.match(await p.locator('h1').innerText(),/Chi tiết/);
    await p.goForward();
    await p.getByRole('link',{name:/Cuộc tư vấn ·/}).first().click();
    await p.locator('input[name=confirm]').check();
    await Promise.all([p.waitForURL('**/account/chat-history'),p.getByRole('button',{name:'Xóa cuộc'}).click()]);
    assert.match(await p.locator('main').innerText(),/đang được xóa/);
    assert.match(await p.locator('main').innerText(),/Chưa có cuộc/);
   }
   if(mode==='online'){
    const paging=await browser.newContext({baseURL:origin,javaScriptEnabled:false,viewport:{width,height:800}});
    await paging.route('**/*',r=>new URL(r.request().url()).origin===origin?r.continue():r.abort());
    const tab=await paging.newPage();
    await tab.goto('/login');
    await tab.locator('#username').fill(process.env.PAGER_USER);
    await tab.locator('#password').fill(process.env.FIXTURE_PASS);
    await Promise.all([tab.waitForNavigation(),tab.locator('form[action="/login"] button[type=submit]').click()]);
    await tab.goto('/account/chat-history/'+process.env.PAGER_CONVERSATION);
    await tab.getByRole('link',{name:'Tải thêm lượt'}).click();
    await tab.getByRole('heading',{name:'Lượt 1',exact:true}).waitFor();
    await tab.goBack();await tab.getByRole('heading',{name:'Lượt 12',exact:true}).waitFor();
    await paging.close();
   }
   await ctx.close();
  }
  console.log('[AI-HISTORY WebKit] PASS '+mode);
 } finally {await browser.close();}
})().catch(e=>{console.error(e.name+' '+e.message.slice(0,800));process.exitCode=1;});
