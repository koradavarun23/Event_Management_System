'use strict';

const API = (window.APP_CONFIG && window.APP_CONFIG.API_BASE_URL)
  ? window.APP_CONFIG.API_BASE_URL
  : '/api';
let _eventsCache = [];

/* ===================== UTILS ===================== */

function showSpinner() { document.getElementById('spinner').style.display = 'flex'; }
function hideSpinner() { document.getElementById('spinner').style.display = 'none'; }

function toast(msg, type) {
  type = type || 'success';
  const c = document.getElementById('toast-container');
  const icons = { success: '✅', error: '❌', warning: '⚠️' };
  const t = document.createElement('div');
  t.className = 'toast ' + type;
  t.innerHTML =
    '<span class="toast-icon">' + (icons[type] || '💬') + '</span>' +
    '<span class="toast-msg">' + esc(msg) + '</span>' +
    '<button class="toast-close" onclick="this.parentElement.remove()">×</button>';
  c.appendChild(t);
  setTimeout(function () { t.style.opacity = '0'; t.style.transition = 'opacity .4s'; }, 3200);
  setTimeout(function () { if (t.parentNode) t.remove(); }, 3700);
}

function openModal(id) {
  if (id === 'modal-register') {
    apiFetch('/events').then(function (events) {
      _eventsCache = events;
      populateEventDropdowns(events);
    }).catch(function () {});
  }
  if (id === 'modal-event') {
    var dateInput = document.getElementById('ev-date');
    if (dateInput && !dateInput.value) {
      var d = new Date();
      d.setDate(d.getDate() + 7);
      dateInput.value = d.toISOString().split('T')[0];
    }
    var capInput = document.getElementById('ev-capacity');
    if (capInput && !capInput.value) capInput.value = '100';
  }
  document.getElementById(id).classList.add('open');
}

function closeModal(id) {
  document.getElementById(id).classList.remove('open');
}

document.querySelectorAll('.modal-overlay').forEach(function (o) {
  o.addEventListener('click', function (e) {
    if (e.target === o) o.classList.remove('open');
  });
});

function formatDate(str) {
  if (!str) return '—';
  var d = new Date(str);
  if (isNaN(d)) return str;
  return d.toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' });
}

function isFuture(dateStr) {
  if (!dateStr) return false;
  return new Date(dateStr) >= new Date();
}

function initials(name) {
  if (!name) return '?';
  return name.split(' ').map(function (w) { return w[0]; }).join('').slice(0, 2).toUpperCase();
}

