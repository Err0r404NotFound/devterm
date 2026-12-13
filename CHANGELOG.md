# Changelog

All notable changes to this project are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [1.1.0] — 2026-12-13

### Added
- **Messages mode**: types your own phrases in big letters (a welcome note, reminders, quotes). Edit them on the TV in *Settings → My messages*, or push `messages.txt` with ADB.
- **Minimal clock mode**: big time, date, a seconds line and what's playing; the whole block drifts slowly (OLED-friendly).
- **CRT effect**: optional scanlines and vignette for a retro monitor look.
- **Phosphor** (green) and **Amber** retro themes — eight themes in total.
- The music visualizer shows the real position and length of the track when the app reports them.

### Changed
- Smoother on low-end TVs: no shaders, rects, paths or date formatters are created per frame anymore.

### Fixed
- A failing mode (for example a broken custom scene) no longer crashes the screensaver: DevTerm logs it and falls back to the terminal.

## [1.0.1] — 2026-12-06

### Changed
- The AI chat mode is now fully generic: a fictional assistant called "Nova" with a neutral hexagon icon; no third-party names, logos or UI branding.
- Theme "claude" renamed to **Ember**. Saved settings using the old id migrate automatically.

## [1.0.0] — 2026-12-06

First public release. 🎉

### Added
- **AI chat mode**: sidebar with recent chats, the question typed into the composer, "thinking", tool-use chips and a streamed answer with code blocks. Six built-in conversations (es/en), more via JSON.
- **Ember theme**: warm dark palette with a terracotta accent.
- **Mode engine** with six modes: Terminal, Editor (VS Code style), AI chat, Music visualizer, Code rain and Monitor (htop style), plus a Random mode that rotates every 10 minutes.
- **Six color themes**: GitHub Dark, Ember, Dracula, Monokai, Nord and CMD.
- **TV settings screen**, fully navigable with the D-pad, with a live preview: mode, theme, typing speed, font size, 12/24 h clock, music card, user, host, language (es/en) and per-scene toggles.
- **Scenes as JSON** in `assets/scenes/`, plus user scenes loaded from `Android/data/io.github.devterm/files/scenes/` without recompiling.
- Two new scenes: Go worker pool and SQL migration (nine in total).
- **Music visualizer** with the cover, colors sampled from the artwork and a synthesized 64-band spectrum (no microphone permission).
- Full-screen preview activity with intent extras, handy for screenshots and testing.
- Robolectric render tests: every mode × theme at 720p, 1080p and 4K, plus automatic README screenshots and GIF frames.
- CI (lint + tests + build) and a tag-triggered release workflow that publishes a signed APK with checksums.

### Changed
- New public package name `io.github.devterm`.
- `minSdk` lowered from 26 to 21 so it runs on every Android TV ever released; `targetSdk`/`compileSdk` 35.
- Layout uses a virtual 1920×1080 canvas, so it scales cleanly to 720p and 4K.

[Unreleased]: https://github.com/Err0r404NotFound/devterm/compare/v1.0.1...HEAD
[1.0.1]: https://github.com/Err0r404NotFound/devterm/compare/v1.0.0...v1.0.1
[1.0.0]: https://github.com/Err0r404NotFound/devterm/releases/tag/v1.0.0
