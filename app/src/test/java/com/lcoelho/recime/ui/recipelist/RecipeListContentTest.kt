package com.lcoelho.recime.ui.recipelist

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.lcoelho.recime.model.Recipe
import com.lcoelho.recime.model.SearchQuery
import com.lcoelho.recime.ui.theme.RecimeTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The stateless list screen, on the JVM through Robolectric. */
@RunWith(RobolectricTestRunner::class)
class RecipeListContentTest {

    @get:Rule
    val rule = createComposeRule()

    private val events = mutableListOf<String>()

    private fun show(state: RecipeListUiState) = rule.setContent {
        RecimeTheme {
            RecipeListContent(
                state = state,
                onQueryChange = { events += "query:$it" },
                onInstructionsTextChange = { events += "steps:$it" },
                onVegetarianToggle = { events += "vegetarian:$it" },
                onServingsChange = { min, max -> events += "servings:$min-$max" },
                onIncludeIngredientAdd = { events += "include+:$it" },
                onIncludeIngredientRemove = { events += "include-:$it" },
                onExcludeIngredientAdd = { events += "exclude+:$it" },
                onExcludeIngredientRemove = { events += "exclude-:$it" },
                onClearFilters = { events += "clear" },
                onRetry = { events += "retry" },
                onRecipeClick = { events += "open:$it" },
            )
        }
    }

    @Test
    fun `typing in the search bar sends the text`() {
        show(RecipeListUiState(results = RecipeResults.Content(listOf(RISOTTO))))

        rule.onNode(hasSetTextAction()).performTextInput("risotto")

        assertEquals(listOf("query:risotto"), events)
    }

    @Test
    fun `tapping a recipe opens it by id`() {
        show(RecipeListUiState(results = RecipeResults.Content(listOf(RISOTTO))))

        rule.onNodeWithText("Mushroom Risotto").performClick()

        assertEquals(listOf("open:risotto"), events)
    }

    @Test
    fun `an active filter shows as a chip that removes it`() {
        val query = SearchQuery(excludeIngredients = setOf("mushroom"))
        show(RecipeListUiState(query = query, results = RecipeResults.Content(listOf(RISOTTO))))

        rule.onNodeWithContentDescription("Leave out mushroom").performClick()

        assertEquals(listOf("exclude-:mushroom"), events)
    }

    @Test
    fun `no results with filters offers to clear them`() {
        val query = SearchQuery(vegetarianOnly = true)
        show(RecipeListUiState(query = query, results = RecipeResults.Empty))

        rule.onNodeWithText("No recipes match").assertIsDisplayed()
        rule.onNodeWithText("Clear filters").performClick()

        assertEquals(listOf("clear"), events)
    }

    @Test
    fun `no results without filters offers no action`() {
        show(RecipeListUiState(query = SearchQuery(text = "xyz"), results = RecipeResults.Empty))

        rule.onNodeWithText("No recipes match").assertIsDisplayed()
        rule.onNodeWithText("Clear filters").assertDoesNotExist()
    }

    @Test
    fun `the vegetarian switch is named and the whole row toggles it`() {
        show(RecipeListUiState(results = RecipeResults.Content(listOf(RISOTTO))))

        rule.onNodeWithContentDescription("Filters").performClick()
        rule.onNode(hasText("Vegetarian only") and isToggleable()).performClick()

        assertEquals(listOf("vegetarian:true"), events)
    }

    @Test
    fun `an ingredient typed but not added is added when the sheet closes`() {
        show(RecipeListUiState(results = RecipeResults.Content(listOf(RISOTTO))))

        rule.onNodeWithContentDescription("Filters").performClick()
        rule.onAllNodes(hasText("Add an ingredient"))[0].performTextInput("leek")
        rule.onAllNodes(hasText("Add an ingredient"))[0].performTextInput("cream")
        rule.onNodeWithText("Show 1 recipe").performClick()

        assertEquals(listOf("include+:leek", "exclude+:cream"), events)
    }

    @Test
    fun `the error offers a retry`() {
        show(RecipeListUiState(results = RecipeResults.Error))

        rule.onNodeWithText("Recipes didn’t load").assertIsDisplayed()
        rule.onNodeWithText("Try again").performClick()

        assertEquals(listOf("retry"), events)
    }

    private companion object {
        val RISOTTO = Recipe(
            id = "risotto",
            title = "Mushroom Risotto",
            description = "Creamy rice with mushrooms.",
            servings = 4,
            imageUrl = null,
            dietaryAttributes = emptySet(),
            ingredients = emptyList(),
            instructions = emptyList(),
        )
    }
}
