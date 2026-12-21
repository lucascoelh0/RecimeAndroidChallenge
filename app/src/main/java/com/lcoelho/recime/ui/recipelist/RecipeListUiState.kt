package com.lcoelho.recime.ui.recipelist

import com.lcoelho.recime.model.Recipe
import com.lcoelho.recime.model.SearchQuery

/** [query] persists across result states, so the search bar and filters keep their values. */
data class RecipeListUiState(
    val query: SearchQuery = SearchQuery(),
    val results: RecipeResults = RecipeResults.Loading,
)

sealed interface RecipeResults {
    /** First load, or a search after an empty or failed one: nothing to keep on screen. */
    data object Loading : RecipeResults

    /** [isRefreshing] is true while a new search runs and these results stay on screen. */
    data class Content(val recipes: List<Recipe>, val isRefreshing: Boolean = false) : RecipeResults

    data object Empty : RecipeResults

    data object Error : RecipeResults
}
