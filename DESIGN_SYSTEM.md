# DESIGN_SYSTEM — 維持する見た目と管理方法（v2）
基準: main `4d8ddcb01923c7cd4ed48b625014531fa403903c`、2026-12-04 JST。React側 `80573114175d3e5aca24f13f268db706525c2407` はスターターで、Finbooのデザインは未移植。
**観測**はv1の固定CSS/DOM（v2再調査なし）。computed style/画面比較は未実施。D1–D6は初回M1の互換基準、D7–D10はユーザー決定に基づく後続M3要件/設計案。正式デザインは原則1種類、過去版はGitで管理する。

## D1 正本となるスタイル
初期の緑・Material You・Liquid Glass・Bentoの定義を最終デザインと誤認しない。後方cascadeと!importantがある。
- 最初の色/フォント/アニメーション: [index.html:59–220](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L59-L220)。
- 白黒基調の `fin-mono`: [index.html:1038–1110](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L1038-L1110)。
- 最終調整 `fin-mono-final`: [index.html:13319–13514](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L13319-L13514)。白い面、細線、小さい角、短く弾まない動き。
- メニュー/ホーム折畳み/Chartテーマの最後のJS: [index.html:13515–13564](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L13515-L13564)。
これらを照合して移植し、古いCSS層をそのまま何段もコピーしない。inline!importantや局所変数による例外は画面比較で確認する。

## D2 観測した主要トークン
下表はroot/body.darkの主要な最終宣言。コンポーネント局所上書きは別途あり。

| 意味（現行名） | Light | Dark | 根拠 |
|---|---|---|---|
| ページ --bg | #f6f6f6 | #0a0a0a | 1041 / 13328 |
| 面 --card | #ffffff | #141414 | 1041 / 13329 |
| 補助面 --card2 | #f6f6f6 | #1e1e1e | 1041 / 13330 |
| 線 --border | #111111 | #4a4a4a | 1042 / 13333 |
| 薄線 --border2 | #e2e2e2 | #2e2e2e | 1042 / 13334 |
| 文字 --text | #111111 | #f5f5f5 | 1043 / 13335 |
| 補助文字 --text2 | #555555 | #b8b8b8 | 1043 / 13336 |
| 弱文字 --text3 | #8c8c8c | #8e8e8e | 1043 / 13337 |
| 主操作 --primary | #111111 | #f5f5f5 | 1045 / 13338 |
| 主操作文字 --primary-text | #ffffff | #111111 | 1045 / 13339 |
| 成功/収入 --green | #1d7a4a | #5ccf93 | 1046 / 1057 |
| 危険/支出 --red | #c8372d | #ff7b70 | 1046 / 1057 |
| 注意 --amber | #9a6a00 | #e0b050 | 1046 / 1057 |
| easing --ease-ios/--ease-out/--spring | cubic-bezier(.2,0,0,1) | 同左 | 13322–13324 |

表の各行はD1の固定リンク内。例外: .wc-card / #pane-ai>.cardは局所--borderや--text3を指定（[index.html:13355–13380](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L13355-L13380)）。全カードが表どおりとは限らない。
通常card/stat-cardは1px線・radius4px・shadowなし（1064）。buttonは高さ44px以上・radius2px・13px/700（1083）。ホーム収支は52px/800（1074）。大きな数字はtabular-nums。
フォントはFigtree / Noto Sans JP系（59–61）、--serifによる既存上書きもある（[index.html:624–657](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L624-L657)）。名前だけでserif書体に置換しない。

## D3 画面・共通部品
- ホーム: 収支hero、ポイント、予算、カテゴリ予算、引落/銀行/固定費、グラフ。末尾JSに「詳細を表示/閉じる」の折畳み（13544–13560）。
- ウォレット: カード→請求詳細、明細preview→一覧、検索/手段chips/一括選択。PC tableとmobile rowは同じview modelから描画。
- ポイント、カレンダー、資産、AI、キャンペーン、設定を保持。設定に同期/import/カスタマイズを集約。
- mobileは下部nav、追加メニューにcalendar/ai/campaign/sync（13520）。768px以上は左rail、1100px以上の調整あり（13487–13498）。safe-areaは64–70と1097–1099。
- 提案共通部品: Button、IconButton、Card、StatValue、Badge、Field、Dialog/Sheet、Toast、EmptyState、SyncStatus。ビジネスロジックを内包しない。
- 全画面に空データ/未入力/読込/失敗/readonly/未同期状態を設計する。残高nullと0、見込と確定を視覚的にも区別する。

## D4 動き
観測: row-in .22s、overlay .2s、easingはD2、ripple非表示（[index.html:13464–13470](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L13464-L13470)、[index.html:13509–13513](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L13509-L13513)）。
旧JSがinline animationや独自count-upを設定する箇所もある（[index.html:3510–3545](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L3510-L3545)、[index.html:10113–10124](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L10113-L10124)）。全モーションが0.2秒に統一済みとはしない。
提案: motion.cssにduration/easingを集約。transform/opacity中心にし、計算・保存・同期をアニメーション完了に依存させない。prefers-reduced-motionでは移動/拡大/count-upを抑え、即時の値を提示。OS設定変更も反映する。
古いbounce・rippleを復活させず、既存の最終意図を基準に画面比較する。

