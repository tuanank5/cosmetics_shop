(() => {
  const form = document.getElementById('knowledge-bulk');
  if (!form) return;
  const page = document.getElementById('select-page');
  const fields = [...form.querySelectorAll('.select-field')];
  const count = document.getElementById('selection-count');
  document.getElementById('select-page-label').hidden = fields.length === 0;
  const update = () => {
    const selected = fields.filter(field => field.checked).length;
    page.checked = fields.length > 0 && selected === fields.length;
    page.indeterminate = selected > 0 && selected < fields.length;
    count.textContent = `Đã chọn ${selected} trường trên trang này.`;
  };
  page.addEventListener('change', () => {
    fields.forEach(field => { field.checked = page.checked; });
    update();
  });
  fields.forEach(field => field.addEventListener('change', update));
  // Verification is always a separate, deliberate action on each field.
  update();
})();
