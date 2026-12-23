# ReciMe Android Challenge

An Android app to browse and search recipes. It is written in Kotlin with Jetpack Compose. A JSON file bundled in the app stands in for a remote API.

You can search recipe titles and descriptions as you type. Filters narrow the results by:
- vegetarian;
- number of servings;
- ingredients a recipe must include or leave out;
- text in the steps.

A recipe opens on a detail page with its ingredients and steps.

<p>
  <img src="docs/screenshots/list.jpg" width="200" alt="Recipe list with a search bar and a grid of recipe photos">
  <img src="docs/screenshots/filters.jpg" width="200" alt="Filters sheet with vegetarian on, servings, ingredients and steps">
  <img src="docs/screenshots/detail.jpg" width="200" alt="Borscht detail page with photo, facts and ingredient quantities">
  <img src="docs/screenshots/dark.jpg" width="200" alt="Recipe list in dark theme with the vegetarian filter chip">
</p>

Captured on the Pixel 10 Pro XL emulator.

## Setup

Requirements:
- **JDK:** JDK 25. CI builds with Temurin 25, and so do I.
- **Android SDK:** platform 37.1, the compile SDK.
- **Device:** a device or emulator running Android 9 (API 28) or newer.

```bash
./gradlew assembleDebug        # build the debug APK
./gradlew testDebugUnitTest    # unit and UI tests, on the JVM
./gradlew lintDebug            # Android lint
```

You can also open the project in Android Studio and run the `app` configuration.

The recipe photos are loaded from TheMealDB over the network. Everything else works offline.

## Architecture

```
RecipeApi (interface)  →  RecipeRepository  →  ViewModel  →  Compose screens
FakeRecipeApi (assets JSON)
```

- **`RecipeApi`** is the boundary a real backend would replace. `searchRecipes(SearchQuery)` takes the filters the way a real API takes query parameters.
- **`FakeRecipeApi`** reads `assets/recipes.json` and behaves like a server:
  - it applies the search filters itself;
  - it waits 300 ms per call to simulate the network;
  - it skips a malformed recipe and returns the rest.
- **`RecipeRepository`** maps the API's DTOs to the app's models. It returns `Result`, and it never swallows coroutine cancellation. It does not filter.
- **ViewModels** each expose one `StateFlow` of UI state. User events are plain functions such as `onQueryChange` and `onRetry`.
- **Screens** are split in two:
  - a stateful entry point that gets the ViewModel;
  - a stateless composable that takes state and event lambdas. Previews and UI tests use this one.

Packages are organised by layer, and the UI by screen:

```
com.lcoelho.recime
  data/        remote/ (RecipeApi, FakeRecipeApi, dto/), RecipeRepository
  model/       Recipe, SearchQuery
  di/          Hilt modules
  ui/          recipelist/, recipedetail/, common/, navigation/, theme/
```

## Key design decisions

- **No domain layer.** A two-screen app has no business logic that would not live in the repository or a ViewModel. Use cases would only forward calls.
- **Filtering only in the fake server.** The repository, the ViewModel and the UI never filter. Swapping in a real backend changes one class. The search rules are specified by `FakeRecipeApiTest`.
- **One UI state per screen, with a sealed interface for the part that varies.** The list keeps the query (text and filters) in a data class. Its results are `Loading`, `Content`, `Empty` or `Error`, so the search bar keeps its text when nothing matches. I chose this over MVI: the screens have few events, and plain functions on the ViewModel are enough.
- **Search as you type.**
  - The two text fields wait for a 300 ms pause.
  - Toggles, servings and ingredient changes search at once, with the current text.
  - A newer search cancels the one in flight.
  - While a new search runs, the current results stay on screen with a progress indicator. The full-screen loading state appears only when there is nothing to keep.
- **Search matching.**
  - Every word of the text must appear in the title or description, in any order, and part of a word counts.
  - Matching ignores case and accents: "bechamel" finds "béchamel".
  - Ingredients match on part of their name.
  - An excluded ingredient wins over an included one.
  - "Vegetarian" also keeps vegan recipes.
  - The servings filter is an inclusive range.
