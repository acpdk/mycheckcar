# Contributing

MyCheckCar is a personal project built with LLMs: most of the code is written by models and reviewed by me. The most useful contributions are:

- **Bug reports**, above all wrong figures, lost data and crashes (report security issues privately, see [SECURITY.md](SECURITY.md)).
- **Review and criticism** of the existing code and design.
- **Small, focused pull requests.** Larger changes are best discussed in an issue first, since they must fit [the plan](PLAN.md).

Questions and ideas go to [Discussions](https://github.com/acpdk/mycheckcar/discussions).

## Before opening a pull request

```sh
./gradlew check verifyRoborazziJvm   # lint, unit and UI tests, screenshot comparison
./gradlew :androidApp:assembleRelease && scripts/size-budget.sh
```

Follow these rules:

- One goal per pull request, kept small, with its own documentation updated.
- Code a person can follow: clear names, short functions, a simple structure and no needless tricks.
- Tests for every change. A change to how data is saved or imported brings a test with data from the previous version.
- Everything stays on the phone: no network code, no accounts, no analytics, no SDKs that phone home. CI fails if the app asks for `INTERNET`.
- No new fixed limit, shortcut or temporary code without an entry in [DEBT.md](DEBT.md) that gives the reason and when it goes away.
- A new dependency needs a reason in the description: a well-known, maintained library is preferred to writing the same work by hand.
- No private details of any machine or person: local paths, host or device names, IP addresses, user names, email addresses, plates, tokens or keys.

Pull requests are squash-merged, so the title becomes the commit message; use [Conventional Commits](https://www.conventionalcommits.org) (`fix: …`, `feat: …`). Say in the description if you used an LLM; it is expected here, not a problem.

## How contributions are triaged

The project is run by one person, so contributions are filtered before anyone reads them in full.

- Within about 15 minutes, a pull request from outside the project is closed automatically, with a comment that says why, when its "What and why" section is missing or shorter than 40 characters, when it changes more than 500 lines (generated files aside) or 50 files, or when it changes `.github/`. Split it, or open an issue first. Drafts are checked once they are marked ready.
- Workflows of a pull request from outside the project run only after I approve them.
- Pull requests and issues are then reviewed every few days. Those that add nothing, such as cosmetic churn, untested changes or reports without a way to reproduce them, are closed with a short note.
- A pull request whose checks still fail a week after it was opened is closed.

By contributing you agree that your work is released under the [MIT licence](LICENSE).
