# Strata 2.2.1

Strata is a free, open-source Android file manager for power users: multi-pane browsing, archives, APK and DEX tools, a code editor, network storage and an encrypted vault. No ads, no accounts, no tracking.

## New features

- Code plugins can use Strata's built-in file picker through the new `pick` host APIs, with single-file, multi-file, directory and save modes.
- Code plugins can register background tasks on Strata's task board (progress, cancellation, hiding to the task panel and task notifications) and check or request the notification permission through the host; plugin API version is now 4.

## Improvements

- Plugin menu entries close the drawer before opening plugin pages, and drawer swipe gestures remain available on plugin pages so the sidebar no longer covers the plugin UI.
- The build workflow is triggered only by pushes, and experimental Gradle project-option warnings are suppressed.

## Requirements

- Android 7.0 (API 24) or newer.
- arm64-v8a, armeabi-v7a or x86_64; the FFmpeg tools support arm64-v8a and x86_64 only.
