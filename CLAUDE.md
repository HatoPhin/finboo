# Finboo 開発ルール — v2
React・TypeScript・Vite。移行先はfinboo-next/。初回は既存機能・デザイン・金融計算・データ互換を維持。
## 作業と承認
- 1回1タスク/サブタスク。TASKS.md対象節→必要資料の節→該当コードだけ読む。全文import・全HTML/lockfileの反復読込は避ける。
- 指定タスク内のfinboo-next/へのローカル実装・軽微修正・既存金融計算の互換移植は許可し、互換移植は回帰テストで検証する。計算仕様の変更、DB、認証、機能削除、大規模デザイン変更は事前承認。
- 既存HTML・本番DB・Drive変更、無断Push/デプロイは禁止。外部変更の許可をローカル実装許可から推定しない。新規クラウド禁止、無関係な他プロジェクトに触れず、ローカル＋mock＋架空データで検証。
- 追加費用ゼロ。有料導入は無断で行わない。個人利用優先。将来要件をM1で一括実装しない。
- 決定事項/将来要件/候補/提案/未決/コード観測を区別。ID・日付・丸め・未知属性を保持。金融計算は純粋TypeScript、AIに任せない。
- 目標はSupabase唯一の正本、Driveはbackup/復元のみ。安全な切替完了まで旧同期維持。完全local-firstは不要、オフライン閲覧優先。
- secret/実データを出力しない。安全なテキスト描画、RLS/利用者分離。機能Disabledでデータ削除しない。
- 実装時は対象test＋build/lint。現在test scriptなし。報告は変更/検証/未解決/次IDだけ簡潔に。
## 必要な資料
| 作業 | 節 |
|---|---|
| 要件・承認・段階 | REQUIREMENTS.md B/R/N/U |
| 関数・固定行・所見 | LEGACY_MAP.md L/S |
| 保存・起動・連携・性能 | ARCHITECTURE.md A、REQUIREMENTS.md N07 |
| 見た目・設定・動き | DESIGN_SYSTEM.md D |
| 順序・受入 | TASKS.md 対象T |
基準SHA: main 4d8ddcb01923c7cd4ed48b625014531fa403903c / develop/react-migration 80573114175d3e5aca24f13f268db706525c2407。
根拠はLEGACY_MAP.md「検証記録」。v2でソース再調査なし。行番号は固定SHA専用。
