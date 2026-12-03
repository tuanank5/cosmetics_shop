// Run from repository root with Node.js to regenerate the checked-in Postman files.
const fs = require('node:fs');
const folders = [];
let folder;
function group(name) {
    folder = { name, item: [] };
    folders.push(folder);
}
function req(name, method, path, code, description, { form, json, accept, html, absent, redirect, capture, checks } = {}) {
    const scripts = [
        "const body = pm.response.text();",
        "const location = (pm.response.headers.get('Location') || '').replace(/^https?:\\/\\/[^/]+/, '');",
        'pm.test("HTTP ' + code + '", () => pm.response.to.have.status(' + code + '));'
    ];
    if (html) {
        scripts.push("pm.test('Content-Type HTML', () => pm.expect(pm.response.headers.get('Content-Type')).to.match(/^text\\/html/i));");
        scripts.push('pm.test("Nội dung HTML", () => pm.expect(body).to.include(' + JSON.stringify(html) + '));');
    }
    if (absent) scripts.push('pm.test("Dữ liệu không xuất hiện", () => pm.expect(body).not.to.include(' + JSON.stringify(absent) + '));');
    if (redirect) scripts.push('pm.test("Đích chuyển hướng", () => pm.expect(location).to.match(new RegExp(pm.variables.replaceIn(' + JSON.stringify(redirect) + '))));');
    if (capture) {
        for (const [key, pattern, source = 'body'] of capture) {
            scripts.push(
                'pm.test("Lưu ' + key + '", () => {',
                '    const match = ' + source + '.match(new RegExp(' + JSON.stringify(pattern) + '));',
                "    pm.expect(match, 'Không tìm thấy giá trị trong phản hồi').to.not.equal(null);",
                "    pm.collectionVariables.set('" + key + "', match[1]);",
                '});'
            );
        }
    }
    if (checks) scripts.push(...checks);
    const values = form ? Object.entries(form).map(([key, value]) => ({ key, value, type: 'text' })) : [];
    const header = [{ key: 'Accept', value: accept || (json ? 'application/json' : 'text/html') }];
    const request = { method, header, url: '{{baseUrl}}' + path, description };
    if (form) {
        header.push({ key: 'Content-Type', value: 'application/x-www-form-urlencoded' });
        request.body = { mode: 'urlencoded', urlencoded: values };
    }
    if (json) {
        header.push({ key: 'Content-Type', value: 'application/json' });
        request.body = { mode: 'raw', raw: json, options: { raw: { language: 'json' } } };
    }
    const event = [{ listen: 'test', script: { type: 'text/javascript', exec: scripts } }];
    const dependencies = [...new Set([...path.matchAll(/{{(\w+)}}/g), ...JSON.stringify(form || {}).matchAll(/{{(\w+)}}/g)]
        .map(match => match[1]))];
    if (dependencies.length) {
        event.unshift({ listen: 'prerequest', script: { type: 'text/javascript', exec: [
            'const required = ' + JSON.stringify(dependencies) + ';',
            'const missing = required.filter(key => !pm.variables.get(key));',
            "if (missing.length) {",
            "    console.warn('Thiếu biến QA: ' + missing.join(', '));",
            "    pm.execution.skipRequest();",
            "}"
        ] } });
    }
    // Raw URL with a separately encoded query produces the same result in Postman and Newman.
    folder.item.push({ name, request, event, protocolProfileBehavior: { followRedirects: false } });
}
const get = (name, path, code, description, options) => req(name, 'GET', path, code, description, options);
const post = (name, path, code, description, options) => req(name, 'POST', path, code, description, options);
const token = ['csrf', 'name="_csrf"\\s+value="([^"]+)"'];
const quote = ['quoteId', 'name="maBaoGia"\\s+value="([^"]+)"'];
const address = ['addressId', 'name="addressId"\\s+value="(\\d+)"'];
const variant = ['variantId', 'type="hidden"\\s+name="variant"\\s+value="(\\d+)"'];
const form = fields => ({ _csrf: '{{csrf}}', ...fields });
const checkout = (payment, voucher = '') => form({
    addressId: '{{addressId}}', maBaoGia: '{{quoteId}}', payment, voucherMode: voucher ? 'MANUAL' : 'NONE', voucher, ship: ''
});
const quoteForm = voucher => form({ addressId: '{{addressId}}', voucherMode: voucher ? 'MANUAL' : 'NONE', voucher, ship: '' });

