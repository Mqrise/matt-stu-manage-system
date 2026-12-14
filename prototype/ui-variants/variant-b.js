/* 变体 B · 学籍台账：纸质登记簿 / 竖排档案标签 / 批量台账 + 印章 / 行内编辑 */
(function () {
  const B = window.VARIANTS.B = {
    key: 'B',
    name: '学籍台账',
    style: `
.vb,.vb-login,.vb-app{
  --paper:#f3f4ef;--sheet:#fbfbf7;--ink:#1c2a2e;--ink2:#4b5b60;--muted:#6f7a76;
  --rule:#c7cec6;--rule-soft:#dde1da;--seal:#b33a2b;--stamp:#2f5e4e;--amber:#8a5a17;--off:#7a807b;
  --serif:"Source Han Serif SC","Songti SC","STSong","SimSun",serif;
  --kai:"KaiTi","STKaiti","Kaiti SC",serif;
  --sans:"MiSans","HarmonyOS Sans SC","PingFang SC","Microsoft YaHei",sans-serif;
  --mono:"Bahnschrift","DIN Alternate","Consolas",monospace;
  color:var(--ink);font-family:var(--sans);font-size:14px;line-height:1.6;-webkit-font-smoothing:antialiased
}
.vb *,.vb-login *,.vb-app *{box-sizing:border-box}
.vb button,.vb-login button,.vb-app button{font:inherit;color:inherit;background:none;border:0;cursor:pointer}
.vb input,.vb select,.vb-login input,.vb-app input,.vb-app select{font:inherit;color:inherit}
.vb svg,.vb-login svg{width:18px;height:18px}

/* ---------- 登录：登记簿封面 ---------- */
.vb-login{min-height:100vh;display:grid;place-items:center;padding:32px;background:var(--paper)}
.vb-cover{position:relative;width:min(1020px,100%);min-height:600px;display:grid;grid-template-columns:1.12fr .88fr;background:var(--sheet);border:1px solid var(--rule);box-shadow:0 30px 60px rgba(28,42,46,.13)}
.vb-cover::before{content:"";position:absolute;left:42px;top:16px;bottom:16px;width:1px;background:var(--rule);pointer-events:none}
.vb-cover-side{position:absolute;left:0;top:0;bottom:0;width:43px;display:flex;align-items:center;justify-content:center;pointer-events:none}
.vb-vertical{writing-mode:vertical-rl;font-family:var(--serif);font-size:12px;letter-spacing:.4em;color:var(--ink2)}
.vb-cover-main{padding:56px 48px 44px 76px;display:flex;flex-direction:column}
.vb-kicker{margin:0;font-size:11px;letter-spacing:.26em;color:var(--ink2)}
.vb-cover-main h1{margin:26px 0 0;font-family:var(--serif);font-size:clamp(38px,4.4vw,56px);line-height:1.22;font-weight:600;letter-spacing:.08em}
.vb-cover-sub{margin:20px 0 0;max-width:26em;font-size:13px;color:var(--ink2);line-height:1.9}
.vb-cover-meta{margin-top:auto;border-top:1px solid var(--ink);padding-top:14px;display:grid;grid-template-columns:1fr 1fr;gap:8px 20px;font-size:11.5px;color:var(--ink2)}
.vb-cover-meta b{font-weight:500;color:var(--ink);font-family:var(--mono)}
.vb-cover-foot{display:flex;align-items:flex-end;justify-content:space-between;margin-top:22px}
.vb-stamp{display:inline-grid;place-items:center;width:58px;height:58px;border:2px solid var(--seal);border-radius:50%;color:var(--seal);font-family:var(--serif);font-size:13px;line-height:1.15;letter-spacing:.06em;transform:rotate(-9deg);opacity:.86;text-align:center;flex:none}
.vb-stamp.press{animation:stamp-press .55s ease-out}
@keyframes stamp-press{0%{transform:rotate(-9deg) scale(1.45);opacity:0}55%{transform:rotate(-9deg) scale(.94);opacity:1}100%{transform:rotate(-9deg) scale(1);opacity:.86}}
.vb-cover-note{font-family:var(--kai);font-size:13px;color:var(--ink2)}
.vb-cover-pane{border-left:1px solid var(--rule);background:#f7f8f2;padding:64px 46px 44px;display:flex;flex-direction:column;justify-content:center}
.vb-cover-pane h2{margin:0 0 4px;font-family:var(--serif);font-size:24px;font-weight:600;letter-spacing:.08em}
.vb-cover-pane .vb-pane-note{margin:0 0 26px;font-size:11.5px;color:var(--ink2)}
.vb-field{display:block;margin-bottom:22px}
.vb-field span{display:block;font-size:11px;color:var(--ink2);letter-spacing:.16em;margin-bottom:5px}
.vb-field input{width:100%;border:0;border-bottom:1px solid var(--ink);background:transparent;padding:6px 0;font-size:16px;color:var(--ink);outline:none;border-radius:0}
.vb-field input:focus{border-bottom:2px solid var(--seal);padding-bottom:5px}
.vb-btn{display:inline-flex;align-items:center;justify-content:center;gap:6px;padding:8px 15px;border:1px solid var(--ink);border-radius:0;font-size:12.5px;letter-spacing:.06em;white-space:nowrap;background:transparent}
.vb-btn:hover{background:var(--ink);color:var(--sheet)}
.vb-btn.primary{background:var(--ink);color:var(--sheet)}
.vb-btn.primary:hover{background:#0d171a}
.vb-btn.seal{background:var(--seal);border-color:var(--seal);color:#fdf8f3}
.vb-btn.seal:hover{background:#9a3023}
.vb-btn.sm{padding:4px 9px;font-size:11.5px}
.vb-btn[disabled]{opacity:.38;cursor:not-allowed}
.vb-cover-pane .vb-btn{width:100%;height:44px;margin-top:4px;font-size:13.5px;letter-spacing:.18em}
.vb-hint{margin:12px 0 0;font-size:11px;color:var(--ink2)}
.vb-quick{margin-top:24px;border-top:1px solid var(--rule);padding-top:6px}
.vb-quick>span{display:block;font-size:10.5px;letter-spacing:.18em;color:var(--ink2);padding:10px 0 2px}
.vb-quick button{display:flex;justify-content:space-between;align-items:center;width:100%;padding:9px 0;border-bottom:1px solid var(--rule-soft);font-size:12.5px;text-align:left;color:var(--ink)}
.vb-quick button:hover{color:var(--seal)}
.vb-quick em{font-style:normal;font-family:var(--mono);font-size:11px;color:var(--ink2)}

/* ---------- 外壳 ---------- */
.vb-app{min-height:100vh;background:var(--paper)}
.vb-masthead{display:flex;align-items:baseline;gap:28px;padding:15px 30px 13px;border-bottom:2px solid var(--ink);background:var(--sheet);flex-wrap:wrap}
.vb-brand{display:flex;align-items:baseline;gap:12px}
.vb-brand b{font-family:var(--serif);font-size:24px;font-weight:600;letter-spacing:.12em}
.vb-brand span{font-size:10.5px;letter-spacing:.24em;color:var(--ink2)}
.vb-mast-meta{display:flex;gap:20px;font-size:11.5px;color:var(--ink2)}
.vb-mast-meta b{font-weight:500;color:var(--ink)}
.vb-mast-user{margin-left:auto;display:flex;align-items:center;gap:14px;font-size:12px;color:var(--ink2)}
.vb-mast-user select{border:0;border-bottom:1px solid var(--rule);background:transparent;padding:3px 16px 3px 0;font-size:11.5px;color:var(--ink2);outline:none;border-radius:0}
.vb-mast-user button{font-size:11.5px;letter-spacing:.06em;border-bottom:1px solid transparent}
.vb-mast-user button:hover{border-bottom-color:var(--ink)}
.vb-shell{display:grid;grid-template-columns:86px minmax(0,1fr);min-height:calc(100vh - 58px)}
.vb-tabs{border-right:1px solid var(--rule);background:var(--paper);padding-top:20px;display:flex;flex-direction:column;gap:2px;position:sticky;top:0;align-self:start;height:calc(100vh - 58px)}
.vb-tab{display:flex;align-items:center;justify-content:center;padding:19px 0;writing-mode:vertical-rl;letter-spacing:.24em;font-size:12.5px;color:var(--ink2);border-left:3px solid transparent}
.vb-tab:hover{color:var(--ink);background:#eceee7}
.vb-tab.on{color:var(--ink);border-left-color:var(--seal);background:var(--sheet);font-weight:600}
.vb-work{padding:28px clamp(20px,3.4vw,46px) 120px;max-width:1280px;width:100%}
.vb-page-head{display:flex;align-items:flex-end;justify-content:space-between;gap:24px;margin-bottom:20px;flex-wrap:wrap}
.vb-page-head h1{margin:0;font-family:var(--serif);font-size:clamp(30px,3.6vw,42px);font-weight:600;letter-spacing:.06em;line-height:1.15}
.vb-page-head p{margin:8px 0 0;font-size:12px;color:var(--ink2)}
.vb-actions{display:flex;gap:10px;align-items:center;flex-wrap:wrap}

/* ---------- 总账 ---------- */
.vb-hero{display:grid;grid-template-columns:minmax(0,1.55fr) minmax(280px,.8fr);border-top:1px solid var(--ink);border-bottom:1px solid var(--ink);margin-bottom:28px}
.vb-total{padding:22px 30px 22px 0;border-right:1px solid var(--rule)}
.vb-total>span{font-size:11px;letter-spacing:.22em;color:var(--ink2)}
.vb-total strong{display:block;font-family:var(--mono);font-size:88px;line-height:1;font-weight:600;letter-spacing:-.02em;margin:6px 0 2px}
.vb-total em{font-style:normal;font-size:12px;color:var(--ink2)}
.vb-class-lines{display:grid;grid-template-columns:repeat(5,1fr);margin-top:20px;border-top:1px solid var(--rule)}
.vb-class-line{padding:9px 10px 2px 0;border-right:1px solid var(--rule-soft);font-size:10.5px;color:var(--ink2);line-height:1.5}
.vb-class-line:last-child{border-right:0}
.vb-class-line b{display:block;font-family:var(--mono);font-size:16px;color:var(--ink);font-weight:500}
.vb-notes{padding:22px 0 22px 28px}
.vb-notes h3{margin:0 0 12px;font-family:var(--serif);font-size:16px;font-weight:600;letter-spacing:.1em}
.vb-notes p{margin:0 0 10px;padding-left:12px;border-left:2px solid var(--seal);font-family:var(--kai);font-size:14px;line-height:1.85;color:#4a4a44}
.vb-notes p b{font-family:var(--mono);font-style:normal;color:var(--seal)}

/* ---------- 表格 / 台账 ---------- */
.vb-sheet{margin-bottom:30px}
.vb-sheet h2{margin:0 0 10px;font-family:var(--serif);font-size:18px;font-weight:600;letter-spacing:.12em;display:flex;align-items:baseline;gap:12px}
.vb-sheet h2 span{font-family:var(--sans);font-size:10.5px;letter-spacing:.06em;color:var(--ink2);font-weight:400}
.vb-table-wrap{overflow-x:auto;border-bottom:1px solid var(--ink)}
.vb-table{width:100%;border-collapse:collapse;font-size:12.5px;min-width:680px}
.vb-table th{font-family:var(--serif);font-weight:600;font-size:12px;letter-spacing:.1em;text-align:left;padding:8px 12px;border-top:1px solid var(--ink);border-bottom:1px solid var(--ink);white-space:nowrap;background:transparent}
.vb-table td{padding:10px 12px;border-bottom:1px solid var(--rule-soft);vertical-align:middle}
.vb-table tbody tr:last-child td{border-bottom:0}
.vb-table tbody tr:hover td{background:#eef0e9}
.vb-table tr.clk{cursor:pointer}
.vb-table .num{font-family:var(--mono);font-size:11.5px;color:var(--ink2)}
.vb-table .strong{font-weight:500}
.vb-check{display:inline-flex;align-items:center;gap:7px;font-size:11.5px;color:var(--ink2);cursor:pointer}
.vb-check input{accent-color:var(--seal);width:13px;height:13px;margin:0}
.vb-mark{display:inline-block;padding:0 6px;border:1px solid currentColor;font-size:10.5px;letter-spacing:.12em;line-height:1.7;white-space:nowrap}
.vb-mark.ok{color:var(--stamp)}
.vb-mark.warn{color:var(--amber)}
.vb-mark.off{color:var(--off)}
.vb-mark.info{color:#3f5f7a}
.vb-mark.seal{color:var(--seal)}
.vb-inline-select{border:0;border-bottom:1px dashed var(--rule);background:transparent;font-size:11.5px;padding:2px 12px 2px 0;outline:none;border-radius:0;cursor:pointer}
.vb-inline-select:focus{border-bottom-color:var(--seal)}
.vb-filter{display:flex;align-items:center;gap:18px;padding-bottom:12px;border-bottom:1px solid var(--rule);margin-bottom:14px;flex-wrap:wrap;font-size:12px;color:var(--ink2)}
.vb-filter input[type="text"]{border:0;border-bottom:1px solid var(--ink);background:transparent;padding:4px 0;font-size:13px;outline:none;width:190px;border-radius:0}
.vb-filter input[type="text"]:focus{border-bottom-color:var(--seal)}
.vb-filter select{border:0;border-bottom:1px solid var(--rule);background:transparent;padding:3px 18px 3px 0;font-size:12px;outline:none;border-radius:0}
.vb-filter .spacer{flex:1}
.vb-summary-line{display:flex;gap:26px;flex-wrap:wrap;padding:9px 0;border-top:1px solid var(--ink);border-bottom:1px solid var(--rule);margin-bottom:14px;font-size:11.5px;color:var(--ink2)}
.vb-summary-line b{font-family:var(--mono);font-size:13px;color:var(--ink);font-weight:500;margin-left:4px}
.vb-note{margin:14px 0 0;font-family:var(--kai);font-size:13px;color:var(--ink2);padding-left:12px;border-left:2px solid var(--rule)}
.vb-bar{height:3px;background:var(--rule-soft);margin-top:6px}
.vb-bar i{display:block;height:100%;background:var(--ink)}
.vb-bar i.warn{background:var(--seal)}
.vb-empty{padding:30px 0;text-align:center;color:var(--ink2);font-family:var(--kai);font-size:13px}

/* ---------- 批量操作条 ---------- */
.vb-dock{position:fixed;left:50%;bottom:78px;transform:translateX(-50%);z-index:60;display:flex;align-items:center;gap:18px;padding:9px 16px;background:var(--sheet);border:1.5px solid var(--ink);box-shadow:0 14px 34px rgba(28,42,46,.2);font-size:12px;white-space:nowrap;max-width:calc(100vw - 24px);overflow-x:auto}
.vb-dock b{font-family:var(--mono);font-size:15px}
.vb-dock button{font-size:11.5px;letter-spacing:.06em;border-bottom:1px solid transparent;padding:2px 0}
.vb-dock button:hover{border-bottom-color:var(--seal);color:var(--seal)}

/* ---------- 档案 drawer ---------- */
.vb-scrim{position:fixed;inset:0;background:rgba(28,42,46,.26);z-index:70}
.vb-drawer{position:fixed;top:0;right:0;bottom:0;width:min(470px,94vw);z-index:71;background:var(--sheet);border-left:2px solid var(--ink);display:flex;flex-direction:column;box-shadow:-24px 0 60px rgba(28,42,46,.18)}
.vb-drawer-head{padding:18px 24px;border-bottom:1px solid var(--rule);display:flex;justify-content:space-between;align-items:flex-start;gap:12px}
.vb-drawer-head h2{margin:0;font-family:var(--serif);font-size:27px;font-weight:600;letter-spacing:.08em}
.vb-drawer-head p{margin:5px 0 0;font-size:11px;color:var(--ink2)}
.vb-drawer-body{padding:20px 24px 90px;overflow:auto;display:flex;flex-direction:column;gap:20px}
.vb-kv{display:grid;grid-template-columns:76px 1fr;gap:8px 14px;margin:0;font-size:12.5px}
.vb-kv dt{color:var(--ink2);letter-spacing:.1em}
.vb-kv dd{margin:0}
.vb-drawer-title{display:flex;align-items:baseline;justify-content:space-between;border-bottom:1px solid var(--rule);padding-bottom:6px;font-family:var(--serif);font-size:14px;letter-spacing:.1em}
.vb-score-table{width:100%;border-collapse:collapse;font-size:12px}
.vb-score-table th{font-family:var(--serif);font-weight:600;font-size:11.5px;text-align:left;padding:6px 0;border-bottom:1px solid var(--rule)}
.vb-score-table td{padding:6px 0;border-bottom:1px solid var(--rule-soft)}
.vb-score-table td:last-child,.vb-score-table th:last-child{text-align:right}

/* ---------- 选课单 / 报告单 ---------- */
.vb-sheet-box{border:1px solid var(--rule);background:var(--sheet);padding:20px 22px;margin-bottom:22px}
.vb-sheet-box>header{display:flex;align-items:baseline;justify-content:space-between;gap:12px;border-bottom:1px solid var(--ink);padding-bottom:8px;margin-bottom:6px;flex-wrap:wrap}
.vb-sheet-box h2{margin:0;font-family:var(--serif);font-size:17px;font-weight:600;letter-spacing:.12em}
.vb-sheet-box header span{font-size:11px;color:var(--ink2)}
.vb-pick{display:grid;grid-template-columns:30px minmax(0,1.4fr) minmax(110px,1fr) 84px;gap:12px;align-items:center;padding:11px 0;border-top:1px solid var(--rule-soft)}
.vb-pick:first-of-type{border-top:0}
.vb-pick-main b{display:block;font-weight:500;font-size:13px}
.vb-pick-main span{font-size:11px;color:var(--ink2)}
.vb-pick .vb-meta{font-family:var(--mono);font-size:11px;color:var(--ink2)}
.vb-sheet-foot{display:flex;align-items:center;justify-content:space-between;gap:16px;border-top:1px solid var(--ink);margin-top:10px;padding-top:14px;flex-wrap:wrap}
.vb-sheet-foot p{margin:0;font-family:var(--kai);font-size:12.5px;color:var(--ink2)}
.vb-report{border:1px solid var(--rule);background:var(--sheet);padding:28px 30px 24px}
.vb-report-meta{display:flex;gap:28px;flex-wrap:wrap;border-bottom:1px solid var(--ink);padding-bottom:10px;margin-bottom:6px;font-size:12px;color:var(--ink2)}
.vb-report-meta b{color:var(--ink);font-weight:500}
.vb-report-foot{display:flex;align-items:flex-end;justify-content:space-between;gap:20px;margin-top:16px;padding-top:14px;border-top:1px solid var(--rule);flex-wrap:wrap}
.vb-report-avg span{font-size:11px;letter-spacing:.16em;color:var(--ink2)}
.vb-report-avg b{display:block;font-family:var(--mono);font-size:44px;line-height:1.1;font-weight:600}
.vb-report-foot p{margin:0;font-family:var(--kai);font-size:13px;color:var(--ink2);max-width:26em}

@media (max-width:960px){
  .vb-cover{grid-template-columns:1fr;min-height:auto}
  .vb-cover-side{display:none}
  .vb-cover::before{display:none}
  .vb-cover-main{padding:40px 32px 28px}
  .vb-cover-pane{border-left:0;border-top:1px solid var(--rule);padding:30px 32px 36px}
  .vb-hero{grid-template-columns:1fr}
  .vb-total{border-right:0;padding-right:0}
  .vb-notes{padding-left:0;border-top:1px solid var(--rule)}
  .vb-shell{grid-template-columns:1fr}
  .vb-tabs{flex-direction:row;height:auto;position:static;border-right:0;border-bottom:1px solid var(--rule);padding:0 12px;overflow-x:auto}
  .vb-tab{writing-mode:horizontal-tb;border-left:0;border-bottom:2px solid transparent;padding:11px 16px;letter-spacing:.12em}
  .vb-tab.on{border-left:0;border-bottom-color:var(--seal);background:transparent}
  .vb-work{padding:22px 18px 120px}
  .vb-masthead{padding:12px 18px;gap:14px}
  .vb-mast-user{margin-left:0;width:100%;justify-content:space-between}
}
@media (max-width:680px){
  .vb-login{padding:0}
  .vb-cover{border-left:0;border-right:0;box-shadow:none}
  .vb-class-lines{grid-template-columns:repeat(3,1fr)}
  .vb-class-line:nth-child(3){border-right:0}
  .vb-total strong{font-size:68px}
  .vb-pick{grid-template-columns:26px minmax(0,1fr) 70px}
  .vb-pick .vb-meta{display:none}
  .vb-dock{gap:12px;padding:8px 12px}
  .vb-dock .hide-sm{display:none}
}
`
  };

  function esc(value) {
    return String(value == null ? '' : value).replace(/[&<>"]/g, function (c) {
      return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c];
    });
  }
  function mark(text, tone) {
    return '<span class="vb-mark ' + (tone || '') + '">' + esc(text) + '</span>';
  }
  function statusMark(status) {
    return mark(status, DB.statusTone(status));
  }
  function bar(pct, warn) {
    return '<div class="vb-bar"><i class="' + (warn ? 'warn' : '') + '" style="width:' + Math.min(100, pct) + '%"></i></div>';
  }
  function head(title, meta, actions) {
    return '<div class="vb-page-head"><div><h1>' + title + '</h1><p>' + meta + '</p></div>'
      + '<div class="vb-actions">' + (actions || '') + '</div></div>';
  }
  function stamp(text, press) {
    return '<span class="vb-stamp ' + (press ? 'press' : '') + '">' + esc(text || '在册') + '</span>';
  }
  function currentOfferings() {
    return DB.OFFERINGS.filter(function (o) { return o.term === DB.CUR_TERM; });
  }
  function myOfferings(user) {
    return DB.OFFERINGS.filter(function (o) { return o.teacherId === user.teacherId; });
  }
  function pager(total, page, pages) {
    let buttons = '';
    for (let i = 1; i <= pages; i += 1) {
      buttons += '<button class="vb-btn sm ' + (i === page ? 'primary' : '') + '" data-act="page" data-page="' + i + '">' + i + '</button>';
    }
    return '<div class="vb-summary-line"><span>共 ' + total + ' 条 · 第 ' + page + ' / ' + pages + ' 页</span><span class="spacer" style="flex:1"></span>' + buttons + '</div>';
  }

  B.login = function () {
    return `
    <div class="vb-login">
      <div class="vb-cover">
        <div class="vb-cover-side"><span class="vb-vertical">二〇二六 · 学籍台账</span></div>
        <section class="vb-cover-main">
          <p class="vb-kicker">教务处 · 内部登记</p>
          <h1>学生学籍<br>登记簿</h1>
          <p class="vb-cover-sub">学生、班级、课程、成绩与账号，按册登记，逐条可查。改动留痕，批量操作需二次确认。</p>
          <div class="vb-cover-meta">
            <span>学期 <b>${DB.CUR_TERM}</b></span>
            <span>册号 <b>2026-A</b></span>
            <span>在册 <b>16</b> 人</span>
            <span>在开 <b>4</b> 门</span>
          </div>
          <div class="vb-cover-foot">
            ${stamp('在册')}
            <span class="vb-cover-note">本册数据仅用于原型演示<br>刷新即还原</span>
          </div>
        </section>
        <section class="vb-cover-pane">
          <h2>登录登记</h2>
          <p class="vb-pane-note">按账号自动进入对应角色的册页。</p>
          <form data-act="login-form">
            <label class="vb-field"><span>用户名</span><input data-input="username" value="admin" autocomplete="off"></label>
            <label class="vb-field"><span>密码</span><input data-input="password" type="password" value="123456" autocomplete="current-password"></label>
            <button class="vb-btn primary" type="submit">验明身份</button>
          </form>
          <p class="vb-hint">演示密码固定 123456</p>
          <div class="vb-quick">
            <span>或直接从登记行进入</span>
            <button data-act="login" data-role="admin"><span>管理员 · 系统管理员</span><em>admin</em></button>
            <button data-act="login" data-role="teacher"><span>教师 · 王建国</span><em>teacher01</em></button>
            <button data-act="login" data-role="student"><span>学生 · 张伟</span><em>student01</em></button>
          </div>
        </section>
      </div>
    </div>`;
  };

  B.shell = function (state, user) {
    const nav = DB.NAV[user.role];
    const roleKey = user.role === 'ADMIN' ? 'admin' : user.role === 'TEACHER' ? 'teacher' : 'student';
    return `
    <div class="vb-app">
      <header class="vb-masthead">
        <div class="vb-brand"><b>学籍台账</b><span>教务处</span></div>
        <div class="vb-mast-meta"><span>学期 <b>${DB.CUR_TERM}</b></span><span>第 <b>16</b> 周</span><span>${DB.TODAY}</span></div>
        <div class="vb-mast-user">
          <span>${DB.ROLE_LABEL[user.role]} · ${esc(user.name)}</span>
          <select data-act="role-select" aria-label="切换演示身份">
            <option value="admin" ${roleKey === 'admin' ? 'selected' : ''}>管理员</option>
            <option value="teacher" ${roleKey === 'teacher' ? 'selected' : ''}>教师</option>
            <option value="student" ${roleKey === 'student' ? 'selected' : ''}>学生</option>
          </select>
          <button data-act="logout">退出</button>
        </div>
      </header>
      <div class="vb-shell">
        <nav class="vb-tabs" aria-label="册页导航">
          ${nav.map(function (item) {
            const on = state.page === item.key || (item.key === 'offerings' && state.page === 'roster');
            return '<button class="vb-tab ' + (on ? 'on' : '') + '" data-act="nav" data-page="' + item.key + '">' + esc(item.label) + '</button>';
          }).join('')}
        </nav>
        <main class="vb-work">${B.body(state, user)}</main>
      </div>
      ${state.selected.size ? B.dock(state) : ''}
      ${state.detailId ? B.drawer(state) : ''}
    </div>`;
  };

  B.body = function (state, user) {
    switch (state.page) {
      case 'home': return B.home(state, user);
      case 'students': return B.students(state, user);
      case 'classes': return B.classes(state, user);
      case 'courses': return B.courses(state, user);
      case 'grades': return B.grades(state, user);
      case 'users': return B.users(state, user);
      case 'offerings': return B.offerings(state, user);
      case 'roster': return B.roster(state, user);
      case 'myCourses': return B.myCourses(state, user);
      case 'myGrades': return B.myGrades(state, user);
      default: return '<div class="vb-empty">页面不存在</div>';
    }
  };

  B.home = function () {
    const students = DB.STUDENTS;
    const active = students.filter(function (s) { return s.status === '在读'; }).length;
    const offers = currentOfferings();
    const classLines = DB.CLASSES.map(function (c) {
      const members = DB.studentsOfClass(c.id);
      return '<div class="vb-class-line">' + esc(c.name) + '<b>' + members.length + '</b></div>';
    }).join('');
    return head('教务总账', DB.TODAY + ' · 第 16 教学周', '<button class="vb-btn" data-act="toast" data-msg="原型不执行导出">导出总账</button>')
      + '<div class="vb-hero">'
        + '<section class="vb-total"><span>在册学生</span><strong>' + students.length + '</strong>'
          + '<em>其中在读 ' + active + ' 人 · 休学 ' + students.filter(function (s) { return s.status === '休学'; }).length + ' 人 · 退学 ' + students.filter(function (s) { return s.status === '退学'; }).length + ' 人</em>'
          + '<div class="vb-class-lines">' + classLines + '</div>'
        + '</section>'
        + '<aside class="vb-notes"><h3>本周批注</h3>'
          + '<p>本学期开课 <b>' + offers.length + '</b> 门，待录入成绩 <b>' + offers.reduce(function (n, o) { return n + DB.offeringStats(o.id).pending; }, 0) + '</b> 条。</p>'
          + '<p>「大学英语」容量已用 <b>87%</b>，补选前需先核增容量。</p>'
          + '<p>学生账号 <b>student06</b> 已停用，待班主任确认是否恢复。</p>'
        + '</aside>'
      + '</div>'
      + '<section class="vb-sheet"><h2>本学期开课 <span>按课程编号登记</span></h2>'
        + '<div class="vb-table-wrap"><table class="vb-table"><thead><tr>'
          + '<th>课程</th><th>学期</th><th>授课教师</th><th style="width:200px">已选 / 容量</th><th style="width:84px">状态</th>'
        + '</tr></thead><tbody>'
        + offers.map(function (o) {
          const c = DB.offeringCourse(o);
          const stats = DB.offeringStats(o.id);
          return '<tr><td class="strong">' + esc(c.name) + ' <span class="num">' + c.code + '</span></td>'
            + '<td class="num">' + o.term + '</td><td>' + esc(DB.offeringTeacher(o)) + '</td>'
            + '<td>' + bar(stats.pct, stats.pct >= 85) + '<span class="num">' + stats.enrolled + ' / ' + o.capacity + ' 人 · ' + stats.pct + '%</span></td>'
            + '<td>' + (stats.full ? mark('已满', 'seal') : mark('可选', 'ok')) + '</td></tr>';
        }).join('')
        + '</tbody></table></div></section>'
      + '<section class="vb-sheet"><h2>最近入学登记 <span>按入学时间倒序，取前 5 条</span></h2>'
        + '<div class="vb-table-wrap"><table class="vb-table"><thead><tr>'
          + '<th>学号</th><th>姓名</th><th>班级</th><th>状态</th><th>入学时间</th>'
        + '</tr></thead><tbody>'
        + students.slice(-5).reverse().map(function (s) {
          return '<tr class="clk" data-act="open-student" data-id="' + s.id + '"><td class="num">' + s.no + '</td>'
            + '<td class="strong">' + esc(s.name) + '</td><td>' + esc(DB.classById(s.classId).name) + '</td>'
            + '<td>' + statusMark(s.status) + '</td><td class="num">' + s.enrolled + '</td></tr>';
        }).join('')
        + '</tbody></table></div></section>';
  };

  B.students = function (state) {
    const list = DB.filterStudents(state.q, state.classFilter, state.statusFilter);
    const size = 10;
    const pages = Math.max(1, Math.ceil(list.length / size));
    const page = Math.min(state.pageNo, pages);
    const rows = list.slice((page - 1) * size, page * size);
    const ids = rows.map(function (s) { return s.id; }).join(',');
    const allChecked = rows.length > 0 && rows.every(function (s) { return state.selected.has(s.id); });
    return head('学生档案', '在册 ' + DB.STUDENTS.length + ' 人 · 勾选行可批量处理，点击行查看档案',
      '<button class="vb-btn" data-act="reset-filters">清空筛选</button>'
      + '<button class="vb-btn primary" data-act="toast" data-msg="原型不创建数据">登记新生</button>')
      + '<div class="vb-filter">'
        + '<input type="text" data-input="q" value="' + esc(state.q) + '" placeholder="搜索姓名或学号">'
        + '<select data-act="class-select">'
        + '<option value="all">全部班级</option>'
        + DB.CLASSES.map(function (c) {
          return '<option value="' + c.id + '" ' + (state.classFilter === c.id ? 'selected' : '') + '>' + esc(c.name) + '</option>';
        }).join('') + '</select>'
        + '<select data-act="status-select">'
        + ['all', '在读', '休学', '退学'].map(function (s) {
          return '<option value="' + s + '" ' + (state.statusFilter === s ? 'selected' : '') + '>' + (s === 'all' ? '全部状态' : s) + '</option>';
        }).join('') + '</select>'
        + '<span class="spacer"></span><span>共 ' + list.length + ' 条</span>'
      + '</div>'
      + '<div class="vb-table-wrap"><table class="vb-table"><thead><tr>'
        + '<th style="width:36px"><label class="vb-check"><input type="checkbox" data-act="toggle-all" data-ids="' + ids + '" ' + (allChecked ? 'checked' : '') + ' aria-label="全选当前页"></label></th>'
        + '<th style="width:100px">学号</th><th>姓名</th><th style="width:110px">班级</th>'
        + '<th style="width:88px">状态</th><th style="width:126px">联系电话</th><th style="width:110px">入学时间</th><th style="width:64px">档案</th>'
      + '</tr></thead><tbody>'
      + (rows.length ? rows.map(function (s) {
        return '<tr class="clk" data-act="open-student" data-id="' + s.id + '">'
          + '<td><label class="vb-check"><input type="checkbox" data-act="toggle-select" data-id="' + s.id + '" ' + (state.selected.has(s.id) ? 'checked' : '') + ' aria-label="选择 ' + esc(s.name) + '"></label></td>'
          + '<td class="num">' + s.no + '</td><td class="strong">' + esc(s.name) + '</td>'
          + '<td>' + esc(DB.classById(s.classId).name) + '</td>'
          + '<td><select class="vb-inline-select" data-act="status-change" data-id="' + s.id + '">'
            + ['在读', '休学', '退学'].map(function (st) {
              return '<option value="' + st + '" ' + (s.status === st ? 'selected' : '') + '>' + st + '</option>';
            }).join('') + '</select></td>'
          + '<td class="num">' + s.phone + '</td><td class="num">' + s.enrolled + '</td>'
          + '<td><button class="vb-btn sm" data-act="open-student" data-id="' + s.id + '">查看</button></td></tr>';
      }).join('') : '<tr><td colspan="8"><div class="vb-empty">没有符合条件的登记行</div></td></tr>')
      + '</tbody></table></div>'
      + pager(list.length, page, pages);
  };

  B.dock = function (state) {
    return '<div class="vb-dock"><span>已选 <b>' + state.selected.size + '</b> 人</span>'
      + '<button data-act="batch" data-msg="原型：将把选中学生批量转班">批量转班</button>'
      + '<button data-act="batch" data-msg="原型：将批量停用选中账号">停用账号</button>'
      + '<button data-act="batch" data-msg="原型：将导出选中名册">导出名册</button>'
      + '<button class="hide-sm" data-act="clear-selection">取消选择</button></div>';
  };

  B.drawer = function (state) {
    const s = DB.studentById(state.detailId);
    if (!s) return '';
    const rows = DB.enrollmentsOfStudent(s.id);
    const avg = DB.studentAverage(s.id);
    return '<div class="vb-scrim" data-act="close-student"></div>'
      + '<aside class="vb-drawer" role="dialog" aria-label="学生档案">'
        + '<div class="vb-drawer-head"><div><h2>' + esc(s.name) + '</h2>'
        + '<p>' + s.no + ' · ' + esc(DB.classById(s.classId).name) + ' · ' + s.status + '</p></div>'
        + '<button class="vb-btn sm" data-act="close-student">关闭 ×</button></div>'
        + '<div class="vb-drawer-body">'
          + '<div style="display:flex;justify-content:space-between;align-items:flex-start;gap:16px">'
            + '<dl class="vb-kv"><dt>姓名</dt><dd>' + esc(s.name) + '</dd><dt>性别</dt><dd>' + s.gender + '</dd>'
              + '<dt>班级</dt><dd>' + esc(DB.classById(s.classId).name) + '</dd><dt>状态</dt><dd>' + statusMark(s.status) + '</dd>'
              + '<dt>电话</dt><dd class="num">' + s.phone + '</dd><dt>入学</dt><dd class="num">' + s.enrolled + '</dd></dl>'
            + stamp(avg === null ? '待录' : '均分 ' + avg)
          + '</div>'
          + '<div><div class="vb-drawer-title"><span>选课与成绩</span><span>' + rows.length + ' 门</span></div>'
            + '<table class="vb-score-table"><thead><tr><th>课程</th><th>学期</th><th>学分</th><th>成绩</th></tr></thead><tbody>'
            + (rows.length ? rows.map(function (e) {
              const o = DB.offeringById(e.offeringId);
              const c = DB.offeringCourse(o);
              return '<tr><td>' + esc(c.name) + '</td><td class="num">' + o.term.slice(0, 9) + '</td>'
                + '<td class="num">' + c.credit + '</td><td>' + (e.score === null ? mark('待录入', 'warn') : '<span class="num">' + e.score + '</span>') + '</td></tr>';
            }).join('') : '<tr><td colspan="4" class="vb-empty">暂无选课</td></tr>')
            + '</tbody></table></div>'
          + '<div style="display:flex;gap:8px"><button class="vb-btn primary" style="flex:1" data-act="toast" data-msg="原型不执行修改">编辑档案</button>'
            + '<button class="vb-btn" style="flex:1" data-act="toast" data-msg="原型不执行转班">转班</button></div>'
        + '</div></aside>';
  };

  B.classes = function () {
    return head('班级管理', '共 ' + DB.CLASSES.length + ' 个班级 · 同一时刻学生只归属一个班级',
      '<button class="vb-btn primary" data-act="toast" data-msg="原型不创建数据">新增班级</button>')
      + '<div class="vb-table-wrap"><table class="vb-table"><thead><tr>'
        + '<th>班级名称</th><th style="width:80px">年级</th><th style="width:120px">班主任</th>'
        + '<th style="width:90px">学生数</th><th style="width:220px">在读占比</th><th style="width:90px">操作</th>'
      + '</tr></thead><tbody>'
      + DB.CLASSES.map(function (c) {
        const members = DB.studentsOfClass(c.id);
        const active = members.filter(function (s) { return s.status === '在读'; }).length;
        const pct = members.length ? Math.round((active / members.length) * 100) : 0;
        return '<tr><td class="strong">' + esc(c.name) + '</td><td>' + c.grade + '</td><td>' + esc(c.headTeacher) + '</td>'
          + '<td class="num">' + members.length + '</td>'
          + '<td>' + bar(pct, pct < 80) + '<span class="num">' + active + ' 人在读 · ' + pct + '%</span></td>'
          + '<td><button class="vb-btn sm" data-act="view-class" data-id="' + c.id + '">名册</button></td></tr>';
      }).join('')
      + '</tbody></table></div>'
      + '<p class="vb-note">名册按班级归属生成，转班需在档案中登记生效时间。</p>';
  };

  B.courses = function () {
    return head('课程与开课', '课程是跨学期模板 · 开课绑定学期、教师与容量',
      '<button class="vb-btn primary" data-act="toast" data-msg="原型不创建数据">新增课程</button>')
      + '<section class="vb-sheet"><h2>课程目录 <span>' + DB.COURSES.length + ' 门</span></h2>'
        + '<div class="vb-table-wrap"><table class="vb-table"><thead><tr>'
          + '<th style="width:120px">课程编号</th><th>课程名称</th><th style="width:80px">学分</th><th style="width:100px">开课次数</th><th style="width:100px">在开</th>'
        + '</tr></thead><tbody>'
        + DB.COURSES.map(function (c) {
          const all = DB.OFFERINGS.filter(function (o) { return o.courseId === c.id; });
          const active = all.filter(function (o) { return o.term === DB.CUR_TERM; }).length;
          return '<tr><td class="num">' + c.code + '</td><td class="strong">' + esc(c.name) + '</td>'
            + '<td class="num">' + c.credit + '</td><td class="num">' + all.length + '</td>'
            + '<td>' + (active ? mark('本学期在开', 'ok') : mark('仅历史', 'off')) + '</td></tr>';
        }).join('')
        + '</tbody></table></div></section>'
      + '<section class="vb-sheet"><h2>开课登记 <span>' + DB.OFFERINGS.length + ' 次</span></h2>'
        + '<div class="vb-table-wrap"><table class="vb-table"><thead><tr>'
          + '<th>课程</th><th style="width:150px">学期</th><th style="width:110px">授课教师</th>'
          + '<th style="width:210px">已选 / 容量</th><th style="width:84px">状态</th>'
        + '</tr></thead><tbody>'
        + DB.OFFERINGS.map(function (o) {
          const c = DB.offeringCourse(o);
          const stats = DB.offeringStats(o.id);
          return '<tr><td class="strong">' + esc(c.name) + ' <span class="num">' + c.code + '</span></td>'
            + '<td class="num">' + o.term + '</td><td>' + esc(DB.offeringTeacher(o)) + '</td>'
            + '<td>' + bar(stats.pct, stats.pct >= 85) + '<span class="num">' + stats.enrolled + ' / ' + o.capacity + ' 人</span></td>'
            + '<td>' + (stats.full ? mark('已满', 'seal') : mark('可选', 'ok')) + '</td></tr>';
        }).join('')
        + '</tbody></table></div></section>';
  };

  B.grades = function (state) {
    const offering = DB.offeringById(state.offeringId) || DB.OFFERINGS[0];
    const rows = DB.enrollmentsOfOffering(offering.id);
    const stats = DB.offeringStats(offering.id);
    return head('成绩管理', '按开课查看全部成绩 · 修改由授课教师完成',
      '<button class="vb-btn" data-act="toast" data-msg="原型不执行导出">导出成绩</button>')
      + '<div class="vb-filter"><span>开课</span>'
        + '<select data-act="offering-select" style="min-width:300px">'
        + DB.OFFERINGS.map(function (o) {
          return '<option value="' + o.id + '" ' + (o.id === offering.id ? 'selected' : '') + '>' + esc(DB.offeringCourse(o).name) + ' · ' + o.term + ' · ' + esc(DB.offeringTeacher(o)) + '</option>';
        }).join('') + '</select>'
        + '<span class="spacer"></span><span>共 ' + rows.length + ' 人选课</span></div>'
      + '<div class="vb-summary-line"><span>平均分<b>' + (stats.avg === null ? '—' : stats.avg) + '</b></span>'
        + '<span>已出分<b>' + stats.scored + '</b></span><span>待录入<b>' + stats.pending + '</b></span></div>'
      + '<div class="vb-table-wrap"><table class="vb-table"><thead><tr>'
        + '<th style="width:100px">学号</th><th>姓名</th><th style="width:120px">班级</th><th style="width:100px">分数</th>'
      + '</tr></thead><tbody>'
      + rows.map(function (e) {
        const s = DB.studentById(e.studentId);
        return '<tr><td class="num">' + s.no + '</td><td class="strong">' + esc(s.name) + '</td>'
          + '<td>' + esc(DB.classById(s.classId).name) + '</td>'
          + '<td>' + (e.score === null ? mark('待录入', 'warn') : '<span class="num">' + e.score + '</span>') + '</td></tr>';
      }).join('')
      + '</tbody></table></div>'
      + '<p class="vb-note">管理员可查看全部成绩；成绩修改由授课教师在「我的开课」中登记。</p>';
  };

  B.users = function () {
    return head('用户账号', '一个账号对应一个角色，与学生或教师档案一一对应',
      '<button class="vb-btn primary" data-act="toast" data-msg="原型不创建数据">新增账号</button>')
      + '<div class="vb-table-wrap"><table class="vb-table"><thead><tr>'
        + '<th>用户名</th><th>姓名</th><th style="width:90px">角色</th><th style="width:84px">状态</th>'
        + '<th style="width:160px">最近登录</th><th style="width:100px">操作</th>'
      + '</tr></thead><tbody>'
      + DB.USERS.map(function (u) {
        return '<tr><td class="num">' + esc(u.username) + '</td><td class="strong">' + esc(u.name) + '</td>'
          + '<td>' + mark(DB.ROLE_LABEL[u.role], u.role === 'ADMIN' ? 'seal' : u.role === 'TEACHER' ? 'info' : 'ok') + '</td>'
          + '<td>' + mark(u.status, u.status === '启用' ? 'ok' : 'off') + '</td>'
          + '<td class="num">' + u.lastLogin + '</td>'
          + '<td><button class="vb-btn sm" data-act="toast" data-msg="原型不重置密码">重置密码</button></td></tr>';
      }).join('')
      + '</tbody></table></div>';
  };

  /* ---------------- 教师 ---------------- */

  B.offerings = function (state, user) {
    const mine = myOfferings(user);
    return head('我的开课', '只展示本人讲授的开课 · 打开名单后登记成绩',
      '<button class="vb-btn" data-act="toast" data-msg="原型不执行导出">导出名单</button>')
      + '<div class="vb-summary-line"><span>开课<b>' + mine.length + '</b></span>'
        + '<span>选课人次<b>' + mine.reduce(function (n, o) { return n + DB.offeringStats(o.id).enrolled; }, 0) + '</b></span>'
        + '<span>待录入<b>' + mine.reduce(function (n, o) { return n + DB.offeringStats(o.id).pending; }, 0) + '</b></span></div>'
      + '<div class="vb-table-wrap"><table class="vb-table"><thead><tr>'
        + '<th>课程</th><th style="width:150px">学期</th><th style="width:70px">学分</th>'
        + '<th style="width:210px">已选 / 容量</th><th style="width:100px">操作</th>'
      + '</tr></thead><tbody>'
      + mine.map(function (o) {
        const c = DB.offeringCourse(o);
        const stats = DB.offeringStats(o.id);
        return '<tr><td class="strong">' + esc(c.name) + ' <span class="num">' + c.code + '</span></td>'
          + '<td class="num">' + o.term + '</td><td class="num">' + c.credit + '</td>'
          + '<td>' + bar(stats.pct, stats.pct >= 85) + '<span class="num">' + stats.enrolled + ' / ' + o.capacity + ' 人</span></td>'
          + '<td><button class="vb-btn sm primary" data-act="roster-select" data-id="' + o.id + '">打开名单</button></td></tr>';
      }).join('')
      + '</tbody></table></div>'
      + '<p class="vb-note">名单以选课记录为准，退课学生不会出现在名单中。</p>';
  };

  B.roster = function (state, user) {
    const mine = myOfferings(user);
    const offering = DB.offeringById(state.rosterOfferingId) || mine[0];
    const rows = DB.enrollmentsOfOffering(offering.id);
    const course = DB.offeringCourse(offering);
    return head('录入成绩', esc(course.name) + ' · ' + offering.term + ' · ' + esc(DB.offeringTeacher(offering)) + ' · 共 ' + rows.length + ' 人',
      '<select class="vb-inline-select" data-act="roster-offering-select" style="font-size:12.5px">'
        + mine.map(function (o) {
          return '<option value="' + o.id + '" ' + (o.id === offering.id ? 'selected' : '') + '>' + esc(DB.offeringCourse(o).name) + ' · ' + o.term + '</option>';
        }).join('') + '</select>')
      + '<div class="vb-table-wrap"><table class="vb-table"><thead><tr>'
        + '<th style="width:100px">学号</th><th>姓名</th><th style="width:120px">班级</th><th style="width:130px">分数（0–100）</th>'
      + '</tr></thead><tbody>'
      + rows.map(function (e) {
        const s = DB.studentById(e.studentId);
        const key = e.studentId + ':' + offering.id;
        const value = key in state.scoreDraft ? state.scoreDraft[key] : (e.score === null ? '' : e.score);
        return '<tr><td class="num">' + s.no + '</td><td class="strong">' + esc(s.name) + '</td>'
          + '<td>' + esc(DB.classById(s.classId).name) + '</td>'
          + '<td><input class="vb-field-input" data-score="' + key + '" inputmode="numeric" value="' + value + '" placeholder="未录入" style="width:86px;border:0;border-bottom:1px solid var(--ink);background:transparent;padding:4px 2px;font-family:var(--mono);outline:none"></td></tr>';
      }).join('')
      + '</tbody></table></div>'
      + '<div class="vb-sheet-foot"><p>分数留空表示尚未录入；保存后写入内存，刷新还原。</p>'
        + '<button class="vb-btn seal" data-act="save-scores">批阅并保存</button></div>';
  };

  /* ---------------- 学生 ---------------- */

  B.myCourses = function (state, user) {
    const mine = DB.enrollmentsOfStudent(user.studentId);
    const current = mine.filter(function (e) { return DB.offeringById(e.offeringId).term === DB.CUR_TERM; });
    const history = mine.filter(function (e) { return DB.offeringById(e.offeringId).term !== DB.CUR_TERM; });
    const currentIds = current.map(function (e) { return e.offeringId; });
    const available = DB.OFFERINGS.filter(function (o) {
      return o.term === DB.CUR_TERM && currentIds.indexOf(o.id) < 0;
    });
    const picks = state.sheetAdd.size + state.sheetDrop.size;
    const press = Date.now() - state.flash < 900;
    return head('我的选课', '勾选后统一提交 · 已有成绩的开课不能退选',
      '<button class="vb-btn" data-act="nav" data-page="myGrades">查看成绩</button>')
      + '<section class="vb-sheet-box"><header><h2>本学期已选</h2><span>' + DB.CUR_TERM + ' · ' + current.length + ' 门</span></header>'
        + (current.length ? current.map(function (e) {
          const o = DB.offeringById(e.offeringId);
          const c = DB.offeringCourse(o);
          const stats = DB.offeringStats(o.id);
          const locked = e.score !== null;
          return '<div class="vb-pick"><label class="vb-check"><input type="checkbox" data-act="sheet-drop" data-id="' + o.id + '" ' + (state.sheetDrop.has(o.id) ? 'checked' : '') + ' ' + (locked ? 'disabled' : '') + ' aria-label="退选 ' + esc(c.name) + '">退</label>'
            + '<div class="vb-pick-main"><b>' + esc(c.name) + '</b><span>' + c.code + ' · ' + esc(DB.offeringTeacher(o)) + '</span></div>'
            + '<div>' + bar(stats.pct, stats.pct >= 85) + '<span class="vb-meta">' + stats.enrolled + ' / ' + o.capacity + ' 人</span></div>'
            + '<div class="vb-meta">' + c.credit + ' 学分</div></div>';
        }).join('') : '<div class="vb-empty">本学期还没有选课</div>')
      + '</section>'
      + '<section class="vb-sheet-box"><header><h2>可选开课</h2><span>剩余容量实时计算</span></header>'
        + (available.length ? available.map(function (o) {
          const c = DB.offeringCourse(o);
          const stats = DB.offeringStats(o.id);
          return '<div class="vb-pick"><label class="vb-check"><input type="checkbox" data-act="sheet-add" data-id="' + o.id + '" ' + (state.sheetAdd.has(o.id) ? 'checked' : '') + ' ' + (stats.full ? 'disabled' : '') + ' aria-label="选课 ' + esc(c.name) + '">选</label>'
            + '<div class="vb-pick-main"><b>' + esc(c.name) + '</b><span>' + c.code + ' · ' + esc(DB.offeringTeacher(o)) + '</span></div>'
            + '<div>' + bar(stats.pct, stats.pct >= 85) + '<span class="vb-meta">' + stats.enrolled + ' / ' + o.capacity + ' 人</span></div>'
            + '<div class="vb-meta">' + (stats.full ? '已满' : c.credit + ' 学分') + '</div></div>';
        }).join('') : '<div class="vb-empty">暂无可选开课</div>')
        + '<div class="vb-sheet-foot"><p>本科目按勾选统一提交，提交后立即生效（仅内存）。</p>'
          + '<div style="display:flex;align-items:center;gap:14px">' + (press ? stamp('已生效', true) : '')
          + '<button class="vb-btn seal" data-act="submit-sheet" ' + (picks ? '' : 'disabled') + '>提交选课单（' + picks + '）</button></div></div>'
      + '</section>'
      + '<section class="vb-sheet"><h2>历史选课 <span>已结课</span></h2>'
        + '<div class="vb-table-wrap"><table class="vb-table"><thead><tr>'
          + '<th>课程</th><th style="width:150px">学期</th><th style="width:100px">教师</th><th style="width:70px">学分</th><th style="width:90px">成绩</th>'
        + '</tr></thead><tbody>'
        + (history.length ? history.map(function (e) {
          const o = DB.offeringById(e.offeringId);
          const c = DB.offeringCourse(o);
          return '<tr><td class="strong">' + esc(c.name) + '</td><td class="num">' + o.term + '</td>'
            + '<td>' + esc(DB.offeringTeacher(o)) + '</td><td class="num">' + c.credit + '</td>'
            + '<td>' + (e.score === null ? mark('待录入', 'warn') : '<span class="num">' + e.score + '</span>') + '</td></tr>';
        }).join('') : '<tr><td colspan="5"><div class="vb-empty">暂无历史选课</div></td></tr>')
        + '</tbody></table></div></section>';
  };

  B.myGrades = function (state, user) {
    const mine = DB.enrollmentsOfStudent(user.studentId);
    const scored = mine.filter(function (e) { return e.score !== null; });
    const avg = DB.studentAverage(user.studentId);
    const student = DB.studentById(user.studentId);
    return head('我的成绩', '成绩报告单 · 仅本人可见',
      '<button class="vb-btn" data-act="toast" data-msg="原型不执行打印">打印报告单</button>')
      + '<div class="vb-report">'
        + '<div class="vb-report-meta"><span>姓名 <b>' + esc(student.name) + '</b></span>'
          + '<span>学号 <b>' + student.no + '</b></span>'
          + '<span>班级 <b>' + esc(DB.classById(student.classId).name) + '</b></span>'
          + '<span>学期 <b>全部</b></span></div>'
        + '<div class="vb-table-wrap"><table class="vb-table"><thead><tr>'
          + '<th>课程</th><th style="width:160px">学期</th><th style="width:100px">教师</th><th style="width:70px">学分</th><th style="width:90px">成绩</th>'
        + '</tr></thead><tbody>'
        + mine.map(function (e) {
          const o = DB.offeringById(e.offeringId);
          const c = DB.offeringCourse(o);
          return '<tr><td class="strong">' + esc(c.name) + '</td><td class="num">' + o.term + '</td>'
            + '<td>' + esc(DB.offeringTeacher(o)) + '</td><td class="num">' + c.credit + '</td>'
            + '<td>' + (e.score === null ? mark('待录入', 'warn') : '<span class="num">' + e.score + '</span>') + '</td></tr>';
        }).join('')
        + '</tbody></table></div>'
        + '<div class="vb-report-foot"><div class="vb-report-avg"><span>已出分平均</span><b>' + (avg === null ? '—' : avg) + '</b></div>'
          + '<p>共 ' + scored.length + ' 门已出分，' + (mine.length - scored.length) + ' 门待教师录入。成绩以教务处最终登记为准。</p>'
          + stamp('教务专用章') + '</div>'
      + '</div>';
  };
})();
