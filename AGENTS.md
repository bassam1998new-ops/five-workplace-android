# Rules for agents building the Android app

The rules of [the-five-workplace AGENTS.md](https://github.com/bassam1998new-ops/the-five-workplace/blob/main/AGENTS.md) hold here too, with its [phone plan](https://github.com/bassam1998new-ops/the-five-workplace/blob/main/docs/phone-apps.md) and its [Definition of Ready and Done](https://github.com/bassam1998new-ops/the-five-workplace/blob/main/docs/DEFINITION-OF-READY-AND-DONE.md). Issues live in that repo. This page says only what differs.

## Start here

1. Read this page and the [phone plan](https://github.com/bassam1998new-ops/the-five-workplace/blob/main/docs/phone-apps.md). It has the order of the stories and what each one waits for.
2. Open your issue. Its last comment says what is done and what is left. The Android stories: [app:android](https://github.com/bassam1998new-ops/the-five-workplace/issues?q=is%3Aopen+label%3Aapp%3Aandroid).
3. Clone the plan repo beside this one and run `node prototype/serve.mjs` in it. The design opens in the browser. Open one state with `android/index.html#<number>:<state>`, for example `#1.11:ask`. [What each part does and why](https://github.com/bassam1998new-ops/the-five-workplace/blob/main/prototype/android/BUILD-NOTES.md).
4. Pull the plan repo before each screen, and again before you compare. Its `main` is always the current design.
5. Finish by writing on the issue what is done, what is left, and the links that prove it.

Settled by the frozen design, so do not ask again: Reports, making a meeting, booking a room, giving an agent a task, and the logo, font and pictures. Take those files from `prototype/android/assets`. Still the owner's decision: [paying inside the app](https://github.com/bassam1998new-ops/the-five-workplace/blob/main/docs/phone-apps.md#one-open-point-paying-inside-the-phone-apps). Build those screens as drawn and connect no payment.

## What differs

- **The design** is the owner's Android prototype, **frozen** on 26 Dec 2026: [prototype/android](https://github.com/bassam1998new-ops/the-five-workplace/tree/main/prototype/android) in the plan repo, [open it online](https://claude.ai/artifact/CU6TJxHL3aBsr76DEY9JrZ), with [every screen and state and its picture](https://github.com/bassam1998new-ops/the-five-workplace/blob/main/prototype/android/SCREENS.md).
- **Hard rule:** build and wire it exactly the same: layout, parts, words, every state, movement, and every action with its real work behind it. No redesign. Only the design agent that the owner names in chat changes the design ([the lock](https://github.com/bassam1998new-ops/the-five-workplace/blob/main/AGENTS.md#hard-rule-the-design-is-locked)); everyone else builds it. Something is missing: ask on the issue with the label `design-request`. What each feature must do: [product map](https://github.com/bassam1998new-ops/the-five-workplace/blob/main/docs/product/README.md). The state list beside the phone and the sample people never reach the app. [The full rule](https://github.com/bassam1998new-ops/the-five-workplace/blob/main/AGENTS.md#hard-rule-build-the-prototype-as-it-is).
- **Design system:** the colours by day and night, letters, rules on every screen and where the ready parts are: [design-system.md](https://github.com/bassam1998new-ops/the-five-workplace/blob/main/docs/design-system.md). Read it before your first screen. The prototype shows every part at `android/index.html#parts`.
- **Which screens:** your issue lists them under "Frozen design" ([all stories](https://github.com/bassam1998new-ops/the-five-workplace/blob/main/docs/ISSUE-SCREENS.md#frozen-screens-per-story)). Put your screen beside its picture in every state before the pull request. No match, no merge.
- The office picture there is drawn by code. In the app the same rooms, sizes and places use the real office models.
- **No sample people or data in the app.** Names and texts for tests, previews and the parts screen are made up in the test and debug folders only. The release app is searched for them.
- **A page takes plain values** in a `PageState` and gives back what the person did. It never loads or invents anything. The app opens a page only once it can load what the page shows; until then `ComingSoonPage` stands in its place.
- **The checks** are Gradle and Python, not pnpm. See the table below.
- **The commands** run on Java 17 with SDK platform 36. Full tests and phone runs happen on GitHub.

## Closing your work

- **Small work stays quick.** A fix needs green checks. A story needs its "Proof of done", with the merge in this repo and a green `android-ci` run on `main`.
- **A big part (`wp:type-epic`) or a risky task (`needs-recording`) also needs a video of it working on an emulator against the beta and a second agent who tries it again.** A big part also needs the owner's yes. GitHub reopens the issue when one is missing and says which.
- **You are never stuck.** Cannot do a step? Write it under `Not possible` with the reason, ask the owner, and take the next story. Never fake a proof. [How to do it, step by step](https://github.com/bassam1998new-ops/the-five-workplace/blob/main/docs/DEFINITION-OF-READY-AND-DONE.md#recorded-proof-a-big-part-or-a-risky-task).

## Where the code goes

| Folder | Holds |
| --- | --- |
| `app/` | `MainActivity`, `WorkplaceApp`, the start of the app |
| `core/design/` | Colours, text styles, sizes, motion and every part. The only place where such a value is typed |
| `core/shell/` | Tabs, page history, sheets, the line above the bar, the offline sign, links by id |
| `core/testing/` | The looks and checks that tests of parts and pages share |
| `feature/*/` | One module per tab, and `settings` for the pages of the account and the company: views and view models only. A feature never depends on another feature |
| `build-logic/` | The build rules every module shares |
| `tooling/` | The checks that are not Gradle |

Resource names start with their module's name, for example `shell_tab_now`.

**Skills.** The step lists for daily work are in the plan's repo: [start a story](https://github.com/bassam1998new-ops/the-five-workplace/blob/main/.claude/skills/start-story/SKILL.md), [compare a screen with its design](https://github.com/bassam1998new-ops/the-five-workplace/blob/main/.claude/skills/compare-screen/SKILL.md), [land a pull request](https://github.com/bassam1998new-ops/the-five-workplace/blob/main/.claude/skills/land-pull-request/SKILL.md).

## Checks

| Check | Command | What fails it |
| --- | --- | --- |
| `source` | `python3 tooling/test_source_check.py && python3 tooling/source_check.py` | Unfinished code, skipped tests, hidden warnings, empty catches, comments that say nothing, `!!`, a file over 400 lines, a feature that needs another feature, a colour, size or text style typed outside `core/design` |
| `source` | `python3 tooling/test_clean_code.py && python3 tooling/clean_code.py` | A function over 60 lines, over 12 branches, nested over 4 deep or with over 5 parameters, a swallowed error, unused private code ([detekt](tooling/detekt.yml)), or a block copied in the app's code ([jscpd](.jscpd.json)) |
| `source` | `python3 tooling/test_shared_colours_check.py && python3 tooling/shared_colours_check.py` | One of the seven soft brand colours differs from [the one all apps share](https://github.com/bassam1998new-ops/the-five-workplace/blob/main/docs/phone-apps.md#one-set-of-brand-colours) |
| `ktlint` | `./gradlew ktlintCheck` | Format and Compose rules |
| `build` | `./gradlew assembleDebug assembleRelease assembleDebugAndroidTest`, then `python3 tooling/release_check.py app/build/outputs/apk/release/*.apk` | Compile errors, compiler warnings, a sample in the release app |
| `android-lint` | `./gradlew lintDebug` | Any Android Lint warning, a text missing in English or Arabic, left and right instead of start and end |
| `unit-tests` | `./gradlew testDebugUnitTest verifyRoborazziDebug` | A failing test, or a part or page that no longer looks like its picture. After a wanted change: `recordRoborazziDebug`, then look at every new picture |
| `ui-tests` | `./gradlew connectedDebugAndroidTest` | A failing test on the phone |
| `cold-start` | Install the `measure` build, then `python3 tooling/cold_start.py` | A cold start of 2 seconds or more, or a phone that never comes to rest |
| `secret-scan` | GitHub only | A secret in any commit |

`gate` is green only when all of `android-ci` is green. Never merge without it.

## Every part and page

- English and Arabic text, right to left in Arabic.
- The largest text size cuts nothing. Touch areas are at least 48 dp. Every control has a name for TalkBack.
- Day and night. Calm motion when the phone asks for less motion.