function login(role, emailKey, passKey, destination) {
    get('Mở form đăng nhập ' + role, '/login', 200, 'Lấy CSRF của phiên sẽ đăng nhập.', { html: 'name="username"', capture: [token] });
    post('Đăng nhập ' + role, '/login', 302, 'Form Login tạo hoặc đổi JSESSIONID. Cookie jar giữ phiên.', {
        form: form({ username: '{{' + emailKey + '}}', password: '{{' + passKey + '}}' }),
        redirect: destination
    });
}
function logout(role) {
    post('Đăng xuất ' + role, '/logout', 302, 'Hủy phiên trước khi đổi vai trò.', {
        form: form({}), redirect: '^/\\?logout$',
        checks: ["pm.collectionVariables.unset('csrf');"]
    });
}

group('01 · Guest và UC005 tìm sản phẩm');
get('UC005 · Tìm đúng serum QA', '/products?q=QA-WWW-Serum', 200, 'Fixture riêng phải xuất hiện trong kết quả tìm kiếm.', {
    html: 'QA-WWW-Serum', checks: [
        "const ready = pm.response.code === 200 && body.includes('/products/qa-www-serum');",
        "pm.test('Đúng fixture QA riêng', () => pm.expect(ready).to.equal(true));",
        "pm.collectionVariables.set('qaReady', ready ? 'true' : '');",
        "if (!ready) pm.execution.setNextRequest(null);"
    ]
});
get('UC005 · Không có sản phẩm khớp', '/products?q=qa-www-no-catalog-match', 200, 'Kiểm tra từ khóa không khớp và trạng thái rỗng.', { html: 'qa-www-no-catalog-match', absent: '/products/qa-www-serum' });
get('UC005 · Phân trang sai kiểu', '/products?page=abc', 400, 'Spring MVC không thể bind page sang int.');
get('UC005 · Slug không tồn tại', '/products/qa-www-no-catalog-match', 404, 'Chi tiết sản phẩm không tồn tại.');
get('UC005 · Chi tiết SKU', '/products/qa-www-serum', 200, 'Đọc mã sản phẩm, SKU thật và CSRF từ form trang chi tiết.', {
    html: 'QA-WWW-Serum', capture: [variant, ['productId', '/account/wishlist/(\\d+)/source'], token]
});
get('UC008 · Khách chưa đăng nhập bị chuyển tới login', '/orders', 302, 'Lịch sử đơn yêu cầu đăng nhập.', { redirect: '^/login$' });
post('UC006 · Thêm giỏ thiếu CSRF', '/cart/items', 403, 'Giỏ Guest cũng yêu cầu CSRF.', { form: { variant: '{{variantId}}' } });

