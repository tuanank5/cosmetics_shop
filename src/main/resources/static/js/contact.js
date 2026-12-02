(() => {
  const button = document.querySelector('.contact-launch');
  const dialog = document.querySelector('#contact-panel');
  if (!button || !dialog?.showModal) return;
  button.hidden = false;
  button.addEventListener('click', () => {
    if (document.querySelector('dialog[open]')) return;
    dialog.showModal();
    button.setAttribute('aria-expanded', 'true');
  });
  dialog.querySelector('[data-contact-close]').addEventListener('click', () => dialog.close());
  dialog.addEventListener('click', event => {
    if (event.target !== dialog) return;
    const bounds = dialog.getBoundingClientRect();
    if (event.clientX < bounds.left || event.clientX > bounds.right ||
        event.clientY < bounds.top || event.clientY > bounds.bottom) dialog.close();
  });
  dialog.addEventListener('close', () => {
    button.setAttribute('aria-expanded', 'false');
    button.focus();
  });
})();
