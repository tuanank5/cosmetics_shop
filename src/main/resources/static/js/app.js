(() => {
  'use strict';
  const reviewReturn = document.querySelector('[data-review-return-focus]');
  if (reviewReturn) requestAnimationFrame(() => reviewReturn.focus());

  const listStart = document.querySelector('[data-scroll-list-start], [data-admin-list-start]');
  const adminUpdate = document.querySelector('[data-admin-restore-focus]');
  if (adminUpdate) requestAnimationFrame(() => adminUpdate.focus());
  if (listStart) {
    const rowId = new RegExp(`^${listStart.dataset.scrollListStart || 'admin-row'}-\\d+$`);
    const rowSelector = '[data-scroll-row], [id^="admin-row-"]';
    window.addEventListener('pageshow', (event) => {
      const back = event.persisted || performance.getEntriesByType('navigation')[0]?.type === 'back_forward';
      const remembered = back ? history.state?.listRowFocus : null;
      const id = remembered || location.hash.slice(1);
      if (!rowId.test(id)) return;
      if (remembered) history.replaceState({ ...history.state, listRowFocus: null }, '');
      const candidate = document.getElementById(id);
      const target = candidate?.matches(rowSelector) ? candidate : listStart;
      requestAnimationFrame(() => {
        if (target.closest('[inert]')) return;
        target.scrollIntoView({ block: 'nearest', inline: 'nearest' });
        target.focus({ preventScroll: true });
      });
    });
    document.addEventListener('click', (event) => {
      if (event.defaultPrevented || event.button !== 0 || event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;
      const link = event.target.closest?.('[data-scroll-entry], [data-admin-entry]');
      const target = link?.closest(rowSelector);
      if (target && rowId.test(target.id)) history.replaceState({ ...history.state, listRowFocus: target.id }, '');
    });
  }

  const menu = document.querySelector('.header-menu');
  const adminMenu = document.querySelector('.admin-menu');
  const discovery = menu?.querySelector('.nav-discovery');
  const desktop = window.matchMedia('(min-width: 1100px)');
  const closeGroups = (container) => {
    container.querySelectorAll('details[open]').forEach((group) => { group.open = false; });
  };
  document.querySelectorAll('.header-menu, .admin-menu, .nav-discovery').forEach((container) => {
    container.addEventListener('toggle', () => {
      if (!container.open) closeGroups(container);
    });
  });
  if (menu) {
    menu.open = desktop.matches;
    desktop.addEventListener('change', () => {
      const focusInMenu = menu.contains(document.activeElement);
      closeGroups(menu);
      menu.open = desktop.matches;
      if (focusInMenu) menu.querySelector(desktop.matches ? '.nav-links a' : 'summary').focus();
    });
  }
  if (discovery) {
    const summary = discovery.querySelector('summary');
    const panel = discovery.querySelector('.nav-discovery-panel');
    const closeDiscovery = panel.querySelector('[data-close-discovery]');
    const updateExpanded = () => summary.setAttribute('aria-expanded', String(discovery.open));
    discovery.addEventListener('toggle', updateExpanded);
    updateExpanded();
    closeDiscovery.addEventListener('click', () => {
      discovery.open = false;
      summary.focus();
    });
    closeDiscovery.hidden = false;
  }
  [menu, adminMenu].filter(Boolean).forEach((container) => {
    container.addEventListener('keydown', (event) => {
      if (event.key === 'Escape' && container.open) {
        const expanded = event.target.closest('details[open]');
        if (expanded && (expanded !== menu || !desktop.matches)) {
          expanded.open = false;
          expanded.querySelector('summary').focus();
          event.preventDefault();
        }
      }
    });
  });
  const removeBrokenCommerceImage = image => { image.hidden = true; };
  document.addEventListener('error', event => {
    if (event.target.matches?.('[data-commerce-image]')) removeBrokenCommerceImage(event.target);
  }, true);
  document.querySelectorAll('[data-commerce-image]').forEach(image => {
    if (image.complete && image.naturalWidth === 0) removeBrokenCommerceImage(image);
  });
  const skuImage = document.querySelector('[data-sku-image]');
  if (skuImage) {
    const badge = skuImage.parentElement.querySelector('[data-sku-illustration]');
    const showFallback = () => {
      if (skuImage.dataset.fallback) {
        const fallback = skuImage.dataset.fallback;
        delete skuImage.dataset.fallback;
        if (badge) badge.hidden = skuImage.dataset.fallbackIllustration !== 'true';
        skuImage.alt = skuImage.dataset.fallbackAlt;
        skuImage.src = fallback;
        return;
      }
      skuImage.hidden = true;
      if (badge) badge.hidden = true;
      skuImage.parentElement.querySelector('.store-placeholder').hidden = false;
    };
    skuImage.addEventListener('error', showFallback);
    if (skuImage.complete && skuImage.naturalWidth === 0) showFallback();
  }

  const productGallery = document.querySelector('[data-product-gallery]');
  if (productGallery) {
    const image = productGallery.querySelector('[data-gallery-main]');
    const badge = productGallery.querySelector('[data-gallery-illustration]');
    const placeholder = productGallery.querySelector('[data-gallery-placeholder]');
    const navigation = productGallery.querySelector('[data-gallery-thumbs]');
    const thumbs = [...productGallery.querySelectorAll('[data-gallery-thumb]')];
    const primary = { url: image.getAttribute('src'), alt: image.alt };
    const show = (source, illustration = false) => {
      for (const button of thumbs) button.setAttribute('aria-pressed', String(button.dataset.url === source.url));
      image.hidden = false;
      badge.hidden = !illustration;
      placeholder.hidden = true;
      image.alt = source.alt;
      image.src = source.url;
    };
    const showFallback = () => {
      const url = image.getAttribute('src');
      if (url !== primary.url && url !== image.dataset.fallback) {
        show(primary);
      } else if (url === primary.url && image.dataset.fallback && image.dataset.fallback !== url) {
        show({ url: image.dataset.fallback, alt: image.dataset.fallbackAlt }, image.dataset.fallbackIllustration === 'true');
      } else {
        image.hidden = true;
        badge.hidden = true;
        placeholder.hidden = false;
      }
    };
    image.addEventListener('error', showFallback);
    if (image.complete && image.naturalWidth === 0) showFallback();
    for (const button of thumbs) button.addEventListener('click', () => show(button.dataset));
    if (navigation) {
      navigation.hidden = false;
      navigation.addEventListener('keydown', event => {
        const index = thumbs.indexOf(event.target);
        if (index < 0 || !['ArrowLeft', 'ArrowRight', 'Home', 'End'].includes(event.key)) return;
        event.preventDefault();
        const next = event.key === 'Home' ? 0 : event.key === 'End' ? thumbs.length - 1
          : (index + thumbs.length + (event.key === 'ArrowRight' ? 1 : -1)) % thumbs.length;
        thumbs[next].focus();
        thumbs[next].click();
      });
    }
  }

  document.querySelectorAll('[data-catalog-image]').forEach((image) => {
    const media = image.closest('[data-bs-product-accordion]') || image.parentElement;
    const placeholder = media.querySelector('[data-catalog-placeholder]');
    if (!placeholder) return;
    const showPlaceholder = () => {
      if (image.dataset.main) {
        const main = image.dataset.main;
        delete image.dataset.main;
        image.closest('picture')?.querySelector('source')?.remove();
        image.src = main;
        image.closest('label')?.querySelector('.bs-product-3d__label')?.replaceChildren('Ảnh chính');
        const badge = media.querySelector('.image-illustration-badge');
        if (badge) badge.hidden = false;
        return;
      }
      const panels = media.querySelector('[data-bs-accordion-panels]');
      if (panels) {
        if (panels.contains(document.activeElement)) media.closest('.product-tile')?.querySelector('.store-card')?.focus();
        panels.hidden = true;
        media.querySelector('[data-bs-accordion-note]').hidden = true;
        media.classList.add('bs-product-3d__media--unavailable');
      } else {
        image.hidden = true;
        const badge = media.querySelector('.image-illustration-badge');
        if (badge) badge.hidden = true;
      }
      placeholder.hidden = false;
    };
    image.addEventListener('error', showPlaceholder);
    if (image.complete && image.naturalWidth === 0) showPlaceholder();
  });

  const skuUpload = document.querySelector('[data-sku-upload]');
  const skuPreview = document.querySelector('[data-sku-preview]');
  if (skuUpload && skuPreview) {
    const feedback = skuUpload.closest('fieldset')?.querySelector('[data-upload-feedback]');
    const showError = (message) => {
      if (!feedback) return;
      feedback.textContent = message;
      feedback.hidden = !message;
      skuUpload.setCustomValidity(message);
    };
    let url;
    skuUpload.addEventListener('change', () => {
      if (url) URL.revokeObjectURL(url);
      const file = skuUpload.files[0];
      url = file && ['image/jpeg', 'image/png'].includes(file.type) && file.size <= 2 * 1024 * 1024
        ? URL.createObjectURL(file) : null;
      showError(file && !url ? 'Chọn ảnh PNG hoặc JPEG tối đa 2 MB.' : '');
      skuPreview.hidden = !url;
      if (url) skuPreview.src = url;
      else skuPreview.removeAttribute('src');
    });
    skuPreview.addEventListener('load', () => {
      if (feedback && (skuPreview.naturalWidth > 2048 || skuPreview.naturalHeight > 2048)) {
        skuPreview.hidden = true;
        showError('Ảnh vượt quá 2048 × 2048 px.');
      }
    });
    skuPreview.addEventListener('error', () => {
      if (!url) return;
      skuPreview.hidden = true;
      showError('Nội dung tập tin không phải ảnh hợp lệ.');
    });
  }

  const galleryPositions = [...document.querySelectorAll('[data-gallery-position]')];
  const galleryOrder = new Map(galleryPositions.map(position => [position, position.value]));
  for (const position of galleryPositions) {
    position.addEventListener('change', () => {
      const other = galleryPositions.find(item => item !== position && item.value === position.value);
      if (other) {
        other.value = galleryOrder.get(position);
        galleryOrder.set(other, other.value);
      }
      galleryOrder.set(position, position.value);
    });
  }
  for (const slot of document.querySelectorAll('[data-gallery-slot]')) {
    const file = slot.querySelector('[data-gallery-file]');
    const preview = slot.querySelector('[data-gallery-preview]');
    const feedback = slot.querySelector('[data-gallery-feedback]');
    const remove = slot.querySelector('[data-gallery-remove]');
    const original = preview.getAttribute('src');
    let url;
    const error = message => {
      feedback.textContent = message;
      feedback.hidden = !message;
      file.setCustomValidity(message);
    };
    const refresh = () => {
      if (url) URL.revokeObjectURL(url);
      const chosen = file.files[0];
      const allowed = chosen && ['image/jpeg', 'image/png'].includes(chosen.type) && chosen.size <= 2 * 1024 * 1024;
      url = allowed ? URL.createObjectURL(chosen) : null;
      error(chosen && !allowed ? 'Chọn ảnh PNG hoặc JPEG tối đa 2 MB.' : '');
      const source = url || (remove?.checked ? null : original);
      preview.hidden = !source;
      if (source) preview.src = source;
      else preview.removeAttribute('src');
    };
    file.addEventListener('change', () => {
      if (file.files.length && remove) remove.checked = false;
      refresh();
    });
    remove?.addEventListener('change', () => {
      if (remove.checked) file.value = '';
      refresh();
    });
    preview.addEventListener('load', () => {
      if (url && (preview.naturalWidth > 2048 || preview.naturalHeight > 2048)) {
        preview.hidden = true;
        error('Ảnh vượt quá 2048 × 2048 px.');
      }
    });
    preview.addEventListener('error', () => {
      preview.hidden = true;
      if (url) error('Nội dung tập tin không phải ảnh hợp lệ.');
    });
  }

  document.querySelectorAll('.cart-edit').forEach((form) => {
    const input = form.elements.quantity;
    const error = form.querySelector('.field-error');
    const steps = form.querySelectorAll('[data-cart-step]');
    const refresh = () => {
      const value = input.valueAsNumber;
      const maximum = Number(input.max);
      steps.forEach((button) => {
        button.disabled = button.dataset.cartStep === '1' ? value >= maximum || maximum === 0 : value <= 0;
      });
      if (input.validity.valid) {
        input.removeAttribute('aria-invalid');
        error.textContent = '';
      } else if (input.hasAttribute('aria-invalid')) {
        error.textContent = `Nhập số nguyên từ 0 đến ${input.max}.`;
      }
    };
    steps.forEach((button) => {
      button.hidden = false;
      button.addEventListener('click', () => {
        if (button.dataset.cartStep === '1') input.stepUp();
        else input.stepDown();
        refresh();
      });
    });
    input.addEventListener('input', refresh);
    input.addEventListener('invalid', (event) => {
      event.preventDefault();
      input.setAttribute('aria-invalid', 'true');
      refresh();
      input.focus();
    });
    form.addEventListener('submit', () => {
      if (input.valueAsNumber === 0) form.dataset.confirm = form.dataset.zeroConfirm;
      else delete form.dataset.confirm;
    });
    refresh();
  });

  const catalogFilters = document.querySelector('[data-catalog-filters]');
  if (catalogFilters) {
    const targets = ['#categories', '#brands', '#skin-type'];
    const revealAnchor = () => {
      if (targets.includes(location.hash)) catalogFilters.open = true;
    };
    revealAnchor();
    window.addEventListener('hashchange', revealAnchor);
    catalogFilters.addEventListener('toggle', () => {
      document.querySelectorAll('[data-catalog-filter-pages] a, .catalog-results .store-card').forEach((link) => {
        const url = new URL(link.href);
        url.searchParams.set('filterPanel', catalogFilters.open ? 'open' : 'closed');
        link.href = url;
      });
    });
  }

  document.querySelectorAll('[data-entry-disclosure]').forEach((details) => {
    const previous = history.state?.productDisclosures?.[details.id];
    if (typeof previous === 'boolean') details.open = previous;
    details.addEventListener('toggle', () => {
      history.replaceState({
        ...history.state,
        productDisclosures: { ...history.state?.productDisclosures, [details.id]: details.open },
      }, '');
    });
  });

  document.querySelectorAll('[data-password-toggle]').forEach((button) => {
    const input = document.getElementById(button.dataset.passwordToggle);
    if (!input) return;
    const group = button.closest('[data-password-toggle-group]');
    const toggles = group?.querySelectorAll('[data-password-toggle]') ?? [button];
    const targets = Array.from(toggles, toggle => ({
      toggle, field: document.getElementById(toggle.dataset.passwordToggle),
    })).filter(({ field }) => field);
    button.setAttribute('aria-controls', targets.map(({ field }) => field.id).join(' '));
    button.hidden = false;
    button.addEventListener('click', () => {
      const show = input.type === 'password';
      targets.forEach(({ toggle, field }) => {
        const { selectionStart, selectionEnd, selectionDirection } = field;
        field.type = show ? 'text' : 'password';
        field.setSelectionRange(selectionStart, selectionEnd, selectionDirection);
        toggle.setAttribute('aria-pressed', String(show));
      });
    });
  });

  const dialog = document.querySelector('[data-confirm-dialog]');
  let pending = null;
  const closeDialog = () => {
    const previous = pending;
    pending = null;
    dialog.close();
    previous?.submitter?.focus();
  };
  if (dialog && typeof dialog.showModal === 'function') {
    dialog.querySelector('[data-confirm-cancel]').addEventListener('click', closeDialog);
    dialog.addEventListener('cancel', (event) => { event.preventDefault(); closeDialog(); });
    dialog.querySelector('[data-confirm-accept]').addEventListener('click', () => {
      const previous = pending;
      if (!previous) return;
      closeDialog();
      previous.form.dataset.confirmed = 'true';
      previous.form.requestSubmit(previous.submitter || undefined);
    });
  }

  document.querySelectorAll('form[method="post"], form[method="POST"]').forEach((form) => {
    if (form.hasAttribute('data-async-submit')) return;
    form.addEventListener('submit', (event) => {
      if (form.dataset.submitting) { event.preventDefault(); return; }
      const submitter = event.submitter;
      const message = submitter?.dataset.confirm || form.dataset.confirm;
      if (message && form.dataset.confirmed !== 'true') {
        if (dialog && typeof dialog.showModal === 'function') {
          event.preventDefault();
          pending = { form, submitter };
          dialog.querySelector('[data-confirm-message]').textContent = message;
          dialog.showModal();
          dialog.querySelector('[data-confirm-cancel]').focus();
          return;
        }
        if (!window.confirm(message)) { event.preventDefault(); return; }
      }
      delete form.dataset.confirmed;
      form.dataset.submitting = 'true';
      form.setAttribute('aria-busy', 'true');
      // Keep the submitter enabled: its name/value belongs in the POST payload.
      if (submitter) {
        const original = document.createElement('span');
        original.className = 'btn-label';
        while (submitter.firstChild) original.append(submitter.firstChild);
        const progress = document.createElement('span');
        progress.className = 'btn-progress';
        progress.textContent = 'Đang xử lý…';
        submitter.append(original, progress);
        submitter.classList.add('is-loading');
        submitter.setAttribute('aria-disabled', 'true');
      }
    });
  });

  window.addEventListener('pageshow', () => {
    document.querySelectorAll('form[data-submitting]').forEach((form) => {
      delete form.dataset.submitting;
      form.removeAttribute('aria-busy');
      form.querySelectorAll('.is-loading').forEach((button) => {
        const original = button.querySelector('.btn-label');
        if (original) button.replaceChildren(...original.childNodes);
        button.classList.remove('is-loading');
        button.removeAttribute('aria-disabled');
      });
    });
  });
  window.addEventListener('pagehide', () => {
    document.querySelector('[data-cart-merge-notice]')?.remove();
    if (pending) closeDialog();
    if (adminMenu) adminMenu.open = false;
    if (menu) {
      closeGroups(menu);
      if (!window.matchMedia('(min-width: 1100px)').matches) menu.open = false;
    }
  });
})();

(() => {
  const header = document.querySelector('.site-header[data-storefront]');
  if (!header) return;
  const measure = () => document.documentElement.style.setProperty('--store-header-height', header.offsetHeight + 'px');
  measure();
  new ResizeObserver(measure).observe(header);
  const scroll = () => header.classList.toggle('is-scrolled', window.scrollY > 1);
  scroll();
  window.addEventListener('scroll', scroll, { passive: true });
})();