group('02 · CUSTOMER, giỏ hàng và hai đơn COD');
login('CUSTOMER', 'customerEmail', 'customerPassword', '^/orders(?:\\?continue)?$');
get('UC008 · Lịch sử đơn ban đầu', '/orders', 200, 'Customer sở hữu phiên truy cập được trang lịch sử.', { html: 'customer-orders', absent: 'customer-order-status', capture: [token] });
get('UC007 · Customer bị chặn ở trang voucher', '/admin/vouchers', 403, 'Role CUSTOMER không có quyền quản trị voucher.');
post('UC001 · Giỏ rỗng không thể đặt', '/checkout', 200, 'Không có báo giá hợp lệ cho giỏ rỗng.', { form: form({ payment: 'COD' }), html: 'checkout-page', checks: [
    "pm.test('Không có mã báo giá hợp lệ', () => pm.expect(body).not.to.match(/name=\"maBaoGia\"\\s+value=\"[a-f0-9-]+\"/i));"
] });
post('UC006 · Thêm SKU vào giỏ', '/cart/items', 302, 'Thêm SKU tìm thấy từ catalog.', { form: form({ variant: '{{variantId}}' }), redirect: '^/cart$' });
get('UC006 · Giỏ hiển thị sản phẩm vừa thêm', '/cart', 200, 'Đọc lại giỏ và thông báo thành công.', { html: 'Đã thêm biến thể sản phẩm vào giỏ hàng.', checks: [
    "pm.test('Khớp tên sản phẩm', () => pm.expect(body).to.include('QA-WWW-Serum'));"
] });
post('UC006 · Số lượng vượt tồn', '/cart/items/{{variantId}}/quantity', 302, 'Server chuyển hướng kèm flash lỗi khi vượt tồn.', { form: form({ quantity: '9999' }), redirect: '^/cart$' });
get('UC006 · Xem lỗi vượt tồn', '/cart', 200, 'Giỏ vẫn chứa SKU sau khi cập nhật thất bại.', { html: 'vượt quá số hàng còn bán được', checks: [
    "pm.test('Số lượng vẫn bằng 1', () => pm.expect(body).to.match(/name=\"quantity\"[^>]*value=\"1\"/));"
] });
get('UC001 · Nạp địa chỉ và báo giá', '/checkout', 200, 'Đọc địa chỉ mặc định và báo giá hiện hành.', { html: 'checkout-order', capture: [address, quote, token] });
post('UC001 · Voucher sai', '/checkout/quote', 200, 'Form báo lỗi voucher trên HTML.', { form: quoteForm('QA-WWW-INVALID'), html: 'Mã giảm giá không hợp lệ.' });
post('UC001 · Voucher hết hạn', '/checkout/quote', 200, 'Voucher có thật nhưng thời gian hiệu lực đã kết thúc.', { form: quoteForm('QA-WWW-EXPIRED'), html: 'hết hạn' });
post('UC001 · Báo giá COD hợp lệ', '/checkout/quote', 200, 'Tổng tiền lấy từ server. Đọc lại mã báo giá một lần.', { form: quoteForm(''), html: 'checkout-order', capture: [quote] });
post('UC001 · Đặt COD để hủy', '/checkout', 302, 'Lưu ID đơn được tạo từ Location.', {
    form: checkout('COD'), redirect: '^/orders/\\d+$', capture: [['orderId', '^/orders/(\\d+)$', 'location']]
});
post('UC001 · Gửi lại cùng báo giá', '/checkout', 200, 'Mã báo giá đã được tiêu thụ và giỏ không sinh đơn thứ hai.', {
    form: checkout('COD'), html: 'Vui lòng xem và xác nhận báo giá mới.'
});
get('UC004 · COD ở trạng thái chưa thu', '/orders/{{orderId}}', 200, 'Xem phương thức và trạng thái đơn ngay sau khi tạo.', { html: 'Thanh toán khi nhận hàng (COD)', checks: [
    "pm.test('Chờ xác nhận', () => pm.expect(body).to.include('Đơn hàng đang chờ BeautyShop xác nhận.'));",
    "pm.test('COD chưa thu tiền', () => pm.expect(body).to.include('Chưa thu tiền'));"
] });
post('UC002 · Customer hủy đơn COD', '/orders/{{orderId}}/cancel', 302, 'Đơn chưa đóng gói có thể hủy.', { form: form({}), redirect: '^/orders/{{orderId}}$' });
get('UC002 · Đọc lại đơn đã hủy', '/orders/{{orderId}}', 200, 'Xác minh trạng thái sau thao tác hủy.', { html: 'Đơn đã hủy. Các sản phẩm trong đơn sẽ không được giao.' });
post('UC002 · Gửi lại yêu cầu hủy', '/orders/{{orderId}}/cancel', 302, 'Hủy lại cùng đơn theo hợp đồng PRG.', { form: form({}), redirect: '^/orders/{{orderId}}$' });
post('UC006 · Thêm SKU cho đơn xác nhận', '/cart/items', 302, 'Chuẩn bị đơn COD thứ hai.', { form: form({ variant: '{{variantId}}' }), redirect: '^/cart$' });
get('UC001 · Báo giá đơn COD thứ hai', '/checkout', 200, 'Đọc báo giá mới cho đơn thứ hai.', { html: 'checkout-order', capture: [quote, address] });
post('UC001 · Đặt COD để xác nhận', '/checkout', 302, 'Lưu ID đơn sẽ do Admin xác nhận.', {
    form: checkout('COD'), redirect: '^/orders/\\d+$', capture: [['confirmedOrderId', '^/orders/(\\d+)$', 'location']]
});
get('UC008 · Lịch sử có đơn vừa tạo', '/orders', 200, 'Danh sách của chủ đơn chứa cả hai đơn.', {
    html: 'customer-orders', checks: [
        "pm.test('Có hai đơn vừa tạo', () => ['orderId', 'confirmedOrderId'].forEach(key => pm.expect(body).to.include('id=\"customer-order-' + pm.collectionVariables.get(key) + '\"')));"
    ]
});