- **Libraries.**
  - Hilt for dependency injection.
  - Navigation Compose with type-safe `@Serializable` routes.
  - kotlinx.serialization for the JSON and the routes.
  - Coil for images, with a placeholder and an offline fallback.
  - Robolectric, so that Compose UI tests run on the JVM without an emulator.
- **Quantities.**
  - Spoons and counted items show as fractions (½ tsp, ¼ cabbage).
  - Metric weights and volumes stay decimal (1.5 l).
  - A missing quantity reads "to taste".
  - TalkBack spells out abbreviated units: "2 teaspoons smoked paprika".
- **Own visual identity.**
  - Colours: a marigold accent on warm ink and paper.
  - Font: Lexend, under the SIL Open Font License, in `licenses/`.
  - No ReciMe branding: I do not have its assets.
- **Accessibility.**
  - TalkBack labels on every control and recipe.
  - Layouts checked at 200% font size.
  - Light and dark themes.
  - Layouts that adapt to landscape and tablet widths.
- **Recipe not found.** An unknown recipe id shows "This recipe isn't available" with a way back, not a retry that could never work.

## Assumptions and tradeoffs

- **The JSON file stands in for the API.** It is shaped like a response: `{ "recipes": [ ... ] }`. A response without that list fails; one bad recipe does not.
- **Images come from TheMealDB, matched by dish.** The recipe text is my own.
- **Bad data degrades instead of crashing.** Unknown dietary attributes are dropped.
- **The search runs on the device,** because the "server" is in the app. With a real backend, only `RecipeApi` changes.
- **Backup is turned off.** The app stores nothing on the device.

## Known limitations

- **⅓ and ⅔ have no glyph in Lexend.** They would fall back to the system font. No recipe uses thirds today.
- **Some letters are not folded.** Search folds accents, but not letters that are not "letter plus accent", such as ø, æ and ß: "smorrebrod" does not find "smørrebrød".
- **Photos need a network** the first time they load. Offline, a placeholder shows instead.
- **No test on a real device.** UI tests run on Robolectric. TalkBack was checked through the accessibility tree on an emulator, not with TalkBack itself on a phone.

## How I used AI

I built this with Claude Code as a pair, not as an autopilot. The rules I set for it are in [`CLAUDE.md`](CLAUDE.md).

- **I made the design decisions.** That covers architecture, libraries, search rules and every visual choice. The AI proposed options with tradeoffs and waited for my answer.
- **Small, reviewed slices.** The work went in as small pull requests, each kept to one feature or fix. I reviewed every one before it was merged.
- **Tests first for search.** The matching rules were agreed as test cases, written and seen to fail, and only then implemented. The accent-insensitive search went this way in [PR 11](https://github.com/lucascoelh0/RecimeAndroidChallenge/pull/11).
- **Review passes.**
  - A read-only `compose-reviewer` subagent (in `.claude/agents/`) checked the code PRs for Compose idioms and for drift from `CLAUDE.md`.
  - A design review checked the screens against the product brief in [`PRODUCT.md`](PRODUCT.md).
  - I decided on each finding.
  - Before the repository went public, the same subagent reviewed the whole codebase for serious problems only. It found eight, and each was fixed with a test where one could show it. Examples: the search was lost when Android recreated the process, the vegetarian switch had no TalkBack label, and the fake server filtered on the main thread.
- **Checks before every commit.** `assembleDebug`, `testDebugUnitTest` and `lintDebug`, plus a look at the change on an emulator when it was visual.
- **Catching the AI's mistakes.**
  - A retry test passed even with the fix removed, so it was rewritten until it failed without the fix.
  - A pull request description claimed a component was shared by both screens when it was not, and it was corrected.
  - A claim about which recipes contain "béchamel" was checked against the data and turned out wrong.
