# Starting a new app

From `git clone` to an internal build on Google Play and TestFlight. Each step links to the guide with the details.

## 1. Repository

```sh
git clone https://github.com/acpdk/app-boilerplate.git acme-tasks
cd acme-tasks
git remote rename origin upstream
git remote add origin git@github.com:acme/acme-tasks.git
```

Keeping `upstream` lets you merge improvements later ([upgrading](upgrading.md)).

## 2. Identity and brand

```sh
scripts/rename.sh com.acme.tasks "Acme Tasks" At
```

It moves the Kotlin packages, sets `app.id`, `app.name` and `brand.letters` in `product.properties`, the iOS bundle prefix, and the Maestro flows. Then pick the color (a `DkApp` entry such as `Notes`, `Mail` or `Drive`) in `brand.color` and regenerate the icons and store images:

```sh
./gradlew brand
```

`./gradlew brand` writes the Android adaptive icon, the iOS app icon and launch color, and `store/` (Play icon, Play feature graphic, App Store icon). The letters and the color also reach the app through the generated `ProductConfig`.

## 3. Product settings

Fill `product.properties`:

| Key | Value |
|---|---|
| `app.version.name`, `app.version.code` | `1.0.0` and `1`; raise the code on every upload |
| `app.links.host` | The web app's host; email links open the app there |
| `backend.origin`, `backend.origin.debug` | The API origin, and the one the Android emulator uses |
| `privacy.policy.version` | The version of the privacy policy the person accepts |
| `legal.privacy.url`, `legal.terms.url` | Public pages of the privacy policy and terms; both stores require them inside the app (About and sign-up) |
| `ios.team.id` | Apple Developer team id |
| `ios.web.billing.storefronts` | Leave empty unless you may link to web billing ([PLAN §7.8](../PLAN.md)) |
| `google.cloud.project.number`, `firebase.*` | Play Integrity and push on Android ([connecting the backend](connecting-the-backend.md)) |

A standalone app (no backend) follows [connecting the backend § Standalone apps](connecting-the-backend.md#standalone-apps).

## 4. Product code

Replace the notes example with your features ([adding a feature](adding-a-feature.md)), following the DK rules ([design](design.md)). Keep `./gradlew check` green and the reference screenshots current.

## 5. Stores

Create the app in Play Console and App Store Connect, fill the listing and the privacy forms from [`docs/store/`](store/), and ship the first internal build ([releasing](releasing.md)).
