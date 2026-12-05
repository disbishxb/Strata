# Strata 1.0.0 — Community Fork

Strata is a free, open-source Android file manager for power users: dual-pane browsing, archives, APK and DEX tools, a code editor, network storage and an encrypted vault. No ads, no accounts, no tracking.

This community fork is based on upstream Strata 1.0.0 and adds the features below.

## Highlights

- **App controls** — browse installed apps with filters and sorting, then force-stop, disable/enable, hide/unhide or suspend/unsuspend them. Works through Root, Shizuku, Dhizuku, or a privileged system install; the backend is remembered per app.
- **Choose how APKs install** — use the system installer, Root, Shizuku, Dhizuku or a third-party installer. Enable several methods, order them by priority and fall back automatically. Split APKs are supported; APK details show minimum and target Android versions, and signing can use v3.
- **Restricted folders** — open `Android/data` and `Android/obb`, including Strata's own folders. Files can be opened, searched, shared, exported and installed by staging through the cache when direct access is unavailable.
- **Advanced search** — match names by Contains, Exact, Plain text, Glob or Regex, with content, type, size, date and hidden-file filters. Restricted folders are searchable too.
- **File-list export** — export folders, files and archives together with absolute or relative paths, recursive or one-level scans, encoding/BOM choice, optional archive contents and joined volume sets.
- **Safer file operations** — resolve rename conflicts by swapping names, deleting the target, or renaming the target to `.bak`; tap a `.bak` file to restore it; optionally keep a timestamped backup before saving text files.
- **Checksums and properties** — verify CRC32, MD5, SHA-1 and SHA-256 against a pasted value. Edit owner/group with searchable pickers, apply changes recursively and set modification time.
- **Archive volumes** — recognize `.zip.001` and `.7z.001` sets, create split archives by size or part count, stop treating ordinary `.001` files as archives, and keep split ZIPs read-only.
- **Sharing** — share local, Root and Shizuku paths over HTTP or FTP, including restricted folders when access allows. Browser mode shows a QR code and a 6-digit pairing code, can receive uploads, and supports HTTP Range/ETag.
- **Command runner** — run Termux commands with a chosen working directory, save favorites (name, command, auto-run), cancel runs, and hand interactive commands to Termux.
- **Markdown preview** — adjust text size, jump between headings from an outline, and handle external links, remote images and oversized files safely.
- **Custom syntax (STGX)** — import, export and delete TextMate grammars; manage built-in and external syntaxes; get icons and colors per extension.
- **Drawer storage and start folders** — stow rarely used drawer entries in a storage box, reorder them, and set separate start folders for the left and right panes.
- **In-app updates** — check GitHub Releases, compare versions, pick the APK for your ABI, download with progress and launch the installer.
- **Password memory** — optionally remember archive passwords per archive instead of reusing one password across different archives.
- **Japanese UI** — full Japanese translation; English, Simplified Chinese, Russian, Persian and Japanese are supported.

## Behavior changes

- Hidden files are shown by default.
- Root installation is now opt-in (off by default).
- Enabled install backends are tried in priority order; if none is available, Strata falls back to the system installer.

## Also improved

- Better text encoding detection (UTF-8, windows-1252, GB and others) with readable charset names.
- Icons for APK bundles and STGX syntax files.
- The support page shows fork wallet QR codes and can save them to the gallery.

## Requirements

- Android 7.0 (API 24) or newer.
- arm64-v8a, armeabi-v7a or x86_64.
- Dhizuku-based app control and installation require Android 8.0+ and a working Dhizuku setup.

## Installation

1. Download the APK for your device ABI from Releases.
2. If the upstream Strata build is installed, uninstall it first: this fork is signed with a different key. Back up your data before uninstalling.
3. Install and open.

### legacy29 build

Some Android 10 devices cannot read public directories with the regular release build, so a separate `legacy29` build (targetSdk 29) is provided. Install the regular release first; only try `legacy29` if the regular build cannot read public directories. The files ending in `-legacy29.apk` are the fallback builds.

## Links

- [All releases](https://github.com/disbishxb/Strata/releases)
- [Source code](https://github.com/disbishxb/Strata)
- [Report an issue](https://github.com/disbishxb/Strata/issues)
- Based on [upstream Strata](https://github.com/CluvexStudio/Strata) · AGPL-3.0
