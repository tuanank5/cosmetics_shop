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
  const errorMessage = panel.querySelector('[data-assistant-error]');
  let pending = false;
  let idleTimer;
  let lastFailed = false;
  function pose(value, duration) {
    clearTimeout(idleTimer);
    launch.dataset.state = panel.dataset.state = value;
    if (duration) idleTimer = setTimeout(() => pose('idle'), duration);
  }
  function visibility() {
    launch.classList.toggle('robot-paused', document.hidden);
    panel.classList.toggle('robot-paused', document.hidden);
  }
  document.addEventListener('visibilitychange', visibility);
  visibility();
  launch.addEventListener('pointermove', event => {
    if (event.pointerType !== 'mouse') return;
    const bounds = launch.getBoundingClientRect();
    for (const [axis, ratio] of [['x', (event.clientX - bounds.left) / bounds.width],
                                ['y', (event.clientY - bounds.top) / bounds.height]]) {
      launch.style.setProperty('--gaze-' + axis, (ratio - 0.5) * 4 + 'px');
    }
  });
  launch.addEventListener('pointerleave', () => {
    launch.style.removeProperty('--gaze-x');
    launch.style.removeProperty('--gaze-y');
  });
  launch.setAttribute('role', 'button');
  launch.addEventListener('keydown', event => {
    if (event.key === ' ') {
      event.preventDefault();
      if (!event.repeat) launch.click();
    }
  });
  launch.addEventListener('click', e => {
    if (e.ctrlKey || e.metaKey) return;
    e.preventDefault();
    panel.showModal();
    launch.setAttribute('aria-expanded', 'true');
    pose(pending ? 'thinking' : lastFailed ? 'error' : 'greeting', pending || lastFailed ? 0 : 900);
    field.focus();
  });
  panel.querySelector('[data-assistant-close]').addEventListener('click', () => panel.close());
  panel.addEventListener('close', () => {
    launch.setAttribute('aria-expanded', 'false');
    pose('idle');
    launch.focus();
  });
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
    lastFailed = false;
    if (panel.open) pose('thinking');
    errorMessage.textContent = '';
    submit.disabled = true;
    field.readOnly = true;
    retry.hidden = true;
    const question = field.value.trim();
    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), 18000);
    state.textContent = 'Đang tìm thông tin…';
    feed.setAttribute('aria-busy', 'true');
    const read = async response => {
      const page = new DOMParser().parseFromString(await response.text(), 'text/html');
      if (!response.ok) throw new Error(page.querySelector('[data-chat-form] [role=alert]')?.textContent.trim()
        || 'Chưa thể tải câu trả lời (HTTP ' + response.status + ').');
      return page;
    };
    try {
      const options = {credentials: 'same-origin', signal: controller.signal};
      const page = await read(await fetch(form.action, options));
      const csrf = page.querySelector('[data-chat-form] input[name=_csrf]');
      if (!csrf) throw new Error('Phiên tư vấn đã hết hạn.');
      const answer = await read(await fetch(form.action, {...options, method:'POST',
        body:new URLSearchParams({cauHoi:question, _csrf:csrf.value})}));
      const reply = answer.querySelector('[data-chat-answer]');
      if (!reply) throw new Error(answer.querySelector('#cauHoi-error, [data-chat-form] [role=alert]')?.textContent.trim() || 'Vui lòng kiểm tra câu hỏi rồi gửi lại.');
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
      time.textContent = now.toLocaleTimeString('vi-VN',{timeZone:'Asia/Ho_Chi_Minh',hour:'2-digit',minute:'2-digit'});
      item.append(time);
      feed.append(item);
      lastFailed = !!reply.querySelector('.chat-service-notice');
      if (lastFailed) {
        retry.hidden = false;
      } else {
        field.value = '';
      }
      if (panel.open) pose(lastFailed ? 'error' : 'speaking', lastFailed ? 0 : 1600);
      prompts.hidden = true;
      state.textContent = lastFailed ? 'AI chưa sẵn sàng' : 'Sẵn sàng';
      feed.scrollTop = feed.scrollHeight;
    } catch (error) {
      lastFailed = true;
      if (panel.open) pose('error');
      state.textContent = 'Tạm gián đoạn';
      errorMessage.textContent = error.name === 'AbortError' ? 'Yêu cầu đã quá hạn.' : 'Chưa nhận được phản hồi. ' + (error instanceof TypeError ? 'Kiểm tra kết nối.' : error.message);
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
