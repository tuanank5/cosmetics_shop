(() => {
  const panel = document.querySelector('[data-scope-preview]');
  if (!panel) return;
  const form = panel.closest('form');
  const status = panel.querySelector('[data-status]');
  const list = panel.querySelector('ul');
  const confirm = form.elements.xacNhanPhamVi;
  const fields = ['sanPham', 'danhMuc', 'thuongHieu'];
  let generation = 0, timer, request;

  function row(product) {
    const li = document.createElement('li');
    const thumb = document.createElement('span');
    thumb.className = 'scope-thumb';
    thumb.textContent = 'B';
    thumb.setAttribute('aria-hidden', 'true');
    if (product.anh && /^\/(?![/\\])/.test(product.anh)) {
      const image = document.createElement('img');
      image.alt = '';
      image.addEventListener('error', () => thumb.replaceChildren('B'), {once: true});
      image.src = panel.dataset.root + product.anh.slice(1);
      thumb.replaceChildren(image);
    }
    const detail = document.createElement('div');
    const link = document.createElement('a');
    link.href = panel.dataset.products + encodeURIComponent(product.slug);
    link.textContent = product.ten;
    const meta = document.createElement('small');
    meta.textContent = [product.maHienThi || product.ma, product.thuongHieu, product.danhMuc].join(' · ');
    detail.append(link, meta);
    li.append(thumb, detail);
    return li;
  }

  function schedule() {
    const version = ++generation;
    clearTimeout(timer);
    request?.abort();
    list.replaceChildren();
    status.textContent = 'Đang cập nhật phạm vi…';
    timer = setTimeout(async () => {
      request = new AbortController();
      const body = new URLSearchParams();
      for (const key of [...fields, '_csrf']) body.set(key, form.elements[key].value);
      try {
        const response = await fetch(panel.dataset.url, {method: 'POST', body, signal: request.signal});
        if (!response.ok) throw Error();
        const data = await response.json();
        if (version !== generation) return;
        status.textContent = [data.sanPham + ' sản phẩm', data.bienThe + ' biến thể',
          data.khaDung + ' sản phẩm khả dụng'].join(' · ') + '. ' +
          (data.canhBao || '') + (data.sanPham > data.danhSach.length ? ' Hiển thị 20 sản phẩm đầu tiên.' : '');
        list.replaceChildren(...data.danhSach.map(row));
        confirm.closest('label').hidden = !data.canhBao;
      } catch {
        if (version === generation) status.textContent = 'Chưa tải được phạm vi. Các lựa chọn vẫn được giữ khi lưu.';
      }
    }, 220);
  }
  form.addEventListener('change', event => {
    if (fields.includes(event.target.name)) {
      confirm.checked = false;
      schedule();
    }
  });
  schedule();
})();
