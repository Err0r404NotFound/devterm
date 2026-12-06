# Security Policy

## Supported versions

Only the latest release receives fixes.

| Version | Supported |
|---------|-----------|
| 1.x     | ✅        |
| < 1.0   | ❌        |

## What DevTerm can access

DevTerm is designed to have the smallest possible footprint:

- **No `INTERNET` permission** — it cannot send anything anywhere.
- **No runtime permissions.**
- **Notification access (optional)** is used only to read the *active media session* (title, artist, cover)
  for the music card. Notification contents are never read, stored or logged.
- Custom scenes are read from the app's own folder (`Android/data/io.github.devterm/files/scenes/`).

## Reporting a vulnerability

Please **do not open a public issue**. Use GitHub's
[private vulnerability reporting](../../security/advisories/new) instead.

You will get an answer within 7 days. Once a fix is released you will be credited in the release notes
(unless you prefer to stay anonymous).

## Verifying releases

Every APK on the Releases page is built by GitHub Actions from the tagged commit, signed with the project
key and published with a `SHA256SUMS.txt`. Check the certificate with:

```bash
apksigner verify --print-certs devterm-v1.0.0.apk
```
