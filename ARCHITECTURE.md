# ARCHITECTURE — React移行設計（v2）
基準: main `4d8ddcb01923c7cd4ed48b625014531fa403903c`、develop `80573114175d3e5aca24f13f268db706525c2407`。2026-12-04 JST。
方針の正本はREQUIREMENTS.md B01–B16。現状Oはv1固定SHAの観測、構成Pは設計提案で未実装。M1互換移植/M2正本切替/M3拡張を分ける。v2でソース再取得なし。

## A1 現状
1. ルートHTMLにDOM・CSS・グローバルS・計算・保存・外部通信が共存。saveは同期も予約する（LEGACY_MAP L02/L06）。
2. localStorageは月別取引＋設定。Driveは全月JSON merge、Supabaseは取引row＋S全体snapshotで異なる同期方式（L24/L28）。
3. 起動時にDrive/Supabaseを初期化。末尾のコードで表示/関数を上書き（L01/L31/L33）。
4. React側はスターターのみ。[App](https://github.com/HatoPhin/finboo/blob/80573114175d3e5aca24f13f268db706525c2407/finboo-next/src/App.tsx#L1-L30)、[package](https://github.com/HatoPhin/finboo/blob/80573114175d3e5aca24f13f268db706525c2407/finboo-next/package.json#L6-L32)。既存版からのimport/共有ロジックはない。

## A2 提案する境界
依存方向: **UI → application → domain**。applicationはinterfaceを通じてinfrastructure/platformを呼ぶ。domainはReact・DOM・localStorage・fetch・現在時刻に依存しない。
```text
finboo-next/src/
  app/                 起動・画面選択・依存注入・エラー境界・機能registry
  domain/
    transactions/      型・検証・収支・ID互換
    points/            明細/月合算・キャンペーン
    budgets/           月予算・登校日・残日数
    billing/           締日・請求・休日・銀行予測
    assets/            銀行・証券・楽天残高・外貨・振替
    sync/              merge・tombstone・競合結果（純粋関数）
  application/         操作単位のユースケース、保存/同期状態
  infrastructure/
    storage/           LegacyReader・互換保存・利用者別cache
    sync/              LegacySyncAdapter・SupabaseRepository・mock
    backup/            DriveBackupAdapter・JSON/CSV・復元preview
    import-export/     CSV・PDF・schema
    market/            GASAdapter・cache
    ai/                EdgeAdapter・localSummary
  platform/            Web通知・clipboard・download、将来native
  features/            dashboard/transactions/points/calendar/wallet/
                       assets/settings/import/ai/campaign
  ui/                  Button/Card/Dialog/Field等の共通部品
  styles/              tokens.css・motion.css・base.css・layout設定
  test/fixtures/       架空データのみ
```
このtreeは実在しない設計案。最初から空フォルダや汎用frameworkを大量に作らず、対象タスクの分だけ追加する。

## A3 型・状態・計算
- Transactionの互換入口はL04/L25、SettingsはsaveSettingsの列挙L06、銀行/証券はL13–L17。外部JSONはunknownとして検証。ID・未知フィールドをrawとして保持し、再出力で消さない。
- 金額/丸めは旧関数から抽出しgolden fixtureで固定。USDはroundUsd、円換算はusdToJpyの境界を参照。移行と同時に丸め方式を変えない。
- 日付のみ・月キー・ISO更新時刻を別概念にする。日付をUTC変換して日ずれさせない。Clockを注入して月末/年跨ぎ/通知12時を再現。
- 永続state、画面state、derived値を分離。収支・グラフ・ポイント・残高予測は同じselectorを使い、画面ごとの再計算式を増やさない。
- 最初はReact標準のstate/reducer/contextで必要な範囲のみ。巨大なContextひとつへ全stateを入れない。新しいstate libraryやrouterは必要性を示してから。
- StrictModeの再mountで同期・固定費・残高更新が二重にならない設計。effectはsubscribe/unsubscribeだけに寄せ、mutationはユースケースへ。

## A4 データの正本と移行段階
決定B02–B05: **目標はSupabase唯一の正本、Driveはbackup/復元専用**。旧同期方式は安全な移行完了まで維持。既存Supabaseデータを消さず、DB改善は具体的差分を承認後に実施。新規クラウドプロジェクトを作らない。Finbooは東京リージョン、transactions/settings/deleted_transactionsの3テーブル、全RLS有効（ユーザー確認）。他方はFinbooと無関係で利用対象外。RLSポリシー詳細は未確認。

| 段階 | 読書きの責任 | 禁止・保全 |
|---|---|---|
| M1 互換移植 | LegacyReader/互換Repository/LegacySyncAdapterで現行契約を再現。検証はmock | 旧HTML/旧キー/実DBを変更しない。Drive同期を先に止めない |
| M2 切替 | 承認済み計画に従いSupabaseを唯一の正本へ、Driveはsnapshot backup/明示復元へ | 二重正本や自動mergeへの逆流を作らない。M2の外部切替は別途明示許可が必要 |
| M3 拡張 | server正本＋閲覧cache。履歴/ゴミ箱/設定/nativeを順次追加 | cacheを別の正本にしない。offline書込queueは将来検討 |

提案手順: 旧データ読取→backup→preview→ID/件数/金額/未知属性/削除記録照合→復元dry-run→切替計画承認→別途許可された実施。切替中の編集停止/競合処理、失敗rollbackはU02。
旧キー読込時はensureTxIds等の副作用を隔離する。新schemaVersion/移行履歴は別namespaceで検証し、取得だけで既存remote payloadを書換えない。
ローカル試験のround-tripで任意属性まで比較。容量超過・不正JSON・途中失敗では原本不変。実切替後に単純に古いbackupを再投入すると新規データを消すため、rollbackの対象時刻・差分を明示する。
完全local-firstは必須ではない。M1の既存local編集は互換維持、M2以降の新しいオフライン登録/同期はF。閲覧cacheは利用者/版/取得日時を分離し、未認証・別ユーザーへの露出を防ぐ。保存方式（localStorage/IndexedDB等）は必要性を見て選び、未採用のものを必須依存にしない。

## A5 同期・backup・復元・権限
現行O: DriveはupdatedAt/group merge（L24）、Supabase Realtimeは直接上書き（L28）。S06/S07は維持すべき仕様ではなく修正候補。
M1では純粋mergeを抽出し、同時刻・時計ずれ・月跨ぎID・tombstone・順序逆転・再送・401/403/429/500をmock検証する。改善差分は互換仕様と分離。
M2ではSupabaseRepositoryが正本への操作を担い、結果確認後に閲覧cacheを更新。未確認を保存成功と表示しない。失敗時の入力保持と再試行を設計するが、永続outboxはM1/M2の必須にしない。
DriveBackupAdapterはexportSnapshot/importPreviewだけの責務。復元は検証・preview・利用者確認・権限確認を通す独立use caseで、通常同期イベントから呼ばない。
- JSONは復元可能なschemaVersion付き全体snapshot（対象範囲はU08）。CSVは分析/可搬性向けに列・日付・通貨・encodingを定義し、完全復元可否を明記。数式注入対策を検証。
- 操作履歴は誰が/いつ/どの操作/対象ID/結果を記録する提案。秘密値・生token・不要な金融本文を入れない。履歴はbackupではない。
- ゴミ箱は復元可能な論理削除。tombstoneは同期復活防止。2つの保持期間を同一と決めつけない。復元時の参照整合性を検証し、計算仕様/DB/認証/機能削除に変更があれば事前承認。互換復元処理の指定タスク内ローカル実装は回帰テスト付きで許可し、実データ復元は別許可とする。
- 手動backup、将来自動backupは世代/頻度/容量/保持/暗号化U08を定める。自動化は課金や新規プロジェクトを前提にしない。実Drive書込は別途明示許可まで禁止。
Googleログインのみを現行とし、独自メール/パスワード認証を追加しない。LINE/Apple/Amazonは将来候補。
RLS・API秘密鍵・利用者単位分離を優先。cache、backup、Realtime、復元も利用者境界で検証する。client filterは認可の証明ではない。
ReadOnlyPolicy/NetworkPolicyはuse caseとadapter双方で適用。mock既定、remote mutation拒否。現行fetchラッパーだけに依存しない。

## A6 UIと起動（B07–B09）
初回はDESIGN_SYSTEM D1–D6の固定ソースの見た目を維持。以後の変更はtheme token/共通部品/layout/featureを分離して行い、金融計算に波及させない。正式デザインは原則1種類、過去版はGit管理。全体コンセプト変更は承認対象。
UI→use case→state→selector→render。Chart/PDF/widgetは同じ計算結果を使用し、旧DOM→DOM読み取りを移植しない。
起動stateの提案:
1. splashでsession確認。未認証ならGoogleログイン案内、認証変更は承認後。
2. 認証後、最新の必要データを取得（独立読取だけ並列）。完了後に主要集計をTypeScriptで作成。
3. 準備完了でhome。AI応答/非必須市場値はhome表示の必須条件にしない。
4. timeout/失敗は再試行・状態説明。許可された利用者別cacheがあれば「オフライン/取得日時」付き閲覧へ。cacheなしはエラー/ログイン画面、古い値を最新扱いしない。
M1は依存境界・mock検証を先行、新起動画面の適用は互換baseline確認後。起動画面の待ち時間を固定sleepで作らない。
themeColor/density/dashboard項目・順序/motion/速度を設定schemaへ分離する提案。保存先/端末共有U11。ドラッグ配置・複数dashboardはFとして後続へ。

## A7 Web・native・OSウィジェット
対象はWeb/Android/iOS、WindowsはWeb。Capacitorは有力候補Kで採用未確定。端末間のコンセプト/操作の意味を共通化し、OS固有の安全な操作やアクセシビリティを尊重する。
domainとfixtureはWeb固有APIなし。認証/保存/通知/ファイル/clipboard/widgetはplatform adapter。Capacitorを採ってもOSウィジェットが自動的に完成するとはみなさない。
OSウィジェットは高優先F。M1基盤後に成立性調査・finboo-next/内のmock開発を先行可能。native採用・配布は採否/費用/OS制約を確認後に進め、実データ接続はM2正本切替・認証検証完了後かつ別途接続許可後に限る。
- 閲覧、ショートカット、可能な範囲のインタラクティブ操作。実データの更新は利用者の操作確認/認証/use caseを通し、対応困難な操作はアプリを開く。
- 金額非表示に対応。snapshot候補はversion/generatedAt/summary/nextPayment。token/不要な口座詳細は含めない。ログアウト時の無効化・古い値・端末ロック時の扱いを定義。
- L31のホームBentoはOS widgetではない。L30の通知は初期化無効、SWはcache/Pushなし。常時更新/終了中動作を保証しない。
当面手動登録。安全な自動取得はFで、銀行連携や認証情報保存を無断導入しない。

## A8 検証・承認・リリース
指定タスク内のfinboo-next/へのローカル実装・軽微修正・既存金融計算の互換移植は許可し、互換移植は回帰テストで検証する。計算仕様の変更、DB、認証、機能削除、大規模デザイン変更は事前承認。既存HTML・本番DB・Drive変更、無断Push/デプロイは禁止。外部変更は別途明示許可が必要（REQUIREMENTS「段階と承認」）。v1調査・v2文書改訂ではbuild/lint・サービス疎通は未実施。
T00–T02の共通基盤後、機能ごとに計算→UI→対象testを小さく完結させる。全部の計算を先に作ってからUIを一括作成しない。
本番切替の前提はbackup/復元、RLS/利用者分離、データ照合、停止条件、rollback、費用、利用者確認。mock成功は実環境検証の代用ではない。外部変更/デプロイは別途具体的許可が必要。
個人利用優先。公開/収益化はU10の条件を満たす場合のみ将来検討し、M1/M2の必須範囲に含めない。

## A9 機能registry・Labs・更新（提案）
B11に基づきfeature manifestを設け、id/routes/widgets/dependencies/statusを登録。Stable/Beta/Experimental/Disabledを扱う。初回は既存機能の境界のみ、Labs設定UIはM3。
Disabledで入口と実行経路を停止し、設定・履歴・取引・widget配置を保持する。依存機能が無効なら理由付きで利用不可にし、silent fallbackやデータ削除をしない。削除migrationは別承認。
更新はB12: 軽微かつ保存/入力/復元を妨げない安全時に自動。大規模は通知＋利用者操作。schema互換破壊/認証変更/金融計算仕様変更を軽微扱いしない。更新の分類、署名/整合性、rollbackとWeb/nativeの手段はU09。自動更新機構はM3で扱い、M1へ一括追加しない。

## A10 Gemini（B13）
既存Gemini APIを維持。L29のクライアント契約をadapterで包み、モデルID/サーバー設定を推測しない。L09のAnthropic PDFは別経路。
家計・資産相談と分類支援を優先。応答改善は起動/計算からAIを切り離し、入力集計量・重複送信・待ち時間・取消・再試行を測定する。streaming/server cache等は実仕様確認後の候補で未採用。
必要最小限データで同意に沿って送信。AI出力は提案として扱い、分類結果も利用者が確認。金融計算はTypeScript、AI自動操作はF。障害/上限時も手動登録・閲覧・計算・exportを維持する。

暫定性能目標の正本はREQUIREMENTS.md N07。M1では起動画面表示/起動完了/画面切替/検索/登録UI応答/AI初回応答を別々に測定し、実測後調整。mockの速度を実サービス達成値に置き換えない。
