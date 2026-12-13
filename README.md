<div align="center">

<img src="docs/banner.png" alt="DevTerm — a hacker screensaver for Android TV and Google TV" width="100%">

<p>
  <a href="https://github.com/Err0r404NotFound/devterm/actions/workflows/ci.yml"><img alt="Build" src="https://img.shields.io/github/actions/workflow/status/Err0r404NotFound/devterm/ci.yml?branch=main&style=for-the-badge&logo=githubactions&logoColor=white&label=build"></a>
  <a href="https://github.com/Err0r404NotFound/devterm/releases/latest"><img alt="Release" src="https://img.shields.io/github/v/release/Err0r404NotFound/devterm?style=for-the-badge&logo=android&logoColor=white&color=3fb950"></a>
  <img alt="minSdk 21" src="https://img.shields.io/badge/minSdk-21%20(Android%205.0)-58a6ff?style=for-the-badge&logo=androidstudio&logoColor=white">
  <img alt="APK size" src="https://img.shields.io/badge/APK-~64%20KB-d2a8ff?style=for-the-badge">
  <a href="LICENSE"><img alt="License MIT" src="https://img.shields.io/github/license/Err0r404NotFound/devterm?style=for-the-badge&color=ff7b72"></a>
</p>

**Turn your idle TV into a developer's battlestation.**<br>
Code typing itself, a VS Code–style editor, a live **AI chat**, a music visualizer that matches your album art, code rain, an htop dashboard, your own messages and a calm clock —<br>
in a ~64 KB APK with **no internet permission**, built for cheap TVs with 1–2 GB of RAM.

