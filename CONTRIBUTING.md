# Contributing to Reeler

Small fixes are welcome without asking. For a new feature or a new dependency, open an issue first so nobody's work is wasted.

## Ways to help

- **Test on your phone.** Snapchat Spotlight has not been checked against the real app yet. A report with your phone, Android version and app version is useful even when everything works.
- **Report a feed that stopped counting.** Counting depends on how each app builds its player, so an app update can break it.
- **Fix a bug or improve a screen.** See below.

By contributing, you agree that your work is released under the project's [GPL-3.0 license](LICENSE).

## Build

You need JDK 17 or newer and the Android SDK (platform 36). Android Studio opens `Rebuilt/` directly.

```sh
cd Rebuilt
./gradlew testDebugUnitTest assembleDebug
```

The debug build installs beside the released app, so your real counts are safe.

## Where things are

- `core/domain/`: counting, limits and statistics. Plain Kotlin with unit tests. Change a rule here, and its test with it.
- `services/`: recognising each app's player, and the accessibility service.
- `ui/` and the `*Screen.kt` files: Jetpack Compose.

[`engineering/ARCHITECTURE.md`](engineering/ARCHITECTURE.md) has the full picture.

## What a change must keep

- No analytics, no ads, no account, and nothing read from the screen may be stored or sent.
- If Reeler is unsure whether something is a reel, it does not count it.
- A limit cannot be raised before midnight once it is reached.
