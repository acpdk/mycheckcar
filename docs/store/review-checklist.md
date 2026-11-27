# Store review checklist

Go through it before every submission that changes features, permissions or data.

## Both stores

- [ ] A reviewer account on the production backend with sample data, its email and password in the review notes (App Store Connect → App Review Information; Play Console → App access).
- [ ] The privacy forms ([data safety](data-safety.md), [app privacy](app-privacy.md)) match what the build sends.
- [ ] Account deletion works in the app and the deletion URL is set in Play Console.
- [ ] No text, button or link says how or where to buy outside the store ([PLAN §7.8](../../PLAN.md)); `ios.web.billing.storefronts` lists only storefronts where links are allowed.
- [ ] Notifications are asked only after the person asks for something that needs them.
- [ ] The device checklist in [releasing](../releasing.md) passed.

## App Store

- [ ] Sign in with Apple: if the iOS build shows Google sign-in (or any other third-party login), it must also offer an equivalent option such as Sign in with Apple (guideline 4.8). Until the backend supports it, hide third-party providers on iOS.
- [ ] Push and App Attest capabilities are enabled for the bundle id; the entitlements use the production environment in Release.
- [ ] `ITSAppUsesNonExemptEncryption` is `false` (the app only uses the system's HTTPS).
- [ ] iPad: either provide iPad screenshots and check the layouts, or limit `TARGETED_DEVICE_FAMILY` to iPhone.

## Google Play

- [ ] Target API level meets Play's current requirement (`android-targetSdk` in `gradle/libs.versions.toml`).
- [ ] Content rating questionnaire, target audience, ads declaration (no ads), and the Play Integrity project linked.
- [ ] `POST_NOTIFICATIONS` is requested only from the "Notify me" banner.
