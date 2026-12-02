(() => {
  const form = document.getElementById('knowledge-bulk');
  if (!form) return;
  const page = document.getElementById('select-page');
  const count = document.getElementById('selection-count');
  const error = document.getElementById('selection-error');
  const action = document.getElementById('bulk-action');
  const open = document.getElementById('verify-selected');
  const dialog = document.getElementById('verification-dialog');
  const attestation = document.getElementById('verification-attestation');
  const confirm = document.getElementById('verification-confirm');
  const fields = [...form.querySelectorAll('.select-field')].map(select => {
    const article = select.closest('.knowledge-field');
    const verify = article.querySelector('.verify-field');
    const reason = article.querySelector('.knowledge-verification-reason').dataset.blockedReason;
    return { select, verify, article, reason: reason || (verify.disabled ? 'Trường đang bị khóa kiểm chứng; cần xử lý trước khi duyệt.' : '') };
  });
  const selectable = fields.filter(field => !field.select.disabled);
  const selected = () => fields.filter(field => field.select.checked && !field.select.disabled);
  const verified = field => field.verify.checked && !field.verify.disabled && !field.reason;
  const blockedReason = field => field.reason || (field.verify.disabled ? 'Ô kiểm chứng đang bị vô hiệu hóa.' : '');
  const stats = chosen => {
    const eligible = chosen.filter(field => !blockedReason(field)).length;
    const checked = chosen.filter(verified).length;
    return `Đã chọn ${chosen.length} · Có thể xác nhận nguồn ${eligible} · Bị chặn ${chosen.length - eligible} · Đã kiểm chứng ${checked} · Chưa kiểm chứng ${eligible - checked}`;
  };
  const scroll = document.getElementById('verification-scroll');
  const filter = document.getElementById('verification-filter');
  const remove = document.getElementById('verification-remove');
  let cards = [];
  let onlyBlocked = false;
  let highlighted;
  let reviewing = [];
  document.getElementById('select-page-label').hidden = selectable.length === 0;
  // Browsers without native modal support retain individual source verification.
  open.hidden = selectable.length === 0 || typeof dialog.showModal !== 'function';
  const update = () => {
    if (dialog.open) dialog.close();
    reviewing = [];
    attestation.checked = false;
    confirm.disabled = true;
    fields.forEach(field => {
      if (!field.select.checked || field.select.disabled || field.reason) field.verify.checked = false;
      field.verify.disabled = !field.select.checked || field.select.disabled || !!field.reason;
    });
    const chosen = selected();
    page.checked = selectable.length > 0 && chosen.length === selectable.length;
    page.indeterminate = chosen.length > 0 && chosen.length < selectable.length;
    count.textContent = stats(chosen);
    open.disabled = chosen.length === 0 || chosen.length > 50;
    error.hidden = true;
  };
  page.addEventListener('change', () => {
    // Selection never attests to source verification, including on other pages.
    selectable.forEach(field => { field.select.checked = page.checked; });
    update();
  });
  fields.forEach(field => {
    field.select.addEventListener('change', update);
    field.verify.addEventListener('change', update);
  });
  const appendText = (parent, tag, value, className) => {
    const element = document.createElement(tag);
    element.textContent = value;
    if (className) element.className = className;
    parent.append(element);
    return element;
  };
  const renderFilter = () => {
    cards.forEach(({ item, reason }) => { item.hidden = onlyBlocked && !reason; });
    filter.textContent = onlyBlocked ? 'Hiển thị tất cả' : 'Chỉ hiển thị trường bị chặn';
  };
  filter.addEventListener('click', () => {
    onlyBlocked = !onlyBlocked;
    renderFilter();
  });
  remove.addEventListener('click', () => {
    if (!dialog.open) return;
    reviewing.filter(blockedReason).forEach(field => { field.select.checked = false; });
    update();
    count.focus();
  });
  open.addEventListener('click', () => {
    reviewing = selected();
    if (reviewing.length === 0 || reviewing.length > 50) return;
    const list = document.getElementById('verification-list');
    const blockedList = document.getElementById('verification-blocked-list');
    list.replaceChildren();
    blockedList.replaceChildren();
    cards = reviewing.map(field => {
      const item = document.createElement('li');
      const product = field.article.closest('.knowledge-product');
      const title = `${product.querySelector('h3').textContent} · ${field.article.querySelector('h4').textContent}`;
      const sku = product.querySelector('p').textContent;
      const heading = appendText(item, 'h3', title);
      heading.tabIndex = -1;
      const reason = blockedReason(field);
      if (reason) {
        item.className = 'knowledge-blocked-card';
        appendText(item, 'p', '⚠ KHÔNG ĐỦ ĐIỀU KIỆN', 'knowledge-blocked-label');
        appendText(item, 'p', `Nguyên nhân: ${reason}`);
        const entry = document.createElement('li');
        appendText(entry, 'strong', title);
        appendText(entry, 'p', sku);
        appendText(entry, 'p', `Nguyên nhân: ${reason}`);
        const jump = appendText(entry, 'button', 'Đi đến trường này', 'btn');
        jump.type = 'button';
        jump.setAttribute('aria-label', `Đi đến trường này: ${title} · ${sku}`);
        jump.addEventListener('click', () => {
          if (highlighted) highlighted.classList.remove('knowledge-jump');
          highlighted = item;
          heading.focus({ preventScroll: true });
          scroll.scrollTop += item.getBoundingClientRect().top - scroll.getBoundingClientRect().top - 12;
          item.classList.add('knowledge-jump');
        });
        blockedList.append(entry);
      }
      appendText(item, 'p', sku);
      appendText(item, 'p', field.article.querySelector('.knowledge-content').textContent, 'knowledge-content');
      // Clone only server-rendered evidence; never parse knowledge as HTML.
      item.append(field.article.querySelector('dl').cloneNode(true));
      list.append(item);
      return { item, reason };
    });
    const blocked = cards.filter(card => card.reason).length;
    document.getElementById('verification-summary').textContent = stats(reviewing);
    const warning = document.getElementById('verification-blocked');
    warning.hidden = blocked === 0;
    document.getElementById('verification-blocked-title').textContent = `Có ${blocked} trường không đủ điều kiện xác nhận`;
    remove.textContent = `Bỏ chọn ${blocked} trường bị chặn`;
    onlyBlocked = false;
    highlighted = null;
    renderFilter();
    attestation.checked = false;
    attestation.disabled = blocked > 0;
    confirm.disabled = true;
    dialog.showModal();
    scroll.scrollTop = 0;
    document.getElementById('verification-title').focus();
  });
  attestation.addEventListener('change', () => {
    confirm.disabled = !attestation.checked || attestation.disabled;
  });
  confirm.addEventListener('click', () => {
    const chosen = selected();
    if (!dialog.open || !attestation.checked || attestation.disabled || reviewing.length === 0
        || reviewing.length !== chosen.length || reviewing.some((field, index) => field !== chosen[index]
          || field.reason || field.verify.disabled)) return;
    reviewing.forEach(field => { field.verify.checked = true; });
    dialog.close();
    update();
  });
  document.getElementById('verification-cancel').addEventListener('click', () => dialog.close());
  dialog.addEventListener('close', () => {
    if (dialog.open) return;
    reviewing = [];
    attestation.checked = false;
    confirm.disabled = true;
  });
  form.addEventListener('submit', event => {
    const chosen = selected();
    const message = chosen.length === 0 || chosen.length > 50 ? 'Chọn từ 1 đến 50 trường trên trang hiện tại.'
      : action.value === 'APPROVE' && chosen.some(field => !verified(field))
        ? 'Cần đối chiếu nguồn cho mọi trường được duyệt. Bỏ chọn hoặc xử lý trường bị chặn; các trường còn lại cần xác nhận kiểm chứng.' : '';
    if (message) {
      event.preventDefault();
      error.textContent = message;
      error.hidden = false;
      error.focus();
    }
  });
  update();
})();
