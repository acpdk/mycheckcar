# Upgrading from upstream

MyCheckCar started from [`app-boilerplate`](https://github.com/acpdk/app-boilerplate) and keeps it as the `upstream` remote. It is an app without accounts or a server, so it does not keep upstream's `net/` and `backend/` modules: if a merge brings them back, delete them again.

```sh
git fetch upstream
git merge upstream/main
./gradlew check verifyRoborazziJvm
```

## What upstream changes and what it leaves alone

Upstream changes `dk/`, `core/`, `build-logic/`, `detekt-rules/`, `scripts/`, the platform entry points and the docs. It never changes, after the first release:

- `app/` (your product code), except the example `notes` feature, which you replace;
- `product.properties`;
- the generated brand files (`androidApp/src/main/res/mipmap-*`, `values*/brand.xml`, `iosApp/Assets.xcassets`, `store/`).

So conflicts are rare and usually in files you changed on purpose, such as `AppGraph` or `iosApp/project.yml`.

## After the merge

1. Read upstream's new `CHANGELOG.md` entries: breaking changes in `core` come with a migration note.
2. Run `./gradlew brand` if upstream changed the asset generator, and re-record screenshots that changed on purpose (`./gradlew :app:recordRoborazziJvm`).
3. New keys in `product.properties` are listed in the changelog; add them.

The DK kit in `dk/` is never edited by hand: upstream syncs it from `diseno-base` with `scripts/dk-sync.sh`, and `scripts/dk-check.sh` fails if it drifts.
