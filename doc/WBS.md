# WBS — TennisFormCompare

> 各タスクは「タスクID / 内容 / 成果物 / 完了条件 / 工数目安 / 依存」を含む。工数は個人開発で1日2〜3時間ペース想定の目安。AIに作業させる場合は1タスク1コミットを推奨。

## フェーズマップ

| フェーズ | 目的 | 期間目安 | 関連要件ID |
|---|---|---|---|
| Phase 0 | 環境準備・プロジェクト雛形 | 0.5週 | — |
| Phase 1 | MVP（並列再生＋注釈＋メモ） | 2週 | FR-101〜117 |
| Phase 2 | 自動補助（ポーズ検出・自動ズーム） | 2週 | FR-201〜207 |
| Phase 3 | 利便性向上 | 2週 | FR-301〜309 |
| Phase 4 | AI分析・提案 | オープン | FR-401〜406 |

---

## Phase 0: プロジェクト初期化

| ID | タスク | 成果物 | 完了条件 | 工数 | 依存 |
|---|---|---|---|---|---|
| 0.1 | Android Studio プロジェクト作成（Empty Compose Activity） | プロジェクト雛形 | `./gradlew :app:assembleDebug`が成功 | 1h | — |
| 0.2 | `gradle/libs.versions.toml`にライブラリバージョン集約 | libs.versions.toml | 全モジュールが参照する形になっている | 2h | 0.1 |
| 0.3 | パッケージ構成の雛形作成（空ディレクトリ＋README） | パッケージツリー | ARCHITECTURE.md通りの構成 | 1h | 0.1 |
| 0.4 | Hilt導入と `TennisFormApplication` 作成 | Application/Modules | DI動作確認 | 1h | 0.2, 0.3 |
| 0.5 | Material 3テーマ設定（色・タイポグラフィ） | core/ui/theme | サンプル画面で色適用確認 | 1h | 0.3 |
| 0.6 | Navigation Composeの初期グラフ設定（Library画面のみ） | AppNavGraph | Library画面が起動時に表示される | 1h | 0.5 |
| 0.7 | Timberセットアップ | Timber Tree | Logcatに出力される | 0.5h | 0.4 |
| 0.8 | gitリポジトリ初期化、`.gitignore`整備 | .git, .gitignore | 不要ファイルがコミット対象外 | 0.5h | 0.1 |
| 0.9 | リリース署名鍵生成と`signingConfig`設定 | keystore（gitignore） | `assembleRelease`成功 | 1h | 0.1 |

**Phase 0完了条件**: 空のLibrary画面が起動し、リリースAPKがビルドできる状態。

---

## Phase 1: MVP

### 1.1 データ層構築

