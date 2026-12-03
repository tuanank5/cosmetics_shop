const assert = require('node:assert/strict');
const { webkit } = require(process.env.BASE_PLAYWRIGHT || 'playwright-core');

async function main() {
  const baseURL = process.argv[2];
  assert.equal(new URL(baseURL).hostname, '127.0.0.1');
  const browser = await webkit.launch();
  let step = 'login';
  try {
    async function page() {
      const ctx = await browser.newContext({ baseURL });
      await ctx.route('**/*', route => new URL(route.request().url()).hostname === '127.0.0.1'
        ? route.continue() : route.abort());
      return ctx.newPage();
    }
    async function login(p, method, user) {
      if (method !== 'password') return p.goto('/oauth2/authorization/' + method);
      await p.goto('/login');
      await p.locator('#username').fill(user);
      await p.locator('#password').fill(process.env.ACCOUNT_FIXTURE_PASSWORD);
      await Promise.all([p.waitForNavigation(), p.locator('form[action="/login"] button[type=submit]').click()]);
    }
    const admin = await page();
    const customer = process.env.ACCOUNT_FIXTURE_CUSTOMER;
    await login(admin, 'password', process.env.ACCOUNT_FIXTURE_ADMIN);
    step = 'admin navigation icons';
    await admin.goto('/admin/dashboard');
    for (const [width, selector] of [[1440, '.admin-sidebar'], [390, '.admin-menu']]) {
      await admin.setViewportSize({ width, height: 880 });
      const container = admin.locator(selector);
      if (width === 390) await container.locator('summary').click();
      const links = container.locator('.admin-nav > a');
      assert.ok(await links.count() > 0);
      const missing = await links.evaluateAll(items => items.filter(link => {
        const icon = link.querySelector(':scope > svg[aria-hidden="true"]');
        return icon?.getBoundingClientRect().width !== 20 || icon.getBoundingClientRect().height !== 20;
      }).map(link => link.pathname));
      assert.deepEqual(missing, []);
      assert.equal(await container.locator('.admin-nav > a[aria-current="page"]').innerText(), 'Tổng quan');
    }
    await admin.setViewportSize({ width: 1280, height: 880 });
    console.log('[ACCOUNT WebKit] PASS admin sidebar and mobile menu icons at 1440px and 390px');
    const methods = ['password', 'google', 'github'];
    const sessions = [];
    for (const method of methods) {
      const p = await page();
      await login(p, method, customer);
      await p.goto('/account');
      assert.equal(new URL(p.url()).pathname, '/account');
      sessions.push(p);
    }
    step = 'admin support layouts';
    await sessions[0].goto('/account/live-support');
    await sessions[0].getByRole('button', { name: 'Bắt đầu chat với Admin' }).click();
    await sessions[0].locator('[data-live-room]').waitFor();
    for (const width of [1440, 390]) {
      await admin.setViewportSize({ width, height: 880 });
      for (const [path, filterSelector, placeholderSelector] of [
        ['/admin/live-support', '.support-filter', '.support-empty-room'],
        ['/admin/support', '.support-search', '.support-placeholder']
      ]) {
        step = `admin support layout ${path} at ${width}px`;
        assert.equal((await admin.goto(path)).status(), 200);
        const inbox = await admin.locator('.support-inbox').boundingBox();
        const form = admin.locator(filterSelector);
        const field = await form.getByLabel('Trạng thái').boundingBox();
        const button = await form.getByRole('button').boundingBox();
        assert.ok(button.x - field.x - field.width >= 11);
        const placeholder = await admin.locator(placeholderSelector).boundingBox();
        if (width === 390 && path === '/admin/support') assert.equal(placeholder, null);
        else if (width === 390) assert.ok(placeholder.y - inbox.y - inbox.height >= 15);
        else assert.ok(placeholder.x - inbox.x - inbox.width >= 15);
      }
    }
    step = 'admin support filter and room';
    await admin.goto('/admin/live-support');
    const filter = admin.locator('.support-filter');
    const status = filter.getByLabel('Trạng thái');
    assert.equal(await status.inputValue(), 'TAT_CA');
    assert.equal(await status.locator('option', { hasText: 'Đang mở' }).count(), 0);
    await status.selectOption({ label: 'Mới' });
    await filter.getByRole('button', { name: 'Lọc' }).click();
    await admin.waitForURL(url => url.pathname === '/admin/live-support' && url.searchParams.get('loc') === 'MOI');
    await admin.locator('.support-rooms a').first().click();
    await admin.waitForURL(url => url.pathname.startsWith('/admin/live-support/') && url.searchParams.get('loc') === 'MOI');
    await admin.locator('.support-compose').getByRole('button', { name: 'Gửi tin' }).waitFor();
    await admin.setViewportSize({ width: 1280, height: 880 });
    console.log('[ACCOUNT WebKit] PASS support inbox spacing, all-status default and new-chat filter');
    async function change(reason) {
      await admin.goto('/admin/users?q=' + encodeURIComponent(customer));
      const details = admin.locator('details').filter({ has: admin.locator('form[action$="/status"]') });
      if (reason === 'DA_XU_LY_RUI_RO') {
        await admin.locator('main [data-admin-entry]').click();
        const trail = admin.getByRole('navigation', { name: 'Đường dẫn' });
        assert.equal(await trail.locator('[aria-current="page"]').textContent(), 'Chi tiết tài khoản');
        await trail.getByRole('link', { name: 'Quản lý tài khoản' }).click();
        const back = new URL(admin.url());
        assert.equal(back.pathname, '/admin/users');
        assert.equal(back.searchParams.get('q'), customer);
        assert.equal(back.searchParams.get('page'), '0');
        assert.match(back.hash, /^#admin-row-\d+$/);
      }
      await details.locator('summary').click();
      const form = details.locator('form');
      if (reason === 'DA_XU_LY_RUI_RO') {
        for (const width of [390, 1440]) {
          await admin.setViewportSize({ width, height: 880 });
          const summary = await details.locator('summary').boundingBox();
          const label = await form.getByText('Lý do', { exact: true }).boundingBox();
          const select = await form.locator('select').boundingBox();
          const submit = await form.getByRole('button', { name: 'Xác nhận' }).boundingBox();
          assert.ok(label.y - summary.y - summary.height >= 11);
          assert.ok(select.y - label.y - label.height >= 7);
          assert.ok(submit.y - select.y - select.height >= 11);
        }
        console.log('[ACCOUNT WebKit] PASS account breadcrumb and unlock spacing at 390px and 1440px');
      }
      await form.locator('select').selectOption(reason);
      await Promise.all([admin.waitForNavigation(), form.evaluate(f => f.requestSubmit())]);
      assert.equal(new URL(admin.url()).searchParams.get('q'), customer);
      assert.ok((await admin.locator('main').innerText()).includes('Chờ gửi'));
    }
    step = 'lock';
    await change('BAO_VE_TAI_KHOAN');
    step = 'audit breadcrumb';
    await admin.goto('/admin/audit?q=ACCOUNT_LOCK&page=0');
    const entry = admin.locator('main [data-scroll-entry]').first();
    const auditId = await entry.textContent();
    await entry.click();
    const auditTrail = admin.getByRole('navigation', { name: 'Đường dẫn' });
    assert.equal(await auditTrail.locator('[aria-current="page"]').textContent(), `Sự kiện #${auditId}`);
    await auditTrail.getByRole('link', { name: 'Nhật ký quản trị' }).click();
    const auditBack = new URL(admin.url());
    assert.equal(auditBack.pathname, '/admin/audit');
    assert.equal(auditBack.searchParams.get('q'), 'ACCOUNT_LOCK');
    assert.equal(auditBack.searchParams.get('page'), '0');
    assert.equal(auditBack.hash, `#audit-${auditId}`);
    console.log('[ACCOUNT WebKit] PASS audit breadcrumb preserves filter, page and row');
    step = 'clear admin list filters';
    const clear = admin.getByRole('link', { name: 'Xóa bộ lọc', exact: true });
    await clear.click();
    await admin.waitForURL(baseURL + '/admin/audit');
    assert.equal(await clear.count(), 0);
    await admin.goto('/admin/audit?sort=newest&page=0');
    assert.equal(await clear.count(), 0);
    await admin.goto('/admin/reviews?status=DA_AN&stars=1');
    await clear.click();
    await admin.waitForURL(baseURL + '/admin/reviews');
    assert.equal(await clear.count(), 0);
    console.log('[ACCOUNT WebKit] PASS audit and review reset links restore unfiltered lists');
    for (const method of methods) {
      step = 'deny ' + method;
      const p = await page();
      await login(p, method, customer);
      await p.goto('/account');
      assert.equal(new URL(p.url()).pathname, '/login');
    }
    step = 'unlock and revoked sessions';
    await sessions[0].goto('/account');
    assert.equal(new URL(sessions[0].url()).pathname, '/login');
    await change('DA_XU_LY_RUI_RO');
    for (const [index, method] of methods.entries()) {
      const p = sessions[index];
      await p.goto('/account');
      assert.equal(new URL(p.url()).pathname, '/login');
      await login(p, method, customer);
      await p.goto('/account');
      assert.equal(new URL(p.url()).pathname, '/account');
    }
    console.log('[ACCOUNT WebKit] PASS password, Google OIDC fixture, GitHub fixture, stale sessions and fresh login');
  } catch (err) {
    console.error('ACCOUNT WebKit failed at ' + step + ' (' + err.name + ') ' + (err.stack?.match(/browser\.cjs:\d+:\d+/)?.[0] ?? ''));
    process.exitCode = 1;
  } finally { await browser.close(); }
}
main().catch(() => { process.exitCode = 1; });
