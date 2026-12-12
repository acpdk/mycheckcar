# Google Play: Data safety form

**Does your app collect or share any of the required user data types?** No.

MyCheckCar has no accounts, no analytics, no crash reporting and no `INTERNET` permission (`scripts/size-budget.sh` fails the release build if it appears). Every record stays on the phone; the only way data leaves it is a CSV export the user shares themselves, which Google does not count as collection.

**Target audience and content:** everyone; the app is not directed at children under 14. No ads, no user-generated content shared with others, no purchases.