group('03 · UC004 thanh toán MoMo mô phỏng');
post('Thêm SKU trước khi đặt MoMo', '/cart/items', 302, 'Chuẩn bị giỏ cho thanh toán mô phỏng.', { form: form({ variant: '{{variantId}}' }), redirect: '^/cart$' });
get('Báo giá riêng cho đơn MoMo', '/checkout', 200, 'Dùng mã báo giá của phiên đang chạy.', { html: 'checkout-order', capture: [quote, address] });
post('UC004 · Đặt đơn MoMo mock', '/checkout', 302, 'Chuyển tới adapter mô phỏng nội bộ.', {
    form: checkout('MOMO'), redirect: '^/payment/momo/mock/\\d+$', capture: [['momoOrderId', '^/payment/momo/mock/(\\d+)$', 'location']]
});
get('UC004 · Đọc form giao dịch mock', '/payment/momo/mock/{{momoOrderId}}', 200, 'Lấy requestId thật từ form thanh toán mock.', {
    html: 'Mô phỏng thành công', capture: [['momoRequestId', 'name="requestId"\\s+value="([^"]+)"'], token]
});
post('UC004 · Xác nhận thanh toán mock', '/payment/momo/mock/{{momoOrderId}}', 302, 'Adapter tự ký kết quả mock và xử lý đơn.', {
    form: form({ requestId: '{{momoRequestId}}', result: '0' }), redirect: '^/orders/{{momoOrderId}}$'
});
get('UC004 · MoMo đã chuyển sang chờ xác nhận', '/orders/{{momoOrderId}}', 200, 'Xác minh đơn đã rời trạng thái chờ thanh toán.', { html: 'Đơn hàng đang chờ BeautyShop xác nhận.' });
post('UC004 · IPN JSON sai cú pháp', '/payment/momo/ipn', 400, 'Bộ đọc IPN từ chối JSON sai cú pháp.', {
    json: '{', checks: ["pm.test('Không có nội dung phản hồi', () => pm.expect(body).to.equal(''));"]
});
post('UC004 · IPN thiếu dữ liệu giao dịch', '/payment/momo/ipn', 401, 'JSON đúng cú pháp nhưng thiếu dữ liệu để xác thực IPN.', {
    json: '{}', checks: ["pm.test('JSON báo lỗi xác thực', () => pm.expect(pm.response.json().status).to.equal(401));"]
});
logout('CUSTOMER');

group('04 · UC002 và UC008 kiểm tra đơn của khách khác');
login('CUSTOMER thứ hai', 'otherEmail', 'otherPassword', '^/$');
get('UC008 · Không thấy đơn của khách thứ nhất trong lịch sử', '/orders', 200, 'Customer thứ hai dùng cùng role và phiên riêng.', { html: 'customer-orders', absent: 'customer-order-status', capture: [token] });
get('UC008 · Đọc trực tiếp đơn khách khác nhận 404', '/orders/{{orderId}}', 404, 'Không tiết lộ đơn của khách khác.');
post('UC002 · Hủy đơn khách khác nhận 404', '/orders/{{confirmedOrderId}}/cancel', 404, 'Dùng CSRF hợp lệ để kiểm tra quyền sở hữu.', { form: form({}) });
logout('CUSTOMER thứ hai');

