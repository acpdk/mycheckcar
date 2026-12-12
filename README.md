# MyCheckCar

Free vehicle expense tracker for Android and iOS: fill-ups, services and every other cost of your cars, with consumption, cost per kilometre and maintenance reminders. No ads, no accounts, no subscriptions and no paid tier. It is funded by its supporters on Patreon, like OBDNex.

Built on [`app-boilerplate`](https://github.com/acpdk/app-boilerplate) (Kotlin Multiplatform, Compose Multiplatform and the DK design system) in its standalone form, with no accounts and no third-party SDKs. The only network use is the opt-in anonymous sharing with [`mycheckcar-server`](https://github.com/acpdk/mycheckcar-server).

## What it does

- **Garage.** Several vehicles with make, model, year, plate, fuel (petrol, diesel, hybrid, plug-in hybrid, electric, LPG, CNG) and currency. Archive a sold car without losing its history.
- **Log.** One timeline per vehicle with three kinds of entry: fill-up (litres or kWh, full tank, missed previous fill-up), service (18 types, from oil change to timing belt and inspection) and expense (insurance, tax, parking, tolls, washing, fines, financing, accessories, other). Deleting an entry can be undone.
- **Statistics.** Total spent and spent by type, average and last consumption measured between full tanks (a missed fill-up resets the segment instead of skewing it), distance, cost per km and fuel cost per km, and the last six months as a chart.
- **Reminders.** By date, by odometer or both, optionally repeating every N months or km. Saving a service of the same type reschedules the reminder from that service. Reminders due within 30 days or 1,000 km show on the log. Optional notifications (Settings) arrive a week before a dated reminder and on the day, at 9:00, and open the reminders; they are rescheduled after a reboot or a time change.
- **Your data.** Everything stays on the phone: the Android cloud backup and device transfer are off. Export every vehicle and entry to CSV (UTF-8, safe against spreadsheet formulas) and import it back on another phone; repeated entries are skipped. "Delete all data" wipes vehicles, entries, reminders, settings and reports waiting to be sent, after a confirmation.
- **Drivers like you.** Same model as OBDNex. Opt-in in Settings, off by default, after a consent page that says what is sent and what never is; the consent version is stored and sent with each batch, and a change in what is sent or why asks again. Version 2 names the purposes: community totals, statistics and anonymous datasets, which the server exports only from version 2 reports. "Shared data" shows what is sent, why, the legal basis, the contact, how long it is kept (24 months), the reports waiting and the last batch exactly as sent. Turning sharing off deletes what is waiting. The app sends anonymous reports (monthly consumption between full tanks, service prices, intervals between services of the same type, yearly cost and distance) with the make, model, year and fuel, the country and the currency. It never sends the plate, the vehicle's name, notes, exact dates, the exact odometer (rounded to 10,000 km) or the location. Reports go out at most once a day; once a day, shared or not, the app downloads the community totals (only groups of at least 10 reports), which carry none of the user's data. Each report has a random id kept on the device, so a corrected month replaces the old one. In return, Statistics shows the usual consumption for the same model (or make, or fuel), the usual cost per km for its age and the local fuel price. The server is `community.url` in `product.properties` (`https://api.mycheckcar.com`); while it is empty, the feature is hidden.
- **Supporters.** A page in Settings with the names of the supporters who want to be listed (`Supporters.names`), grouped by tier from the highest, and a link to acpdk.com. The Settings row shows how many there are. Under the Patreon button, a note says it opens the browser and unlocks nothing in the app. The Patreon button opens `support.patreon` (https://www.patreon.com/acpdk). For the Play and App Store v1.0 builds, empty it, as in OBDNex, because a support button can read as a payment outside the stores' billing.
- English and Spanish, light and dark, decimal comma or point by language.

## Layout

| Path | Purpose |
|---|---|
| `app/src/commonMain/kotlin/com/acpdk/mycheckcar/car/` | Pure domain logic: dates, kinds, vehicles and entries, statistics, due reminders, number parsing, CSV |
| `…/garage/` | `GarageStore` (SQLDelight) and the vehicles screens |
| `…/log/`, `…/stats/`, `…/reminders/` | The three main features |
| `…/backup/`, `…/support/` | CSV export in Settings and the supporters page |
| `…/messages/` | Typed messages, `ProductEn` and `ProductEs` |
| `app/src/commonMain/sqldelight/` | Schema: `vehicle`, `entry`, `reminder` |
| `dk/`, `core/` | Boilerplate kit and shell, synced from upstream |
| `net/`, `backend/` | Upstream modules, not linked into the app |
| `androidApp/`, `iosApp/` | Platform entry points |
| `e2e/standalone/` | Maestro flows |

Amounts are stored as integer cents, odometers as whole kilometres and volumes as millilitres (watt-hours for electric), so totals never drift.

## Development

Requirements: JDK 21, the Android SDK (platform 37), and for iOS a Mac with Xcode and XcodeGen.

```sh
./gradlew check                          # detekt, unit and UI tests on the JVM
./gradlew :androidApp:installDebug       # Android device or emulator
./gradlew :app:recordRoborazziJvm        # rewrite the reference screenshots in app/screenshots
./gradlew :app:verifyRoborazziJvm        # compare screens with the references
scripts/ios-config.sh && xcodegen --spec iosApp/project.yml && open iosApp/App.xcodeproj
maestro test e2e/standalone               # end-to-end flows on a debug build
```

| Script | Does |
|---|---|
| `scripts/dk-sync.sh <diseno-base>` | Copies the DK kit and fonts into `dk/` and rewrites `dk/dk.lock` |
| `scripts/dk-check.sh` | Fails if `dk/` differs from `dk/dk.lock` |
| `scripts/ios-config.sh` | Writes the iOS build settings from `product.properties` |
| `scripts/api-check.sh` | Fails if `openapi.json` differs from `openapi.lock` |
| `scripts/size-budget.sh` | Fails if the release APK is over its budget |
| `./gradlew brand` | Regenerates the app icons, launch colors and store images from `product.properties` |
| `./gradlew licences` | Rewrites `Licences.kt` (shown in About) from the POMs of every Android and iOS dependency; CI fails if it is out of date |
| `scripts/maestro-install.sh` | Installs the pinned Maestro CLI after checking its SHA-256 |
| `scripts/gitleaks.sh` | Scans the whole git history for secrets with the pinned gitleaks (CI job `secrets`) |

On Linux the iOS sources compile to klibs (`kotlin.native.enableKlibsCrossCompilation`), so `iosMain` type errors show up everywhere; linking the framework and running iOS tests need macOS.

## Guides

- [Adding a feature](docs/adding-a-feature.md)
- [Design: the DK system](docs/design.md)
- [Releasing](docs/releasing.md) and the [store forms and review checklist](docs/store/)
- [Upgrading from upstream](docs/upgrading.md)

## Privacy and security

- Nothing leaves the device unless the user turns on anonymous sharing: no accounts, no analytics, no crash reporters, no location. Sharing sends only the anonymous reports described above, over HTTPS. The daily download of the community totals sends nothing but the request. The `INTERNET` permission exists for these two alone. Otherwise the only way data goes out is a CSV export the user shares themselves.
- Backups and device transfer are off (`allowBackup="false"`, `data_extraction_rules.xml` excludes everything): the data lives only on the phone, and the CSV export is the copy.
- Release builds use R8 with resource shrinking. The upload key is read from the environment, never from the repository.
- Dependencies are adopted only after 14 days (60 for majors), through Renovate; GitHub Actions are pinned by commit.

## Next

- Show the community service prices and intervals next to each reminder.
- CSV import, custom categories, miles and gallons.
- The website with the privacy policy and terms at `https://mycheckcar.com/en/legal/privacy` and `/terms`, and the server at `https://api.mycheckcar.com`. Contact: mycheckcar@acpdk.com.

## Licence

MIT, see [LICENSE](LICENSE). The DK kit in `dk/` and the dependencies listed in About keep their own licences.
