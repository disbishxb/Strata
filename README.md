<p align="right">
  <sub>🌐 <b>English</b> · <a href="README_CN.md">简体中文</a> · <a href="README_RU.md">Русский</a> · <a href="README_FA.md">فارسی</a> · <a href="README_JA.md">日本語</a></sub>
</p>

<p align="center">
  <img src=".github/assets/poster.png" alt="Strata, the free, open-source file manager for Android" width="100%">
</p>

<p align="center">
  <a href="https://github.com/disbishxb/Strata/actions/workflows/build.yml"><img src="https://github.com/disbishxb/Strata/actions/workflows/build.yml/badge.svg" alt="Build"></a>
  <a href="https://github.com/disbishxb/Strata/releases"><img src="https://img.shields.io/github/v/release/disbishxb/Strata?color=0F3D2E&label=release" alt="Latest release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-AGPL--3.0-0F3D2E" alt="License: AGPL-3.0"></a>
  <a href="https://github.com/disbishxb/Strata"><img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 7.0+"></a>
</p>

# Strata

**Strata** is a free, open-source file manager for Android with the tools power users need: two panes, archives, APK and DEX editing, a code editor, network storages and an encrypted vault. No ads, no accounts, no tracking.

**Solo maintained** → This fork is currently maintained by one person alone, and collaboration is welcome. Forked from upstream [Strata](https://github.com/CluvexStudio/Strata). Issues and pull requests are welcome here.

Contributions are welcome — the project is currently maintained by a single person, so help with maintenance, reports, pull requests and translations is especially appreciated. See [CONTRIBUTING.md](CONTRIBUTING.md) for details.

## Features

- **Files**: two panes side by side, per-pane sorting, incoming-file access details and an Exit action, drag and drop onto folders, root and Shizuku access, recycle bin, search by name (plain, glob or regex) or by content, batch rename, bookmarks, permissions, symbolic links, split and merge, checksums, file encryption
- **File transfer**: send content directly to nearby Strata devices on the same Wi-Fi — discover devices automatically or enter a private IP address; choose files with the built-in or system picker, pick photos, videos and audio, installed apps, text or clipboard content, and packaged folders; accept or decline incoming transfers and follow progress; name this device, restore the default receive folder, and keep transferring in the background with a notification, a task-sidebar entry and a floating window
- **Archives**: open and extract ZIP, 7z, RAR, TAR, GZ, XZ, ZST, LZ4 and more; create ZIP, 7z and TAR archives (plain, GZ, BZ2, XZ or ZST), with passwords for ZIP and 7z; edit files inside ZIP archives without unpacking them
- **APK tools**: app details, split APK install, signing (v1–v3) with saved or imported keys, cloning with a new name and icon, DEX and smali editing, Java decompilation, manifest and resource editing
- **Apps**: installed apps, with force stop, disable, hide and suspend through root, Shizuku or Dhizuku — whichever the phone allows
- **Editors and viewers**: code editor with syntax highlighting, hex editor, PDF reader, image viewer, music and video player, font viewer, Markdown preview, 9-patch editor, color picker, file comparison
- **Network**: FTP, SFTP, SMB and WebDAV right in the panes, plus Wi-Fi sharing with an FTP server or a browser file manager, and direct content transfer between Strata devices
- **Code runner**: run and build code in many languages through Termux
- **Privacy**: an encrypted vault opened with your password or fingerprint, app lock, secure screen; files never leave your phone unless you send them
- **Languages**: English, Persian (fully right-to-left), Russian, Chinese (Simplified) and Japanese
- **Design**: Material 3 Expressive with dynamic wallpaper colors, palette styles, light and dark themes and a pure black mode

## Download

- [GitHub Releases](https://github.com/disbishxb/Strata/releases) — signed release builds
- [Latest CI debug build](https://github.com/disbishxb/Strata/actions/workflows/build.yml) — built on every push

## Requirements

Android 7.0 (API 24) or newer, on arm64-v8a, armeabi-v7a or x86_64. Prebuilt APKs come from the CI: a debug build on every push, signed release builds on `v*` tags.

## Documentation

- [File type extensions (`.stgx`)](docs/stgx/stgx.md)
- [Plugins (`.strp`)](docs/plugin/plugin.md)
- [Release notes](docs/release-notes/)
- Architecture and routing: [English](docs/routing/en/00-overview.md) · [简体中文](docs/routing/zh-rCN/00-overview.md)

## Building

You need the Android SDK with an NDK, Rust with the Android targets and `cargo-ndk`, and JDK 17. `native/fetch-pdfium.sh` downloads PDFium and verifies its SHA-256.

The shell scripts below run on Linux, macOS or WSL. Add Android targets for the ABIs you need.

```bash
rustup target add aarch64-linux-android armv7-linux-androideabi x86_64-linux-android
cargo install cargo-ndk
native/fetch-pdfium.sh
native/build.sh
./gradlew :app:assembleDebug
```

Release builds take their key from `keystore.properties`; without it Gradle signs with the debug key. Add `-Pstrata.splitApks=true` for per-ABI APKs.

## Support the developer

Strata is free and open source. If it saves you time and you'd like to help it grow, you can send a donation to the address below. Every bit of support is appreciated. Thank you!

| Payment method | Address |
|---|---|
| Alipay | `https://qr.alipay.com/fkx194307kvvcomtlpvu67a` |
| Appreciation QR | In the app: **Settings → Support the developer** |

The same link is shown as a QR code in the app under **Settings → Support the developer** (Fork maintainer). That page also lists the original author's TRX/USDT, BNB Smart Chain and TON wallet addresses.

## Acknowledgements

Strata is built on third-party projects and assets listed in the app under **Settings → About Strata**. In particular:

- **UI and foundation** — Jetpack Compose, AndroidX and Material 3; Kotlin, kotlinx.coroutines and kotlinx.serialization; MaterialKolor; Coil; Telephoto; Media3 (ExoPlayer).
- **Editors and APK/DEX tooling** — sora-editor and language-textmate; Oniguruma; jadx; smali and baksmali; dex2jar; D8 (R8 project) with its bundled ASM, Guava, fastutil and kotlinx-metadata; apksig; ARSCLib.
- **Archives, crypto and file formats** — Bouncy Castle; Apache Commons Compress and Commons Net; XZ for Java; zstd-jni; zip4j; UnRAR; dshz-archive (the DSHZ container and its recovery support); [gshz-java](https://github.com/disbishxb/gshz-java) and [gshz-archive](https://github.com/disbishxb/gshz-archive) (the GSHZ indexed archive format and its Java library).
- **Networking** — sshj; smbj; smbj-rpc (dcerpc); OkHttp and okhttp-digest; dnsjava; Apache FtpServer and MINA; Ktor.
- **File transfer** — [LocalSend](https://localsend.org/) (Apache-2.0), which inspired the nearby file transfer experience.
- **Android integration and media** — libsu; Shizuku; Dhizuku; Multiplatform Markdown Renderer; PDFium (pdfium-binaries build); interface sounds and illustrations made with ElevenLabs.

Each component keeps its own license; the full list and licenses are shown in the app.

Special thanks to [LocalSend](https://localsend.org/) for the file transfer inspiration, to [BiliPai](https://github.com/jay3-yy/BiliPai) for the contributor section inspiration, to [MT Manager](https://mt2.cn/) for the inspiration behind many of Strata's power-user workflows, to the upstream [Strata](https://github.com/CluvexStudio/Strata) project and its contributors, and to everyone who reports issues, translates or contributes to this fork.

## License

Strata is licensed under the [GNU AGPL v3.0 or later](LICENSE). Third-party components keep their own licenses; they are listed in the app under **Settings → About Strata**.
