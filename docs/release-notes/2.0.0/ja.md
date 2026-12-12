# Strata 2.0.0 — プラグインと仕上げ

Strata 2.0.0 はプラグインを主要機能にし、LAN 共有を改善しました。

## ハイライト

- **プラグインパッケージ（.strp）** — パッケージをタップしてプレビューし、インストールできます。マニフェストが独自の資格情報を持ち、公式または第三者として表示され、重複する資格情報は拒否されます。
- **宣言的なカスタマイズ** — 文字列、テーマ色、スプラッシュ、ファイルを開く処理を上書きし、ドロワーのショートカット追加、ドロワーや設定項目の非表示、STGX 文法の同梱ができます。
- **より安全なプラグイン模型** — プラグインのコードは実行しません。インストール前にマニフェストを表示し、パッケージサイズとパス規則を検査し、削除はプラグイン自身のディレクトリだけに限定します。
- **LAN 共有** — 共有画面はメインの Wi-Fi またはテザリングの IPv4 を優先し、表示アドレスを URL と QR コードに一致させます。
- **アーカイブ** — 単一ファイル `.xz` の作成、`.tar.xz` 展開クラッシュの修正、新しい Android と 16 KB ページ向けの zstd 更新、`.tbz2/.txz/.tzst/.tlz4` の閲覧、形式リストのスクロール。
- **共有** — ブラウザページのパスワード、QR コードを中央に、FTP アドレスを 1 行表示。
- **Strata で開く** — 他のアプリのファイル選択画面から Strata を選び、内蔵ピッカーが content URI を返します。
- **アップデート** — 変更履歴、ABI、チェックサム、APK 直リンクを備えた新しい更新ページ。
- **リリース資産** — `SHA256SUMS.md` と ABI 別の直リンク。
- **修正** — プラグインパッケージのシートがプレビュー読み込み後も展開されたままになり、Markdown は Android 7/8 で動作し、リソースのエスケープは ARM64 ビルドツールと互換になりました。分割アーカイブの最後の巻もプレビューを開けるようになり、Dhizuku のアクセス状態は root と同様にオンまたは拒否を表示し、Strata はシステムの DocumentsUI プロバイダーを登録しなくなりました。

## 注意

- プラグイン形式 API は 2 です。未公開の API 1 向けパッケージとは互換性がありません。
- Android 7.0（API 24）以上が必要です。

## ABI を選ぶ

端末に合ったビルドを選んでください。迷ったら `arm64-v8a`（2017 年以降のほとんどの端末）または `universal` を選んでください。

| ABI | 対象 | ダウンロード |
|---|---|---|
| `arm64-v8a` | ほとんどの最新端末 | [ダウンロード](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-arm64-v8a.apk) |
| `armeabi-v7a` | 古い 32 ビット端末 | [ダウンロード](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-armeabi-v7a.apk) |
| `x86_64` | エミュレーターと Chromebook | [ダウンロード](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-x86_64.apk) |
| `universal` | すべての ABI で動作、ファイルは大きめ | [ダウンロード](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-universal.apk) |

すべて同じ署名鍵です。`SHA256SUMS.md` でダウンロードを検証できます。

## legacy29 ビルド

一部の Android 10 端末では、通常の release ビルドでパブリックディレクトリを読み取れないため、別途 `legacy29`（targetSdk 29）ビルドを用意しています。まず通常の release 版をインストールし、パブリックディレクトリを読み取れない場合にのみ `legacy29` を試してください。ファイル名が `-legacy29.apk` で終わるものが予備ビルドです。
