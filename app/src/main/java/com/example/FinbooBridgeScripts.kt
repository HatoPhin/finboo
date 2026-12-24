package com.example

object FinbooBridgeScripts {
    const val OAUTH_REDIRECT_URI = "finboo://auth-callback"

    val ANDROID_BRIDGE_SCRIPT: String = """
        (function() {
          if (window.__finbooAndroidBridgeReady) return;
          window.__finbooAndroidBridgeReady = true;

          // ===== 1. Theme Sync =====
          function reportTheme() {
            try {
              if (window.AndroidBridge && typeof window.AndroidBridge.onThemeChanged === 'function') {
                window.AndroidBridge.onThemeChanged(document.body && document.body.classList.contains('dark'));
              }
            } catch (_) {}
          }
          reportTheme();
          if (document.body && typeof MutationObserver !== 'undefined') {
            new MutationObserver(reportTheme).observe(document.body, { attributes: true, attributeFilter: ['class'] });
          }

          // ===== 2. Blob / Data URI Export via Android SAF =====
          function handleAnchorExport(anchor) {
            if (!anchor || !anchor.hasAttribute('download')) return false;
            var href = anchor.getAttribute('href') || anchor.href || '';
            if (!href || (!href.startsWith('blob:') && !href.startsWith('data:'))) return false;
            var fileName = anchor.getAttribute('download') || 'finboo_export';
            if (href.startsWith('data:')) {
              try {
                var mimeMatch = /^data:([^;,]+)/.exec(href);
                var mime = mimeMatch ? mimeMatch[1] : 'application/octet-stream';
                window.AndroidBridge.saveBase64File(href, mime, fileName);
                return true;
              } catch (_) { return false; }
            }
            fetch(href).then(function(res) { return res.blob(); }).then(function(blob) {
              var reader = new FileReader();
              reader.onloadend = function() {
                if (typeof reader.result === 'string' && window.AndroidBridge) {
                  window.AndroidBridge.saveBase64File(reader.result, blob.type || '', fileName);
                }
              };
              reader.readAsDataURL(blob);
            }).catch(function() {});
            return true;
          }
          var origClick = HTMLAnchorElement.prototype.click;
          HTMLAnchorElement.prototype.click = function() {
            if (handleAnchorExport(this)) return;
            return origClick.apply(this, arguments);
          };
          document.addEventListener('click', function(ev) {
            var target = ev.target && ev.target.closest ? ev.target.closest('a[download]') : null;
            if (target && handleAnchorExport(target)) ev.preventDefault();
          }, true);

          // ===== 3. Supabase Google OAuth via Chrome Custom Tabs + Deep Link =====
          window.sbLogin = async function() {
            try {
              if (window.__finbooEdition === 'public') {
                if (typeof toast === 'function') toast('一般公開版ではクラウド同期は無効です（端末内保存のみ）', 'info');
                return;
              }
              if (typeof sbClient === 'undefined' || !sbClient) {
                if (typeof toast === 'function') toast('Supabaseの初期化が完了していません', 'error');
                return;
              }
              var res = await sbClient.auth.signInWithOAuth({
                provider: 'google',
                options: { redirectTo: '$OAUTH_REDIRECT_URI', skipBrowserRedirect: true }
              });
              if (res && res.error) {
                if (typeof toast === 'function') toast('ログイン開始に失敗しました: ' + res.error.message, 'error');
                return;
              }
              var authUrl = res && res.data && res.data.url;
              if (authUrl && window.AndroidBridge && typeof window.AndroidBridge.openOAuthUrl === 'function') {
                window.AndroidBridge.openOAuthUrl(authUrl);
              }
            } catch (e) {
              if (typeof toast === 'function') toast('Googleログインを開始できませんでした', 'error');
            }
          };

          window.__finbooHandleAuthCallback = async function(callbackUrl) {
            try {
              if (window.__finbooEdition === 'public') return;
              if (typeof sbClient === 'undefined' || !sbClient) {
                setTimeout(function() { window.__finbooHandleAuthCallback(callbackUrl); }, 350);
                return;
              }
              var parsed = new URL(callbackUrl);
              var queryParams = new URLSearchParams(parsed.search || '');
              var hashParams = new URLSearchParams((parsed.hash || '').replace(/^#/, ''));
              var errDesc = queryParams.get('error_description') || hashParams.get('error_description')
                || queryParams.get('error') || hashParams.get('error');
              if (errDesc) {
                if (typeof toast === 'function') toast('ログインエラー: ' + errDesc, 'error');
                return;
              }
              var code = queryParams.get('code') || hashParams.get('code');
              var accessToken = hashParams.get('access_token') || queryParams.get('access_token');
              var refreshToken = hashParams.get('refresh_token') || queryParams.get('refresh_token');
              var result = null;
              if (code) result = await sbClient.auth.exchangeCodeForSession(code);
              else if (accessToken && refreshToken) {
                result = await sbClient.auth.setSession({ access_token: accessToken, refresh_token: refreshToken });
              }
              if (result && result.error) {
                if (typeof toast === 'function') toast('セッション復元エラー: ' + result.error.message, 'error');
                return;
              }
              var sessRes = await sbClient.auth.getSession();
              if (sessRes && sessRes.data && sessRes.data.session) {
                if (typeof sbUser !== 'undefined') sbUser = sessRes.data.session.user;
                if (typeof sbRenderStatus === 'function') sbRenderStatus();
                if (typeof sbStartRealtime === 'function') sbStartRealtime();
                if (typeof sbSyncDownAll === 'function') sbSyncDownAll();
                if (typeof toast === 'function') toast('Googleアカウントでログインしました', 'success');
              }
            } catch (e) {
              if (typeof toast === 'function') toast('ログイン処理中にエラーが発生しました', 'error');
            }
          };

          // ===== 4. Native Notifications + 60-Day WorkManager Background Schedule Sync =====
          var pendingPermResolvers = [];
          window.__finbooOnNotificationPermissionResult = function(status) {
            var resolved = status || 'denied';
            while (pendingPermResolvers.length > 0) {
              var fn = pendingPermResolvers.shift();
              try { fn(resolved); } catch (_) {}
            }
            if (typeof window.__finbooUpdateNotifyUi === 'function') {
              try { window.__finbooUpdateNotifyUi(); } catch (_) {}
            }
          };

          function collectUpcomingNotificationEvents(daysAhead) {
            var list = [];
            try {
              if (typeof finbooNotificationEvents !== 'function' || typeof finbooNotifyParts !== 'function') return list;
              var base = new Date();
              base.setHours(12, 0, 0, 0);
              var seen = {};
              for (var d = 0; d <= (daysAhead || 60); d++) {
                var target = new Date(base.getTime());
                target.setDate(base.getDate() + d);
                var evs = finbooNotificationEvents(target) || [];
                for (var i = 0; i < evs.length; i++) {
                  var ev = evs[i];
                  if (!ev || !ev.key || seen[ev.key]) continue;
                  seen[ev.key] = true;
                  var parts = finbooNotifyParts(ev);
                  list.push({
                    key: String(ev.key),
                    title: String(parts.title || 'Finboo'),
                    body: String(parts.body || ''),
                    date: String(ev.date || ''),
                    csId: String(ev.csId || '')
                  });
                }
              }
            } catch (_) {}
            return list;
          }

          window.__finbooSyncBackgroundNotifications = function() {
            try {
              if (!window.AndroidBridge || typeof window.AndroidBridge.syncNotificationSchedule !== 'function') return;
              var enabledKey = 'finboo_card_notify_enabled_v1';
              var legacyKey = 'finboo_card_notifications_enabled_v1';
              var enabled = (localStorage.getItem(enabledKey) === '1' || localStorage.getItem(legacyKey) === '1');
              var sentRaw = localStorage.getItem('finboo_card_notifications_sent_v1') || '{}';
              var events = enabled ? collectUpcomingNotificationEvents(60) : [];
              window.AndroidBridge.syncNotificationSchedule(JSON.stringify(events), enabled, sentRaw);
              var countEl = document.getElementById('finboo-notify-schedule-info');
              if (countEl) {
                var cnt = window.AndroidBridge.getScheduledNotificationCount ? window.AndroidBridge.getScheduledNotificationCount() : events.length;
                countEl.textContent = enabled
                  ? ('バックグラウンド自動通知: 有効（予約中 ' + cnt + ' 件 / 毎日12:00自動チェック）')
                  : 'バックグラウンド自動通知: 停止中';
              }
            } catch (_) {}
          };

          if (window.AndroidBridge && typeof window.AndroidBridge.showNativeNotification === 'function') {
            var AndroidNotification = function(title, options) {
              var opts = options || {};
              window.AndroidBridge.showNativeNotification(
                String(title || 'Finboo'),
                String(opts.body || ''),
                String(opts.tag || ''),
                (opts.data && opts.data.csId) ? String(opts.data.csId) : ''
              );
            };
            Object.defineProperty(AndroidNotification, 'permission', {
              get: function() {
                try { return window.AndroidBridge.getNotificationPermission() || 'default'; }
                catch (_) { return 'default'; }
              },
              configurable: true
            });
            AndroidNotification.requestPermission = function(cb) {
              return new Promise(function(resolve) {
                pendingPermResolvers.push(function(res) {
                  if (typeof cb === 'function') { try { cb(res); } catch (_) {} }
                  resolve(res);
                });
                try { window.AndroidBridge.requestNotificationPermission(); }
                catch (_) { window.__finbooOnNotificationPermissionResult('denied'); }
              });
            };
            try {
              Object.defineProperty(window, 'Notification', { value: AndroidNotification, writable: true, configurable: true });
            } catch (_) { window.Notification = AndroidNotification; }

            window.finbooShowNotification = async function(event) {
              var P = (typeof finbooNotifyParts === 'function') ? finbooNotifyParts(event) : { title: 'Finboo通知', body: '' };
              if (!document.hidden && typeof finbooShowBanner === 'function') {
                try { finbooShowBanner(event); } catch (_) {}
              }
              window.AndroidBridge.showNativeNotification(
                String(P.title || 'Finboo'),
                String(P.body || ''),
                'finboo-card-' + String(event && event.key ? event.key : Date.now()),
                String(event && event.csId ? event.csId : '')
              );
            };

            function mountAndroidNotificationPanel() {
              if (document.getElementById('finboo-android-notify-panel')) return;
              var section = document.getElementById('wallet-cards-section');
              if (!section) return;
              var panel = document.createElement('div');
              panel.id = 'finboo-android-notify-panel';
              panel.className = 'card';
              panel.style.cssText = 'padding:16px;margin-bottom:14px;font-size:12px;line-height:1.65;';
              panel.innerHTML =
                '<div style="display:flex;align-items:center;justify-content:space-between;gap:8px;margin-bottom:6px;">' +
                  '<strong style="font-size:13px;color:var(--text);">Android自動プッシュ通知（請求・引落）</strong>' +
                  '<span id="finboo-notify-badge" style="font-size:11px;font-weight:600;padding:2px 8px;border-radius:999px;background:var(--card2);color:var(--text3);">確認中</span>' +
                '</div>' +
                '<div style="color:var(--text2);margin-bottom:8px;">アプリを閉じていても、仮確定・請求確定・支払い完了の当日12:00頃にAndroidの通知として自動でお届けします。タップで対象カードの詳細が開きます。</div>' +
                '<div id="finboo-notify-schedule-info" style="font-size:11px;font-weight:600;color:var(--primary);margin-bottom:10px;"></div>' +
                '<div style="display:flex;flex-wrap:wrap;gap:8px;margin-bottom:8px;">' +
                  '<button type="button" class="btn btn-primary" id="finboo-notify-enable" style="font-size:12px;padding:7px 12px;">自動通知を有効化</button>' +
                  '<button type="button" class="btn btn-ghost" id="finboo-notify-disable" style="font-size:12px;padding:7px 12px;">停止する</button>' +
                  '<button type="button" class="btn btn-ghost" id="finboo-notify-preview" style="font-size:12px;padding:7px 12px;">テスト通知</button>' +
                '</div>' +
                '<div id="finboo-android-notify-status" role="status" style="font-size:11px;color:var(--text3);"></div>';
              section.before(panel);

              var updatePanelUi = function() {
                if (typeof finbooUpdateNotificationUI === 'function') {
                  try { finbooUpdateNotificationUI(); } catch (_) {}
                }
                var badge = document.getElementById('finboo-notify-badge');
                var statusEl = document.getElementById('finboo-android-notify-status');
                var perm = Notification.permission;
                var flagOn = (localStorage.getItem('finboo_card_notify_enabled_v1') === '1' || localStorage.getItem('finboo_card_notifications_enabled_v1') === '1');
                var enabled = flagOn && perm === 'granted';
                if (badge) {
                  badge.textContent = enabled ? '自動通知ON' : '停止中';
                  badge.style.background = enabled ? 'var(--primary-light)' : 'var(--card2)';
                  badge.style.color = enabled ? 'var(--primary)' : 'var(--text3)';
                }
                if (statusEl) {
                  statusEl.textContent = perm === 'denied'
                    ? '端末の通知権限がオフです。Androidの設定から通知を許可してください。'
                    : (enabled ? '自動通知は有効です。' : '自動通知は停止中です。');
                }
                window.__finbooSyncBackgroundNotifications();
              };
              window.__finbooUpdateNotifyUi = updatePanelUi;

              document.getElementById('finboo-notify-enable').addEventListener('click', async function() {
                var perm = await Notification.requestPermission();
                if (perm === 'granted') {
                  localStorage.setItem('finboo_card_notify_enabled_v1', '1');
                  localStorage.setItem('finboo_card_notifications_enabled_v1', '1');
                  if (typeof toast === 'function') toast('自動通知（毎日12:00）を有効にしました', 'success');
                } else {
                  if (typeof toast === 'function') toast('通知権限が許可されていません', 'error');
                }
                updatePanelUi();
                if (typeof finbooCheckNotifications === 'function') {
                  try { await finbooCheckNotifications(); } catch (_) {}
                }
              });

              document.getElementById('finboo-notify-disable').addEventListener('click', function() {
                localStorage.removeItem('finboo_card_notify_enabled_v1');
                localStorage.removeItem('finboo_card_notifications_enabled_v1');
                if (typeof toast === 'function') toast('自動通知を停止しました', 'info');
                updatePanelUi();
              });

              document.getElementById('finboo-notify-preview').addEventListener('click', async function() {
                var perm = Notification.permission;
                if (perm !== 'granted') {
                  perm = await Notification.requestPermission();
                  updatePanelUi();
                }
                if (perm !== 'granted') {
                  if (typeof toast === 'function') toast('テスト通知には通知権限の許可が必要です', 'error');
                  return;
                }
                var first = (typeof S !== 'undefined' && S.cardSettings)
                  ? S.cardSettings.find(function(cs) { return typeof isDebitMethod !== 'function' || !isDebitMethod(cs.method); })
                  : null;
                var ev = {
                  key: 'preview-' + Date.now(),
                  status: 'confirmed',
                  card: first ? first.method : (window.__finbooEdition === 'public' ? 'クレジットカードA' : 'Olive'),
                  csId: first ? first.id : '',
                  total: 48200,
                  date: (typeof finbooNotifyDay === 'function') ? finbooNotifyDay(new Date()) : ''
                };
                await window.finbooShowNotification(ev);
              });

              updatePanelUi();
              if (!window.__finbooNotifyTimer) {
                window.__finbooNotifyTimer = setInterval(function() {
                  window.__finbooSyncBackgroundNotifications();
                  try { if (typeof finbooCheckNotifications === 'function') finbooCheckNotifications(); } catch (_) {}
                }, 60000);
              }
            }

            // Re-sync schedule whenever user saves transactions/settings
            ['save', 'saveSettings'].forEach(function(fnName) {
              var orig = window[fnName];
              if (typeof orig === 'function' && !orig.__finbooWrapped) {
                var wrapped = function() {
                  var res = orig.apply(this, arguments);
                  setTimeout(function() { window.__finbooSyncBackgroundNotifications(); }, 250);
                  return res;
                };
                wrapped.__finbooWrapped = true;
                window[fnName] = wrapped;
              }
            });

            mountAndroidNotificationPanel();
            setTimeout(mountAndroidNotificationPanel, 800);
            setTimeout(function() { window.__finbooSyncBackgroundNotifications(); }, 1500);
          }

          // ===== 5. Edition System: Public (商標・著作権・プライバシー対応) vs Admin (自分専用) =====
          function getCurrentEdition() {
            try {
              return (window.AndroidBridge && window.AndroidBridge.getEdition) ? window.AndroidBridge.getEdition() : 'public';
            } catch (_) { return 'public'; }
          }

          function applyEditionRules(edition) {
            window.__finbooEdition = edition;
            var isPublic = (edition === 'public');

            var styleEl = document.getElementById('finboo-edition-style');
            if (!styleEl) {
              styleEl = document.createElement('style');
              styleEl.id = 'finboo-edition-style';
              document.head.appendChild(styleEl);
            }
            // Hide personal/third-party trademarked modules in Public Edition
            styleEl.textContent = isPublic ? (
              '.tab-campaign,[data-tab="campaign"],#pane-campaign,' +
              '#sb-login-btn,#sb-logout-btn,#sb-import-btn,#sb-backup-now-btn,#sb-backup-refresh-btn,' +
              '#ai-chat-open-btn,#bank-purpose-toggle,#rmobile-modal-overlay,' +
              '#jcb-partner-list,#new-jcb-partner-name,#new-jcb-partner-rate,#new-jcb-partner-from,#jcb-campaign-joindate,#jcb-campaign-cap,#jcb-campaign-status' +
              '{display:none!important;}'
            ) : '';

            // Neutralize personal Google Sheets URL & third-party issuer links in Public Edition
            document.querySelectorAll('a[href]').forEach(function(a) {
              var origHref = a.getAttribute('data-finboo-orig-href') || a.getAttribute('href') || '';
              if (!a.getAttribute('data-finboo-orig-href')) a.setAttribute('data-finboo-orig-href', origHref);
              if (origHref.indexOf('2PACX-1vRSzPLBhNYdED5Ly') !== -1 || origHref.indexOf('smbc-card.com') !== -1) {
                if (isPublic) {
                  a.setAttribute('href', '#');
                  a.style.pointerEvents = 'none';
                  a.style.opacity = '0.45';
                  if (origHref.indexOf('2PACX-') !== -1) a.textContent = '（管理者版のみ：自分のスプレッドシートURLを入力してください）';
                } else {
                  a.setAttribute('href', origHref);
                  a.style.pointerEvents = '';
                  a.style.opacity = '';
                  if (origHref.indexOf('2PACX-') !== -1) a.textContent = 'このリンクをタップ';
                }
              }
            });

            // Hide JCB / Rakuten Mobile / personal Supabase sync sections cleanly in Public Edition
            var paneSync = document.getElementById('pane-sync');
            if (paneSync) {
              paneSync.querySelectorAll('div').forEach(function(div) {
                var txt = (div.firstElementChild && div.firstElementChild.textContent) || '';
                if (div.parentElement && div.parentElement.classList.contains('card') &&
                    (txt.indexOf('JCBカードW') !== -1 || txt.indexOf('クラウド同期（Supabase）') !== -1)) {
                  if (isPublic) {
                    div.setAttribute('data-finboo-pub-hidden', '1');
                    div.style.display = 'none';
                  } else if (div.getAttribute('data-finboo-pub-hidden') === '1') {
                    div.style.display = '';
                  }
                }
              });
            }

            // Generalize university/personal subtitle in Custom tab for Public Edition
            var custSub = document.querySelector('#pane-custom .cust-hero-sub');
            if (custSub) {
              if (!custSub.getAttribute('data-orig')) custSub.setAttribute('data-orig', custSub.textContent);
              custSub.textContent = isPublic
                ? 'よく使うカテゴリ（例：ランチ・食費）の予算充足率と決済手段の割合を確認できます。'
                : custSub.getAttribute('data-orig');
            }

            // Generalize bank placeholder
            var bankInput = document.getElementById('bank-new-name');
            if (bankInput) {
              bankInput.placeholder = isPublic ? '口座名（例: メイン銀行）' : '口座名（例: 三井住友銀行）';
            }

            // Update card badge
            var badge = document.getElementById('finboo-edition-badge');
            if (badge) {
              badge.textContent = isPublic ? '一般公開版' : '管理者版（自分専用）';
              badge.style.background = isPublic ? 'var(--primary-light)' : 'var(--amber-light)';
              badge.style.color = isPublic ? 'var(--primary)' : 'var(--amber)';
            }
            var desc = document.getElementById('finboo-edition-desc');
            if (desc) {
              desc.innerHTML = isPublic
                ? '個人用リンク・特定企業のキャンペーンページ・カード番号ルールを除外し、この端末内のみで安全にデータを保存する一般公開向けの構成です。'
                : '自分専用のフル機能版です。個人用スプレッドシート連携・Supabaseクラウド同期・AI分析・各カード特約キャンペーンをすべて利用できます。';
            }
            var switchBtn = document.getElementById('finboo-edition-switch-btn');
            if (switchBtn) {
              switchBtn.textContent = isPublic ? '管理者版（自分専用）に切り替える' : '一般公開版に切り替える';
            }
            var pinRow = document.getElementById('finboo-admin-pin-row');
            if (pinRow) pinRow.style.display = isPublic ? 'none' : 'flex';
          }

          window.__finbooOnEditionChanged = function(edition) {
            applyEditionRules(edition);
            if (edition === 'public' && typeof switchTab === 'function' && window.switchTab._cur === 'campaign') {
              switchTab('dashboard');
            }
          };

          function mountEditionAndLegalPanel() {
            var paneSync = document.getElementById('pane-sync');
            if (!paneSync || document.getElementById('finboo-edition-panel')) return;

            var editionCard = document.createElement('div');
            editionCard.id = 'finboo-edition-panel';
            editionCard.className = 'card p-4';
            editionCard.style.cssText = 'font-size:12px;line-height:1.65;';
            editionCard.innerHTML =
              '<div style="display:flex;align-items:center;justify-content:space-between;gap:8px;margin-bottom:8px;">' +
                '<strong style="font-size:13px;color:var(--text);">エディション設定</strong>' +
                '<span id="finboo-edition-badge" style="font-size:11px;font-weight:700;padding:3px 10px;border-radius:999px;"></span>' +
              '</div>' +
              '<div id="finboo-edition-desc" style="color:var(--text2);font-size:11.5px;margin-bottom:12px;"></div>' +
              '<div style="display:flex;flex-wrap:wrap;gap:8px;align-items:center;">' +
                '<button type="button" class="btn btn-primary" id="finboo-edition-switch-btn" style="font-size:12px;padding:8px 14px;"></button>' +
              '</div>' +
              '<div id="finboo-admin-pin-row" style="display:none;gap:8px;align-items:center;flex-wrap:wrap;margin-top:10px;padding-top:10px;border-top:1px dashed var(--border);">' +
                '<input id="finboo-admin-pin-input" type="password" inputmode="numeric" placeholder="管理者PIN（任意・4桁以上）" style="flex:1;min-width:160px;padding:7px 10px;font-size:11.5px;border-radius:8px;background:var(--card2);border:1px solid var(--border);color:var(--text);">' +
                '<button type="button" class="btn btn-ghost" id="finboo-admin-pin-save" style="font-size:11px;padding:7px 12px;">PINを保存</button>' +
              '</div>' +
              '<div style="margin-top:14px;padding-top:12px;border-top:1px solid var(--border);font-size:10.5px;color:var(--text3);line-height:1.7;">' +
                '<strong style="color:var(--text2);">権利表記・免責事項（著作権・商標権・肖像権）</strong><br>' +
                '・本アプリ「Finboo」は独立した個人向け家計簿アプリであり、各銀行・クレジットカード会社・決済事業者・店舗とは提携・承認・後援関係にありません。<br>' +
                '・ユーザーが任意で入力したサービス名・企業名・商品名は、各権利者の登録商標または商標です。第三者のロゴ画像等は同梱していません。<br>' +
                '・ユーザーがご自身で登録するアイコン画像は、著作権・商標権・肖像権を侵害しない範囲で私的利用してください。<br>' +
                '・使用OSS: Chart.js / jsPDF / html2canvas / Lucide Icons / Tailwind CSS / Figtree / Noto Sans JP。' +
              '</div>';
            paneSync.prepend(editionCard);

            document.getElementById('finboo-edition-switch-btn').addEventListener('click', function() {
              var cur = getCurrentEdition();
              if (cur === 'admin') {
                window.AndroidBridge.setEdition('public');
                applyEditionRules('public');
                if (typeof toast === 'function') toast('一般公開版に切り替えました', 'info');
                return;
              }
              var hasPin = false;
              try { hasPin = window.AndroidBridge.hasAdminPin && window.AndroidBridge.hasAdminPin(); } catch (_) {}
              if (hasPin) {
                var entered = window.prompt('管理者版を開くPINを入力してください');
                if (entered === null) return;
                if (!window.AndroidBridge.verifyAdminPin(entered)) {
                  if (typeof toast === 'function') toast('PINが一致しません', 'error');
                  return;
                }
              }
              window.AndroidBridge.setEdition('admin');
              applyEditionRules('admin');
              if (typeof toast === 'function') toast('管理者版（自分専用）に切り替えました', 'success');
            });

            document.getElementById('finboo-admin-pin-save').addEventListener('click', function() {
              var val = (document.getElementById('finboo-admin-pin-input') || {}).value || '';
              if (window.AndroidBridge && window.AndroidBridge.setAdminPin) {
                window.AndroidBridge.setAdminPin(val.trim());
                if (typeof toast === 'function') {
                  toast(val.trim() ? '管理者PINを保存しました' : '管理者PINを解除しました', 'success');
                }
              }
            });

            applyEditionRules(getCurrentEdition());
          }

          applyEditionRules(getCurrentEdition());
          mountEditionAndLegalPanel();
          setTimeout(mountEditionAndLegalPanel, 800);

          // ===== 6. Notification Tap Navigation Helper =====
          window.__finbooOpenCardDetail = function(csId) {
            try {
              if (typeof switchTab === 'function') switchTab('wallet');
              if (csId && typeof openCardDetailModal === 'function') {
                setTimeout(function() { try { openCardDetailModal(csId); } catch (_) {} }, 150);
              }
            } catch (_) {}
          };

          // ===== 7. Home Screen Widget Data & Theme Sync =====
          var widgetSyncTimer = null;

          function collectWidgetSnapshot() {
            var now = new Date();
            var hh = String(now.getHours()).padStart(2, '0');
            var mm = String(now.getMinutes()).padStart(2, '0');
            var updatedAt = hh + ':' + mm;
            var appTheme = (document.body && document.body.getAttribute('data-theme')) ||
              ((typeof S !== 'undefined' && S.theme) ? S.theme : 'mono');
            var isDark = !!(document.body && document.body.classList.contains('dark'));

            if (typeof S === 'undefined' || !S || !S.summary) {
              return {
                hasData: false,
                year: now.getFullYear(),
                month: now.getMonth() + 1,
                income: 0,
                expense: 0,
                netBalance: 0,
                budgetLimit: 0,
                debitTotal: 0,
                nextDebitDate: '',
                bankTotalBalance: null,
                bankStatus: 'none',
                debitItems: [],
                updatedAtLabel: updatedAt,
                appTheme: appTheme,
                isDark: isDark
              };
            }

            var viewY = Number(S.viewYear) || now.getFullYear();
            var viewM = Number(S.viewMonth) || (now.getMonth() + 1);
            var inc = Math.round(Number(S.summary.totalIncome) || 0);
            var exp = Math.round(Number(S.summary.totalExpense) || 0);
            var net = Math.round(Number(S.summary.netBalance) || (inc - exp));
            var budget = 0;
            try {
              if (typeof getEffectiveBudgetLimit === 'function') {
                budget = Math.round(Number(getEffectiveBudgetLimit(viewY, viewM)) || 0);
              }
            } catch (_) {}

            // Gather this month's credit card bank withdrawals
            var debitItems = [];
            var debitTotal = 0;
            var nextDebitTime = Infinity;
            var nextDebitDate = '';
            try {
              var cards = (S.cardSettings || []).filter(function(cs) {
                return cs && (typeof isDebitMethod !== 'function' || !isDebitMethod(cs.method));
              });
              if (typeof getThisMonthDebitInfo === 'function') {
                cards.forEach(function(cs) {
                  var info = getThisMonthDebitInfo(cs);
                  if (!info || !(info.total > 0)) return;
                  var amt = Math.round(info.total);
                  debitTotal += amt;
                  var d = info.debitDate;
                  var label = (d && !isNaN(d)) ? ((d.getMonth() + 1) + '/' + d.getDate()) : '';
                  debitItems.push({
                    cardName: String(cs.method || 'カード'),
                    dateLabel: label,
                    amount: amt,
                    _ts: (d && !isNaN(d)) ? d.getTime() : Infinity
                  });
                  if (d && !isNaN(d) && d.getTime() < nextDebitTime) {
                    nextDebitTime = d.getTime();
                    nextDebitDate = label;
                  }
                });
                debitItems.sort(function(a, b) { return a._ts - b._ts; });
              }
            } catch (_) {}

            // Aggregate bank balances & withdrawal readiness status
            var bankTotalBalance = null;
            var bankStatus = debitTotal > 0 ? 'none' : 'ok';
            try {
              var accs = S.bankAccounts || [];
              if (accs.length > 0) {
                var sumBal = 0;
                var hasAnyBal = false;
                var anyShort = false;
                var anyOk = false;
                var anyUnset = false;
                accs.forEach(function(a) {
                  if (a && a.balance != null && !isNaN(Number(a.balance))) {
                    sumBal += Math.round(Number(a.balance));
                    hasAnyBal = true;
                  }
                  if (typeof calcBankForecast === 'function') {
                    var f = calcBankForecast(a);
                    if (f && f.status === 'short') anyShort = true;
                    else if (f && f.status === 'ok') anyOk = true;
                    else if (f && f.status === 'unset') anyUnset = true;
                  }
                });
                if (hasAnyBal) bankTotalBalance = sumBal;
                if (anyShort) bankStatus = 'short';
                else if (anyOk) bankStatus = 'ok';
                else if (anyUnset) bankStatus = 'unset';
                else if (debitTotal === 0) bankStatus = 'none';
              } else {
                bankStatus = debitTotal > 0 ? 'unset' : 'none';
              }
            } catch (_) {}

            var hasTx = false;
            try {
              hasTx = inc > 0 || exp > 0 || debitTotal > 0 || bankTotalBalance !== null ||
                (Array.isArray(S.transactions) && S.transactions.length > 0);
            } catch (_) { hasTx = inc > 0 || exp > 0 || debitTotal > 0; }

            return {
              hasData: hasTx,
              year: viewY,
              month: viewM,
              income: inc,
              expense: exp,
              netBalance: net,
              budgetLimit: budget,
              debitTotal: debitTotal,
              nextDebitDate: nextDebitDate,
              bankTotalBalance: bankTotalBalance,
              bankStatus: bankStatus,
              debitItems: debitItems.slice(0, 5).map(function(it) {
                return { cardName: it.cardName, dateLabel: it.dateLabel, amount: it.amount };
              }),
              updatedAtLabel: updatedAt,
              appTheme: appTheme,
              isDark: isDark
            };
          }

          window.__finbooSyncWidget = function() {
            try {
              if (!window.AndroidBridge || typeof window.AndroidBridge.updateWidgetData !== 'function') return;
              var snap = collectWidgetSnapshot();
              window.AndroidBridge.updateWidgetData(JSON.stringify(snap));
            } catch (_) {}
          };

          function scheduleWidgetSync(delayMs) {
            if (widgetSyncTimer) clearTimeout(widgetSyncTimer);
            widgetSyncTimer = setTimeout(function() {
              widgetSyncTimer = null;
              window.__finbooSyncWidget();
            }, delayMs || 280);
          }

          function getWidgetMode() {
            try {
              return (window.AndroidBridge && window.AndroidBridge.getWidgetThemeMode)
                ? window.AndroidBridge.getWidgetThemeMode() : 'health';
            } catch (_) { return 'health'; }
          }

          function updateWidgetPickerUi() {
            var mode = getWidgetMode();
            var btnHealth = document.getElementById('finboo-widget-mode-health');
            var btnSync = document.getElementById('finboo-widget-mode-sync');
            var curTheme = (document.body && document.body.getAttribute('data-theme')) ||
              ((typeof S !== 'undefined' && S.theme) ? S.theme : 'mono');
            var themeLabelMap = {
              mono: 'みんなの銀行ライク',
              nothing: 'Nothing OS ライク',
              paytent: 'Paytent ライク'
            };
            var syncSub = document.getElementById('finboo-widget-sync-sub');
            if (syncSub) {
              syncSub.textContent = '現在: ' + (themeLabelMap[curTheme] || curTheme);
            }
            if (btnHealth) {
              var onH = mode === 'health';
              btnHealth.style.borderColor = onH ? '#00897B' : 'var(--border)';
              btnHealth.style.background = onH ? 'rgba(0,137,123,0.10)' : 'var(--card2)';
            }
            if (btnSync) {
              var onS = mode === 'sync';
              btnSync.style.borderColor = onS ? 'var(--primary)' : 'var(--border)';
              btnSync.style.background = onS ? 'var(--primary-light)' : 'var(--card2)';
            }
          }

          function mountWidgetSettingsCard() {
            var section = document.getElementById('theme-picker-section');
            if (!section || document.getElementById('finboo-widget-settings-card')) return;
            var card = document.createElement('div');
            card.id = 'finboo-widget-settings-card';
            card.style.cssText = 'margin-top:14px;padding-top:14px;border-top:1px dashed var(--border);';
            card.innerHTML =
              '<div style="font-size:11px;font-weight:700;color:var(--text3);letter-spacing:.06em;margin-bottom:6px;">ホーム画面ウィジェット</div>' +
              '<div style="font-size:10.5px;color:var(--text3);line-height:1.55;margin-bottom:9px;">デフォルトは Google Health 風の配色です。アプリ内でデザインテーマを切り替えるとウィジェットにも自動で反映されます。</div>' +
              '<div style="display:grid;grid-template-columns:1fr 1fr;gap:8px;margin-bottom:9px;">' +
                '<button type="button" id="finboo-widget-mode-health" style="text-align:left;padding:9px 10px;border-radius:12px;border:1.5px solid #00897B;background:rgba(0,137,123,0.10);cursor:pointer;">' +
                  '<div style="display:flex;gap:4px;margin-bottom:5px;">' +
                    '<span style="width:10px;height:10px;border-radius:50%;background:#00897B;"></span>' +
                    '<span style="width:10px;height:10px;border-radius:50%;background:#1A73E8;"></span>' +
                    '<span style="width:10px;height:10px;border-radius:50%;background:#D9534F;"></span>' +
                  '</div>' +
                  '<div style="font-size:11px;font-weight:700;color:var(--text);">Google Health 風</div>' +
                  '<div style="font-size:9.5px;color:var(--text3);">デフォルト配色</div>' +
                '</button>' +
                '<button type="button" id="finboo-widget-mode-sync" style="text-align:left;padding:9px 10px;border-radius:12px;border:1.5px solid var(--border);background:var(--card2);cursor:pointer;">' +
                  '<div style="display:flex;gap:4px;margin-bottom:5px;">' +
                    '<span style="width:10px;height:10px;border-radius:50%;background:#111111;"></span>' +
                    '<span style="width:10px;height:10px;border-radius:50%;background:#d71921;"></span>' +
                    '<span style="width:10px;height:10px;border-radius:50%;background:#fc4c02;"></span>' +
                  '</div>' +
                  '<div style="font-size:11px;font-weight:700;color:var(--text);">アプリテーマ連動</div>' +
                  '<div id="finboo-widget-sync-sub" style="font-size:9.5px;color:var(--text3);">選択中テーマに同期</div>' +
                '</button>' +
              '</div>' +
              '<button type="button" id="finboo-widget-pin-btn" class="btn btn-primary" style="width:100%;font-size:11.5px;justify-content:center;padding:8px 12px;">ホーム画面にウィジェットを追加</button>';
            section.appendChild(card);

            document.getElementById('finboo-widget-mode-health').addEventListener('click', function() {
              if (window.AndroidBridge && window.AndroidBridge.setWidgetThemeMode) {
                window.AndroidBridge.setWidgetThemeMode('health');
              }
              updateWidgetPickerUi();
              scheduleWidgetSync(60);
              if (typeof toast === 'function') toast('ウィジェットをGoogle Health風配色にしました', 'success');
            });
            document.getElementById('finboo-widget-mode-sync').addEventListener('click', function() {
              if (window.AndroidBridge && window.AndroidBridge.setWidgetThemeMode) {
                window.AndroidBridge.setWidgetThemeMode('sync');
              }
              updateWidgetPickerUi();
              scheduleWidgetSync(60);
              if (typeof toast === 'function') toast('ウィジェットをアプリ内テーマに連動しました', 'success');
            });
            document.getElementById('finboo-widget-pin-btn').addEventListener('click', function() {
              scheduleWidgetSync(10);
              var ok = false;
              try {
                if (window.AndroidBridge && window.AndroidBridge.requestPinWidget) {
                  ok = !!window.AndroidBridge.requestPinWidget();
                }
              } catch (_) {}
              if (!ok && typeof toast === 'function') {
                toast('ホーム画面を長押しして「ウィジェット → Finboo」から追加できます', 'info');
              }
            });

            updateWidgetPickerUi();
          }

          // When user chooses an in-app design theme, automatically mirror it to the widget
          if (typeof window.setTheme === 'function' && !window.setTheme.__finbooWidgetWrapped) {
            var origSetTheme = window.setTheme;
            var wrappedSetTheme = function(id) {
              var res = origSetTheme.apply(this, arguments);
              try {
                if (window.AndroidBridge && window.AndroidBridge.setWidgetThemeMode) {
                  window.AndroidBridge.setWidgetThemeMode('sync');
                }
              } catch (_) {}
              setTimeout(function() {
                updateWidgetPickerUi();
                window.__finbooSyncWidget();
              }, 120);
              return res;
            };
            wrappedSetTheme.__finbooWidgetWrapped = true;
            window.setTheme = wrappedSetTheme;
          }

          // Hook state/render functions so widget always shows fresh numbers
          ['renderStats', 'save', 'saveSettings', 'saveTx', 'saveTxModal', 'bankTouch', 'renderMonthlyDebitCard'].forEach(function(fnName) {
            var origFn = window[fnName];
            if (typeof origFn === 'function' && !origFn.__finbooWidgetWrapped) {
              var wrappedFn = function() {
                var res = origFn.apply(this, arguments);
                scheduleWidgetSync(260);
                return res;
              };
              wrappedFn.__finbooWidgetWrapped = true;
              window[fnName] = wrappedFn;
            }
          });

          if (document.body && typeof MutationObserver !== 'undefined') {
            new MutationObserver(function() {
              updateWidgetPickerUi();
              scheduleWidgetSync(180);
            }).observe(document.body, { attributes: true, attributeFilter: ['class', 'data-theme'] });
          }

          document.addEventListener('visibilitychange', function() {
            if (document.hidden) window.__finbooSyncWidget();
          });

          mountWidgetSettingsCard();
          setTimeout(mountWidgetSettingsCard, 900);
          scheduleWidgetSync(600);
          setTimeout(function() { window.__finbooSyncWidget(); }, 2200);
        })();
    """.trimIndent()
}
