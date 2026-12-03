const assert = require('node:assert/strict');
const { randomUUID } = require('node:crypto');
const { webkit } = require(process.env.BASE_PLAYWRIGHT || 'playwright-core');

async function verify() {
    const base = 'http://localhost:8081';
    const browser = await webkit.launch();
    try {
        for (const width of [390, 1440]) {
            const page = await browser.newPage({ viewport: { width, height: 880 } });
            await page.route('**/*', route => new URL(route.request().url()).origin === base
                ? route.continue() : route.abort());
            assert.equal((await page.goto(`${base}/register`)).status(), 200);
            const form = page.locator('form[action="/register"]');
            const password = form.getByLabel('Mật khẩu', { exact: true });
            const confirmation = form.getByLabel('Nhập lại mật khẩu', { exact: true });
            assert.equal(await confirmation.getAttribute('type'), 'password');
            assert.equal(await confirmation.getAttribute('autocomplete'), 'new-password');
            assert.ok(await confirmation.evaluate(input => input.required));
            assert.ok((await confirmation.boundingBox()).y > (await password.boundingBox()).y);
            await form.getByLabel('Họ và tên').fill('Khách thử');
            await form.getByLabel('Email').fill('fixture@example.invalid');
            const first = randomUUID();
            const second = randomUUID();
            await password.fill(first);
            await confirmation.fill(second);
            const toggles = form.locator('[data-password-toggle]');
            assert.equal(await toggles.count(), 2);
            await toggles.first().click();
            assert.equal(await password.getAttribute('type'), 'text');
            assert.equal(await confirmation.getAttribute('type'), 'text');
            assert.deepEqual(await toggles.evaluateAll(buttons => buttons.map(button => button.getAttribute('aria-pressed'))), ['true', 'true']);
            await toggles.last().click();
            assert.equal(await password.getAttribute('type'), 'password');
            assert.equal(await confirmation.getAttribute('type'), 'password');
            assert.deepEqual(await toggles.evaluateAll(buttons => buttons.map(button => button.getAttribute('aria-pressed'))), ['false', 'false']);
            assert.ok(await password.inputValue() === first && await confirmation.inputValue() === second);
            const post = page.waitForResponse(response => response.url() === `${base}/register`
                && response.request().method() === 'POST');
            await form.getByRole('button', { name: 'Gửi mã xác minh qua email' }).click();
            const response = await post;
            assert.equal(response.status(), 200);
            const body = await response.text();
            assert.ok(!body.includes(first) && !body.includes(second));
            await form.getByText('Mật khẩu nhập lại không khớp.', { exact: true }).first().waitFor();
            assert.equal(await confirmation.getAttribute('aria-invalid'), 'true');
            assert.equal(await password.inputValue(), '');
            assert.equal(await confirmation.inputValue(), '');

            assert.equal((await page.goto(`${base}/login`)).status(), 200);
            const loginToggle = page.locator('form[action="/login"] [data-password-toggle]');
            const loginPassword = page.locator('#password');
            assert.equal(await loginToggle.count(), 1);
            assert.equal(await loginToggle.getAttribute('aria-controls'), 'password');
            await loginToggle.click();
            assert.equal(await loginPassword.getAttribute('type'), 'text');
            await loginToggle.click();
            assert.equal(await loginPassword.getAttribute('type'), 'password');
            assert.equal(page.url(), `${base}/login`);
            await page.close();
            console.log(`PASS ${width}px: synchronized registration toggles, mismatch rejected, independent login toggle`);
        }
    } finally {
        await browser.close();
    }
}

verify().catch(error => {
    console.error(error.name + ' ' + (error.stack?.match(/browser\.cjs:\d+:\d+/)?.[0] ?? ''));
    process.exitCode = 1;
});
