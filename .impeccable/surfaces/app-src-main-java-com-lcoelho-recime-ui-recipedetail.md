---
version: 1
slug: "app-src-main-java-com-lcoelho-recime-ui-recipedetail"
primary_target: "app/src/main/java/com/lcoelho/recime/ui/recipedetail"
related_targets: ["app/src/main/java/com/lcoelho/recime/ui/recipelist"]
---

# Recipe detail

Scope: one recipe, opened from the list. Mode: Read.
Audience: people cooking at home, often with the phone propped up in the kitchen.
Task: check what the dish needs, then follow the steps.
Constraints: only data in recipes.json. The same visual world as the recipe list (see its brief). Light and dark, 200% font, TalkBack, landscape and tablet, offline images.

## Direction contract

THESIS: The dish's photo, then everything needed to cook it on one calm page: amounts in a column you can scan, steps numbered in the list's marigold.
OWN-WORLD: Inherited from the recipe list: white ground (warm near-black in dark), Lexend throughout, ink on marigold, flat surfaces with hairlines, no shadows.
STORY: The cook taps a recipe, sees the photo and name, scrolls through ingredients and steps, and goes back to the list with search and filters as they left them.
FIRST VIEWPORT: Photo edge to edge under the status bar, 4:3, never over half the window, with a round Back button on a surface-coloured disc and a pinned dark shade behind the status icons. Below: the title (semibold, a step above the section titles), a short marigold rule under it, "4 servings · Vegan · Dairy-free" in muted text, the description. Then Ingredients (quantity column in medium weight, hairlines, "to taste" muted) and Steps (marigold discs with ink numbers, centred on the whole step text). At 600dp or wider, ingredients and steps sit side by side; content stops growing at 1040dp. Once the photo scrolls away, a flat 64dp bar with Back and the name (the name only after the page title has passed under it) covers the status bar.
FORM: No comp round; the human chose each decision in conversation. Single scrolling page over tabs; photo edge to edge with a round Back; fractions only for spoons and counted items (½ tsp, 1⅓), decimals for g/kg/ml/l, null quantity reads "to taste"; the step disc centred on the whole step text; the marigold rule under the title (option b of four offered after the finish review found no marigold in the first viewport).
APPROVED AFTER REVIEW: the human approved every fix from the second compose-reviewer pass and from the finish review: title scale, step spacing that grows with the font, spoken units for TalkBack, the bar title fade, the steady Back position, the content width cap, medium-weight quantities, a larger semibold title on wide windows.
OPEN: Lexend has no ⅓ or ⅔ glyph (checked in the bundled font file), so thirds would fall back to another face. No recipe in the data uses thirds today.
FINISH: unreviewed and undocumented is unfinished; DESIGN.md covers both screens once the app is complete.
