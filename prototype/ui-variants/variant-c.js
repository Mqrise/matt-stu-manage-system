/* 变体 C · 课表工作台：顶部导航 / 主从分栏 / 课程色块 / 选课与成绩可视化 */
(function () {
  const C = window.VARIANTS.C = {
    key: 'C',
    name: '课表工作台',
    style: `
.vc,.vc-login,.vc-app{
  --bg:#f4f6fa;--surface:#ffffff;--ink:#101828;--ink2:#475467;--muted:#7a879b;
  --line:#dfe4ee;--line2:#c9d2e3;
  --indigo:#4455e8;--orange:#f0733d;--green:#0f9f6e;--violet:#7c5cf0;--teal:#0e9aa7;
  --mono:"Bahnschrift","DIN Alternate","Consolas",monospace;
  --sans:"MiSans","HarmonyOS Sans SC","PingFang SC","Microsoft YaHei",sans-serif;
  color:var(--ink);font-family:var(--sans);font-size:14px;line-height:1.55;-webkit-font-smoothing:antialiased
}
.vc *,.vc-login *,.vc-app *{box-sizing:border-box}
.vc button,.vc-login button,.vc-app button{font:inherit;color:inherit;background:none;border:0;cursor:pointer}
.vc input,.vc select,.vc-login input,.vc-app input,.vc-app select{font:inherit;color:inherit}
.vc svg,.vc-login svg{width:18px;height:18px;flex:none}
.tone-indigo{--tone:var(--indigo)}
.tone-orange{--tone:var(--orange)}
.tone-green{--tone:var(--green)}
.tone-violet{--tone:var(--violet)}
.tone-teal{--tone:var(--teal)}

/* ---------- 登录 ---------- */
.vc-login{display:grid;grid-template-columns:1.08fr .92fr;min-height:100vh;background:var(--bg)}
.vc-login-l{position:relative;padding:42px clamp(30px,5vw,70px) 38px;display:flex;flex-direction:column;overflow:hidden;border-right:1px solid var(--line);background:var(--bg)}
.vc-brand-login{display:flex;align-items:center;gap:10px;font-size:12.5px;color:var(--ink2);letter-spacing:.04em}
.vc-logo{display:grid;grid-template-columns:repeat(2,8px);grid-template-rows:repeat(2,8px);gap:2px;flex:none}
.vc-logo i{display:block;background:var(--indigo);border-radius:1px}
.vc-logo i:nth-child(2){background:var(--orange)}
.vc-logo i:nth-child(3){background:var(--green)}
.vc-logo i:nth-child(4){background:var(--violet)}
.vc-login-l h1{margin:44px 0 0;font-size:clamp(34px,4.2vw,54px);line-height:1.16;font-weight:700;letter-spacing:-.015em;max-width:12em}
.vc-login-lead{margin:18px 0 0;max-width:30em;color:var(--ink2);font-size:14px}
.vc-login-stats{display:flex;gap:26px;margin-top:24px;font-size:12px;color:var(--muted)}
.vc-login-stats b{display:block;font:600 22px var(--mono);color:var(--ink);margin-bottom:2px}
.vc-deco{display:grid;grid-template-columns:repeat(4,1fr);gap:8px;margin-top:auto;padding-top:40px}
.vc-deco-cell{height:52px;border-radius:3px;display:flex;align-items:flex-end;padding:6px 8px;font:10px var(--mono);color:#fff;background:var(--tone);opacity:.92;letter-spacing:.03em}
.vc-deco-cell.blank{background:transparent;border:1px dashed var(--line2);color:var(--muted);opacity:1}
.vc-login-r{display:grid;place-items:center;padding:40px;background:var(--surface)}
.vc-form{width:min(360px,100%);display:flex;flex-direction:column;gap:14px}
.vc-form h2{margin:0;font-size:24px;font-weight:700;letter-spacing:-.01em}
.vc-form .vc-muted{margin:0 0 6px;font-size:12.5px;color:var(--muted)}
.vc-field{display:flex;flex-direction:column;gap:6px;font-size:12px;color:var(--ink2)}
.vc-field input{height:44px;border:1px solid var(--line);border-radius:3px;background:#f8fafc;padding:0 12px;font-size:14px;outline:none;color:var(--ink)}
.vc-field input:focus{border-color:var(--indigo);background:#fff;box-shadow:0 0 0 3px rgba(68,85,232,.1)}
.vc-btn{display:inline-flex;align-items:center;justify-content:center;gap:6px;height:34px;padding:0 14px;border:1px solid var(--line);border-radius:3px;font-size:12.5px;background:#fff;white-space:nowrap;transition:background .15s,border-color .15s}
.vc-btn:hover{border-color:var(--line2);background:#f7f9fc}
.vc-btn.pri{background:var(--ink);border-color:var(--ink);color:#fff;font-weight:500}
.vc-btn.pri:hover{background:#1f2b3d}
.vc-btn.indigo{background:var(--indigo);border-color:var(--indigo);color:#fff}
.vc-btn.indigo:hover{background:#3546d6}
.vc-btn.danger{background:#fff;border-color:#f2c9c0;color:#c2412c}
.vc-btn.danger:hover{background:#fdf1ee}
.vc-btn.sm{height:28px;padding:0 9px;font-size:11.5px}
.vc-btn[disabled]{opacity:.4;cursor:not-allowed}
.vc-form .vc-btn.pri{height:44px;font-size:14px;margin-top:4px}
.vc-hint{margin:0;font-size:11.5px;color:var(--muted)}
.vc-quick{border-top:1px solid var(--line);padding-top:13px;margin-top:6px;display:flex;flex-direction:column;gap:8px}
.vc-quick>span{font-size:11.5px;color:var(--muted)}
.vc-seg{display:flex;border:1px solid var(--line);border-radius:3px;overflow:hidden}
.vc-seg button{flex:1;height:32px;font-size:12px;color:var(--ink2);background:#fff;border-left:1px solid var(--line)}
.vc-seg button:first-child{border-left:0}
.vc-seg button:hover{background:#f7f9fc}
.vc-seg button.on{background:var(--ink);color:#fff}

/* ---------- 外壳 ---------- */
.vc-app{min-height:100vh;background:var(--bg)}
.vc-top{position:sticky;top:0;z-index:30;display:flex;align-items:center;gap:20px;height:64px;padding:0 26px;background:#fff;border-bottom:1px solid var(--line)}
.vc-brand{display:flex;align-items:center;gap:10px;flex:none}
.vc-brand b{font-size:14.5px;font-weight:600;letter-spacing:.01em}
.vc-brand em{font-style:normal;font-size:11px;color:var(--muted);border-left:1px solid var(--line);padding-left:9px;margin-left:2px}
.vc-nav{display:flex;gap:2px;overflow-x:auto;min-width:0}
.vc-nav button{height:32px;padding:0 12px;border-radius:999px;font-size:12.5px;color:var(--ink2);white-space:nowrap}
.vc-nav button:hover{background:#f2f4f9}
.vc-nav button.on{background:var(--ink);color:#fff}
.vc-top-r{margin-left:auto;display:flex;align-items:center;gap:10px;flex:none}
.vc-search{display:flex;align-items:center;gap:8px;height:34px;padding:0 12px;border:1px solid var(--line);border-radius:999px;background:#f8fafc;color:var(--muted)}
.vc-search input{border:0;background:none;outline:none;font-size:12.5px;width:160px;color:var(--ink)}
.vc-search input::placeholder{color:#9aa5b5}
.vc-select{height:32px;border:1px solid var(--line);border-radius:3px;background:#fff;padding:0 8px;font-size:12px;outline:none}
.vc-avatar{width:32px;height:32px;border-radius:50%;display:grid;place-items:center;font-size:12px;background:#eef2ff;color:var(--indigo);font-weight:600;flex:none}
.vc-body{padding:22px 26px 96px;max-width:1440px;width:100%;margin:0 auto;display:flex;flex-direction:column;gap:18px}
.vc-head{display:flex;align-items:flex-end;justify-content:space-between;gap:16px;flex-wrap:wrap}
.vc-head h1{margin:0;font-size:26px;font-weight:700;letter-spacing:-.015em}
.vc-head p{margin:5px 0 0;font-size:12.5px;color:var(--muted)}
.vc-actions{display:flex;gap:8px;flex-wrap:wrap}

/* ---------- 读数 ---------- */
.vc-reads{display:flex;align-items:flex-end;gap:34px;padding:14px 0 15px;border-top:1px solid var(--line);border-bottom:1px solid var(--line);flex-wrap:wrap}
.vc-read span{display:block;font-size:11.5px;color:var(--muted)}
.vc-read b{display:block;font:600 30px/1.15 var(--mono);letter-spacing:-.01em;margin-top:4px}
.vc-read em{font-style:normal;font-size:11px;color:var(--muted)}
.vc-read em.up{color:var(--green)}
.vc-term-chip{display:inline-flex;align-items:center;gap:6px;font-size:11.5px;color:var(--indigo);background:#eef2ff;border-radius:999px;padding:5px 10px}

/* ---------- 面板 / 首页 ---------- */
.vc-panel{background:var(--surface);border:1px solid var(--line);border-radius:4px;min-width:0}
.vc-panel>header{display:flex;align-items:center;justify-content:space-between;gap:12px;padding:14px 16px;border-bottom:1px solid var(--line);flex-wrap:wrap}
.vc-panel h2{margin:0;font-size:13.5px;font-weight:600}
.vc-panel header span{font-size:11.5px;color:var(--muted)}
.vc-home{display:grid;grid-template-columns:minmax(0,1.6fr) minmax(300px,.82fr);gap:16px;align-items:start}
.vc-matrix-wrap{overflow-x:auto;padding:4px 10px 12px}
.vc-matrix{width:100%;border-collapse:collapse;min-width:620px}
.vc-matrix th{text-align:left;font-size:11px;font-weight:500;color:var(--muted);padding:9px 8px;border-bottom:1px solid var(--line);white-space:nowrap}
.vc-matrix td{padding:5px 8px;border-bottom:1px solid #eef1f6;vertical-align:top}
.vc-matrix tr:last-child td{border-bottom:0}
.vc-matrix .course-cell{padding:10px 8px;min-width:140px}
.vc-matrix .course-cell b{display:block;font-size:12.5px;font-weight:600}
.vc-matrix .course-cell span{font:10.5px var(--mono);color:var(--muted)}
.vc-cell{display:block;width:100%;text-align:left;padding:9px 11px;min-height:62px;border:1px solid var(--line);border-left:4px solid var(--tone,var(--indigo));border-radius:3px;background:#fff}
.vc-cell:hover{background:#fafbff;border-color:var(--line2)}
.vc-cell.on{background:#eef2ff;border-color:var(--indigo)}
.vc-cell .t{display:block;font-size:11.5px;color:var(--ink2)}
.vc-cell .n{display:block;font:10.5px var(--mono);color:var(--muted);margin-top:3px}
.vc-cell.empty{border-style:dashed;border-left-color:#e4e9f2;background:#fafbfe;color:#b0bac9;font-size:11px;min-height:62px}
.vc-side{display:flex;flex-direction:column;gap:16px}
.vc-task{display:flex;flex-direction:column;padding:2px 16px 10px}
.vc-task button{display:flex;align-items:center;gap:10px;padding:11px 0;border-bottom:1px solid #eef1f6;text-align:left;font-size:12.5px;color:var(--ink2)}
.vc-task button:last-child{border-bottom:0}
.vc-task button:hover{color:var(--ink)}
.vc-task i{width:3px;height:26px;border-radius:2px;background:var(--tone,var(--indigo));flex:none}
.vc-task b{margin-left:auto;font:600 15px var(--mono);color:var(--ink)}
.vc-selected{padding:14px 16px 16px;display:flex;flex-direction:column;gap:10px}
.vc-selected h3{margin:0;font-size:15px;font-weight:600}
.vc-selected .meta{font-size:11.5px;color:var(--muted)}
.vc-meter{height:6px;background:#eef1f6;border-radius:99px;overflow:hidden;margin-top:4px}
.vc-meter i{display:block;height:100%;background:var(--indigo)}
.vc-meter i.hot{background:var(--orange)}
.vc-meter i.green{background:var(--green)}
.vc-mini-kv{display:flex;justify-content:space-between;font-size:11.5px;color:var(--muted)}
.vc-mini-kv b{font-family:var(--mono);color:var(--ink);font-weight:500}

/* ---------- 主从分栏 ---------- */
.vc-split{display:grid;grid-template-columns:320px minmax(0,1fr);gap:16px;align-items:start}
.vc-list{background:#fff;border:1px solid var(--line);border-radius:4px;overflow:hidden;position:sticky;top:80px}
.vc-list-search{padding:10px;border-bottom:1px solid var(--line);display:flex;gap:6px}
.vc-list-search input{flex:1;height:32px;border:1px solid var(--line);border-radius:3px;padding:0 9px;outline:none;font-size:12.5px;min-width:0}
.vc-list-search input:focus{border-color:var(--indigo)}
.vc-list-search select{height:32px;border:1px solid var(--line);border-radius:3px;font-size:11.5px;padding:0 4px;outline:none;background:#fff;max-width:96px}
.vc-list-items{max-height:calc(100vh - 250px);overflow:auto}
.vc-person{display:flex;align-items:center;gap:10px;width:100%;text-align:left;padding:10px 12px;border-bottom:1px solid #eef1f6}
.vc-person:last-child{border-bottom:0}
.vc-person:hover{background:#f8faff}
.vc-person.on{background:#eef2ff;box-shadow:inset 3px 0 0 var(--indigo)}
.vc-person .nm{display:block;font-size:13px;font-weight:500}
.vc-person .sub{display:block;font-size:10.5px;color:var(--muted)}
.vc-person .st{margin-left:auto}
.vc-detail{background:#fff;border:1px solid var(--line);border-radius:4px;padding:22px 24px;min-height:420px}
.vc-detail-head{display:flex;align-items:center;gap:14px;padding-bottom:16px;border-bottom:1px solid var(--line)}
.vc-detail-head .vc-avatar{width:52px;height:52px;font-size:18px}
.vc-detail-head h2{margin:0;font-size:22px;font-weight:700;letter-spacing:-.01em}
.vc-detail-head p{margin:3px 0 0;font-size:12px;color:var(--muted)}
.vc-detail-head .vc-actions{margin-left:auto}
.vc-info-grid{display:grid;grid-template-columns:repeat(4,1fr);gap:14px;padding:16px 0;border-bottom:1px solid var(--line)}
.vc-info-grid span{display:block;font-size:11px;color:var(--muted)}
.vc-info-grid b{display:block;margin-top:4px;font-size:13px;font-weight:500}
.vc-score-list{display:flex;flex-direction:column;padding-top:6px}
.vc-score-row{display:grid;grid-template-columns:minmax(0,1.2fr) 74px minmax(100px,1fr) 54px;gap:14px;align-items:center;padding:10px 0;border-bottom:1px solid #eef1f6;font-size:12.5px}
.vc-score-row:last-child{border-bottom:0}
.vc-score-row .nm b{font-weight:500}
.vc-score-row .nm span{display:block;font-size:10.5px;color:var(--muted)}
.vc-score-bar{height:5px;background:#eef1f6;border-radius:99px;overflow:hidden}
.vc-score-bar i{display:block;height:100%;background:var(--indigo)}
.vc-score-bar i.a{background:var(--green)}
.vc-score-bar i.b{background:var(--indigo)}
.vc-score-bar i.c{background:var(--orange)}
.vc-score-bar i.d{background:#d64545}
.vc-score-row .sc{text-align:right;font-family:var(--mono);font-size:14px}

/* ---------- 班级 / 课程 / 成绩 ---------- */
.vc-classes{display:grid;grid-template-columns:repeat(2,1fr);gap:14px}
.vc-class-plate{position:relative;overflow:hidden;background:#fff;border:1px solid var(--line);border-top:4px solid var(--tone,var(--indigo));border-radius:4px;padding:17px 20px 16px}
.vc-class-plate .grade-wm{position:absolute;right:12px;bottom:-10px;font:700 58px var(--mono);color:#f1f4fa;pointer-events:none;letter-spacing:-.02em}
.vc-class-plate h3{margin:0;font-size:16px;font-weight:600}
.vc-class-plate .meta{display:flex;gap:14px;margin-top:5px;font-size:11.5px;color:var(--muted)}
.vc-class-plate .foot{display:flex;align-items:center;gap:12px;margin-top:14px;position:relative;z-index:1}
.vc-class-plate .foot span{font:11px var(--mono);color:var(--muted);white-space:nowrap}
.vc-class-plate .foot .vc-meter{flex:1}
.vc-group{margin-bottom:18px}
.vc-group-head{display:flex;align-items:baseline;gap:10px;margin:0 0 8px}
.vc-group-head h2{font-size:14px;font-weight:600;margin:0}
.vc-group-head span{font-size:11px;color:var(--muted)}
.vc-strip{display:grid;grid-template-columns:minmax(0,1.5fr) minmax(120px,.8fr) 170px 118px;gap:14px;align-items:center;background:#fff;border:1px solid var(--line);border-left:5px solid var(--tone,var(--indigo));border-radius:4px;padding:12px 16px;margin-bottom:8px}
.vc-strip .code{font:11px var(--mono);color:var(--muted);display:block}
.vc-strip .name{display:block;font-size:14px;font-weight:600;margin-top:1px}
.vc-strip .sub{font-size:11.5px;color:var(--muted)}
.vc-strip .right{text-align:right}
.vc-offer-chips{display:flex;gap:6px;flex-wrap:wrap}
.vc-offer-chip{display:flex;align-items:center;gap:8px;height:34px;padding:0 12px;border:1px solid var(--line);border-radius:3px;background:#fff;font-size:12px;color:var(--ink2);border-left:4px solid var(--tone,var(--indigo))}
.vc-offer-chip:hover{border-color:var(--line2);background:#fafbff}
.vc-offer-chip.on{background:#eef2ff;border-color:var(--indigo);color:var(--ink)}
.vc-offer-chip b{font-weight:600}
.vc-table-wrap{overflow-x:auto}
.vc-table{width:100%;border-collapse:collapse;font-size:12.5px;min-width:640px}
.vc-table th{text-align:left;font-weight:500;font-size:11.5px;color:var(--muted);padding:10px 14px;border-bottom:1px solid var(--line);white-space:nowrap;background:#fafbfd}
.vc-table td{padding:11px 14px;border-bottom:1px solid #eef1f6;vertical-align:middle}
.vc-table tbody tr:last-child td{border-bottom:0}
.vc-table tbody tr:hover td{background:#fafbff}
.vc-table .num{font-family:var(--mono);font-size:11.5px;color:var(--muted)}
.vc-pill{display:inline-flex;align-items:center;gap:5px;font-size:11px;padding:2px 8px;border-radius:999px;background:#f2f4f9;color:var(--ink2);white-space:nowrap}
.vc-pill.ok{background:#e8f7f0;color:#0b7a55}
.vc-pill.warn{background:#fdf1dd;color:#9a620c}
.vc-pill.off{background:#f1f2f5;color:#7d8695}
.vc-pill.info{background:#eef2ff;color:#3546d6}
.vc-pill.danger{background:#fdece8;color:#c2412c}
.vc-score-pill{display:inline-grid;place-items:center;min-width:38px;height:26px;padding:0 8px;border-radius:3px;font:600 12.5px var(--mono)}
.vc-score-pill.a{background:#e8f7f0;color:#0b7a55}
.vc-score-pill.b{background:#eef2ff;color:#3546d6}
.vc-score-pill.c{background:#fdf1dd;color:#9a620c}
.vc-score-pill.d{background:#fdece8;color:#c2412c}
.vc-score-pill.none{background:#f2f4f9;color:#8b95a5;font-size:10.5px;font-weight:500}
.vc-roster{display:grid;grid-template-columns:repeat(auto-fill,minmax(152px,1fr));gap:10px}
.vc-score-card{border:1px solid var(--line);border-radius:3px;padding:10px 12px 8px;background:#fff;border-bottom:3px solid var(--line2)}
.vc-score-card.has-score{border-bottom-color:var(--indigo)}
.vc-score-card .nm{font-size:13px;font-weight:500}
.vc-score-card .sub{font-size:10.5px;color:var(--muted)}
.vc-score-card input{width:100%;height:34px;border:0;border-bottom:1px dashed var(--line2);background:transparent;font:600 18px var(--mono);text-align:right;outline:none;margin-top:6px;padding:0}
.vc-score-card input:focus{border-bottom:2px solid var(--indigo)}
.vc-score-card input::placeholder{color:#b7c0ce;font-size:11px;font-weight:400;text-align:left}
.vc-save{display:flex;align-items:center;justify-content:space-between;gap:14px;padding:12px 16px;background:#fff;border:1px solid var(--line);border-radius:4px;font-size:12px;color:var(--muted);flex-wrap:wrap}
.vc-empty{padding:34px 0;text-align:center;color:var(--muted);font-size:12.5px}
.vc-grade-hero{display:grid;grid-template-columns:200px minmax(0,1fr);gap:26px;background:#fff;border:1px solid var(--line);border-radius:4px;padding:20px 24px}
.vc-avg span{display:block;font-size:11.5px;color:var(--muted)}
.vc-avg b{display:block;font:700 54px/1.05 var(--mono);letter-spacing:-.02em}
.vc-avg em{font-style:normal;font-size:11.5px;color:var(--muted)}
.vc-band{display:flex;flex-direction:column;gap:9px;justify-content:center}
.vc-band-row{display:grid;grid-template-columns:minmax(0,1fr) 56px;gap:12px;align-items:center;font-size:12px}
.vc-band-row .nm{display:flex;justify-content:space-between;gap:10px}
.vc-band-row .nm span{font-size:11px;color:var(--muted)}
.vc-band-row .sc{text-align:right;font-family:var(--mono)}

@media (max-width:1120px){
  .vc-login{grid-template-columns:1fr}
  .vc-login-l{border-right:0;border-bottom:1px solid var(--line);padding-bottom:30px}
  .vc-deco{padding-top:26px}
  .vc-login-r{padding:34px 24px 44px}
  .vc-home{grid-template-columns:1fr}
  .vc-split{grid-template-columns:1fr}
  .vc-list{position:static}
  .vc-list-items{max-height:280px}
  .vc-info-grid{grid-template-columns:repeat(2,1fr)}
  .vc-grade-hero{grid-template-columns:1fr}
}
@media (max-width:820px){
  .vc-top{height:auto;padding:10px 14px;flex-wrap:wrap;gap:8px}
  .vc-nav{order:3;width:100%}
  .vc-search{display:none}
  .vc-body{padding:16px 14px 96px}
  .vc-classes{grid-template-columns:1fr}
  .vc-strip{grid-template-columns:1fr;gap:6px}
  .vc-strip .right{text-align:left}
  .vc-reads{gap:20px}
  .vc-read b{font-size:24px}
}
`
  };

  function esc(value) {
    return String(value == null ? '' : value).replace(/[&<>"]/g, function (c) {
      return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c];
    });
  }
  function pill(text, tone) {
    return '<span class="vc-pill ' + (tone || '') + '">' + esc(text) + '</span>';
  }
  function statusPill(status) {
    return pill(status, DB.statusTone(status) === 'ok' ? 'ok' : DB.statusTone(status) === 'warn' ? 'warn' : 'off');
  }
  function scorePill(score) {
    if (score === null || score === undefined) return '<span class="vc-score-pill none">待录入</span>';
    return '<span class="vc-score-pill ' + DB.scoreBand(score) + '">' + score + '</span>';
  }
  function meter(pct) {
    return '<div class="vc-meter"><i class="' + (pct >= 85 ? 'hot' : '') + '" style="width:' + Math.min(100, pct) + '%"></i></div>';
  }
  function head(title, meta, actions) {
    return '<div class="vc-head"><div><h1>' + title + '</h1><p>' + meta + '</p></div>'
      + '<div class="vc-actions">' + (actions || '') + '</div></div>';
  }
  function currentOfferings() {
    return DB.OFFERINGS.filter(function (o) { return o.term === DB.CUR_TERM; });
  }
  function myOfferings(user) {
    return DB.OFFERINGS.filter(function (o) { return o.teacherId === user.teacherId; });
  }
  function courseTone(offering) {
    const course = DB.offeringCourse(offering);
    return 'tone-' + (course ? course.tone : 'indigo');
  }
  function offeringOptionLabel(o) {
    return esc(DB.offeringCourse(o).name) + ' · ' + o.term;
  }

  C.login = function () {
    const cells = [];
    DB.COURSES.forEach(function (c) {
      cells.push('<span class="vc-deco-cell tone-' + c.tone + '">' + c.code + '</span>');
    });
    for (let i = DB.COURSES.length; i < 12; i += 1) {
      cells.push('<span class="vc-deco-cell blank">' + (i % 3 === 0 ? '空闲' : '') + '</span>');
    }
    return `
    <div class="vc-login">
      <section class="vc-login-l">
        <div class="vc-brand-login"><span class="vc-logo"><i></i><i></i><i></i><i></i></span>学生管理系统 · 教务台</div>
        <h1>一张课表，<br>装下整个学期。</h1>
        <p class="vc-login-lead">管理员排课、教师录分、学生选课，在同一条时间线上完成。容量、成绩与账号状态一眼可见。</p>
        <div class="vc-login-stats">
          <div><b>16</b>在册学生</div>
          <div><b>5</b>个班级</div>
          <div><b>4</b>门在开课程</div>
        </div>
        <div class="vc-deco" aria-hidden="true">${cells.join('')}</div>
      </section>
      <section class="vc-login-r">
        <form class="vc-form" data-act="login-form">
          <h2>登录教务台</h2>
          <p class="vc-muted">按账号自动进入对应角色的工作区。</p>
          <label class="vc-field"><span>用户名</span><input data-input="username" value="admin" autocomplete="off"></label>
          <label class="vc-field"><span>密码</span><input data-input="password" type="password" value="123456" autocomplete="current-password"></label>
          <button class="vc-btn pri" type="submit">进入系统</button>
          <p class="vc-hint">演示密码固定 123456</p>
          <div class="vc-quick">
            <span>快速进入</span>
            <div class="vc-seg">
              <button type="button" data-act="login" data-role="admin">管理员</button>
              <button type="button" data-act="login" data-role="teacher">教师</button>
              <button type="button" data-act="login" data-role="student">学生</button>
            </div>
          </div>
        </form>
      </section>
    </div>`;
  };

  C.shell = function (state, user) {
    const nav = DB.NAV[user.role];
    const roleKey = user.role === 'ADMIN' ? 'admin' : user.role === 'TEACHER' ? 'teacher' : 'student';
    return `
    <div class="vc-app">
      <header class="vc-top">
        <div class="vc-brand"><span class="vc-logo"><i></i><i></i><i></i><i></i></span><b>学生管理系统</b><em>教务台</em></div>
        <nav class="vc-nav" aria-label="主导航">
          ${nav.map(function (item) {
            const on = state.page === item.key || (item.key === 'offerings' && state.page === 'roster');
            return '<button class="' + (on ? 'on' : '') + '" data-act="nav" data-page="' + item.key + '">' + esc(item.full) + '</button>';
          }).join('')}
        </nav>
        <div class="vc-top-r">
          <label class="vc-search"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round"><circle cx="11" cy="11" r="6"/><path d="m16 16 4 4"/></svg>
            <input data-input="global" value="${esc(state.q)}" placeholder="搜索姓名或学号">
          </label>
          <select class="vc-select" data-act="role-select" aria-label="切换演示身份">
            <option value="admin" ${roleKey === 'admin' ? 'selected' : ''}>管理员</option>
            <option value="teacher" ${roleKey === 'teacher' ? 'selected' : ''}>教师</option>
            <option value="student" ${roleKey === 'student' ? 'selected' : ''}>学生</option>
          </select>
          <span class="vc-avatar" title="${DB.ROLE_LABEL[user.role]} · ${esc(user.name)}">${esc(DB.initials(user.name))}</span>
          <button class="vc-btn sm" data-act="logout">退出</button>
        </div>
      </header>
      <main class="vc-body">${C.body(state, user)}</main>
    </div>`;
  };

  C.body = function (state, user) {
    switch (state.page) {
      case 'home': return C.home(state, user);
      case 'students': return C.students(state, user);
      case 'classes': return C.classes(state, user);
      case 'courses': return C.courses(state, user);
      case 'grades': return C.grades(state, user);
      case 'users': return C.users(state, user);
      case 'offerings': return C.offerings(state, user);
      case 'roster': return C.roster(state, user);
      case 'myCourses': return C.myCourses(state, user);
      case 'myGrades': return C.myGrades(state, user);
      default: return '<div class="vc-empty">页面不存在</div>';
    }
  };

  C.home = function (state) {
    const offers = currentOfferings();
    const allStats = offers.map(function (o) { return DB.offeringStats(o.id); });
    const totalPct = Math.round(allStats.reduce(function (n, s) { return n + s.pct; }, 0) / allStats.length);
    const pending = allStats.reduce(function (n, s) { return n + s.pending; }, 0);
    const selected = DB.offeringById(state.matrixId) || offers[0];
    const selStats = DB.offeringStats(selected.id);
    const selCourse = DB.offeringCourse(selected);

    return head('教务总览', DB.TODAY + ' · 第 16 教学周', '<span class="vc-term-chip">' + DB.CUR_TERM + '</span>'
      + '<button class="vc-btn" data-act="toast" data-msg="原型不执行导出">导出总览</button>')
      + '<div class="vc-reads">'
        + '<div class="vc-read"><span>在读学生</span><b>12</b><em>在册 16 · 休退 4</em></div>'
        + '<div class="vc-read"><span>本学期开课</span><b>' + offers.length + '</b><em>覆盖 5 门课程</em></div>'
        + '<div class="vc-read"><span>平均容量使用</span><b>' + totalPct + '%</b><em class="' + (totalPct >= 85 ? '' : 'up') + '">' + (totalPct >= 85 ? '接近上限' : '容量健康') + '</em></div>'
        + '<div class="vc-read"><span>待录入成绩</span><b>' + pending + '</b><em>当前学期</em></div>'
      + '</div>'
      + '<div class="vc-home">'
        + '<section class="vc-panel"><header><h2>开课矩阵</h2><span>课程 × 学期 · 点击色块查看开课</span></header>'
          + '<div class="vc-matrix-wrap"><table class="vc-matrix"><thead><tr><th>课程</th><th>' + DB.PREV_TERM + '</th><th>' + DB.CUR_TERM + '</th></tr></thead><tbody>'
          + DB.COURSES.map(function (c) {
            const terms = [DB.PREV_TERM, DB.CUR_TERM];
            return '<tr><td class="course-cell"><b>' + esc(c.name) + '</b><span>' + c.code + ' · ' + c.credit + ' 学分</span></td>'
              + terms.map(function (term) {
                const offering = DB.OFFERINGS.find(function (o) { return o.courseId === c.id && o.term === term; });
                if (!offering) return '<td><div class="vc-cell empty">本学期未开</div></td>';
                const stats = DB.offeringStats(offering.id);
                return '<td><button class="vc-cell tone-' + c.tone + ' ' + (offering.id === selected.id ? 'on' : '') + '" data-act="matrix-cell" data-id="' + offering.id + '">'
                  + '<span class="t">' + esc(DB.offeringTeacher(offering)) + '</span>'
                  + '<span class="n">' + stats.enrolled + ' / ' + offering.capacity + ' 人 · ' + stats.pct + '%</span></button></td>';
              }).join('')
              + '</tr>';
          }).join('')
          + '</tbody></table></div></section>'
        + '<aside class="vc-side">'
          + '<section class="vc-panel"><header><h2>今日待办</h2><span>按优先级</span></header><div class="vc-task">'
            + '<button data-act="nav" data-page="grades"><i style="--tone:#f0733d"></i><span>待录入成绩</span><b>' + pending + '</b></button>'
            + '<button data-act="nav" data-page="courses"><i style="--tone:#4455e8"></i><span>容量已达 85%</span><b>' + allStats.filter(function (s) { return s.pct >= 85; }).length + '</b></button>'
            + '<button data-act="nav" data-page="users"><i style="--tone:#0f9f6e"></i><span>停用账号待复核</span><b>1</b></button>'
          + '</div></section>'
          + '<section class="vc-panel"><header><h2>选中的开课</h2><span>' + esc(selected.term) + '</span></header><div class="vc-selected">'
            + '<h3>' + esc(selCourse.name) + '</h3>'
            + '<span class="meta">' + selCourse.code + ' · ' + selCourse.credit + ' 学分 · ' + esc(DB.offeringTeacher(selected)) + '</span>'
            + meter(selStats.pct)
            + '<div class="vc-mini-kv"><span>已选 / 容量</span><b>' + selStats.enrolled + ' / ' + selected.capacity + '</b></div>'
            + '<div class="vc-mini-kv"><span>平均分</span><b>' + (selStats.avg === null ? '—' : selStats.avg) + '</b></div>'
            + '<div class="vc-mini-kv"><span>待录入</span><b>' + selStats.pending + '</b></div>'
            + '<button class="vc-btn indigo sm" data-act="nav" data-page="grades">查看成绩</button>'
          + '</div></section>'
        + '</aside>'
      + '</div>';
  };

  C.students = function (state) {
    const list = DB.filterStudents(state.q, state.classFilter, state.statusFilter);
    const selected = DB.studentById(state.detailId) || list[0] || DB.STUDENTS[0];
    const rows = DB.enrollmentsOfStudent(selected.id);
    const avg = DB.studentAverage(selected.id);
    return head('学生档案', '左侧选人，右侧查看档案与成绩',
      '<select class="vc-select" data-act="class-select">'
        + '<option value="all">全部班级</option>'
        + DB.CLASSES.map(function (c) {
          return '<option value="' + c.id + '" ' + (state.classFilter === c.id ? 'selected' : '') + '>' + esc(c.name) + '</option>';
        }).join('') + '</select>'
      + '<select class="vc-select" data-act="status-select">'
        + ['all', '在读', '休学', '退学'].map(function (s) {
          return '<option value="' + s + '" ' + (state.statusFilter === s ? 'selected' : '') + '>' + (s === 'all' ? '全部状态' : s) + '</option>';
        }).join('') + '</select>'
      + '<button class="vc-btn indigo" data-act="toast" data-msg="原型不创建数据">新增学生</button>')
      + '<div class="vc-split">'
        + '<section class="vc-list"><div class="vc-list-search">'
          + '<input data-input="q" value="' + esc(state.q) + '" placeholder="搜索姓名或学号">'
        + '</div><div class="vc-list-items">'
          + (list.length ? list.map(function (s) {
            return '<button class="vc-person ' + (selected.id === s.id ? 'on' : '') + '" data-act="student-pick" data-id="' + s.id + '">'
              + '<span class="vc-avatar">' + esc(DB.initials(s.name)) + '</span>'
              + '<span><span class="nm">' + esc(s.name) + '</span><span class="sub">' + s.no + ' · ' + esc(DB.classById(s.classId).name) + '</span></span>'
              + '<span class="st">' + statusPill(s.status) + '</span></button>';
          }).join('') : '<div class="vc-empty">没有匹配的学生</div>')
        + '</div></section>'
        + '<section class="vc-detail">'
          + '<div class="vc-detail-head"><span class="vc-avatar">' + esc(DB.initials(selected.name)) + '</span>'
            + '<div><h2>' + esc(selected.name) + '</h2><p>' + selected.no + ' · ' + esc(DB.classById(selected.classId).name) + ' · ' + selected.status + '</p></div>'
            + '<div class="vc-actions"><button class="vc-btn" data-act="toast" data-msg="原型不执行修改">编辑档案</button>'
            + '<button class="vc-btn" data-act="toast" data-msg="原型不执行转班">转班</button></div></div>'
          + '<div class="vc-info-grid">'
            + '<div><span>性别</span><b>' + selected.gender + '</b></div>'
            + '<div><span>班级</span><b>' + esc(DB.classById(selected.classId).name) + '</b></div>'
            + '<div><span>联系电话</span><b class="num">' + selected.phone + '</b></div>'
            + '<div><span>入学时间</span><b class="num">' + selected.enrolled + '</b></div>'
          + '</div>'
          + '<div style="display:flex;align-items:baseline;justify-content:space-between;margin:16px 0 0">'
            + '<h3 style="font-size:13.5px;margin:0">选课与成绩 <span style="font-size:11px;color:var(--muted);font-weight:400">共 ' + rows.length + ' 门</span></h3>'
            + '<span style="font-size:12px;color:var(--muted)">已出分平均 <b style="font-family:var(--mono);color:var(--ink)">' + (avg === null ? '—' : avg) + '</b></span>'
          + '</div>'
          + '<div class="vc-score-list">'
            + (rows.length ? rows.map(function (e) {
              const o = DB.offeringById(e.offeringId);
              const c = DB.offeringCourse(o);
              return '<div class="vc-score-row"><div class="nm"><b>' + esc(c.name) + '</b><span>' + o.term + ' · ' + esc(DB.offeringTeacher(o)) + '</span></div>'
                + '<div style="font-size:11px;color:var(--muted)">' + c.credit + ' 学分</div>'
                + '<div class="vc-score-bar">' + (e.score === null ? '' : '<i class="' + DB.scoreBand(e.score) + '" style="width:' + e.score + '%"></i>') + '</div>'
                + '<div class="sc">' + (e.score === null ? '<span class="vc-pill warn">待录入</span>' : e.score) + '</div></div>';
            }).join('') : '<div class="vc-empty">暂无选课</div>')
          + '</div>'
        + '</section>'
      + '</div>';
  };

  C.classes = function () {
    return head('班级管理', '共 ' + DB.CLASSES.length + ' 个班级 · 人数与在读比例实时计算',
      '<button class="vc-btn indigo" data-act="toast" data-msg="原型不创建数据">新增班级</button>')
      + '<div class="vc-classes">'
      + DB.CLASSES.map(function (c, index) {
        const members = DB.studentsOfClass(c.id);
        const active = members.filter(function (s) { return s.status === '在读'; }).length;
        const pct = members.length ? Math.round((active / members.length) * 100) : 0;
        const tones = ['indigo', 'orange', 'green', 'violet', 'teal'];
        return '<article class="vc-class-plate tone-' + tones[index % tones.length] + '">'
          + '<span class="grade-wm">' + esc(c.grade) + '</span>'
          + '<h3>' + esc(c.name) + '</h3>'
          + '<div class="meta"><span>班主任 ' + esc(c.headTeacher) + '</span><span>学生 ' + members.length + ' 人</span></div>'
          + '<div class="foot"><span>在读 ' + active + ' / ' + members.length + '</span>' + meter(pct)
          + '<button class="vc-btn sm" data-act="view-class" data-id="' + c.id + '">名册</button></div></article>';
      }).join('')
      + '</div>';
  };

  C.courses = function (state) {
    const tab = state.tab === 'offerings' ? 'offerings' : 'courses';
    const term = state.termFilter || 'current';
    const filtered = DB.OFFERINGS.filter(function (o) {
      if (term === 'current') return o.term === DB.CUR_TERM;
      if (term === 'prev') return o.term === DB.PREV_TERM;
      return true;
    });
    return head('课程与开课', '课程模板跨学期复用 · 开课绑定学期、教师与容量',
      '<button class="vc-btn indigo" data-act="toast" data-msg="原型不创建数据">新增课程</button>')
      + '<div class="vc-seg" style="width:fit-content">'
        + '<button class="' + (tab === 'courses' ? 'on' : '') + '" data-act="tab" data-tab="courses">课程模板</button>'
        + '<button class="' + (tab === 'offerings' ? 'on' : '') + '" data-act="tab" data-tab="offerings">开课安排</button>'
      + '</div>'
      + (tab === 'courses'
        ? '<section class="vc-group"><div class="vc-group-head"><h2>课程目录</h2><span>' + DB.COURSES.length + ' 门 · 按编号</span></div>'
          + DB.COURSES.map(function (c) {
            const count = DB.OFFERINGS.filter(function (o) { return o.courseId === c.id; }).length;
            const active = DB.OFFERINGS.filter(function (o) { return o.courseId === c.id && o.term === DB.CUR_TERM; }).length;
            return '<div class="vc-strip tone-' + c.tone + '"><div><span class="code">' + c.code + '</span><span class="name">' + esc(c.name) + '</span></div>'
              + '<div class="sub">' + c.credit + ' 学分 · 共开课 ' + count + ' 次</div>'
              + '<div class="sub">本学期' + (active ? '在开 <b style="color:var(--ink)">' + active + '</b> 次' : '未开') + '</div>'
              + '<div class="right">' + (active ? pill('在开', 'ok') : pill('仅历史', 'off')) + '</div></div>';
          }).join('') + '</section>'
        : '<div style="display:flex;align-items:center;justify-content:space-between;gap:12px;flex-wrap:wrap">'
          + '<div class="vc-seg" style="width:fit-content">'
            + '<button class="' + (term === 'current' ? 'on' : '') + '" data-act="term-filter" data-term="current">本学期</button>'
            + '<button class="' + (term === 'prev' ? 'on' : '') + '" data-act="term-filter" data-term="prev">历史学期</button>'
            + '<button class="' + (term === 'all' ? 'on' : '') + '" data-act="term-filter" data-term="all">全部</button>'
          + '</div><span style="font-size:12px;color:var(--muted)">共 ' + filtered.length + ' 次开课</span></div>'
          + '<section class="vc-group">'
          + (filtered.length ? filtered.map(function (o) {
            const c = DB.offeringCourse(o);
            const stats = DB.offeringStats(o.id);
            return '<div class="vc-strip tone-' + c.tone + '"><div><span class="code">' + c.code + '</span><span class="name">' + esc(c.name) + ' · ' + o.term.replace(' 第', ' · 第') + '</span></div>'
              + '<div class="sub">' + esc(DB.offeringTeacher(o)) + ' · ' + c.credit + ' 学分</div>'
              + '<div>' + meter(stats.pct) + '<div class="sub">' + stats.enrolled + ' / ' + o.capacity + ' 人 · ' + stats.pct + '%</div></div>'
              + '<div class="right">' + (stats.full ? pill('已满', 'danger') : pill('可选', 'ok')) + '</div></div>';
          }).join('') : '<div class="vc-empty">该学期暂无开课</div>')
          + '</section>');
  };

  C.grades = function (state) {
    const offering = DB.offeringById(state.offeringId) || DB.OFFERINGS[0];
    const rows = DB.enrollmentsOfOffering(offering.id);
    const stats = DB.offeringStats(offering.id);
    return head('成绩管理', '按开课查看成绩 · 录入由授课教师完成',
      '<button class="vc-btn" data-act="toast" data-msg="原型不执行导出">导出</button>')
      + '<div class="vc-offer-chips">'
      + DB.OFFERINGS.map(function (o) {
        const c = DB.offeringCourse(o);
        return '<button class="vc-offer-chip tone-' + c.tone + ' ' + (o.id === offering.id ? 'on' : '') + '" data-act="matrix-cell" data-id="' + o.id + '">'
          + '<b>' + esc(c.name) + '</b><span>' + o.term.slice(0, 4) + '</span></button>';
      }).join('')
      + '</div>'
      + '<div class="vc-reads">'
        + '<div class="vc-read"><span>平均分</span><b>' + (stats.avg === null ? '—' : stats.avg) + '</b><em>已出分 ' + stats.scored + ' 人</em></div>'
        + '<div class="vc-read"><span>待录入</span><b>' + stats.pending + '</b><em>共 ' + rows.length + ' 人</em></div>'
        + '<div class="vc-read"><span>开课容量</span><b>' + offering.capacity + '</b><em>已选 ' + stats.enrolled + ' 人</em></div>'
      + '</div>'
      + '<div class="vc-panel"><div class="vc-table-wrap"><table class="vc-table"><thead><tr>'
        + '<th style="width:110px">学号</th><th>姓名</th><th style="width:130px">班级</th><th style="width:100px">学分</th><th style="width:100px">成绩</th>'
      + '</tr></thead><tbody>'
      + rows.map(function (e) {
        const s = DB.studentById(e.studentId);
        return '<tr><td class="num">' + s.no + '</td><td><b style="font-weight:500">' + esc(s.name) + '</b></td>'
          + '<td>' + esc(DB.classById(s.classId).name) + '</td>'
          + '<td class="num">' + DB.offeringCourse(offering).credit + '</td><td>' + scorePill(e.score) + '</td></tr>';
      }).join('')
      + '</tbody></table></div></div>'
      + '<p class="vc-hint">成绩修改由授课教师在「我的开课」中完成；管理员仅查看与导出。</p>';
  };

  C.users = function () {
    return head('用户账号', '一个账号对应一个角色 · 停用账号无法登录',
      '<button class="vc-btn indigo" data-act="toast" data-msg="原型不创建数据">新增账号</button>')
      + '<div class="vc-panel"><div class="vc-table-wrap"><table class="vc-table"><thead><tr>'
        + '<th>用户名</th><th>姓名</th><th style="width:90px">角色</th><th style="width:84px">状态</th>'
        + '<th style="width:170px">最近登录</th><th style="width:100px">操作</th>'
      + '</tr></thead><tbody>'
      + DB.USERS.map(function (u) {
        return '<tr><td class="num">' + esc(u.username) + '</td>'
          + '<td><div style="display:flex;align-items:center;gap:8px"><span class="vc-avatar" style="width:26px;height:26px;font-size:11px">' + esc(DB.initials(u.name)) + '</span>' + esc(u.name) + '</div></td>'
          + '<td>' + pill(DB.ROLE_LABEL[u.role], u.role === 'ADMIN' ? 'danger' : u.role === 'TEACHER' ? 'info' : 'ok') + '</td>'
          + '<td>' + pill(u.status, u.status === '启用' ? 'ok' : 'off') + '</td>'
          + '<td class="num">' + u.lastLogin + '</td>'
          + '<td><button class="vc-btn sm" data-act="toast" data-msg="原型不重置密码">重置密码</button></td></tr>';
      }).join('')
      + '</tbody></table></div></div>';
  };

  /* ---------------- 教师 ---------------- */

  C.offerings = function (state, user) {
    const mine = myOfferings(user);
    return head('我的开课', '点击「录入成绩」进入评分卡 · 仅本人开课',
      '<button class="vc-btn" data-act="toast" data-msg="原型不执行导出">导出名单</button>')
      + '<div class="vc-reads">'
        + '<div class="vc-read"><span>我的开课</span><b>' + mine.length + '</b><em>跨学期</em></div>'
        + '<div class="vc-read"><span>选课人次</span><b>' + mine.reduce(function (n, o) { return n + DB.offeringStats(o.id).enrolled; }, 0) + '</b><em>全部开课</em></div>'
        + '<div class="vc-read"><span>待录入</span><b>' + mine.reduce(function (n, o) { return n + DB.offeringStats(o.id).pending; }, 0) + '</b><em>条成绩</em></div>'
      + '</div>'
      + '<section class="vc-group">'
      + mine.map(function (o) {
        const c = DB.offeringCourse(o);
        const stats = DB.offeringStats(o.id);
        return '<div class="vc-strip tone-' + c.tone + '"><div><span class="code">' + c.code + '</span><span class="name">' + esc(c.name) + '</span></div>'
          + '<div class="sub">' + o.term + '<br>' + c.credit + ' 学分</div>'
          + '<div>' + meter(stats.pct) + '<div class="sub">' + stats.enrolled + ' / ' + o.capacity + ' 人 · 待录 ' + stats.pending + '</div></div>'
          + '<div class="right"><button class="vc-btn indigo sm" data-act="roster-select" data-id="' + o.id + '">录入成绩</button></div></div>';
      }).join('')
      + '</section>';
  };

  C.roster = function (state, user) {
    const mine = myOfferings(user);
    const offering = DB.offeringById(state.rosterOfferingId) || mine[0];
    const rows = DB.enrollmentsOfOffering(offering.id);
    const course = DB.offeringCourse(offering);
    return head('录入成绩', esc(course.name) + ' · ' + offering.term + ' · ' + rows.length + ' 人',
      '<div class="vc-offer-chips">'
        + mine.map(function (o) {
          return '<button class="vc-offer-chip tone-' + DB.offeringCourse(o).tone + ' ' + (o.id === offering.id ? 'on' : '') + '" data-act="roster-select" data-id="' + o.id + '">' + offeringOptionLabel(o) + '</button>';
        }).join('') + '</div>')
      + '<div class="vc-roster">'
      + rows.map(function (e) {
        const s = DB.studentById(e.studentId);
        const key = e.studentId + ':' + offering.id;
        const value = key in state.scoreDraft ? state.scoreDraft[key] : (e.score === null ? '' : e.score);
        return '<label class="vc-score-card ' + (value === '' ? '' : 'has-score') + '">'
          + '<span class="nm">' + esc(s.name) + '</span><span class="sub">' + s.no + ' · ' + esc(DB.classById(s.classId).name) + '</span>'
          + '<input data-score="' + key + '" inputmode="numeric" value="' + value + '" placeholder="未录入"></label>';
      }).join('')
      + '</div>'
      + '<div class="vc-save"><span>分数留空表示没有成绩 · 保存后立即写入内存</span>'
        + '<button class="vc-btn indigo" data-act="save-scores">保存成绩</button></div>';
  };

  /* ---------------- 学生 ---------------- */

  C.myCourses = function (state, user) {
    const mine = DB.enrollmentsOfStudent(user.studentId);
    const current = mine.filter(function (e) { return DB.offeringById(e.offeringId).term === DB.CUR_TERM; });
    const history = mine.filter(function (e) { return DB.offeringById(e.offeringId).term !== DB.CUR_TERM; });
    const currentIds = current.map(function (e) { return e.offeringId; });
    const available = DB.OFFERINGS.filter(function (o) {
      return o.term === DB.CUR_TERM && currentIds.indexOf(o.id) < 0;
    });
    return head('我的选课', '本学期开课可选可退 · 已有成绩的课程锁定',
      '<span class="vc-term-chip">' + DB.CUR_TERM + '</span>')
      + '<section class="vc-group"><div class="vc-group-head"><h2>本学期已选</h2><span>' + current.length + ' 门 · ' + current.reduce(function (n, e) { return n + DB.offeringCourse(DB.offeringById(e.offeringId)).credit; }, 0) + ' 学分</span></div>'
        + (current.length ? current.map(function (e) {
          const o = DB.offeringById(e.offeringId);
          const c = DB.offeringCourse(o);
          const stats = DB.offeringStats(o.id);
          const pending = state.pendingDrop === o.id;
          return '<div class="vc-strip tone-' + c.tone + '"><div><span class="code">' + c.code + '</span><span class="name">' + esc(c.name) + '</span></div>'
            + '<div class="sub">' + esc(DB.offeringTeacher(o)) + ' · ' + c.credit + ' 学分</div>'
            + '<div>' + meter(stats.pct) + '<div class="sub">' + stats.enrolled + ' / ' + o.capacity + ' 人</div></div>'
            + '<div class="right">' + (e.score !== null
              ? '<span class="vc-pill off">已出分 · 锁定</span>'
              : (pending
                ? '<button class="vc-btn danger sm" data-act="drop" data-id="' + o.id + '">确认退课</button>'
                : '<button class="vc-btn sm" data-act="drop" data-id="' + o.id + '">退课</button>'))
            + '</div></div>';
        }).join('') : '<div class="vc-empty">本学期还没有选课</div>')
      + '</section>'
      + '<section class="vc-group"><div class="vc-group-head"><h2>可选开课</h2><span>剩余容量实时更新</span></div>'
        + (available.length ? available.map(function (o) {
          const c = DB.offeringCourse(o);
          const stats = DB.offeringStats(o.id);
          return '<div class="vc-strip tone-' + c.tone + '"><div><span class="code">' + c.code + '</span><span class="name">' + esc(c.name) + '</span></div>'
            + '<div class="sub">' + esc(DB.offeringTeacher(o)) + ' · ' + c.credit + ' 学分</div>'
            + '<div>' + meter(stats.pct) + '<div class="sub">' + stats.enrolled + ' / ' + o.capacity + ' 人</div></div>'
            + '<div class="right">' + (stats.full
              ? '<span class="vc-pill danger">已满</span>'
              : '<button class="vc-btn indigo sm" data-act="enroll" data-id="' + o.id + '">选课</button>') + '</div></div>';
        }).join('') : '<div class="vc-empty">暂无可选开课</div>')
      + '</section>'
      + '<section class="vc-group"><div class="vc-group-head"><h2>历史选课</h2><span>已结课</span></div>'
        + '<div class="vc-panel"><div class="vc-table-wrap"><table class="vc-table"><thead><tr>'
          + '<th>课程</th><th style="width:160px">学期</th><th style="width:110px">教师</th><th style="width:70px">学分</th><th style="width:100px">成绩</th>'
        + '</tr></thead><tbody>'
        + (history.length ? history.map(function (e) {
          const o = DB.offeringById(e.offeringId);
          const c = DB.offeringCourse(o);
          return '<tr><td><b style="font-weight:500">' + esc(c.name) + '</b></td><td class="num">' + o.term + '</td>'
            + '<td>' + esc(DB.offeringTeacher(o)) + '</td><td class="num">' + c.credit + '</td><td>' + scorePill(e.score) + '</td></tr>';
        }).join('') : '<tr><td colspan="5"><div class="vc-empty">暂无历史选课</div></td></tr>')
        + '</tbody></table></div></div></section>';
  };

  C.myGrades = function (state, user) {
    const mine = DB.enrollmentsOfStudent(user.studentId);
    const scored = mine.filter(function (e) { return e.score !== null; });
    const avg = DB.studentAverage(user.studentId);
    const best = scored.length ? Math.max.apply(null, scored.map(function (e) { return e.score; })) : null;
    return head('我的成绩', '只展示本人成绩 · 待录入表示教师尚未提交')
      + '<div class="vc-grade-hero">'
        + '<div class="vc-avg"><span>已出分平均</span><b>' + (avg === null ? '—' : avg) + '</b><em>共 ' + scored.length + ' 门已出分 · 最高 ' + (best === null ? '—' : best) + '</em></div>'
        + '<div class="vc-band">'
        + mine.map(function (e) {
          const o = DB.offeringById(e.offeringId);
          const c = DB.offeringCourse(o);
          return '<div class="vc-band-row"><div><div class="nm"><span>' + esc(c.name) + '</span><span>' + o.term.slice(0, 4) + '</span></div>'
            + '<div class="vc-score-bar"><i class="' + DB.scoreBand(e.score) + '" style="width:' + (e.score === null ? 0 : e.score) + '%"></i></div></div>'
            + '<div class="sc">' + (e.score === null ? '<span class="vc-pill warn">待录入</span>' : e.score) + '</div></div>';
        }).join('')
        + '</div>'
      + '</div>'
      + '<div class="vc-panel"><div class="vc-table-wrap"><table class="vc-table"><thead><tr>'
        + '<th>课程</th><th style="width:160px">学期</th><th style="width:110px">教师</th><th style="width:70px">学分</th><th style="width:100px">成绩</th>'
      + '</tr></thead><tbody>'
      + mine.map(function (e) {
        const o = DB.offeringById(e.offeringId);
        const c = DB.offeringCourse(o);
        return '<tr><td><b style="font-weight:500">' + esc(c.name) + '</b></td><td class="num">' + o.term + '</td>'
          + '<td>' + esc(DB.offeringTeacher(o)) + '</td><td class="num">' + c.credit + '</td><td>' + scorePill(e.score) + '</td></tr>';
      }).join('')
      + '</tbody></table></div></div>';
  };
})();
