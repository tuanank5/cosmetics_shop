(() => {
  const room = document.querySelector('[data-support-room]');
  if (!room) return;
  const form = room.querySelector('[data-support-form]');
  const feed = room.querySelector('[data-support-status]').parentElement.querySelector('.support-feed');
  const status = room.querySelector('[data-support-status]');
  const error = room.querySelector('[data-support-error]');
  const old = room.querySelector('[data-support-older]');
  const empty = room.querySelector('[data-support-empty]');
  const send = form.querySelector('[type=submit]');
  let cursor = 0;
  let earliest = 0;
  let loading = false;
  let refreshAgain = false;
  let online = false;
  let closed = false;
  let socket;
  let retryTimer;
  let delay = 1000;
  let requestText;
  const csrf = form.querySelector('input[name=_csrf]');
  const post = (url, data) => fetch(url,{
    method:'POST',body:new URLSearchParams({...data,[csrf.name]:csrf.value}),
    credentials:'same-origin',redirect:'error',signal:AbortSignal.timeout(8000)
  });
  async function load(older = false) {
    if (loading) { if (!older) refreshAgain = true; return; }
    if (closed) return;
    loading = true;
    try {
      const url = new URL(form.action);
      if (older && earliest) url.searchParams.set('before',earliest);
      else if (cursor) url.searchParams.set('after',cursor);
      const response = await fetch(url,{redirect:'error',signal:AbortSignal.timeout(8000)});
      if ([401,403,404].includes(response.status)) {
        closed = true;
        socket?.close();
        send.disabled = true;
        status.textContent = 'Phiên hoặc quyền truy cập đã hết hiệu lực.';
        return;
      }
      if (!response.ok) throw new Error();
      const rows = await response.json();
      const stay = feed.scrollHeight - feed.scrollTop - feed.clientHeight < 40;
      const previousHeight = feed.scrollHeight;
      const fragment = document.createDocumentFragment();
      for (const item of rows) {
        const li = document.createElement('li');
        if (item.nhanVien === (room.dataset.admin === 'true')) li.dataset.own = '';
        const title = document.createElement('strong');
        title.textContent = item.nhanVien ? 'Nhân viên' : 'Khách hàng';
        const time = document.createElement('time');
        time.textContent = ' · ' + item.ngay;
        const text = document.createElement('p');
        text.textContent = item.text;
        li.append(title,time,text);
        fragment.append(li);
        cursor = Math.max(cursor,item.id);
        earliest = earliest ? Math.min(earliest,item.id) : item.id;
      }
      if (older) {
        feed.prepend(fragment);
        feed.scrollTop += feed.scrollHeight - previousHeight;
      } else {
        feed.append(fragment);
        if (stay) feed.scrollTop = feed.scrollHeight;
      }
      if (older || !previousHeight) old.hidden = rows.length < 40;
      if (rows.length) empty.hidden = true;
      if (!older && rows.length) {
        post(room.dataset.read,{last:cursor}).catch(() => {});
        if (rows.length === 40 && previousHeight) refreshAgain = true;
      }
      status.textContent = online ? 'Đã kết nối trực tiếp' : 'Đang kết nối lại · Tin được cập nhật định kỳ';
    } catch {
      status.textContent = 'Chưa tải được tin nhắn. Đang thử kết nối lại…';
    } finally {
      loading = false;
      if (refreshAgain) {
        refreshAgain = false;
        load();
      }
    }
  }
  function connect() {
    if (closed) return;
    const url = new URL(room.dataset.socket,location.href);
    url.protocol = location.protocol === 'https:' ? 'wss:' : 'ws:';
    socket = new WebSocket(url,['v12.stomp']);
    socket.addEventListener('open',() => socket.send('CONNECT\naccept-version:1.2\nheart-beat:0,0\n\n\0'));
    socket.addEventListener('message',event => {
      for (const frame of event.data.split('\0')) {
        if (frame.startsWith('CONNECTED')) {
          socket.send('SUBSCRIBE\nid:room\ndestination:/topic/support/' + room.dataset.id + '\nack:auto\n\n\0');
          online = true;
          delay = 1000;
          load();
        } else if (frame.startsWith('MESSAGE')) load();
      }
    });
    socket.addEventListener('close',() => {
      online = false;
      if (closed) return;
      status.textContent = 'Đang kết nối lại · Tin được cập nhật định kỳ';
      retryTimer = setTimeout(connect,delay);
      delay = Math.min(15000,delay * 2);
    });
  }
  old.addEventListener('click',() => load(true));
  form.addEventListener('submit',async event => {
    event.preventDefault();
    if (send.disabled || !form.elements.text.value.trim()) return;
    const text = form.elements.text.value;
    if (requestText !== text) form.elements.requestId.value = '';
    form.elements.requestId.value ||= crypto.randomUUID();
    requestText = text;
    error.textContent = '';
    send.disabled = true;
    form.elements.text.readOnly = true;
    try {
      const response = await post(form.action,{requestId:form.elements.requestId.value,text});
      if (!response.ok) throw new Error(response.status === 429 ? 'Vui lòng chờ một phút trước khi gửi thêm.' : 'Chưa gửi được tin. Hãy thử lại.');
      form.reset();
      form.elements.requestId.value = '';
      await load();
    } catch (failure) {
      error.textContent = failure.name === 'Error' ? failure.message : 'Chưa xác nhận được tin. Bạn có thể gửi lại.';
    } finally {
      send.disabled = closed;
      form.elements.text.readOnly = false;
    }
  });
  connect();
  load();
  const polling = setInterval(() => load(),5000);
  addEventListener('pagehide',() => {
    closed = true;
    clearTimeout(retryTimer);
    clearInterval(polling);
    socket?.close();
  });
  addEventListener('pageshow',event => { if (event.persisted) location.reload(); });
})();
