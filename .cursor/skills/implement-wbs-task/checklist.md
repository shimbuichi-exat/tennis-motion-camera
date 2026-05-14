# 実装チェックリスト

WBS タスク実装完了時に確認する項目。

## アーキテクチャ

- [ ] 新規ファイルが `doc/ARCHITECTURE.md` のパッケージ構成に従っている
- [ ] レイヤー依存方向を守っている（presentation → domain → data）
- [ ] domain 層に Android SDK 依存がない
- [ ] Entity と domain.model が分離されている
- [ ] DB アクセスは Repository 経由のみ

## コーディング規約

- [ ] クラス・関数名が命名規約に従っている
- [ ] FR-ID コメントが実装コードに付与されている
- [ ] UI文字列が全て `strings.xml` に定義されている
- [ ] ログは `Timber` を使用（`Log.d` 未使用）
- [ ] ID は `UUID.randomUUID().toString()` で生成
- [ ] Dispatcher は DI 注入（`Dispatchers.IO` 直書き禁止）
- [ ] UseCase が `Result<T>` を返している

## Compose（UI タスクの場合）

- [ ] Composable 関数が UpperCamelCase
- [ ] 状態ホイスティングを実施（ViewModel 依存は Screen ルートのみ）
- [ ] Material 3 のカラー・タイポグラフィを使用
- [ ] PlayerView がある場合、Preview 時にプレースホルダー表示

## データ層（DB タスクの場合）

- [ ] DAO の戻り値が Flow（一覧取得時）
- [ ] Mapper（Entity ↔ domain.model）が存在
- [ ] 注釈座標が 0〜1 正規化

## ExoPlayer（動画タスクの場合）

- [ ] `release()` がライフサイクル終了時に呼ばれる
- [ ] 画面回転時のインスタンス管理が正しい

## 完了処理

- [ ] コンパイルが通る
- [ ] コミットメッセージが `[TaskID] 概要` 形式
- [ ] `doc/PROGRESS.md` の該当タスクが `[x]` に更新されている
