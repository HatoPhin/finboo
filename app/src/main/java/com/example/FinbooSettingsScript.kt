package com.example

object FinbooSettingsScript {

    val SETTINGS_HUB_SCRIPT: String = """
        (function() {
          if (window.__finbooSettingsHubReady) {
            var attachExisting = function() {
              if (typeof window.__finbooAttachAndroidPanels === 'function') {
                window.__finbooAttachAndroidPanels();
              } else {
                var np = document.getElementById('finboo-android-notify-panel');
                var npPage = document.querySelector('#fb-as-subpage .fb-as-page[data-cat="notifications"]');
                var wp = document.getElementById('finboo-web-notify-panel');
                if (np && npPage) {
                  if (wp) {
                    var ww = wp.closest('.fb-as-slot-card');
                    if (ww) ww.style.display = 'none'; else wp.style.display = 'none';
                  }
                  if (!npPage.contains(np)) {
                    var nw = document.createElement('div');
                    nw.className = 'fb-as-slot-card';
                    nw.appendChild(np);
                    npPage.appendChild(nw);
                  }
                }
                var ep = document.getElementById('finboo-edition-panel');
                var epPage = document.querySelector('#fb-as-subpage .fb-as-page[data-cat="about"]');
                var wa = document.getElementById('fb-as-web-about');
                if (ep && epPage) {
                  if (wa) wa.style.display = 'none';
                  if (!epPage.contains(ep)) {
                    var ew = document.createElement('div');
                    ew.className = 'fb-as-slot-card';
                    ew.appendChild(ep);
                    epPage.appendChild(ew);
                  }
                }
              }
              if (typeof window.__finbooUpdateNotifyUi === 'function' && !window.__finbooUpdateNotifyUi.__fbAsWrapped) {
                var _origN = window.__finbooUpdateNotifyUi;
                var _wrappedN = function() {
                  _origN.apply(this, arguments);
                  if (typeof window.__finbooUpdateSettingsSummaries === 'function') {
                    window.__finbooUpdateSettingsSummaries();
                  }
                };
                _wrappedN.__fbAsWrapped = true;
                window.__finbooUpdateNotifyUi = _wrappedN;
              }
              if (typeof window.__finbooUpdateSettingsSummaries === 'function') {
                window.__finbooUpdateSettingsSummaries();
              }
            };
            attachExisting();
            setTimeout(attachExisting, 150);
            setTimeout(attachExisting, 700);
            return;
          }
          window.__finbooSettingsHubReady = true;

          // ===== Theme-Adaptive Android Settings Styles =====
          function injectSettingsStyles() {
            if (document.getElementById('fb-android-settings-style')) return;
            var css = document.createElement('style');
            css.id = 'fb-android-settings-style';
            css.textContent = [
              '/* Android Settings Hub Layout */',
              '#fb-as-hub { display:flex; flex-direction:column; gap:14px; }',
              '#fb-as-search-wrap { position:relative; display:flex; align-items:center; }',
              '#fb-as-search-wrap svg { position:absolute; left:14px; width:18px; height:18px; color:var(--text3); pointer-events:none; }',
              '#fb-as-search { width:100%; min-height:48px; padding:12px 42px 12px 44px; font-size:14px; border-radius:999px; background:var(--card); border:1px solid var(--border2, var(--border)); color:var(--text); outline:none; transition:border-color .18s, box-shadow .18s; }',
              '#fb-as-search:focus { border-color:var(--primary); }',
              '#fb-as-search-clear { position:absolute; right:4px; min-width:44px; min-height:44px; border:none; background:none; color:var(--text3); font-size:18px; cursor:pointer; display:none; align-items:center; justify-content:center; border-radius:999px; }',
              '#fb-as-groups { display:flex; flex-direction:column; gap:14px; }',
              '.fb-as-section-label { font-size:11px; font-weight:700; letter-spacing:.06em; color:var(--text3); padding:0 6px; margin-bottom:-6px; }',
              '.fb-as-group { background:var(--card); border:1px solid var(--border); border-radius:20px; overflow:hidden; }',
              '.fb-as-row { width:100%; min-height:68px; display:flex; align-items:center; gap:14px; padding:12px 16px; background:transparent; border:none; text-align:left; cursor:pointer; color:var(--text); transition:background .15s; position:relative; }',
              '.fb-as-row + .fb-as-row::before { content:""; position:absolute; top:0; left:70px; right:16px; height:1px; background:var(--border2, var(--border)); opacity:.75; }',
              '.fb-as-row:active { background:var(--card2); }',
              '.fb-as-ico { width:40px; height:40px; border-radius:14px; display:flex; align-items:center; justify-content:center; flex:none; background:var(--primary-light); color:var(--primary); transition:transform .15s; }',
              '.fb-as-ico svg { width:20px; height:20px; }',
              '.fb-as-ico-accent { background:var(--primary-light); color:var(--primary); }',
              '.fb-as-ico-green { background:var(--green-light); color:var(--green); }',
              '.fb-as-ico-amber { background:var(--amber-light); color:var(--amber); }',
              '.fb-as-ico-red { background:var(--red-light); color:var(--red); }',
              '.fb-as-ico-neutral { background:var(--card2); color:var(--text); }',
              '.fb-as-body { flex:1; min-width:0; display:flex; flex-direction:column; gap:2px; }',
              '.fb-as-title { font-size:14.5px; font-weight:700; color:var(--text); line-height:1.3; }',
              '.fb-as-sub { font-size:12px; color:var(--text3); line-height:1.4; white-space:nowrap; overflow:hidden; text-overflow:ellipsis; }',
              '.fb-as-badge { font-size:10.5px; font-weight:700; padding:3px 9px; border-radius:999px; background:var(--card2); color:var(--text2); flex:none; }',
              '.fb-as-badge-on { background:var(--primary-light); color:var(--primary); }',
              '.fb-as-chev { color:var(--text3); flex:none; width:18px; height:18px; }',
              '.fb-as-empty { display:none; padding:28px 16px; text-align:center; color:var(--text3); font-size:13px; background:var(--card); border:1px dashed var(--border); border-radius:18px; }',
              '',
              '/* Sub-page view */',
              '#fb-as-subpage { display:none; flex-direction:column; gap:14px; animation:fbAsFadeIn .18s ease-out; }',
              '#fb-as-subpage.open { display:flex; }',
              '#fb-as-main.hidden { display:none; }',
              '@keyframes fbAsFadeIn { from { opacity:0; transform:translateY(6px); } to { opacity:1; transform:translateY(0); } }',
              '.fb-as-subhdr { position:sticky; top:0; z-index:12; display:flex; align-items:center; gap:6px; padding:8px 8px 10px; margin:0 -4px; background:var(--hdr-glass, var(--bg)); backdrop-filter:blur(12px); -webkit-backdrop-filter:blur(12px); border-bottom:1px solid var(--border2, var(--border)); }',
              '.fb-as-back { min-width:48px; min-height:48px; display:flex; align-items:center; justify-content:center; border:none; border-radius:999px; background:transparent; color:var(--text); cursor:pointer; }',
              '.fb-as-back:active { background:var(--card2); }',
              '.fb-as-back svg { width:22px; height:22px; }',
              '.fb-as-subhdr-text { flex:1; min-width:0; }',
              '.fb-as-subhdr-title { font-size:17px; font-weight:800; color:var(--text); line-height:1.25; }',
              '.fb-as-subhdr-desc { font-size:11px; color:var(--text3); margin-top:1px; }',
              '.fb-as-page { display:none; flex-direction:column; gap:14px; }',
              '.fb-as-page.active { display:flex; }',
              '.fb-as-slot-card { background:var(--card); border:1px solid var(--border); border-radius:18px; padding:16px; }',
              '.fb-as-slot-card > div[style*="border-top"] { border-top:none!important; padding-top:0!important; }',
              '.fb-as-slot-card .card { border:none!important; box-shadow:none!important; padding:0!important; background:transparent!important; margin:0!important; border-radius:0!important; }',
              '.fb-as-page #finboo-android-notify-panel { margin-bottom:0!important; }',
              '.fb-as-page #finboo-edition-panel { padding:16px!important; }',
              '.fb-as-quick-list { background:var(--card); border:1px solid var(--border); border-radius:18px; overflow:hidden; }',
              '.fb-as-toggle { width:46px; height:26px; border-radius:999px; background:var(--card2); border:1.5px solid var(--border); position:relative; flex:none; transition:background .18s, border-color .18s; }',
              '.fb-as-toggle::after { content:""; position:absolute; top:2px; left:2px; width:19px; height:19px; border-radius:50%; background:var(--text3); transition:transform .18s, background .18s; }',
              '.fb-as-toggle.on { background:var(--primary); border-color:var(--primary); }',
              '.fb-as-toggle.on::after { transform:translateX(20px); background:var(--primary-text); }',
              '.fb-as-danger-card { border-color:var(--red)!important; }',
              '.fb-as-danger-card details { border-top:none!important; padding-top:0!important; }',
              '.fb-as-danger-card summary { font-size:13px; font-weight:700; color:var(--red); cursor:pointer; min-height:44px; display:flex; align-items:center; }',
              '.fb-as-hidden-origin { display:none!important; }',
              '',
              '/* Theme: mono (みんなの銀行ライク) */',
              'body[data-theme="mono"] .fb-as-group,',
              'body[data-theme="mono"] .fb-as-slot-card,',
              'body[data-theme="mono"] .fb-as-quick-list { border-radius:8px; border-color:var(--border); box-shadow:none; }',
              'body[data-theme="mono"] #fb-as-search { border-radius:8px; border-color:var(--border); }',
              'body[data-theme="mono"] .fb-as-ico { border-radius:8px; background:var(--card2); color:var(--text); border:1px solid var(--border2); }',
              'body[data-theme="mono"] .fb-as-section-label { font-weight:800; color:var(--text2); text-transform:uppercase; }',
              '',
              '/* Theme: nothing (Nothing OS ライク) */',
              'body[data-theme="nothing"] .fb-as-group,',
              'body[data-theme="nothing"] .fb-as-slot-card,',
              'body[data-theme="nothing"] .fb-as-quick-list { border-radius:18px; border:1px solid var(--border); background:var(--card); }',
              'body[data-theme="nothing"] #fb-as-search { border-radius:14px; border:1px solid var(--border); font-family:"Space Mono","Figtree","Noto Sans JP",monospace; font-size:12.5px; }',
              'body[data-theme="nothing"] .fb-as-ico { border-radius:50%; background:var(--card2); color:var(--text); border:1px solid var(--border2); }',
              'body[data-theme="nothing"] .fb-as-ico-accent,',
              'body[data-theme="nothing"] .fb-as-ico-red { background:#d71921; color:#ffffff; border-color:#d71921; }',
              'body[data-theme="nothing"] .fb-as-section-label { font-family:"Space Mono","DotGothic16",monospace; letter-spacing:.12em; color:#d71921; }',
              'body[data-theme="nothing"] .fb-as-subhdr-title { font-family:"Space Mono","DotGothic16","Noto Sans JP",monospace; letter-spacing:.03em; }',
              'body[data-theme="nothing"] .fb-as-badge-on { background:#d71921; color:#ffffff; }',
              'body[data-theme="nothing"] .fb-as-toggle.on { background:#d71921; border-color:#d71921; }',
              'body[data-theme="nothing"] .fb-as-toggle.on::after { background:#ffffff; }',
              '',
              '/* Theme: paytent (Paytent ライク) */',
              'body[data-theme="paytent"] .fb-as-group,',
              'body[data-theme="paytent"] .fb-as-slot-card,',
              'body[data-theme="paytent"] .fb-as-quick-list { border-radius:24px; border:1px solid var(--border); box-shadow:none; }',
              'body[data-theme="paytent"] #fb-as-search { border-radius:999px; border:1px solid var(--border); background:var(--card); }',
              'body[data-theme="paytent"] .fb-as-ico { border-radius:999px; background:#111111; color:#ffffff; }',
              'body[data-theme="paytent"].dark .fb-as-ico { background:#f5f5f3; color:#111111; }',
              'body[data-theme="paytent"] .fb-as-ico-accent { background:#fc4c02; color:#ffffff; }',
              'body[data-theme="paytent"] .fb-as-ico-green { background:#22a55b; color:#ffffff; }',
              'body[data-theme="paytent"] .fb-as-ico-amber { background:#fc4c02; color:#ffffff; }',
              'body[data-theme="paytent"] .fb-as-badge-on { background:rgba(252,76,2,.14); color:#fc4c02; }',
              'body[data-theme="paytent"] .fb-as-toggle.on { background:#fc4c02; border-color:#fc4c02; }',
              'body[data-theme="paytent"] .fb-as-toggle.on::after { background:#ffffff; }'
            ].join('\n');
            document.head.appendChild(css);
          }

          var ICONS = {
            palette: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="13.5" cy="6.5" r=".5" fill="currentColor"/><circle cx="17.5" cy="10.5" r=".5" fill="currentColor"/><circle cx="8.5" cy="7.5" r=".5" fill="currentColor"/><circle cx="6.5" cy="12.5" r=".5" fill="currentColor"/><path d="M12 2C6.5 2 2 6.5 2 12s4.5 10 10 10c.926 0 1.648-.746 1.648-1.688 0-.437-.18-.835-.437-1.125-.29-.289-.438-.652-.438-1.125a1.64 1.64 0 0 1 1.668-1.668h1.996c3.051 0 5.555-2.503 5.555-5.554C21.965 6.012 17.461 2 12 2z"/></svg>',
            bell: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.73 21a2 2 0 0 1-3.46 0"/></svg>',
            wallet: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 12V7H5a2 2 0 0 1 0-4h14v4"/><path d="M3 5v14a2 2 0 0 0 2 2h16v-5"/><path d="M18 12a2 2 0 0 0 0 4h4v-4Z"/></svg>',
            spark: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 2l2.4 7.4H22l-6.2 4.5 2.4 7.4L12 17l-6.2 4.3 2.4-7.4L2 9.4h7.6z"/></svg>',
            grid: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/><rect x="3" y="14" width="7" height="7" rx="1"/><rect x="14" y="14" width="7" height="7" rx="1"/></svg>',
            cloud: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M17.5 19H9a7 7 0 1 1 6.71-9h1.79a4.5 4.5 0 1 1 0 9Z"/></svg>',
            shield: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/></svg>',
            moon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/></svg>',
            bank: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="3" y1="22" x2="21" y2="22"/><line x1="6" y1="18" x2="6" y2="11"/><line x1="10" y1="18" x2="10" y2="11"/><line x1="14" y1="18" x2="14" y2="11"/><line x1="18" y1="18" x2="18" y2="11"/><polygon points="12 2 20 7 4 7"/></svg>',
            chart: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M3 3v18h18"/><path d="M18 17V9"/><path d="M13 17V5"/><path d="M8 17v-3"/></svg>',
            search: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>',
            back: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><polyline points="15 18 9 12 15 6"/></svg>',
            chev: '<svg class="fb-as-chev" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="9 18 15 12 9 6"/></svg>'
          };

          var CATEGORIES = [
            {
              group: 'アプリと表示',
              items: [
                {
                  id: 'appearance',
                  title: '外観・ウィジェット',
                  desc: 'テーマ・ダークモード・ホーム画面ウィジェット',
                  icon: 'palette',
                  icoClass: 'fb-as-ico-accent',
                  keywords: 'デザイン テーマ モノ Nothing Paytent ダーク ライト ウィジェット Google Health アニメーション 外観 色'
                },
                {
                  id: 'notifications',
                  title: '通知',
                  desc: 'カード請求・引き落としの自動プッシュ通知',
                  icon: 'bell',
                  icoClass: 'fb-as-ico-red',
                  keywords: 'プッシュ 通知 自動 12:00 権限 テスト 請求 確定 引き落とし'
                }
              ]
            },
            {
              group: '家計とカード',
              items: [
                {
                  id: 'finance',
                  title: '家計・口座・固定費',
                  desc: '予算・銀行／証券口座・固定費・カード引き落とし',
                  icon: 'wallet',
                  icoClass: 'fb-as-ico-green',
                  keywords: '予算 銀行 口座 証券 給料 固定費 自動追加 クレジットカード 締め日 引き落とし日'
                },
                {
                  id: 'points',
                  title: 'ポイント・還元率・特典',
                  desc: '還元プログラム・提示ポイント・特約店ルール',
                  icon: 'spark',
                  icoClass: 'fb-as-ico-amber',
                  keywords: 'ポイント 還元率 三井住友 Olive セブン PayPay 楽天ペイ JCB 優待店 キャンペーン 特典'
                },
                {
                  id: 'manage',
                  title: 'カテゴリ・決済手段・アイコン',
                  desc: 'カテゴリ・決済手段・チャージペア・ブランド画像',
                  icon: 'grid',
                  icoClass: 'fb-as-ico-neutral',
                  keywords: 'カテゴリ 小カテゴリ 決済手段 チャージペア ブランド ロゴ 利用先 アイコン VISA Mastercard'
                }
              ]
            },
            {
              group: 'データとアプリ情報',
              items: [
                {
                  id: 'data',
                  title: 'データ・同期・バックアップ',
                  desc: 'CSV取込・クラウド同期・PDF出力・JSON復元・初期化',
                  icon: 'cloud',
                  icoClass: 'fb-as-ico-accent',
                  keywords: 'CSV スプレッドシート 同期 重複 Supabase Google バックアップ JSON 復元 PDF 初期化 リセット'
                },
                {
                  id: 'about',
                  title: 'エディション・アプリ情報',
                  desc: '一般公開版／管理者版・管理者PIN・権利表記',
                  icon: 'shield',
                  icoClass: 'fb-as-ico-neutral',
                  keywords: 'エディション 一般公開 管理者 PIN パスワード 著作権 商標 免責 OSS ライセンス アプリ情報'
                }
              ]
            }
          ];

          var activeCatId = null;
          var isBuilt = false;

          function findDirectChildOf(container, innerEl) {
            if (!container || !innerEl) return null;
            var cur = innerEl;
            while (cur && cur.parentElement && cur.parentElement !== container) {
              cur = cur.parentElement;
            }
            return (cur && cur.parentElement === container) ? cur : null;
          }

          function wrapInSlotCard(page, el, extraClass) {
            if (!page || !el) return null;
            var wrap = document.createElement('div');
            wrap.className = 'fb-as-slot-card' + (extraClass ? (' ' + extraClass) : '');
            wrap.appendChild(el);
            page.appendChild(wrap);
            return wrap;
          }

          function createActionRow(iconName, icoClass, title, sub, onClick) {
            var btn = document.createElement('button');
            btn.type = 'button';
            btn.className = 'fb-as-row';
            btn.innerHTML =
              '<span class="fb-as-ico ' + (icoClass || '') + '">' + (ICONS[iconName] || '') + '</span>' +
              '<span class="fb-as-body">' +
                '<span class="fb-as-title">' + title + '</span>' +
                '<span class="fb-as-sub">' + sub + '</span>' +
              '</span>' +
              ICONS.chev;
            btn.addEventListener('click', onClick);
            return btn;
          }

          function createDarkModeRow() {
            var btn = document.createElement('button');
            btn.type = 'button';
            btn.id = 'fb-as-dark-row';
            btn.className = 'fb-as-row';
            btn.innerHTML =
              '<span class="fb-as-ico fb-as-ico-neutral">' + ICONS.moon + '</span>' +
              '<span class="fb-as-body">' +
                '<span class="fb-as-title">ダークモード</span>' +
                '<span id="fb-as-dark-sub" class="fb-as-sub">画面の明るさを切り替え</span>' +
              '</span>' +
              '<span id="fb-as-dark-toggle" class="fb-as-toggle" aria-hidden="true"></span>';
            btn.addEventListener('click', function() {
              var hdrBtn = document.getElementById('btn-dark');
              if (hdrBtn) hdrBtn.click();
              setTimeout(updateSummaries, 60);
            });
            return btn;
          }

          function openCategory(catId) {
            var mainEl = document.getElementById('fb-as-main');
            var subEl = document.getElementById('fb-as-subpage');
            if (!mainEl || !subEl) return;

            var meta = null;
            CATEGORIES.forEach(function(g) {
              g.items.forEach(function(it) { if (it.id === catId) meta = it; });
            });
            if (!meta) return;

            activeCatId = catId;
            mainEl.classList.add('hidden');
            subEl.classList.add('open');
            subEl.querySelectorAll('.fb-as-page').forEach(function(p) {
              p.classList.toggle('active', p.getAttribute('data-cat') === catId);
            });
            var titleEl = document.getElementById('fb-as-subhdr-title');
            var descEl = document.getElementById('fb-as-subhdr-desc');
            if (titleEl) titleEl.textContent = meta.title;
            if (descEl) descEl.textContent = meta.desc;

            // Hide big hero while inside a sub-page for crisp Android Settings feel
            var hero = document.querySelector('#pane-sync .mn-tab-hero');
            if (hero) hero.style.display = 'none';

            if (catId === 'appearance' && typeof window.applyTheme === 'function') {
              try {
                var t = (typeof S !== 'undefined' && S.theme) ? S.theme : 'mono';
                if (typeof renderThemePicker === 'function') renderThemePicker();
                else if (document.getElementById('theme-picker-grid') && !document.getElementById('theme-picker-grid').children.length) {
                  window.applyTheme(t);
                }
              } catch (_) {}
            }
            if (catId === 'notifications' && typeof window.__finbooUpdateNotifyUi === 'function') {
              try { window.__finbooUpdateNotifyUi(); } catch (_) {}
            }
            updateSummaries();
            try { window.scrollTo({ top: 0, behavior: 'smooth' }); } catch (_) { window.scrollTo(0, 0); }
          }

          function closeSubpage() {
            var mainEl = document.getElementById('fb-as-main');
            var subEl = document.getElementById('fb-as-subpage');
            if (!mainEl || !subEl) return;
            activeCatId = null;
            subEl.classList.remove('open');
            mainEl.classList.remove('hidden');
            var hero = document.querySelector('#pane-sync .mn-tab-hero');
            if (hero) hero.style.display = '';
            updateSummaries();
            try { window.scrollTo({ top: 0, behavior: 'smooth' }); } catch (_) { window.scrollTo(0, 0); }
          }

          window.__finbooOpenSettingsCategory = function(catId) {
            if (!isBuilt) buildSettingsHub();
            if (typeof window.switchTab === 'function') window.switchTab('sync');
            openCategory(catId);
          };

          window.__finbooSettingsBack = function() {
            var pane = document.getElementById('pane-sync');
            if (pane && pane.classList.contains('active') && activeCatId) {
              closeSubpage();
              return 'subpage';
            }
            return 'none';
          };

          function updateSummaries() {
            var curTheme = (document.body && document.body.getAttribute('data-theme')) ||
              ((typeof S !== 'undefined' && S.theme) ? S.theme : 'mono');
            var isDark = !!(document.body && document.body.classList.contains('dark'));
            var themeLabels = {
              mono: 'みんなの銀行ライク',
              nothing: 'Nothing OS ライク',
              paytent: 'Paytent ライク'
            };
            var wMode = 'health';
            try {
              if (window.AndroidBridge && window.AndroidBridge.getWidgetThemeMode) {
                wMode = window.AndroidBridge.getWidgetThemeMode();
              }
            } catch (_) {}
            var wLabel = wMode === 'sync' ? 'テーマ連動' : 'Google Health風';

            var setSub = function(id, text, badgeText, badgeOn) {
              var el = document.getElementById('fb-as-sub-' + id);
              if (el) el.textContent = text;
              var b = document.getElementById('fb-as-badge-' + id);
              if (b) {
                if (badgeText) {
                  b.style.display = '';
                  b.textContent = badgeText;
                  b.classList.toggle('fb-as-badge-on', !!badgeOn);
                } else {
                  b.style.display = 'none';
                }
              }
            };

            setSub('appearance', (themeLabels[curTheme] || curTheme) + '・' + (isDark ? 'ダーク' : 'ライト') + '・ウィジェット: ' + wLabel, null, false);

            var perm = (typeof Notification !== 'undefined') ? Notification.permission : 'default';
            var flagOn = localStorage.getItem('finboo_card_notify_enabled_v1') === '1' ||
              localStorage.getItem('finboo_card_notifications_enabled_v1') === '1';
            var notifyOn = flagOn && perm === 'granted';
            var schedCount = 0;
            try {
              if (window.AndroidBridge && window.AndroidBridge.getScheduledNotificationCount) {
                schedCount = window.AndroidBridge.getScheduledNotificationCount();
              }
            } catch (_) {}
            setSub(
              'notifications',
              notifyOn ? ('毎日12:00自動通知（予約中 ' + schedCount + '件）') : (perm === 'denied' ? '端末設定で通知がオフです' : '自動通知は停止中'),
              notifyOn ? 'ON' : 'OFF',
              notifyOn
            );

            var cardCount = 0, fcCount = 0, accCount = 0;
            try {
              if (typeof S !== 'undefined') {
                cardCount = (S.cardSettings || []).length;
                fcCount = (S.fixedCosts || []).length;
                accCount = (S.bankAccounts || []).length;
              }
            } catch (_) {}
            setSub('finance', '口座 ' + accCount + '件・固定費 ' + fcCount + '件・カード ' + cardCount + '件', null, false);

            var isPublic = window.__finbooEdition === 'public';
            setSub('points', isPublic ? '還元プログラム・提示ポイント・楽天ペイ' : 'Olive・PayPay・楽天ペイ・JCB特約店', null, false);

            var catCount = 0, mtdCount = 0;
            try {
              if (typeof S !== 'undefined') {
                catCount = (S.categories || []).length;
                mtdCount = (S.customMethods || []).length;
              }
            } catch (_) {}
            setSub('manage', 'カテゴリ・小カテゴリ・決済手段・アイコン管理', null, false);
            setSub('data', isPublic ? 'CSV取込・重複チェック・JSON・PDF・初期化' : 'CSV・Supabase同期・バックアップ・PDF・初期化', null, false);
            setSub('about', isPublic ? '一般公開版（端末内保存）' : '管理者版（自分専用）', isPublic ? '公開版' : '管理者', !isPublic);

            // Sync dark mode toggle row inside Appearance sub-page
            var darkToggle = document.getElementById('fb-as-dark-toggle');
            var darkSub = document.getElementById('fb-as-dark-sub');
            if (darkToggle) darkToggle.classList.toggle('on', isDark);
            if (darkSub) darkSub.textContent = isDark ? '現在はダークテーマ' : '現在はライトテーマ';
          }
          window.__finbooUpdateSettingsSummaries = updateSummaries;

          function filterCategories(query) {
            var q = (query || '').trim().toLowerCase();
            var clearBtn = document.getElementById('fb-as-search-clear');
            if (clearBtn) clearBtn.style.display = q ? 'flex' : 'none';

            var totalShown = 0;
            document.querySelectorAll('#fb-as-groups .fb-as-group-wrap').forEach(function(gw) {
              var groupShown = 0;
              gw.querySelectorAll('.fb-as-row').forEach(function(row) {
                var hay = (row.getAttribute('data-search') || '').toLowerCase();
                var hit = !q || hay.indexOf(q) !== -1;
                row.style.display = hit ? '' : 'none';
                if (hit) { groupShown++; totalShown++; }
              });
              gw.style.display = groupShown > 0 ? '' : 'none';
            });
            var emptyEl = document.getElementById('fb-as-empty');
            if (emptyEl) emptyEl.style.display = (totalShown === 0) ? 'block' : 'none';
          }

          function buildSettingsHub() {
            var paneSync = document.getElementById('pane-sync');
            if (!paneSync || document.getElementById('fb-as-hub')) return;

            injectSettingsStyles();

            // Create Android Settings Hub shell right after hero
            var hub = document.createElement('div');
            hub.id = 'fb-as-hub';

            // Main category list view
            var mainView = document.createElement('div');
            mainView.id = 'fb-as-main';
            mainView.style.cssText = 'display:flex;flex-direction:column;gap:14px;';

            var searchWrap = document.createElement('div');
            searchWrap.id = 'fb-as-search-wrap';
            searchWrap.innerHTML =
              ICONS.search +
              '<input id="fb-as-search" type="search" placeholder="設定を検索（例: 通知・テーマ・固定費）" aria-label="設定を検索">' +
              '<button id="fb-as-search-clear" type="button" aria-label="検索をクリア">×</button>';
            mainView.appendChild(searchWrap);

            var groupsWrap = document.createElement('div');
            groupsWrap.id = 'fb-as-groups';
            CATEGORIES.forEach(function(group) {
              var gw = document.createElement('div');
              gw.className = 'fb-as-group-wrap';
              gw.style.cssText = 'display:flex;flex-direction:column;gap:8px;';

              var lbl = document.createElement('div');
              lbl.className = 'fb-as-section-label';
              lbl.textContent = group.group;
              gw.appendChild(lbl);

              var grpCard = document.createElement('div');
              grpCard.className = 'fb-as-group';
              group.items.forEach(function(item) {
                var row = document.createElement('button');
                row.type = 'button';
                row.className = 'fb-as-row';
                row.setAttribute('data-cat', item.id);
                row.setAttribute('data-search', item.title + ' ' + item.desc + ' ' + item.keywords);
                row.innerHTML =
                  '<span class="fb-as-ico ' + item.icoClass + '">' + ICONS[item.icon] + '</span>' +
                  '<span class="fb-as-body">' +
                    '<span class="fb-as-title">' + item.title + '</span>' +
                    '<span id="fb-as-sub-' + item.id + '" class="fb-as-sub">' + item.desc + '</span>' +
                  '</span>' +
                  '<span id="fb-as-badge-' + item.id + '" class="fb-as-badge" style="display:none;"></span>' +
                  ICONS.chev;
                row.addEventListener('click', function() { openCategory(item.id); });
                grpCard.appendChild(row);
              });
              gw.appendChild(grpCard);
              groupsWrap.appendChild(gw);
            });
            mainView.appendChild(groupsWrap);

            var emptyEl = document.createElement('div');
            emptyEl.id = 'fb-as-empty';
            emptyEl.textContent = '該当する設定が見つかりませんでした';
            mainView.appendChild(emptyEl);

            // Sub-page container
            var subView = document.createElement('div');
            subView.id = 'fb-as-subpage';
            subView.innerHTML =
              '<div class="fb-as-subhdr">' +
                '<button id="fb-as-back-btn" type="button" class="fb-as-back" aria-label="設定一覧に戻る">' + ICONS.back + '</button>' +
                '<div class="fb-as-subhdr-text">' +
                  '<div id="fb-as-subhdr-title" class="fb-as-subhdr-title"></div>' +
                  '<div id="fb-as-subhdr-desc" class="fb-as-subhdr-desc"></div>' +
                '</div>' +
              '</div>';

            var pages = {};
            CATEGORIES.forEach(function(g) {
              g.items.forEach(function(it) {
                var p = document.createElement('div');
                p.className = 'fb-as-page';
                p.setAttribute('data-cat', it.id);
                subView.appendChild(p);
                pages[it.id] = p;
              });
            });

            hub.appendChild(mainView);
            hub.appendChild(subView);

            var hero = paneSync.querySelector('.mn-tab-hero');
            if (hero) {
              var heroTitle = hero.querySelector('.mn-tab-hero-title');
              var heroSub = hero.querySelector('.mn-tab-hero-sub');
              if (heroTitle) heroTitle.textContent = '設定';
              if (heroSub) heroSub.textContent = '通知・デザイン・口座・同期をカテゴリ別に管理';
              hero.after(hub);
            } else {
              paneSync.prepend(hub);
            }

            // ===== Relocate ALL settings DOM nodes into their Android Settings categories =====

            // 1. Appearance & Widget (moved from #settings-modal-overlay)
            var themeSec = document.getElementById('theme-picker-section');
            if (themeSec) wrapInSlotCard(pages.appearance, themeSec);
            var darkCard = document.createElement('div');
            darkCard.className = 'fb-as-quick-list';
            darkCard.appendChild(createDarkModeRow());
            pages.appearance.appendChild(darkCard);

            // 2. Notifications (Android push notification panel moved here!)
            var notifyPanel = document.getElementById('finboo-android-notify-panel');
            if (notifyPanel) wrapInSlotCard(pages.notifications, notifyPanel);

            // 3. Budget, Accounts & Fixed Costs
            var quickFinance = document.createElement('div');
            quickFinance.className = 'fb-as-quick-list';
            quickFinance.appendChild(createActionRow('chart', 'fb-as-ico-green', '月の予算設定', '全体予算・カテゴリ別予算を編集', function() {
              if (typeof openBudgetModal === 'function') openBudgetModal();
            }));
            quickFinance.appendChild(createActionRow('bank', 'fb-as-ico-accent', '銀行口座・給料の管理', '残高入力・引き落とし口座・給料予定日', function() {
              if (typeof openBankModal === 'function') openBankModal();
            }));
            quickFinance.appendChild(createActionRow('wallet', 'fb-as-ico-neutral', '証券口座の管理', '投資評価額・元本の登録と更新', function() {
              if (typeof openBrokerModal === 'function') openBrokerModal();
            }));
            pages.finance.appendChild(quickFinance);

            var fixedCostCard = document.getElementById('sync-fixed-cost-card');
            if (fixedCostCard) wrapInSlotCard(pages.finance, fixedCostCard);
            var cardSettingList = document.getElementById('card-setting-list');
            var cardSettingCard = cardSettingList ? cardSettingList.closest('.card') : null;
            if (cardSettingCard) wrapInSlotCard(pages.finance, cardSettingCard);

            // 4. Points, Rates & Card Perks
            var ptSettings = document.getElementById('pt-settings');
            if (ptSettings) wrapInSlotCard(pages.points, ptSettings);

            // Locate big sync card before moving its inner sections
            var urlSyncInput = document.getElementById('url-sync');
            var bigSyncCard = urlSyncInput ? urlSyncInput.closest('.card') : null;

            var moveSyncSectionById = function(innerId, targetPage, extraClass) {
              var inner = document.getElementById(innerId);
              if (!inner || !bigSyncCard) return null;
              var sec = findDirectChildOf(bigSyncCard, inner);
              if (sec) return wrapInSlotCard(targetPage, sec, extraClass);
              return null;
            };

            moveSyncSectionById('store-point-list', pages.points);
            moveSyncSectionById('rpay-rate-month', pages.points);
            var jcbPartnerWrap = moveSyncSectionById('jcb-partner-list', pages.points, 'fb-as-pub-hide-jcb');
            var jcbCampWrap = moveSyncSectionById('jcb-campaign-joindate', pages.points, 'fb-as-pub-hide-jcb');

            // 5. Categories, Methods & Icons
            moveSyncSectionById('cat-list', pages.manage);
            moveSyncSectionById('minorcat-list', pages.manage);
            moveSyncSectionById('method-list', pages.manage);
            moveSyncSectionById('chargepair-list', pages.manage);
            moveSyncSectionById('point-logo-list', pages.manage);
            moveSyncSectionById('shop-logo-list', pages.manage);
            moveSyncSectionById('brand-list', pages.manage);

            // 6. Data, Sync & Backup
            var dashSyncInput = document.getElementById('url-dash');
            if (dashSyncInput) {
              var dashSyncSec = dashSyncInput.closest('section');
              if (dashSyncSec) {
                // Remove redundant "CSV取込・同期の画面を開く" button since we are already inside Settings
                dashSyncSec.querySelectorAll('button').forEach(function(b) {
                  if ((b.textContent || '').indexOf('CSV取込・同期の画面を開く') !== -1) {
                    b.style.display = 'none';
                  }
                });
                wrapInSlotCard(pages.data, dashSyncSec);
              }
            }

            if (bigSyncCard) {
              // Move remaining direct children (Google Sheets URL, CSV paste, drop zone, dup check, Supabase, backup, guide)
              var remaining = Array.prototype.slice.call(bigSyncCard.children);
              var syncTopWrap = document.createElement('div');
              syncTopWrap.className = 'fb-as-slot-card space-y-4';
              var hasTopContent = false;
              remaining.forEach(function(child) {
                if (child.querySelector && child.querySelector('#sb-status')) {
                  wrapInSlotCard(pages.data, child, 'fb-as-pub-hide-sb');
                } else if (child.querySelector && (child.querySelector('#csv-paste-area') || child.querySelector('#drop-zone') || child.querySelector('#sb-backups-list'))) {
                  wrapInSlotCard(pages.data, child);
                } else if (child.textContent && child.textContent.indexOf('重複') !== -1) {
                  wrapInSlotCard(pages.data, child);
                } else if (child.querySelector && child.querySelector('.grid.grid-cols-1.md\\:grid-cols-3')) {
                  wrapInSlotCard(pages.data, child);
                } else if (child.textContent && child.textContent.trim().length > 0) {
                  syncTopWrap.appendChild(child);
                  hasTopContent = true;
                }
              });
              if (hasTopContent) {
                pages.data.insertBefore(syncTopWrap, pages.data.firstChild);
              }
              bigSyncCard.classList.add('fb-as-hidden-origin');
            }

            var pdfBtn = document.getElementById('btn-pdf-sync');
            if (pdfBtn && pdfBtn.parentElement && pdfBtn.parentElement !== pages.data) {
              wrapInSlotCard(pages.data, pdfBtn.parentElement);
            }

            var resetBtn = document.getElementById('btn-reset');
            if (resetBtn) {
              var resetDetails = resetBtn.closest('details');
              if (resetDetails) wrapInSlotCard(pages.data, resetDetails, 'fb-as-danger-card');
            }

            // 7. Edition & App Info
            var editionPanel = document.getElementById('finboo-edition-panel');
            if (editionPanel) wrapInSlotCard(pages.about, editionPanel);

            // Hide empty origin settings modal redirect: clicking header gear jumps right to Settings tab
            var hdrSettingsBtn = document.getElementById('btn-settings');
            if (hdrSettingsBtn && !hdrSettingsBtn.__fbAsBound) {
              hdrSettingsBtn.__fbAsBound = true;
              hdrSettingsBtn.removeAttribute('onclick');
              hdrSettingsBtn.addEventListener('click', function(e) {
                e.preventDefault();
                if (typeof hideModal === 'function') {
                  try { hideModal('settings-modal-overlay'); } catch (_) {}
                }
                if (typeof window.switchTab === 'function') window.switchTab('sync');
                closeSubpage();
              });
            }

            // Wire search & back
            var searchInput = document.getElementById('fb-as-search');
            var clearBtn = document.getElementById('fb-as-search-clear');
            searchInput.addEventListener('input', function() { filterCategories(searchInput.value); });
            clearBtn.addEventListener('click', function() {
              searchInput.value = '';
              filterCategories('');
              searchInput.focus();
            });
            document.getElementById('fb-as-back-btn').addEventListener('click', closeSubpage);

            // Apply Public Edition visibility to newly wrapped JCB / Supabase cards
            syncEditionVisibility();
            updateSummaries();
            isBuilt = true;
          }

          function syncEditionVisibility() {
            var isPublic = (window.__finbooEdition === 'public');
            document.querySelectorAll('.fb-as-pub-hide-jcb, .fb-as-pub-hide-sb').forEach(function(el) {
              el.style.display = isPublic ? 'none' : '';
            });
          }

          // Re-sync visibility & summaries whenever edition or theme changes
          var origOnEdition = window.__finbooOnEditionChanged;
          window.__finbooOnEditionChanged = function(edition) {
            if (typeof origOnEdition === 'function') origOnEdition(edition);
            syncEditionVisibility();
            updateSummaries();
          };

            var origNotifyUi = window.__finbooUpdateNotifyUi;
          if (typeof origNotifyUi === 'function') {
            window.__finbooUpdateNotifyUi = function() {
              origNotifyUi.apply(this, arguments);
              updateSummaries();
            };
          }

          // Redirect any legacy showModal('settings-modal-overlay') call to the unified Settings tab
          if (typeof window.showModal === 'function' && !window.showModal.__fbAsWrapped) {
            var origShowModal = window.showModal;
            var wrappedShowModal = function(id) {
              if (id === 'settings-modal-overlay') {
                if (typeof window.switchTab === 'function') window.switchTab('sync');
                closeSubpage();
                return;
              }
              return origShowModal.apply(this, arguments);
            };
            wrappedShowModal.__fbAsWrapped = true;
            window.showModal = wrappedShowModal;
          }

          // Build after main bridge mounts notification, widget & edition panels
          setTimeout(function() {
            buildSettingsHub();
            // Guarantee panels mounted late also get relocated into their Settings categories
            setTimeout(function() {
              var notifyPanel = document.getElementById('finboo-android-notify-panel');
              var notifPage = document.querySelector('#fb-as-subpage .fb-as-page[data-cat="notifications"]');
              if (notifyPanel && notifPage && !notifPage.contains(notifyPanel)) {
                wrapInSlotCard(notifPage, notifyPanel);
              }
              var edPanel = document.getElementById('finboo-edition-panel');
              var aboutPage = document.querySelector('#fb-as-subpage .fb-as-page[data-cat="about"]');
              if (edPanel && aboutPage && !aboutPage.contains(edPanel)) {
                wrapInSlotCard(aboutPage, edPanel);
              }
              syncEditionVisibility();
              updateSummaries();
            }, 600);
          }, 120);

          if (document.body && typeof MutationObserver !== 'undefined') {
            new MutationObserver(function() {
              syncEditionVisibility();
              updateSummaries();
            }).observe(document.body, { attributes: true, attributeFilter: ['class', 'data-theme'] });
          }
        })();
    """.trimIndent()
}
