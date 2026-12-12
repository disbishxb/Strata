# Strata 2.0.0 — Plugins and polish

Strata 2.0.0 makes plugins a first-class feature and tightens LAN sharing.

## Highlights

- **Plugin packages (.strp)** — tap a package to preview and install it. Manifests declare their own credential, plugins are marked official or third-party, and duplicate credentials are rejected.
- **Declarative customization** — plugins can override strings, theme colors, the splash screen and file open handlers; add drawer shortcuts; hide drawer or settings entries; and bundle STGX grammars.
- **Safer plugin model** — plugin code is never executed. Installation previews the manifest, package size and path rules are enforced, and removing a plugin deletes only its own directory.
- **LAN sharing** — the share page now prefers the primary Wi-Fi or hotspot IPv4 address and keeps the displayed address in sync with the URL and QR code.
- **Archives** — create single-file `.xz` archives, fix the `.tar.xz` extraction crash, upgrade zstd for newer Android releases and 16 KB pages, browse `.tbz2/.txz/.tzst/.tlz4`, and scroll long format lists.
- **Sharing** — protect the browser page with a password, center the QR code, and show the FTP address on one line.
- **Open with Strata** — other apps can pick Strata in their document chooser and receive content URIs from the built-in file picker.
- **Self-update** — a new update page with changelog, ABI, checksum and direct APK download.
- **Release assets** — `SHA256SUMS.md` and direct per-ABI download links.
- **Fixes** — the plugin package sheet stays expanded after its preview loads, Markdown rendering works on Android 7/8, resource escaping is compatible with the ARM64 build tools, the last split volume opens the archive preview, Dhizuku access reports on or denied like root, and Strata no longer registers a system DocumentsUI provider.

## Notes

- Plugin format API is 2; packages built for the unreleased API 1 are not compatible.
- Requires Android 7.0 (API 24) or newer.

## Choose your ABI

Pick the build that matches your device. If unsure, use `arm64-v8a` (most phones since 2017) or `universal`.

| ABI | Best for | Download |
|---|---|---|
| `arm64-v8a` | Most modern phones | [Download](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-arm64-v8a.apk) |
| `armeabi-v7a` | Older 32-bit phones | [Download](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-armeabi-v7a.apk) |
| `x86_64` | Emulators and Chromebooks | [Download](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-x86_64.apk) |
| `universal` | Works on every ABI, larger file | [Download](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-universal.apk) |

All builds use the same signing key. Verify downloads with `SHA256SUMS.md`.

## legacy29 build

Some Android 10 devices cannot read public directories with the regular release build, so a separate `legacy29` build (targetSdk 29) is provided. Install the regular release first; only try `legacy29` if the regular build cannot read public directories. Files ending in `-legacy29.apk` are the fallback builds.
