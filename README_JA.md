<p align="right">
  <sub>🌐 <a href="README.md">English</a> · <a href="README_CN.md">简体中文</a> · <a href="README_RU.md">Русский</a> · <a href="README_FA.md">فارسی</a> · <b>日本語</b></sub>
</p>

<p align="center">
  <img src=".github/assets/poster_JA.png" alt="ストラタ — Android 向けの無料オープンソースファイルマネージャー" width="100%">
</p>

<p align="center">
  <a href="https://github.com/disbishxb/Strata/actions/workflows/build.yml"><img src="https://github.com/disbishxb/Strata/actions/workflows/build.yml/badge.svg" alt="ビルド"></a>
  <a href="https://github.com/disbishxb/Strata/releases"><img src="https://img.shields.io/github/v/release/disbishxb/Strata?color=0F3D2E&label=release" alt="最新リリース"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-AGPL--3.0-0F3D2E" alt="ライセンス: AGPL-3.0"></a>
  <a href="https://github.com/disbishxb/Strata"><img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 7.0+"></a>
</p>

# ストラタ Strata

**ストラタ** は、パワーユーザー向けの機能を備えた Android 用の無料オープンソースファイルマネージャーです。2 ペイン、アーカイブ、APK と DEX の編集、コードエディタ、ネットワークストレージ、暗号化保管庫を提供します。広告なし、アカウントなし、トラッキングなし。

