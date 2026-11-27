# Design: the DK system

The design comes from [`diseno-base`](https://github.com/acpdk/diseno-base). Its Compose kit (`dev.acpdk.kit`) and fonts are copied unchanged into `dk/` and pinned in `dk/dk.lock`; CI fails if they differ. A change to the design is made in `diseno-base` and synced with `scripts/dk-sync.sh <diseno-base>`.

Rules that apply here (see `docs/DESIGN.md` and `docs/UI.md` in `diseno-base`):

- Only kit components and tokens: no hex colors, no local variants of a kit component.
- No bottom tab bar: the shell uses the DK `Bar`, a drawer with `NavItem`s and `Page`s with Back.
- Settings is one page in the fixed order: the app's own groups, Appearance, Security, Devices, Your data, About.
- Only the five modals of the kit; reversible actions use a toast with Undo.

## Language, brand and motion

The shell passes `DkStrings.En` or `DkStrings.Es` to `DkTheme` from the app language, so the kit's own labels (Back, Menu, Cancel, accessibility labels, About) follow it. The product's `DkBrand` (with `family = null`, so no "DK" prefix) feeds the bar, empty states and the kit's `AboutPage`; features read it from `LocalBrand`. `DkTheme` reads the system reduced-motion setting.

These came from [acpdk/diseno-base#3](https://github.com/acpdk/diseno-base/pull/3). Until it is merged, `dk/dk.lock` points at that pull request's commit; after the merge, run `scripts/dk-sync.sh` against `main` so the lock names a commit on `main`.

`dk-sync.sh` copies the kit's `commonMain`, `androidMain`, `iosMain` and `desktopMain` (as `jvmMain`) sources.
