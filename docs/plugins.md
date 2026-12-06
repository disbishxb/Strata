# Strata plugins

A plugin is a `.strp` file: a ZIP archive with `manifest.json` at its root (or inside a single top-level folder). Strata never executes plugin code. A plugin can override text, theme colours, the launch splash, the handler used to open selected file extensions, hide built-in UI entry points, add drawer shortcuts and bundle `.stgx` grammars.

## Install and remove

Tap a `.strp` file in the file list to open the plugin package sheet, review its manifest, and install it. The same sheet is opened from **Plugins** in the drawer with the `+` button. Each plugin owns one directory:

```
files/plugins/<id>/
```

Uninstalling deletes that directory and the grammars the plugin installed, so no separate registry has to be cleaned. Installing a package with the same `id` offers to replace it.

Every package declares its own **credential** in `manifest.json`. The credential is stored with the plugin and does not change when plugin files are edited, so two plugins with the same display name remain distinguishable. Two installed plugins cannot share one credential; installing such a package is rejected. Credentials beginning with `strata.official.` are reserved for plugins published by the Strata maintainers and are shown as **Official**; everything else is shown as **Third-party**. This is an identifier, not a signature check.

## manifest.json

```json
{
  "id": "com.example.zpaq",
  "name": "ZPAQ tools",
  "version": "1.0",
  "author": "Example",
  "description": "Registers .zpaq files with a ZPAQ viewer.",
  "credential": "com.example.zpaq.tools",
  "api": 2
}
```

`id` must match `[A-Za-z0-9][A-Za-z0-9._-]{0,63}`. `credential` must match `[A-Za-z0-9][A-Za-z0-9._-]{3,127}`. `api` is currently `1` or `2`; new fields are optional and unknown fields are ignored, so the format can grow without breaking installed plugins.

## strings.json

Maps Android string resource names to replacements. Both short names and `string/name` are accepted.

```json
{
  "explorer_internal_storage": "My storage",
  "plugin_title": "Extensions"
}
```

Overrides are applied through the context resources while at least one enabled plugin provides them. Format arguments are preserved with `%1$s`, `%d`, and so on; a replacement containing a literal `%` falls back to the unformatted text instead of crashing.

## ui.json

```json
{
  "accent": "#FF2D6A4F",
  "wallpaperColors": false,
  "splash": {
    "title": "ZPAQ tools",
    "subtitle": "loading…",
    "color": "#FF102A1E",
    "image": "splash.png",
    "sound": "start.mp3",
    "durationMs": 1800
  },
  "hideDrawer": ["PLUGINS", "GRAMMAR"],
  "hideSettings": ["ABOUT"],
  "shortcuts": [
    { "title": "ZPAQ help", "url": "https://example.com/zpaq", "icon": "link" }
  ]
}
```

`accent` replaces the theme seed and turns wallpaper colour extraction off unless `wallpaperColors` is set to `true`. Splash images and sounds are resolved inside the plugin directory; `durationMs` is clamped to 600–5000 ms.

`hideDrawer` takes `DrawerComponent` names (`LANGUAGES`, `RUN_COMMAND`, `APPS`, `COLOR_PICKER`, `SIGNING_KEYS`, `PLUGINS`, `GRAMMAR`, `DRAWER_BOX`). `hideSettings` takes `SettingsPage` names (`LANGUAGE`, `APPEARANCE`, `FILE_LIST`, …). Hidden entries stay in the app but are no longer shown, which is enough to customise the shell without deleting code.

`shortcuts` adds entries to the drawer under **Plugin shortcuts**. `url` is opened with an `ACTION_VIEW` intent; `icon` accepts `link`, `web`, `url`, `terminal` or `folder`.

## actions.json

```json
{
  "open": {
    "zpaq": { "type": "builtin", "opener": "ARCHIVE_VIEWER" },
    "zpaq2": {
      "type": "intent",
      "action": "android.intent.action.VIEW",
      "package": "com.example.zpaq",
      "mime": "application/x-zpaq"
    }
  }
}
```

Keys are file extensions without a dot; `*` is a fallback. `builtin` accepts the openers Strata already has (`ARCHIVE_VIEWER`, `TEXT_EDITOR`, `HEX_EDITOR`, `PDF_READER`, …). `intent` receives a `content://` URI with read permission. An unmatched or failed handler falls back to Strata's normal open logic. A plugin can therefore send an unknown archive type such as `.zpaq` to its own viewer without adding code to Strata.

## Grammars

Put `.stgx` files in the package root or in `grammars/`. They are copied to `files/stgx_extensions/<id>__<name>.stgx` when the plugin is installed or enabled and removed when it is disabled or uninstalled.

## Limits

- Archive size: 64 MB; archive entries: 2000; manifest: 256 KB.
- Paths containing `..` or absolute entries are rejected.
- String overrides are capped at 20,000 characters each.
- Plugin code is never executed; capabilities are declarative JSON only.
