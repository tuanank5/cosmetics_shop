(() => {
  const page = document.querySelector('[data-live-support]');
  if (!page) return;

  const room = page.querySelector('[data-live-room]');
  const inbox = page.querySelector('[data-live-inbox]');
  const form = room?.querySelector('[data-live-compose]');
  const feed = room?.querySelector('.support-feed');
  const error = room?.querySelector('[data-live-error]');
  const connection = page.querySelector('[data-live-connection]');
  const older = room?.querySelector('[data-live-older]');
  const reopen = room?.querySelector('[data-live-reopen]');
  const resolve = room?.querySelector('[data-live-resolve]');
  const audit = room?.querySelector('[data-live-audit]');
  const labels = { MOI: 'Mới', DA_TRA_LOI: 'Đã trả lời', DA_XU_LY: 'Đã xử lý' };
  const time = new Intl.DateTimeFormat('vi-VN', {
    timeZone: 'Asia/Ho_Chi_Minh', day: '2-digit', month: '2-digit', year: 'numeric',
    hour: '2-digit', minute: '2-digit', second: '2-digit', hourCycle: 'h23'
  });
  function gioVietNam(iso) {
    if (!iso || !/(?:Z|[+-]\d{2}:\d{2})$/i.test(iso)) return iso || '';
    const date = new Date(iso);
    if (Number.isNaN(date.getTime())) return iso;
    const p = Object.fromEntries(time.formatToParts(date).map(part => [part.type, part.value]));
    return p.day + '/' + p.month + '/' + p.year + ' ' + p.hour + ':' + p.minute + ':' + p.second;
  }

  let first = '';
  let last = '';
  let lastRead = '';
  let reading = false;
  let socket;
  let timer;
  let polling;
  let delay = 1000;
  let online = false;
  let ended = false;
  let refreshing = false;
  let queued = false;
  let pendingMessage;
  let lastInbox;

  function connectionText(text) {
    if (connection) connection.textContent = text;
  }

  function stop() {
    ended = true;
    clearTimeout(timer);
    clearInterval(polling);
    socket?.close();
    if (form) form.querySelector('[type=submit]').disabled = true;
    if (reopen) reopen.disabled = true;
    if (resolve) resolve.disabled = true;
  }

  async function request(url, fields) {
    const options = { redirect: 'manual', signal: AbortSignal.timeout(8000) };
    if (fields) {
      options.method = 'POST';
      options.headers = { [page.dataset.csrfHeader]: page.dataset.csrfToken };
      options.body = new URLSearchParams(fields);
    }
    const response = await fetch(url, options);
    if (response.type === 'opaqueredirect' || [401, 403].includes(response.status)) {
      stop();
      connectionText('Phiên hỗ trợ đã hết hiệu lực. Hãy đăng nhập lại.');
    }
    if (!response.ok) {
      const message = {
        400: 'Tin nhắn hoặc yêu cầu không hợp lệ.',
        404: 'Không tìm thấy cuộc chat hoặc tin nhắn.',
        409: 'Cuộc chat hoặc yêu cầu đã thay đổi. Hãy kiểm tra rồi thử lại.',
        429: 'Bạn đã gửi nhiều tin. Vui lòng chờ một phút.'
      }[response.status];
      throw new Error(message || 'Chưa xác nhận được yêu cầu. Hãy thử lại.');
    }
    return response;
  }

  async function refreshInbox() {
    if (!inbox) return;
    const source = new URL(inbox.dataset.source, location.href);
    const data = await (await request(source)).json();
    const signature = JSON.stringify(data);
    if (signature === lastInbox) return;
    lastInbox = signature;
    const rows = inbox.querySelector('[data-live-rooms]');
    const focus = rows.contains(document.activeElement) ? document.activeElement.href : null;
    rows.replaceChildren(...data.phong.map(item => {
      const li = document.createElement('li');
      const a = document.createElement('a');
      const url = new URL(inbox.dataset.base + '/' + item.maCuoc, location.href);
      url.search = source.search;
      a.href = url.href;
      a.textContent = 'Cuộc chat ' + item.maCuoc.slice(0, 8);
      if (item.maCuoc === room?.dataset.room) a.setAttribute('aria-current', 'page');
      const p = document.createElement('p');
      p.textContent = labels[item.trangThai] + ' · ' + item.chuaDoc + ' chưa đọc';
      li.append(a, p);
      return li;
    }));
    if (focus) Array.from(rows.querySelectorAll('a')).find(link => link.href === focus)?.focus({ preventScroll: true });
    inbox.querySelector('[data-live-unread]').textContent = data.chuaDoc;
    inbox.querySelector('[data-live-inbox-empty]').hidden = data.phong.length > 0;
    inbox.querySelector('[data-live-next]').hidden = !data.conTrang;
  }

  function displayState(state) {
    room.dataset.state = state;
    room.querySelector('[data-live-state]').textContent = labels[state];
    const closed = state === 'DA_XU_LY';
    form.hidden = closed;
    reopen.hidden = !closed;
    if (resolve) resolve.hidden = closed;
  }

  function renderMessages(items, prepend) {
    if (!items.length) return;
    const scrollHeight = feed.scrollHeight;
    const atEnd = scrollHeight - feed.scrollTop - feed.clientHeight < 40;
    const messages = document.createDocumentFragment();
    const senders = document.createDocumentFragment();
    for (const message of items) {
      const li = document.createElement('li');
      if (message.tuAdmin === Boolean(inbox)) li.dataset.own = '';
      const author = document.createElement('strong');
      author.textContent = message.tuAdmin ? 'Admin' : 'Khách hàng';
      const stamp = document.createElement('time');
      stamp.dateTime = message.ngay;
      stamp.textContent = ' · ' + gioVietNam(message.ngay);
      const text = document.createElement('p');
      text.textContent = message.text;
      li.append(author, stamp, text);
      messages.append(li);
      if (audit) {
        const sender = document.createElement('li');
        sender.textContent = 'Tin #' + message.id + ' · ' + author.textContent + ' #' + message.maNguoiGui;
        senders.append(sender);
      }
    }
    const auditSenders = audit?.querySelector('[data-live-senders]');
    if (prepend) {
      feed.prepend(messages);
      auditSenders?.prepend(senders);
      first = items[0].id;
      feed.scrollTop += feed.scrollHeight - scrollHeight;
    } else {
      feed.append(messages);
      auditSenders?.append(senders);
      first ||= items[0].id;
      last = items.at(-1).id;
      if (atEnd) feed.scrollTop = feed.scrollHeight;
    }
    room.querySelector('[data-live-empty]').hidden = true;
  }

  async function markRead() {
    if (ended || !last || reading || last === lastRead || document.visibilityState !== 'visible') return;
    const area = feed.getBoundingClientRect();
    if (area.bottom <= 0 || area.top >= innerHeight || feed.scrollHeight - feed.scrollTop - feed.clientHeight >= 40) return;
    const cursor = last;
    reading = true;
    try {
      await request(room.dataset.read, { last: cursor });
      lastRead = cursor;
    } catch {
      // Giữ cursor chưa xác nhận để thử lại trong lần đồng bộ sau.
    } finally {
      reading = false;
    }
  }

  async function loadMessages(prepend) {
    const url = new URL(room.dataset.history, location.href);
    if (prepend) url.searchParams.set('before', first);
    let more = false;
    do {
      const append = !prepend && Boolean(last);
      if (append) url.searchParams.set('after', last);
      const data = await (await request(url)).json();
      displayState(data.trangThai);
      renderMessages(data.tin, prepend);
      if (prepend || !append) older.hidden = !data.conTin;
      more = append && data.conTin;
    } while (more && !ended);
    if (!prepend) await markRead();
  }

  async function refreshAudit() {
    if (!audit?.open) return;
    const events = await (await request(audit.dataset.source)).json();
    audit.querySelector('[data-live-events]').replaceChildren(...events.map(event => {
      const li = document.createElement('li');
      li.textContent = labels[event.cu] + ' → ' + labels[event.moi] + ' · tài khoản #' + event.maNguoiThucHien
        + ' · ' + gioVietNam(event.ngay);
      return li;
    }));
  }

  async function refresh() {
    if (ended) return;
    if (refreshing) { queued = true; return; }
    refreshing = true;
    try {
      await Promise.all([room ? loadMessages(false) : null, refreshInbox(), refreshAudit()]);
      if (!ended) connectionText(online ? 'Đã kết nối trực tiếp' : 'Đang kết nối lại · Tin được cập nhật định kỳ');
    } catch {
      if (!ended) connectionText('Chưa đồng bộ được tin. Đang thử lại…');
    } finally {
      refreshing = false;
      if (queued) { queued = false; refresh(); }
    }
  }

  function retry() {
    online = false;
    if (ended) return;
    connectionText('Đang kết nối lại · Tin được cập nhật định kỳ');
    timer = setTimeout(connect, delay);
    delay = Math.min(delay * 2, 15000);
  }

  function connect() {
    if (ended) return;
    const url = new URL(page.dataset.socket, location.href);
    url.protocol = location.protocol === 'https:' ? 'wss:' : 'ws:';
    try {
      socket = new WebSocket(url, ['v12.stomp']);
    } catch {
      retry();
      return;
    }
    socket.addEventListener('open', () => {
      socket.send('CONNECT\naccept-version:1.2\nheart-beat:0,0\n'
        + page.dataset.csrfHeader + ':' + page.dataset.csrfToken + '\n\n\0');
    });
    socket.addEventListener('message', event => {
      for (const frame of event.data.split('\0')) {
        if (frame.startsWith('CONNECTED')) {
          if (room) socket.send('SUBSCRIBE\nid:room\ndestination:/topic/live-support/room/' + room.dataset.room + '\n\n\0');
          if (inbox) socket.send('SUBSCRIBE\nid:inbox\ndestination:/topic/live-support/inbox\n\n\0');
          online = true;
          delay = 1000;
          refresh();
        } else if (frame.startsWith('MESSAGE')) {
          refresh();
        }
      }
    });
    socket.addEventListener('close', retry);
  }

  older?.addEventListener('click', async () => {
    if (ended || !first || older.disabled) return;
    older.disabled = true;
    try { await loadMessages(true); }
    catch (failure) { error.textContent = failure.message; }
    finally { older.disabled = false; }
  });

  form?.addEventListener('submit', async event => {
    event.preventDefault();
    const submit = form.querySelector('[type=submit]');
    const field = form.elements.text;
    if (ended || submit.disabled || !field.value.trim()) return;
    if (pendingMessage?.text !== field.value) pendingMessage = { requestId: crypto.randomUUID(), text: field.value };
    submit.disabled = true;
    field.readOnly = true;
    error.textContent = '';
    try {
      await request(form.action, pendingMessage);
      pendingMessage = null;
      form.reset();
    } catch (failure) {
      error.textContent = failure.message;
    } finally {
      submit.disabled = ended;
      field.readOnly = false;
      refresh();
    }
  });

  for (const [button, action] of [[reopen, 'reopen'], [resolve, 'resolve']]) {
    button?.addEventListener('click', async () => {
      button.disabled = true;
      error.textContent = '';
      try { await request(room.dataset[action], {}); }
      catch (failure) { error.textContent = failure.message; }
      finally { button.disabled = ended; refresh(); }
    });
  }

  audit?.addEventListener('toggle', refresh);
  if (feed) {
    feed.addEventListener('scroll', markRead, { passive: true });
    new IntersectionObserver(markRead).observe(feed);
  }
  document.addEventListener('visibilitychange', () => {
    if (document.visibilityState === 'visible') refresh();
  });
  polling = setInterval(refresh, 5000);
  connect();
  refresh();
  addEventListener('pagehide', stop);
  addEventListener('pageshow', event => { if (event.persisted) location.reload(); });
})();
