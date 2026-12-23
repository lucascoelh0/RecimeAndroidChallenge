package com.lcoelho.recime.ui.recipelist

import android.content.res.Configuration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import com.lcoelho.recime.model.DietaryAttribute
import com.lcoelho.recime.model.Recipe
import com.lcoelho.recime.model.SearchQuery
import com.lcoelho.recime.ui.theme.RecimeTheme

private val previewRecipes = listOf(
    previewRecipe("r-001", "Chickpea Fajitas", 4, DietaryAttribute.VEGAN),
    previewRecipe("r-005", "Baingan Bharta", 4, DietaryAttribute.VEGAN),
    previewRecipe("r-003", "Roast Fennel and Aubergine Paella", 4, DietaryAttribute.VEGAN),
    previewRecipe("r-006", "Beetroot Soup (Borscht)", 6, DietaryAttribute.VEGETARIAN),
    previewRecipe("r-007", "Spaghetti alla Carbonara", 2),
    previewRecipe("r-016", "Grilled Mac and Cheese Sandwich", 1, DietaryAttribute.VEGETARIAN),
)

private fun previewRecipe(id: String, title: String, servings: Int, vararg diet: DietaryAttribute) =
    Recipe(
        id = id,
        title = title,
        description = "",
        servings = servings,
        imageUrl = null,
        dietaryAttributes = diet.toSet(),
        ingredients = emptyList(),
        instructions = emptyList(),
    )

private val filteredQuery = SearchQuery(
    vegetarianOnly = true,
    minServings = 2,
    maxServings = 4,
    includeIngredients = setOf("Garlic"),
    excludeIngredients = setOf("Mushroom"),
)

@Composable
private fun Preview(state: RecipeListUiState) {
    RecimeTheme {
        RecipeListContent(
            state = state,
            onQueryChange = {},
            onInstructionsTextChange = {},
            onVegetarianToggle = {},
            onServingsChange = { _, _ -> },
            onIncludeIngredientAdd = {},
            onIncludeIngredientRemove = {},
            onExcludeIngredientAdd = {},
            onExcludeIngredientRemove = {},
            onClearFilters = {},
            onRetry = {},
            onRecipeClick = {},
        )
    }
}

@Preview(name = "Loading", showSystemUi = true)
@Composable
private fun LoadingPreview() = Preview(RecipeListUiState(results = RecipeResults.Loading))

@Preview(name = "Content", showSystemUi = true)
@Composable
private fun ContentPreview() = Preview(RecipeListUiState(results = RecipeResults.Content(previewRecipes)))

@Preview(name = "Content, filtered and refreshing", showSystemUi = true)
@Composable
private fun RefreshingPreview() = Preview(
    RecipeListUiState(
        query = filteredQuery.copy(text = "chick"),
        results = RecipeResults.Content(previewRecipes.take(2), isRefreshing = true),
    ),
)

@Preview(name = "Empty", showSystemUi = true)
@Composable
private fun EmptyPreview() = Preview(
    RecipeListUiState(query = filteredQuery.copy(text = "pizza"), results = RecipeResults.Empty),
)

@Preview(name = "Error", showSystemUi = true)
@Composable
private fun ErrorPreview() = Preview(RecipeListUiState(results = RecipeResults.Error))

@Preview(name = "Dark", showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DarkPreview() = Preview(
    RecipeListUiState(query = filteredQuery, results = RecipeResults.Content(previewRecipes)),
)

@Preview(name = "Font scale 200%", showSystemUi = true, fontScale = 2f)
@Composable
private fun LargeFontPreview() = Preview(
    RecipeListUiState(query = filteredQuery, results = RecipeResults.Content(previewRecipes)),
)

@Preview(name = "Tablet", device = Devices.TABLET, showSystemUi = true)
@Preview(name = "Phone landscape", device = "spec:width=891dp,height=411dp", showSystemUi = true)
@Composable
private fun TabletPreview() = Preview(RecipeListUiState(results = RecipeResults.Content(previewRecipes)))

@Preview(name = "Filters sheet", showBackground = true, heightDp = 900)
@Composable
private fun FiltersSheetPreview() {
    RecimeTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            FiltersSheetContent(
                query = filteredQuery.copy(instructionsText = "oven"),
                resultCount = 3,
                includeDraft = "",
                onIncludeDraftChange = {},
                excludeDraft = "",
                onExcludeDraftChange = {},
                onDone = {},
                onVegetarianToggle = {},
                onServingsChange = { _, _ -> },
                onIncludeIngredientAdd = {},
                onIncludeIngredientRemove = {},
                onExcludeIngredientAdd = {},
                onExcludeIngredientRemove = {},
                onInstructionsTextChange = {},
                onReset = {},
            )
        }
    }
}
