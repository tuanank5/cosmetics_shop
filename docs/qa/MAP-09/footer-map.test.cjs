const assert = require('node:assert/strict');
const { readFileSync } = require('node:fs');
const path = require('node:path');
const test = require('node:test');
const vm = require('node:vm');

const script = readFileSync(path.join(__dirname, '../../../src/main/resources/static/js/footer-map.js'), 'utf8');

test('trang không có bản đồ không khởi tạo iframe', () => {
  vm.runInNewContext(script, { document: { querySelector: () => null } });
});

test('chỉ chép iframe khi nhấn và chuyển tiêu điểm sang iframe', () => {
  let onClick;
  let replacements = 0;
  let focused = false;
  const frame = { focus: options => { focused = options.preventScroll; } };
  const button = {
    hidden: true,
    addEventListener(type, handler, options) {
      assert.equal(type, 'click');
      assert.equal(options.once, true);
      onClick = handler;
    },
    replaceWith(element) {
      assert.equal(element, frame);
      replacements++;
    }
  };
  const template = { content: { firstElementChild: { cloneNode(deep) {
    assert.equal(deep, true);
    return frame;
  } } } };
  const map = { querySelector: selector => ({ '.footer-map-load': button, template })[selector] };

  vm.runInNewContext(script, { document: { querySelector: () => map } });
  assert.equal(button.hidden, false);
  assert.equal(replacements, 0);
  onClick();
  assert.equal(replacements, 1);
  assert.equal(focused, true);
});