## D5 管理と変更容易性（提案）
`tokens.css`: 色・線・radius・font・spacing。 `motion.css`: 時間・曲線・reduced-motion。
`ui/`: 共通部品。 `features/*`: 配置と機能固有表示。ロゴはasset registry、利用者の色/画像はsettings adapter。
初期spacing候補は4/8/12/16/24/32pxだが、旧画面の厳密な共通scaleではない。採用時に実画面とのずれを確認する。
ブランド変更はtoken/registryで完結させ、計算やデータ保存を編集させない。画像base64はドキュメントや巨大TSXに埋め込まない。
TailwindはlegacyでCDN利用。React側には未導入。CSS Modules/通常CSSによる整理を初期案とし、Tailwind採用は未決とする。

## D6 アクセシビリティ・受入
以下は改善提案。旧版で達成済みとは扱わない。
- IconButtonに名前、Dialogに見出し/フォーカストラップ/Escape/閉じた後のfocus復元。タブ/メニュー状態をariaで伝える。
- keyboard、長い日本語、桁の多い金額、200%拡大、色覚に依存しないラベルで確認。
- 旧viewportはuser-scalable=no（[index.html:4–5](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/index.html#L4-L5)）。移行で拡大制限を外す差分を記録する。
- 390px、768px、1280pxは提案検証幅。light/dark、空/通常/多件数、readonly/reduced-motionを比較。
- rootテーマ色とmanifestの緑が不一致（[manifest:10–11](https://github.com/HatoPhin/finboo/blob/4d8ddcb01923c7cd4ed48b625014531fa403903c/manifest.json#L10-L11)）。PWA見た目調整として記録し、manifest ID/start_url変更とは分ける。
安全な隔離fixtureで視覚baselineを作成してから受入。実ユーザーセッションで旧アプリを起動しない。

## D7 統一UX・設定可能性（B07–B09）
Web/Android/iOSで情報構造・操作の意味・デザインコンセプトを統一。WindowsはWeb。画面幅/OSに合わせたnavigationやsafe-areaは共通コンセプトの適応であり、別の正式テーマを増やさない。
初回既定値はD1–D6を維持。その後にthemeColor、density、dashboard項目/順序を設定化。配色は文字/状態色の可読性を検証し、利用者カスタム設定と「別デザインコンセプト」を分ける。
提案: dashboardを安定したwidgetIdの並びとして保存し、計算selectorと配置を分離。hide/Disabledでも設定と金融データは残す。初期値への復帰は見た目の設定だけを対象にする。
ドラッグ配置・複数dashboardはF。まず順序変更操作で同じlayout modelを使い、後でdrag/keyboard操作を追加できる境界を設ける。既存BentoとOS widgetは別物。
コンセプト全体の変更はtokenだけで足りないlayout/部品の変更も想定し、domainへ依存させない。大規模変更は事前承認。

## D8 動きの設定（B09、M3）
D4の旧最終CSSは初回互換baseline。後続で以下の4段階と速度を共通motion policyへまとめる。
| レベル | 方針 |
|---|---|
| 無効 | 装飾animation/transition/count-upを停止。状態変化は即時表示 |
| 最小 | 必要なfeedback中心。大きな移動/拡大を使わない |
| 標準 | 通常の遷移と操作feedback。初期の見た目はD4を比較基準 |
| リッチ | 任意の豊かな演出。数字/保存結果の提示を遅らせない |
速度設定は共通duration倍率の提案、範囲/既定値はU11。timeout/同期/計算の時間には適用しない。
OSのreduced-motionは利用者がリッチを選んでも優先し、移動/拡大を抑える。設定変更を再起動なしで反映、無効時もfocus/処理状態を明確にする。初回移行で全演出を追加しない。

## D9 起動・Labs・更新の表示（B08/B11/B12）
起動画面で認証・最新データ・主要集計の準備状態を表示。準備完了までhomeの値を確定表示しない。未認証/timeout/再試行/cache閲覧を区別。AIはhome表示をブロックしない（ARCH A6）。
LabsはStable/Beta/Experimental/Disabledを説明付きで表示。Disabledでは関連データが保持されることを伝え、復帰時に設定を復元する。破壊的削除をtoggleへ紐付けない。
軽微更新は入力/保存/復元中を避けた安全時に適用。大規模更新は変更概要・互換影響・適用操作を提示。計算仕様変更/DB/認証/機能削除/大規模デザインの承認規則を更新UIで迂回しない。指定タスク内のfinboo-next/への互換移植は許可し回帰テストで検証する。

## D10 モバイル・ウィジェットと後続受入
OSウィジェットは高優先F、CapacitorはK。M1基盤後にfinboo-next/内のmock UI/操作開発は先行可能。実データ接続はM2正本切替・認証検証完了と別途接続許可の後。共通tokenとTypeScript計算結果を使う方針だが、OS側UI実装の共有を保証しない。
金額非表示、閲覧・ショートカット・可能な範囲の操作を設計。古い値/未認証/取得失敗の状態を含む。詳細操作や安全な更新ができない場合はアプリへ誘導。
後続の受入: theme/density/順序変更と復帰、4段階×速度×reduced-motion、Disabled→再有効、起動失敗/cache、編集中更新延期、widget金額非表示を各タスクで検証。M1完了条件へ将来機能を混ぜない。

性能目標はREQUIREMENTS.md N07を参照。起動画面の初回描画とhome準備完了を別計測し、画面切替/検索/登録受付をアニメーション速度やサーバー保存完了と混同しない。M1の比較とM3の設定拡張後に検証する。
