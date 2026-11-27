# Adding a feature

A feature is a class that implements `dev.acpdk.core.Feature`. The notes example in `app/src/commonMain/kotlin/com/example/app/notes/` is the template.

1. **Routes.** One `@Serializable` type per screen, implementing `Route`. Arguments are typed fields.
2. **Data.** Tables and queries in `app/src/commonMain/sqldelight/com/example/app/data/*.sq`. A store class wraps the generated queries, exposes `Flow`s and `suspend` functions, and receives its `CoroutineContext` so tests can control it.
3. **Models.** One `ViewModel` per screen with a `StateFlow` of an immutable state. Screens call model functions; there are no effect channels.
4. **Screens.** A top-level view uses `ViewFrame(current = YourRoute, primary = PrimaryAction(...))`, which draws the DK bar, the drawer and the primary action (a `Fab` on narrow screens). Every other screen is a DK `Page` with Back.
5. **Messages.** Add the strings to `ProductMessages`, `ProductEn` and `ProductEs`. A missing translation is a compiler error.
6. **Registration.** Return the views from `Feature.views` (they become drawer entries) and the screens from `destinations`. Add the feature to `Product` in `AppGraph`.
7. **Settings.** Implement `Feature.Settings(slot, navigator)` to add groups to the DK order: `Own`, `Security`, `Devices`, `Data`. Appearance and About belong to the shell.
8. **Tests.** Store and model tests on the JVM with an in-memory driver; a UI flow in `AppTest`; reference screenshots in `ScreenshotTest`.

A feature can also return a `Gate` (shown before the app's views while it is closed, like the backend sign-in) and run work at launch in `start()`.

Work that must outlive a screen, such as Undo after the screen closed, runs in `LocalAppScope`. Short confirmations use `LocalToast`.
