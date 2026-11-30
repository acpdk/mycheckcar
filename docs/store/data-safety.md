# Google Play: Data safety form

Answers for the boilerplate as shipped. Review them when a feature adds data: anything your product sends to the backend is collected data.

## MyCheckCar

**Does your app collect or share any of the required user data types?** Yes, only when the user turns on "Share anonymous data" (off by default).
**Is all of the user data collected by your app encrypted in transit?** Yes (HTTPS only).
**Do you provide a way for users to request that their data is deleted?** The reports carry no identifier, so they cannot be tied to a user; turning sharing off deletes what is waiting on the phone, and the server deletes reports after 24 months.

| Data type | Collected | Shared | Optional | Purposes |
|---|---|---|---|---|
| App info and performance → Other app performance data (vehicle consumption, service and yearly costs, make, model, year, fuel, country, currency) | Yes | No | Yes | App functionality (community totals shown back in the app; the same reports feed statistics and anonymous datasets kept inside the service, which Google counts as neither sharing nor analytics) |

The daily download of the community totals happens whether the user shares or not and carries no user data; it is not collection. Not collected: location, contacts, photos, files, personal info, financial info, app activity, analytics, crash logs. No ads.

**Target audience and content:** everyone; the app is not directed at children under 14. No ads, no user-generated content shared with others, no purchases.

## Standalone app (no `:backend`)

No data collected, no data shared. The app has no network permission.

## Connected app

**Does your app collect or share any of the required user data types?** Yes.
**Is all of the user data collected by your app encrypted in transit?** Yes (HTTPS only; cleartext is refused).
**Do you provide a way for users to request that their data is deleted?** Yes: in the app (Settings → Your data → Delete account) and on the web (`/settings/privacy`).

| Data type | Collected | Shared | Optional | Purposes |
|---|---|---|---|---|
| Personal info → Name | Yes | No | No | Account management, app functionality |
| Personal info → Email address | Yes | No | No | Account management, app functionality, developer communications (security and account emails) |
| Personal info → User IDs | Yes | No | No | Account management, app functionality |
| App info and performance | No | — | — | — |
| Device or other IDs | Yes (the push installation ID, only after the person allows notifications) | No | Yes | App functionality |

Not collected by the boilerplate: location, contacts, photos, files, health, financial info, messages, app activity, web browsing, analytics, crash logs. Processors that act on your behalf (the email provider, Paddle on the web, Apple and Google push services) are not "sharing" under Google's definitions; list them in the privacy policy.

The security log keeps the network prefix and the device's user agent for each sign-in, to show the person their own sessions; declare it under **App activity → Other actions** if your reading of the form counts it.
