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

Rules for builders: [AGENTS.md](AGENTS.md). Versions and why each one is here: [docs/DEPENDENCIES.md](docs/DEPENDENCIES.md).
