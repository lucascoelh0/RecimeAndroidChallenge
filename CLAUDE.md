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
  layers that a two-screen app (recipe list with search, recipe detail)
  does not need.

## Conventions

- Kotlin official code style.
- Commits follow Conventional Commits (`feat:`, `fix:`, `build:`, `chore:`,
  `docs:`, `test:`, `refactor:`).
- Every screen-level composable has `@Preview`s for each UI state.
- User-facing strings live in `res/values/strings.xml`.

## Architecture

These decisions are settled. Follow them, and propose a change instead of
deviating.

### Layers

```
RecipeApi (interface)  →  RecipeRepository  →  ViewModel  →  Composable screens
FakeRecipeApi (assets JSON)
```

- **Data + UI, no domain layer.** No use cases: they would only forward to
  the repository. Add one only if real business logic appears that does not
  belong in the repository or the ViewModel.
- **RecipeApi** is the boundary that a real backend would replace. It is an
  interface because `FakeRecipeApi` stands in for a real HTTP implementation.
- **FakeRecipeApi** reads the bundled JSON from `assets/` and behaves like a
  server: it applies search filters itself and returns DTOs.
- **RecipeRepository** maps DTOs to the app's models and turns failures
  into results the ViewModel can show. It does not filter.

### Search endpoint

- `RecipeApi.searchRecipes(query: SearchQuery)` takes the filters the way a
  real API takes query parameters: free text, vegetarian, servings,
  include/exclude ingredients, instruction text.
- Filtering happens only inside `FakeRecipeApi`, never in the repository,
  ViewModel or UI.
- Search runs as the user types: text and filters are combined in the
  ViewModel, the text is debounced (~300 ms) and `mapLatest` cancels the
  previous request.
- The exact matching rules (case, all vs any ingredient, servings exact vs
  minimum) are defined by the `FakeRecipeApi` unit tests. Agree on a rule
  change with the human and update its test before changing the code.

### Presentation: MVVM with a single UI state

- Each screen's ViewModel exposes one `StateFlow<XxxUiState>`.
- Model the UI state from what the screen shows: a data class for what
  persists across states, a sealed interface for the part that varies. The
  recipe list keeps `query` and `filters` in a data class and holds the
  results as a sealed `Loading` / `Content` / `Empty` / `Error`, so the search
  bar keeps its text when there are no results. A screen with nothing that
  persists, such as recipe detail, can use a sealed interface directly.
- User events are plain ViewModel functions (`onQueryChange`,
  `onVegetarianToggle`), not an intent/reducer layer.
- Screens are split into a stateful entry point that gets the ViewModel and
  a stateless composable that takes state and event lambdas; previews use
  the stateless one.

### Libraries

- **Dependency injection:** Hilt.
- **Navigation:** Navigation Compose with type-safe `@Serializable` routes.
- **JSON:** kotlinx.serialization (also used by the navigation routes).

### Packages

Package by layer, UI by screen:

```
com.lcoelho.recime
  data/
    remote/          RecipeApi, FakeRecipeApi, dto/
    RecipeRepository.kt
  model/             Recipe, SearchQuery
  di/                Hilt modules
  ui/
    recipelist/
    recipedetail/
    navigation/
    theme/
```

### Recipe model

- The JSON response is an envelope, `{ "recipes": [ ... ] }`, as a real API
  would return.
- A recipe has `id`, `title`, `description`, `servings`, `imageUrl`
  (optional), `dietaryAttributes`, `ingredients` and `instructions`.
- An ingredient is structured: `name`, `quantity: Double?`, `unit: String?`.
  Include/exclude filters match on `name`. Null quantity covers "to taste".
  The UI formats quantities (0.5 → ½).
- `instructions` is a list of steps.
- DTOs (`data/remote/dto`) mirror the JSON and tolerate bad data;
  `dietaryAttributes` arrives as strings. The repository maps them to the
  `DietaryAttribute` enum and drops unknown values instead of failing.
- Domain models (`model/`) have no nullable fields beyond the optional ones
  above.
- A `VEGAN` recipe also matches the vegetarian filter.
- `imageUrl` points to TheMealDB images (matched by dish; recipe text is our
  own). Images load with Coil, with a placeholder and a fallback for errors and
  offline use.
