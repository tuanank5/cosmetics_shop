// Dependency-free DOM simulation for the shipped script, not browser/visual QA.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { readFileSync } = require('node:fs');
const { runInNewContext } = require('node:vm');
const { resolve } = require('node:path');
const source = readFileSync(resolve(__dirname, '../../../src/main/resources/static/js/ai-knowledge.js'), 'utf8');

class Element {
  constructor(tag, className = '', text = '') {
    Object.assign(this, { tag, className, text, children: [], listeners: {}, dataset: {}, checked: false,
      disabled: false, hidden: false, open: false, focused: false });
  }
  append(child) { child.parent = this; this.children.push(child); }
  replaceChildren() { this.children = []; }
  get textContent() { return this.text + this.children.map(child => child.textContent).join(''); }
  set textContent(value) { this.text = value; this.children = []; }
  matches(selector) { return selector.startsWith('.') ? this.className.split(' ').includes(selector.slice(1)) : this.tag === selector; }
  closest(selector) { return this.matches(selector) ? this : this.parent?.closest(selector); }
  querySelectorAll(selector) { return this.children.flatMap(child => [...(child.matches(selector) ? [child] : []), ...child.querySelectorAll(selector)]); }
  querySelector(selector) { return this.querySelectorAll(selector)[0] || null; }
  cloneNode(deep) {
    const clone = new Element(this.tag, this.className, this.text);
    clone.dataset = { ...this.dataset };
    if (deep) this.children.forEach(child => clone.append(child.cloneNode(true)));
    return clone;
  }
  addEventListener(type, listener) { (this.listeners[type] ||= []).push(listener); }
  fire(type) {
    const event = { defaultPrevented: false, preventDefault() { this.defaultPrevented = true; } };
    (this.listeners[type] || []).forEach(listener => listener(event));
    return event;
  }
  focus() { this.focused = true; }
  setAttribute(name, value) { this[name] = value; }
  getBoundingClientRect() { return { top: this.parent ? 300 + this.parent.children.indexOf(this) * 25 : 100 }; }
  classList = {
    add: name => { this.className += ` ${name}`; },
    remove: name => { this.className = this.className.split(' ').filter(value => value !== name).join(' '); }
  };
  showModal() { this.open = true; }
  close() { this.open = false; this.fire('close'); }
}
function fixture(amount = 2, { blocked = [], disabledVerify = [], disabledSelect = [], nativeDialog = true } = {}) {
  const ids = Object.fromEntries(['knowledge-bulk', 'select-page', 'select-page-label', 'selection-count',
    'selection-error', 'bulk-action', 'verify-selected', 'verification-dialog', 'verification-attestation',
    'verification-confirm', 'verification-summary', 'verification-blocked', 'verification-list',
    'verification-title', 'verification-cancel', 'verification-scroll', 'verification-filter',
    'verification-remove', 'verification-blocked-list', 'verification-blocked-title'].map(id => [id, new Element('div')]));
  ids['bulk-action'].value = 'APPROVE';
  if (!nativeDialog) ids['verification-dialog'].showModal = undefined;
  const rows = Array.from({ length: amount }, (_, index) => {
    const product = new Element('section', 'knowledge-product');
    product.append(new Element('h3', '', `Sản phẩm ${index}`));
    product.append(new Element('p', '', `SKU: QA-${index}`));
    const article = new Element('article', 'knowledge-field');
    article.append(new Element('h4', '', `Mô tả ${index}`));
    article.append(new Element('p', 'knowledge-content', `<img onerror=alert(1)> Nội dung ${index}`));
    const evidence = new Element('dl');
    evidence.append(new Element('dd', '', `https://example.org/${index} · US · 2026-01-01`));
    const reason = new Element('dd', 'knowledge-verification-reason');
    reason.dataset.blockedReason = blocked.includes(index) ? 'Thiếu nguồn hợp lệ' : '';
    evidence.append(reason);
    article.append(evidence);
    const select = new Element('input', 'select-field');
    const verify = new Element('input', 'verify-field');
    verify.disabled = disabledVerify.includes(index) || blocked.includes(index);
    select.disabled = disabledSelect.includes(index);
    article.append(select); article.append(verify);
    product.append(article); ids['knowledge-bulk'].append(product);
    return { select, verify };
  });
  runInNewContext(source, { document: { getElementById: id => ids[id], createElement: tag => new Element(tag) } });
  return { ids, rows, all(value = true) { ids['select-page'].checked = value; ids['select-page'].fire('change'); },
    select(index, value = true) { rows[index].select.checked = value; rows[index].select.fire('change'); },
    open() { ids['verify-selected'].fire('click'); },
    attest() { ids['verification-attestation'].checked = true; ids['verification-attestation'].fire('change'); },
    confirm() { ids['verification-confirm'].fire('click'); },
    submit(action = 'APPROVE') { ids['bulk-action'].value = action; return ids['knowledge-bulk'].fire('submit'); } };
}
test('select all selects this page only and never verifies; approval is stopped', () => {
  const ui = fixture(); ui.all();
  assert.ok(ui.rows.every(row => row.select.checked && !row.verify.checked));
  assert.match(ui.ids['selection-count'].textContent, /Đã chọn 2.*Có thể xác nhận nguồn 2.*Bị chặn 0.*Đã kiểm chứng 0.*Chưa kiểm chứng 2/);
  assert.equal(ui.submit().defaultPrevented, true);
  assert.equal(ui.ids['selection-error'].focused, true);
});
test('bulk verification needs the list, explicit attestation and final local action', () => {
  const ui = fixture(); ui.all(); ui.open();
  assert.equal(ui.ids['verification-dialog'].open, true);
  assert.equal(ui.ids['verification-title'].focused, true);
  assert.equal(ui.ids['verification-list'].children.length, 2);
  assert.match(ui.ids['verification-list'].textContent, /Sản phẩm 1.*Mô tả 1.*QA-1.*Nội dung 1.*https:\/\/example.org\/1/s);
  assert.equal(ui.ids['verification-list'].querySelectorAll('img').length, 0);
  ui.confirm(); assert.ok(ui.rows.every(row => !row.verify.checked));
  ui.attest(); assert.ok(ui.rows.every(row => !row.verify.checked));
  ui.confirm(); assert.ok(ui.rows.every(row => row.verify.checked));
  assert.equal(ui.submit().defaultPrevented, false);
  assert.match(ui.ids['selection-count'].textContent, /Đã kiểm chứng 2.*Chưa kiểm chứng 0/);
});
test('cancel and simulated dialog close do not verify; reopening resets attestation', () => {
  const ui = fixture(); ui.all(); ui.open(); ui.attest();
  ui.ids['verification-cancel'].fire('click');
  assert.ok(ui.rows.every(row => !row.verify.checked));
  ui.open(); assert.equal(ui.ids['verification-attestation'].checked, false);
  ui.ids['verification-dialog'].close(); ui.confirm();
  assert.ok(ui.rows.every(row => !row.verify.checked));
});
test('blocked_reason blocks the whole list until the blocked field is deselected', () => {
  const ui = fixture(2, { blocked: [1] }); ui.all(); ui.open();
  assert.equal(ui.ids['verification-attestation'].disabled, true);
  assert.match(ui.ids['verification-list'].textContent, /KHÔNG ĐỦ ĐIỀU KIỆN.*Nguyên nhân: Thiếu nguồn hợp lệ/s);
  ui.attest(); ui.confirm(); assert.ok(ui.rows.every(row => !row.verify.checked));
  ui.ids['verification-cancel'].fire('click'); ui.select(1, false); ui.open(); ui.attest(); ui.confirm();
  assert.equal(ui.rows[0].verify.checked, true); assert.equal(ui.rows[1].verify.checked, false);
});
test('summary identifies every blocked item for selections of 50, all blocked, and one', () => {
  for (const [amount, blocked] of [[50, [3, 42]], [50, Array.from({ length: 10 }, (_, i) => i * 4)], [5, [0, 1, 2, 3, 4]], [1, [0]]]) {
    const ui = fixture(amount, { blocked });
    ui.all();
    ui.open();
    assert.match(ui.ids['verification-blocked-title'].textContent, new RegExp(`Có ${blocked.length} trường`));
    const entries = ui.ids['verification-blocked-list'].children;
    assert.equal(entries.length, blocked.length);
    entries.forEach((entry, index) => {
      const row = blocked[index];
      assert.ok(entry.textContent.includes(`Sản phẩm ${row} · Mô tả ${row}SKU: QA-${row}Nguyên nhân: Thiếu nguồn hợp lệ`));
    });
    assert.equal(ui.ids['verification-attestation'].disabled, true);
    ui.ids['verification-remove'].fire('click');
    assert.equal(ui.ids['verification-dialog'].open, false);
    assert.equal(ui.rows.filter(row => row.select.checked).length, amount - blocked.length);
    assert.ok(ui.rows.every(row => !row.verify.checked));
    assert.match(ui.ids['selection-count'].textContent, new RegExp(`Đã chọn ${amount - blocked.length}.*Bị chặn 0.*Chưa kiểm chứng ${amount - blocked.length}`));
    assert.equal(ui.submit().defaultPrevented, true);
  }
});
test('filter and jump keep selections and scroll only the modal to the matching card', () => {
  const ui = fixture(50, { blocked: [3, 42] });
  ui.all();
  ui.open();
  const cards = ui.ids['verification-list'].children;
  ui.ids['verification-filter'].fire('click');
  assert.deepEqual(cards.flatMap((card, i) => card.hidden ? [] : [i]), [3, 42]);
  ui.ids['verification-blocked-list'].children[1].querySelector('button').fire('click');
  assert.equal(cards[42].querySelector('h3').focused, true);
  assert.match(cards[42].className, /knowledge-jump/);
  assert.equal(ui.ids['verification-scroll'].scrollTop, 1238);
  ui.ids['verification-filter'].fire('click');
  assert.ok(cards.every(card => !card.hidden));
  assert.ok(ui.rows.every(row => row.select.checked && !row.verify.checked));
});
test('initially disabled verification without reason cannot be bulk verified', () => {
  const ui = fixture(1, { disabledVerify: [0] }); ui.all(); ui.open(); ui.attest(); ui.confirm();
  assert.equal(ui.rows[0].verify.disabled, true); assert.equal(ui.rows[0].verify.checked, false);
  assert.match(ui.ids['verification-list'].textContent, /Trường đang bị khóa/);
});
test('deselect one clears its verification; reselect requires verification again', () => {
  const ui = fixture(); ui.all(); ui.open(); ui.attest(); ui.confirm(); ui.select(0, false);
  assert.equal(ui.rows[0].verify.checked, false); assert.equal(ui.rows[1].verify.checked, true);
  assert.equal(ui.ids['select-page'].indeterminate, true);
  ui.select(0); assert.equal(ui.rows[0].verify.checked, false); assert.equal(ui.submit().defaultPrevented, true);
});
test('deselect all clears every verification; no selection blocks APPROVE and REJECT', () => {
  const ui = fixture(); ui.all(); ui.open(); ui.attest(); ui.confirm(); ui.all(false);
  assert.ok(ui.rows.every(row => !row.select.checked && !row.verify.checked && row.verify.disabled));
  assert.equal(ui.submit().defaultPrevented, true); assert.equal(ui.submit('REJECT').defaultPrevented, true);
});
test('individual verification works and rejection needs no verification, even blocked', () => {
  const ui = fixture(2, { blocked: [1] }); ui.select(0);
  ui.rows[0].verify.checked = true; ui.rows[0].verify.fire('change');
  assert.equal(ui.submit().defaultPrevented, false);
  ui.select(1); assert.equal(ui.submit().defaultPrevented, true);
  assert.equal(ui.submit('REJECT').defaultPrevented, false);
});
test('50 and one draft support selection, verification and deselection', () => {
  for (const amount of [50, 1]) {
    const ui = fixture(amount); ui.all(); ui.open();
    assert.equal(ui.ids['verification-list'].children.length, amount);
    ui.attest(); ui.confirm(); assert.equal(ui.rows.filter(row => row.verify.checked).length, amount);
    ui.all(false); assert.ok(ui.rows.every(row => !row.verify.checked));
  }
});
test('selection change invalidates an open confirmation list', () => {
  const ui = fixture(); ui.all(); ui.open(); ui.attest(); ui.select(0, false); ui.confirm();
  assert.equal(ui.ids['verification-dialog'].open, false);
  assert.ok(ui.rows.every(row => !row.verify.checked));
});
test('disabled selection is excluded; more than 50 cannot be submitted', () => {
  const ui = fixture(2, { disabledSelect: [1] }); ui.all();
  assert.equal(ui.rows[1].select.checked, false); assert.equal(ui.ids['select-page'].checked, true);
  const oversized = fixture(51); oversized.all(); oversized.open();
  assert.equal(oversized.ids['verification-dialog'].open, false);
  assert.equal(oversized.submit('REJECT').defaultPrevented, true);
});
test('no draft/no form/unsupported native modal fail safely', () => {
  const ui = fixture(0); assert.equal(ui.ids['select-page-label'].hidden, true);
  const fallback = fixture(1, { nativeDialog: false }); fallback.all();
  assert.equal(fallback.ids['verify-selected'].hidden, true);
  assert.equal(fallback.rows[0].verify.disabled, false);
  runInNewContext(source, { document: { getElementById: () => null } });
});
