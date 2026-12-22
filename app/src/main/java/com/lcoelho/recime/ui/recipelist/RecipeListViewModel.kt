package com.lcoelho.recime.ui.recipelist

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lcoelho.recime.data.RecipeRepository
import com.lcoelho.recime.model.Recipe
import com.lcoelho.recime.model.SearchQuery
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.time.Duration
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
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.serialization.json.Json

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class RecipeListViewModel @Inject constructor(
    private val savedState: SavedStateHandle,
    private val repository: RecipeRepository,
) : ViewModel() {

    /** The query is saved as JSON, so the search and filters survive process death. */
    private val _uiState = MutableStateFlow(
        RecipeListUiState(
            query = savedState.get<String>(QUERY_KEY)
                ?.let { Json.decodeFromString<SearchQuery>(it) }
                ?: SearchQuery(),
        ),
    )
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

    /** Resets every filter; the search text stays. */
    fun onClearFilters() = updateQuery { SearchQuery(text = text) }

    fun onRetry() = retries.update { it + 1 }

    private fun updateQuery(change: SearchQuery.() -> SearchQuery) {
        val state = _uiState.updateAndGet { it.copy(query = it.query.change()) }
        savedState[QUERY_KEY] = Json.encodeToString(state.query)
    }

    /**
     * The query to search with. A change to the text fields waits for typing to pause;
     * any other change searches at once with the current text, replacing a pending
     * text search. The first query is not delayed, and a query equal to the last one
     * searched is not sent again.
     */
    private fun searchQueries(): Flow<SearchQuery> =
        _uiState.map { it.query }
            .distinctUntilChanged()
            .scan(null as QueryChange?) { last, query -> QueryChange(last?.current, query) }
            .filterNotNull()
            .debounce { change -> if (change.isTextOnly) SEARCH_DEBOUNCE else Duration.ZERO }
            .map { it.current }
            .distinctUntilChanged()

    private data class QueryChange(val previous: SearchQuery?, val current: SearchQuery) {
        val isTextOnly: Boolean
            get() = previous != null &&
                previous.copy(text = current.text, instructionsText = current.instructionsText) == current
    }

    private companion object {
        val SEARCH_DEBOUNCE = 300.milliseconds
        const val QUERY_KEY = "query"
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