| ID | タスク | 成果物 | 完了条件 | 工数 | 依存 | 関連FR |
|---|---|---|---|---|---|---|
| 1.1.1 | Room: ClipEntity, MemoEntity, AnnotationEntity, ComparisonSessionEntity 定義 | data/local/entity/* | コンパイル通過 | 2h | 0.4 | — |
| 1.1.2 | Dao 定義（Clip/Memo/Annotation） | data/local/dao/* | Flow返却シグネチャ含む | 2h | 1.1.1 | — |
| 1.1.3 | AppDatabase 定義と DatabaseModule | data/local/AppDatabase, di | DBファイル生成確認 | 1h | 1.1.2 | — |
| 1.1.4 | TypeConverters（リスト→JSON等） | Converters | コンパイル通過 | 1h | 1.1.1 | — |
| 1.1.5 | domain.modelクラス定義（Clip, Memo, Annotation） | domain/model/* | Pure Kotlin | 1h | — | — |
| 1.1.6 | Mapper実装（Entity↔domain.model） | data/mapper/* | 単体テスト | 2h | 1.1.5 | — |
| 1.1.7 | Repository interface定義（domain） | domain/repository/* | — | 1h | 1.1.5 | — |
| 1.1.8 | RepositoryImpl実装 | data/repository/* | 単体テスト通過 | 3h | 1.1.6, 1.1.7 | — |
| 1.1.9 | RepositoryModule（Hilt） | di/RepositoryModule | DI動作 | 0.5h | 1.1.8 | — |

### 1.2 動画取り込み（FR-101, FR-103）

| ID | タスク | 成果物 | 完了条件 | 工数 | 依存 | 関連FR |
|---|---|---|---|---|---|---|
| 1.2.1 | ClipFileStore実装（filesDir配下にコピー） | data/file/ClipFileStore | コピー動作確認 | 2h | 1.1.9 | FR-101 |
| 1.2.2 | サムネイル生成（MediaMetadataRetriever） | ThumbnailGenerator | JPEG出力 | 2h | 1.2.1 | FR-101 |
| 1.2.3 | ImportClipUseCase | domain/usecase | URI→Clip保存完了 | 1h | 1.2.2 | FR-101 |
| 1.2.4 | ImportScreen UI（Photo Pickerを呼び出す） | feature/import | 動画選択フロー成立 | 2h | 1.2.3 | FR-101 |
| 1.2.5 | メタデータ編集Bottom Sheet（タイトル・タグ） | feature/import | 編集→保存 | 2h | 1.2.4 | FR-103 |

### 1.3 ライブラリ画面（FR-102, FR-113）

| ID | タスク | 成果物 | 完了条件 | 工数 | 依存 | 関連FR |
|---|---|---|---|---|---|---|
| 1.3.1 | LibraryViewModel（Flow購読） | feature/library/LibraryViewModel | StateFlow出力 | 2h | 1.1.9 | FR-102 |
| 1.3.2 | LibraryScreen（LazyVerticalGrid） | feature/library/LibraryScreen | サムネイル一覧表示 | 3h | 1.3.1 | FR-102 |
| 1.3.3 | タグ・撮影日フィルタ | components/FilterBar | フィルタ動作 | 2h | 1.3.2 | FR-102 |
| 1.3.4 | クリップ削除（ロングプレス→確認ダイアログ） | components | 削除完了 | 2h | 1.3.2 | FR-113 |

### 1.4 単一動画再生（FR-104〜106）

| ID | タスク | 成果物 | 完了条件 | 工数 | 依存 | 関連FR |
|---|---|---|---|---|---|---|
| 1.4.1 | ExoPlayer初期化ラッパー（単体用） | feature/detail | 再生動作 | 2h | 1.1.9 | FR-104 |
| 1.4.2 | ClipDetailScreen（再生UI） | feature/detail | 再生/停止/シーク | 3h | 1.4.1 | FR-104 |
| 1.4.3 | 再生速度切替UI（0.1/0.25/0.5/1.0x） | components/SpeedSelector | 各速度動作 | 1h | 1.4.2 | FR-105 |
| 1.4.4 | フレーム送りボタン（次/前） | components/FrameStepControl | 1フレーム単位移動 | 3h | 1.4.2 | FR-106 |

### 1.5 並列比較（FR-107, FR-108）

| ID | タスク | 成果物 | 完了条件 | 工数 | 依存 | 関連FR |
|---|---|---|---|---|---|---|
| 1.5.1 | DualPlayerController実装 | feature/compare | 2インスタンス同時動作 | 4h | 1.4.1 | FR-107 |
| 1.5.2 | 比較画面選択UI（クリップA/B選択） | feature/compare/SelectionScreen | 選択して比較画面へ遷移 | 2h | 1.3.2 | FR-107 |
| 1.5.3 | CompareScreen（縦/横スプリットレイアウト） | feature/compare/CompareScreen | 両動画表示 | 4h | 1.5.1, 1.5.2 | FR-107 |
| 1.5.4 | 同期コントロールバー（再生/停止/シーク） | components/SyncControlBar | 同期トグル切替動作 | 3h | 1.5.3 | FR-108 |
| 1.5.5 | ライフサイクル管理（onStop/onDestroy） | — | リーク無し | 1h | 1.5.3 | FR-107 |
| 1.5.6 | 比較セッション保存/復元UseCase + UI | SaveSessionUseCase, LoadSessionUseCase, UI | セッション保存→復元で同じクリップペア+オフセットが再現 | 3h | 1.5.3 | FR-115 |
| 1.5.7 | 個別シークバーUI（同期OFF時にA/B独立シーク） | SyncControlBar拡張 | 同期OFF→2本のシークバーで個別操作可能 | 2h | 1.5.4 | FR-116 |
| 1.5.8 | 手動位置合わせ（「ここで揃える」ボタン + オフセット算出） | AlignButton, CompareViewModel拡張 | ボタン押下でオフセットが算出・保存され同期再生 | 3h | 1.5.7 | FR-117 |

### 1.6 注釈描画（FR-109〜111）

| ID | タスク | 成果物 | 完了条件 | 工数 | 依存 | 関連FR |
|---|---|---|---|---|---|---|
| 1.6.1 | DrawingState（Stroke型・正規化座標） | feature/annotation/DrawingState | データ構造完成 | 1h | — | FR-109 |
| 1.6.2 | AnnotationCanvas（Canvas + pointerInput） | feature/annotation | 線が描ける | 3h | 1.6.1 | FR-109 |
| 1.6.3 | ツールバー（色・太さ・消しゴム） | feature/annotation/AnnotationToolbar | 切替動作 | 2h | 1.6.2 | FR-109 |
| 1.6.4 | CompareScreenへのオーバーレイ統合 | feature/compare | 比較画面に重ねて描ける | 2h | 1.6.2, 1.5.3 | FR-109 |
| 1.6.5 | 注釈保存（DB） | SaveAnnotationUseCase | 永続化される | 2h | 1.1.9 | FR-110 |
| 1.6.6 | 注釈読み込み・復元 | feature/compare | 再起動後復元 | 2h | 1.6.5 | FR-110 |
| 1.6.7 | 全消去ボタン | components | 動作確認 | 0.5h | 1.6.4 | FR-111 |

### 1.7 メモ機能（FR-112）

| ID | タスク | 成果物 | 完了条件 | 工数 | 依存 | 関連FR |
|---|---|---|---|---|---|---|
| 1.7.1 | MemoEntity関連UseCase | SaveMemoUseCase等 | — | 1h | 1.1.9 | FR-112 |
| 1.7.2 | メモ追加ダイアログ（タイムスタンプ自動付与） | feature/memo | テキスト保存 | 2h | 1.7.1 | FR-112 |
| 1.7.3 | メモ一覧（ClipDetail内タブ） | feature/memo/MemoListSection | 一覧表示 | 2h | 1.7.2 | FR-112 |
| 1.7.4 | メモタップで該当時刻にシーク | feature/detail | シーク動作 | 1h | 1.7.3 | FR-112 |

### 1.8 仕上げ（FR-114）

| ID | タスク | 成果物 | 完了条件 | 工数 | 依存 | 関連FR |
|---|---|---|---|---|---|---|
| 1.8.1 | エラーハンドリング統一（Result, Snackbar） | core/common | クラッシュなし | 2h | 全機能 | NFR-10 |
| 1.8.2 | 縦・横画面対応確認 | — | レイアウト崩れなし | 2h | — | NFR-06 |
| 1.8.3 | ProGuard/R8ルール調整 | proguard-rules.pro | release動作 | 1h | — | NFR-09 |
| 1.8.4 | リリースAPK生成と実機インストール検証 | app-release.apk | 動作確認 | 1h | 1.8.3 | FR-114 |

**Phase 1完了条件**: 動画を取り込み、ライブラリから2本選んで並列再生・フレーム送り・注釈・メモができ、APKを配布できる。

---

## Phase 2: 自動補助

| ID | タスク | 成果物 | 完了条件 | 工数 | 依存 | 関連FR |
|---|---|---|---|---|---|---|
| 2.1 | ML Kit依存追加・モデルダウンロード設定 | build.gradle, AndroidManifest | 起動時準備完了 | 2h | Phase 1 | FR-201 |
| 2.2 | PoseDetectorWrapper（同期API） | data/ml | 静止画→33点取得 | 3h | 2.1 | FR-201 |
| 2.3 | 動画フレーム取得（ExoPlayer→Bitmap） | feature/compare/FrameExtractor | 任意時刻のBitmap取得 | 4h | 2.2 | FR-201 |
| 2.4 | PoseFrameEntity / DAO 追加 + マイグレーション | data/local | DB更新 | 2h | 2.2 | FR-207 |
| 2.5 | 推論キャッシュ機構（クリップ単位） | data/repository/PoseRepository | 2回目高速 | 3h | 2.4 | FR-207 |
| 2.6 | 骨格描画レイヤー（Canvas） | feature/annotation/PoseOverlay | 33点+骨格表示 | 3h | 2.3 | FR-202 |
| 2.7 | 軸線計算ロジック（肩・腰・縦軸） | domain/usecase/ComputeAxisUseCase | 軸線座標返却 | 2h | 2.3 | FR-203 |
| 2.8 | 軸線描画 | feature/annotation/AxisOverlay | 表示確認 | 2h | 2.7 | FR-203 |
| 2.9 | 関節角度計算（肘・膝・肩） | ComputeAngleUseCase | 数値出力 | 2h | 2.3 | FR-204 |
| 2.10 | 角度数値オーバーレイ表示 | feature/annotation/AngleHud | 表示確認 | 2h | 2.9 | FR-204 |
| 2.11 | バウンディングボックス算出（キーポイント包絡） | ComputeBoundingBoxUseCase | bbox取得 | 1h | 2.3 | FR-205 |
| 2.12 | 自動ズーム実装（Matrix変換） | feature/compare/AutoZoomTransformer | 両動画でサイズ揃う | 4h | 2.11 | FR-205 |
| 2.13 | 自動位置合わせ（腰位置基準） | AutoZoomTransformer拡張 | 平行移動が適用 | 2h | 2.12 | FR-206 |
| 2.14 | バックグラウンド推論UI（プログレス表示） | components | UI崩れなし | 2h | 2.5 | FR-207 |
| 2.15 | パフォーマンス調整（fast/accurateモード切替） | settings | NFR-02達成 | 3h | 2.5 | NFR-02 |

**Phase 2完了条件**: 比較画面で骨格・軸線・関節角度が表示され、自動ズームで2動画の被写体サイズが揃う。

---

## Phase 3: 利便性向上

| ID | タスク | 成果物 | 完了条件 | 工数 | 依存 | 関連FR |
|---|---|---|---|---|---|---|
| 3.1 | 区間A-B指定UI | feature/compare/LoopControl | A点B点設定可能 | 3h | Phase 1 | FR-301 |
| 3.2 | 区間ループ再生 | DualPlayerController拡張 | B到達でAへジャンプ | 2h | 3.1 | FR-301 |
| 3.3 | 時間オフセット調整UI（スライダー） | feature/compare/OffsetSlider | ±5秒設定可能 | 3h | Phase 1 | FR-302 |
| 3.4 | オフセット保存（ComparisonSessionEntity） | data/repository | 永続化 | 2h | 3.3 | FR-302 |
| 3.5 | 左右反転トグル | feature/compare | 反転表示 | 2h | Phase 1 | FR-303 |
| 3.6 | ピンチズーム＋パン | feature/compare/ZoomableBox | 2本指操作動作 | 4h | Phase 1 | FR-304 |
| 3.7 | 注釈付きスクショ書き出し | core/common/SnapshotExporter | ギャラリーに画像保存 | 3h | Phase 1 | FR-305 |
| 3.8 | 音声録音機能 | feature/memo/AudioRecorder | 録音→保存 | 4h | Phase 1 | FR-306 |
| 3.9 | 音声メモ再生 | feature/memo/AudioPlayer | 再生動作 | 2h | 3.8 | FR-306 |
| 3.10 | 動画トリミング（Media3 Transformer） | feature/detail/TrimmerScreen | 切り出した動画保存 | 5h | Phase 1 | FR-307 |
| 3.11 | データエクスポート（ZIP化） | core/common/ExportManager | ZIP出力 | 4h | Phase 1 | FR-308 |
| 3.12 | データインポート（ZIP展開） | core/common/ImportManager | 別端末で復元成功 | 4h | 3.11 | FR-309 |

**Phase 3完了条件**: 練習・分析に必要な周辺機能が揃い、端末間でデータを持ち運べる。

---

## Phase 4: AI分析・提案

| ID | タスク | 成果物 | 完了条件 | 工数 | 依存 | 関連FR |
|---|---|---|---|---|---|---|
| 4.1 | キーポイント時系列のクエリ最適化 | PoseRepository | クリップ全体取得が高速 | 2h | Phase 2 | FR-401 |
| 4.2 | 角度時系列計算 | ComputeAngleSeriesUseCase | 配列出力 | 2h | 4.1 | FR-402 |
| 4.3 | グラフ描画ライブラリ統合 | feature/analysis | グラフ表示 | 4h | 4.2 | FR-402 |
| 4.4 | DTW実装（または既存ライブラリ） | domain/usecase/DtwMatchUseCase | スコア算出 | 5h | 4.1 | FR-403 |
| 4.5 | DTW結果の可視化（タイミングずれ表示） | feature/analysis | 表示 | 3h | 4.4 | FR-403 |
| 4.6 | 弱点判定ルール定義（YAML or JSON辞書） | assets/weakness_rules.json | 辞書ファイル完成 | 4h | — | FR-404 |
| 4.7 | 弱点判定エンジン | domain/usecase/DetectWeaknessUseCase | フラグ出力 | 4h | 4.2, 4.6 | FR-404 |
| 4.8 | 練習メニュー辞書 | assets/drill_dictionary.json | 弱点↔メニュー対応 | 3h | 4.6 | FR-405 |
| 4.9 | アドバイス画面UI | feature/analysis/AdviceScreen | 結果表示 | 3h | 4.7, 4.8 | FR-405 |
| 4.10 | (任意) LLM API クライアント実装 | data/remote/LlmClient | API疎通 | 4h | 4.7 | FR-406 |
| 4.11 | (任意) APIキー設定UI | feature/settings | 設定保存 | 2h | 4.10 | FR-406 |
| 4.12 | (任意) アドバイス生成プロンプト設計 | prompts/advice_prompt.md | 期待出力に近い | 3h | 4.10 | FR-406 |

**Phase 4完了条件**: 角度グラフと弱点・練習メニュー提案が表示される。LLM連携は任意。

---

## クリティカルパス

```
Phase 0 → 1.1(データ層) → 1.2/1.4 → 1.5(並列再生) → 1.6(注釈) → 1.8(APK)
                                              ↓
                                           Phase 2(2.1〜2.5基盤 → 2.6以降)
                                                          ↓
                                                       Phase 3 (並行可)
                                                          ↓
                                                       Phase 4
```

並行できる作業：
- 1.3(Library) は 1.2 と並行可能
- 1.6(注釈) と 1.7(メモ) は並行可能
- Phase 3 の各機能（3.1〜3.12）は独立性が高く、好きな順で着手可能

## マイルストーン

| MS | 内容 | 関連完了 |
|---|---|---|
| M1 | 動画を取り込んで再生できる | 1.4完了 |
| M2 | 2動画を並べて比較できる | 1.5完了 |
| M3 | 注釈とメモが書ける（MVP完成） | Phase 1完了 |
| M4 | 骨格と軸線が自動描画される | 2.8完了 |
| M5 | 自動ズームで被写体サイズが揃う | 2.13完了 |
| M6 | 周辺機能完備 | Phase 3完了 |
| M7 | 簡易AI分析が動く | Phase 4 4.9完了 |

## AIへの依頼時の推奨単位

- **小タスク**: 1行（例: `1.6.2 AnnotationCanvas実装`）を渡し、ARCHITECTURE.mdとREQUIREMENTS.mdの該当部分を併せて参照させる。
- **中タスク**: セクション単位（例: `1.6全て`）。実装の一貫性が出やすい。
- **大タスク**: フェーズ単位は推奨しない。コンテキストが膨大になり品質が落ちる。

## 状況管理用テンプレート

タスク状況を `PROGRESS.md` に記載する場合の例：

```
- [x] 0.1 Android Studio プロジェクト作成
- [x] 0.2 libs.versions.toml
- [ ] 0.3 パッケージ構成雛形
```
