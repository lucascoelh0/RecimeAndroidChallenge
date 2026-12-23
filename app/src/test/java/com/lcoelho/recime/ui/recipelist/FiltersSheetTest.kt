package com.lcoelho.recime.ui.recipelist

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import com.lcoelho.recime.model.SearchQuery
import com.lcoelho.recime.ui.theme.RecimeTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The filters sheet, opened from the list screen, on the JVM through Robolectric. */
@RunWith(RobolectricTestRunner::class)
class FiltersSheetTest {

    @get:Rule
    val rule = createComposeRule()

    private fun thumbValues(): List<Float> =
        rule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
            .fetchSemanticsNodes()
            .map { it.config[SemanticsProperties.ProgressBarRangeInfo].current }

    @Test
    fun `the servings thumbs follow the query when it changes`() {
        var query by mutableStateOf(SearchQuery(minServings = 2, maxServings = 4))
        rule.setContent {
            RecimeTheme {
                // Through the whole list screen, so the test does not depend on the
                // sheet content's own parameters.
                RecipeListContent(
                    state = RecipeListUiState(query = query, results = RecipeResults.Empty),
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
        rule.onNodeWithContentDescription("Filters", substring = true).performClick()
        assertEquals(listOf(2f, 4f), thumbValues())

        // A reset, or a removed servings chip, clears the range.
        query = SearchQuery()
        rule.waitForIdle()

        assertEquals(listOf(1f, 8f), thumbValues())
    }
}
