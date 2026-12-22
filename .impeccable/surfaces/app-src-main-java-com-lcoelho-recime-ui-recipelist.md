---
version: 1
slug: "app-src-main-java-com-lcoelho-recime-ui-recipelist"
primary_target: "app/src/main/java/com/lcoelho/recime/ui/recipelist"
related_targets: []
---

# Recipe list

Scope: the recipe list screen (search, filters, results). Mode: Operate.
Audience: people cooking at home deciding what to make, often from what they have.
Task: type a dish, narrow by diet, servings, ingredients to use or avoid, text in the steps; open a recipe.
Constraints: only data in recipes.json (no cook time, difficulty, categories, favourites, cooking mode). Material 3 controls. Light and dark, 200% font, landscape and tablet, offline images.

## Direction contract

THESIS: A warm marigold field holds the search and every active filter, so what narrows the results is always in sight; the recipes below are photographs first. Refuses the grey search bar over full-width rounded cards.
OWN-WORLD: Marigold field (#F5B700 light) with dark warm ink text on it, never white on yellow; white ground; near-black ink for primary actions; Lexend throughout; photos with 16dp corners; no card shadows; pill search and filter chips; dark theme keeps the marigold as accent on a warm near-black ground.
STORY: The cook sees every recipe, types or opens Filters, sees each filter appear as a chip under the search, removes one with a tap, and opens a recipe from the grid.
FIRST VIEWPORT: Top: marigold header with rounded bottom corners holding the title, a Filters button with a count badge, the pill search field and a scrolling row of active filter chips. Below: result count, then a two-column photo grid (adaptive columns on wider screens), title and "4 servings · Vegan" under each photo. Filters open in a bottom sheet: vegetarian switch, servings range slider, include and leave-out ingredient fields with chips, text in steps, and a dark "Show N recipes" button.
FORM: Pinned by the human from reference shots of a yellow recipe app ("Chop&Roll" style); seed: none (pinned) — "eu achei esses aqui na internet, gostei do estilo... nao to falando pra copiar 100%".
FINISH: unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance
