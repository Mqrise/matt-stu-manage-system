/* 原型状态、事件分发、变体切换与 URL 同步 —— 全部内存 */
(function () {
  const app = document.getElementById('app');
  const toastLayer = document.getElementById('toast-layer');

  const VARIANTS = window.VARIANTS;
  const ORDER = ['A', 'B', 'C'];
  const DEFAULT_PAGE = { ADMIN: 'home', TEACHER: 'offerings', STUDENT: 'myCourses' };
  const DOT = { A: '#78e0b0', B: '#b33a2b', C: '#4455e8' };

  const state = {
    variant: 'A',
    user: null,
    page: 'home',
    q: '',
    paletteQ: '',
    classFilter: 'all',
    statusFilter: 'all',
    pageNo: 1,
    tab: 'courses',
    termFilter: 'current',
    offeringId: 'o1',
    rosterOfferingId: 'o1',
    detailId: null,
    paletteOpen: false,
    selected: new Set(),
    pendingDrop: null,
    scoreDraft: {},
    sheetAdd: new Set(),
    sheetDrop: new Set(),
    matrixId: 'o1',
    flash: 0
  };

  function rolePages(role) {
    return DB.NAV[role].map(function (item) { return item.key; });
  }

  function defaultPage(role) {
    return DEFAULT_PAGE[role] || 'home';
  }

  function resetTransient() {
    state.q = '';
    state.paletteQ = '';
    state.paletteOpen = false;
    state.classFilter = 'all';
    state.statusFilter = 'all';
    state.pageNo = 1;
    state.tab = 'courses';
    state.termFilter = 'current';
    state.detailId = null;
    state.selected.clear();
    state.pendingDrop = null;
    state.scoreDraft = {};
    state.sheetAdd.clear();
    state.sheetDrop.clear();
  }

  function currentRole() {
    return state.user ? state.user.role : null;
  }

  function offeringForTeacher(user) {
    const found = DB.OFFERINGS.find(function (o) { return o.teacherId === user.teacherId; });
    return found ? found.id : DB.OFFERINGS[0].id;
  }

  function toast(message) {
    const el = document.createElement('div');
    el.className = 'toast';
    el.textContent = message;
    toastLayer.appendChild(el);
    setTimeout(function () { el.remove(); }, 2000);
  }

  function captureFocus() {
    const el = document.activeElement;
    if (!el || !el.dataset) return null;
    const key = el.dataset.input || el.dataset.score;
    if (!key) return null;
    return {
      kind: el.dataset.input ? 'input' : 'score',
      key: key,
      start: typeof el.selectionStart === 'number' ? el.selectionStart : null,
      end: typeof el.selectionEnd === 'number' ? el.selectionEnd : null
    };
  }

  function restoreFocus(snap) {
    if (!snap) return;
    const selector = snap.kind === 'input'
      ? '[data-input="' + snap.key + '"]'
      : '[data-score="' + snap.key + '"]';
    const el = app.querySelector(selector);
    if (!el) return;
    el.focus();
    if (snap.start !== null && typeof el.setSelectionRange === 'function') {
      try { el.setSelectionRange(snap.start, snap.end); } catch (e) { /* 非文本输入忽略 */ }
    }
  }

  function setStyle(css) {
    let tag = document.getElementById('variant-style');
    if (!tag) {
      tag = document.createElement('style');
      tag.id = 'variant-style';
      document.head.appendChild(tag);
    }
    if (tag.textContent !== css) tag.textContent = css;
  }

  function updateSwitcher() {
    const V = VARIANTS[state.variant];
    document.body.dataset.variant = state.variant;
    document.getElementById('sw-key').textContent = state.variant;
    document.getElementById('sw-name').textContent = V.name;
    document.getElementById('sw-dot').style.background = DOT[state.variant];
    document.getElementById('sw-state').textContent = state.user
      ? DB.ROLE_LABEL[state.user.role] + ' · ' + DB.PAGE_LABEL[state.page]
      : '登录页 · 选择身份';
  }

  function syncURL() {
    const params = new URLSearchParams();
    params.set('variant', state.variant);
    if (state.user) {
      params.set('role', state.user.role === 'ADMIN' ? 'admin' : state.user.role === 'TEACHER' ? 'teacher' : 'student');
      params.set('page', state.page);
    }
    try {
      history.replaceState(null, '', location.pathname + '?' + params.toString());
    } catch (e) { /* file:// 下部分浏览器限制，忽略 */ }
  }

  function render() {
    const V = VARIANTS[state.variant];
    const snap = captureFocus();
    setStyle(V.style);
    document.body.dataset.variant = state.variant;
    app.innerHTML = state.user ? V.shell(state, state.user) : V.login(state);
    restoreFocus(snap);
    if (state.paletteOpen && (!snap || snap.key !== 'palette')) {
      const input = app.querySelector('[data-input="palette"]');
      if (input) input.focus();
    }
    updateSwitcher();
    syncURL();
  }

  function setRole(roleKey) {
    const demo = DB.DEMO[roleKey];
    if (!demo) return;
    state.user = demo;
    state.page = defaultPage(demo.role);
    resetTransient();
    if (demo.role === 'TEACHER') {
      state.rosterOfferingId = offeringForTeacher(demo);
    }
    render();
  }

  function userFromRecord(record) {
    if (record.role === 'ADMIN') {
      return { key: 'admin', name: record.name, role: 'ADMIN' };
    }
    if (record.role === 'TEACHER') {
      const teacher = DB.TEACHERS.find(function (t) { return t.name === record.name; });
      if (!teacher) return null;
      return { key: 't:' + teacher.id, name: record.name, role: 'TEACHER', teacherId: teacher.id };
    }
    const student = DB.STUDENTS.find(function (s) { return s.name === record.name; });
    if (!student) return null;
    return { key: 's:' + student.id, name: record.name, role: 'STUDENT', studentId: student.id };
  }

  function navigate(page) {
    if (!state.user) return;
    if (rolePages(state.user.role).indexOf(page) < 0) return;
    state.page = page;
    if (page === 'students') state.detailId = null;
    if (page === 'roster' && state.user.role === 'TEACHER' && !state.rosterOfferingId) {
      state.rosterOfferingId = offeringForTeacher(state.user);
    }
    render();
  }

  function switchVariant(direction) {
    const index = ORDER.indexOf(state.variant);
    const next = ORDER[(index + direction + ORDER.length) % ORDER.length];
    state.variant = next;
    if (state.user && rolePages(state.user.role).indexOf(state.page) < 0) {
      state.page = defaultPage(state.user.role);
    }
    state.paletteOpen = false;
    state.detailId = null;
    state.pendingDrop = null;
    render();
  }

  function saveScores() {
    const oid = state.rosterOfferingId;
    const rows = DB.enrollmentsOfOffering(oid);
    const updates = [];
    let invalid = false;

    rows.forEach(function (row) {
      const key = row.studentId + ':' + oid;
      if (!(key in state.scoreDraft)) return;
      const raw = String(state.scoreDraft[key]).trim();
      if (raw === '') {
        updates.push({ row: row, score: null });
        return;
      }
      const num = Number(raw);
      if (!Number.isFinite(num) || num < 0 || num > 100) {
        invalid = true;
        return;
      }
      updates.push({ row: row, score: Math.round(num) });
    });

    if (invalid) {
      toast('分数需在 0–100 之间，整批未保存');
      return;
    }
    if (!updates.length) {
      toast('没有需要保存的改动');
      return;
    }
    let changed = 0;
    updates.forEach(function (item) {
      if (item.row.score !== item.score) changed += 1;
      item.row.score = item.score;
    });
    Object.keys(state.scoreDraft).forEach(function (key) {
      if (key.indexOf(':' + oid) > -1) delete state.scoreDraft[key];
    });
    toast('已保存 ' + changed + ' 条成绩（仅内存）');
    render();
  }

  function enrollOffering(oid) {
    if (!state.user || state.user.role !== 'STUDENT') return;
    const offering = DB.offeringById(oid);
    if (!offering) return;
    const exists = DB.ENROLLMENTS.some(function (e) {
      return e.studentId === state.user.studentId && e.offeringId === oid;
    });
    if (exists) { toast('你已选过这门课'); return; }
    if (DB.enrolledCount(oid) >= offering.capacity) { toast('该开课已满，无法选课'); return; }
    DB.ENROLLMENTS.push({ studentId: state.user.studentId, offeringId: oid, score: null });
    toast('选课成功（仅内存）');
    render();
  }

  function dropOffering(oid) {
    if (!state.user || state.user.role !== 'STUDENT') return;
    const record = DB.ENROLLMENTS.find(function (e) {
      return e.studentId === state.user.studentId && e.offeringId === oid;
    });
    if (!record) return;
    if (record.score !== null) { toast('已有成绩的开课不能退课'); return; }
    DB.ENROLLMENTS = DB.ENROLLMENTS.filter(function (e) { return e !== record; });
    if (state.pendingDrop === oid) state.pendingDrop = null;
    toast('已退课（仅内存）');
    render();
  }

  function submitSheet() {
    if (!state.user || state.user.role !== 'STUDENT') return;
    let added = 0;
    let removed = 0;
    state.sheetDrop.forEach(function (oid) {
      const record = DB.ENROLLMENTS.find(function (e) {
        return e.studentId === state.user.studentId && e.offeringId === oid;
      });
      if (!record || record.score !== null) return;
      DB.ENROLLMENTS = DB.ENROLLMENTS.filter(function (e) { return e !== record; });
      removed += 1;
    });
    state.sheetAdd.forEach(function (oid) {
      const offering = DB.offeringById(oid);
      const exists = DB.ENROLLMENTS.some(function (e) {
        return e.studentId === state.user.studentId && e.offeringId === oid;
      });
      if (exists || !offering || DB.enrolledCount(oid) >= offering.capacity) return;
      DB.ENROLLMENTS.push({ studentId: state.user.studentId, offeringId: oid, score: null });
      added += 1;
    });
    state.sheetAdd.clear();
    state.sheetDrop.clear();
    state.flash = Date.now();
    if (added || removed) {
      toast('选课单已生效：新增 ' + added + ' 门，退掉 ' + removed + ' 门（仅内存）');
    } else {
      toast('选课单没有变化');
    }
    render();
  }

  function logout() {
    state.user = null;
    state.page = 'home';
    resetTransient();
    render();
  }

  /* ---------------- 事件 ---------------- */

  document.addEventListener('submit', function (event) {
    const form = event.target;
    if (!form.matches || !form.matches('[data-act="login-form"]')) return;
    event.preventDefault();
    const usernameEl = form.querySelector('[data-input="username"]');
    const passwordEl = form.querySelector('[data-input="password"]');
    const username = usernameEl ? usernameEl.value.trim() : '';
    const password = passwordEl ? passwordEl.value : '';
    const record = DB.userByName(username);
    if (!record || password !== '123456') {
      toast('用户名或密码错误（原型密码固定为 123456）');
      return;
    }
    if (record.status === '停用') {
      toast('该账号已停用，请联系管理员');
      return;
    }
    const user = userFromRecord(record);
    if (!user) {
      toast('该账号尚未绑定档案');
      return;
    }
    state.user = user;
    state.page = defaultPage(user.role);
    resetTransient();
    if (user.role === 'TEACHER') state.rosterOfferingId = offeringForTeacher(user);
    render();
  });

  document.addEventListener('click', function (event) {
    const swBtn = event.target.closest('[data-switch]');
    if (swBtn) {
      switchVariant(Number(swBtn.dataset.switch));
      return;
    }

    const el = event.target.closest('[data-act]');
    if (!el) return;
    const act = el.dataset.act;

    /* 复选框、行内下拉、行内按钮不触发行打开 */
    if (act === 'open-student') {
      const interactive = event.target.closest('input, select, button, .vb-check, .vc-row-hit');
      if (interactive && interactive !== el) return;
    }

    switch (act) {
      case 'login': setRole(el.dataset.role); break;
      case 'logout': logout(); break;
      case 'nav': navigate(el.dataset.page); break;
      case 'view-class':
        state.classFilter = el.dataset.id;
        state.statusFilter = 'all';
        state.pageNo = 1;
        state.page = 'students';
        state.detailId = null;
        render();
        break;
      case 'page': state.pageNo = Number(el.dataset.page); render(); break;
      case 'class-filter':
        state.classFilter = el.dataset.id;
        state.pageNo = 1;
        render();
        break;
      case 'reset-filters':
        state.q = '';
        state.classFilter = 'all';
        state.statusFilter = 'all';
        state.pageNo = 1;
        render();
        break;
      case 'tab': state.tab = el.dataset.tab; render(); break;
      case 'term-filter': state.termFilter = el.dataset.term; render(); break;
      case 'roster-select':
        state.rosterOfferingId = el.dataset.id;
        state.page = 'roster';
        state.scoreDraft = {};
        render();
        break;
      case 'save-scores': saveScores(); break;
      case 'enroll': enrollOffering(el.dataset.id); break;
      case 'drop':
        if (state.variant === 'C') {
          if (state.pendingDrop === el.dataset.id) {
            dropOffering(el.dataset.id);
          } else {
            state.pendingDrop = el.dataset.id;
            render();
          }
        } else {
          dropOffering(el.dataset.id);
        }
        break;
      case 'confirm-drop': dropOffering(el.dataset.id); break;
      case 'cancel-drop': state.pendingDrop = null; render(); break;
      case 'open-student': state.detailId = el.dataset.id; render(); break;
      case 'close-student': state.detailId = null; render(); break;
      case 'palette-open': state.paletteOpen = true; state.paletteQ = ''; render(); break;
      case 'palette-close': state.paletteOpen = false; render(); break;
      case 'palette-run':
        state.paletteOpen = false;
        if (el.dataset.page) navigate(el.dataset.page);
        else if (el.dataset.role) setRole(el.dataset.role);
        else if (el.dataset.logout) logout();
        else render();
        break;
      case 'batch': toast(el.dataset.msg || '原型仅演示批量操作'); break;
      case 'clear-selection': state.selected.clear(); render(); break;
      case 'submit-sheet': submitSheet(); break;
      case 'matrix-cell':
        state.matrixId = el.dataset.id;
        state.offeringId = el.dataset.id;
        render();
        break;
      case 'student-pick': state.detailId = el.dataset.id; render(); break;
      case 'toast': toast(el.dataset.msg || '原型仅演示，不执行该操作'); break;
      default: break;
    }
  });

  document.addEventListener('change', function (event) {
    const el = event.target;
    const act = el.dataset ? el.dataset.act : null;
    if (!act) return;

    if (act === 'role-select') {
      setRole(el.value);
      return;
    }
    if (act === 'class-select') {
      state.classFilter = el.value;
      state.pageNo = 1;
      render();
      return;
    }
    if (act === 'status-select') {
      state.statusFilter = el.value;
      state.pageNo = 1;
      render();
      return;
    }
    if (act === 'offering-select') {
      state.offeringId = el.value;
      render();
      return;
    }
    if (act === 'roster-offering-select') {
      state.rosterOfferingId = el.value;
      state.scoreDraft = {};
      render();
      return;
    }
    if (act === 'status-change') {
      const student = DB.studentById(el.dataset.id);
      if (student) {
        student.status = el.value;
        toast('已把 ' + student.name + ' 的状态改为「' + el.value + '」（仅内存）');
      }
      render();
      return;
    }
    if (act === 'toggle-select') {
      if (el.checked) state.selected.add(el.dataset.id);
      else state.selected.delete(el.dataset.id);
      render();
      return;
    }
    if (act === 'toggle-all') {
      const ids = String(el.dataset.ids || '').split(',').filter(Boolean);
      const allOn = ids.length > 0 && ids.every(function (id) { return state.selected.has(id); });
      ids.forEach(function (id) {
        if (allOn) state.selected.delete(id);
        else state.selected.add(id);
      });
      render();
      return;
    }
    if (act === 'sheet-add') {
      if (el.checked) state.sheetAdd.add(el.dataset.id);
      else state.sheetAdd.delete(el.dataset.id);
      render();
      return;
    }
    if (act === 'sheet-drop') {
      if (el.checked) state.sheetDrop.add(el.dataset.id);
      else state.sheetDrop.delete(el.dataset.id);
      render();
      return;
    }
  });

  document.addEventListener('input', function (event) {
    const el = event.target;
    if (!el.dataset) return;
    if (el.dataset.input === 'q') {
      state.q = el.value;
      state.pageNo = 1;
      render();
      return;
    }
    if (el.dataset.input === 'global') {
      state.q = el.value;
      state.pageNo = 1;
      render();
      return;
    }
    if (el.dataset.input === 'palette') {
      state.paletteQ = el.value;
      render();
      return;
    }
    if (el.dataset.score) {
      state.scoreDraft[el.dataset.score] = el.value;
    }
  });

  document.addEventListener('keydown', function (event) {
    const tag = (event.target.tagName || '').toLowerCase();
    const typing = tag === 'input' || tag === 'textarea' || tag === 'select'
      || event.target.isContentEditable;

    if ((event.metaKey || event.ctrlKey) && event.key.toLowerCase() === 'k') {
      if (!state.user) return;
      event.preventDefault();
      state.paletteOpen = !state.paletteOpen;
      state.paletteQ = '';
      render();
      return;
    }

    if (event.key === 'Escape') {
      if (state.paletteOpen) { state.paletteOpen = false; render(); return; }
      if (state.detailId) { state.detailId = null; render(); return; }
      if (state.pendingDrop) { state.pendingDrop = null; render(); return; }
    }

    if (state.paletteOpen && event.key === 'Enter' && event.target.dataset.input === 'palette') {
      const first = app.querySelector('.palette-item');
      if (first) { event.preventDefault(); first.click(); }
      return;
    }

    if (typing || state.paletteOpen) return;
    if (event.key === 'ArrowLeft') { event.preventDefault(); switchVariant(-1); }
    if (event.key === 'ArrowRight') { event.preventDefault(); switchVariant(1); }
  });

  /* ---------------- 启动 ---------------- */

  (function boot() {
    const params = new URLSearchParams(location.search);
    const variant = (params.get('variant') || 'A').toUpperCase();
    if (ORDER.indexOf(variant) > -1) state.variant = variant;

    const role = params.get('role');
    if (role === 'admin' || role === 'teacher' || role === 'student') {
      state.user = DB.DEMO[role];
      state.page = defaultPage(state.user.role);
      if (role === 'teacher') state.rosterOfferingId = offeringForTeacher(state.user);
      const page = params.get('page');
      if (page && rolePages(state.user.role).indexOf(page) > -1) state.page = page;
    }
    render();
  })();
})();
