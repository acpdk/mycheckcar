# MyCheckCar

Free vehicle expense tracker for Android and iOS: fill-ups, services and every other cost of your cars, with consumption, cost per kilometre and maintenance reminders. No ads, no accounts, no subscriptions and no paid tier. It is funded by its supporters on Patreon, like OBDNex.

Built on [`app-boilerplate`](https://github.com/acpdk/app-boilerplate) (Kotlin Multiplatform, Compose Multiplatform and the DK design system) in its standalone form, with no accounts and no third-party SDKs. The only network use is the opt-in anonymous sharing with [`mycheckcar-server`](https://github.com/acpdk/mycheckcar-server).

## What it does

- **Garage.** Several vehicles with make, model, year, plate, fuel (petrol, diesel, hybrid, plug-in hybrid, electric, LPG, CNG) and currency. Archive a sold car without losing its history.
- **Log.** One timeline per vehicle with three kinds of entry: fill-up (litres or kWh, full tank, missed previous fill-up), service (18 types, from oil change to timing belt and inspection) and expense (insurance, tax, parking, tolls, washing, fines, financing, accessories, other). Deleting an entry can be undone.
- **Statistics.** Total spent and spent by type, average and last consumption measured between full tanks (a missed fill-up resets the segment instead of skewing it), distance, cost per km and fuel cost per km, and the last six months as a chart.
- **Reminders.** By date, by odometer or both, optionally repeating every N months or km. Saving a service of the same type reschedules the reminder from that service. Reminders due within 30 days or 1,000 km show on the log. Optional notifications (Settings) arrive a week before a dated reminder and on the day, at 9:00, and open the reminders; they are rescheduled after a reboot or a time change.
- **Your data.** Export every vehicle and entry to CSV (UTF-8, safe against spreadsheet formulas). The database and preferences are included in the system backup and device transfer, encrypted end to end where the platform supports it.
- **Drivers like you.** Opt-in in Settings, after a consent sheet. The app sends anonymous reports (monthly consumption between full tanks, service prices, intervals between services of the same type, yearly cost and distance) with the make, model, year and fuel, the country and the currency. It never sends the plate, the vehicle's name, notes or exact dates. Each report has a random id kept on the device, so a corrected month replaces the old one. In return, Statistics shows the usual consumption for the same model (or make, or fuel), the usual cost per km for its age and the local fuel price. The server URL is `community.url` in `product.properties`: while it is empty, the feature is hidden.
- **Supporters.** A page in Settings with the Patreon link and the names of the supporters who want to be listed.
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

On Linux the iOS sources compile to klibs (`kotlin.native.enableKlibsCrossCompilation`), so `iosMain` type errors show up everywhere; linking the framework and running iOS tests need macOS.

## Guides

- [Adding a feature](docs/adding-a-feature.md)
- [Design: the DK system](docs/design.md)
- [Releasing](docs/releasing.md) and the [store forms and review checklist](docs/store/)
- [Upgrading from upstream](docs/upgrading.md)

## Privacy and security

- Nothing leaves the device unless the user turns on anonymous sharing: no accounts, no analytics, no crash reporters. Sharing sends only the anonymous reports described above, over HTTPS, without identifiers; the `INTERNET` permission exists for it alone. Otherwise the only way data goes out is a CSV export the user shares themselves.
- Backups and device transfer are on for the database and preferences only (`data_extraction_rules.xml`, `backup_rules.xml`); cloud backup requires end-to-end encryption on Android.
- Release builds use R8 with resource shrinking. The upload key is read from the environment, never from the repository.
- Dependencies are adopted only after 14 days (60 for majors), through Renovate; GitHub Actions are pinned by commit.

## Next

- Show the community service prices and intervals next to each reminder.
- CSV import, custom categories, miles and gallons.
- Final legal URLs in `product.properties` and the Patreon URL in `support/Supporters.kt`.

## Licence

MIT, see [LICENSE](LICENSE). The DK kit in `dk/` and the dependencies listed in About keep their own licences.