group('05 · ADMIN, xác nhận đơn, khuyến mãi và doanh thu');
login('ADMIN', 'adminEmail', 'adminPassword', '^/admin(?:/dashboard)?$');
get('UC009 · Mở dashboard', '/admin/dashboard', 200, 'Xem KPI doanh thu và lấy CSRF của Admin.', { html: 'data-kpi="doanh-thu"', capture: [token] });
get('Xác định ID tài khoản CUSTOMER fixture', '/admin/users?q={{customerEmail}}', 200, 'Đọc ID từ link chi tiết tài khoản trong màn hình Admin.', {
    html: 'QA WWW Buyer', capture: [['userId', '/admin/users/(\\d+)']]
});
get('UC009 · Kỳ thống kê đảo ngược', '/admin/dashboard?from=2025-02-04&to=2025-02-01', 200, 'Dashboard hiển thị lỗi và dùng kỳ dự phòng.', { html: 'Ngày bắt đầu phải trước hoặc bằng ngày kết thúc' });
post('UC003 · Từ chối enum không hợp lệ', '/admin/orders/{{confirmedOrderId}}/status', 400, 'Từ chối chuyển trạng thái với enum không tồn tại.', { form: form({ status: 'UNKNOWN' }) });
post('UC003 · Không xác nhận được đơn đã hủy', '/admin/orders/{{orderId}}/status', 302, 'Controller chuyển hướng, phản hồi lỗi được đọc ở GET tiếp.', { form: form({ status: 'CONFIRMED' }), redirect: '^/admin/orders/{{orderId}}$' });
get('UC003 · Đọc lỗi xác nhận đơn đã hủy', '/admin/orders/{{orderId}}', 200, 'Xác minh flash lỗi của thao tác bị chặn.', { html: 'Không thể chuyển đơn sang trạng thái đã chọn.' });
for (const status of ['CONFIRMED', 'PACKING', 'SHIPPING', 'DELIVERED']) {
    post('UC003/UC004 · Chuyển đơn sang ' + status, '/admin/orders/{{confirmedOrderId}}/status', 302,
        'Thực hiện đúng thứ tự chuyển trạng thái COD. DELIVERED ghi nhận đã thu tiền.', {
            form: form({ status }), redirect: '^/admin/orders/{{confirmedOrderId}}$'
        });
    get('UC003/UC004 · Kiểm tra ' + status, '/admin/orders/{{confirmedOrderId}}', 200,
        'Đọc chi tiết sau redirect và kiểm tra cập nhật.', { html: 'Đã cập nhật trạng thái đơn.', checks: [
            'pm.test("Đúng trạng thái đơn", () => pm.expect(body).to.include(' + JSON.stringify('data-status="' + status + '"') + '));',
            ...(status === 'DELIVERED' ? ["pm.test('COD đã thu tiền', () => pm.expect(body).to.include('data-status=\"PAID\"'));"] : [])
        ] });
}
get('UC009 · Đọc dashboard sau khi thu COD', '/admin/dashboard', 200, 'Xác minh KPI cập nhật sau khi giao và thu tiền.', {
    html: 'data-kpi="doanh-thu"', checks: [
        "pm.test('Tổng thực thu 350.000 đồng gồm một COD và một MoMo mock', () => pm.expect(body).to.match(/data-kpi=\"doanh-thu\"[\\s\\S]{0,700}350[.,]000/));"
    ]
});
get('UC007 · Tìm voucher chuyên dùng để sửa', '/admin/vouchers?q=QA-WWW-EDIT', 200, 'Tìm theo mã cố định, ID lấy từ link edit.', {
    html: 'QA-WWW-EDIT', capture: [['voucherId', '/admin/vouchers/(\\d+)/edit'], token]
});
post('UC007 · Xem trước phạm vi voucher qua JSON', '/admin/vouchers/scope-preview', 200, 'Đọc phạm vi của một sản phẩm từ API JSON hiện có.', {
    form: form({ sanPham: '{{productId}}' }), accept: 'application/json', checks: [
        "pm.test('Content-Type JSON', () => pm.expect(pm.response.headers.get('Content-Type')).to.match(/^application\\/json/i));",
        "pm.test('Phạm vi một sản phẩm và một SKU', () => {",
        "    const result = pm.response.json();",
        "    pm.expect(result.sanPham).to.equal(1);",
        "    pm.expect(result.bienThe).to.equal(1);",
        "    pm.expect(result.danhSach).to.be.an('array').with.lengthOf(1);",
        "});"
    ]
});
get('UC007 · Mở voucher cần chỉnh', '/admin/vouchers/{{voucherId}}/edit', 200, 'Đọc trước giá trị giảm gốc.', {
    html: 'QA-WWW-EDIT', checks: ["pm.test('Giá trị cũ là 10000', () => pm.expect(body).to.match(/name=\"giaTriGiam\"[^>]*value=\"10000\"/));"]
});
const voucherFields = {
    slot: 'HANG', loaiGiamGia: 'FIXED', donToiThieu: '0', gioiHanSuDung: '10',
    batDauLuc: '2025-01-01T00:00', ketThucLuc: '2099-01-01T00:00',
    dangHoatDong: 'true', nhomKhach: 'ALL', xacNhanPhamVi: 'true'
};
post('UC007 · Giá trị giảm âm bị từ chối', '/admin/vouchers/{{voucherId}}/edit', 200, 'Bean Validation hiển thị lỗi ngay trên form chỉnh sửa.', {
    form: form({ ...voucherFields, giaTriGiam: '-1' }), html: 'Giá trị giảm phải lớn hơn 0.'
});
post('UC007 · Lưu giá trị giảm hợp lệ', '/admin/vouchers/{{voucherId}}/edit', 302, 'Cập nhật voucher hiện có bằng form hợp lệ.', {
    form: form({ ...voucherFields, giaTriGiam: '12000' }), redirect: '^/admin/vouchers(?:[?#].*)?$'
});
get('UC007 · Mở lại và xác minh voucher đã lưu', '/admin/vouchers/{{voucherId}}/edit', 200, 'Kiểm tra mã được giữ và giá trị giảm đã đổi.', {
    html: 'QA-WWW-EDIT', checks: ["pm.test('Giá trị mới là 12000', () => pm.expect(body).to.match(/name=\"giaTriGiam\"[^>]*value=\"12000\"/));"]
});
logout('ADMIN');

