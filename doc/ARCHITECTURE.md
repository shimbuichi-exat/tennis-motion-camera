# プロジェクト構成書 — TennisFormCompare

> 本書はAI実装者向けの設計ガイドラインである。新規ファイル作成時のパッケージ、命名、依存方向、コーディング規約を本書に従うこと。

## 1. 技術スタック詳細

### 1.1 必須ライブラリと用途

| カテゴリ | ライブラリ | 用途 |
|---|---|---|
| 言語 | Kotlin | 全コード |
| UI | androidx.compose.* | UI構築 |
| UI Material | androidx.compose.material3 | デザインシステム |
| ナビゲーション | androidx.navigation:navigation-compose | 画面遷移 |
| 動画再生 | androidx.media3:media3-exoplayer | 動画再生 |
| 動画UI | androidx.media3:media3-ui | PlayerView |
| 動画変換 | androidx.media3:media3-transformer | トリミング（Phase 3） |
| DB | androidx.room:room-runtime / room-ktx | 永続化 |
| DI | com.google.dagger:hilt-android | 依存注入 |
| 画像 | io.coil-kt.coil3:coil-compose | サムネイル表示 |
| 非同期 | org.jetbrains.kotlinx:kotlinx-coroutines-* | コルーチン |
| ポーズ検出 | com.google.mlkit:pose-detection-accurate | Phase 2以降 |
| グラフ | co.yml:ycharts または vico | Phase 4のグラフ表示 |
| ロギング | com.jakewharton.timber:timber | デバッグログ |

> バージョンは `gradle/libs.versions.toml` に集約する。執筆時点の最新安定版を使うこと。

### 1.2 ビルド設定（要点）

```kotlin
// app/build.gradle.kts
android {
    namespace = "jp.idobata.tennismotioncamera"
    compileSdk = 36

    defaultConfig {
        applicationId = "jp.idobata.tennismotioncamera"
        minSdk = 31
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}
```

## 2. アーキテクチャ方針

### 2.1 採用アーキテクチャ
- **MVVM + 簡易Clean Architecture**
- 単一モジュール構成（個人開発のためマルチモジュール化はしない）
- 状態管理は `StateFlow` ベース、UI イベントは `Channel` または one-shot `Flow`

### 2.2 レイヤー
```
[UI(Compose)] → [ViewModel] → [UseCase] → [Repository] → [DataSource(Room / FileSystem / MLKit)]
```

### 2.3 依存方向の原則
- `presentation` → `domain` → `data` への一方向。
- `domain` 層は Android SDK や外部ライブラリに依存しない（Kotlin Pure）。
- `data` 層が外部ライブラリ（Room, ML Kit, ExoPlayer）と接する。

## 3. パッケージ構成

```
app/src/main/java/jp/idobata/tennismotioncamera/
├── TennisFormApplication.kt              # @HiltAndroidApp
├── MainActivity.kt                        # 単一Activity
│
├── core/                                  # 横断的関心事
│   ├── common/                            # 共通ユーティリティ
│   ├── ui/                                # 共通Composable, テーマ
│   │   ├── theme/                         # Color, Type, Theme
│   │   └── components/                    # 汎用コンポーネント
│   └── di/                                # Hiltモジュール
│       ├── DatabaseModule.kt
│       ├── RepositoryModule.kt
│       └── DispatcherModule.kt
│
├── domain/                                # ビジネスロジック層（Pure Kotlin）
│   ├── model/
│   │   ├── Clip.kt                        # 動画クリップ
│   │   ├── Memo.kt
│   │   ├── Annotation.kt
│   │   ├── PoseFrame.kt                   # キーポイント時系列（Phase 2+）
│   │   └── ComparisonSession.kt
│   ├── repository/                        # インターフェースのみ
│   │   ├── ClipRepository.kt
│   │   ├── MemoRepository.kt
│   │   ├── AnnotationRepository.kt
│   │   └── PoseRepository.kt              # Phase 2+
│   └── usecase/
│       ├── ImportClipUseCase.kt
│       ├── DeleteClipUseCase.kt
│       ├── GetClipsUseCase.kt
│       ├── SaveAnnotationUseCase.kt
│       ├── SaveMemoUseCase.kt
│       └── ...
│
├── data/                                  # データアクセス実装層
│   ├── local/
│   │   ├── AppDatabase.kt                 # @Database
│   │   ├── dao/
│   │   │   ├── ClipDao.kt
│   │   │   ├── MemoDao.kt
│   │   │   └── AnnotationDao.kt
│   │   ├── entity/                        # Room Entity（domain.modelとは分離）
│   │   │   ├── ClipEntity.kt
│   │   │   ├── MemoEntity.kt
│   │   │   └── AnnotationEntity.kt
│   │   └── converter/
│   │       └── Converters.kt              # TypeConverter
│   ├── file/
│   │   ├── ClipFileStore.kt               # 動画ファイル管理
│   │   └── ThumbnailGenerator.kt
│   ├── ml/                                # Phase 2+
│   │   ├── PoseDetectorWrapper.kt
│   │   └── PoseAnalyzer.kt
│   ├── mapper/                            # Entity ↔ domain.model 変換
│   │   ├── ClipMapper.kt
│   │   └── ...
│   └── repository/                        # domain.repository の実装
│       ├── ClipRepositoryImpl.kt
│       └── ...
│
├── feature/                               # 画面別UI層
│   ├── library/                           # ライブラリ画面
│   │   ├── LibraryScreen.kt
│   │   ├── LibraryViewModel.kt
│   │   ├── LibraryUiState.kt
│   │   └── components/
│   ├── detail/                            # クリップ詳細・単体再生
│   │   ├── ClipDetailScreen.kt
│   │   ├── ClipDetailViewModel.kt
│   │   └── ...
│   ├── compare/                           # 並列比較画面
│   │   ├── CompareScreen.kt
│   │   ├── CompareViewModel.kt
│   │   ├── CompareUiState.kt
│   │   └── components/
│   │       ├── DualPlayerLayout.kt
│   │       ├── SyncControlBar.kt
│   │       └── FrameStepControls.kt
│   ├── annotation/                        # 描画オーバーレイ
│   │   ├── AnnotationCanvas.kt
│   │   ├── AnnotationToolbar.kt
│   │   └── DrawingState.kt
│   ├── memo/                              # メモ編集
│   │   ├── MemoEditorScreen.kt
│   │   └── MemoListSection.kt
│   ├── import/                            # 動画取り込み
│   │   ├── ImportScreen.kt
│   │   └── ImportViewModel.kt
│   └── analysis/                          # Phase 4
│       ├── AngleChartScreen.kt
│       └── AdviceScreen.kt
│
└── navigation/
    ├── AppNavGraph.kt                     # ナビゲーション定義
    └── Destinations.kt                    # 画面定義(sealed)
```

