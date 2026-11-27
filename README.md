# App Boilerplate

Native Android and iOS foundation for custom apps, built with Kotlin Multiplatform and Compose Multiplatform and designed with the DK system from [`diseno-base`](https://github.com/acpdk/diseno-base). Apps run on their own by default and connect to [`backend-boilerplate`](https://github.com/acpdk/backend-boilerplate) when they need an account (phase 2). Design and roadmap: [PLAN.md](PLAN.md).

It ships the app shell (DK bar, drawer, pages with Back, Settings in the DK order, About), typed messages in English and Spanish, preferences, and a complete offline example feature (`notes`, with SQLDelight). A standalone build has no network permission and no third-party SDKs.

## Layout

| Path | Purpose |
|---|---|
| `dk/` | Exact copy of the DK Compose kit and fonts, pinned in `dk/dk.lock`. Never edit it: run `scripts/dk-sync.sh <diseno-base>` |
| `core/` | Product and feature contracts, shell, settings, i18n, preferences, navigation |
| `app/` | Product code: `AppGraph`, messages, features. Upstream never touches it |
| `androidApp/` | Android entry point, manifest, release configuration |
| `iosApp/` | iOS entry point (SwiftUI hosting Compose), `Info.plist`, privacy manifest, XcodeGen spec |
| `build-logic/` | Convention plugins: `boilerplate.multiplatform` (targets) and `boilerplate.strict` (explicit API, warnings as errors, detekt) |
| `detekt-rules/` | Project rules for detekt, including `NoComments` |
| `e2e/` | Maestro flows |
| `product.properties` | Application id, display name and version for both platforms |

## Development

Requirements: JDK 21, the Android SDK (platform 37), and for iOS a Mac with Xcode and XcodeGen.

```sh
./gradlew check                          # detekt, unit and UI tests on the JVM
./gradlew :androidApp:installDebug       # Android device or emulator
./gradlew :app:recordRoborazziJvm        # rewrite the reference screenshots in app/screenshots
./gradlew :app:verifyRoborazziJvm        # compare screens with the references
scripts/ios-config.sh && xcodegen --spec iosApp/project.yml && open iosApp/App.xcodeproj
maestro test e2e/standalone              # end-to-end flows on a running emulator or simulator
```

| Script | Does |
|---|---|
| `scripts/dk-sync.sh <diseno-base>` | Copies the DK kit and fonts into `dk/` and rewrites `dk/dk.lock` |
| `scripts/dk-check.sh` | Fails if `dk/` differs from `dk/dk.lock` |
| `scripts/ios-config.sh` | Writes the iOS build settings from `product.properties` |
| `scripts/size-budget.sh` | Fails if the release APK is over its budget |

On Linux the iOS sources compile to klibs (`kotlin.native.enableKlibsCrossCompilation`), so `iosMain` type errors show up everywhere; linking the framework and running iOS tests need macOS.

## Guides

- [Adding a feature](docs/adding-a-feature.md)
- [Design: the DK system](docs/design.md)

## Security notes

- Nothing leaves the device in a standalone build: no `INTERNET` permission, no analytics, no crash reporters, an empty privacy manifest.
- Backups and device transfer are off (`allowBackup="false"`, `data_extraction_rules.xml`); a product that wants backups opts in deliberately.
- Release builds use R8 with resource shrinking and strip verbose logging.
- Dependencies are adopted only after 14 days (60 for majors), through Renovate; GitHub Actions are pinned by commit.
