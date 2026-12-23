package com.lcoelho.recime.ui.recipelist

import androidx.lifecycle.SavedStateHandle
import com.lcoelho.recime.data.RecipeRepository
import com.lcoelho.recime.data.remote.RecipeApi
import com.lcoelho.recime.data.remote.dto.RecipeDto
import com.lcoelho.recime.model.SearchQuery
import com.lcoelho.recime.testing.MainDispatcherRule
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class RecipeListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val api = RecordingApi()

    private val savedState = SavedStateHandle()

    private fun viewModel() = RecipeListViewModel(savedState, RecipeRepository(api))

    private val RecipeListViewModel.results get() = uiState.value.results
    private val RecipeListViewModel.query get() = uiState.value.query

    private fun RecipeResults.ids(): List<String> =
        (this as RecipeResults.Content).recipes.map { it.id }

    /** Creates the ViewModel and lets its first search finish. */
    private fun TestScope.loadedViewModel(): RecipeListViewModel =
        viewModel().also { advanceUntilIdle() }

    @Test
    fun `the query survives the process being recreated`() = runTest {
        val before = loadedViewModel()
        before.onQueryChange("soup")
        before.onVegetarianToggle(true)
        before.onServingsChange(2, 4)
        before.onIncludeIngredientAdd("leek")
        before.onExcludeIngredientAdd("cream")
        before.onInstructionsTextChange("oven")
        advanceUntilIdle()

        // A new ViewModel over the same saved state, as after process death.
        val after = viewModel()
        advanceUntilIdle()

        assertEquals(before.query, after.query)
        assertEquals(after.query, api.queries.last())
    }

    @Test
    fun `starts in Loading and loads every recipe with an empty query`() = runTest {
        val viewModel = viewModel()

        assertEquals(RecipeResults.Loading, viewModel.results)

        advanceUntilIdle()

        assertEquals(listOf(SearchQuery()), api.queries)
        assertEquals(listOf("veg", "meat"), viewModel.results.ids())
    }

    @Test
    fun `results become Content`() = runTest {
        val viewModel = loadedViewModel()

        val content = viewModel.results as RecipeResults.Content
        assertEquals(listOf("veg", "meat"), content.recipes.map { it.id })
        assertEquals(false, content.isRefreshing)
    }

    @Test
    fun `no results become Empty`() = runTest {
        api.respond { emptyList() }

        val viewModel = loadedViewModel()

        assertEquals(RecipeResults.Empty, viewModel.results)
    }

    @Test
    fun `a failure becomes Error and retry repeats the same search`() = runTest {
        api.respond { throw IOException("offline") }
        val viewModel = loadedViewModel()

        assertEquals(RecipeResults.Error, viewModel.results)

        api.respond { listOf(VEG, MEAT) }
        viewModel.onRetry()
        advanceUntilIdle()

        assertEquals(listOf(SearchQuery(), SearchQuery()), api.queries)
        assertEquals(listOf("veg", "meat"), viewModel.results.ids())
    }

    @Test
    fun `typing updates the query at once but searches only after 300 ms`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.onQueryChange("chi")
        runCurrent()

        assertEquals("chi", viewModel.query.text)
        assertEquals(1, api.queries.size)

        advanceTimeBy(299)
        runCurrent()
        assertEquals(1, api.queries.size)

        advanceTimeBy(1)
        runCurrent()
        assertEquals("chi", api.queries.last().text)
    }

    @Test
    fun `instructions text is debounced like the free text`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.onInstructionsTextChange("bake")
        runCurrent()

        assertEquals("bake", viewModel.query.instructionsText)
        assertEquals(1, api.queries.size)

        advanceTimeBy(300)
        runCurrent()
        assertEquals("bake", api.queries.last().instructionsText)
    }

    @Test
    fun `fast typing makes one search with the last text`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.onQueryChange("c")
        advanceTimeBy(100)
        viewModel.onQueryChange("ch")
        advanceTimeBy(100)
        viewModel.onQueryChange("chi")
        advanceUntilIdle()

        assertEquals(listOf("", "chi"), api.queries.map { it.text })
    }

    @Test
    fun `a filter change during the debounce searches at once with the current text`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.onQueryChange("chi")
        advanceTimeBy(100)
        viewModel.onVegetarianToggle(true)
        runCurrent()

        assertEquals(SearchQuery(text = "chi", vegetarianOnly = true), api.queries.last())

        advanceUntilIdle()

        assertEquals(2, api.queries.size)
    }

    @Test
    fun `typing and deleting within the debounce does not search again`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.onQueryChange("a")
        advanceTimeBy(100)
        viewModel.onQueryChange("")
        advanceUntilIdle()

        assertEquals(listOf(SearchQuery()), api.queries)
    }

    @Test
    fun `the vegetarian toggle searches without waiting for the debounce`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.onVegetarianToggle(true)
        runCurrent()

        assertTrue(viewModel.query.vegetarianOnly)
        assertTrue(api.queries.last().vegetarianOnly)
    }

    @Test
    fun `a slow search is cancelled when a new one starts`() = runTest {
        api.latency = 1_000.milliseconds
        api.respond { query -> if (query.vegetarianOnly) listOf(VEG) else listOf(MEAT) }
        val viewModel = loadedViewModel()
        val seen = mutableListOf<RecipeResults>()
        backgroundScope.launch { viewModel.uiState.collect { seen += it.results } }

        viewModel.onVegetarianToggle(true)
        advanceTimeBy(500)
        viewModel.onVegetarianToggle(false)
        advanceUntilIdle()

        assertTrue(
            "the cancelled vegetarian result must never be shown",
            seen.none { it is RecipeResults.Content && it.recipes.any { recipe -> recipe.id == "veg" } },
        )
        assertEquals(listOf("meat"), viewModel.results.ids())
    }

    @Test
    fun `ingredients are added to and removed from include and exclude`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.onIncludeIngredientAdd("Garlic")
        viewModel.onExcludeIngredientAdd("Chicken")
        assertEquals(setOf("Garlic"), viewModel.query.includeIngredients)
        assertEquals(setOf("Chicken"), viewModel.query.excludeIngredients)

        viewModel.onIncludeIngredientRemove("Garlic")
        viewModel.onExcludeIngredientRemove("Chicken")
        assertEquals(emptySet<String>(), viewModel.query.includeIngredients)
        assertEquals(emptySet<String>(), viewModel.query.excludeIngredients)
    }

    @Test
    fun `adding an ingredient to one list takes it out of the other`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.onIncludeIngredientAdd("Garlic")
        viewModel.onExcludeIngredientAdd("garlic")

        assertEquals(emptySet<String>(), viewModel.query.includeIngredients)
        assertEquals(setOf("garlic"), viewModel.query.excludeIngredients)

        viewModel.onIncludeIngredientAdd("GARLIC")

        assertEquals(setOf("GARLIC"), viewModel.query.includeIngredients)
        assertEquals(emptySet<String>(), viewModel.query.excludeIngredients)
    }

    @Test
    fun `an ingredient change searches without waiting for the debounce`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.onIncludeIngredientAdd("Garlic")
        runCurrent()

        assertEquals(setOf("Garlic"), api.queries.last().includeIngredients)
    }

    @Test
    fun `a blank or repeated ingredient is ignored and names are trimmed`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.onIncludeIngredientAdd("   ")
        viewModel.onIncludeIngredientAdd(" Basil ")
        viewModel.onIncludeIngredientAdd("basil")
        viewModel.onExcludeIngredientAdd("")

        assertEquals(setOf("Basil"), viewModel.query.includeIngredients)
        assertEquals(emptySet<String>(), viewModel.query.excludeIngredients)
    }

    @Test
    fun `servings update the query and search without waiting for the debounce`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.onServingsChange(min = 2, max = 4)
        runCurrent()

        assertEquals(2, viewModel.query.minServings)
        assertEquals(4, viewModel.query.maxServings)
        assertEquals(2, api.queries.last().minServings)
        assertEquals(4, api.queries.last().maxServings)
    }

    @Test
    fun `clearing filters keeps the search text and searches at once`() = runTest {
        val viewModel = loadedViewModel()
        viewModel.onQueryChange("chi")
        viewModel.onInstructionsTextChange("bake")
        viewModel.onVegetarianToggle(true)
        viewModel.onServingsChange(min = 2, max = 4)
        viewModel.onIncludeIngredientAdd("Garlic")
        viewModel.onExcludeIngredientAdd("Mushroom")
        advanceUntilIdle()

        viewModel.onClearFilters()
        runCurrent()

        assertEquals(SearchQuery(text = "chi"), viewModel.query)
        assertEquals(SearchQuery(text = "chi"), api.queries.last())
    }

    @Test
    fun `a new search keeps the current results on screen while it runs`() = runTest {
        api.respond { query -> if (query.vegetarianOnly) listOf(VEG) else listOf(VEG, MEAT) }
        val viewModel = loadedViewModel()

        viewModel.onVegetarianToggle(true)
        runCurrent()

        val refreshing = viewModel.results as RecipeResults.Content
        assertTrue(refreshing.isRefreshing)
        assertEquals(listOf("veg", "meat"), refreshing.recipes.map { it.id })

        advanceUntilIdle()

        val updated = viewModel.results as RecipeResults.Content
        assertEquals(false, updated.isRefreshing)
        assertEquals(listOf("veg"), updated.recipes.map { it.id })
    }

    @Test
    fun `a search after Empty shows Loading`() = runTest {
        api.respond { emptyList() }
        val viewModel = loadedViewModel()

        viewModel.onVegetarianToggle(true)
        runCurrent()

        assertEquals(RecipeResults.Loading, viewModel.results)
    }

    private class RecordingApi : RecipeApi {
        val queries = mutableListOf<SearchQuery>()
        var latency: Duration = 100.milliseconds
        private var response: (SearchQuery) -> List<RecipeDto> = { listOf(VEG, MEAT) }

        fun respond(block: (SearchQuery) -> List<RecipeDto>) {
            response = block
        }

        override suspend fun searchRecipes(query: SearchQuery): List<RecipeDto> {
            queries += query
            delay(latency)
            return response(query)
        }

        override suspend fun getRecipe(id: String): RecipeDto = error("not used by the list")
    }

    private companion object {
        val VEG = RecipeDto(
            id = "veg",
            title = "Mushroom Risotto",
            description = "Creamy rice.",
            servings = 4,
            dietaryAttributes = listOf("vegetarian"),
        )
        val MEAT = RecipeDto(
            id = "meat",
            title = "Roast Chicken",
            description = "Sunday roast.",
            servings = 6,
        )
    }
}
