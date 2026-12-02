(() => {
  const config = document.querySelector('[data-analytics-widgets]');
  if (!config) return;
  const widgets = [
    ['assistant-panel', config.dataset.analyticsAi],
    ['contact-panel', config.dataset.analyticsSupport],
  ];

  for (const [id, url] of widgets) {
    const widget = document.getElementById(id);
    let last = 0;
    widget?.addEventListener('toggle', () => {
      const now = Date.now();
      if (!widget.open || now - last < 1000) return;
      last = now;
      void fetch(url, {
        method: 'POST', credentials: 'same-origin', referrerPolicy: 'no-referrer',
        headers: { [config.dataset.csrfHeader]: config.dataset.csrfToken },
      }).catch(() => {});
    });
  }
})();
