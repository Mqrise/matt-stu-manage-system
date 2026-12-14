/* 变体 A · 夜航台：深色值班台 / 图标轨 + 命令面板 / 数据密集 / 行内展开 */
(function () {
  const A = window.VARIANTS.A = {
    key: 'A',
    name: '夜航台',
    style: `
.va,.va-login{
  --bg:#0b1512;--panel:#101f19;--panel2:#15281f;--line:#20372b;--line2:#2c4a3a;
  --ink:#e8f2ec;--muted:#8ba395;--mint:#78e0b0;--mint-dim:#2f6b52;
  --amber:#eeb45e;--red:#e26a55;--blue:#79a7ff;
  --mono:"Bahnschrift","DIN Alternate","Consolas",monospace;
  --sans:"MiSans","HarmonyOS Sans SC","PingFang SC","Microsoft YaHei",sans-serif;
  min-height:100vh;background:var(--bg);color:var(--ink);font-family:var(--sans);
  font-size:14px;line-height:1.55;-webkit-font-smoothing:antialiased
}
.va *,.va-login *{box-sizing:border-box}
.va button,.va-login button{font:inherit;color:inherit;background:none;border:0;cursor:pointer}
.va input,.va select,.va-login input{font:inherit}
.va svg,.va-login svg{width:18px;height:18px;flex:none}

/* ---------- 登录 ---------- */
.va-login{display:grid;grid-template-columns:minmax(0,1.18fr) minmax(390px,.82fr)}
.va-login-hero{
  position:relative;overflow:hidden;padding:40px clamp(30px,5.5vw,84px) 36px;
  display:flex;flex-direction:column;gap:20px;border-right:1px solid var(--line);
  background-image:linear-gradient(rgba(120,224,176,.045) 1px,transparent 1px),linear-gradient(90deg,rgba(120,224,176,.045) 1px,transparent 1px);
  background-size:32px 32px
}
.va-login-hero::after{
  content:"2026—2027";position:absolute;right:6px;bottom:26px;writing-mode:vertical-rl;
  font:700 76px/1 var(--mono);color:transparent;-webkit-text-stroke:1px rgba(120,224,176,.14);pointer-events:none
}
.va-login-brand{display:flex;align-items:center;gap:12px;color:var(--muted);font-size:12.5px;letter-spacing:.03em}
.va-mark{width:36px;height:36px;display:grid;place-items:center;border:1px solid var(--mint);color:var(--mint);border-radius:2px;background:rgba(120,224,176,.04);font-weight:600;font-size:16px;flex:none}
.va-login-hero h1{margin:24px 0 0;font-size:clamp(34px,4.3vw,50px);line-height:1.18;font-weight:600;letter-spacing:.01em;max-width:12em}
.va-login-lead{margin:0;max-width:34em;color:var(--muted);font-size:14px}
.va-term{margin-top:auto;max-width:540px;border-top:1px solid var(--line);padding-top:16px;display:flex;flex-direction:column;gap:9px}
.va-term-head{display:flex;justify-content:space-between;align-items:baseline;font-size:11.5px;color:var(--muted)}
.va-term-head b{color:var(--ink);font-weight:500;font-size:12.5px}
.va-term-row{display:grid;grid-template-columns:96px 1fr 66px;gap:12px;align-items:center;font-size:12px}
.va-term-row>span{color:var(--muted);white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.va-term-row em{font:11px var(--mono);font-style:normal;color:var(--muted);text-align:right}
.va-login-foot{margin:6px 0 0;font-size:11px;color:#6d8376}
.va-login-pane{display:grid;place-items:center;padding:36px;background:#09120f}
.va-form{width:min(340px,100%);display:flex;flex-direction:column;gap:13px}
.va-form h2{margin:0;font-size:23px;font-weight:600}
.va-form-note{margin:0 0 4px;font-size:12px;color:var(--muted)}
.va-field{display:flex;flex-direction:column;gap:6px;font-size:12px;color:var(--muted)}
.va-field input{height:42px;border:1px solid var(--line);background:#0c1713;border-radius:3px;padding:0 12px;color:var(--ink);outline:none;font-size:14px}
.va-field input:focus{border-color:var(--mint);box-shadow:0 0 0 2px rgba(120,224,176,.14)}
.va-btn{height:32px;padding:0 12px;border:1px solid var(--line);border-radius:3px;color:var(--ink);display:inline-flex;align-items:center;gap:6px;font-size:13px;white-space:nowrap}
.va-btn:hover{border-color:var(--line2);background:var(--panel2)}
.va-btn.pri{background:var(--mint);border-color:var(--mint);color:#07231a;font-weight:600}
.va-btn.pri:hover{background:#9cecc7}
.va-btn.ghost{color:var(--muted)}
.va-btn.sm{height:26px;padding:0 8px;font-size:12px}
.va-btn[disabled]{opacity:.4;cursor:not-allowed}
.va-form .va-btn.pri{height:42px;justify-content:center;margin-top:5px;font-size:14px}
.va-hint{margin:0;font-size:11.5px;color:var(--muted)}
.va-quick{border-top:1px solid var(--line);padding-top:13px;margin-top:5px;display:flex;flex-direction:column;gap:8px}
.va-quick>span{font-size:11.5px;color:var(--muted)}
.va-quick-row{display:flex;gap:6px}
.va-quick-row .va-btn{flex:1;justify-content:center;font-size:12px}

/* ---------- 外壳 ---------- */
.va-app{display:grid;grid-template-columns:76px minmax(0,1fr);min-height:100vh;background:var(--bg)}
.va-rail{display:flex;flex-direction:column;align-items:center;gap:8px;padding:14px 0 16px;background:#09120f;border-right:1px solid var(--line);position:sticky;top:0;height:100vh}
.va-rail .va-mark{margin-bottom:8px}
.va-rail-nav{display:flex;flex-direction:column;gap:6px;width:100%;align-items:center}
.va-rail-btn{width:52px;height:52px;border-radius:3px;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:2px;color:var(--muted);position:relative}
.va-rail-btn span{font-size:10px}
.va-rail-btn:hover{color:var(--ink);background:var(--panel)}
.va-rail-btn.on{color:var(--mint);background:var(--panel)}
.va-rail-btn.on::before{content:"";position:absolute;left:-12px;top:9px;bottom:9px;width:2px;background:var(--mint)}
.va-avatar{margin-top:auto;width:34px;height:34px;border-radius:50%;border:1px solid var(--line2);color:var(--mint);display:grid;place-items:center;font-size:13px}
.va-avatar:hover{border-color:var(--mint)}
.va-main{min-width:0;display:flex;flex-direction:column}
.va-top{height:60px;display:flex;align-items:center;gap:14px;padding:0 24px;border-bottom:1px solid var(--line);background:rgba(11,21,18,.92);position:sticky;top:0;z-index:20;backdrop-filter:blur(6px)}
.va-search{display:flex;align-items:center;gap:10px;height:34px;padding:0 12px;width:min(430px,42vw);border:1px solid var(--line);border-radius:3px;color:var(--muted);font-size:12.5px;text-align:left}
.va-search:hover{border-color:var(--line2);color:var(--ink)}
.va-search kbd{margin-left:auto;font:11px var(--mono);border:1px solid var(--line);border-radius:3px;padding:2px 5px;color:var(--muted)}
.va-top-right{margin-left:auto;display:flex;align-items:center;gap:9px}
.va-term-chip{font-size:11.5px;color:var(--mint);border:1px solid var(--mint-dim);border-radius:2px;padding:4px 8px;white-space:nowrap}
.va-select{height:32px;background:#0c1713;border:1px solid var(--line);border-radius:3px;padding:0 8px;color:var(--ink);outline:none}
.va-select:focus{border-color:var(--mint)}
.va-body{padding:24px 26px 96px;display:flex;flex-direction:column;gap:18px;max-width:1500px;width:100%}
.va-head{display:flex;align-items:flex-end;justify-content:space-between;gap:16px;flex-wrap:wrap}
.va-head h1{margin:0;font-size:26px;font-weight:600;letter-spacing:.01em}
.va-head p{margin:5px 0 0;color:var(--muted);font-size:12.5px}
.va-head-actions{display:flex;gap:8px;flex-wrap:wrap}

/* ---------- 读数带 ---------- */
.va-reads{display:grid;grid-template-columns:repeat(4,1fr);border-top:1px solid var(--line);border-bottom:1px solid var(--line)}
.va-read{padding:15px 18px;border-left:1px solid var(--line);min-width:0}
.va-read:first-child{border-left:0;padding-left:0}
.va-read span{font-size:11.5px;color:var(--muted)}
.va-read b{display:block;margin-top:7px;font:600 33px/1.1 var(--mono);letter-spacing:.01em}
.va-read em{display:block;margin-top:5px;font-style:normal;font-size:11px;color:var(--mint)}
.va-read em.dim{color:var(--muted)}

/* ---------- 面板 ---------- */
.va-panel{background:var(--panel);border:1px solid var(--line);border-radius:4px;padding:16px 18px;min-width:0}
.va-panel>header{display:flex;align-items:baseline;justify-content:space-between;gap:12px;margin-bottom:10px}
.va-panel h2{margin:0;font-size:13.5px;font-weight:600}
.va-panel header span{font-size:11px;color:var(--muted)}
.va-home-grid{display:grid;grid-template-columns:minmax(0,1.55fr) minmax(0,1fr);gap:16px}
.va-home-grid2{display:grid;grid-template-columns:minmax(0,1fr) minmax(0,1fr);gap:16px}
.va-load{display:flex;flex-direction:column}
.va-load-row{display:grid;grid-template-columns:minmax(0,1.3fr) minmax(110px,1fr) 62px;gap:14px;align-items:center;padding:11px 0;border-top:1px solid var(--line)}
.va-load-row:first-child{border-top:0}
.va-load-name b{display:block;font-weight:500;font-size:13px}
.va-load-name span{display:block;font-size:11px;color:var(--muted);margin-top:2px}
.va-bar{height:6px;background:#0b1914;border:1px solid var(--line);border-radius:99px;overflow:hidden}
.va-bar i{display:block;height:100%;background:var(--mint);transition:width .35s ease}
.va-bar i.hot{background:var(--amber)}
.va-load-meta{margin-top:5px;font:10.5px var(--mono);color:var(--muted)}
.va-count{font:12px var(--mono);color:var(--muted);text-align:right}
.va-feed{list-style:none;margin:0;padding:0;display:flex;flex-direction:column}
.va-feed li{display:grid;grid-template-columns:66px 1fr;gap:12px;padding:9px 0;border-top:1px solid var(--line);font-size:12.5px;color:#c2d3c8}
.va-feed li:first-child{border-top:0}
.va-feed time{font:10.5px var(--mono);color:var(--muted);white-space:nowrap}
.va-feed li.t-ok span{color:#cfe9da}
.va-feed li.t-warn span{color:#e9d3ae}
.va-feed li.t-danger span{color:#ebc0b8}
.va-feed li.t-info span{color:#c3d6f5}
.va-todo{display:flex;flex-direction:column}
.va-todo button{display:flex;align-items:center;justify-content:space-between;gap:12px;padding:11px 0;border-top:1px solid var(--line);text-align:left;color:#c2d3c8;font-size:12.5px}
.va-todo button:first-child{border-top:0}
.va-todo button:hover{color:var(--mint)}
.va-todo b{font:600 18px var(--mono);color:var(--ink)}
.va-recent{display:flex;flex-direction:column}
.va-recent button{display:flex;align-items:center;gap:10px;padding:9px 0;border-top:1px solid var(--line);text-align:left;font-size:12.5px}
.va-recent button:first-child{border-top:0}
.va-recent button:hover .va-strong{color:var(--mint)}
.va-recent .va-mini{width:28px;height:28px;border-radius:50%;border:1px solid var(--line2);display:grid;place-items:center;font-size:11px;color:var(--mint)}
.va-strong{font-weight:500}
.va-recent .va-sub{margin-left:auto;font-size:11px;color:var(--muted)}

/* ---------- 工具条 / 表格 ---------- */
.va-toolbar{display:flex;align-items:center;gap:9px;flex-wrap:wrap}
.va-input{height:32px;border:1px solid var(--line);background:#0c1713;border-radius:3px;padding:0 10px;color:var(--ink);outline:none;min-width:0}
.va-input:focus{border-color:var(--mint);box-shadow:0 0 0 2px rgba(120,224,176,.13)}
.va-input::placeholder{color:#5f7568}
.va-chips{display:flex;gap:4px;flex-wrap:wrap}
.va-chip{height:28px;padding:0 10px;border:1px solid var(--line);border-radius:99px;font-size:12px;color:var(--muted)}
.va-chip:hover{color:var(--ink);border-color:var(--line2)}
.va-chip.on{background:var(--mint);border-color:var(--mint);color:#07231a;font-weight:600}
.va-table-wrap{border:1px solid var(--line);border-radius:4px;overflow-x:auto;background:var(--panel)}
.va-table{width:100%;border-collapse:collapse;font-size:13px;min-width:640px}
.va-table th{text-align:left;font-weight:500;font-size:11.5px;color:var(--muted);padding:10px 14px;border-bottom:1px solid var(--line);background:#0d1a15;white-space:nowrap}
.va-table td{padding:11px 14px;border-bottom:1px solid var(--line);vertical-align:middle}
.va-table tbody tr:last-child td{border-bottom:0}
.va-table tbody tr.click{cursor:pointer}
.va-table tbody tr.click:hover td{background:#122219}
.va-table .num{font-family:var(--mono);color:var(--muted);font-size:12px}
.va-table .va-expand{display:inline-block;width:16px;color:var(--muted);font-family:var(--mono)}
.va-table tr.open td{background:#122219}
.va-tag{display:inline-flex;align-items:center;gap:5px;font-size:11.5px;color:var(--muted);white-space:nowrap}
.va-tag::before{content:"";width:5px;height:5px;border-radius:50%;background:currentColor}
.va-tag.ok{color:var(--mint)}
.va-tag.warn{color:var(--amber)}
.va-tag.off{color:#7d8f84}
.va-tag.info{color:var(--blue)}
.va-tag.danger{color:var(--red)}
.va-detail-row td{padding:0 !important;border-bottom:1px solid var(--line)}
.va-detail{background:#0d1a15;border-left:2px solid var(--mint)}
.va-detail-inner{display:grid;grid-template-columns:minmax(0,.85fr) minmax(0,1.15fr);gap:24px;padding:14px 18px 16px}
.va-kv{display:grid;grid-template-columns:64px 1fr;gap:6px 12px;margin:0;font-size:12.5px}
.va-kv dt{color:var(--muted)}
.va-kv dd{margin:0}
.va-detail-actions{display:flex;gap:8px;margin-top:14px}
.va-mini-table{width:100%;border-collapse:collapse;font-size:12.5px}
.va-mini-table th{text-align:left;font-weight:500;font-size:11px;color:var(--muted);padding:6px 0;border-bottom:1px solid var(--line)}
.va-mini-table td{padding:6px 0;border-bottom:1px solid #16281f}
.va-mini-table tr:last-child td{border-bottom:0}
.va-mini-table td:last-child,.va-mini-table th:last-child{text-align:right}
.va-pager{display:flex;justify-content:space-between;align-items:center;gap:10px;font-size:12px;color:var(--muted)}
.va-pages{display:flex;gap:4px}
.va-pg{min-width:28px;height:28px;border:1px solid var(--line);border-radius:3px;color:var(--muted);font-size:12px;padding:0 6px}
.va-pg:hover{color:var(--ink);border-color:var(--line2)}
.va-pg.on{background:var(--mint);border-color:var(--mint);color:#07231a;font-weight:600}
.va-tabs{display:flex;gap:18px;border-bottom:1px solid var(--line)}
.va-tab{padding:0 2px 8px;color:var(--muted);font-size:13px;border-bottom:2px solid transparent;margin-bottom:-1px}
.va-tab:hover{color:var(--ink)}
.va-tab.on{color:var(--ink);border-bottom-color:var(--mint)}
.va-score{width:70px;height:30px;background:#0c1713;border:1px solid var(--line);border-radius:3px;color:var(--ink);padding:0 8px;text-align:right;font-family:var(--mono)}
.va-score:focus{outline:none;border-color:var(--mint);box-shadow:0 0 0 2px rgba(120,224,176,.12)}
.va-save{display:flex;justify-content:space-between;align-items:center;gap:12px;padding:11px 14px;border:1px solid var(--line);background:var(--panel);border-radius:4px;font-size:12px;color:var(--muted);flex-wrap:wrap}
.va-course-row{display:grid;grid-template-columns:minmax(0,1.4fr) minmax(110px,.9fr) 74px 84px;gap:14px;align-items:center;padding:12px 0;border-top:1px solid var(--line)}
.va-course-row:first-child{border-top:0}
.va-course-name b{display:block;font-weight:500;font-size:13.5px}
.va-course-name span{font-size:11px;color:var(--muted)}
.va-scorebar{height:4px;background:#0b1914;border-radius:99px;overflow:hidden;margin-top:6px}
.va-scorebar i{display:block;height:100%;background:var(--mint)}
.va-scorebar i.b{background:var(--blue)}
.va-scorebar i.c{background:var(--amber)}
.va-scorebar i.d{background:var(--red)}
.va-empty{padding:34px 0;text-align:center;color:var(--muted);font-size:12.5px}

/* ---------- 命令面板 ---------- */
.va-palette{position:fixed;inset:0;z-index:200}
.va-palette-backdrop{position:absolute;inset:0;background:rgba(4,10,8,.62);backdrop-filter:blur(2px)}
.va-palette-box{position:absolute;top:16vh;left:50%;transform:translateX(-50%);width:min(560px,92vw);background:#0e1b15;border:1px solid var(--line2);border-radius:6px;box-shadow:0 30px 80px rgba(0,0,0,.5);overflow:hidden}
.va-palette-input{display:flex;align-items:center;gap:10px;padding:12px 14px;border-bottom:1px solid var(--line);color:var(--muted)}
.va-palette-input input{flex:1;background:none;border:0;outline:none;color:var(--ink);font-size:14px}
.va-palette-input input::placeholder{color:#5f7568}
.va-palette-input kbd{font:10.5px var(--mono);border:1px solid var(--line);border-radius:3px;padding:2px 5px}
.va-palette-list{max-height:46vh;overflow:auto;padding:6px}
.palette-item{display:flex;align-items:center;gap:10px;width:100%;padding:9px 10px;border-radius:3px;text-align:left;font-size:13px;color:#cfddd4}
.palette-item:hover{background:var(--panel2);color:var(--mint)}
.palette-item svg{width:16px;height:16px}
.palette-item span{margin-left:auto;font-size:10.5px;color:var(--muted)}
.palette-empty{padding:22px;text-align:center;color:var(--muted);font-size:12.5px;margin:0}

@media (max-width:1080px){
  .va-login{grid-template-columns:1fr}
  .va-login-hero{min-height:auto;border-right:0;border-bottom:1px solid var(--line)}
  .va-login-hero::after{display:none}
  .va-login-pane{padding:32px 24px 48px}
  .va-home-grid,.va-home-grid2{grid-template-columns:1fr}
  .va-reads{grid-template-columns:repeat(2,1fr)}
  .va-read:nth-child(3){border-left:0;padding-left:0}
  .va-read:nth-child(n+3){border-top:1px solid var(--line)}
  .va-detail-inner{grid-template-columns:1fr}
}
@media (max-width:760px){
  .va-app{grid-template-columns:56px minmax(0,1fr)}
  .va-rail-btn{width:44px;height:46px}
  .va-rail-btn span{display:none}
  .va-rail-btn.on::before{left:-6px}
  .va-body{padding:18px 14px 92px}
  .va-term-chip{display:none}
  .va-search{width:auto;flex:1}
  .va-search kbd{display:none}
  .va-top{padding:0 14px;gap:8px}
  .va-head h1{font-size:22px}
}
`
  };

  function icon(name) {
    return '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' + (DB.ICONS[name] || '') + '</svg>';
  }
  function esc(value) {
    return String(value == null ? '' : value).replace(/[&<>"]/g, function (c) {
      return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c];
    });
  }
  function meter(pct, hot) {
    return '<div class="va-bar"><i class="' + (hot ? 'hot' : '') + '" style="width:' + Math.min(100, pct) + '%"></i></div>';
  }
  function tag(text, tone) {
    return '<span class="va-tag ' + (tone || '') + '">' + esc(text) + '</span>';
  }
  function statusTag(status) {
    return tag(status, DB.statusTone(status));
  }
  function scoreCell(score) {
    if (score === null || score === undefined) return tag('待录入', 'warn');
    return '<span class="num">' + score + '</span>';
  }
  function head(title, meta, actions) {
    return '<div class="va-head"><div><h1>' + title + '</h1><p>' + meta + '</p></div>'
      + '<div class="va-head-actions">' + (actions || '') + '</div></div>';
  }
  function pager(total, page, pages) {
    let buttons = '';
    for (let i = 1; i <= pages; i += 1) {
      buttons += '<button class="va-pg ' + (i === page ? 'on' : '') + '" data-act="page" data-page="' + i + '">' + i + '</button>';
    }
    return '<div class="va-pager"><span>共 ' + total + ' 条 · 第 ' + page + ' / ' + pages + ' 页</span><div class="va-pages">' + buttons + '</div></div>';
  }
  function offeringTitle(offering) {
    const course = DB.offeringCourse(offering);
    return course ? course.name : '—';
  }
  function currentOfferings() {
    return DB.OFFERINGS.filter(function (o) { return o.term === DB.CUR_TERM; });
  }
  function pendingScores() {
    return currentOfferings().reduce(function (n, o) { return n + DB.offeringStats(o.id).pending; }, 0);
  }
  function myOfferings(user) {
    return DB.OFFERINGS.filter(function (o) { return o.teacherId === user.teacherId; });
  }

  A.login = function () {
    const offers = currentOfferings();
    return `
    <div class="va-login">
      <section class="va-login-hero">
        <div class="va-login-brand"><span class="va-mark">学</span><span>学生管理系统 · 夜间值班台</span></div>
        <h1>把全校的学籍，<br>放在一块屏上。</h1>
        <p class="va-login-lead">学生、班级、开课、成绩与账号，一套口令全部可达。为教务处夜间值班与批量核对准备的高密度界面。</p>
        <div class="va-term">
          <div class="va-term-head"><b>${DB.CUR_TERM}</b><span>开课负载</span></div>
          ${offers.map(function (o) {
            const stats = DB.offeringStats(o.id);
            return '<div class="va-term-row"><span>' + esc(offeringTitle(o)) + '</span>'
              + meter(stats.pct, stats.pct >= 85)
              + '<em>' + stats.enrolled + '/' + o.capacity + '</em></div>';
          }).join('')}
        </div>
        <p class="va-login-foot">Ctrl / ⌘ + K 打开命令面板 · ← → 切换原型变体</p>
      </section>
      <section class="va-login-pane">
        <form class="va-form" data-act="login-form">
          <h2>登录</h2>
          <p class="va-form-note">用一个账号进入对应角色的值班界面。</p>
          <label class="va-field"><span>用户名</span><input data-input="username" value="admin" autocomplete="off"></label>
          <label class="va-field"><span>密码</span><input data-input="password" type="password" value="123456" autocomplete="current-password"></label>
          <button class="va-btn pri" type="submit">进入系统</button>
          <p class="va-hint">演示密码固定为 123456</p>
          <div class="va-quick">
            <span>快速身份</span>
            <div class="va-quick-row">
              <button class="va-btn" type="button" data-act="login" data-role="admin">管理员</button>
              <button class="va-btn" type="button" data-act="login" data-role="teacher">教师</button>
              <button class="va-btn" type="button" data-act="login" data-role="student">学生</button>
            </div>
          </div>
        </form>
      </section>
    </div>`;
  };

  A.shell = function (state, user) {
    const nav = DB.NAV[user.role];
    const roleKey = user.role === 'ADMIN' ? 'admin' : user.role === 'TEACHER' ? 'teacher' : 'student';
    return `
    <div class="va-app">
      <aside class="va-rail">
        <span class="va-mark">学</span>
        <nav class="va-rail-nav" aria-label="主导航">
          ${nav.map(function (item) {
            const on = state.page === item.key || (item.key === 'offerings' && state.page === 'roster');
            return '<button class="va-rail-btn ' + (on ? 'on' : '') + '" data-act="nav" data-page="' + item.key + '" title="' + esc(item.full) + '">'
              + icon(item.icon) + '<span>' + esc(item.label) + '</span></button>';
          }).join('')}
        </nav>
        <button class="va-avatar" data-act="toast" data-msg="${esc(user.name)} · ${DB.ROLE_LABEL[user.role]}" aria-label="当前身份">${esc(DB.initials(user.name))}</button>
      </aside>
      <div class="va-main">
        <header class="va-top">
          <button class="va-search" data-act="palette-open">${icon('search')}<span>搜索学生、开课或执行命令</span><kbd>Ctrl K</kbd></button>
          <div class="va-top-right">
            <span class="va-term-chip">${DB.CUR_TERM}</span>
            <select class="va-select" data-act="role-select" aria-label="切换演示身份">
              <option value="admin" ${roleKey === 'admin' ? 'selected' : ''}>管理员</option>
              <option value="teacher" ${roleKey === 'teacher' ? 'selected' : ''}>教师 · 王建国</option>
              <option value="student" ${roleKey === 'student' ? 'selected' : ''}>学生 · 张伟</option>
            </select>
            <button class="va-btn ghost" data-act="logout">退出</button>
          </div>
        </header>
        <div class="va-body">${A.body(state, user)}</div>
      </div>
      ${state.paletteOpen ? A.palette(state, user) : ''}
    </div>`;
  };

  A.body = function (state, user) {
    switch (state.page) {
      case 'home': return A.home(state, user);
      case 'students': return A.students(state, user);
      case 'classes': return A.classes(state, user);
      case 'courses': return A.courses(state, user);
      case 'grades': return A.grades(state, user);
      case 'users': return A.users(state, user);
      case 'offerings': return A.offerings(state, user);
      case 'roster': return A.roster(state, user);
      case 'myCourses': return A.myCourses(state, user);
      case 'myGrades': return A.myGrades(state, user);
      default: return '<div class="va-empty">页面不存在</div>';
    }
  };

  /* ---------------- 管理员 ---------------- */

  A.home = function (state, user) {
    const students = DB.STUDENTS;
    const active = students.filter(function (s) { return s.status === '在读'; }).length;
    const offers = currentOfferings();
    const pending = pendingScores();
    const readers = [
      ['在册学生', students.length, '本学期新增 4 人'],
      ['在读', active, '休学 2 · 退学 2'],
      ['本学期开课', offers.length, '覆盖 ' + offers.reduce(function (n, o) { return n + DB.offeringStats(o.id).enrolled; }, 0) + ' 人次'],
      ['待录入成绩', pending, '当前学期全部开课']
    ];
    const latest = DB.STUDENTS.slice(-4).reverse();
    return head('值班总览', DB.TODAY + ' · ' + DB.ROLE_LABEL[user.role] + ' ' + user.name,
      '<button class="va-btn" data-act="toast" data-msg="原型不执行导出">导出周报</button>'
      + '<button class="va-btn pri" data-act="toast" data-msg="原型不创建数据">新增学生</button>')
      + '<div class="va-reads">' + readers.map(function (r) {
        return '<div class="va-read"><span>' + r[0] + '</span><b>' + r[1] + '</b><em>' + r[2] + '</em></div>';
      }).join('') + '</div>'
      + '<div class="va-home-grid">'
        + '<section class="va-panel"><header><h2>本学期开课负载</h2><span>' + offers.length + ' 门在开</span></header><div class="va-load">'
        + offers.map(function (o) {
          const course = DB.offeringCourse(o);
          const stats = DB.offeringStats(o.id);
          return '<div class="va-load-row"><div class="va-load-name"><b>' + esc(course.name) + '</b><span>' + esc(course.code) + ' · ' + esc(DB.offeringTeacher(o)) + '</span></div>'
            + '<div>' + meter(stats.pct, stats.pct >= 85) + '<div class="va-load-meta">' + stats.enrolled + ' / ' + o.capacity + ' 人</div></div>'
            + '<div class="va-count">' + stats.pct + '%</div></div>';
        }).join('')
        + '</div></section>'
        + '<section class="va-panel"><header><h2>值班记录</h2><span>近 24 小时</span></header><ul class="va-feed">'
        + DB.FEED.map(function (f) {
          return '<li class="t-' + f.tone + '"><time>' + f.time + '</time><span>' + f.text + '</span></li>';
        }).join('') + '</ul></section>'
      + '</div>'
      + '<div class="va-home-grid2">'
        + '<section class="va-panel"><header><h2>待办</h2><span>按截止时间</span></header><div class="va-todo">'
        + '<button data-act="nav" data-page="grades"><span>本学期待录入成绩</span><b>' + pending + '</b></button>'
        + '<button data-act="nav" data-page="courses"><span>开课容量已达 85%</span><b>' + offers.filter(function (o) { return DB.offeringStats(o.id).pct >= 85; }).length + '</b></button>'
        + '<button data-act="nav" data-page="users"><span>停用账号待复核</span><b>1</b></button>'
        + '</div></section>'
        + '<section class="va-panel"><header><h2>最近入学</h2><span>按入学时间</span></header><div class="va-recent">'
        + latest.map(function (s) {
          return '<button data-act="nav" data-page="students"><span class="va-mini">' + esc(DB.initials(s.name)) + '</span><span class="va-strong">' + esc(s.name) + '</span><span class="va-sub">' + esc(DB.classById(s.classId).name) + ' · ' + s.enrolled.slice(0, 7) + '</span></button>';
        }).join('')
        + '</div></section>'
      + '</div>';
  };

  A.students = function (state) {
    const list = DB.filterStudents(state.q, state.classFilter, state.statusFilter);
    const size = 8;
    const pages = Math.max(1, Math.ceil(list.length / size));
    const page = Math.min(state.pageNo, pages);
    const rows = list.slice((page - 1) * size, page * size);
    const chips = [{ id: 'all', name: '全部' }].concat(DB.CLASSES.map(function (c) { return { id: c.id, name: c.name }; }));

    return head('学生档案', '在册 ' + DB.STUDENTS.length + ' 人 · 点击任意一行展开档案与成绩',
      '<button class="va-btn" data-act="reset-filters">重置</button>'
      + '<button class="va-btn pri" data-act="toast" data-msg="原型不创建数据">新增学生</button>')
      + '<div class="va-toolbar">'
        + '<input class="va-input" data-input="q" value="' + esc(state.q) + '" placeholder="搜索姓名或学号" style="width:220px">'
        + '<div class="va-chips">' + chips.map(function (c) {
          return '<button class="va-chip ' + (state.classFilter === c.id ? 'on' : '') + '" data-act="class-filter" data-id="' + c.id + '">' + esc(c.name) + '</button>';
        }).join('') + '</div>'
        + '<select class="va-select" data-act="status-select" style="margin-left:auto">'
        + ['all', '在读', '休学', '退学'].map(function (s) {
          return '<option value="' + s + '" ' + (state.statusFilter === s ? 'selected' : '') + '>' + (s === 'all' ? '全部状态' : s) + '</option>';
        }).join('') + '</select>'
      + '</div>'
      + '<div class="va-table-wrap"><table class="va-table"><thead><tr>'
        + '<th style="width:110px">学号</th><th>姓名</th><th style="width:52px">性别</th><th style="width:110px">班级</th>'
        + '<th style="width:84px">状态</th><th style="width:128px">联系电话</th><th style="width:110px">入学时间</th>'
        + '</tr></thead><tbody>'
        + (rows.length ? rows.map(function (s) {
          const open = state.detailId === s.id;
          const enrollmentRows = DB.enrollmentsOfStudent(s.id);
          return '<tr class="click ' + (open ? 'open' : '') + '" data-act="open-student" data-id="' + s.id + '">'
            + '<td class="num">' + s.no + '</td>'
            + '<td><span class="va-expand">' + (open ? '−' : '+') + '</span>' + esc(s.name) + '</td>'
            + '<td class="num">' + s.gender + '</td>'
            + '<td>' + esc(DB.classById(s.classId).name) + '</td>'
            + '<td>' + statusTag(s.status) + '</td>'
            + '<td class="num">' + s.phone + '</td>'
            + '<td class="num">' + s.enrolled + '</td></tr>'
            + (open ? '<tr class="va-detail-row"><td colspan="7"><div class="va-detail"><div class="va-detail-inner">'
              + '<div><dl class="va-kv">'
              + '<dt>学号</dt><dd>' + s.no + '</dd><dt>姓名</dt><dd>' + esc(s.name) + '</dd>'
              + '<dt>班级</dt><dd>' + esc(DB.classById(s.classId).name) + '</dd><dt>状态</dt><dd>' + statusTag(s.status) + '</dd>'
              + '<dt>电话</dt><dd>' + s.phone + '</dd><dt>入学</dt><dd>' + s.enrolled + '</dd></dl>'
              + '<div class="va-detail-actions"><button class="va-btn sm pri" data-act="toast" data-msg="原型不执行修改">编辑档案</button>'
              + '<button class="va-btn sm" data-act="toast" data-msg="原型不执行转班">转班</button></div></div>'
              + '<div><table class="va-mini-table"><thead><tr><th>课程</th><th>学期</th><th style="width:52px">学分</th><th style="width:64px">成绩</th></tr></thead><tbody>'
              + (enrollmentRows.length ? enrollmentRows.map(function (e) {
                const o = DB.offeringById(e.offeringId);
                const c = DB.offeringCourse(o);
                return '<tr><td>' + esc(c.name) + '</td><td class="num">' + o.term.slice(0, 9) + '</td><td class="num">' + c.credit + '</td><td style="text-align:right">' + scoreCell(e.score) + '</td></tr>';
              }).join('') : '<tr><td colspan="4" class="va-empty">暂无选课</td></tr>')
              + '</tbody></table></div>'
              + '</div></div></td></tr>' : '');
        }).join('') : '<tr><td colspan="7"><div class="va-empty">没有符合条件的学生</div></td></tr>')
        + '</tbody></table></div>'
      + pager(list.length, page, pages);
  };

  A.classes = function () {
    return head('班级管理', '共 ' + DB.CLASSES.length + ' 个班级 · 学生同一时刻只归属一个班级',
      '<button class="va-btn pri" data-act="toast" data-msg="原型不创建数据">新增班级</button>')
      + '<div class="va-table-wrap"><table class="va-table"><thead><tr>'
        + '<th>班级名称</th><th style="width:80px">年级</th><th style="width:120px">班主任</th>'
        + '<th style="width:88px">学生数</th><th style="width:220px">在读占比</th><th style="width:110px">操作</th>'
        + '</tr></thead><tbody>'
        + DB.CLASSES.map(function (c) {
          const members = DB.studentsOfClass(c.id);
          const active = members.filter(function (s) { return s.status === '在读'; }).length;
          const pct = members.length ? Math.round((active / members.length) * 100) : 0;
          return '<tr><td><span class="va-strong">' + esc(c.name) + '</span></td>'
            + '<td class="num">' + c.grade + '</td><td>' + esc(c.headTeacher) + '</td><td class="num">' + members.length + '</td>'
            + '<td>' + meter(pct, pct < 80) + '<div class="va-load-meta">' + active + ' 人在读 · ' + pct + '%</div></td>'
            + '<td><button class="va-btn sm" data-act="view-class" data-id="' + c.id + '">查看学生</button></td></tr>';
        }).join('')
        + '</tbody></table></div>';
  };

  A.courses = function (state) {
    const tab = state.tab === 'offerings' ? 'offerings' : 'courses';
    return head('课程与开课', '课程是跨学期模板 · 开课绑定学期、教师与容量',
      '<button class="va-btn pri" data-act="toast" data-msg="原型不创建数据">新增课程</button>')
      + '<div class="va-tabs">'
        + '<button class="va-tab ' + (tab === 'courses' ? 'on' : '') + '" data-act="tab" data-tab="courses">课程</button>'
        + '<button class="va-tab ' + (tab === 'offerings' ? 'on' : '') + '" data-act="tab" data-tab="offerings">开课</button>'
      + '</div>'
      + (tab === 'courses'
        ? '<div class="va-table-wrap"><table class="va-table"><thead><tr><th style="width:130px">课程编号</th><th>课程名称</th><th style="width:80px">学分</th><th style="width:100px">开课次数</th><th style="width:100px">在开</th></tr></thead><tbody>'
          + DB.COURSES.map(function (c) {
            const count = DB.OFFERINGS.filter(function (o) { return o.courseId === c.id; }).length;
            const active = DB.OFFERINGS.filter(function (o) { return o.courseId === c.id && o.term === DB.CUR_TERM; }).length;
            return '<tr><td class="num">' + c.code + '</td><td class="va-strong">' + esc(c.name) + '</td>'
              + '<td class="num">' + c.credit + '</td><td class="num">' + count + '</td>'
              + '<td>' + (active ? tag('本学期在开', 'ok') : tag('仅历史', 'off')) + '</td></tr>';
          }).join('')
          + '</tbody></table></div>'
        : '<div class="va-table-wrap"><table class="va-table"><thead><tr>'
          + '<th>课程</th><th style="width:150px">学期</th><th style="width:110px">教师</th>'
          + '<th style="width:200px">已选 / 容量</th><th style="width:90px">状态</th></tr></thead><tbody>'
          + DB.OFFERINGS.map(function (o) {
            const c = DB.offeringCourse(o);
            const stats = DB.offeringStats(o.id);
            return '<tr><td><span class="va-strong">' + esc(c.name) + '</span> <span class="num">' + c.code + '</span></td>'
              + '<td class="num">' + o.term + '</td><td>' + esc(DB.offeringTeacher(o)) + '</td>'
              + '<td>' + meter(stats.pct, stats.pct >= 85) + '<div class="va-load-meta">' + stats.enrolled + ' / ' + o.capacity + ' 人</div></td>'
              + '<td>' + (stats.full ? tag('已满', 'danger') : tag('可选', 'ok')) + '</td></tr>';
          }).join('')
          + '</tbody></table></div>');
  };

  A.grades = function (state) {
    const offering = DB.offeringById(state.offeringId) || DB.OFFERINGS[0];
    const rows = DB.enrollmentsOfOffering(offering.id);
    const stats = DB.offeringStats(offering.id);
    const scored = rows.map(function (e) { return e.score; }).filter(function (s) { return s !== null; });
    const high = scored.length ? Math.max.apply(null, scored) : null;
    const low = scored.length ? Math.min.apply(null, scored) : null;
    return head('成绩管理', '按开课查看全部成绩 · 修改成绩由授课教师完成',
      '<button class="va-btn" data-act="toast" data-msg="原型不执行导出">导出</button>')
      + '<div class="va-toolbar"><select class="va-select" data-act="offering-select" style="min-width:320px">'
        + DB.OFFERINGS.map(function (o) {
          return '<option value="' + o.id + '" ' + (o.id === offering.id ? 'selected' : '') + '>' + esc(offeringTitle(o)) + ' · ' + o.term + ' · ' + esc(DB.offeringTeacher(o)) + '</option>';
        }).join('') + '</select><span class="va-hint">共 ' + rows.length + ' 人选课</span></div>'
      + '<div class="va-reads">'
        + '<div class="va-read"><span>平均分</span><b>' + (stats.avg === null ? '—' : stats.avg) + '</b><em class="dim">已出分 ' + stats.scored + ' 人</em></div>'
        + '<div class="va-read"><span>最高分</span><b>' + (high === null ? '—' : high) + '</b><em class="dim">单次开课</em></div>'
        + '<div class="va-read"><span>最低分</span><b>' + (low === null ? '—' : low) + '</b><em class="dim">单次开课</em></div>'
        + '<div class="va-read"><span>待录入</span><b>' + stats.pending + '</b><em>需要教师补录</em></div>'
      + '</div>'
      + '<div class="va-table-wrap"><table class="va-table"><thead><tr>'
        + '<th style="width:110px">学号</th><th>姓名</th><th style="width:120px">班级</th><th style="width:110px">分数</th>'
        + '</tr></thead><tbody>'
        + rows.map(function (e) {
          const s = DB.studentById(e.studentId);
          return '<tr><td class="num">' + s.no + '</td><td class="va-strong">' + esc(s.name) + '</td>'
            + '<td>' + esc(DB.classById(s.classId).name) + '</td><td>' + scoreCell(e.score) + '</td></tr>';
        }).join('')
        + '</tbody></table></div>'
      + '<p class="va-hint">成绩留空表示尚未录入；本页只读，录入入口在教师的「我的开课 → 录入成绩」。</p>';
  };

  A.users = function () {
    return head('用户账号', '一个账号对应一个角色，与学生或教师档案一一对应',
      '<button class="va-btn pri" data-act="toast" data-msg="原型不创建数据">新增账号</button>')
      + '<div class="va-table-wrap"><table class="va-table"><thead><tr>'
        + '<th>用户名</th><th>姓名</th><th style="width:90px">角色</th><th style="width:80px">状态</th>'
        + '<th style="width:170px">最近登录</th><th style="width:100px">操作</th>'
        + '</tr></thead><tbody>'
        + DB.USERS.map(function (u) {
          return '<tr><td class="num">' + esc(u.username) + '</td><td class="va-strong">' + esc(u.name) + '</td>'
            + '<td>' + tag(DB.ROLE_LABEL[u.role], u.role === 'ADMIN' ? 'danger' : u.role === 'TEACHER' ? 'info' : 'ok') + '</td>'
            + '<td>' + tag(u.status, u.status === '启用' ? 'ok' : 'off') + '</td>'
            + '<td class="num">' + u.lastLogin + '</td>'
            + '<td><button class="va-btn sm" data-act="toast" data-msg="原型不重置密码">重置密码</button></td></tr>';
        }).join('')
        + '</tbody></table></div>';
  };

  /* ---------------- 教师 ---------------- */

  A.offerings = function (state, user) {
    const mine = myOfferings(user);
    const enrolled = mine.reduce(function (n, o) { return n + DB.offeringStats(o.id).enrolled; }, 0);
    const pending = mine.reduce(function (n, o) { return n + DB.offeringStats(o.id).pending; }, 0);
    return head('我的开课', '只展示本人讲授的开课 · 点击进入名单录入成绩',
      '<button class="va-btn" data-act="toast" data-msg="原型不执行导出">导出名单</button>')
      + '<div class="va-reads">'
        + '<div class="va-read"><span>我的开课</span><b>' + mine.length + '</b><em>跨学期</em></div>'
        + '<div class="va-read"><span>选课人次</span><b>' + enrolled + '</b><em class="dim">全部开课</em></div>'
        + '<div class="va-read"><span>待录入成绩</span><b>' + pending + '</b><em>需要补录</em></div>'
        + '<div class="va-read"><span>本学期课时</span><b>' + mine.filter(function (o) { return o.term === DB.CUR_TERM; }).length + '</b><em>门在开</em></div>'
      + '</div>'
      + '<div class="va-table-wrap"><table class="va-table"><thead><tr>'
        + '<th>课程</th><th style="width:150px">学期</th><th style="width:70px">学分</th>'
        + '<th style="width:200px">已选 / 容量</th><th style="width:120px">操作</th>'
        + '</tr></thead><tbody>'
        + mine.map(function (o) {
          const c = DB.offeringCourse(o);
          const stats = DB.offeringStats(o.id);
          return '<tr><td><span class="va-strong">' + esc(c.name) + '</span> <span class="num">' + c.code + '</span></td>'
            + '<td class="num">' + o.term + '</td><td class="num">' + c.credit + '</td>'
            + '<td>' + meter(stats.pct, stats.pct >= 85) + '<div class="va-load-meta">' + stats.enrolled + ' / ' + o.capacity + ' 人</div></td>'
            + '<td><button class="va-btn sm pri" data-act="roster-select" data-id="' + o.id + '">打开名单</button></td></tr>';
        }).join('')
        + '</tbody></table></div>';
  };

  A.roster = function (state, user) {
    const mine = myOfferings(user);
    const offering = DB.offeringById(state.rosterOfferingId) || mine[0];
    const rows = DB.enrollmentsOfOffering(offering.id);
    const course = DB.offeringCourse(offering);
    return head('录入成绩', esc(course.name) + ' · ' + offering.term + ' · ' + esc(DB.offeringTeacher(offering)) + ' · 共 ' + rows.length + ' 人',
      '<select class="va-select" data-act="roster-offering-select" style="min-width:220px">'
        + mine.map(function (o) {
          return '<option value="' + o.id + '" ' + (o.id === offering.id ? 'selected' : '') + '>' + esc(offeringTitle(o)) + ' · ' + o.term + '</option>';
        }).join('') + '</select>')
      + '<div class="va-table-wrap"><table class="va-table"><thead><tr>'
        + '<th style="width:110px">学号</th><th>姓名</th><th style="width:130px">班级</th><th style="width:120px">分数（0–100）</th>'
        + '</tr></thead><tbody>'
        + rows.map(function (e) {
          const s = DB.studentById(e.studentId);
          const key = e.studentId + ':' + offering.id;
          const value = key in state.scoreDraft ? state.scoreDraft[key] : (e.score === null ? '' : e.score);
          return '<tr><td class="num">' + s.no + '</td><td class="va-strong">' + esc(s.name) + '</td>'
            + '<td>' + esc(DB.classById(s.classId).name) + '</td>'
            + '<td><input class="va-score" data-score="' + key + '" inputmode="numeric" value="' + value + '" placeholder="未录入"></td></tr>';
        }).join('')
        + '</tbody></table></div>'
      + '<div class="va-save"><span>留空表示尚未录入 · 保存后写入内存，刷新还原</span>'
        + '<button class="va-btn pri" data-act="save-scores">保存成绩</button></div>';
  };

  /* ---------------- 学生 ---------------- */

  A.myCourses = function (state, user) {
    const mine = DB.enrollmentsOfStudent(user.studentId);
    const current = mine.filter(function (e) { return DB.offeringById(e.offeringId).term === DB.CUR_TERM; });
    const history = mine.filter(function (e) { return DB.offeringById(e.offeringId).term !== DB.CUR_TERM; });
    const currentIds = current.map(function (e) { return e.offeringId; });
    const available = DB.OFFERINGS.filter(function (o) {
      return o.term === DB.CUR_TERM && currentIds.indexOf(o.id) < 0;
    });
    const credits = current.reduce(function (n, e) { return n + DB.offeringCourse(DB.offeringById(e.offeringId)).credit; }, 0);
    return head('我的选课', '仅可操作本学期开课 · 已有成绩的开课不能退课')
      + '<div class="va-reads">'
        + '<div class="va-read"><span>本学期已选</span><b>' + current.length + '</b><em>门课程</em></div>'
        + '<div class="va-read"><span>本学期学分</span><b>' + credits + '</b><em class="dim">已计入</em></div>'
        + '<div class="va-read"><span>可选开课</span><b>' + available.length + '</b><em>门待选</em></div>'
        + '<div class="va-read"><span>历史选课</span><b>' + history.length + '</b><em class="dim">门已结课</em></div>'
      + '</div>'
      + '<section class="va-panel"><header><h2>本学期已选</h2><span>' + DB.CUR_TERM + '</span></header>'
        + (current.length ? '<div>' + current.map(function (e) {
          const o = DB.offeringById(e.offeringId);
          const c = DB.offeringCourse(o);
          const stats = DB.offeringStats(o.id);
          return '<div class="va-course-row"><div class="va-course-name"><b>' + esc(c.name) + '</b><span>' + c.code + ' · ' + esc(DB.offeringTeacher(o)) + '</span></div>'
            + '<div>' + meter(stats.pct, stats.pct >= 85) + '<div class="va-load-meta">' + stats.enrolled + ' / ' + o.capacity + ' 人</div></div>'
            + '<div class="va-count">' + c.credit + ' 学分</div>'
            + '<div style="text-align:right"><button class="va-btn sm" ' + (e.score !== null ? 'disabled' : '') + ' data-act="drop" data-id="' + o.id + '">退课</button></div></div>';
        }).join('') + '</div>' : '<div class="va-empty">本学期还没有选课</div>')
      + '</section>'
      + '<section class="va-panel"><header><h2>可选开课</h2><span>' + DB.CUR_TERM + '</span></header>'
        + (available.length ? '<div>' + available.map(function (o) {
          const c = DB.offeringCourse(o);
          const stats = DB.offeringStats(o.id);
          return '<div class="va-course-row"><div class="va-course-name"><b>' + esc(c.name) + '</b><span>' + c.code + ' · ' + esc(DB.offeringTeacher(o)) + '</span></div>'
            + '<div>' + meter(stats.pct, stats.pct >= 85) + '<div class="va-load-meta">' + stats.enrolled + ' / ' + o.capacity + ' 人</div></div>'
            + '<div class="va-count">' + c.credit + ' 学分</div>'
            + '<div style="text-align:right"><button class="va-btn sm ' + (stats.full ? '' : 'pri') + '" ' + (stats.full ? 'disabled' : '') + ' data-act="enroll" data-id="' + o.id + '">' + (stats.full ? '已满' : '选课') + '</button></div></div>';
        }).join('') + '</div>' : '<div class="va-empty">暂无可选开课</div>')
      + '</section>'
      + '<div class="va-table-wrap"><table class="va-table"><thead><tr>'
        + '<th>课程</th><th style="width:150px">学期</th><th style="width:100px">教师</th><th style="width:70px">学分</th><th style="width:100px">成绩</th>'
        + '</tr></thead><tbody>'
        + (history.length ? history.map(function (e) {
          const o = DB.offeringById(e.offeringId);
          const c = DB.offeringCourse(o);
          return '<tr><td class="va-strong">' + esc(c.name) + '</td><td class="num">' + o.term + '</td>'
            + '<td>' + esc(DB.offeringTeacher(o)) + '</td><td class="num">' + c.credit + '</td><td>' + scoreCell(e.score) + '</td></tr>';
        }).join('') : '<tr><td colspan="5"><div class="va-empty">暂无历史选课</div></td></tr>')
        + '</tbody></table></div>';
  };

  A.myGrades = function (state, user) {
    const mine = DB.enrollmentsOfStudent(user.studentId);
    const scored = mine.filter(function (e) { return e.score !== null; });
    const avg = DB.studentAverage(user.studentId);
    return head('我的成绩', '只展示本人成绩 · 待录入表示教师尚未提交')
      + '<div class="va-reads">'
        + '<div class="va-read"><span>已出分平均分</span><b>' + (avg === null ? '—' : avg) + '</b><em>共 ' + scored.length + ' 门已出分</em></div>'
        + '<div class="va-read"><span>最高分</span><b>' + (scored.length ? Math.max.apply(null, scored.map(function (e) { return e.score; })) : '—') + '</b><em class="dim">个人最好</em></div>'
        + '<div class="va-read"><span>待录入</span><b>' + (mine.length - scored.length) + '</b><em>门待教师提交</em></div>'
        + '<div class="va-read"><span>总学分</span><b>' + mine.reduce(function (n, e) { return n + DB.offeringCourse(DB.offeringById(e.offeringId)).credit; }, 0) + '</b><em class="dim">全部选课</em></div>'
      + '</div>'
      + '<div class="va-table-wrap"><table class="va-table"><thead><tr>'
        + '<th>课程</th><th style="width:150px">学期</th><th style="width:100px">教师</th><th style="width:70px">学分</th>'
        + '<th style="width:180px">成绩</th></tr></thead><tbody>'
        + mine.map(function (e) {
          const o = DB.offeringById(e.offeringId);
          const c = DB.offeringCourse(o);
          const band = DB.scoreBand(e.score);
          return '<tr><td class="va-strong">' + esc(c.name) + '</td><td class="num">' + o.term + '</td>'
            + '<td>' + esc(DB.offeringTeacher(o)) + '</td><td class="num">' + c.credit + '</td>'
            + '<td>' + (e.score === null
              ? tag('待录入', 'warn')
              : '<div style="display:flex;align-items:center;gap:10px"><span class="num" style="width:26px;text-align:right">' + e.score + '</span><div class="va-scorebar" style="flex:1"><i class="' + band + '" style="width:' + e.score + '%"></i></div></div>')
            + '</td></tr>';
        }).join('')
        + '</tbody></table></div>';
  };

  A.palette = function (state, user) {
    const query = (state.paletteQ || '').trim().toLowerCase();
    const actions = [];
    DB.NAV[user.role].forEach(function (item) {
      actions.push({ label: '前往 · ' + item.full, icon: item.icon, page: item.key });
    });
    actions.push({ label: '切换到 管理员身份', icon: 'users', role: 'admin' });
    actions.push({ label: '切换到 教师身份', icon: 'book', role: 'teacher' });
    actions.push({ label: '切换到 学生身份', icon: 'chart', role: 'student' });
    actions.push({ label: '退出登录', icon: 'logout', logout: true });
    const list = query ? actions.filter(function (a) { return a.label.toLowerCase().indexOf(query) > -1; }) : actions;
    return '<div class="va-palette">'
      + '<div class="va-palette-backdrop" data-act="palette-close"></div>'
      + '<div class="va-palette-box">'
        + '<div class="va-palette-input">' + icon('search')
        + '<input data-input="palette" value="' + esc(state.paletteQ) + '" placeholder="输入页面、身份或命令" autocomplete="off">'
        + '<kbd>Esc</kbd></div>'
        + '<div class="va-palette-list">'
        + (list.length ? list.map(function (item) {
          const attrs = item.page ? ' data-page="' + item.page + '"'
            : item.role ? ' data-role="' + item.role + '"'
            : ' data-logout="1"';
          return '<button class="palette-item" data-act="palette-run"' + attrs + '>' + icon(item.icon)
            + '<span style="margin-left:0;color:inherit;font-size:13px">' + esc(item.label) + '</span></button>';
        }).join('') : '<p class="palette-empty">没有匹配的命令</p>')
        + '</div></div></div>';
  };
})();
