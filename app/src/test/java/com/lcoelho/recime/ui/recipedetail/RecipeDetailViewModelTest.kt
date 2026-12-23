package com.lcoelho.recime.ui.recipedetail

import androidx.lifecycle.SavedStateHandle
import androidx.navigation.testing.invoke
import com.lcoelho.recime.data.RecipeRepository
import com.lcoelho.recime.data.remote.RecipeApi
import com.lcoelho.recime.data.remote.RecipeNotFoundException
import com.lcoelho.recime.data.remote.dto.RecipeDto
import com.lcoelho.recime.model.SearchQuery
import com.lcoelho.recime.testing.MainDispatcherRule
import com.lcoelho.recime.ui.navigation.RecipeDetailRoute
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.time.Duration.Companion.milliseconds

/** Robolectric: the typed route is stored in the SavedStateHandle as Android saved state. */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class RecipeDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val api = FakeApi()

    private fun viewModel(id: String = RISOTTO.id) = RecipeDetailViewModel(
        savedStateHandle = SavedStateHandle(route = RecipeDetailRoute(id)),
        repository = RecipeRepository(api),
    )

    @Test
    fun `starts loading the recipe named by the route`() = runTest {
        val viewModel = viewModel()
        runCurrent()

        assertEquals(RecipeDetailUiState.Loading, viewModel.uiState.value)
        assertEquals(listOf(RISOTTO.id), api.requests)
    }

    @Test
    fun `shows the recipe once it loads`() = runTest {
        val viewModel = viewModel()
        advanceUntilIdle()

        val content = viewModel.uiState.value as RecipeDetailUiState.Content
        assertEquals("Mushroom Risotto", content.recipe.title)
    }

    @Test
    fun `a failure shows the error`() = runTest {
        api.failing = true
        val viewModel = viewModel()
        advanceUntilIdle()

        assertEquals(RecipeDetailUiState.Error, viewModel.uiState.value)
    }

    @Test
    fun `an unknown id shows not found, not the retryable error`() = runTest {
        val viewModel = viewModel(id = "missing")
        advanceUntilIdle()

        assertEquals(RecipeDetailUiState.NotFound, viewModel.uiState.value)
    }

    @Test
    fun `retry loads again and shows the recipe`() = runTest {
        api.failing = true
        val viewModel = viewModel()
        advanceUntilIdle()

        api.failing = false
        viewModel.onRetry()
        runCurrent()
        assertEquals(RecipeDetailUiState.Loading, viewModel.uiState.value)

        advanceUntilIdle()
        assertEquals(RISOTTO.id, (viewModel.uiState.value as RecipeDetailUiState.Content).recipe.id)
        assertEquals(listOf(RISOTTO.id, RISOTTO.id), api.requests)
    }

    @Test
    fun `retry during a load drops the first answer`() = runTest {
        api.failing = true
        val viewModel = viewModel()
        runCurrent()

        // The first request would fail at 100 ms; the retry answers at 200 ms.
        api.failing = false
        api.latency = 200.milliseconds
        viewModel.onRetry()
        advanceTimeBy(150.milliseconds)
        runCurrent()
        assertEquals(RecipeDetailUiState.Loading, viewModel.uiState.value)

        advanceUntilIdle()

        assertEquals(RISOTTO.id, (viewModel.uiState.value as RecipeDetailUiState.Content).recipe.id)
        assertEquals(listOf(RISOTTO.id, RISOTTO.id), api.requests)
    }

    private class FakeApi : RecipeApi {
        val requests = mutableListOf<String>()
        var failing = false
        var latency = 100.milliseconds

        override suspend fun getRecipe(id: String): RecipeDto {
            requests += id
            val fails = failing
            delay(latency)
            if (fails) throw IOException("offline")
            return listOf(RISOTTO).firstOrNull { it.id == id } ?: throw RecipeNotFoundException(id)
        }

        override suspend fun searchRecipes(query: SearchQuery): List<RecipeDto> =
            error("not used by the detail screen")
    }

    private companion object {
        val RISOTTO = RecipeDto(
            id = "risotto",
            title = "Mushroom Risotto",
            description = "Creamy rice.",
            servings = 4,
            dietaryAttributes = listOf("vegetarian"),
        )
    }
}