**ひとりで維持** → このフォークは現在ひとりで維持しており、協力していただける方を歓迎します。上流の [Strata](https://github.com/CluvexStudio/Strata) からのフォークです。不具合報告やプルリクエストはこのリポジトリで受け付けています。

コントリビュートを歓迎します。現在はひとりで維持しているため、メンテナンス、不具合報告、プルリクエスト、翻訳への協力を特に歓迎します。詳しくは [CONTRIBUTING.md](CONTRIBUTING.md) をご覧ください。

## 機能

- **ファイル**: 並列 2 ペイン、ペインごとの並べ替え、外部から開いたファイルの場所の詳細、終了アクション、フォルダへのドラッグ＆ドロップ、root・Shizuku アクセス、ゴミ箱、名前（プレーン・glob・正規表現）または内容による検索、一括名前変更、ブックマーク、権限、シンボリックリンク、分割と結合、チェックサム、ファイル暗号化
- **ファイル転送**: 同じ Wi-Fi 上の近くの Strata 端末へコンテンツを直接送信 — 端末の自動検出またはプライベート IP アドレスの入力、内蔵またはシステムの選択画面でのファイル選択に加え、写真・動画・音声・インストール済みアプリ・テキスト/クリップボード・まとめて送るフォルダーに対応。受信前に確認し、進捗を表示します。端末名の変更、受信フォルダーの既定値への復元、通知・タスクサイドバー・フローティングウィンドウでのバックグラウンド転送にも対応します
- **アーカイブ**: ZIP、7z、RAR、TAR、GZ、XZ、ZST、LZ4 などのオープンと展開。ZIP、7z、TAR（無圧縮・GZ・BZ2・XZ・ZST）の作成、ZIP と 7z はパスワード対応。ZIP 内のファイルを展開せずに編集
- **APK ツール**: アプリ情報、split APK のインストール、保存済みまたは読み込んだキーでの署名（v1〜v3）、新しい名前とアイコンでの複製、DEX と smali の編集、Java デコンパイル、Manifest とリソースの編集
- **アプリ**: インストール済みアプリの一覧。root・Shizuku・Dhizuku 経由で強制停止、無効化、非表示、一時停止（端末が対応する範囲で）
- **エディタとビューア**: シンタックスハイライト付きコードエディタ、hex エディタ、PDF リーダー、画像ビューア、音楽・動画プレーヤー、フォントビューア、Markdown プレビュー、9-patch エディタ、カラーピッカー、ファイル比較
- **ネットワーク**: ペイン内で直接 FTP、SFTP、SMB、WebDAV を利用。さらに FTP サーバーまたはブラウザ内ファイルマネージャーによる Wi-Fi 共有と、Strata 端末どうしのコンテンツ転送
- **コードランナー**: Termux を通じて多数の言語でコードを実行・ビルド
- **プライバシー**: パスワードまたは指紋で開く暗号化保管庫、アプリロック、セキュア画面。自分で送信しない限り、ファイルは端末の外に出ません
- **言語**: 英語、ペルシア語（完全な RTL）、ロシア語、中国語（簡体字）、日本語
- **デザイン**: Material 3 Expressive、壁紙の色を反映したダイナミックカラー、パレットスタイル、ライトテーマとダークテーマ、純黒モード

## ダウンロード

- [GitHub Releases](https://github.com/disbishxb/Strata/releases) — 署名済みリリース版
- [最新の CI デバッグ版](https://github.com/disbishxb/Strata/actions/workflows/build.yml) — push ごとにビルド

## 動作条件

Android 7.0（API 24）以降、arm64-v8a・armeabi-v7a・x86_64。ビルド済み APK は CI が生成します（push ごとにデバッグ版、`v*` タグで署名済みリリース版）。

## ドキュメント

- [ファイル拡張子（`.stgx`）](docs/stgx/stgx.md)
- [プラグイン（`.strp`）](docs/plugin/plugin.md)
- [リリースノート](docs/release-notes/)
- アーキテクチャとルーティング: [English](docs/routing/en/00-overview.md) · [简体中文](docs/routing/zh-rCN/00-overview.md)

## ビルド

NDK 付きの Android SDK、Android ターゲットと `cargo-ndk` を入れた Rust、JDK 17 が必要です。`native/fetch-pdfium.sh` は PDFium をダウンロードして SHA-256 を検証します。

以下の shell スクリプトは Linux、macOS、WSL で実行します。Android ターゲットは必要な ABI に応じて追加してください。

```bash
rustup target add aarch64-linux-android armv7-linux-androideabi x86_64-linux-android
cargo install cargo-ndk
native/fetch-pdfium.sh
native/build.sh
./gradlew :app:assembleDebug
```

リリースビルドは `keystore.properties` のキーを使います。ない場合は Gradle がデバッグキーで署名します。`-Pstrata.splitApks=true` を付けると ABI ごとの APK をビルドします。

## 開発者を支援

ストラタ は無料のオープンソースです。時間の節約に役立ち、成長を支えたい場合は、以下のアドレスに寄付を送ることができます。あらゆる支援に感謝します。ありがとうございます！

| 支払い方法 | アドレス |
|---|---|
| Alipay | `https://qr.alipay.com/fkx194307kvvcomtlpvu67a` |
| 感謝コード | アプリ内：**設定 → 開発者を支援** |

同じリンクはアプリ内で QR コードとして表示されます: **設定 → 開発者を支援 → フォークのメンテナー**。同じページに原作者の TRX/USDT、BNB Smart Chain、TON のウォレットアドレスも掲載されています。

## 謝辞

ストラタは **設定 → ストラタについて** に記載されたサードパーティのプロジェクトや素材に支えられています。主なものは次のとおりです。

- **UI と基盤** — Jetpack Compose、AndroidX、Material 3、Kotlin、kotlinx.coroutines、kotlinx.serialization、MaterialKolor、Coil、Telephoto、Media3（ExoPlayer）。
- **エディタと APK/DEX ツール** — sora-editor、language-textmate、Oniguruma、jadx、smali、baksmali、dex2jar、D8（R8 プロジェクト）と同梱の ASM・Guava・fastutil・kotlinx-metadata、apksig、ARSCLib。
- **アーカイブ、暗号、ファイル形式** — Bouncy Castle、Apache Commons Compress、Apache Commons Net、XZ for Java、zstd-jni、zip4j、UnRAR、dshz-archive（DSHZ コンテナとその復元サポート）、[gshz-java](https://github.com/disbishxb/gshz-java) と [gshz-archive](https://github.com/disbishxb/gshz-archive)（GSHZ インデックス形式とその Java ライブラリ）。
- **ネットワーク** — sshj、smbj、smbj-rpc（dcerpc）、OkHttp、okhttp-digest、dnsjava、Apache FtpServer、MINA、Ktor。
- **ファイル転送** — [LocalSend](https://localsend.org/)（Apache-2.0）が近くの端末へのファイル転送の着想を与えました。
- **Android 統合とメディア** — libsu、Shizuku、Dhizuku、Multiplatform Markdown Renderer、PDFium（pdfium-binaries ビルド）、UI 効果音とイラスト（ElevenLabs）。

各コンポーネントはそれぞれのライセンスを保持します。完全な一覧とライセンスはアプリ内に表示されます。

ファイル転送の着想を与えてくれた [LocalSend](https://localsend.org/)、貢献者セクションの着想を与えてくれた [BiliPai](https://github.com/jay3-yy/BiliPai)、ストラタの多くのパワーユーザー向け機能に着想を与えてくれた [MT Manager](https://mt2.cn/)、上流の [Strata](https://github.com/CluvexStudio/Strata) プロジェクトとそのコントリビューター、そして問題報告・翻訳・貢献をしてくださるすべての方に特別な感謝を表します。

## ライセンス

ストラタ は [GNU AGPL v3.0 以降](LICENSE) の下でライセンスされています。サードパーティ製コンポーネントはそれぞれのライセンスを保持します。それらはアプリ内の **設定 → ストラタについて** に記載されています。
