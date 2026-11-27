# Store review checklist

Go through it before every submission that changes features, permissions or data.

## Both stores

- [ ] A reviewer account on the production backend with sample data, its email and password in the review notes (App Store Connect → App Review Information; Play Console → App access).
- [ ] The privacy forms ([data safety](data-safety.md), [app privacy](app-privacy.md)) match what the build sends.
- [ ] Account deletion works in the app and the deletion URL is set in Play Console.
- [ ] No billing in the app: no price, offer, subscription status, renewal date, invoice, "upgrade" wording, or button, link or text that leads to billing ([PLAN §7.8](../../PLAN.md)). The Plan page shows only the plan name, features and limits.
- [ ] The privacy policy and the terms open from About and from sign-up (`legal.privacy.url`, `legal.terms.url`), and the store listings use the same URLs.
- [ ] The privacy text in About is true for this build (the connected build says the account lives on your servers).
- [ ] Notifications are asked only after the person asks for something that needs them.
- [ ] The device checklist in [releasing](../releasing.md) passed.

## App Store

- [ ] Web-only paid features: the review notes name the guideline 3.1.3 exception the product uses (enterprise services for products sold to organizations), or the iOS app keeps paid features out ([PLAN §7.8](../../PLAN.md)).
- [ ] Sign in with Apple: the backend lists `apple` whenever it lists another provider, and the bundle id has the Sign in with Apple capability. Without `apple`, the iOS app hides the other providers (guideline 4.8).
- [ ] Account deletion revokes Apple's tokens (the backend does it during erasure); check it once with a test account.
- [ ] Push and App Attest capabilities are enabled for the bundle id; the entitlements use the production environment in Release.
- [ ] `ITSAppUsesNonExemptEncryption` is `false` (the app only uses the system's HTTPS).
- [ ] iPad: either provide iPad screenshots and check the layouts, or limit `TARGETED_DEVICE_FAMILY` to iPhone.

## Google Play

- [ ] Target API level meets Play's current requirement (`android-targetSdk` in `gradle/libs.versions.toml`).
- [ ] Content rating questionnaire, target audience, ads declaration (no ads), and the Play Integrity project linked.
- [ ] `POST_NOTIFICATIONS` is requested only from the "Notify me" banner.
