# Writing scenes

A **scene** is a short scripted "work session" that DevTerm types on screen: a few commands, some output, maybe a
file being written. Scenes are plain JSON, so you can create one in five minutes without touching Java.

The **Terminal** mode plays the whole script in a console. The **Editor** mode sends `@` code lines to the editor
and everything else to the integrated terminal panel, and builds the file explorer from the `#` file headers.

## Format

```json
{
  "id": "hello-kotlin",
  "title": "Kotlin hello world",
  "project": "hello-kt",
  "script": [
    "$ code src/Main.kt",
    "# src/Main.kt",
    "@ fun main() {",
    "@     println(\"Hello, TV!\")",
    "@ }",
    "~",
    "$ kotlinc src/Main.kt -include-runtime -d hello.jar",
    "% Compiling|18",
    "$ java -jar hello.jar",
    "> Hello, TV!",
    "+ BUILD SUCCESSFUL"
  ]
}
```

| Field | Required | Meaning |
|---|---|---|
| `id` | no (defaults to the file name) | Unique id. Used to enable/disable the scene in Settings. |
| `title` | no | Name shown in **Settings → Scenes**. |
| `project` | no | Folder shown in the prompt (`dev@android-tv:~/hello-kt $`) and in the explorer. |
| `script` | **yes** | The lines, played top to bottom. |

## Line prefixes

Each line starts with a one-character prefix followed by a space:

| Prefix | Effect | Example |
|---|---|---|
| `$ ` | Command, typed at human speed after the prompt | `$ npm test` |
| `> ` | Output, appears at once | `> PASS tests/auth.test.ts` |
| `@ ` | Code, typed fast with syntax colors and line numbers | `@ const x = 42;` |
| `% ` | Animated progress bar: `label|steps` (more steps = slower) | `% Installing|30` |
| `+ ` | Success line (green) | `+ 48 passed` |
| `- ` | Warning line (yellow) | `- WARN slow test` |
| `# ` | Opens a file: clears the screen, opens an editor tab | `# src/main.rs` |
| `~` | Short pause | `~` |

Tips:

- Keep scenes between **8 and 25 lines**; they loop forever, so variety beats length.
- Use `@ ` (with an empty rest) for blank lines inside code.
- Lines are wrapped automatically, but lines under ~90 characters look best.
- Syntax coloring is language-agnostic: strings, numbers, `//` `#` `--` comments, function calls, and common keywords of
  JS/TS, Python, Rust, Go, Java and SQL.
- Don't put real hostnames, tokens, emails or names in scenes — they will be on a TV in someone's living room.

## Adding a built-in scene (pull request)

1. Create `app/src/main/assets/scenes/NN-your-scene.json` (files are loaded in alphabetical order).
2. Run `./gradlew testDebugUnitTest` — the test fails if a scene can't be parsed.
3. Open a PR. 🎉

## Adding your own scene on your TV (no recompiling)

DevTerm also loads every `*.json` file from its own folder on the TV:

```
/sdcard/Android/data/io.github.devterm/files/scenes/
```

Copy files there with ADB:

```bash
adb push my-scene.json /sdcard/Android/data/io.github.devterm/files/scenes/
```

User scenes show up with a ★ in **Settings → Scenes**. Files bigger than 256 KB are ignored, and a malformed file is
skipped (check `adb logcat | grep DevTerm` for the reason).

## AI chat conversations

The **AI chat** mode plays conversations from `app/src/main/assets/chats/*.json` (and, on the TV,
`/sdcard/Android/data/io.github.devterm/files/chats/`). Only conversations matching the UI language are shown
(`"lang": "es"`, `"en"` or `"any"`).

```json
{
  "title": "Regex for semantic versions",
  "lang": "en",
  "messages": [
    { "role": "user", "text": "I need a regex that matches 1.4.2 or 2.0.0-beta.1" },
    { "role": "tool", "text": "Running node test.js" },
    { "role": "assistant", "text": "Here you go:\n```js\nconst semver = /^(\\d+)\\.(\\d+)\\.(\\d+)$/;\n```\nDone. 👍" }
  ]
}
```

| Role | Effect |
|---|---|
| `user` | Typed into the composer, then sent as a bubble |
| `assistant` | "Thinking…", then streamed in. Supports paragraphs (`\n`), bullets (`- `) and fenced code blocks with a language label |
| `tool` | A tool-use chip with a spinner that turns into a check mark |

Conversations are fictional and offline: nothing is sent to any AI service.
