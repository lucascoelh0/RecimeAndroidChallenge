package com.lcoelho.recime.ui.recipelist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lcoelho.recime.data.RecipeRepository
import com.lcoelho.recime.model.Recipe
import com.lcoelho.recime.model.SearchQuery
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.update

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class RecipeListViewModel @Inject constructor(
    private val repository: RecipeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecipeListUiState())
    val uiState: StateFlow<RecipeListUiState> = _uiState.asStateFlow()

    /** Bumped by [onRetry] so the same query runs again. */
    private val retries = MutableStateFlow(0)

    init {
        combine(searchQueries(), retries) { query, _ -> query }
            .onEach { _uiState.update { it.copy(results = it.results.loading()) } }
            .mapLatest { query -> repository.searchRecipes(query) }
            .onEach { result -> _uiState.update { it.copy(results = result.toResults()) } }
            .launchIn(viewModelScope)
    }

    fun onQueryChange(text: String) = updateQuery { copy(text = text) }

    fun onInstructionsTextChange(text: String) = updateQuery { copy(instructionsText = text) }

    fun onVegetarianToggle(enabled: Boolean) = updateQuery { copy(vegetarianOnly = enabled) }

    fun onServingsChange(min: Int?, max: Int?) =
        updateQuery { copy(minServings = min, maxServings = max) }

    fun onIncludeIngredientAdd(name: String) = updateQuery { withIngredient(name, include = true) }

    fun onIncludeIngredientRemove(name: String) =
        updateQuery { copy(includeIngredients = includeIngredients.withoutName(name)) }

    fun onExcludeIngredientAdd(name: String) = updateQuery { withIngredient(name, include = false) }

    fun onExcludeIngredientRemove(name: String) =
        updateQuery { copy(excludeIngredients = excludeIngredients.withoutName(name)) }

    fun onRetry() = retries.update { it + 1 }

    private fun updateQuery(change: SearchQuery.() -> SearchQuery) =
        _uiState.update { it.copy(query = it.query.change()) }

    /**
     * The query to search with: text fields wait for typing to pause, every other
     * filter applies at once. The first query is not delayed.
     */
    private fun searchQueries(): Flow<SearchQuery> {
        val queries = _uiState.map { it.query }
        val texts = queries.map { TextInput(it.text, it.instructionsText) }.distinctUntilChanged()
        val debouncedTexts = merge(texts.take(1), texts.drop(1).debounce(SEARCH_DEBOUNCE))
        val filters = queries.map { it.copy(text = "", instructionsText = "") }.distinctUntilChanged()
        return combine(debouncedTexts, filters) { text, filter ->
            filter.copy(text = text.text, instructionsText = text.instructionsText)
        }
    }

    private data class TextInput(val text: String, val instructionsText: String)

    private companion object {
        val SEARCH_DEBOUNCE = 300.milliseconds
    }
}

/** Keeps results on screen while a new search runs; otherwise shows Loading. */
private fun RecipeResults.loading(): RecipeResults =
    if (this is RecipeResults.Content) copy(isRefreshing = true) else RecipeResults.Loading

private fun Result<List<Recipe>>.toResults(): RecipeResults = fold(
    onSuccess = { recipes ->
        if (recipes.isEmpty()) RecipeResults.Empty else RecipeResults.Content(recipes)
    },
    onFailure = { RecipeResults.Error },
)

/**
 * Adds [name] to the include or exclude list and takes it out of the other one.
 * Blank names and names already in the list (ignoring case) are ignored.
 */
private fun SearchQuery.withIngredient(name: String, include: Boolean): SearchQuery {
    val trimmed = name.trim()
    val target = if (include) includeIngredients else excludeIngredients
    if (trimmed.isBlank() || target.containsName(trimmed)) return this
    return if (include) {
        copy(
            includeIngredients = includeIngredients + trimmed,
            excludeIngredients = excludeIngredients.withoutName(trimmed),
        )
    } else {
        copy(
            includeIngredients = includeIngredients.withoutName(trimmed),
            excludeIngredients = excludeIngredients + trimmed,
        )
    }
}

private fun Set<String>.containsName(name: String) = any { it.equals(name, ignoreCase = true) }

private fun Set<String>.withoutName(name: String) =
    filterNot { it.equals(name, ignoreCase = true) }.toSet()
