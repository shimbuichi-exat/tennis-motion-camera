# 進捗管理 — TennisFormCompare

> WBS.md のタスクIDに対応。完了したら `[x]` に変更する。

## Phase 0: プロジェクト初期化

- [x] 0.1 Android Studio プロジェクト作成（Empty Compose Activity）
- [x] 0.2 `gradle/libs.versions.toml` にライブラリバージョン集約
- [x] 0.3 パッケージ構成の雛形作成（空ディレクトリ＋README）
- [x] 0.4 Hilt導入と `TennisFormApplication` 作成
- [x] 0.5 Material 3テーマ設定（色・タイポグラフィ）
- [x] 0.6 Navigation Composeの初期グラフ設定（Library画面のみ）
- [x] 0.7 Timberセットアップ
- [x] 0.8 gitリポジトリ初期化、`.gitignore`整備
- [x] 0.9 リリース署名鍵生成と`signingConfig`設定

## Phase 1: MVP

### 1.1 データ層構築

- [ ] 1.1.1 Room: ClipEntity, MemoEntity, AnnotationEntity, ComparisonSessionEntity 定義
- [ ] 1.1.2 Dao 定義（Clip/Memo/Annotation）
- [ ] 1.1.3 AppDatabase 定義と DatabaseModule
- [ ] 1.1.4 TypeConverters（リスト→JSON等）
- [ ] 1.1.5 domain.modelクラス定義（Clip, Memo, Annotation）
- [ ] 1.1.6 Mapper実装（Entity↔domain.model）
- [ ] 1.1.7 Repository interface定義（domain）
- [ ] 1.1.8 RepositoryImpl実装
- [ ] 1.1.9 RepositoryModule（Hilt）

### 1.2 動画取り込み（FR-101, FR-103）

- [ ] 1.2.1 ClipFileStore実装（filesDir配下にコピー）
- [ ] 1.2.2 サムネイル生成（MediaMetadataRetriever）
- [ ] 1.2.3 ImportClipUseCase
- [ ] 1.2.4 ImportScreen UI（Photo Pickerを呼び出す）
- [ ] 1.2.5 メタデータ編集Bottom Sheet（タイトル・タグ）

### 1.3 ライブラリ画面（FR-102, FR-113）

- [ ] 1.3.1 LibraryViewModel（Flow購読）
- [ ] 1.3.2 LibraryScreen（LazyVerticalGrid）
- [ ] 1.3.3 タグ・撮影日フィルタ
- [ ] 1.3.4 クリップ削除（ロングプレス→確認ダイアログ）

### 1.4 単一動画再生（FR-104〜106）

- [ ] 1.4.1 ExoPlayer初期化ラッパー（単体用）
- [ ] 1.4.2 ClipDetailScreen（再生UI）
- [ ] 1.4.3 再生速度切替UI（0.1/0.25/0.5/1.0x）
- [ ] 1.4.4 フレーム送りボタン（次/前）

### 1.5 並列比較（FR-107, FR-108）

- [ ] 1.5.1 DualPlayerController実装
- [ ] 1.5.2 比較画面選択UI（クリップA/B選択）
- [ ] 1.5.3 CompareScreen（縦/横スプリットレイアウト）
- [ ] 1.5.4 同期コントロールバー（再生/停止/シーク）
- [ ] 1.5.5 ライフサイクル管理（onStop/onDestroy）

### 1.6 注釈描画（FR-109〜111）

- [ ] 1.6.1 DrawingState（Stroke型・正規化座標）
- [ ] 1.6.2 AnnotationCanvas（Canvas + pointerInput）
- [ ] 1.6.3 ツールバー（色・太さ・消しゴム）
- [ ] 1.6.4 CompareScreenへのオーバーレイ統合
- [ ] 1.6.5 注釈保存（DB）
- [ ] 1.6.6 注釈読み込み・復元
- [ ] 1.6.7 全消去ボタン

### 1.7 メモ機能（FR-112）

- [ ] 1.7.1 MemoEntity関連UseCase
- [ ] 1.7.2 メモ追加ダイアログ（タイムスタンプ自動付与）
- [ ] 1.7.3 メモ一覧（ClipDetail内タブ）
- [ ] 1.7.4 メモタップで該当時刻にシーク

### 1.8 仕上げ（FR-114）

- [ ] 1.8.1 エラーハンドリング統一（Result, Snackbar）
- [ ] 1.8.2 縦・横画面対応確認
- [ ] 1.8.3 ProGuard/R8ルール調整
- [ ] 1.8.4 リリースAPK生成と実機インストール検証

## Phase 2: 自動補助

- [ ] 2.1 ML Kit依存追加・モデルダウンロード設定
- [ ] 2.2 PoseDetectorWrapper（同期API）
- [ ] 2.3 動画フレーム取得（ExoPlayer→Bitmap）
- [ ] 2.4 PoseFrameEntity / DAO 追加 + マイグレーション
- [ ] 2.5 推論キャッシュ機構（クリップ単位）
- [ ] 2.6 骨格描画レイヤー（Canvas）
- [ ] 2.7 軸線計算ロジック（肩・腰・縦軸）
- [ ] 2.8 軸線描画
- [ ] 2.9 関節角度計算（肘・膝・肩）
- [ ] 2.10 角度数値オーバーレイ表示
- [ ] 2.11 バウンディングボックス算出（キーポイント包絡）
- [ ] 2.12 自動ズーム実装（Matrix変換）
- [ ] 2.13 自動位置合わせ（腰位置基準）
- [ ] 2.14 バックグラウンド推論UI（プログレス表示）
- [ ] 2.15 パフォーマンス調整（fast/accurateモード切替）

## Phase 3: 利便性向上

- [ ] 3.1 区間A-B指定UI
- [ ] 3.2 区間ループ再生
- [ ] 3.3 時間オフセット調整UI（スライダー）
- [ ] 3.4 オフセット保存（ComparisonSessionEntity）
- [ ] 3.5 左右反転トグル
- [ ] 3.6 ピンチズーム＋パン
- [ ] 3.7 注釈付きスクショ書き出し
- [ ] 3.8 音声録音機能
- [ ] 3.9 音声メモ再生
- [ ] 3.10 動画トリミング（Media3 Transformer）
- [ ] 3.11 データエクスポート（ZIP化）
- [ ] 3.12 データインポート（ZIP展開）

## Phase 4: AI分析・提案

- [ ] 4.1 キーポイント時系列のクエリ最適化
- [ ] 4.2 角度時系列計算
- [ ] 4.3 グラフ描画ライブラリ統合
- [ ] 4.4 DTW実装（または既存ライブラリ）
- [ ] 4.5 DTW結果の可視化（タイミングずれ表示）
- [ ] 4.6 弱点判定ルール定義（YAML or JSON辞書）
- [ ] 4.7 弱点判定エンジン
- [ ] 4.8 練習メニュー辞書
- [ ] 4.9 アドバイス画面UI
- [ ] 4.10 (任意) LLM API クライアント実装
- [ ] 4.11 (任意) APIキー設定UI
- [ ] 4.12 (任意) アドバイス生成プロンプト設計
