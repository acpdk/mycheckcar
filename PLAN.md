# App Boilerplate — Implementation Plan

Native mobile foundation for Android and iOS, built with Kotlin Multiplatform and Compose Multiplatform. It is the base for custom apps: many will run on their own, with no server at all, and the rest connect to [`backend-boilerplate`](https://github.com/acpdk/backend-boilerplate) by default, with the same flows as [`frontend-boilerplate`](https://github.com/acpdk/frontend-boilerplate). The interface is the **DK design system** ([`diseno-base`](https://github.com/acpdk/diseno-base)): its tokens, fonts, icons and editorial register, unmodified.

Status: phase 1 implemented (§13). Research pass: 2026-11-27, against backend `PLAN.md` (2026-11-25), frontend `PLAN.md` §1–19, web `PLAN.md` and `diseno-base` `75dc85b`.

---

## 1. Goals

| Goal | Definition of done |
|---|---|
| Reusable base | A new app edits `app/` and `product.properties` without touching core code |
| Backend optional | A standalone app removes one Gradle dependency and one line of `Product`; it then ships no network code, no `INTERNET` permission and no backend screens |
| Backend ready | With the default configuration, every user-facing backend flow works: sign-in methods, MFA, passkeys, organizations, invitations, privacy, entitlements |
| Upgradable | Core updates arrive via `git merge upstream`; contract or API changes surface as compiler errors |
| Secure by default | Credentials only in Keystore/Keychain, no cleartext traffic, no third-party SDKs, no exported components besides the launcher, fail-closed session handling |
| Privacy compliant | No analytics, crash reporters or advertising identifiers; privacy manifest and Data Safety answers generated from the code; in-app account deletion |
| Fast | Budgets enforced in CI for cold start, download size and frame time (§9) |
| Native | Compiled to native code on both platforms: no JavaScript runtime, no WebView, platform APIs for credentials, passkeys, attestation and purchases |
| Minimal | Smallest dependency set and code surface that meets the goals above |

Non-goals: WebView or hybrid shells, JavaScript runtimes, a dependency injection framework, an MVI or Redux library, an ORM, analytics or crash-reporting SDKs, certificate pinning (§8.3), desktop and web targets, tablets-first layouts, Wear OS, watchOS and TV.

---

## 2. Code Principles

These rules apply to every line in the repository. They mirror the backend, frontend and website.

1. English only: identifiers, message keys, docs, commit messages. User-facing text lives in message catalogs, never in composables.
2. No comments in code. Names, types and small functions carry the meaning. Rationale lives in this plan and in commit messages. A detekt rule in `build-logic` (`NoComments`) fails the build on any comment outside generated sources and the DK kit copy (`dk/`), which is upstream code kept unchanged.
3. Minimal code: no abstraction without two real uses or an external boundary (backend, Keystore, Keychain, StoreKit, Play Billing, push services). No wrappers around libraries that only rename them.
4. Generate instead of write: API types, DK tokens and icons, the environment object, the privacy manifest and the app icons are generated. Hand-written code covers only behavior.
5. Parse at the boundary: data enters through the typed API client, deep-link parsers, form submission or the local database, and is trusted afterwards. Newtypes (`UserId`, `OrgId`, `Email`) are `value class`es built only there.
6. Fail closed: an unknown session state is signed out, an unknown permission is denied, an unknown deep link is ignored, a failed attestation refuses the action.
7. One way to do each thing: one HTTP client, one error type, one screen pattern (§7.2), one way to navigate, one way to store a preference, one way to store a secret.
8. Server is the source of truth when there is a server: the client keeps no copy of server data outside its cache, and never decides authorization on its own.
9. Small files that read top-down. One public composable or class per file. No `utils` or `common` grab-bags.
10. Strict tooling: Kotlin `allWarningsAsErrors`, `explicitApi()` in library modules, detekt and ktlint with warnings as errors. Forbidden: `!!`, `lateinit` outside tests, `GlobalScope`, `runBlocking` outside tests, `println`, `TODO`, reflection, `Any` in public signatures, mutable public state.

### 2.1 Naming

| Thing | Convention | Example |
|---|---|---|
| Files | PascalCase, named after their single public declaration | `SignInScreen.kt` |
| Packages | lowercase, by feature, never by layer | `core.ui`, `backend.auth`, `app.notes` |
| Screen | `<Name>Screen` composable + `<Name>Model` + `<Name>State` | `MembersScreen`, `MembersModel`, `MembersState` |
| Routes | `@Serializable` objects or data classes named after the screen | `data class Members(val orgId: OrgId)` |
| API calls | verb + resource on the feature's client | `members.list(orgId)`, `sessions.revoke(id)` |
| Message functions | camelCase, `<feature><Screen><Text>` | `authSignInTitle`, `orgsMembersCount(n)` |
| Product messages | prefixed `product` | `productNavHome` |
| Gradle modules | kebab-case | `:core`, `:net`, `:backend`, `:app` |

---

## 3. What the Other Repositories Dictate

| Fact | Consequence for the app |
|---|---|
| Backend sessions are opaque 256-bit tokens hashed in the database; no JWT anywhere | The app holds an opaque session token, never a JWT, stored only in Keystore/Keychain |
| Browsers authenticate with `__Host-session`; the CSRF guard blocks unsafe requests with cookies that carry neither `Sec-Fetch-Site` nor a matching `Origin` (`crates/kernel/src/http.rs`) | Native clients cannot use the cookie. The backend accepts session tokens in `Authorization: Bearer` (§12, PR A). No cookies are ever stored by the app |
| Magic link and OIDC bind the ceremony to the requesting browser with a cookie (`magic.rs`, `oidc.rs`) | The app generates the binding secret itself and sends it in a header; the backend stores the same hash (§12, PR B) |
| WebAuthn RP ID is the host of `APP_PUBLIC_ORIGIN` (`identity/src/service.rs`) | Passkeys use the app domain through associated domains (iOS) and Digital Asset Links (Android); the backend accepts the Android `apk-key-hash` origin (§12, PR C) |
| Email links point to `{APP_PUBLIC_ORIGIN}/verify-email`, `/reset-password`, `/accept-invitation`, with the token in the fragment | The same URLs open the app through Universal Links and App Links when installed, and the web app otherwise. The frontend serves the association files (§12, PR F) |
| Errors are RFC 9457 with stable types: `mfa-required`, `step-up-required`, `challenge-required`, `device-bound-required`, `upgrade-required` | One `Problem` sealed type and the same recovery rules as the frontend (§7.4) |
| Turnstile guards sign-up, reset and login floods; production requires it | Turnstile has no native SDK. The backend accepts App Attest or Play Integrity as the challenge answer for native clients (§12, PR D) |
| Billing is Paddle, bound to an organization by `checkout_token`; entitlements come from `plans.toml` | The app reads entitlements and gates features. Selling digital subscriptions inside the app needs StoreKit and Play Billing, mapped to the same entitlements (§12, PR G) |
| `GET /me` returns user, organizations, role and entitlements in one call | One call at startup; its last answer is kept on the device so the first screen renders without the network |
| The backend does not read `Idempotency-Key`; the frontend retries only refused requests | Same rule: no automatic retry of a request the backend may have applied |
| Locales `en` and `es`; locale stored on the account | Same locales; the account locale wins when signed in, the per-app system language otherwise |
| `diseno-base` ships the DK kit for Compose Multiplatform (`compose/…/dev/acpdk/kit`: `DkTokens.kt` generated from `tokens.json`, `DkTheme`, `DkKit`, `DkComponents`, `DkSettings`, `DkIcons`) and the fonts as TTF; rules in `docs/DESIGN.md` and `docs/UI.md` | The app copies that kit unchanged into `dk/`, pinned in `dk.lock`, like the website's `src/dk/`. Nothing is redrawn or regenerated here (§10) |
| DK rules: no bottom tab bar, pages instead of modals (only five modals), Settings in a fixed order, one accent action per view, 44/48 touch targets | The shell uses the DK `Bar`, a drawer with `NavItem`s and `Page`s; Settings follows the fixed order (§5.5) |
| Supply chain: 14/60-day release age, frozen lockfiles, Actions pinned by SHA, `zizmor`, SBOM and provenance | Same rules with Gradle dependency verification and Renovate (§8.5) |
| Account erasure and data exports exist in `modules/privacy` | In-app account deletion (required by both stores) and export requests come for free |

---

## 4. Technology Stack

Exact versions are pinned at scaffold time in `gradle/libs.versions.toml` and verified by checksum in `gradle/verification-metadata.xml`. A release is adopted only when it is at least 14 days old, and a new major version only when it is at least 60 days old. Renovate enforces both.

| Concern | Choice |
|---|---|
| Language | Kotlin (latest stable, K2 compiler) on Android and iOS; Swift only for the iOS entry point and entitlements |
| UI | Compose Multiplatform, one UI for both platforms, drawn only with the DK kit from `diseno-base` (`dev.acpdk.kit`), which maps its tokens to Material 3 roles |
| Architecture components | `androidx.lifecycle` ViewModel and `androidx.navigation` for Compose Multiplatform, with type-safe `@Serializable` routes |
| Concurrency | `kotlinx.coroutines`, structured scopes only |
| Serialization | `kotlinx.serialization` (code generated at compile time, no reflection) |
| HTTP (`:net` only) | Ktor client: OkHttp engine on Android, Darwin engine (`NSURLSession`) on iOS |
| API client (`:backend` only) | Generated from `openapi.json` at build time (§7.5) |
| Local database (when the app needs one) | SQLDelight: plain SQL checked at compile time, the same approach as `sqlx` in the backend |
| Preferences | `androidx.datastore` (Preferences), multiplatform |
| Secrets | `expect`/`actual` `SecretStore`: Android Keystore (StrongBox when present, non-exportable AES-GCM key) and iOS Keychain (`kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly`) |
| Passkeys | Android Credential Manager, iOS `AuthenticationServices`, behind one `expect`/`actual` interface |
| Attestation | Play Integrity (Android), App Attest (iOS) |
| Purchases | Play Billing (Android), StoreKit 2 (iOS), phase 7 |
| Push | Firebase Cloud Messaging HTTP v1 without the Firebase SDK where possible (§7.7), APNs on iOS |
| Biometrics | `BiometricPrompt` and `LocalAuthentication`, optional app lock |
| Dependency injection | None: one `AppGraph` built by hand in each platform entry point, constructor injection everywhere |
| Lint and format | detekt (with formatting rules) and the `NoComments` rule |
| Unit tests | `kotlin.test`, `kotlinx-coroutines-test`, Ktor `MockEngine` |
| UI tests | Compose Multiplatform `runComposeUiTest`; Roborazzi screenshots of every DK component |
| End to end | Maestro flows on an Android emulator and an iOS simulator |
| Benchmarks | Jetpack Macrobenchmark and Baseline Profiles (Android), XCTest metrics (iOS) |
| Build | Gradle with the Kotlin DSL, version catalog, convention plugins in `build-logic/`, configuration cache, build cache |
| Dependency updates | Renovate, 14-day minimum release age, weekly grouped PRs, no automerge for runtime libraries |

Runtime libraries of the standalone build are exactly: Compose Multiplatform with the three libraries the DK kit needs (`material3`, `components-resources`, `ui-backhandler`, at the versions `diseno-base` pins), `androidx.lifecycle`, `androidx.navigation`, `androidx.datastore`, `kotlinx.coroutines`, `kotlinx.serialization`. `:net` adds Ktor; `:backend` adds nothing else. SQLDelight is added by an app that needs a database (the example feature does). A new runtime library needs a justification in its PR.

No image loading library, no date library (`kotlinx-datetime` only if a feature needs time zones; platform formatters through `expect`/`actual` otherwise), no logging library, no result library, no Firebase SDK in the standalone build.

### 4.1 Why these choices

- **Kotlin Multiplatform over two native code bases.** One code base keeps "one way to do each thing" true across platforms, while the output is still native code: Kotlin/JVM on Android, Kotlin/Native on iOS, no JavaScript runtime and no bridge. Platform APIs (Keystore, Keychain, Credential Manager, App Attest, StoreKit) are called directly through `expect`/`actual`, without third-party wrappers.
- **Compose Multiplatform over SwiftUI plus Jetpack Compose.** The DK interface is its own visual language and does not imitate either platform, so drawing it once with Compose fits; two native UI layers would double every screen for no visual gain. A screen that needs a native iOS control embeds it with `UIKitView` instead of forking the screen.
- **No DI framework.** The graph is small and explicit; a constructor call is easier to read, cannot fail at runtime and costs no startup time.
- **SQLDelight over Room.** SQL first and checked at compile time, like the backend; no ORM.
- **Ktor engines over a single bundled stack.** OkHttp and `NSURLSession` are the platforms' own network stacks: system proxy, TLS, HTTP/2 and, on iOS, HTTP/3 come from the OS.

### 4.2 Platform support

Android 9 (API 28) and later: Credential Manager passkeys, Keystore with hardware backing and Play Integrity. iOS 17.4 and later: passkeys, App Attest, StoreKit 2, the XCTest accessibility audit, and `ASWebAuthenticationSession` with an `https` callback (17.4), which lets OIDC return through the same Universal Link as the web. Older systems cannot install the app. The floor is raised by one version each year.

---

## 5. Architecture

### 5.1 Modules

```
:androidApp ──▶ :app ──▶ :backend ──▶ :net ──▶ :core ──▶ :dk
:iosApp (Xcode) ─┘         (optional)  (optional)
```

| Module | Depends on | Purpose |
|---|---|---|
| `:dk` | — | Exact copy of the `diseno-base` Compose kit and fonts. Exempt from `explicitApi` and project lint rules because it is upstream code |
| `:core` | `:dk` | Platform services, storage, secrets, i18n, DK theme and components, navigation, shell, settings, `Feature` and `Product` contracts. No network code, no `INTERNET` permission |
| `:net` | `:core` | HTTP client, `Problem`, timeouts, retry rules, response cache, connectivity. Declares `INTERNET`. Usable on its own by apps that call other APIs |
| `:backend` | `:net` | Generated API client and every backend-backed feature: session, sign-in, account, organizations, privacy, entitlements, push and purchases |
| `:app` | `:core`, optionally `:net` and `:backend` | Product code. Upstream never touches it |
| `:androidApp` | `:app` | `MainActivity`, manifest, signing, Baseline Profile |
| `iosApp/` | `:app` framework | Xcode project, SwiftUI `@main` hosting `ComposeUIViewController`, entitlements, `PrivacyInfo.xcprivacy` |

The Android manifest merger adds `INTERNET` only when `:net` is in the graph, so a standalone app is offline by construction and its store privacy answers say so.

### 5.2 Repository layout

```
app-boilerplate/
├── build-logic/                    convention plugins: kmp-library, compose, quality, no-comments rule
├── core/src/
│   ├── commonMain/kotlin/core/
│   │   ├── platform/               expect declarations: SecretStore, Haptics, Share, Biometrics, AppInfo
│   │   ├── storage/                Preferences, SecretStore
│   │   ├── i18n/                   Messages interface, En, Es, Locale, formatters
│   │   ├── ui/dk/                  exact copy of the diseno-base Compose kit and fonts, dk.lock; never edited
│   │   ├── ui/                     app-level pieces built only from the kit: ProblemBanner, Gate, QrCode
│   │   ├── navigation/             Destination, DeepLink, Navigator
│   │   ├── shell/                  AppShell (Bar, drawer, Fab), Settings, About, Licenses
│   │   ├── Feature.kt
│   │   └── Product.kt
│   ├── androidMain/  iosMain/      actual implementations
│   └── commonTest/
├── net/src/                        Http, Problem, Cache, Connectivity
├── backend/src/commonMain/kotlin/backend/
│   ├── api/                        generated client (build output) and its configuration
│   ├── session/                    token, startup, sign-out, StepUp, Recovery
│   ├── auth/                       sign-in, sign-up, magic link, MFA, passkeys, OIDC
│   ├── account/                    profile, security, sessions, security log
│   ├── orgs/                       switcher, general, members, invitations
│   ├── privacy/                    consents, exports, account deletion
│   ├── billing/                    entitlements, RequireFeature, purchases (phase 7)
│   ├── push/                       registration, permission, channels (phase 6)
│   └── BackendFeature.kt
├── app/src/commonMain/kotlin/app/
│   ├── Product.kt
│   ├── messages/                   ProductEn, ProductEs
│   └── notes/                      complete example feature, offline with SQLDelight
├── androidApp/
├── iosApp/
├── openapi.json, openapi.lock      backend contract and the backend commit it comes from
├── product.properties              application id, bundle id, version, display names, backend origin
├── e2e/                            Maestro flows: standalone/, backend/
├── scripts/                        design sync, contract check, size budgets, rename
└── docs/                           adding a screen, connecting the backend, upgrading, releasing, store forms
```

### 5.3 Feature contract

The only extension point, deliberately small, like the backend `Module` trait and the frontend `Product`:

```kotlin
public interface Feature {
    public val destinations: List<Destination>
    public val navigation: List<NavEntry>
    public val settings: List<SettingsSection>
    public val deepLinks: List<DeepLinkRoute>
    public val gate: Gate?
    public suspend fun start(graph: AppGraph)
}
```

`core` builds the navigation graph, the drawer, the Settings page and the deep-link router from the features it is given. A `Gate` decides what the user sees before the app's views (for `:backend`, sign-in); the first gate that refuses wins. `start` runs once after launch, off the main thread.

### 5.4 Product contract

```kotlin
public val product: Product = Product(
    name = { productName },
    seal = "Ex",
    features = listOf(
        Notes,
        Backend(origin = Environment.backendOrigin),
    ),
    privacyPolicyVersion = "2026-11-25",
)
```

| Mode | What changes |
|---|---|
| Connected (default) | `:app` depends on `:backend`; `Backend(...)` in `features`; `backend.origin` set per environment in `product.properties` |
| Standalone | Remove `implementation(projects.backend)` from `app/build.gradle.kts` and the `Backend(...)` line. `:net` and the `INTERNET` permission go with it unless the app adds `:net` itself |
| Other API | Keep `:net`, drop `:backend`, write the app's own client on `Http` |

The compiler finds every leftover reference. `docs/connecting-the-backend.md` lists the two edits and the backend settings each mode needs (associated domains, passkey origins, push keys).

### 5.5 Shell

Following `docs/UI.md`, there is never a bottom tab bar. The shell is the DK `Bar` (seal and wordmark, then actions in the fixed order, Settings last), a `ModalNavigationDrawer` with one `NavItem` per feature view when there is more than one, a `Fab` for the view's primary action on narrow screens, and `Page`s with Back for everything else. Back closes only the top layer: sheets and menus first, then the last page.

Settings is one page in the DK fixed order, and each feature fills its slot:

| Order | Group | Standalone | Added by `:backend` |
|---|---|---|---|
| 1 | The app's own groups | From `:app` features | Account (profile), Organization (switcher, general, members, invitations) |
| 2 | Appearance | Theme (Light · System · Dark), Language | — |
| 3 | Security | Auto-lock when the app lock is on | Password, two-step verification, passkeys, security log |
| 4 | Devices | — | `DevicesPage` with the backend sessions, revoke one or all others |
| 5 | Your data | The app's exports | Consents, data export, account deletion (last, with confirmation) |
| 6 | About | `AboutPage`: version, application id, privacy sentence, licences, legal links | Sign out |

### 5.6 Upgrade model

- This repository is the `upstream` remote of app repositories.
- Upstream never edits `app/`, `product.properties`, `androidApp/src/main/res/` brand files, `iosApp/Assets.xcassets` or `store/` after the first release, so merges do not conflict.
- `openapi.json` follows a backend tag. Upgrading the backend means replacing it and fixing compiler errors.
- `CHANGELOG.md` lists breaking changes to public `core`, `net` and `backend` APIs with a migration note. `explicitApi()` and the Kotlin binary-compatibility validator make every public API change visible in review.
- `scripts/rename.sh` sets the package, application id and bundle id once, when a new app is created.

---

## 6. Runtime Flow

```
Launch ─▶ platform entry (MainActivity / @main)
          └─ AppGraph(product)            constructor calls, no reflection
             ├─ Preferences, SecretStore  read lazily
             ├─ features.start()          off main thread
             └─ AppShell
                 ├─ gates                 :backend → cached /me snapshot → views, or sign-in
                 └─ deep links            parsed to typed routes, unknown links ignored

:backend network path
App ──HTTPS (OkHttp / NSURLSession)──▶ Cloudflare (app.example.com) ──tunnel──▶ Caddy /api/v1/* ──▶ app:8080
       Authorization: Bearer <session token>
```

The app talks to `https://app.example.com/api/v1`, the same host as the passkey RP ID and the email links, so one domain is associated with the app. `api.example.com` stays reserved for API-key clients, as the backend decided.

---

## 7. Client Core

### 7.1 Navigation and deep links

- Routes are `@Serializable` types; arguments are typed, never strings.
- Deep links are parsed by each feature's `DeepLinkRoute` into a route. Unknown hosts, paths or parameters are dropped. A link that carries a token is consumed once and never written to storage, logs or the back stack's saved state.
- Android: App Links with `autoVerify`; the only exported component is `MainActivity`. iOS: Universal Links through `applinks:` associated domains. No custom URL schemes, which any app could claim.

### 7.2 Screens

One pattern, no library:

```kotlin
public data class MembersState(val members: Load<List<Member>>, val removing: MemberId? = null)

public class MembersModel(private val members: MembersApi, private val orgId: OrgId) : ViewModel() {
    public val state: StateFlow<MembersState> = ...
    public fun remove(id: MemberId) { ... }
}

@Composable
public fun MembersScreen(model: MembersModel, navigator: Navigator) { ... }
```

- State is an immutable data class exposed as `StateFlow`; the screen calls model functions; there are no effect channels, one-shot messages are part of the state and cleared when shown.
- `Load<T>` is the one loading type: `Loading`, `Ready(value, refreshing)`, `Failed(problem)`.
- Composables receive state and lambdas; only the screen composable sees the model. Previews and screenshot tests render the stateless part.

### 7.3 Data and caching

- `:net` keeps an in-memory cache per request key with stale-while-revalidate, and coalesces identical requests in flight.
- `:backend` persists the last `/me` answer in Preferences (no personal data beyond what `/me` shows on the first screen; erased on sign-out) so the app opens straight to the signed-in home and refreshes in the background.
- Local data of the app lives in SQLDelight; the example `notes` feature shows queries, migrations, a list, a form and an empty state.
- No offline write queue in the boilerplate: a write without network shows the problem and keeps the form. An app that needs offline writes adds its own, because conflict rules are product decisions.

### 7.4 Problem handling

One `Problem` sealed type built from `application/problem+json`, with the frontend's rules, applied once in the `:backend` client:

| Problem type | Behavior |
|---|---|
| `unauthenticated` | Clear session and cache, show sign-in, return to the route afterwards |
| `mfa-required` | MFA screen, then return |
| `step-up-required` | Re-authentication sheet (password, code or passkey), then retry the request once |
| `challenge-required` | Device attestation, then retry once with the attestation header (§12, PR D) |
| `device-bound-required` | Explain that a hardware-bound passkey is required |
| `upgrade-required` | Plan sheet from `GET /billing/plans` |
| `rate-limited`, `unavailable` | Honor `Retry-After` |
| `invalid-request`, `conflict` | Show `detail` on the form |
| network failure | Offline banner, keep the form |
| other | Generic error with `x-request-id`, copyable |

Retries happen only after the backend refused the request, so no effect is duplicated.

### 7.5 API client

The client is generated from `openapi.json` into `backend/build/generated/api` by `GenerateApiTask` in `build-logic/` (decided in phase 2): `kotlinx.serialization` data classes for every schema and one `suspend` function per operation on `ApiTransport`, with no reflection and readable output. `openapi-generator` was not adopted: it brings a large Java tool and runtime support files for a contract that uses only objects, arrays, references, maps and nullable scalars. The generator fails the build on anything outside that subset (`oneOf`, `allOf`, `enum`…) instead of guessing. Operations whose success response has no schema return `JsonObject`; today that covers the sign-in responses, so the session code reads `session_token` and `mfa_required` by name. Adding response schemas to those handlers in the backend would make them typed here with no client change. Ids stay `String` until the contract marks them. CI fails if `openapi.lock` and `openapi.json` disagree (`scripts/api-check.sh`).

### 7.6 Internationalization

Typed messages, no library, like the frontend:

```kotlin
public interface Messages {
    public val authSignInTitle: String
    public fun orgsMembersCount(count: Int): String
}
public object En : Messages { ... }
public object Es : Messages { ... }
```

A missing message is a compiler error. Plurals and formatting use the platform's `PluralRules`, `NumberFormat` and date formatters through `expect`/`actual`. Product messages implement `ProductMessages` the same way. The language follows the account locale when signed in, the per-app system language otherwise (Android 13 per-app languages, iOS per-app language settings); in-app selection writes the same setting.

### 7.7 Push notifications (phase 6)

- Permission is asked only after an action that needs it, never at launch.
- The device token is registered with the backend per session and removed on sign-out.
- Payloads carry an event type and an id, never personal data; the app fetches the content after it opens.
- Android uses FCM because it is the only delivery channel on Google Play devices; the FCM dependency lives in `:backend/push` only, so standalone apps do not ship it.

### 7.8 Subscriptions are managed on the web

Products built on this base sell and manage every subscription on the web (Paddle through the backend). The apps never sell: they show what the organization's plan includes and nothing else. This keeps them inside both stores' rules without store billing:

- **Never in the app:** prices, offers, "upgrade" or "buy" wording, buttons, links or text that send the person to pay elsewhere (Apple 3.1.1 and 3.1.3; Google Payments policy, section 4). The Plan page lists the plan, its status, features and limits; a feature outside the plan shows "This is not included in your organization's plan" with no action. Sign-up has no payment step.
- **Google Play:** nothing is bought inside the app, so Play Billing does not apply; the app only gives access to what was bought on the web ("consumption-only"). Paid features may be unlocked in the app.
- **App Store:** unlocking in the app something bought on the web needs one of the exceptions of guideline 3.1.3:
  - (c) Enterprise services, when the product is sold only to organizations for their members, as in this base's organizations model;
  - (a) Reader apps, for periodicals, books, audio, music or video;
  - (f) Free stand-alone apps that accompany a paid web tool for VoIP, cloud storage, email or web hosting.

  The multiplatform exception (b) requires the same items to be available as in-app purchases. A product that sells to individuals and fits none of the above must keep paid features out of its iOS app or add in-app purchase (phase 7). Decide it per product before the first submission and state the exception in the App Review notes.
- **United States storefront:** Apple allows a link to web billing there. `ios.web.billing.storefronts` (empty by default) lists the App Store storefronts (ISO 3166 alpha-3, e.g. `USA`) where the app shows "Manage plan"; it reads the current one with StoreKit's `Storefront`. EU storefronts need the StoreKit External Purchase Link entitlement and its disclosure sheet, which the app does not implement. Android never links out: Google's US external links program needs the Play Billing Library's external content link APIs and transaction reporting.

---

## 8. Security

### 8.1 Credentials and storage

- The session token is the only credential on the device. It lives in `SecretStore`, is read into memory on demand and is removed on sign-out, on `unauthenticated`, and when the backend revokes the session.
- Android: an AES-GCM key in Keystore (StrongBox when available, `setUserAuthenticationRequired` only when the app lock is on) encrypts the token; backups and device transfer exclude secrets (`dataExtractionRules`). iOS: Keychain item with `ThisDeviceOnly` accessibility, so it never syncs or restores to another device.
- Recovery codes and API key secrets live only in screen state, never in storage, logs or saved state.
- Preferences hold UI settings and the `/me` snapshot only.

### 8.2 Platform hardening

- No cleartext traffic: Android network security config denies it; iOS App Transport Security defaults are kept. Debug builds allow cleartext only to `10.0.2.2` and `localhost` for the local backend.
- Only the launcher activity is exported. No content providers, no custom URL schemes, no `WebView`.
- Sensitive screens (recovery codes, API key secret, re-authentication) set `FLAG_SECURE` on Android and hide their content in the iOS app switcher snapshot.
- Release builds: R8 full mode with obfuscation; logging compiled out (`Log` is an `expect` function whose release `actual` does nothing).
- Optional app lock with biometrics or device credential, on resume after a configurable delay.
- Clipboard writes of secrets are marked sensitive (Android `EXTRA_IS_SENSITIVE`, iOS `localOnly` with expiry).

### 8.3 Network

- TLS from the platform with its trust store and Certificate Transparency checks. No certificate pinning: Cloudflare rotates certificates and intermediates, and a stale pin locks every user out until an update ships. This is recorded as a decision (§14).
- Timeouts: connect 5 s, request 15 s, configurable per call. Response bodies larger than 5 MiB are refused unless a call allows it.
- Never logged: headers, bodies, URLs with query strings, tokens.

### 8.4 Privacy

- No analytics, crash reporting, advertising identifiers or third-party SDKs by default. Crash and performance data come from Play Console vitals and Xcode Organizer, which users already consented to at the OS level.
- `PrivacyInfo.xcprivacy` and `docs/store/data-safety.md` are generated from the modules in the graph: a standalone build declares no data collected.
- With `:backend`: consents through `PUT /privacy/consents` (a product adding analytics gates it on the `analytics` consent), export requests, and account deletion reachable from Settings in two taps, as both stores require.
- No App Tracking Transparency prompt: the app does not track.

### 8.5 Supply chain

- Gradle dependency verification (`verification-metadata.xml` with SHA-256 for every artifact), version catalog, wrapper checksum validated in CI.
- 14-day minimum release age, 60 days for majors, through Renovate.
- No Gradle plugins outside the Android, Kotlin, Compose, SQLDelight, detekt, Roborazzi and CycloneDX plugins.
- GitHub Actions pinned by commit SHA, minimal `permissions:`, linted with `zizmor`.
- Signing keys only in protected GitHub environments: the Android upload key (Play App Signing holds the app key) and the iOS distribution certificate and App Store Connect API key. No signing on developer machines for release builds.
- Every release attaches an SBOM (CycloneDX) and build provenance (`actions/attest-build-provenance`).

---

## 9. Performance and Latency

### 9.1 Budget

| Metric | Target | Measured by |
|---|---|---|
| Cold start to first frame, reference mid-range Android | < 500 ms p50 | Macrobenchmark `StartupTimingMetric` in CI on an emulator profile, verified on a device before each release |
| Cold start to first frame, iOS | < 400 ms p50 | XCTest `XCTApplicationLaunchMetric` |
| Signed-in home visible after launch with network | < 1 s on 4G | Maestro timing against staging |
| Frame time while scrolling lists | No frame over 16 ms at p95 | Macrobenchmark `FrameTimingMetric` |
| Android download size (standalone shell) | Calibrated in phase 1, then enforced at +10 % | `bundletool get-size` in CI |
| iOS download size (standalone shell) | Calibrated in phase 1, then enforced at +10 % | App Store Connect size report from the CI build |

### 9.2 Application

- Baseline Profiles generated in CI and shipped with every Android release; Compose strong skipping on; stable, immutable state types.
- Nothing on the main thread at launch besides building the graph and the first frame: preferences, secrets and features start lazily or off the main thread.
- Fonts and icons are bundled; no network request is needed to draw any screen.
- Lazy lists with stable keys; images, when an app adds them, are sized at decode time.

### 9.3 Network

- One connection pool per process, HTTP/2 to Cloudflare (HTTP/3 where `NSURLSession` negotiates it), compressed responses.
- Startup makes one call (`GET /me`); screens use the backend's aggregated endpoints and `?include=` instead of chains of calls.
- Stale-while-revalidate cache and in-flight coalescing (§7.3); prefetch on navigation intent for lists already on screen.
- Optimistic updates only for reversible actions (toggles, renames); destructive actions wait for the backend.

---

## 10. Design: the DK System

The design comes entirely from [`diseno-base`](https://github.com/acpdk/diseno-base), which already implements DK for Compose Multiplatform. The app adds no tokens, colors, icons or components of its own.

- **Copy, never fork.** `scripts/dk-sync.sh <diseno-base>` copies `compose/shared/src/commonMain/kotlin/dev/acpdk/kit/` and `composeResources/font/` (Hanken Grotesk 400/500/650, IBM Plex Mono 500, licence) into `dk/` and writes `dk.lock` with the commit and the SHA-256 of every file, exactly like the website's `src/dk/dk.lock`. CI fails if a file differs from the lock.
- **One source of values.** `DkTokens.kt` is generated upstream by `scripts/tokens.py` from `tokens.json`; a token change is made in `diseno-base` and synced. No hex value, size or font appears in the app; detekt fails on raw `Color(…)`, `dp` literals outside spacing tokens, and direct Material 3 components where the kit has one.
- **One component per function.** Screens use the kit: `Bar`, `Page`, `Group { switchRow; linkRow; actionRow; segRow; inputRow; selectRow }`, `DkList`/`RowItem`, `NavItem`, `DkButton`, `IconBtn`, `Fab`, `Field`, `DkSwitch`, `CheckRow`, `Seg`, `Badge`, `Banner`, `Empty`, `Skeleton`, `Loading`, `KeyValues`, `Table`, `AboutPage`, `DevicesPage`, and the five modals `ConfirmSheet`, `PromptSheet`, `ChooseSheet`, `MenuSheet` and `ToastHost`. When something is missing, it is added to the kit in `diseno-base` for both platforms, then synced; the app never keeps a local variant.
- **Texts.** The kit's labels come from the caller; the app passes them from its typed `Messages`, so English and Spanish follow the DK voice: second person, sentence case, clear verbs ("Copy" → "Copied", "Delete forever").
- **Theme.** The app is wrapped in `DkTheme(theme, touch = true, reduceMotion = system)`: light, system or dark from Settings, 44 and 48 touch targets, motion reduced when the OS asks.
- **Patterns from `docs/UI.md`.** Pages enter from the right and Back never shows an X; reversible actions get a toast with Undo instead of a modal; destructive confirmations use a verb and the danger fill; one accent action per view; data in IBM Plex Mono with tabular figures.
- **Verification.** Roborazzi screenshots of every screen in light and dark and in both languages, compared in CI, plus the `diseno-base` skills (`dk-pantalla`, `dk-revision`, `dk-capturas`) for building and reviewing screens.
- **Brand.** App icon, splash and store images use the DK `Seal` and the product's letters and color from `product.properties` (`./gradlew brand`), like the website's `pnpm brand`.

---

## 11. Testing, CI and Release

### 11.1 Testing

| Layer | Tooling | Covers |
|---|---|---|
| Lint and rules | detekt, ktlint rules, `NoComments`, API dump check | Code rules and public API changes |
| Unit | `kotlin.test` on JVM and iOS simulator | Problem parsing, recovery, deep-link parsers, caches, messages, formatters |
| API | Ktor `MockEngine` with recorded backend answers | Every generated call used by a screen, every problem type |
| Components | `runComposeUiTest`, Roborazzi | Every DK component in light and dark, `en` and `es`, 100 % and 200 % text; screenshot diffs fail the build |
| Accessibility | Android Accessibility Test Framework through Roborazzi, XCTest `performAccessibilityAudit` | Labels, contrast, touch targets |
| End to end, standalone | Maestro | Launch → notes create, edit, delete → appearance → language |
| End to end, backend | Maestro against the backend in Docker, mail read from the backend log | Sign-up → verify through the link → sign-in → TOTP → sign out → magic link → org invite → accept → export → account deletion |
| Performance | Macrobenchmark, XCTest metrics, size checks | §9.1 budgets |

Passkey, App Attest and Play Integrity ceremonies cannot run on emulators in CI; they are covered by unit tests against recorded payloads and a manual device checklist in `docs/releasing.md`.

### 11.2 Scripts

| Command | Does |
|---|---|
| `./gradlew check` | detekt, unit and component tests, screenshot verification, API dump check |
| `./gradlew :androidApp:installDebug` | Debug build on a device or emulator, pointing at the local backend |
| `./gradlew api` | Regenerates the client from `openapi.json` |
| `scripts/dk-sync.sh <diseno-base>` | Copies the DK Compose kit and fonts into `dk/` and rewrites `dk.lock` |
| `./gradlew brand` | Regenerates icons, splash and store images |
| `./gradlew budgets` | Builds release variants and checks sizes |
| `maestro test e2e/standalone` / `e2e/backend` | End-to-end flows |
| `xcodebuild -scheme App test` | iOS tests on a simulator |

### 11.3 Pipeline

| Stage | Gate |
|---|---|
| Every push | `check` on Linux, iOS tests on a macOS runner, contract check, release builds with budgets, standalone Maestro flows on both platforms, dependency verification, `zizmor` |
| Nightly | Backend Maestro flows against the backend's latest tag in Docker, Macrobenchmarks |
| Push to `main` | Signed staging builds to Play internal testing and TestFlight |
| Tag `v*` | Signed production builds with SBOM and provenance, uploaded to Play (internal track) and App Store Connect; promotion to production is a manual step in each console |
| Rollback | Halt the staged rollout in Play; on iOS, stop the phased release and ship the previous build number +1 |

Over-the-air code updates are not used: both stores restrict them, and every change goes through the signed pipeline.

### 11.4 Environments

| Environment | Backend origin | Build |
|---|---|---|
| Development | `http://10.0.2.2:8080` (Android emulator), `http://localhost:8080` (iOS simulator) | Debug, cleartext allowed to those hosts only |
| Staging | `https://app.staging.example.com` | Release, internal testing and TestFlight |
| Production | `https://app.example.com` | Release, store tracks |

`Environment.kt` is generated from `product.properties`, so no environment value is typed in code.

---

## 12. Backend and Frontend Changes

The app works standalone without any of these. Connected mode needs PR A for phase 2 and B, C, F for phase 3; the rest arrive with their phases. Each follows the backend's own rules: newtypes, fail closed, property tests on every parser.

| PR | Repository | Change |
|---|---|---|
| A. Native sessions | backend | Session tokens accepted in `Authorization: Bearer` with a prefix distinct from API keys (e.g. `ss_`), resolved by the same `Actor` extractor and exempt from the CSRF guard because nothing ambient is sent. Sign-in endpoints return the token in the body instead of `Set-Cookie` when the request says `client: native`. Sessions record the platform for the devices list. Same rotation, idle and absolute timeouts |
| B. Ceremony binding without cookies | backend | Magic link and OIDC accept the binding secret from an `x-client-binding` header as an alternative to their cookies; the stored hash is unchanged. OIDC `start` accepts the app's redirect URL on the associated domain (`/auth/callback/{provider}`), and Sign in with Apple is added as a provider by configuration |
| C. Native passkeys | backend | `IDENTITY_ANDROID_APK_KEY_HASHES` adds `android:apk-key-hash:` origins to WebAuthn; the RP ID stays the app host |
| D. Device attestation | backend | `challenge-required` accepts an App Attest assertion or a Play Integrity verdict in a header as an alternative to Turnstile, verified with Apple and Google keys, through the `Outbound` allowlist |
| E. Push | backend | New `push` module: device registration per session, delivery jobs to APNs (token auth) and FCM HTTP v1, payloads without personal data, removal on sign-out and erasure, `PersonalData` declaration |
| F. Association files | frontend | Caddy serves `/.well-known/apple-app-site-association` (`applinks`, `webcredentials`) and `/.well-known/assetlinks.json` (`handle_all_urls`, `get_login_creds`), generated from the app ids and certificate fingerprints in its configuration |
| G. In-app purchases | backend | New `iap` module: App Store Server API and Notifications V2 (JWS verified), Google Play Developer API and Real-time Developer Notifications; product ids mapped in `plans.toml` to the same entitlements as Paddle; organization binding through `appAccountToken` / `obfuscatedAccountId` |

---

## 13. Delivery Phases

Each phase ends with green CI on both platforms and a build on the internal tracks.

### Phase 1 — Foundation (standalone)

- Repository, `build-logic`, quality rules including `NoComments`, dependency verification, CI on Linux and macOS.
- `:dk`: the DK kit synced from `diseno-base`. `:core`: preferences, i18n, navigation, shell (`Bar`, drawer, pages), Settings in the DK order, About, `Feature` and `Product`.
- `:app`: example `notes` feature with SQLDelight.
- Screenshot, accessibility and standalone Maestro tests; budgets calibrated.

Exit: a standalone app installs from Play internal testing and TestFlight, with no network permission on Android and an empty privacy declaration.

**Status (2026-11-27).** Implemented and verified on Linux: `./gradlew check` (detekt with `NoComments`, 19 tests including two UI flows on the JVM), reference screenshots in light/dark and English/Spanish (`verifyRoborazziJvm`), release APK 2.87 MB with no permissions besides an AndroidX signature permission (budget 3.2 MB), iOS sources compiled to klibs by cross-compilation, Gradle dependency verification with SHA-256. Still open for this phase:

- Run on a real Android device or emulator and on iOS: the iOS framework link, the Xcode build and the Maestro flows need macOS or an emulator, which the first CI run on GitHub covers (`ios` job) except Maestro.
- Maestro in CI with an emulator job; Macrobenchmark and Baseline Profiles; accessibility checks in the screenshot tests.
- Store uploads (internal testing, TestFlight) once signing keys exist in protected environments.
- Licences page generated from the dependency graph (the About page lists the fonts for now).
- `SecretStore` moved to phase 2, where the session token is its first use.
- Kit gaps fixed in [acpdk/diseno-base#3](https://github.com/acpdk/diseno-base/pull/3) (localizable kit strings, `DkBrand`, `AboutPage` for any brand, system reduced motion) and adopted here; `dk/dk.lock` points at the pull request until it is merged, then it is re-synced from `main`.

### Phase 2 — Network and session

- `:net`: `Http`, `Problem`, cache, connectivity.
- `:core`: `SecretStore` (Keystore, Keychain).
- `:backend`: generated client (spike from §7.5), session token in `SecretStore`, startup with the `/me` snapshot, password sign-in, sign-out, devices list.
- Backend PR A.

Exit: sign in with a password against the local backend on both platforms; revoking the session from the web signs the app out.

**Status (2026-11-27).** Implemented: [acpdk/backend-boilerplate#4](https://github.com/acpdk/backend-boilerplate/pull/4) (bearer sessions for native clients, 145 backend tests green); `SecretStore` on Keystore and Keychain; `:net` (`Http`, `Problem`); `:backend` with the generated client, `Account` and `SessionStore`, a sign-in `Gate` (password, then TOTP or recovery code), the `/me` snapshot for offline start, account and devices in Settings, the Devices page, and sign-out. `Feature` gained `gate` and `start()`. Verified on Linux: unit tests of `Http` and `Account` against a mock engine, a UI flow through the gate, a screenshot of the sign-in page, and `LiveBackendTest` against the real backend (password sign-in, devices list with the app's user agent, a session revoked from another device signs the app out). Release APK with the backend: 3.44 MB, with `INTERNET`; budgets are now 3.8 MB connected and 3.2 MB standalone. Still open: the same run on an Android emulator and an iOS simulator (no KVM or macOS here; the iOS sources compile to klibs), a backend-backed CI job, response caching and connectivity in `:net` (see phase 4).

### Phase 3 — Authentication

- Sign-up, email verification through App Links and Universal Links, forgot and reset password, magic link, TOTP and recovery codes, step-up sheet, passkeys (register, sign in, list, remove), OIDC with Google and Apple.
- Backend PRs B, C; frontend PR F.

Exit: every sign-in method of the frontend works in the app; email links open the app when installed and the web app otherwise.

**Status (2026-11-27).** Implemented: [acpdk/backend-boilerplate#5](https://github.com/acpdk/backend-boilerplate/pull/5) (ceremony bindings in `x-client-binding` for native clients, Android passkey origins; 155 backend tests green) and [acpdk/frontend-boilerplate#2](https://github.com/acpdk/frontend-boilerplate/pull/2) (`apple-app-site-association` and `assetlinks.json` from build variables). In the app: incoming links (`Link`, `Links`, `Feature.handle`), App Links with `autoVerify` and iOS associated domains for `/verify-email`, `/reset-password`, `/magic-link`, `/accept-invitation` and `/auth/callback/*`; sign-up and email confirmation, magic links, forgot and reset password, the step-up page with one automatic retry (`Http` gained `recover`, `Feature` gained `Overlay`), passkey sign-in and a Passkeys page in Settings (Credential Manager, `ASAuthorizationController`), and OIDC through Custom Tabs and `ASWebAuthenticationSession`. Session code split into `Account` (session) and `Ceremonies` (everything that leads to one). Verified on Linux: 12 ceremony tests against a mock backend, a sign-up UI flow, and `LiveCeremoniesTest` against the real backend with #5 (sign-up confirmed from the app, magic link, forgot and reset password, sign-in with the new password). Not verifiable here: passkeys and OIDC on devices (the platform adapters compile for Android and iOS but need an emulator, a simulator and a configured Google client), and App Links verification, which needs the deployed `assetlinks.json`. Deferred: Sign in with Apple, which needs backend work (a client secret signed with the team key, rotated before six months, and the `form_post` response mode); until then an iOS app that shows Google sign-in must offer an equivalent option to pass App Review (guideline 4.8), so products that enable Google on iOS should wait for it. Release APK with the backend: 4.28 MB; `credentials-play-services-auth` adds about 0.8 MB because Android 9–13 need Google Play services for passkeys, and the connected budget is now 4.7 MB.

### Phase 4 — Account and organizations

- Profile, security, security log, organization switcher, general settings, members, invitations and accepting them from a link.
- Role editing, API keys and the audit log stay in the web app and open it from Settings: they are administration tasks, and keeping them on the web keeps the app smaller. An app that needs them adds the screens on the same client.

Exit: the backend Maestro flow up to the invitation passes nightly.

**Status (2026-11-27).** Implemented with no backend or frontend change: Profile (name, email language); Security (change password, two-step verification with the setup key, an `otpauth://` button for the authenticator app and the recovery codes shown once, passkeys, security log); `Organizations` with the active organization remembered per device and exposed as `BackendFeature.organization` for product features; organization switcher and creation; General (name, require two-step verification, delete); Members (change role, remove); Invitations (send with a role, revoke) and accepting them from the email link, also when the link arrives before signing in. Settings entries follow the role's permissions; roles, API keys and the audit log open the web app. Secrets copied to the clipboard are marked sensitive on Android. Verified on Linux: `OrganizationsTest`, a UI flow through Settings and Members, a signed-in Settings screenshot, and `LiveOrganizationsTest` against the real backend (one person creates an organization and invites another, who signs up on another device and joins from the email link with the member role; two-step verification turned on with a computed code, then sign-in with a recovery code). Response caching and connectivity in `:net` stay out: every page loads on open, the lists are short, and offline start already comes from the `/me` snapshot; a product with large lists adds caching where it needs it. The Maestro flow and the nightly job need an emulator and are still open.

### Phase 5 — Privacy, entitlements and challenge

- Consents, user and organization export requests (download through the share sheet), account deletion.
- Entitlements, `RequireFeature`, plan sheet, "Manage plan" link.
- Backend PR D; attestation answers `challenge-required`.

Exit: the full backend Maestro flow passes, including account deletion; store forms for privacy and deletion are filled from `docs/store/`.

**Status (2026-11-27).** App side implemented with no backend or frontend change. Settings gained a "Your data" group: Privacy choices (one switch per purpose the backend lists, sent with the product's privacy policy version), Export your data (request a copy, list the copies and download a ready one through the share sheet: `Sharing` in `:core`, `FileProvider` on Android and `UIActivityViewController` on iOS) and Delete account (schedule after a confirmation, see the date, cancel). Owners also get Export organization data. `Billing` loads the plan of the active organization when the role has `billing.read` and exposes it to product features through `BackendFeature.billing`; `RequireFeature` shows its content only when the plan includes the feature, or an upgrade banner with a link to the Plan page, which lists plans, subscriptions, features and limits and opens the web app to manage the plan (`upgrade-required` answers show the same message). Verified on Linux: `PrivacyAndBillingTest`, two UI flows (download an export, schedule and cancel the deletion; plan entitlements), screenshots of the four pages in light and dark, and a live test against the real backend (consent, personal export downloaded, organization export, deletion scheduled and cancelled, plan of the personal organization). Backend PR D is [acpdk/backend-boilerplate#6](https://github.com/acpdk/backend-boilerplate/pull/6): `POST /auth/device-challenge` gives a single-use challenge and `x-device-attestation` answers `challenge-required` with App Attest (verified up to the Apple root against a genuine attestation in the tests) or Play Integrity (decoded by Google). The app asks for a challenge, proves itself with `DeviceAttestation` (`AndroidAttestation`, `IosAttestation`) and retries once; when it cannot, the message asks to try later or continue on the web. Still open: the ceremonies on real devices with a Google Cloud project, the Maestro flow and `docs/store/`, which need devices and the store consoles.

### Phase 6 — Push

- Backend PR E; registration, permission at the point of need, Android channels, notification taps routed through deep links.

Exit: an export-ready event reaches both platforms and opens the export.

**Status (2026-11-28).** Backend PR E is [acpdk/backend-boilerplate#7](https://github.com/acpdk/backend-boilerplate/pull/7): a `push` module with one device per session (encrypted token, removed with the session or the account), `kernel::Notification` for any module, delivery jobs to APNs (token auth, HTTP/2) and FCM HTTP v1 with only the kind and id, and `privacy.export_ready` when an export is ready. In the app: `PushPlatform` (`AndroidPush` with Firebase Cloud Messaging configured from `product.properties` without the Google Services plugin, `IosPush` with APNs through the `AppDelegate`), `Push` registers the token when the app starts signed in with permission and when the token changes; permission is asked at the point of need (a "Notify me" banner after requesting an export); Android shows the text in the "Account updates" channel and iOS from `Localizable.strings`; a tap opens the export through an internal link, and `Feature.route` keeps the page until the gate opens. Verified on Linux: backend unit and integration tests (registration, removal on sign-out, a ready export enqueues a delivery without personal data), app unit tests (registration only with permission, attestation retry) and a UI flow (a notification link opens the exports after signing in). Not verifiable here: delivery to real devices, which needs an APNs key, a Firebase project and devices. Release APK with the backend: 4.70 MB; `firebase-messaging` and Play Integrity add about 0.42 MB, and the connected budget is now 5.2 MB. FCM uses the Firebase installation ID (`register()` and `onRegistered`), since `firebase-messaging` 25.1 deprecates registration tokens.

### Phase 7 — In-app purchases (parked)

- Backend PR G; StoreKit 2 and Play Billing purchase, restore and manage flows bound to the organization; Play's external content links where a product wants them.
- Parked on 2026-11-28: products built on this base sell mostly to organizations on the web, and store billing costs 15–30 % of each sale. A product that sells to individuals inside the app picks it up.

Exit: a sandbox purchase on each store grants the same entitlement as a Paddle subscription and revocation removes it.

### Phase 8 — Release and developer experience

- `./gradlew brand`, store listing templates, `scripts/rename.sh`.
- Guides: adding a screen, connecting and disconnecting the backend, upgrading from upstream, releasing, store review checklist.

Exit: a new app goes from `git clone` to a TestFlight and Play internal build following only the docs.

**Status (2026-11-28).** `product.properties` is the single source of the product: `GenerateProductTask` turns the name, the brand letters, the DK color and the privacy policy version into `ProductConfig`, and `./gradlew brand` renders with Compose and the DK fonts the Android adaptive and monochrome icon, the window color (DK background in light and dark, which is also the Android 12 splash), the iOS app icon (opaque) and launch color, and the Play icon, Play feature graphic and App Store icon in `store/`. `scripts/rename.sh <package> <name> [letters]` moves the packages and sets the ids once; a renamed copy (`com.acme.tasks`, "Acme Tasks") built and passed its tests. The entry points are now `MainApplication` and `MainApp`. Android release builds sign with an upload key from the environment; iOS takes the team id from `product.properties`. The privacy manifest declares what the connected build collects. Guides: [starting a new app](docs/new-app.md), [releasing](docs/releasing.md) with the device checklist, [upgrading](docs/upgrading.md), and [`docs/store/`](docs/store/) (listings, Data safety, App Privacy, review checklist). Not verifiable here: an actual upload to Play Console and TestFlight, which needs the developer accounts, and the iOS archive, which needs macOS.

---

## 14. Decisions

| Topic | Decision |
|---|---|
| Platform approach | Kotlin Multiplatform, native code on both platforms |
| UI | Compose Multiplatform with the DK kit copied unchanged from `diseno-base`; `UIKitView` for the rare native iOS control |
| Navigation shell | DK `Bar`, drawer with `NavItem`s, pages with Back; never a bottom tab bar |
| Backend | Optional `:backend` module, included by default; standalone apps ship no network code |
| Authentication | Opaque backend session token in `Authorization: Bearer`, stored in Keystore/Keychain; no cookies, no JWT |
| API host | `app.example.com/api/v1`, the same host as passkeys and email links |
| Bot protection | App Attest and Play Integrity instead of Turnstile |
| Deep links | App Links and Universal Links only; no custom schemes |
| Certificate pinning | Not used; platform trust store and Certificate Transparency |
| Telemetry | None by default; store consoles only |
| Code updates | Store releases only; no over-the-air code |
| Administration screens | Roles, API keys and audit log stay in the web app |
| Locales | `en`, `es` |
| Minimum systems | Android 9 (API 28), iOS 17.4 |

---

## 15. Risks

| Risk | Mitigation |
|---|---|
| Compose Multiplatform on iOS: text input, accessibility or scroll behaviour behind SwiftUI in some cases | XCTest accessibility audit and Maestro flows on iOS in every CI run; `UIKitView` for a control that does not meet the bar |
| Kotlin/Native build times and macOS runner cost | Build cache, configuration cache, iOS jobs only for `iosMain`/`commonMain` changes on pull requests, full runs on `main` |
| OpenAPI generator output quality | Spike in phase 2 with explicit criteria; own generator in `build-logic` as the fallback |
| Store rules on external purchase links change by country | "Manage plan" is a per-storefront product setting, off by default; phase 7 removes the dependency on links |
| FCM needed on Android for push | Confined to `:backend/push`; standalone apps never include it |
| Ceremonies untestable on emulators | Recorded-payload unit tests plus the release device checklist |
| The DK kit depends on a Material 3 pre-release | The version is the one `diseno-base` pins and tests; it moves only when `diseno-base` moves, and the 14/60-day rule applies there |

---

## 16. References

- Backend: `PLAN.md`, `crates/kernel/src/http.rs` (CSRF guard), `modules/identity/src/{session,magic,oidc,service}.rs`
- Frontend: `PLAN.md` §3, §5.4, §7, §8, §19; `src/core/api/`, `src/core/ui/`
- Website: `PLAN.md` §2–3, `scripts/dk-sync.sh`, `scripts/brand-assets.ts`
- Design: `diseno-base` `docs/DESIGN.md`, `docs/UI.md`, `tokens/tokens.json`, `compose/README.md`, `compose/shared/src/commonMain/kotlin/dev/acpdk/kit/`
- Kotlin Multiplatform and Compose Multiplatform documentation (kotlinlang.org, jetbrains.com)
- Android: Credential Manager, Keystore, Play Integrity, App Links, Baseline Profiles, Play Billing
- Apple: AuthenticationServices passkeys, Keychain Services, App Attest, Universal Links, StoreKit 2, privacy manifests
- OWASP MASVS 2 and MASTG for the mobile security controls in §8
