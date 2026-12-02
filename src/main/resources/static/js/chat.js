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
  const send = form.querySelector('button[type=submit]');
  let pending = false;
  question.addEventListener('keydown', event => {
    if (event.key === 'Enter' && !event.shiftKey && !event.isComposing) {
      event.preventDefault();
      form.requestSubmit();
    }
  });
  form.addEventListener('submit', event => {
    if (pending) { event.preventDefault(); return; }
    if (event.defaultPrevented) return;
    pending = true;
    send.disabled = true;
    status.textContent = 'BeautyShop đang xử lý câu hỏi…';
  });
  window.addEventListener('pageshow', () => { pending = false; send.disabled = false; status.textContent = ''; });
  document.querySelector('[data-chat-answer]')?.focus();
})();
