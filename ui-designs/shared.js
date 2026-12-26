(function () {
  var STATUS =
    '<div class="statusbar"><span>9:41</span><span class="status-icons">' +
    '<svg width="13" height="13" viewBox="0 0 24 24" fill="currentColor"><path d="M2 20h3v-6H2v6zm5 0h3V9H7v11zm5 0h3V4h-3v16zm5 0h3v-9h-3v9z"/></svg>' +
    '<svg width="13" height="13" viewBox="0 0 24 24" fill="currentColor"><path d="M12 21l3.5-3.5a5 5 0 0 0-7 0L12 21zm0-5.5a9 9 0 0 1 6.4 2.7l1.4-1.4a11 11 0 0 0-15.6 0l1.4 1.4A9 9 0 0 1 12 15.5zm0-5a14 14 0 0 1 9.9 4.1l1.4-1.4a16 16 0 0 0-22.6 0l1.4 1.4A14 14 0 0 1 12 10.5z"/></svg>' +
    '<svg width="18" height="13" viewBox="0 0 30 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="1.5" y="3" width="22" height="18" rx="4"/><rect x="5" y="6.5" width="15" height="11" rx="1.5" fill="currentColor" stroke="none"/><path d="M26.5 9.5v5" stroke-linecap="round"/></svg>' +
    '</span></div>';

  function navItem(label, icon, active) {
    return '<div class="nav' + (active ? ' active' : '') + '"><div class="pillnav">' + icon + '</div>' + label + '</div>';
  }
  var NAV =
    '<div class="navbar">' +
    navItem('Home', '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linejoin="round"><path d="M3 10.5L12 3l9 7.5V20a1 1 0 0 1-1 1h-5v-6H9v6H4a1 1 0 0 1-1-1z"/></svg>', true) +
    navItem('Tools', '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M4 7h16M4 12h16M4 17h10"/></svg>', false) +
    navItem('Updates', '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M12 4v10m0 0l-4-4m4 4l4-4M5 19h14"/></svg>', false) +
    navItem('Settings', '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><circle cx="12" cy="12" r="3.2"/><path d="M19 12a7 7 0 0 0-.1-1.2l2-1.6-2-3.4-2.4 1a7 7 0 0 0-2-1.2L14 3h-4l-.5 2.6a7 7 0 0 0-2 1.2l-2.4-1-2 3.4 2 1.6A7 7 0 0 0 5 12c0 .4 0 .8.1 1.2l-2 1.6 2 3.4 2.4-1a7 7 0 0 0 2 1.2L10 21h4l.5-2.6a7 7 0 0 0 2-1.2l2.4 1 2-3.4-2-1.6c.1-.4.1-.8.1-1.2z"/></svg>', false) +
    '</div><div class="home-ind"></div>';

  document.querySelectorAll('.slot').forEach(function (slot) {
    var tpl = document.getElementById('screen');
    var inner = tpl.content.querySelector('.content');
    var wrap = document.createElement('div');
    wrap.className = 'screen ' + (slot.classList.contains('dark') ? 'dark' : 'light');
    wrap.innerHTML = STATUS + '<div class="content">' + inner.innerHTML + '</div>' + NAV;
    slot.replaceWith(wrap);
  });
})();
