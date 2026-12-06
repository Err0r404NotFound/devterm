## What does this change?

<!-- A short description. Link the issue it closes: "Closes #123". -->

## Type

- [ ] 🐛 Bug fix
- [ ] ✨ New mode / theme / setting
- [ ] 🎬 New scene (JSON only)
- [ ] 📝 Docs
- [ ] 🧹 Refactor / CI

## Checklist

- [ ] `./gradlew lintDebug testDebugUnitTest assembleDebug` passes
- [ ] No new permissions (especially no `INTERNET`) and no new dependencies in the APK
- [ ] Looks right at 720p, 1080p and 4K (the render test covers all three)
- [ ] If it changes visuals: updated screenshots with `./gradlew :app:testDebugUnitTest -Pshots=docs/screenshots`
- [ ] CHANGELOG.md updated under **Unreleased**

## Screenshots

<!-- Before / after, if visual. -->