### 3.1 パッケージ配置ルール
- 新しい画面を追加する場合は `feature/<screen_name>/` の下に作る。
- 新しいUseCaseは `domain/usecase/` に1ファイル1クラスで配置。
- DBへの直接アクセスはRepositoryImpl経由のみ。UseCaseやViewModelからDaoを直接触らない。

## 4. データモデル

### 4.1 主要エンティティ（Room）

```kotlin
@Entity(tableName = "clips")
data class ClipEntity(
    @PrimaryKey val id: String,           // UUID
    val title: String,
    val filePath: String,                  // アプリ内ストレージのパス
    val durationMs: Long,
    val widthPx: Int,
    val heightPx: Int,
    val createdAt: Long,
    val capturedAt: Long?,                 // 撮影日時(取得できれば)
    val shotType: String?,                 // FOREHAND / BACKHAND / SERVE / VOLLEY / OTHER
    val tags: String,                      // JSON配列文字列
    val note: String?,                     // クリップ全体への自由記入メモ
    val thumbnailPath: String?
)

@Entity(tableName = "memos",
    foreignKeys = [ForeignKey(
        entity = ClipEntity::class,
        parentColumns = ["id"],
        childColumns = ["clipId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("clipId")])
data class MemoEntity(
    @PrimaryKey val id: String,
    val clipId: String,
    val timestampMs: Long,                 // 動画内タイムスタンプ
    val text: String,
    val createdAt: Long
)

@Entity(tableName = "annotations",
    foreignKeys = [ForeignKey(
        entity = ClipEntity::class,
        parentColumns = ["id"],
        childColumns = ["clipId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("clipId")])
data class AnnotationEntity(
    @PrimaryKey val id: String,
    val clipId: String,
    val timestampMs: Long?,                // null=動画全体に適用
    val strokesJson: String,               // ストロークデータをJSON化
    val createdAt: Long
)

@Entity(tableName = "comparison_sessions")
data class ComparisonSessionEntity(
    @PrimaryKey val id: String,
    val clipAId: String,
    val clipBId: String,
    val offsetMs: Long,                    // 動画Bの時間オフセット
    val createdAt: Long,
    val title: String?
)

// Phase 2以降
@Entity(tableName = "pose_frames",
    indices = [Index(value = ["clipId", "timestampMs"], unique = true)])
data class PoseFrameEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clipId: String,
    val timestampMs: Long,
    val keypointsJson: String              // 33点の (x,y,z,confidence)
)
```

### 4.2 ストロークJSONフォーマット例

```json
[
  {
    "color": "#FF0000",
    "widthPx": 4.0,
    "points": [[0.12, 0.34], [0.13, 0.36], [0.14, 0.38]]
  }
]
```
> 座標は動画解像度に対する **0〜1の正規化座標** で保存する。これにより画面サイズ・ズーム変更後も再描画可能。

