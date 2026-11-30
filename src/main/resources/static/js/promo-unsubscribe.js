const field = document.querySelector('input[name=token]');
if (field && /^[A-Za-z0-9_-]{43}$/.test(location.hash.slice(1))) {
    field.value = location.hash.slice(1);
    history.replaceState(null,'',location.pathname);
    field.form.querySelector('button').disabled = false;
}
