function confirmAction(message) {
  return window.confirm(message || '确认执行该操作？');
}

function trimValue(id) {
  var el = document.getElementById(id);
  if (el && el.value) el.value = el.value.trim();
}

