(() => {
  'use strict';
  const form = document.querySelector('[data-chat-form]');
  if (!form) return;

  const question = form.elements.cauHoi;
  const status = form.querySelector('[data-chat-status]');
  document.querySelectorAll('[data-chat-prompt]').forEach(button => {
    button.addEventListener('click', () => {
      question.value = button.dataset.chatPrompt;
      question.focus();
    });
    button.hidden = false;
  });
  document.querySelectorAll('[data-chat-example]').forEach(example => { example.hidden = true; });
  let pending = false;
  question.addEventListener('keydown', event => {
    if (event.key === 'Enter' && !event.shiftKey && !event.isComposing) {
      event.preventDefault();
      form.requestSubmit();
    }
  });
  form.addEventListener('submit', event => {
    if (pending) { event.preventDefault(); return; }
    pending = true;
    if (!event.defaultPrevented) status.textContent = 'BeautyShop đang xử lý câu hỏi…';
  });
  window.addEventListener('pageshow', () => { pending = false; status.textContent = ''; });
  document.querySelector('[data-chat-answer]')?.focus();
})();
