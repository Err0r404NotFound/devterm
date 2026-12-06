# Contributing to DevTerm

First of all: thank you! 🎉 Every scene, theme, bug report and TV compatibility report makes DevTerm better.

## Ground rules

DevTerm runs on cheap TVs with 1–2 GB of RAM, so a few rules are non-negotiable:

1. **No `INTERNET` permission, no tracking, no ads.** Ever.
2. **No runtime dependencies.** Plain Java + the Android framework. (Test-only dependencies are fine.)
3. **Keep it light.** ~12 fps, no per-frame bitmap allocations, no blocking work on the UI thread.
4. **Everything scales** from the virtual 1920×1080 canvas with `v.s` — never hard-code pixels.
5. **Burn-in safe.** No large static bright areas; keep the global drift in `DreamView`.

## Easiest contributions

| You want to… | Do this |
|---|---|
| Add a **scene** | Drop a JSON file in `app/src/main/assets/scenes/` — see [docs/SCENES.md](docs/SCENES.md). No Java needed. |
| Add a **theme** | Add one `case` in [`Theme.java`](app/src/main/java/io/github/devterm/Theme.java) and its id to `Prefs.THEMES`. |
| Add a **mode** | Extend [`Mode`](app/src/main/java/io/github/devterm/modes/Mode.java), register it in `DreamView.pickMode()`, `Prefs.MODES` and `I18n`. |
| Report a **TV** | Open a [TV compatibility report](../../issues/new?template=tv_compatibility.yml). |
| Translate | Add a column to [`I18n.java`](app/src/main/java/io/github/devterm/I18n.java). |

## Development setup

Requirements: **JDK 17** and the **Android SDK** (platform 35, build-tools 35). Android Studio is optional.

```bash
git clone https://github.com/Err0r404NotFound/devterm.git && cd devterm
./gradlew assembleDebug                  # build
./gradlew lintDebug testDebugUnitTest    # what CI runs
adb install -r app/build/outputs/apk/debug/devterm-*-debug.apk
adb shell am start -n io.github.devterm/.PreviewActivity --es mode vscode --es theme nord --ez demo true
```

### Screenshots without a TV

The unit tests render the real views with Robolectric's native graphics (Skia), so you can update every
screenshot from your computer — no emulator needed:

```bash
./gradlew :app:testDebugUnitTest -Pshots=docs/screenshots     # PNG for every mode and theme
./gradlew :app:testDebugUnitTest -Pframes=build/frames        # PNG sequence for the demo GIF
ffmpeg -framerate 8 -i build/frames/f%04d.png -vf "scale=960:-1,split[a][b];[a]palettegen=max_colors=128[p];[b][p]paletteuse" docs/demo.gif
```

## Pull requests

- One topic per PR, small is beautiful.
- Follow `.editorconfig` (4 spaces in Java, 2 in JSON/YAML/XML).
- Use [Conventional Commits](https://www.conventionalcommits.org/) when you can: `feat: matrix mode speed`, `fix: clock overlaps at 720p`.
- Add your change to `CHANGELOG.md` under **Unreleased**.

By contributing you agree that your work is released under the [MIT License](LICENSE) and that you follow
the [Code of Conduct](CODE_OF_CONDUCT.md).
