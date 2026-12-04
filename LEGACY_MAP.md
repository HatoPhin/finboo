# LEGACY_MAP — 実コードの索引（v2）
## 検証記録
確認日: 2026-12-04 JST。最終ブランチ再取得: 2026-12-04T02:36:44.713Z（UTC）。
- main: [`4d8ddcb01923c7cd4ed48b625014531fa403903c`](https://github.com/HatoPhin/finboo/commit/4d8ddcb01923c7cd4ed48b625014531fa403903c)、2026-12-03 11:55:34 JST。
- develop/react-migration: [`80573114175d3e5aca24f13f268db706525c2407`](https://github.com/HatoPhin/finboo/commit/80573114175d3e5aca24f13f268db706525c2407)、2026-12-04 11:29:14 JST。
- [固定SHA比較](https://github.com/HatoPhin/finboo/compare/4d8ddcb01923c7cd4ed48b625014531fa403903c...80573114175d3e5aca24f13f268db706525c2407): 開発側は1 commit ahead / 0 behind。追加19ファイルはすべて `finboo-next/`。既存ルートのHTML・manifest・SW・画像は同一blob。
- mainの `index.html`: 1,020,397 bytes、13,566行。取得内容からGit blob SHA-1を再計算し `586a484100984b2a18b305bde7760c7617891db8` と一致。
- 「検証済みcommit」はAPIのブランチ先端と内容を照合した意味。署名はmainがverified、開発側はunsigned。署名済みと混同しない。
- 全treeを取得（truncated=false）。mainは8ファイル、開発側27ファイル。HTML全文取得後、関数索引・保存/同期/計算/画面/最終CSSを重点静的調査。画像の見た目、全分岐の実行、実サービス動作は未検証。

## 開発環境の現状
[package.json:6–32](https://github.com/HatoPhin/finboo/blob/80573114175d3e5aca24f13f268db706525c2407/finboo-next/package.json#L6-L32): dev/build/lint/previewのみ。React ^19.3.1、TypeScript ~6.0.3、Vite ^8.4.0は**リポジトリの宣言値**。package-lockあり。v1ソース調査ではinstall/build/lint未実行。
[App.tsx:1–30](https://github.com/HatoPhin/finboo/blob/80573114175d3e5aca24f13f268db706525c2407/finboo-next/src/App.tsx#L1-L30)はカウンターのスターター。業務機能、Tailwind、Supabase SDK、ルーター、テストrunnerはこのpackage.jsonに未導入。
[main.tsx:1–10](https://github.com/HatoPhin/finboo/blob/80573114175d3e5aca24f13f268db706525c2407/finboo-next/src/main.tsx#L1-L10)はStrictMode。副作用の多重実行防止を設計する。
[vite.config.ts:1–12](https://github.com/HatoPhin/finboo/blob/80573114175d3e5aca24f13f268db706525c2407/finboo-next/vite.config.ts#L1-L12)に本番用base指定なし。公開先・自動デプロイ設定は未確認。
[.gitignore:10–13](https://github.com/HatoPhin/finboo/blob/80573114175d3e5aca24f13f268db706525c2407/finboo-next/.gitignore#L10-L13)はnode_modules/dist/*.localを除外するが、すべての.envを除外する規則ではない。

## 機能索引
全リンクはmain固定SHA。開始関数で検索し、指定範囲だけ読む。範囲は作業入口であり、各関数の全依存を網羅するものではない。

| ID | 機能 | 主な入口・ソース | 依存・注意 |
|---|---|---|---|
| L01 | 起動・閲覧専用 | `finbooRO / DOMContentLoaded` / [index.html:24–44](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L24-L44) | Storage/fetchのガード。認可ではない。起動は12490–12510でload→Drive/Supabase初期化。 |
| L02 | データ初期値 | `INIT / S` / [index.html:3424–3498](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L3424-L3498) | 予算、設定、取引、口座、証券、外貨等。派生集計も同じSに混在。 |
| L03 | 取引の意味 | `isKaetate / rpaySplitOf / billMethodOf` / [index.html:3124–3226](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L3124-L3226) | 立替、対象外、ポイント充当、楽天分割・旧データ移行。 |
| L04 | 日付・CSV・ID | `cleanDate / parseCsvRow / ensureTxIds` / [index.html:4021–4194](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L4021-L4194) | ID無し取引の決定論的ID、updatedAt、90日tombstone。 |
| L05 | ポイント | `calcPt / calcAllPts / calcOliveBreakdown / calcJcbCycle` / [index.html:4262–4700](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L4262-L4700) | 明細計算と月合算は別。キャンペーン・提示ポイント・チャージボーナスあり。 |
| L06 | 保存・復元 | `saveSettings / saveTx / load / switchMonth` / [index.html:4704–4922](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L4704-L4922) | 月別localStorage。保存が外部同期を予約する。 |
| L07 | CSV入力 | `toCsvUrls / fetchCsv / doSync / parseCsvAndApply / parseTotalCsv` / [index.html:5017–5300](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L5017-L5300) | URL・CSV貼付・ファイル。通常明細/TOTAL形式、手動重複確認。 |
| L08 | 収支集計 | `recalc` / [index.html:5302–5367](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L5302-L5367) | 立替支出・対象外は除外。実質支出=通常支出−ポイント払い。 |
| L09 | PDF読込 | `parsePdfFile` / [index.html:5372–5414](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L5372-L5414) | PDFを外部AIへPOST。認証ヘッダはContent-Typeのみ。動作未検証。 |
| L10 | PDF出力 | `ensurePdfJapaneseFont / downloadPDF` / [index.html:5428–5953](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L5428-L5953) | 日本語フォント・画像・Chart.js・jsPDF依存。 |
| L11 | 予算・ホーム | `renderStats / renderBudgetCard / renderCatComparison` / [index.html:6022–6230](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L6022-L6230) | 全体/カテゴリ予算、月別上書き、登校日。編集は9511–9670。 |
| L12 | カード請求 | `getCreditCycleRange / getMethodUsageInRange / getCardBillingStatus` / [index.html:6232–6648](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L6232-L6648) | デビット連動、締日・休日調整・請求遅延・ポイント相殺。 |
| L13 | 銀行 | `bankTouch / calcBankForecast` / [index.html:6650–6827](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L6650-L6827) | 残高手入力、給与予定、引落不足予測。給与予定は家計収入と別。 |
| L14 | 資産・為替換算 | `getUsdJpyRateInfo / calcAssetTotals / recordAssetSnapshot` / [index.html:6828–7110](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L6828-L7110) | USD、楽天キャッシュ、保有・反映待ち集計。履歴は1日1件。 |
| L15 | 市場データ | `loadMarketCfg / fetchMarketData / renderMarketCard` / [index.html:7111–7586](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L7111-L7586) | GAS URLへ銘柄GET、ローカルcache。サーバー実装はリポジトリ外。 |
| L16 | 台帳・楽天残高 | `addLedgerTx / chargeRpayCash / syncRpayCashForTx` / [index.html:7588–7812](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L7588-L7812) | 入出金と連動ID、残高更新、削除時の戻し。 |
| L17 | 証券 | `saveBrokerSpot / brokerAutoScan / applyPendingBrokerNow` / [index.html:7814–8591](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L7814-L8591) | 保有編集、買付/売却、積立配分、反映待ち、実現損益。 |
| L18 | ウォレット表示 | `renderBankJudge / renderMonthlyDebitCard / renderWalletCards` / [index.html:8593–9244](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L8593-L9244) | カード詳細・ポイント充当・取引プレビュー・サブスク。 |
| L19 | 固定費 | `syncFixedCostTransactions / detectFixedCostsForMonth` / [index.html:9246–9510](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L9246-L9510) | 検出・登録・編集・削除。生成本体4047–4090。 |
| L20 | カレンダー | `renderCalendar / selectDay` / [index.html:9726–9848](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L9726-L9848) | 登校日切替、日別収支・ポイント。 |
| L21 | 取引一覧 | `bulkDeleteTx / renderTable` / [index.html:9850–10111](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L9850-L10111) | 検索、分類/種別/手段filter、一括削除、PC/mobile描画。 |
| L22 | ポイントUI・AI順位 | `renderPtTab / rankCalc / renderPointRank / runRankAi` / [index.html:10113–10344](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L10113-L10344) | 過去利用・手段の手動on/off・候補ランキング。 |
| L23 | タブ・テーマ | `switchTab / applyDark / toast` / [index.html:10345–10444](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L10345-L10444) | 各画面の再描画。末尾のラッパーにも注意。 |
| L24 | Drive同期 | `gdriveInit / gdriveDownload / gdriveUpload` / [index.html:10448–10758](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L10448-L10758) | 全月＋設定＋削除履歴をmerge。取得処理から書込みへ進む。 |
| L25 | 取引CRUD | `openAddModal / saveTxModal / deleteTx / toggleRecovered` / [index.html:10771–11393](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L10771-L11393) | 編集時ID保持、銀行/楽天残高/固定費/証券連動、Supabase upsert。 |
| L26 | 設定・ロゴ | `renderStorePointRules / renderMethodList / uploadShopLogo` / [index.html:11440–12321](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L11440-L12321) | カテゴリ/手段/色/ブランド/提示ポイント/JCB/画像data URL。 |
| L27 | 重複解消 | `dupFindGroups / deleteSelectedDups` / [index.html:12323–12477](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L12323-L12477) | 全月候補、無視リスト、一括削除。 |
| L28 | Supabase | `sbInit / sbSyncDownAll / sbStartRealtime / sbImportCurrentData` / [index.html:3556–3800](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L3556-L3800) | transactions/settings/deleted_transactionsのクライアント操作。 |
| L29 | AI分析 | `callGeminiEdgeFunction / buildLocalAiSummary / aiChatSend` / [index.html:3805–4020](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L3805-L4020) | Edge Function hyper-api、認証、再試行・取消・ローカルfallback。 |
| L30 | 通知（無効化） | `finbooNotificationEvents / finbooCheckNotifications` / [index.html:12899–13080](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L12899-L13080) | 日付・12時以降・重複防止は実装あり。13041のreturnでUI/タイマー登録されない。 |
| L31 | ホーム補助UI | `ptRing / calRender / assetRender` / [index.html:13085–13199](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L13085-L13199) | 既存DOMを読むBento補助。ReactでDOM→DOM依存を持ち込まない。 |
| L32 | 振替・外貨売買 | `saveTransfer / saveFxTrade / removeFxTrade` / [index.html:13203–13317](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L13203-L13317) | 口座間振替、円⇄USD、取消時の残高復元。 |
| L33 | 最終テーマ | `fin-mono / fin-mono-final` / [index.html:1038–1110](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L1038-L1110) | 白黒テーマ。13319–13564の最終CSS/メニュー/折畳みがさらに優先。 |

## 保存契約
根拠: L02/L04/L06/L24/L25。
- `finboo_tx_YYYY_MM`: 月別取引配列。日付は主にYYYY/MM/DD、時刻はISO。IDとupdatedAtを保存する。
- 取引の基本形: id, updatedAt, date, shop, amount, type, method, categoryMajor, categoryMinor, source。memoと各種任意属性を削除しない。
- 任意属性の例: recovered, excludeFromAggregate, excludeFromCardUsage, pointOffset, pointOffsetDone, chargeBonusMethod, pointCard, pointRateOverride, vCoupon, mobileOrder, scratchGrade, rpaySource, rpaySplit, billDelay, fixedCostItemId, jcbSmartPay。これは完全schemaではなく入口。raw payloadを保持する。
- `finboo_settings`: saveSettingsが列挙する設定。S全体と同じではない。表示年月は保存しない意図（L02）だがSupabase設定snapshotはS全体（L28）なので差異がある。
- `finboo_deleted_ids`: {id,deletedAt}配列、90日保持。`finboo_last_local_update` と `settingsUpdatedAt` は同期の競合判定に使う。
- `finboo_market_cfg_v1` / `finboo_market_cache_v1`: 市場設定・cache。通知・重複無視・readonly・移行フラグにも別キーがある。認証tokenのキーと値を業務backupへ含めない。
- Drive文書: {months,settings,deletedIds,updatedAt}。monthsのキーはYYYY_MM。ID＋updatedAt比較、削除優先、月跨ぎ重複解消。設定groupはbudget/school/fixedCost/bank。
- Supabase row: transactionsにid/user_id/date/amount/category_major/category_minor/payment_method/shop/memo/source/extra。extraが取引本体。settingsはuser_id/data。deleted_transactionsは削除時にid/user_id。東京リージョン・この3テーブル・全RLS有効はユーザー確認済み。DB制約・DDL・RLSポリシー詳細は未確認。

## 主要な依存関係
`saveTxModal → syncDebitBankTxForTx + syncRpayCashForTx → recalc → save → renderAll → brokerAutoScan → sbUpsertTransaction`（L25）。
`save → saveSettings + saveTx`、saveSettingsからDrive/Supabaseの1秒後同期（L06）。local保存とremote成功は別結果。
`gdriveInit → gdriveDownload → merge → 条件によりgdriveUpload`（L24）。「読込」という関数名でも書込がある。
`renderAll`はstats/charts/calendar/table/points/AIをまとめて更新（[index.html:5420](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L5420)）。資産等は別呼出し。末尾で関数を包み直すコードもある。
外部CDN一覧は [index.html:50–59](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L50-L59)。画像data URLがHTMLを肥大化。PWAは [index.html:14–20](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L14-L20)、[manifest](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/manifest.json#L1-L19)、[SW](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/service-worker.js#L1-L14)。SWにfetch cacheもpush handlerもない。

## 安全性・整合性の所見
優先度は修正提案。攻撃や本番操作による検証は行っていない。

| ID / 優先度 | 観測事実・影響 | 推奨するローカル対応・検証 |
|---|---|---|
| S01 / 高 | CSVのshop等を無害化せず取引に入れ（[index.html:5148–5169](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L5148-L5169)）、一覧のinnerHTMLへ直接補間（[index.html:10053–10060](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L10053-L10060)）。保存型DOM XSSにつながる経路。手動memoも同様。 | Reactテキスト描画、schema/URL検証、危険なHTML挿入の排除。架空のHTML風文字列が文字のまま表示される回帰テスト。 |
| S02 / 高・条件付き | Drive access tokenをlocalStorageへ保存（[index.html:10511–10526](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L10511-L10526)）。S01や同一originスクリプト侵害時に読める。 | tokenは永続業務データと分離し、メモリ保持・期限切れ再認証を設計。変更で失うUXを明示。実tokenをテストしない。 |
| S03 / 要確認 | クライアントにanon JWTが1件。payloadのrole=anonのみ確認。秘密鍵/service_role値の検出なし（HTMLの限定パターン検査）。anon公開自体を漏洩と判定しない。user_id filterはサーバー認可の証明にならない（[index.html:3668–3699](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L3668-L3699)）。 | 全3テーブルのRLS有効化はユーザー確認済み。ポリシー詳細/実効的所有権分離/Edge認可は未検証。別途許可された環境で他ユーザーアクセス拒否を検証するまで本番接続を移行完了にしない。 |
| S04 / 中 | 可変CDN（Tailwind、Supabase @2、Lucide @latest）かつSRI記載なし（[index.html:50–57](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L50-L57)）。配信内容変更が実行コードに影響。 | ローカルbundle・lockfileへ段階移行。既知脆弱性照合は未実施。 |
| S05 / 中 | readonlyはブラウザStorage/fetchの限定ガード（[index.html:24–43](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L24-L43)）。PDFのAnthropic宛POSTはこのURL条件外。初期化は自動同期する（[index.html:12490–12510](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L12490-L12510)）。 | モック/ネットワーク無効を下層で強制。readonly UIだけで外部書込禁止を保証しない。 |
| S06 / 高・データ整合性 | Supabase Realtime設定がS全体へObject.assign（[index.html:3746–3752](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L3746-L3752)）。Driveのgroup timestamp mergeと違う。Realtime取引更新にもupdatedAt比較なし（[index.html:3717–3732](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L3717-L3732)）。 | 共通merge仕様と遅延/順序逆転テスト。現行挙動と改善案を分ける。 |
| S07 / 中 | Drive既存ファイルPATCH後にres.okを確認せず成功表示（[index.html:10739–10747](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L10739-L10747)）。削除APIのerrorも未確認（[index.html:3682–3686](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L3682-L3686)）。 | 401/403/429/500をモックし、失敗時は未同期として保持。 |
| S08 / 要確認 | PDF読込はPDF全体を第三者APIへ送るコード（L09）。認証ヘッダなし、成功未確認。 | 無断でAPI keyを追加しない。送信先/費用/同意を仕様決定。既定は停止・CSV代替。 |

S03の判断基準: [Supabase API keys](https://supabase.com/docs/guides/getting-started/api-keys)、[RLS](https://supabase.com/docs/guides/database/postgres/row-level-security)（2026-12-04参照）。publishable/anonとsecret/service_roleは用途が異なり、所有者単位の認可はサーバー側で必要。
削除記録90日経過後の旧端末復帰、32bit内容hashの衝突、月跨ぎ日付編集、複数同期先の循環も回帰対象。悪用可能性や発生実績は未検証。

## 調査の限界
参照会話はread_thread(turnLimit=10)が直近5往復のみ返し、nextCursor=null/hasMore=false。古い全決定・添付画像の内容を取得できていない。会話中の助手による引継ぎはユーザー原文の決定証拠とは区別する。
v1調査ではSupabase/Drive/GAS/AIの実サービス、DB schema/RLS/Edgeソース、実データ、GitHub履歴全体、ホスティング設定、ブラウザ表示、ビルド・テストを未検証。v2最終修正で東京リージョン・3テーブル・全RLS有効をユーザー確認情報として追記したが、ポリシー詳細や実効的な利用者分離を独自検証したものではない。通知/PDF等は実装存在と動作保証を区別。本資料は完全なセキュリティ監査ではない。
GitHubへの変更、Supabase/Driveへの操作、デプロイなし。ローカル成果物のみ作成。

## v2 決定事項との読み分け
2026-12-04のユーザーによるv2改訂依頼を方針の一次根拠とする。上記の固定SHA・行番号・L01–L33・S01–S08・調査日時はv1の実装観測として維持。v2ではリモート再取得・コード実行・HTML変更をしていない。
- L06/L24/L28のlocal保存＋Drive/Supabase併存は**現行**。目標はSupabase唯一の正本、Driveはバックアップ/復元専用。安全な切替まで旧同期を維持（REQUIREMENTS B02、ARCHITECTURE A4–A5）。
- S06/S07の不整合を正当化するものではない。互換維持と不具合修正は分ける。指定タスク内のfinboo-next/への互換移植は許可し回帰テストで検証。計算仕様変更/DB/認証/機能削除/大規模デザイン変更は事前承認。
- 完全local-first、永続outbox、オフライン書込の新設は必須ではない。オフライン閲覧を優先。既存のlocal保存機能を初回移行で無断削除しない。
- FinbooのSupabaseは東京リージョン、transactions/settings/deleted_transactionsの3テーブル、全RLS有効（ユーザー確認）。ポリシー詳細/DB制約/Edge設定は未確認。他方のプロジェクトはFinbooと無関係で利用対象外、新規作成禁止。既存データ保持、構造改善は承認後のみ。
- Gemini維持は決定済み。L29から分かるのはクライアントのEdge呼出しであり、正確なモデルID/サーバー設定の証明ではない。L09のAnthropic PDF経路は別の既存実装で、Geminiの根拠にしない。
- 起動画面、Labs、履歴/ゴミ箱、dashboard設定、4段階motion、OSウィジェット等はv2方針/将来要件。現行に実装済みと解釈しない。
古い会話の取得範囲という制約は残るが、v2改訂・最終修正でユーザーが明示した決定を未決扱いする必要はない。決定一覧の正本はREQUIREMENTS.md。
