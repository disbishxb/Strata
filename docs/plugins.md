# Strata plugins

A plugin is a `.strp` file: a ZIP archive with `manifest.json` at its root (or inside a single top-level folder). Strata never executes plugin code. A plugin can override text, theme colours, the launch splash and the handler used to open selected file extensions, and can bundle `.stgx` grammars.

## Install and remove

Open **Plugins** from the drawer, tap **+**, and choose a `.strp` package with Strata's own picker. Each plugin owns one directory:

```
files/plugins/<id>/
```

Uninstalling deletes that directory and the grammars the plugin installed, so no separate registry has to be cleaned. Reinstalling the same `id` asks before replacing the directory.

Every installation gets a random **credential** stored in `.credential`. Editing or replacing plugin files keeps the credential, so two plugins with the same display name are still distinguishable. Deleting and reinstalling a plugin creates a new credential.

## manifest.json

```json
{
  "id": "com.example.zpaq",
  "name": "ZPAQ tools",
  "version": "1.0",
  "author": "Example",
  "description": "Registers .zpaq files with a ZPAQ viewer.",
  "api": 1
}
```

`id` must match `[A-Za-z0-9][A-Za-z0-9._-]{0,63}`. `api` is currently `1`.

## strings.json

Maps Android string resource names to replacements. Both short names and `string/name` are accepted.

```json
{
  "explorer_internal_storage": "My storage",
  "plugin_title": "Extensions"
}
```

Overrides are applied through the context resources while at least one enabled plugin provides them. Format arguments are preserved with `%1$s`, `%d`, and so on.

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
  }
}
```

`accent` replaces the theme seed and turns wallpaper colour extraction off unless `wallpaperColors` is set to `true`. Splash images and sounds are resolved inside the plugin directory; `durationMs` is clamped to 600–5000 ms.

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

Keys are file extensions without a dot; `*` is a fallback. `builtin` accepts the openers Strata already has (`ARCHIVE_VIEWER`, `TEXT_EDITOR`, `HEX_EDITOR`, `PDF_READER`, …). `intent` receives a `content://` URI with read permission. An unmatched or failed handler falls back to Strata's normal open logic.

## Grammars

Put `.stgx` files in the package root or in `grammars/`. They are copied to `files/stgx_extensions/<id>__<name>.stgx` when the plugin is enabled and removed when it is disabled or uninstalled.

## Limits

- Archive size: 64 MB; archive entries: 2000.
- Paths containing `..` or absolute entries are rejected.
- String overrides are capped at 20,000 characters each.