## 5. 画面遷移

```
[Library]
   ├─ [Import] (ギャラリーから選択 → ライブラリへ戻る)
   ├─ [ClipDetail] (単一動画再生 + メタデータ + メモ + 注釈)
   └─ [Compare] (2クリップ選択 → 比較画面)
            └─ [AnnotationOverlay] (比較画面内モード切替)
                    └─ [AnalysisGraph] (Phase 4)
```

NavGraph上のルート例：
- `library`
- `import`
- `clip/{clipId}`
- `compare?clipAId={a}&clipBId={b}`
- `analysis/{sessionId}`

## 6. 主要コンポーネント設計

### 6.1 並列再生（FR-107, FR-108）

```kotlin
class DualPlayerController @Inject constructor(
    @ApplicationContext private val context: Context
) {
    val playerA: ExoPlayer = ExoPlayer.Builder(context).build()
    val playerB: ExoPlayer = ExoPlayer.Builder(context).build()

    var syncEnabled: Boolean = true
    var offsetMsB: Long = 0L

    fun playBoth() { /* 同期考慮 */ }
    fun pauseBoth() { /* */ }
    fun seekBoth(timestampMs: Long) { /* B側はoffset適用 */ }
    fun setSpeed(speed: Float) { /* 両方に適用 */ }
    fun stepFrame(delta: Int) { /* フレーム単位移動 */ }
    fun release() { /* lifecycle終了時 */ }
}
```

ViewModelで保持し、Composeからは`PlayerView`に`exoPlayer`を渡す。

### 6.2 注釈Canvas（FR-109〜111）

- `Canvas` Composableで上から重ねる
- `pointerInput`で`detectDragGestures`を拾い、`DrawingState`にStrokeを追加
- 座標は正規化（0〜1）で保持

### 6.3 ポーズ検出（FR-201〜207）

- ExoPlayerの`VideoFrameMetadataListener`から各フレームのBitmapを取得
- ML Kit `PoseDetector` をバックグラウンドで実行
- 結果は`PoseFrameEntity`にキャッシュ
- 描画は注釈Canvasと同じレイヤー戦略

## 7. 権限とマニフェスト

```xml
<uses-permission android:name="android.permission.READ_MEDIA_VIDEO" />
<uses-permission android:name="android.permission.READ_MEDIA_AUDIO" />  <!-- Phase 3 音声メモ -->
<uses-permission android:name="android.permission.RECORD_AUDIO" />     <!-- Phase 3 -->
```

> minSdk=31 のため `READ_EXTERNAL_STORAGE` のフォールバックは不要。

ネット通信は **Phase 4のLLM連携機能を実装する場合のみ** `<uses-permission android:name="android.permission.INTERNET" />` を追加する。

## 8. コーディング規約

| 項目 | 規約 |
|---|---|
| パッケージ | 小文字、複数形は避ける（`feature/library` ◯, `feature/libraries` ✗） |
| クラス名 | UpperCamelCase。Screen=`〇〇Screen`、ViewModel=`〇〇ViewModel`、UseCase=`動詞名詞UseCase` |
| Composable関数 | UpperCamelCase。状態は引数で受け取り、ViewModel直接依存はScreenルートのみ |
| UiState | data class、`sealed interface UiState`は画面遷移的な状態のみに使用 |
| Coroutine | suspendはUseCase/Repositoryで完結。ViewModelは`viewModelScope` |
| Dispatcher | `DispatcherModule`から注入。直接`Dispatchers.IO`を書かない |
| Resource文字列 | 全て`strings.xml`に定義。ハードコードしない |
| ログ | `Timber`を使用。`Log.d`直書きは避ける |
| ID生成 | `UUID.randomUUID().toString()` |
| 例外 | UseCaseで`Result<T>`を返す方針。クラッシュは握りつぶさない |

## 9. テスト方針

| レイヤー | テスト種別 |
|---|---|
| domain/usecase | JUnit 単体テスト |
| data/repository | Room in-memory DB を使った統合テスト |
| ViewModel | `kotlinx-coroutines-test` でテスト |
| UI | 必要に応じてCompose UI Test。**個人用なので網羅は不要**、要件の核となる画面のみ |

## 10. 注意点

- **ExoPlayerは2インスタンス同時使用**になるので、ライフサイクル管理（特に`release()`）を確実に行うこと。画面回転時のレイドオフに注意。
- **動画ファイルパス**は`Context.filesDir`配下に保存し、`FileProvider`は使わない（個人用のため）。
- **ML Kitのモデルダウンロード**は初回起動時にバックグラウンドで行う。
- **Compose Previewで動画**は再生できないため、`PlayerView`はPreview時にPlaceholder表示する分岐を入れること。
- **APKの署名**: デバッグキー or 自己署名のreleaseキーで運用。鍵は`signing/`ディレクトリ（gitignore）に置く。
