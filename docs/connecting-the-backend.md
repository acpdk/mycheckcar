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

Password sign-in, two-step verification with an authenticator code or a recovery code, the signed-in home from the last `/me` answer while offline, the devices list with sign-out of one or all other devices, and sign-out. A session revoked elsewhere signs the app out on its next request. Sign-up, magic links, passkeys and social sign-in come in phase 3.

## Standalone apps

1. Remove `implementation(projects.backend)` from `app/build.gradle.kts`.
2. Remove the `connection` parameter and the `backend` value from `AppGraph`, and the `Connection` arguments from `androidGraph` and `iosGraph`.
3. Remove `backend.origin*` from `product.properties` and the `backend_origin` values from `androidApp/build.gradle.kts`.

The compiler points at anything left. Without `:backend` and `:net`, the Android build has no `INTERNET` permission and `scripts/size-budget.sh` applies the standalone budget.

An app that calls another API keeps `:net`, drops `:backend`, and writes its own client on `Http`.

## Upgrading the contract

Copy `openapi.json` from the backend tag, update `openapi.lock` (commit and SHA-256), and build: the client in `backend/build/generated/api` is regenerated from it and any breaking change shows up as a compiler error. `scripts/api-check.sh` fails in CI if the file and the lock disagree.

## Live test

`LiveBackendTest` signs in against a running backend, checks the devices list and that a session revoked from another device signs the app out:

```sh
E2E_BACKEND_ORIGIN=http://localhost:8080 E2E_EMAIL=you@example.com E2E_PASSWORD=… ./gradlew :backend:jvmTest --tests '*LiveBackendTest*'
```

Without `E2E_BACKEND_ORIGIN` the test does nothing.
