# Strata 2.3.0

Strata is a free, open-source Android file manager for power users: multi-pane browsing, archives, APK and DEX tools, a code editor, network storage and an encrypted vault. No ads, no accounts, no tracking.

## New features

- The music player now has a lyrics page: it reads a same-named `.lrc` file next to the song or embedded lyrics, highlights and follows the current line, pauses following while you drag, taps a line to seek, and offers a "Back to current" button.
- Audio files can be tag-edited from the long-press sheet and the selection more menu: title, artist, album, album artist, composer, genre, year, track, disc, comment, lyrics and the embedded cover.
- Text and hex editors now support multiple open files through a files panel: switch between files, minimize or keep sessions, close them, and open more files with the built-in picker.
- Font support: TTF files get their own icon, the font viewer has character presets across Latin/Chinese/digits/symbols plus an import action, and the drawer has a new Fonts manager.
- Long-press menus can create a home-screen shortcut for a file or folder.
- Delete dialogs offer a high-speed mode for local deletions (shown per MT's threshold, including large folders such as smali output).
- Database editor: Structure/Data table tabs, field/index/trigger overview, filter condition types, SQL example statements and execution timing.
- Sorting can now be saved for all folders, for the current pane, or for only the current folder, so each pane keeps its own order; pane orders persist across launches and are included in settings backup.
- A new Exit browse action closes the app; it is available in the bottom bar overflow and can be moved through toolbar customization.

## Improvements

- Audio cover thumbnails now fall back to explicit tag parsing, fixing previews for files with very large ID3 artwork or extra frames (such as `/sdcard/Music/起床号.mp3`).
- Plugin-declared archive formats are treated as ZIP containers during extraction, so opening contents from plugin archives no longer reports "Unsupported archive".
- DEX files get their own file icon.
- Clicking a `.url` file now extracts its address and opens the system text share sheet.
- Editor paging follows MT's standard: files up to 20,000,000 characters stay in one page.
- Settings → Root and Shizuku now offers a custom `su` command.
- Files opened from other apps now correctly resolve paths under shared storage's Android/data folders. When a file's location still cannot be reached, a details dialog explains why and offers root or Shizuku access, or saving a copy to Download.
- Release builds no longer fail on desktop-only ImageIO references inside the audio tag library.

- Fonts can be enabled from the Fonts manager; the enabled font is applied to all app UI text, with the system font as default.
- The music player cover/lyrics switch now uses horizontal swiping with tappable dots instead of text buttons.
- Editor open-files panels have an explicit close button and selected-file highlight; the explorer top bar has a text-editor button; switching back to a minimized file no longer shows a blank editor.
- Shortcut creation offers Home screen and sidebar bookmark shortcuts, declares the launcher shortcut permission, and explains the MIUI/HyperOS desktop-shortcut permission when a pinned shortcut is not created.
- The database editor handles BLOB cells without crashing (shown as `x'..'` hex), has Tables/Views/Indexes/Triggers tabs on its home page, and table rows show field and row counts.

- Cover/lyrics swiping no longer bounces after the page settles; lyrics auto-scroll starts only after the swipe ends.
- Selected rows in the editor open-files panel have proper inner padding.
- Shortcut creation now offers app-icon menu shortcuts (long-press the app icon, Android 7.1+) or home-screen shortcuts (forced on Android 7.0), plus selectable tap actions (open/locate/text editor/hex) and shortcut icons.

- Shortcut icons can use the same file/folder icon shown in the file list, and a new Shortcut manager page lists and deletes shortcuts.
- The text editor and Markdown preview now follow the enabled font.
- Fixed a crash when opening the Selection tab in Settings → Toolbar & menus.

- The explorer's text editor entry now lives in the overflow (three-dot) menu; on Android 7.0 shortcut creation only hides the app-icon-shortcut type while tap actions and icons remain selectable.

## Requirements

- Android 7.0 (API 24) or newer.
- arm64-v8a, armeabi-v7a or x86_64; the FFmpeg tools support arm64-v8a and x86_64 only.