function esc(str) {
  if (!str) return '';
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

async function apiFetch(path, options) {
  options = options || {};
  var headers = Object.assign({ 'Content-Type': 'application/json' }, options.headers || {});
  var res = await fetch(API + path, Object.assign({}, options, { headers: headers }));
  if (!res.ok) {
    var err = await res.text().catch(function () { return 'Unknown error'; });
    try {
      var jsonErr = JSON.parse(err);
      if (jsonErr && jsonErr.error) err = jsonErr.error;
    } catch (_) {}
    throw new Error(err || 'HTTP ' + res.status);
  }
  return res.json().catch(function () { return {}; });
}

/* ===================== NAVIGATION ===================== */

function navigate(page) {
  document.querySelectorAll('.section').forEach(function (s) { s.classList.remove('active'); });
  document.querySelectorAll('.nav-item').forEach(function (n) { n.classList.remove('active'); });
  document.getElementById('section-' + page).classList.add('active');
  document.querySelectorAll('.nav-item').forEach(function (n) {
    if (n.textContent.toLowerCase().indexOf(page) !== -1) n.classList.add('active');
  });
  var labels = {
    dashboard: 'Dashboard → Overview',
    events: 'Events → All Events',
    students: 'Students → Directory',
    registrations: 'Registrations → All'
  };
  document.getElementById('breadcrumb').textContent = labels[page] || page;

  if (page === 'dashboard') loadDashboard();
  if (page === 'events') loadEvents();
  if (page === 'students') loadStudents();
  if (page === 'registrations') loadRegistrations();
}

/* ===================== DASHBOARD ===================== */

async function loadDashboard() {
  showSpinner();
  try {
    var data = await apiFetch('/dashboard');
    document.getElementById('stat-events').textContent = (data.totalEvents != null) ? data.totalEvents : 0;
    document.getElementById('stat-students').textContent = (data.totalStudents != null) ? data.totalStudents : 0;
    document.getElementById('stat-registrations').textContent = (data.totalRegistrations != null) ? data.totalRegistrations : 0;

    var list = document.getElementById('recent-events-list');
    var recent = data.recentEvents || [];
    if (!recent.length) {
      list.innerHTML =
        '<div class="empty">' +
        '  <div class="empty-icon">🎉</div>' +
        '  <h3>No events yet</h3>' +
        '  <p>Create your first event to get started!</p>' +
        '  <button class="btn btn-primary" onclick="openModal(\'modal-event\')" style="margin-top:14px">➕ Create First Event</button>' +
        '</div>';
      return;
    }
    list.innerHTML = recent.map(function (ev) {
      var future = isFuture(ev.date);
      return (
        '<div class="recent-item">' +
        '  <div class="recent-dot ' + (future ? 'green' : 'grey') + '"></div>' +
        '  <div class="recent-info">' +
        '    <div class="recent-name">' + esc(ev.name) + '</div>' +
        '    <div class="recent-venue">📍 ' + esc(ev.venue || 'TBA') + '</div>' +
        '  </div>' +
        '  <div class="recent-date">' + formatDate(ev.date) + '</div>' +
        '  <span class="badge ' + (future ? 'badge-success' : 'badge-muted') + '">' +
        '    ' + (future ? 'Upcoming' : 'Past') +
        '  </span>' +
        '</div>'
      );
    }).join('');
  } catch (e) {
    toast('Failed to load dashboard: ' + e.message, 'error');
  } finally {
    hideSpinner();
  }
}

/* ===================== EVENTS ===================== */

async function loadEvents() {
  showSpinner();
  try {
    var events = await apiFetch('/events');
    _eventsCache = events;
    populateEventDropdowns(events);

    var grid = document.getElementById('events-grid');
    if (!events.length) {
      grid.innerHTML =
        '<div class="empty" style="grid-column:1/-1">' +
        '  <div class="empty-icon">🎉</div>' +
        '  <h3>No events yet</h3>' +
        '  <p>Click "Create New Event" to add one.</p>' +
        '  <button class="btn btn-primary" onclick="openModal(\'modal-event\')" style="margin-top:14px">➕ Create New Event</button>' +
        '</div>';
      return;
    }

    grid.innerHTML = events.map(function (ev) {
      var future = isFuture(ev.date);
      var capacity = ev.capacity || 100;
      var registered = (ev.registeredCount !== undefined) ? ev.registeredCount : (ev.registered || 0);
      var pct = Math.min(100, Math.round((registered / capacity) * 100));
      var full = pct >= 100;
      return (
        '<div class="event-card">' +
        '  <div class="event-card-banner' + (future ? '' : ' past') + '"></div>' +
        '  <div class="event-card-body">' +
        '    <div class="event-card-title">' + esc(ev.name) + '</div>' +
        '    <div class="event-meta">' +
        '      <span class="meta-pill">📅 ' + formatDate(ev.date) + '</span>' +
        '      <span class="meta-pill">📍 ' + esc(ev.venue || 'TBA') + '</span>' +
        '    </div>' +
        '    <div>' +
        '      <span class="badge ' + (future ? 'badge-success' : 'badge-muted') + '">' +
        '        ' + (future ? '🟢 Upcoming' : '⚫ Past') +
        '      </span>' +
        (full ? '      <span class="badge badge-danger" style="margin-left:6px">🔴 Full</span>' : '') +
        '    </div>' +
        '    <div class="progress-wrap">' +
        '      <div class="progress-label">' +
        '        <span>👤 ' + registered + ' registered</span>' +
        '        <span>Capacity: ' + capacity + '</span>' +
        '      </div>' +
        '      <div class="progress-bar">' +
        '        <div class="progress-fill' + (full ? ' full' : '') + '" style="width:' + pct + '%"></div>' +
        '      </div>' +
        '    </div>' +
        '  </div>' +
        '  <div class="event-card-actions">' +
        '    <button class="btn btn-outline btn-sm" onclick="viewParticipants(' + ev.id + ')">👥 Participants</button>' +
        '    <button class="btn btn-danger btn-sm" onclick="deleteEvent(' + ev.id + ', \'' + esc(ev.name).replace(/'/g, '&#39;') + '\')">🗑 Delete</button>' +
        '  </div>' +
        '</div>'
      );
    }).join('');
  } catch (e) {
    toast('Failed to load events: ' + e.message, 'error');
  } finally {
    hideSpinner();
  }
}

async function handleCreateEvent() {
  var submitBtn = document.getElementById('btn-create-event-submit');
  if (submitBtn) {
    submitBtn.disabled = true;
    submitBtn.innerText = '⏳ Creating...';
  }

  try {
    var nameEl = document.getElementById('ev-name');
    var dateEl = document.getElementById('ev-date');
    var venueEl = document.getElementById('ev-venue');
    var capEl = document.getElementById('ev-capacity');

    var name = nameEl ? nameEl.value.trim() : '';
    var date = dateEl ? dateEl.value.trim() : '';
    var venue = venueEl ? venueEl.value.trim() : '';
    var capInput = capEl ? capEl.value.trim() : '';
    var capacity = capInput ? parseInt(capInput, 10) : 100;
    if (isNaN(capacity) || capacity <= 0) capacity = 100;

    if (!name) {
      toast('Please enter an event name.', 'warning');
      if (nameEl) nameEl.focus();
      return;
    }
    if (!date) {
      var d = new Date();
      d.setDate(d.getDate() + 7);
      date = d.toISOString().split('T')[0];
    }
    if (!venue) {
      venue = 'Main Auditorium';
    }

    showSpinner();
    await apiFetch('/events', {
      method: 'POST',
      body: JSON.stringify({ name: name, date: date, venue: venue, capacity: capacity })
    });

    closeModal('modal-event');
    clearFields(['ev-name', 'ev-date', 'ev-venue', 'ev-capacity']);
    if (capEl) capEl.value = '100';
    toast('Event "' + name + '" created successfully! 🎉');

    await loadEvents();
    await loadDashboard();
  } catch (e) {
    toast('Failed to create event: ' + e.message, 'error');
  } finally {
    hideSpinner();
    if (submitBtn) {
      submitBtn.disabled = false;
      submitBtn.innerText = '🎉 Create Event';
    }
  }
}

async function deleteEvent(id, name) {
  if (!confirm('Delete "' + name + '"? This cannot be undone.')) return;
  showSpinner();
  try {
    await apiFetch('/events/' + id, { method: 'DELETE' });
    toast('Event "' + name + '" deleted.', 'warning');
    loadEvents();
    loadDashboard();
  } catch (e) {
    toast('Failed to delete event: ' + e.message, 'error');
  } finally {
    hideSpinner();
  }
}

async function viewParticipants(eventId) {
  openModal('modal-participants');
  var tbody = document.getElementById('participants-tbody');
  tbody.innerHTML =
    '<tr><td colspan="4"><div class="empty"><div class="empty-icon">🔄</div><p>Loading…</p></div></td></tr>';
  try {
    var regs = await apiFetch('/registrations?eventId=' + eventId);
    if (!regs.length) {
      tbody.innerHTML =
        '<tr><td colspan="4"><div class="empty"><div class="empty-icon">👤</div><h3>No participants yet</h3></div></td></tr>';
      return;
    }
    tbody.innerHTML = regs.map(function (r) {
      return (
        '<tr>' +
        '  <td><span class="avatar">' + initials(r.studentName) + '</span>' + esc(r.studentName || '—') + '</td>' +
        '  <td class="td-email">' + esc(r.email || '—') + '</td>' +
        '  <td>' + formatDate(r.registeredAt) + '</td>' +
        '  <td><span class="badge ' + (r.status === 'active' ? 'badge-success' : 'badge-danger') + '">' + (r.status || 'active') + '</span></td>' +
        '</tr>'
      );
    }).join('');
  } catch (e) {
    tbody.innerHTML = '<tr><td colspan="4"><div class="empty"><p>Error: ' + esc(e.message) + '</p></div></td></tr>';
  }
}

/* ===================== STUDENTS ===================== */

async function loadStudents() {
  showSpinner();
  try {
    var students = await apiFetch('/students');
    var tbody = document.getElementById('students-tbody');
    if (!students.length) {
      tbody.innerHTML =
        '<tr><td colspan="4"><div class="empty"><div class="empty-icon">👥</div><h3>No students yet</h3><p>Add your first student!</p></div></td></tr>';
      return;
    }
    tbody.innerHTML = students.map(function (s, i) {
      return (
        '<tr>' +
        '  <td><strong>#' + (s.id || (i + 1)) + '</strong></td>' +
        '  <td>' +
        '    <div class="td-name">' +
        '      <span class="avatar">' + initials(s.name) + '</span>' +
        '      <span>' + esc(s.name) + '</span>' +
        '    </div>' +
        '  </td>' +
        '  <td class="td-email">' + esc(s.email) + '</td>' +
        '  <td>' + formatDate(s.createdAt) + '</td>' +
        '</tr>'
      );
    }).join('');
  } catch (e) {
    toast('Failed to load students: ' + e.message, 'error');
  } finally {
    hideSpinner();
  }
}

async function addStudent() {
  var name = document.getElementById('st-name').value.trim();
  var email = document.getElementById('st-email').value.trim();
  if (!name || !email) { toast('Please enter name and email.', 'warning'); return; }
  if (email.indexOf('@') < 0) { toast('Please enter a valid email.', 'warning'); return; }

  showSpinner();
  try {
    await apiFetch('/students', {
      method: 'POST',
      body: JSON.stringify({ name: name, email: email })
    });
    closeModal('modal-student');
    clearFields(['st-name', 'st-email']);
    toast('Student "' + name + '" added! 👥');
    loadStudents();
    loadDashboard();
  } catch (e) {
    toast('Failed to add student: ' + e.message, 'error');
  } finally {
    hideSpinner();
  }
}

/* ===================== REGISTRATIONS ===================== */

async function loadRegistrations() {
  showSpinner();
  if (!_eventsCache.length) {
    try {
      _eventsCache = await apiFetch('/events');
      populateEventDropdowns(_eventsCache);
    } catch (_) {}
  }
  try {
    var eventId = document.getElementById('reg-event-filter').value;
    var url = eventId ? ('/registrations?eventId=' + eventId) : '/registrations';
    var regs = await apiFetch(url);
    var tbody = document.getElementById('registrations-tbody');

    if (!regs.length) {
      tbody.innerHTML =
        '<tr><td colspan="6"><div class="empty"><div class="empty-icon">📋</div><h3>No registrations</h3><p>Register a student to get started!</p><button class="btn btn-primary" onclick="openModal(\'modal-register\')" style="margin-top:14px">➕ Register Student</button></div></td></tr>';
      return;
    }

    tbody.innerHTML = regs.map(function (r) {
      var isCancelled = r.status === 'cancelled';
      return (
        '<tr>' +
        '  <td>' +
        '    <div class="td-name">' +
        '      <span class="avatar">' + initials(r.studentName) + '</span>' +
        '      <span>' + esc(r.studentName || '—') + '</span>' +
        '    </div>' +
        '  </td>' +
        '  <td class="td-email">' + esc(r.email || '—') + '</td>' +
        '  <td>' + esc(r.eventName || '—') + '</td>' +
        '  <td>' + formatDate(r.registeredAt) + '</td>' +
        '  <td>' +
        '    <span class="badge ' + (isCancelled ? 'badge-danger' : 'badge-success') + '">' +
        '      ' + (isCancelled ? '🔴 Cancelled' : '🟢 Active') +
        '    </span>' +
        '  </td>' +
        '  <td>' +
        (isCancelled
          ? '<span class="badge badge-muted">Done</span>'
          : '<button class="btn btn-danger btn-sm" onclick="cancelRegistration(' + r.id + ')">✖ Cancel</button>') +
        '  </td>' +
        '</tr>'
      );
    }).join('');
  } catch (e) {
    toast('Failed to load registrations: ' + e.message, 'error');
  } finally {
    hideSpinner();
  }
}

async function registerStudent() {
  var eventId = document.getElementById('reg-event-id').value;
  var name = document.getElementById('reg-st-name').value.trim();
  var email = document.getElementById('reg-st-email').value.trim();
  if (!eventId || !name || !email) { toast('Please fill all fields.', 'warning'); return; }

  showSpinner();
  try {
    await apiFetch('/registrations', {
      method: 'POST',
      body: JSON.stringify({ eventId: parseInt(eventId, 10), studentName: name, email: email })
    });
    closeModal('modal-register');
    clearFields(['reg-st-name', 'reg-st-email']);
    document.getElementById('reg-event-id').value = '';
    toast(name + ' registered successfully! 📋');
    loadRegistrations();
    loadEvents();
    loadDashboard();
  } catch (e) {
    toast('Failed to register: ' + e.message, 'error');
  } finally {
    hideSpinner();
  }
}

async function cancelRegistration(id) {
  if (!confirm('Cancel this registration?')) return;
  showSpinner();
  try {
    await apiFetch('/registrations/' + id, { method: 'DELETE' });
    toast('Registration cancelled.', 'warning');
    loadRegistrations();
    loadEvents();
    loadDashboard();
  } catch (e) {
    toast('Failed to cancel: ' + e.message, 'error');
  } finally {
    hideSpinner();
  }
}

/* ===================== HELPERS ===================== */

function populateEventDropdowns(events) {
  ['reg-event-id', 'reg-event-filter'].forEach(function (selId) {
    var sel = document.getElementById(selId);
    var cur = sel.value;
    while (sel.options.length > 1) sel.remove(1);
    events.forEach(function (ev) {
      var opt = document.createElement('option');
      opt.value = ev.id;
      opt.textContent = ev.name + ' (' + formatDate(ev.date) + ')';
      sel.appendChild(opt);
    });
    if (cur) sel.value = cur;
  });
}

function clearFields(ids) {
  ids.forEach(function (id) {
    var el = document.getElementById(id);
    if (el) el.value = '';
  });
}

/* ===================== INIT ===================== */

document.addEventListener('DOMContentLoaded', function () {
  document.getElementById('hero-date').textContent =
    new Date().toLocaleDateString('en-IN', {
      weekday: 'short', day: 'numeric', month: 'long', year: 'numeric'
    });
  loadDashboard();
});
