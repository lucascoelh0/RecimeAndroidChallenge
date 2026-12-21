# CLAUDE.md

Guidance for AI coding agents working in this repository.

## Project

ReciMe Android coding challenge: a Kotlin + Jetpack Compose app to browse and
search recipes loaded from a local JSON file that stands in for a remote API.

- Single module `:app`, package `com.lcoelho.recime`
- minSdk 28, target/compile SDK 37 (compile 37.1)

## Commands

```bash
./gradlew assembleDebug        # must always pass: it is the challenge's acceptance check
./gradlew testDebugUnitTest    # JVM unit tests
./gradlew lintDebug            # Android lint
```

Run all three before proposing a commit.

## Working agreement

- The human owns design decisions. When a choice is not already recorded in
  this file or in the README, propose options with trade-offs and wait.
  Do not pick a library, pattern or behaviour silently.
- Work in small, reviewable slices: one concern per commit, one feature per
  branch and pull request.
- Logic that can be unit-tested (search and filtering, mapping, ViewModel
  state) gets tests in the same change. For search behaviour, the test cases
  are agreed first, then implemented.
- Add a dependency only when it removes real code or risk, and say why in the
  commit message.
- Do not invent facts in commit messages, comments or docs: state only what
  was verified (build output, test results).
- Keep the scope to what the challenge asks for. No multi-module setup or
  layers that a three-screen app does not need.

## Conventions

- Kotlin official code style.
- Commits follow Conventional Commits (`feat:`, `fix:`, `build:`, `chore:`,
  `docs:`, `test:`, `refactor:`).
- Every screen-level composable has `@Preview`s for each UI state.
- User-facing strings live in `res/values/strings.xml`.

## Architecture

_To be filled in once the design decisions are made (Phase 1)._
