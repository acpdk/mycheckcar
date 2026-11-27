# Upgrading from upstream

Apps started from this repository keep it as the `upstream` remote and merge it.

```sh
git fetch upstream
git merge upstream/main
./gradlew check verifyRoborazziJvm
```

## What upstream changes and what it leaves alone

Upstream changes `dk/`, `core/`, `net/`, `backend/`, `build-logic/`, `detekt-rules/`, `scripts/`, the platform entry points and the docs. It never changes, after the first release:

- `app/` (your product code), except the example `notes` feature, which you replace;
- `product.properties`;
- the generated brand files (`androidApp/src/main/res/mipmap-*`, `values*/brand.xml`, `iosApp/Assets.xcassets`, `store/`).

So conflicts are rare and usually in files you changed on purpose, such as `AppGraph` or `iosApp/project.yml`.

## After the merge

1. Read the new entries in `CHANGELOG.md`: breaking changes in `core`, `net` and `backend` come with a migration note.
2. If upstream updated the backend contract, `openapi.json` and `openapi.lock` changed with it. Deploy a backend at the commit in `openapi.lock` or later before releasing.
3. Run `./gradlew brand` if upstream changed the asset generator, and re-record screenshots that changed on purpose (`./gradlew :app:recordRoborazziJvm`).
4. New keys in `product.properties` are listed in the changelog; add them.

The DK kit in `dk/` is never edited by hand: upstream syncs it from `diseno-base` with `scripts/dk-sync.sh`, and `scripts/dk-check.sh` fails if it drifts.
