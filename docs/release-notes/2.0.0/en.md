# Strata 2.0.0 — Plugins and polish

Strata 2.0.0 makes plugins a first-class feature and tightens LAN sharing.

## Highlights

- **Plugin packages (.strp)** — tap a package to preview and install it. Manifests declare their own credential, plugins are marked official or third-party, and duplicate credentials are rejected.
- **Declarative customization** — plugins can override strings, theme colors, the splash screen and file open handlers; add drawer shortcuts; hide drawer or settings entries; and bundle STGX grammars.
- **Safer plugin model** — plugin code is never executed. Installation previews the manifest, package size and path rules are enforced, and removing a plugin deletes only its own directory.
- **LAN sharing** — the share page now prefers the primary Wi-Fi or hotspot IPv4 address and keeps the displayed address in sync with the URL and QR code.
- **Fixes** — the plugin package sheet stays expanded after its preview loads, Markdown rendering works on Android 7/8, and resource escaping is compatible with the ARM64 build tools.

## Notes

- Plugin format API is 2; packages built for the unreleased API 1 are not compatible.
- Requires Android 7.0 (API 24) or newer.
