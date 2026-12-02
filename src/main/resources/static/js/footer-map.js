(() => {
  const map = document.querySelector('[data-footer-map]');
  if (!map) return;

  const button = map.querySelector('.footer-map-load');
  const frameTemplate = map.querySelector('template');
  button.hidden = false;
  button.addEventListener('click', () => {
    const frame = frameTemplate.content.firstElementChild.cloneNode(true);
    button.replaceWith(frame);
    frame.focus({ preventScroll: true });
  }, { once: true });
})();
