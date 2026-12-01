(() => {
  'use strict';
  function fallback(image) {
    const path = image.dataset.chatImageFallback;
    if (path) {
      delete image.dataset.chatImageFallback;
      image.src = path;
    }
  }
  document.addEventListener('error', event => {
    if (event.target instanceof HTMLImageElement) fallback(event.target);
  }, true);
  document.querySelectorAll('[data-chat-image-fallback]').forEach(image => {
    if (image.complete && !image.naturalWidth) fallback(image);
  });
  const panel = document.querySelector('#assistant-panel');
  const launch = document.querySelector('.assistant-launch');
  if (!panel?.showModal || !launch) return;
  const form = panel.querySelector('form.assistant-compose');
  const field = form.elements.cauHoi;
  const feed = panel.querySelector('[role=log]');
  const state = panel.querySelector('[role=status]');
  const retry = panel.querySelector('[data-assistant-retry]');
  const prompts = panel.querySelector('.assistant-prompts');
  const submit = form.querySelector('[type=submit]');
  let pending = false;
  launch.addEventListener('click', e => {
    if (e.ctrlKey || e.metaKey) return;
    e.preventDefault();
    panel.showModal();
    field.focus();
  });
  panel.querySelector('[data-assistant-close]').addEventListener('click', () => panel.close());
  panel.addEventListener('close', () => launch.focus());
  prompts.addEventListener('click', e => {
    if (!pending && e.target.tagName === 'BUTTON') {
      field.value = e.target.textContent;
      form.requestSubmit();
    }
  });
  field.addEventListener('keydown', e => {
    if (e.key === 'Enter' && !e.shiftKey && !e.isComposing) {
      e.preventDefault();
      form.requestSubmit();
    }
  });
  retry.addEventListener('click', () => form.requestSubmit());
  form.addEventListener('submit', async event => {
    event.preventDefault();
    if (pending || !field.value.trim()) return;
    pending = true;
    submit.disabled = true;
    field.readOnly = true;
    retry.hidden = true;
    const question = field.value.trim();
    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), 18000);
    state.textContent = 'Đang tìm thông tin…';
    feed.setAttribute('aria-busy', 'true');
    const read = async response => {
      if (!response.ok) throw new Error(response.status === 429 ? 'Bạn đã gửi nhiều câu hỏi. Hãy thử lại sau một phút.' : 'Chưa thể tải câu trả lời.');
      return new DOMParser().parseFromString(await response.text(), 'text/html');
    };
    try {
      const options = {credentials: 'same-origin', signal: controller.signal};
      const page = await read(await fetch(form.action, options));
      const csrf = page.querySelector('[data-chat-form] input[name=_csrf]');
      if (!csrf) throw new Error('Phiên tư vấn đã hết hạn.');
      const answer = await read(await fetch(form.action, {...options, method:'POST',
        body:new URLSearchParams({cauHoi:question, _csrf:csrf.value})}));
      const reply = answer.querySelector('[data-chat-answer]');
      if (!reply) throw new Error('Vui lòng kiểm tra câu hỏi rồi gửi lại.');
      const own = answer.querySelector('.chat-message--user p');
      if (own) {
        const bubble = document.createElement('p');
        bubble.className = 'assistant-question';
        bubble.textContent = own.textContent;
        feed.append(bubble);
      }
      const item = document.importNode(reply, true);
      item.className = 'assistant-reply';
      const time = document.createElement('time');
      const now = new Date();
      time.dateTime = now.toISOString();
      time.textContent = now.toLocaleTimeString('vi-VN',{hour:'2-digit',minute:'2-digit'});
      item.append(time);
      feed.append(item);
      field.value = '';
      prompts.hidden = true;
      state.textContent = '';
      feed.scrollTop = feed.scrollHeight;
    } catch (error) {
      state.textContent = error.name === 'AbortError' ? 'Yêu cầu đã quá hạn.' : 'Chưa nhận được phản hồi. ' + (error instanceof TypeError ? 'Kiểm tra kết nối.' : error.message);
      retry.hidden = false;
    } finally {
      clearTimeout(timer);
      feed.removeAttribute('aria-busy');
      pending = false;
      submit.disabled = false;
      field.readOnly = false;
    }
  });
})();
