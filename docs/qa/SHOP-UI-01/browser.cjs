const assert = require('node:assert/strict');
const { chromium } = require(process.env.SHOP_PLAYWRIGHT || 'playwright-core');

async function verify() {
    const browser = await chromium.launch({ channel: 'chrome' });
    try {
        for (const width of [390, 1440]) {
            const page = await browser.newPage({ viewport: { width, height: 880 } });
            const baseUrl = 'http://localhost:8081';
            await page.route('**/*', route => new URL(route.request().url()).origin === baseUrl
                ? route.continue() : route.abort());
            const open = async path => {
                const response = await page.goto(baseUrl + path, { waitUntil: 'domcontentloaded' });
                assert.equal(response.status(), 200, path);
                return response;
            };

            const shop = await open('/shop');
            assert.equal(await page.locator('main h1').textContent(), 'Giới thiệu');
            assert.doesNotMatch(await page.locator('main').textContent(), /Bản xem trước, chờ duyệt nội dung công bố\./);
            assert.equal(shop.headers()['x-robots-tag'], 'noindex, nofollow');
            const header = await page.locator('.reference-hero').boundingBox();
            const card = await page.locator('main > article').boundingBox();
            const relatedLinks = page.locator('.shop-info-links');
            const links = await relatedLinks.boundingBox();
            assert.equal(links.x, header.x);
            assert.ok(Math.abs((card.y - header.y - header.height) - (links.y - card.y - card.height)) < 1);
            assert.deepEqual(await relatedLinks.locator('a').evaluateAll(items => items.map(item => item.pathname)),
                ['/shop/faq', '/shop/contact']);
            await open('/shop/about');
            assert.equal(await page.locator('main h1').textContent(), 'Giới thiệu');

            await open('/shop/buying');
            const steps = page.locator('main ol.shop-buying-steps');
            assert.equal(await steps.locator('li').count(), 3);
            const stepStyle = await steps.evaluate(list => {
                const style = getComputedStyle(list);
                return [style.listStyleType, style.listStylePosition, style.paddingInlineStart];
            });
            assert.deepEqual(stepStyle, ['decimal', 'inside', '0px']);
            const productLink = await page.locator('main article a[href="/products"]').boundingBox();
            assert.equal((await steps.boundingBox()).x, productLink.x);

            await open('/shop/contact');
            const contactList = page.locator('main .shop-contact-list');
            const hasConfiguredContacts = await contactList.count() > 0;
            if (!hasConfiguredContacts) {
                assert.match(await page.locator('main article').textContent(), /Chưa cấu hình kênh liên hệ/);
                await page.locator('main article').evaluate(article => {
                    article.innerHTML = '<ul class="shop-contact-list" role="list"><li><a href="mailto:fixture@example.test">Email</a></li></ul>';
                });
            }
            assert.deepEqual(await contactList.locator('li').first().evaluate(item => {
                return [getComputedStyle(item).listStyleType, getComputedStyle(item.parentElement).paddingInlineStart];
            }), ['none', '0px']);
            console.log(`PASS ${width}px: /shop, /shop/about, /shop/buying, /shop/contact`);
            console.log(hasConfiguredContacts ? 'Contact styling: configured channels' : 'Contact styling: sample DOM entry');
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
