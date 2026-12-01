for (const input of document.querySelectorAll('input[type=file][name=tep]')) {
  const form = input.form;
  const preview = document.createElement('div');
  const note = document.createElement('p');
  note.setAttribute('role','status');
  input.closest('label').after(preview, note);
  let urls = [];
  input.addEventListener('change', () => {
    urls.forEach(URL.revokeObjectURL);
    urls = [];
    preview.replaceChildren();
    for (const file of [...input.files].slice(0,4)) {
      const video = ['video/webm','video/mp4'].includes(file.type);
      if (!video && !['image/jpeg','image/png','image/webp'].includes(file.type)) continue;
      const media = document.createElement(video ? 'video' : 'img');
      media.width = 160;
      if (video) { media.controls = true; media.preload = 'metadata'; } else media.alt = 'Ảnh bằng chứng đã chọn';
      const url = URL.createObjectURL(file);
      urls.push(url);
      media.src = url;
      preview.append(media);
    }
    note.textContent = input.files.length + ' tệp đã chọn.';
  });
  let sending = false;
  form.addEventListener('submit', event => {
    if (!input.files.length) return;
    event.preventDefault();
    if (sending) return;
    sending = true;
    const xhr = new XMLHttpRequest();
    xhr.open('POST',form.action);
    xhr.upload.onprogress = e => {
      note.textContent = e.lengthComputable ? 'Đang gửi ' + Math.round(100*e.loaded/e.total) + '%' : 'Đang gửi…';
    };
    xhr.onloadend = () => {
      sending = false;
      const error = xhr.status === 200 && new DOMParser().parseFromString(xhr.responseText,'text/html')
        .querySelector('main .form-error, main [role=alert]');
      if (error && error.textContent.trim()) {
        note.textContent = error.textContent.trim();
        return;
      }
      if (xhr.status === 200 && xhr.responseURL && new URL(xhr.responseURL).pathname !== new URL(form.action).pathname) {
        location.assign(xhr.responseURL);
      } else {
        note.textContent = xhr.status === 413 ? 'Tệp vượt giới hạn tải lên.' :
          'Chưa xác nhận được yêu cầu. Kiểm tra hồ sơ trước khi gửi lại.';
      }
    };
    xhr.send(new FormData(form));
  });
}
