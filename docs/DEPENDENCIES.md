# Dependencies

Every version is pinned in `gradle/libs.versions.toml`. A new dependency needs a row here, comes from Google's Maven or Maven Central, and is at least 7 days old.

## Pinned to SDK platform 36

The app compiles against SDK platform 36. Newer releases of these libraries need platform 37:

| Library | Pinned | Moves to, once platform 37 is allowed |
| --- | --- | --- |
| Compose (foundation, ui) | 1.11.4 | the newest stable release |
| Material 3 | 1.5.0-alpha18, **a preview version** | 1.5.0, the first stable release with the Expressive parts |
| core-ktx | 1.18.0 | the newest stable release |
| lifecycle | 2.10.0 | the newest stable release |

Lifecycle 2.10.0 carries lint rules that this Android plugin can no longer load. `config/lint.xml` lets only those pass; remove the exception with the move to a newer lifecycle.

Kotlin stays at 2.4.21 because Hilt 2.61 cannot read Kotlin 2.5 code.

Material 3 1.4.0 is stable but does not have the Expressive parts the design uses. 1.5.0-alpha18 is the last preview that builds with platform 36.

## Why each one is here

| Dependency | Reason |
| --- | --- |
| Android Gradle plugin, Kotlin, Compose compiler | Build the app |
| Hilt, KSP | Hand each screen what it needs |
| kotlinx.serialization | Saves the open pages, so the app opens again where the person left it |
| Compose, Material 3, graphics-shapes | The screens and the shapes behind faces |
| ui-tooling-preview | Previews of the pages in Android Studio, debug builds only |
| activity-compose, core-ktx, core-splashscreen, lifecycle | Connect Compose to Android |
| Navigation 3 | Pages, one history per tab and the predictive back movement |
| ktlint, ktlint-gradle, compose-rules | Format and Compose rules |
| JUnit, Truth, AndroidX Test, Espresso | Tests |
| Robolectric, Roborazzi | Unit tests of screens and picture tests without a phone |

Robolectric runs as Android 15 (`sdk=35`): its Android 16 needs Java 21, and the project builds with Java 17.

## Icons

The `design_ic_*.xml` files are Google's Material Symbols (rounded), used under the [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0). `python3 tooling/fetch_symbols.py name` or `name:fill` fetches one more.