[**⬇ Download APK**](https://github.com/Err0r404NotFound/devterm/releases/latest) ·
[Install](#-install) ·
[Customize](#-customize) ·
[Write scenes](docs/SCENES.md) ·
[🇪🇸 Español](README.es.md)

<img src="docs/demo.gif" alt="DevTerm demo: terminal, editor, music visualizer, code rain and htop modes" width="90%">

</div>

---

## ✨ Features

- 🤖 **AI chat mode** — a conversation with a fictional AI assistant streams on your TV: thinking, tool calls, code blocks (offline, scripted)
- 🖥️ **8 modes** + a *Random* mode that rotates every 10 minutes
- 💬 **Messages mode** — your own phrases typed in big letters: a welcome note, reminders, quotes
- 🎨 **8 themes**: GitHub Dark, **Ember**, Dracula, Monokai, Nord, retro **Phosphor** and **Amber**, and classic CMD, plus an optional **CRT effect**
- 🎵 **Now playing** from Spotify, YouTube Music, Deezer, Tidal… with colors sampled from the cover
- 🎮 **Settings on the TV**, 100 % remote-friendly (D-pad), with a **live preview**
- 🧩 **Scenes in JSON** — add your own without recompiling ([guide](docs/SCENES.md))
- 📺 **720p · 1080p · 4K**: everything is laid out on a virtual 1920×1080 canvas and scaled
- 🔥 **Burn-in protection**: the whole picture drifts every minute and the screen is dimmed
- 🪶 **Tiny & private**: pure Java, zero runtime dependencies, no `INTERNET`, no analytics, no ads
- 🌍 **English & Spanish**, 12/24 h clock, custom `user@host`

## 🖼️ Gallery

| AI chat | Terminal |
|---|---|
| ![AI chat mode](docs/screenshots/mode-chat.png) | ![Terminal mode](docs/screenshots/mode-terminal.png) |
| **Editor (VS Code style)** | **En español** |
| ![Editor mode](docs/screenshots/mode-vscode.png) | ![Chat in Spanish](docs/screenshots/mode-chat-es.png) |
| **Music visualizer** | **Code rain** |
| ![Music visualizer mode](docs/screenshots/mode-music.png) | ![Code rain mode](docs/screenshots/mode-matrix.png) |
| **Monitor (htop style)** | **Settings with live preview** |
| ![Monitor mode](docs/screenshots/mode-htop.png) | ![Settings screen](docs/screenshots/settings.png) |
| **Messages** | **Minimal clock** |
| ![Messages mode](docs/screenshots/mode-messages-es.png) | ![Minimal clock mode](docs/screenshots/mode-clock.png) |
| **Phosphor + CRT effect** | **Amber + CRT effect** |
| ![Phosphor theme with CRT effect](docs/screenshots/crt-phosphor.png) | ![Amber theme with CRT effect](docs/screenshots/crt-amber.png) |

<details>
<summary><b>🎨 All themes</b> (click to expand)</summary>

| | Terminal | Editor |
|---|---|---|
| **GitHub Dark** | ![](docs/screenshots/theme-github-terminal.png) | ![](docs/screenshots/theme-github-vscode.png) |
| **Ember** | ![](docs/screenshots/theme-ember-terminal.png) | ![](docs/screenshots/theme-ember-vscode.png) |
| **Dracula** | ![](docs/screenshots/theme-dracula-terminal.png) | ![](docs/screenshots/theme-dracula-vscode.png) |
| **Monokai** | ![](docs/screenshots/theme-monokai-terminal.png) | ![](docs/screenshots/theme-monokai-vscode.png) |
| **Nord** | ![](docs/screenshots/theme-nord-terminal.png) | ![](docs/screenshots/theme-nord-vscode.png) |
| **Phosphor** | ![](docs/screenshots/theme-phosphor-terminal.png) | ![](docs/screenshots/theme-phosphor-vscode.png) |
| **Amber** | ![](docs/screenshots/theme-amber-terminal.png) | ![](docs/screenshots/theme-amber-vscode.png) |
| **CMD** | ![](docs/screenshots/theme-cmd-terminal.png) | ![](docs/screenshots/theme-cmd-vscode.png) |

</details>

> Screenshots are rendered from the real app code with Robolectric + Skia (`./gradlew testDebugUnitTest -Pshots=docs/screenshots`).
> The track shown is the built-in demo track, so no real account appears.

## 📦 Install

### Option A — APK from Releases (easiest)

1. Download `devterm-vX.Y.Z.apk` from [**Releases**](https://github.com/Err0r404NotFound/devterm/releases/latest).
2. Copy it to the TV (USB stick, or an app like *Send Files to TV* / *Downloader*) and install it.
   You may need to allow *Install unknown apps* for your file manager.
3. Open **DevTerm** from the apps row → **Set as screensaver**.
   If your TV opens a settings page, choose **DevTerm** as the screensaver. If it doesn't, use ADB (below). Most Google TVs need it.

### Option B — ADB (works on any TV, even the ones that hide the screensaver menu)

Enable **Developer options** (Settings → System → About → click *Android TV OS build* 7 times) → **USB / Network debugging**, then:

```bash
adb connect <TV-IP>:5555            # or plug in USB
adb install -r devterm-v1.0.0.apk

# 1. Use DevTerm as the screensaver
adb shell settings put secure screensaver_components io.github.devterm/.TermDream
adb shell settings put secure screensaver_enabled 1

# 2. Let it read what's playing (music card + visualizer)
adb shell cmd notification allow_listener io.github.devterm/io.github.devterm.MediaListener

# 3. Try it right now (without waiting for the idle timeout)
adb shell am start -n io.github.devterm/.PreviewActivity
```

<details>
<summary><b>🔧 Troubleshooting & brand-specific tricks</b></summary>

**"Restricted setting" / the music permission can't be enabled (Android 13+, TCL, Hisense, Philips…)**
Android 13+ blocks notification access for side-loaded apps. Unlock it once with `appops`, then grant it:

```bash
adb shell appops set io.github.devterm ACCESS_RESTRICTED_SETTINGS allow
adb shell cmd notification allow_listener io.github.devterm/io.github.devterm.MediaListener
```

**Android 5–7 (no `cmd notification`)**

```bash
adb shell settings put secure enabled_notification_listeners io.github.devterm/io.github.devterm.MediaListener
```

**The TV keeps going back to Ambient mode / its own screensaver after a reboot or update**
Some firmwares (TCL, some Sony/Philips builds) reset the setting. Run the `screensaver_components` command again.
Also check that *Settings → System → Energy → Screen off / Ambient* isn't turning the panel off before the screensaver starts.

**Change when the screensaver starts** (milliseconds; 5 min here)

```bash
adb shell settings put secure screensaver_activate_on_sleep 1
adb shell settings put system screen_off_timeout 300000
```

**Check what's active / undo**

```bash
adb shell settings get secure screensaver_components
adb shell settings delete secure screensaver_components     # back to the TV default
adb uninstall io.github.devterm
```

</details>

### Option C — Build from source

Requirements: **JDK 17** and the **Android SDK** (platform 35).

```bash
git clone https://github.com/Err0r404NotFound/devterm.git && cd devterm
./gradlew assembleRelease        # → app/build/outputs/apk/release/devterm-1.0.0-release.apk
```

Without a release keystore the build is signed with your debug key, which is fine for your own TV.

## 🎛️ Customize

Open **DevTerm** from the apps row (or *Screensaver → DevTerm → ⚙*). Use **◀ ▶** to change a value, **OK** to edit text or run an action.

| Setting | Options |
|---|---|
| **Mode** | Terminal · Editor (VS Code) · Music visualizer · AI chat · Code rain · Monitor (htop) · Messages · Minimal clock · Random |
| **Color theme** | GitHub Dark · Ember · Dracula · Monokai · Nord · Phosphor · Amber · CMD |
| **CRT effect** | On · Off (scanlines + vignette) |
| **My messages** | One phrase per line, shown by the Messages mode |
| **Typing speed** | Slow · Normal · Fast · Turbo |
| **Font size** | Small · Medium · Large · Extra large |
| **Clock** | 24 h · 12 h |
| **Music card** | On · Off |
| **User / host** | Shown in the prompt (`dev@android-tv`) — letters, numbers, `.`, `_`, `-` |
| **Language** | Automatic · Español · English |
| **Scenes** | Turn each scene on or off |

Every setting can also be overridden for a one-off preview, which is handy for testing on a TV:

```bash
adb shell am start -n io.github.devterm/.PreviewActivity \
  --es mode vscode --es theme dracula --es speed fast --es lang es --ez clock24 false --ez demo true
```

### Your own messages

Type them on the TV in *Settings → My messages* (one phrase per line), or write them on your computer and push them:

```bash
adb push messages.txt /sdcard/Android/data/io.github.devterm/files/messages.txt
```

Lines starting with `#` are ignored. Both sources are combined.

## 🎬 Create your own scenes

Scenes are tiny JSON scripts:

```json
{
  "id": "hello-kotlin",
  "title": "Kotlin hello world",
  "project": "hello-kt",
  "script": [
    "$ code src/Main.kt",
    "# src/Main.kt",
    "@ fun main() = println(\"Hello, TV!\")",
    "$ ./gradlew run",
    "% Compiling|18",
    "+ BUILD SUCCESSFUL"
  ]
}
```

`$` command · `>` output · `@` code · `%` progress bar · `+` success · `-` warning · `#` open file · `~` pause.
Push it to the TV without recompiling:

```bash
adb push hello-kotlin.json /sdcard/Android/data/io.github.devterm/files/scenes/
```

➡️ Full reference (including **AI chat conversations**): **[docs/SCENES.md](docs/SCENES.md)**. Built-in scenes live in [`app/src/main/assets/scenes/`](app/src/main/assets/scenes) — PRs welcome!

## 📺 Compatibility

DevTerm is a standard Android [`DreamService`](https://developer.android.com/reference/android/service/dreams/DreamService), so it runs on anything with Android TV / Google TV **5.0 or newer**.

| Brand / device | Status | Notes |
|---|---|---|
| **Kalley** (Google TV 14, Realtek, 2 GB) | ✅ Tested daily | Needs ADB to select the screensaver |
| **Chromecast with Google TV**, Google TV Streamer | 🟢 Expected | Google TV hides third-party screensavers → ADB |
| **TCL** (Google TV / Android TV) | 🟢 Expected | ADB + `appops` trick for the music permission; may reset after updates |
| **Hisense** (Android TV / Google TV) | 🟢 Expected | ADB on recent models. *VIDAA models are not Android* ❌ |
| **Sony Bravia** (Android TV / Google TV) | 🟢 Expected | Older Android TV builds show it directly in *Screen saver* |
| **Philips** (Android TV) | 🟢 Expected | — |
| **Xiaomi** Mi Box / TV Stick / Mi TV | 🟢 Expected | — |
| **NVIDIA Shield TV** | 🟢 Expected | Usually selectable from *Settings → Screen saver* |
| **Amazon Fire TV** | ⚪ Untested | Fire OS replaces the screensaver system; unlikely to work |
| Samsung (Tizen), LG (webOS), Roku | ❌ | Not Android |

**Tried it on your TV?** Please [file a compatibility report](https://github.com/Err0r404NotFound/devterm/issues/new?template=tv_compatibility.yml) — it takes one minute and helps everyone.

### Why `minSdk 21`?

Android 5.0 (API 21) is the first Android TV release, and everything DevTerm uses (`DreamService`, `MediaSessionManager`,
notification listeners, `Canvas`) exists since then. So `minSdk 21` costs nothing and covers every Android TV ever sold,
including the oldest 1 GB sticks. `targetSdk`/`compileSdk` are 35.

## ❓ FAQ

<details><summary><b>Does it record audio for the visualizer?</b></summary>
No. There is no microphone or <code>RECORD_AUDIO</code> permission. The spectrum is synthesized and pulses only while music is playing; the colors come from the album art.
</details>

<details><summary><b>Why does it ask for notification access?</b></summary>
That's the only way Android lets an app see the <i>active media session</i> (title, artist, cover). DevTerm's listener is empty: it never reads notification contents. Without the permission everything else works; the music card simply stays hidden.
</details>

<details><summary><b>Will it burn in my OLED?</b></summary>
DevTerm dims the screen, shifts the whole picture a few pixels every minute, keeps text moving, and the music cover slowly orbits. It's designed to be gentler than a static ambient photo, but no screensaver can promise zero risk on OLED: prefer the darker themes (CMD, GitHub Dark).
</details>

<details><summary><b>Is it heavy for my 1 GB TV?</b></summary>
The APK is ~64 KB, there are no libraries, it draws at ~12 fps with the standard <code>Canvas</code>, and the code-rain mode uses a single half-resolution buffer (4 MB at 1080p).
</details>

<details><summary><b>Can I see my real projects?</b></summary>
Not automatically (DevTerm has no internet access by design), but you can write scenes based on your own workflow and push them via ADB.
</details>

<details><summary><b>The screensaver never starts.</b></summary>
Check <code>adb shell settings get secure screensaver_components</code>, and make sure the TV's power settings aren't turning the screen off first. See the troubleshooting section above.
</details>

## 🗺️ Roadmap

- [x] **Messages mode**: type your own lines (quotes, reminders, birthday wishes) — *1.1*
- [x] Minimal clock, retro Phosphor/Amber themes and CRT effect — *1.1*
- [ ] **Custom themes in JSON** + pick your own accent color
- [ ] Show/hide each element (clock, date, uptime, music card)
- [ ] Themed scene packs without code: movie hacker, mission control, game server…
- [ ] More modes: **Git graph**, **Kubernetes dashboard**, **CI pipeline**, **world clock / weather-free dashboard**
- [ ] More themes: Catppuccin, Tokyo Night, Solarized Dark, Gruvbox
- [ ] More languages (PT, FR, DE…)
- [ ] Optional real system stats where Android allows it
- [ ] Per-mode settings (minimap on/off, bars count…)
- [ ] F-Droid / IzzyOnDroid listing

Have an idea? [Open a feature request](https://github.com/Err0r404NotFound/devterm/issues/new?template=feature_request.yml).

## 🤝 Contributing

Scenes, themes, modes, translations and compatibility reports are all welcome. Read **[CONTRIBUTING.md](CONTRIBUTING.md)** to get started.
Please follow the [Code of Conduct](CODE_OF_CONDUCT.md). Security issues → [SECURITY.md](SECURITY.md).

```text
app/src/main/java/io/github/devterm/
├── TermDream.java        DreamService entry point
├── DreamView.java        frame loop, burn-in drift, shared drawing helpers
├── modes/                Terminal · VsCode · Chat · Music · Matrix · Htop · Messages · Clock (extend Mode)
├── ScriptPlayer.java     plays JSON scenes line by line
├── Scene.java            loads scenes from assets + user folder
├── NowPlaying.java       media session reader + cover colors
├── SettingsActivity.java D-pad settings with live preview
└── Theme.java · Prefs.java · I18n.java
```

## 📄 License

[MIT](LICENSE). Not affiliated with Microsoft, Visual Studio Code, GitHub, Spotify or Google The chat mode is an offline, scripted simulation with a fictional assistant; it does not connect to any AI service; names are used only to describe the visual styles and compatible apps.

<div align="center"><sub>Made with ☕ and <code>while (true) { type(); }</code></sub></div>
