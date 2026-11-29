# Adding a language

Every text the user sees is typed Kotlin, so the compiler refuses a language with a missing string. Adding one is translation plus one line in a few lists. German (`De`) is used as the example below.

## 1. Translate

| File to add | Copy from | What it holds |
|---|---|---|
| `app/src/commonMain/kotlin/com/acpdk/mycheckcar/messages/ProductDe.kt` | `ProductEn.kt` | Every MyCheckCar text: screens, units, service and expense names, community and privacy texts. Set `decimal` and `months` for the language. |
| `core/src/commonMain/kotlin/dev/acpdk/core/i18n/CoreDe.kt` | `CoreEn.kt` | Shell texts: settings, about, errors. |
| `androidApp/src/main/res/values-de/strings.xml` | `values/strings.xml` | The Android widget and launcher shortcut. |
| `iosApp/…/de.lproj/Localizable.strings` | `en.lproj` | iOS-only system texts, if any. |

Keep the tone of the existing languages: short, plain sentences, no jargon, and neutral names that work in every country (for example "technical inspection", not ITV or MOT).

## 2. Register it

| File | Line to add |
|---|---|
| `core/…/i18n/Language.kt` | `De("de", "Deutsch")` and its case in `of()` |
| `core/…/i18n/LanguageChoice.kt` | `German` |
| `core/…/i18n/CoreMessagesOf.kt` and `KitStrings.kt` | `Language.De -> CoreDe` (and the kit strings) |
| `core/…/shell/SettingsScreen.kt` | `LanguageChoice.German to Language.De.nativeName` in the language list |
| `app/…/messages/ProductMessagesOf.kt` | `Language.De -> ProductDe` |

`core/` comes from app-boilerplate: make the same change upstream so the next sync keeps it (see [upgrading](upgrading.md)).

## 3. What does not need translating

- **Numbers:** the decimal mark comes from the language and is overridden by the device's country where they differ (`Regions.decimal`, for example Spanish in Mexico uses a point).
- **Units:** every vehicle has its own distance (km or mi), volume (litres, US or imperial gallons) and fuel economy (l/100 km, km/l, mpg US or UK). Defaults follow the device's country (`Regions.units`). Unit symbols are international.
- **Currencies:** any ISO 4217 code (`Currencies.all`). The default follows the country (`Regions.currency`), and the symbol falls back to the code.
- **Dates:** stored as days and shown with the language's month names. Dates are typed as ISO `YYYY-MM-DD`, the same in every country.
- **Data and server:** everything is stored and sent in km, ml (Wh for electric) and cents, whatever the units on screen, so the CSV and the anonymous reports do not depend on the language or the units.

## 4. Check

```sh
./gradlew :app:jvmTest
```

Add the new language to `ScreenshotTest` (one more `@Test` such as `germanLight`) and record the screenshots with `./gradlew :app:recordRoborazziJvm` to review every screen for texts that are cut off or too long.
