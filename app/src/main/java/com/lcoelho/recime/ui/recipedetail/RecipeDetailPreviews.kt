package com.lcoelho.recime.ui.recipedetail

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import com.lcoelho.recime.model.DietaryAttribute
import com.lcoelho.recime.model.Ingredient
import com.lcoelho.recime.model.Recipe
import com.lcoelho.recime.ui.theme.RecimeTheme

private val previewRecipe = Recipe(
    id = "r-006",
    title = "Beetroot Soup (Borscht)",
    description = "A deep red Eastern European soup of beetroot, cabbage and dill.",
    servings = 6,
    imageUrl = null,
    dietaryAttributes = setOf(DietaryAttribute.VEGETARIAN, DietaryAttribute.GLUTEN_FREE),
    ingredients = listOf(
        Ingredient("beetroot", 500.0, "g"),
        Ingredient("cabbage", 0.25, null),
        Ingredient("vegetable stock", 1.5, "l"),
        Ingredient("tomato paste", 2.0, "tbsp"),
        Ingredient("dill", null, null),
    ),
    instructions = listOf(
        "Peel and grate the beetroot.",
        "Shred the cabbage finely.",
        "Simmer everything in the stock for 40 minutes.",
        "Season and serve topped with dill.",
    ),
)

@Composable
private fun Preview(state: RecipeDetailUiState) {
    RecimeTheme {
        RecipeDetailContent(state = state, onBack = {}, onRetry = {})
    }
}

@Preview(name = "Loading", showSystemUi = true)
@Composable
private fun LoadingPreview() = Preview(RecipeDetailUiState.Loading)

@Preview(name = "Content", showSystemUi = true)
@Composable
private fun ContentPreview() = Preview(RecipeDetailUiState.Content(previewRecipe))

@Preview(name = "Error", showSystemUi = true)
@Composable
private fun ErrorPreview() = Preview(RecipeDetailUiState.Error)

@Preview(name = "Not found", showSystemUi = true)
@Composable
private fun NotFoundPreview() = Preview(RecipeDetailUiState.NotFound)

@Preview(name = "Dark", showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DarkPreview() = Preview(RecipeDetailUiState.Content(previewRecipe))

@Preview(name = "Font scale 200%", showSystemUi = true, fontScale = 2f)
@Composable
private fun LargeFontPreview() = Preview(RecipeDetailUiState.Content(previewRecipe))

@Preview(name = "Tablet", device = Devices.TABLET, showSystemUi = true)
@Preview(name = "Phone landscape", device = "spec:width=891dp,height=411dp", showSystemUi = true)
@Composable
private fun WidePreview() = Preview(RecipeDetailUiState.Content(previewRecipe))
