# Strata 3.0.0

Strata is a free, open-source Android file manager for power users: multi-pane browsing, archives, APK and DEX tools, a code editor, network storage and an encrypted vault. No ads, no accounts, no tracking.

## New features

- File transfer: the Wi-Fi sharing page now keeps transfers alive when you leave the quick transfer screen. An ongoing notification, a new task-sidebar entry and a floating window (requesting the display-over-other-apps permission when needed) let you keep sending or receiving while doing something else. The receive folder has a Restore default action, device names can be customised, and the selection menu keeps the built-in and system pickers for files, photos, videos, audio, installed apps, text/clipboard and packaged folders.
- Device name: a custom device name is used by file transfer so other devices see the name you choose instead of the hardware model.
- Contributor section redesign: Settings → About keeps the rounded shell and contributor count, while the inside becomes a honeycomb avatar wall with a soft glow, recenter and fullscreen buttons and a focus pill for the centered contributor. The contributor details dialog keeps its content and matches the new card style.
- The text editor item in the main overflow menu is now text-only, without an icon.
- All READMEs were refreshed: a compact one-line language switcher at the top, the file transfer feature in the list, and links to release notes and architecture docs.
- Tapping a contributor avatar while the honeycomb wall is zoomed in or in fullscreen no longer exits fullscreen or resets the zoom; the details dialog opens over the current view.

## Notes

- File transfer sends content in plaintext between Strata devices on the same trusted local network, without going through the internet.
- The file transfer experience was inspired by LocalSend (Apache-2.0).
- The contributor section's visuals were inspired by BiliPai.

## Acknowledgements

Thanks to [LocalSend](https://localsend.org/) (Apache-2.0) for inspiring file transfer, and to [BiliPai](https://github.com/jay3-yy/BiliPai) for inspiring the contributor section redesign.

## Requirements

- Android 7.0 (API 24) or newer.
- arm64-v8a, armeabi-v7a or x86_64; the FFmpeg tools support arm64-v8a and x86_64 only.
