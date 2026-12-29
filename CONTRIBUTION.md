# Contributing to Nutri

Thanks for helping improve Nutri. This repository is an Android nutrition and wellness app prototype; useful contributions should make the current product clearer, more reliable, or easier to extend.

## Before changing code

1. Read the [README](README.md) for the current project scope and setup.
2. Read the [architecture notes](docs/architecture.md) before changing data or UI boundaries.
3. Check open issues and recent changes so work does not duplicate an active effort.
4. For a substantial feature or behavior change, open an issue first and agree on the user problem and intended behavior.

Small fixes to documentation, accessibility, correctness, and clear defects can go directly into a pull request.

## Local setup

- Open the repository root in Android Studio and let Gradle sync.
- Use the JDK and Android SDK versions listed in the README and project configuration.
- Build with `./gradlew :app:assembleDebug` (macOS/Linux) or `.gradlew.bat :app:assembleDebug` (Windows).
- Run unit tests with `./gradlew :app:testDebugUnitTest` or `.gradlew.bat :app:testDebugUnitTest`.

## Make a focused change

- Create a branch from the current default branch. Use a short name that says what it changes, such as `fix/meal-empty-state` or `docs/local-setup`.
- Keep a pull request focused. Separate unrelated refactors from feature work.
- Follow the existing Kotlin, Compose, repository, and visual design patterns. See [design.md](design.md) for design tokens.
- Keep user-facing behavior accessible: provide meaningful labels, maintain readable contrast, and preserve practical touch target sizes.
- Do not add credentials, private user data, generated build output, or unrelated assets.
- If a change affects persisted Room data, include the appropriate migration and explain how existing data is preserved.

## Verify before opening a pull request

Run the checks relevant to the change and include the exact commands and results in the pull request:

- Android build: `./gradlew :app:assembleDebug`
- Unit tests: `./gradlew :app:testDebugUnitTest`
- Connected tests, when available: `./gradlew :app:connectedDebugAndroidTest`
- For UI changes, describe the screen and state you checked; attach a screenshot when it helps reviewers understand the result.

If a check could not run, say why. Do not report a check as passing if it was not run.

## Pull request review

A useful pull request description explains:

- **Problem:** what user or developer problem this solves.
- **Change:** what behavior or structure changed.
- **Verification:** commands run, device/API level if relevant, and results.
- **Trade-offs:** known limitations or follow-up work, if any.

Link the issue when one exists. Keep the diff reviewable, respond to specific feedback, and update the pull request when a requested change is addressed. A maintainer will decide when the change is ready to merge.
