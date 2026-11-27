# Changelog

Breaking changes to the public APIs of `core` (and later `net` and `backend`) are listed here with a migration note.

## Unreleased

- Store compliance: `Product` takes `Legal` (privacy policy and terms, from `legal.*` in `product.properties`), shown in About and sign-up; About's privacy text matches connected builds; `RequireFeature` no longer takes a navigator and shows a neutral notice; `Ceremonies` and `BackendConnection` take `thirdPartySignIn`, false on iOS until Sign in with Apple.

- Phase 8: `product.properties` gained `brand.letters`, `brand.color`, `brand.family`, `privacy.policy.version` and `ios.team.id`; `AppGraph` reads the brand from the generated `ProductConfig`. `./gradlew brand`, `scripts/rename.sh`, release signing from `APP_UPLOAD_*`. Breaking: `androidGraph` takes `AndroidSettings`; the Android entry points are `MainApplication` and the iOS one `MainApp`.

- Purchases: the Plan page no longer links to web billing unless the storefront allows it. `BackendConnection` takes `webBilling`; iOS reads it from `ios.web.billing.storefronts` and StoreKit's `Storefront`. Phase 7 is parked.

- Phase 6 and attestation: push notifications and device attestation. `BackendConnection` takes optional `attestation` and `push`; `Account` takes an optional `DeviceAttestation`; `Feature` gained `route(link)` with a default; `androidGraph` takes the Google Cloud project number and `Firebase` settings; `product.properties` gained `google.cloud.project.number` and `firebase.*`.

- Phase 5: privacy choices, data exports, account deletion, plans and `RequireFeature`. Breaking: `BackendConnection` takes a `Sharing`; `BackendFeature.create` takes the privacy policy version; the `BackendFeature` constructor is private. `core` gained `Sharing` (`AndroidSharing`, `IosSharing`).

- Phase 4: profile, security pages, organizations, members and invitations. `BackendFeature` takes `Organizations`, the links host and the web origin (use `BackendFeature.create`); `Notice` gained `InvitationAccepted`; `core` gained `plainClip`.

- Phase 3: incoming links, sign-up, magic links, password reset, step-up, passkeys and OIDC. Breaking: `AppShell` takes `Links`; `AppGraph` takes a `BackendConnection` (moved to `:backend`) instead of `Connection`; `Account` lost the ceremonies, now in `Ceremonies`; `Feature` gained `handle(link)` and `Overlay()` with defaults; minimum iOS is 17.4.

- Phase 2: `SecretStore`, `:net` and `:backend` (bearer session, sign-in gate, devices). Breaking: `AppInfo` takes `device`; `Product` takes a `DkBrand`; `Feature` gained `gate` and `start()` with defaults; `Load` gained `Failed`.

- Phase 1: `:dk` kit copy, `:core` shell, settings, i18n and preferences, `:app` notes example, Android and iOS entry points.
