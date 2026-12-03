const assert = require('node:assert/strict');
const { chromium } = require(process.env.SHOP_PLAYWRIGHT || 'playwright-core');

async function verify() {
    const baseUrl = 'http://localhost:8081';
    const browser = await chromium.launch({ channel: 'chrome' });
    try {
        for (const width of [390, 1440]) {
            const page = await browser.newPage({ viewport: { width, height: 880 } });
            await page.route('**/*', route => new URL(route.request().url()).origin === baseUrl
                ? route.continue() : route.abort());
            const response = await page.goto(`${baseUrl}/products?q=kem`, { waitUntil: 'domcontentloaded' });
            assert.equal(response.status(), 200);
            const clearFilters = page.getByRole('link', { name: 'Xóa tất cả', exact: true });
            assert.ok(await clearFilters.isVisible());
            const border = await clearFilters.evaluate(element => {
                const style = getComputedStyle(element);
                return { color: style.borderTopColor, width: parseFloat(style.borderTopWidth) };
            });
            assert.equal(border.color, 'rgb(255, 255, 255)');
            assert.ok(border.width > 0);
            await clearFilters.click();
            assert.equal(page.url(), `${baseUrl}/products`);
            assert.equal(await clearFilters.count(), 0);
            console.log(`PASS ${width}px: visible white border, cleared filters, reset link hidden`);
            await page.close();
        }
    } finally {
        await browser.close();
    }
}

verify().catch(error => {
    console.error(error.message);
    process.exitCode = 1;
});
