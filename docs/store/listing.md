# Store listings

Copy this table into a document per app and fill it in English and Spanish. The images come from `./gradlew brand` (`store/`) and from screenshots taken on devices.

| Field | Google Play | App Store |
|---|---|---|
| Name | 30 characters | 30 characters |
| Short text | Short description, 80 characters | Subtitle, 30 characters |
| Description | 4000 characters | 4000 characters, plus promotional text (170) that can change without a review |
| Keywords | None (the description is indexed) | 100 characters, comma-separated |
| Icon | `store/play-icon-512.png` | `store/app-store-icon-1024.png` (also in the app) |
| Feature graphic | `store/play-feature-graphic.png` (1024 × 500) | None |
| Phone screenshots | 2–8, from the release build | The largest iPhone size App Store Connect asks for; it scales the rest |
| Tablet screenshots | Only if you target tablets | Required while the app supports iPad (`TARGETED_DEVICE_FAMILY`) |
| Category | Productivity, Business… | Same |
| Contact | Email (required), website | Support URL (required), marketing URL |
| Privacy policy URL | Required | Required |
| Account deletion URL | Required for apps with accounts: the web app's `/settings/privacy` | Not a field; deletion must be inside the app (Settings → Your data → Delete account) |

Write the texts in the DK voice: sentence case, address the person as "you" (`tú` in Spanish), plain verbs, no superlatives. Screenshots show real screens in light mode with sample data, never a mock-up.
