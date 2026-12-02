(() => {
  const form = document.querySelector('form:has([data-picker])');
  if (!form) return;
  const recipient = form.elements.kieuNguoiNhan;
  const allActiveNote = form.querySelector('[data-all-active-note]');
  if (allActiveNote) {
    const updateNote = () => { allActiveNote.hidden = recipient.value !== 'ALL_ACTIVE'; };
    recipient.addEventListener('change', updateNote);
    updateNote();
  }
  const target = form.elements.destinationMode;
  const node = (tag, value) => Object.assign(document.createElement(tag), {textContent: value});
  for (const group of form.querySelectorAll('[data-picker]')) {
    const kind = group.dataset.picker;
    const hidden = group.querySelector('input[type=hidden]');
    const selected = new Map(hidden.value.split(',').map(v => v.trim()).filter(v => v && v !== '/products').map(v => [v,v]));
    const search = document.createElement('input');
    const picker = document.createElement('details');
    picker.className = 'admin-picker';
    const summary = document.createElement('summary');
    const panel = document.createElement('div');
    panel.className = 'admin-picker-panel';
    picker.append(summary,panel);
    search.type = 'search';
    search.setAttribute('role','combobox');
    search.setAttribute('aria-controls','options-'+kind);
    search.setAttribute('aria-expanded','false');
    search.maxLength = 190;
    const label = node('label','Tìm kiếm');
    label.append(search);
    const choices = node('div',''), chips = node('div',''), status = node('small','');
    status.setAttribute('role','status');
    choices.id = 'options-'+kind;
    choices.setAttribute('role','listbox');
    choices.setAttribute('aria-label',group.querySelector('legend').textContent);
    choices.setAttribute('aria-multiselectable',String(kind !== 'dich'));
    chips.className = choices.className = 'admin-picker-options';
    const button = (caption, action) => {
      const b = node('button',caption);
      b.type = 'button';
      b.addEventListener('click',action);
      return b;
    };
    let page = 0, version = 0, timer;
    const prev = button('Trang trước', () => { page--; load(); });
    const next = button('Trang sau', () => { page++; load(); });
    const enabled = () => (kind !== 'nguoiDung' || form.elements.nhomKhach.value === 'SELECTED') && (kind !== 'khach' || recipient.value === 'SELECTED') &&
      (kind !== 'dich' || target.value === 'product');
    function sync() {
      group.hidden = !enabled();
      search.disabled = !enabled();
      const previous = hidden.value;
      hidden.value = enabled() ? [...selected.keys()].join(',') : kind === 'dich' ? '/products' : '';
      if (hidden.value !== previous) hidden.dispatchEvent(new Event("change", {bubbles: true}));
      search.setCustomValidity(enabled() && ['khach','dich','nguoiDung'].includes(kind) && !selected.size ? 'Vui lòng chọn một mục.' : '');
      summary.textContent = group.querySelector('legend').textContent + ' · ' + selected.size + ' đã chọn';
      clear.disabled = !selected.size;
      chips.replaceChildren();
      for (const [id,name] of selected) chips.append(button(name+' ×', () => {
        selected.delete(id); sync(); load(); search.focus();
      }));
      if (kind === 'khach') status.textContent = 'Đã chọn '+selected.size+' khách hàng.';
    }
    async function request(params) {
      const csrf = form.querySelector('input[name="_csrf"]');
      params.set(csrf.name,csrf.value);
      const response = await fetch(group.dataset.url, {method:'POST',body:params});
      if (!response.ok) throw Error();
      return response.json();
    }
    async function load() {
      const seq = ++version;
      choices.replaceChildren();
      next.disabled = prev.disabled = true;
      status.textContent = 'Đang tải…';
      try {
        const rows = await request(new URLSearchParams({q:search.value,page}));
        if (seq !== version) return;
        for (const row of rows) {
          const b = button(row.label, () => {
            if (selected.has(row.value)) selected.delete(row.value);
            else {
              if (kind === 'dich') selected.clear();
              selected.set(row.value,row.label);
            }
            sync();
            for (const item of choices.children) item.setAttribute('aria-selected',String(selected.has(item.dataset.value)));
          });
          b.dataset.value = row.value;
          b.setAttribute('role','option');
          b.setAttribute('aria-selected',String(selected.has(row.value)));
          choices.append(b);
        }
        prev.disabled = page === 0;
        next.disabled = rows.length < 20;
        status.textContent = (rows.length ? '' : 'Không có kết quả. ') + 'Đã chọn '+selected.size+'.';
      } catch { if (seq === version) status.textContent = 'Không tải được danh sách. Tìm lại để thử lại.'; }
    }
    search.addEventListener('invalid', () => { if (enabled()) picker.open = true; });
    search.addEventListener('keydown', event => {
      if (event.key === 'Enter') { event.preventDefault(); page = 0; load(); }
    });
    search.addEventListener('input', () => { clearTimeout(timer); version++; page = 0; timer = setTimeout(load,200); });
    search.addEventListener('focus', () => { if (!choices.childElementCount) load(); });
    const clear = button('Xóa tất cả', () => { selected.clear(); sync(); load(); search.focus(); });
    const done = button('Xong', () => { picker.open = false; summary.focus(); });
    const actions = node('div','');
    actions.className = 'admin-picker-actions';
    actions.append(prev,next,clear,done);
    panel.append(label,status,choices,chips,actions);
    group.append(picker);
    picker.addEventListener('toggle', () => {
      search.setAttribute('aria-expanded',String(picker.open));
      if (picker.open) search.focus();
    });
    picker.addEventListener('keydown', event => {
      if (event.key === 'Escape') { picker.open = false; summary.focus(); }
      if (!['ArrowDown','ArrowUp'].includes(event.key) || !choices.children.length) return;
      event.preventDefault();
      const items = Array.from(choices.children);
      const index = items.indexOf(document.activeElement);
      items[(index + (event.key === 'ArrowDown' ? 1 : -1) + items.length) % items.length].focus();
    });
    document.addEventListener('click', event => { if (!picker.contains(event.target)) picker.open = false; });
    prev.disabled = next.disabled = true;
    const control = kind === 'nguoiDung' ? form.elements.nhomKhach : kind === 'khach' ? recipient : kind === 'dich' ? target : null;
    control?.addEventListener('change', () => { sync(); if (enabled()) load(); });
    sync();
    const ids = [...selected.keys()];
    (async () => {
      try {
        for (let i=0;i<ids.length;i+=100) {
          const params = new URLSearchParams();
          ids.slice(i,i+100).forEach(id => params.append('selected',id));
          for (const row of await request(params)) if (selected.has(row.value)) selected.set(row.value,row.label);
        }
        sync();
      } catch { status.textContent = 'Không tải được tên các mục đã chọn.'; }
    })();
  }
})();
