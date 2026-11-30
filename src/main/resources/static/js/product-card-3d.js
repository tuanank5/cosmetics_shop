/*
From Uiverse.io by joe-watson-sbf - https://uiverse.io/joe-watson-sbf/rude-shrimp-21
MIT License, Copyright (c) joe-watson-sbf (Joseph Watzson)
*/
(() => {
  'use strict';
  const desktop = matchMedia('(min-width: 1024px) and (hover: hover) and (pointer: fine)');
  const reduced = matchMedia('(prefers-reduced-motion: reduce)');
  const entries = [];
  const clamp = value => Math.max(-.5, Math.min(.5, value));
  const properties = ['--bs-tilt-x', '--bs-tilt-y', '--bs-pointer-x', '--bs-pointer-y'];
  document.querySelectorAll('[data-bs-product-3d]').forEach(card => {
    let frame = 0;
    let point;
    const reset = () => {
      cancelAnimationFrame(frame);
      frame = 0;
      point = null;
      card.classList.remove('is-tilting');
      properties.forEach(property => card.style.removeProperty(property));
    };
    const draw = () => {
      frame = 0;
      if (!point || !desktop.matches || reduced.matches || document.hidden ||
          card.classList.contains('is-preview-playing') || card.matches(':focus-visible') || card.querySelector(':focus-visible') ||
          card.querySelector('.bs-product-3d__media--unavailable')) {
        reset();
        return;
      }
      // The outer article never rotates, so these bounds do not feed back into the tilt.
      const bounds = card.getBoundingClientRect();
      if (!bounds.width || !bounds.height) return reset();
      const x = clamp((point.x - bounds.left) / bounds.width - .5);
      const y = clamp((point.y - bounds.top) / bounds.height - .5);
      card.style.setProperty('--bs-tilt-x', `${(-y * 12).toFixed(2)}deg`);
      card.style.setProperty('--bs-tilt-y', `${(x * 12).toFixed(2)}deg`);
      card.style.setProperty('--bs-pointer-x', `${((x + .5) * 100).toFixed(1)}%`);
      card.style.setProperty('--bs-pointer-y', `${((y + .5) * 100).toFixed(1)}%`);
      card.classList.add('is-tilting');
    };
    const track = event => {
      if (event.pointerType !== 'mouse' || event.buttons || !desktop.matches || reduced.matches ||
          event.target.closest('button, form')) {
        reset();
        return;
      }
      point = { x: event.clientX, y: event.clientY };
      if (!frame) frame = requestAnimationFrame(draw);
    };
    card.addEventListener('pointerenter', track, { passive: true });
    card.addEventListener('pointermove', track, { passive: true });
    ['pointerleave', 'pointercancel', 'pointerdown', 'focusin'].forEach(event => card.addEventListener(event, reset));
    card.addEventListener('error', reset, true);
    entries.push(reset);
  });
  const resetAll = () => entries.forEach(reset => reset());
  desktop.addEventListener('change', resetAll);
  reduced.addEventListener('change', resetAll);
  document.addEventListener('visibilitychange', () => { if (document.hidden) resetAll(); });
  window.addEventListener('pagehide', resetAll);
  window.addEventListener('blur', resetAll);
  window.addEventListener('resize', resetAll, { passive: true });
})();
