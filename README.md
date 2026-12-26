# The Five Workplace for Android

The Android app of [The Five Workplace](https://github.com/bassam1998new-ops/the-five-workplace). Kotlin, Jetpack Compose and Material 3 Expressive. Android 9 (API 28) and newer.

## Build

You need Java 17 and the Android SDK with platform 36 and build tools 36.0.0. Set `ANDROID_HOME` to the SDK folder.

```sh
./gradlew assembleDebug
```

The app is then in `app/build/outputs/apk/debug/`.

## Test

```sh
python3 tooling/source_check.py
./gradlew ktlintCheck lintDebug testDebugUnitTest
./gradlew connectedDebugAndroidTest   # needs a phone or an emulator, Android 13 or newer
```

Picture tests: `./gradlew verifyRoborazziDebug` compares, `./gradlew recordRoborazziDebug` records again after a wanted change.

The plan, the issues and the design are in [the-five-workplace](https://github.com/bassam1998new-ops/the-five-workplace); only the app's code is here. The design: [online](https://claude.ai/artifact/CU6TJxHL3aBsr76DEY9JrZ), [every screen](https://github.com/bassam1998new-ops/the-five-workplace/blob/main/prototype/android/SCREENS.md).

Rules for builders: [AGENTS.md](AGENTS.md). Versions and why each one is here: [docs/DEPENDENCIES.md](docs/DEPENDENCIES.md).
