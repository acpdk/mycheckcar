# Changelog

Breaking changes to the public APIs of `core` (and later `net` and `backend`) are listed here with a migration note.

## Unreleased

- Phase 2: `SecretStore`, `:net` and `:backend` (bearer session, sign-in gate, devices). Breaking: `AppInfo` takes `device`; `Product` takes a `DkBrand`; `Feature` gained `gate` and `start()` with defaults; `Load` gained `Failed`.

- Phase 1: `:dk` kit copy, `:core` shell, settings, i18n and preferences, `:app` notes example, Android and iOS entry points.
