const assert = require('node:assert/strict');
const { webkit } = require(process.env.BASE_PLAYWRIGHT);

async function verify(baseUrl) {
    const browser = await webkit.launch();
    try {
        const context = await browser.newContext({
            viewport: { width: 390, height: 844 }, javaScriptEnabled: false
        });
        await context.route('**/*', route =>
            new URL(route.request().url()).origin === baseUrl ? route.continue() : route.abort());
        const page = await context.newPage();
        const go = async (path) => {
            const response = await page.goto(baseUrl + path, { waitUntil: 'domcontentloaded' });
            assert.equal(response.status(), 200);
        };
        const pages = new Map([
            ['about', 'Giới thiệu'], ['contact', 'Liên hệ'], ['buying', 'Hướng dẫn mua hàng'],
            ['payment', 'Thanh toán'], ['shipping', 'Vận chuyển'], ['returns', 'Đổi trả'],
            ['privacy', 'Bảo mật'], ['terms', 'Điều khoản'], ['faq', 'Câu hỏi thường gặp']
        ]);
        for (const [path, label] of pages) {
            await go('/');
            const group = page.locator('[data-shop-links]');
            await group.locator('summary').press('Enter');
            await group.getByRole('link', { name: label, exact: true }).press('Enter');
            await page.waitForURL(baseUrl + '/shop/' + path);
            assert.equal(await page.locator('main h1').textContent(), label);
            assert.equal(await page.locator('.footer-brand img').getAttribute('alt'), 'BeautyShop');
            assert.equal(await page.locator('.footer-contact iframe').count(), 1);
        }
        const search = page.getByRole('searchbox', { name: 'Từ khóa' });
        await search.fill('doi tra');
        await page.getByLabel('Chủ đề').selectOption('DOI_TRA');
        await page.getByRole('button', { name: 'Tìm câu hỏi' }).press('Enter');
        await page.waitForURL(url => url.searchParams.get('topic') === 'DOI_TRA');
        assert.equal(await page.getByRole('heading', { name: 'Đổi trả trong bao lâu?' }).count(), 1);
        assert.equal(await page.getByRole('heading', { name: /Thanh toán khi nhận hàng/ }).count(), 0);
        assert.match(await page.locator('main').textContent(), /7 ngày/);
        const resultLink = page.locator('main').getByRole('link', { name: 'Xem trang liên quan' });
        await resultLink.press('Enter');
        await page.waitForURL(new URL('/login', baseUrl).href);
        console.log('[SHOP-12 WebKit] PASS 9 footer destinations, mobile keyboard with JavaScript disabled, FAQ filter and guest auth boundary');
    } finally {
        await browser.close();
    }
}

verify(process.argv[2]).catch(error => {
    console.error(error);
    process.exitCode = 1;
});
