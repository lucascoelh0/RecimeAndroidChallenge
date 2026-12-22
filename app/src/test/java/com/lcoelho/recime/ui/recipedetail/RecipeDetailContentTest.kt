package com.lcoelho.recime.ui.recipedetail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.lcoelho.recime.model.Ingredient
import com.lcoelho.recime.model.Recipe
import com.lcoelho.recime.ui.theme.RecimeTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The stateless detail screen, on the JVM through Robolectric. */
@RunWith(RobolectricTestRunner::class)
class RecipeDetailContentTest {

    @get:Rule
    val rule = createComposeRule()

    private var backs = 0
    private var retries = 0

    private fun show(state: RecipeDetailUiState) = rule.setContent {
        RecimeTheme {
            RecipeDetailContent(state = state, onBack = { backs++ }, onRetry = { retries++ })
        }
    }

    @Test
    fun `ingredients are read with spoken units and to taste`() {
        show(RecipeDetailUiState.Content(RECIPE))

        rule.onNodeWithContentDescription("2 teaspoons smoked paprika").performScrollTo().assertIsDisplayed()
        rule.onNodeWithContentDescription("½ cabbage").performScrollTo().assertIsDisplayed()
        rule.onNodeWithContentDescription("dill, to taste").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `steps are read with their number`() {
        show(RecipeDetailUiState.Content(RECIPE))

        rule.onNodeWithContentDescription("Step 2: Simmer for 40 minutes.").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `back from the recipe calls onBack`() {
        show(RecipeDetailUiState.Content(RECIPE))

        rule.onNodeWithContentDescription("Back").performClick()

        assertEquals(1, backs)
    }

    @Test
    fun `the error offers a retry`() {
        show(RecipeDetailUiState.Error)

        rule.onNodeWithText("This recipe didn’t load").assertIsDisplayed()
        rule.onNodeWithText("Try again").performClick()

        assertEquals(1, retries)
    }

    @Test
    fun `not found offers a way back and no retry`() {
        show(RecipeDetailUiState.NotFound)

        rule.onNodeWithText("This recipe isn’t available").assertIsDisplayed()
        rule.onNodeWithText("Try again").assertDoesNotExist()
        rule.onNodeWithText("Back to recipes").performClick()

        assertEquals(1, backs)
        assertEquals(0, retries)
    }

    @Test
    fun `loading still has a way back`() {
        show(RecipeDetailUiState.Loading)

        rule.onNodeWithContentDescription("Loading recipe").assertIsDisplayed()
        rule.onNodeWithContentDescription("Back").performClick()

        assertEquals(1, backs)
    }

    private companion object {
        val RECIPE = Recipe(
            id = "borscht",
            title = "Borscht",
            description = "Beetroot soup.",
            servings = 4,
            imageUrl = null,
            dietaryAttributes = emptySet(),
            ingredients = listOf(
                Ingredient("smoked paprika", 2.0, "tsp"),
                Ingredient("cabbage", 0.5, null),
                Ingredient("dill", null, null),
            ),
            instructions = listOf("Grate the beetroot.", "Simmer for 40 minutes."),
        )
    }
}