const variables = ['csrf', 'qaReady', 'productId', 'variantId', 'userId', 'addressId', 'quoteId', 'orderId', 'confirmedOrderId',
    'momoOrderId', 'momoRequestId', 'voucherId'];
const collection = {
    info: {
        name: 'CosmeticsShop · QA WWW',
        description: 'Chạy toàn bộ theo thứ tự trên fixture riêng từ scripts/test-all.ps1. Tắt Automatically follow redirects nếu dùng Postman UI. Xóa cookie JSESSIONID cho host QA trước một lần Run mới.',
        schema: 'https://schema.getpostman.com/json/collection/v2.1.0/collection.json'
    },
    variable: variables.map(key => ({ key, value: '', type: 'string' })),
    event: [{ listen: 'prerequest', script: { type: 'text/javascript', exec: [
        "const origin = pm.variables.get('baseUrl') || '';",
        "const isFixture = pm.environment.get('qaFixture') === 'true' && /^http:\\/\\/(127\\.0\\.0\\.1|localhost):[0-9]{4,5}$/.test(origin);",
        "const first = pm.info.requestName === 'UC005 · Tìm đúng serum QA';",
        "if (first) " + JSON.stringify(variables) + ".forEach(key => pm.collectionVariables.unset(key));",
        "if (!isFixture || (!first && pm.collectionVariables.get('qaReady') !== 'true')) {",
        "    console.warn('Chỉ chạy Collection trên fixture QA và bắt đầu từ request đầu tiên.');",
        "    pm.execution.setNextRequest(null);",
        "    pm.execution.skipRequest();",
        "}"
    ] } }],
    item: folders
};
const config = {
    baseUrl: 'http://127.0.0.1:18099', qaFixture: 'false',
    customerEmail: 'buyer@qa-www.example.invalid', customerPassword: '',
    otherEmail: 'other@qa-www.example.invalid', otherPassword: '',
    adminEmail: 'admin@qa-www.example.invalid', adminPassword: ''
};
const environment = { name: 'CosmeticsShop QA local', values: Object.entries(config).map(([key, value]) => ({
    key, value, type: key.endsWith('Password') ? 'secret' : 'default', enabled: true
})), _postman_variable_scope: 'environment' };
for (const [file, value] of Object.entries({
    'CosmeticsShop.postman_collection.json': collection,
    'CosmeticsShop.local.postman_environment.json': environment
})) fs.writeFileSync('postman/' + file, JSON.stringify(value, null, 2) + '\n');
