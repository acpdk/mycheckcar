# Design: the DK system

The design comes from [`diseno-base`](https://github.com/acpdk/diseno-base). Its Compose kit (`dev.acpdk.kit`) and fonts are copied unchanged into `dk/` and pinned in `dk/dk.lock`; CI fails if they differ. A change to the design is made in `diseno-base` and synced with `scripts/dk-sync.sh <diseno-base>`.

Rules that apply here (see `docs/DESIGN.md` and `docs/UI.md` in `diseno-base`):

- Only kit components and tokens: no hex colors, no local variants of a kit component.
- No bottom tab bar: the shell uses the DK `Bar`, a drawer with `NavItem`s and `Page`s with Back.
- Settings is one page in the fixed order: the app's own groups, Appearance, Security, Devices, Your data, About.
- Only the five modals of the kit; reversible actions use a toast with Undo.

## Known gaps in the kit

These are open in `diseno-base` and will be fixed there, not here:

| Gap | Effect today | Fix in `diseno-base` |
|---|---|---|
| Fixed Spanish labels inside the kit ("Atrás", "Menú", "Cancelar", accessibility labels) | An English UI reads these in Spanish | Kit strings through a composition local with English and Spanish |
| Brand is the `DkApp` enum of DK products | A custom app picks the closest `DkApp` for its seal and color | A `DkBrand(name, letters, light, dark)` accepted by `Bar`, `Wordmark`, `Seal` and `Empty` |
| `AboutPage` prints "DK" and `dev.acpdk.<id>`; `DevicesPage` describes Wi-Fi sync | The shell composes its own About page from `Page`, `Seal` and `Group` | Parameters for the product name, identifier and privacy sentence |
| No reduced-motion signal from the platform | `DkTheme(reduceMotion)` stays off | A platform reader in the kit, used by the shell |
