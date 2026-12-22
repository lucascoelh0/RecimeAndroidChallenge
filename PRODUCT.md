# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

People cooking at home who are deciding what to make today, often starting
from what they already have in the kitchen. They search by name, narrow by
diet and servings, and filter by ingredients they want to use or avoid.

## Product Purpose

Browse and search a set of recipes, then open one to cook from it. Success is
getting from "what can I make?" to a recipe that fits in a few seconds.

This is a coding challenge for ReciMe: two screens (recipe list with search,
recipe detail), data from a local JSON file that stands in for a remote API.

## Capabilities and Constraints

- Search runs as the user types. Filters: vegetarian (vegan counts),
  servings range, ingredients to include (all must match) and exclude
  (exclude wins), and text inside the instructions.
- Results states: loading, results (kept on screen while a new search runs),
  no results, error with retry.
- 16 recipes in `app/src/main/assets/recipes.json`. Recipe text is our own;
  photos are TheMealDB image URLs and need a placeholder and an offline
  fallback.
- Kotlin, Jetpack Compose, Material 3, minSdk 28. Architecture is recorded in
  `CLAUDE.md`.

## Brand Commitments

- Own identity. No ReciMe logo, colours or fonts: we do not have their assets
  and must not imitate them.
- It must not look AI-generated: no default "AI" fonts, soft drop-shadow cards,
  gradient blobs or other styles that read as generated at a glance.

## Evidence on Hand

- Recipe data and image URLs in `recipes.json`. No ratings, reviews, cook
  times or nutrition data exist; do not invent them in the UI.

## Product Principles

- The search bar and the user's ingredients are the centre of the list screen.
- Filters are quick to set and always visible as set; nothing hides what is
  narrowing the results.
- Show only what the data holds.

## Accessibility & Inclusion

- TalkBack: every control and recipe has a meaningful label.
- Layout survives 200% font scale.
- Light and dark theme, following the system.
- Landscape and tablet widths adapt, not just stretch.
- Works offline: images fall back gracefully.
