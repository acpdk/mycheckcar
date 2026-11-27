# Connecting the backend

By default the app connects to [`backend-boilerplate`](https://github.com/acpdk/backend-boilerplate): `:app` depends on `:backend`, and `AppGraph` adds `BackendFeature` when the platform passes a `Connection`. The backend feature adds a sign-in gate, the account and devices groups in Settings, and the Devices page.

## Origins

`product.properties`:

| Key | Used by |
|---|---|
| `backend.origin` | Android release builds and iOS (`BackendOrigin` in `Info.plist`, written by `scripts/ios-config.sh`) |
| `backend.origin.debug` | Android debug builds; `http://10.0.2.2:8080` reaches the backend on the host from the emulator. Cleartext is allowed only to `10.0.2.2` and `localhost`, and only in debug |

On the iOS simulator, a local backend over plain HTTP needs `NSAllowsLocalNetworking` in a local copy of `Info.plist`; do not ship it.

The backend must include native bearer sessions ([acpdk/backend-boilerplate#4](https://github.com/acpdk/backend-boilerplate/pull/4)). The app always sends `x-session-transport: bearer` and keeps the `ss_…` token in `SecretStore` (Keystore on Android, Keychain on iOS).

## What works today

Password sign-in; sign-up with email confirmation; magic links; forgot and reset password; two-step verification with an authenticator or recovery code; passkey sign-in and a Passkeys page in Settings; sign-in with the providers the backend lists (`GET /auth/providers`); the signed-in home from the last `/me` answer while offline; devices and sign-out; profile, password, two-step verification with recovery codes, security log; organizations (switch, create, general settings, members, invitations, and accepting an invitation from its email link). Settings shows only what the role allows; roles, API keys, the audit log and billing live only on the web, and the app does not link to them. Product features read the active organization from `BackendFeature.organization`. Your data: privacy choices, personal and organization exports downloaded through the share sheet, and account deletion with a grace period. Plans: `BackendFeature.billing` holds the active organization's plan when the role has `billing.read`; wrap paid screens in `RequireFeature(billing, "feature") { … }`, which shows a neutral notice when the plan does not include the feature. Subscriptions are bought and managed only on the web, and the app never says how or where to buy; read `PLAN.md` §7.8 before the first iOS submission, because the App Store accepts web-only paid features only under the exceptions listed there. Pass the privacy policy version your product shows to `BackendFeature.create`. Sensitive actions that need a recent password (`step-up-required`) open a "Confirm it's you" page and retry once. Sign in with Apple needs [backend-boilerplate#9](https://github.com/acpdk/backend-boilerplate/pull/9): the iOS app signs in natively (`IosAppleSignIn`, Apple's own button) and Android through the web like Google. On iOS other providers appear only when the backend also lists `apple`, because guideline 4.8 requires it next to them.

The backend must be at the commit in `openapi.lock` or later: it includes native sessions and ceremonies (#4, #5), device attestation (#6) and push notifications (#7).

## Device attestation

When a flood of sign-ins or sign-ups makes the backend ask for a challenge (`challenge-required`), the web shows Turnstile; the app proves instead that it is the genuine app on a genuine device, and retries once:

| Platform | App | Backend |
|---|---|---|
| Android | Play Integrity (standard requests). Set `google.cloud.project.number` in `product.properties`: the Google Cloud project linked to the app in Play Console | `IDENTITY_PLAY_INTEGRITY_PACKAGE`, `IDENTITY_GOOGLE_SERVICE_ACCOUNT_FILE` and `IDENTITY_ANDROID_APK_KEY_HASHES` |
| iOS | App Attest, with the `com.apple.developer.devicecheck.appattest-environment` entitlement (development in Debug, production in Release) | `IDENTITY_APPLE_APP_IDS` (`TEAMID.com.example.app`) |

Without a project number the Android app sends no proof, and the message asks the person to try again later or continue on the web. Neither ceremony runs on an emulator or simulator; check them on a device before release.

## Push notifications

Payloads carry only a kind and an id; the app holds the text in English and Spanish and opens the matching page through an internal link (`privacy.export_ready` opens Export your data, also after signing in). Permission is asked at the point of need: after requesting an export, a banner offers "Notify me". The token is registered for the session (`PUT /push/device`) whenever the app starts signed in with permission, and it disappears with the session.

| Platform | App | Backend |
|---|---|---|
| Android | Firebase Cloud Messaging without the Google Services plugin: `firebase.application.id`, `firebase.api.key`, `firebase.project.id` and `google.cloud.project.number` (the sender id) in `product.properties`. Notifications use the "Account updates" channel; Android 13 and later ask for `POST_NOTIFICATIONS` | `PUSH_FCM_SERVICE_ACCOUNT_FILE` |
| iOS | APNs with the `aps-environment` entitlement (development in Debug, production in Release); texts in `iosApp/Resources/*.lproj/Localizable.strings` keyed by kind | `PUSH_APNS_KEY_FILE`, `PUSH_APNS_KEY_ID`, `PUSH_APNS_TEAM_ID`, `PUSH_APNS_TOPIC` |

Leave the Firebase keys empty and Android ships no push. A new kind needs its text in `BackendMessages.notifications` and both `Localizable.strings`, and its page in `Push.link` and `BackendFeature.route`.

## Links and passkeys

Email links (`/verify-email`, `/reset-password`, `/magic-link`, `/accept-invitation`) and the OIDC callback (`/auth/callback/*`) open the app on the host `app.links.host` from `product.properties`. Three places must agree:

| Where | What |
|---|---|
| App | `app.links.host` (Android App Links with `autoVerify`, iOS associated domains `applinks:` and `webcredentials:` in `iosApp/App.entitlements`) |
| Frontend ([acpdk/frontend-boilerplate#2](https://github.com/acpdk/frontend-boilerplate/pull/2)) | `APP_LINKS_APPLE_APP_IDS` (`TEAMID.com.example.app`), `APP_LINKS_ANDROID_PACKAGE`, `APP_LINKS_ANDROID_FINGERPRINTS` (SHA-256 of the Play app signing and upload certificates, `AB:CD:…`) |
| Backend | `IDENTITY_ANDROID_APK_KEY_HASHES`: the same certificates as base64url, for Android passkeys; OIDC providers with the redirect URI `https://<host>/auth/callback/<provider>`; for Apple, `IDENTITY_OIDC_APPLE_NATIVE_CLIENT_ID` set to the bundle id and Sign in with Apple enabled on it |

To try a link on an emulator before the domain is verified: `adb shell am start -a android.intent.action.VIEW -d "https://app.example.com/magic-link#token=…" com.example.app`.

## Standalone apps

1. Remove `implementation(projects.backend)` from `app/build.gradle.kts`.
2. Remove the `connection` parameter and the `backend` value from `AppGraph`, and the `BackendConnection` arguments from `androidGraph` and `iosGraph`; remove the App Links intent filter and the associated domains if the app opens no links.
3. Remove `backend.origin*`, `google.cloud.project.number` and `firebase.*` from `product.properties`, their values from `androidApp/build.gradle.kts`, the `aps-environment` and App Attest entitlements and `AppDelegate`'s push methods.
4. Empty `NSPrivacyCollectedDataTypes` in `iosApp/PrivacyInfo.xcprivacy` and answer "no data collected" in both stores' privacy forms ([`docs/store/`](store/)).

The compiler points at anything left. Without `:backend` and `:net`, the Android build has no `INTERNET` permission and `scripts/size-budget.sh` applies the standalone budget.

An app that calls another API keeps `:net`, drops `:backend`, and writes its own client on `Http`.

## Upgrading the contract

Copy `openapi.json` from the backend tag, update `openapi.lock` (commit and SHA-256), and build: the client in `backend/build/generated/api` is regenerated from it and any breaking change shows up as a compiler error. `scripts/api-check.sh` fails in CI if the file and the lock disagree.

## Live test

`LiveBackendTest` signs in against a running backend, checks the devices list and that a session revoked from another device signs the app out. `LiveOrganizationsTest` covers invitations, two-step verification, privacy choices, exports, account deletion and the plan. `LiveCeremoniesTest` signs up, confirms the address from the app, signs in with a magic link and resets the password, reading the links from the development mail log (`E2E_MAIL_LOG`, the backend's output):

```sh
E2E_BACKEND_ORIGIN=http://localhost:8080 E2E_EMAIL=you@example.com E2E_PASSWORD=… E2E_MAIL_LOG=server.log ./gradlew :backend:jvmTest --tests '*Live*'
```

Without `E2E_BACKEND_ORIGIN` the test does nothing.
