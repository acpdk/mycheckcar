# App Store: App Privacy

Answers for App Store Connect → App Privacy. They match `iosApp/PrivacyInfo.xcprivacy`; change both together.

## MyCheckCar

**Data Not Linked to You → Other Data**, used for App Functionality: anonymous vehicle reports (consumption, service and yearly costs, make, model, year, fuel, country, currency), sent only after the user opts in. Not used for tracking. `PrivacyInfo.xcprivacy` declares the same type as not linked and not tracking. The daily download of the community totals carries no user data.

**Age rating:** 4+; not directed at children. No ads, no purchases in v1.0 (the Patreon button is off in store builds).

## Standalone app

**Data Not Collected.** Remove the collected data types from `PrivacyInfo.xcprivacy`.

## Connected app

Tracking: **No** (no data is linked with third-party data for advertising, and the app has no SDKs that track).

| Data type | Linked to the person | Used for tracking | Purpose |
|---|---|---|---|
| Contact Info → Name | Yes | No | App Functionality |
| Contact Info → Email Address | Yes | No | App Functionality |
| Identifiers → User ID | Yes | No | App Functionality |
| Identifiers → Device ID | Yes | No | App Functionality (the APNs token, only after the person allows notifications) |

Everything else: not collected. App Attest proves the app to the backend and sends no personal data.
