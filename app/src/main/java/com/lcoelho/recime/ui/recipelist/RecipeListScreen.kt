package com.lcoelho.recime.ui.recipelist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lcoelho.recime.R
import com.lcoelho.recime.model.Recipe
import com.lcoelho.recime.model.SearchQuery

/** Stateful entry point: gets the ViewModel and hands its state to [RecipeListContent]. */
@Composable
fun RecipeListScreen(
    onRecipeClick: (recipeId: String) -> Unit,
    viewModel: RecipeListViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    RecipeListContent(
        state = state,
        onQueryChange = viewModel::onQueryChange,
        onInstructionsTextChange = viewModel::onInstructionsTextChange,
        onVegetarianToggle = viewModel::onVegetarianToggle,
        onServingsChange = viewModel::onServingsChange,
        onIncludeIngredientAdd = viewModel::onIncludeIngredientAdd,
        onIncludeIngredientRemove = viewModel::onIncludeIngredientRemove,
        onExcludeIngredientAdd = viewModel::onExcludeIngredientAdd,
        onExcludeIngredientRemove = viewModel::onExcludeIngredientRemove,
        onClearFilters = viewModel::onClearFilters,
        onRetry = viewModel::onRetry,
        onRecipeClick = onRecipeClick,
    )
}

@Composable
fun RecipeListContent(
    state: RecipeListUiState,
    onQueryChange: (String) -> Unit,
    onInstructionsTextChange: (String) -> Unit,
    onVegetarianToggle: (Boolean) -> Unit,
    onServingsChange: (min: Int?, max: Int?) -> Unit,
    onIncludeIngredientAdd: (String) -> Unit,
    onIncludeIngredientRemove: (String) -> Unit,
    onExcludeIngredientAdd: (String) -> Unit,
    onExcludeIngredientRemove: (String) -> Unit,
    onClearFilters: () -> Unit,
    onRetry: () -> Unit,
    onRecipeClick: (recipeId: String) -> Unit,
    modifier: Modifier = Modifier,
    initialFiltersOpen: Boolean = false,
) {
    var filtersOpen by rememberSaveable { mutableStateOf(initialFiltersOpen) }
    val query = state.query

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            RecipeListHeader(
                query = query,
                onQueryChange = onQueryChange,
                onOpenFilters = { filtersOpen = true },
                onVegetarianToggle = onVegetarianToggle,
                onServingsChange = onServingsChange,
                onIncludeIngredientRemove = onIncludeIngredientRemove,
                onExcludeIngredientRemove = onExcludeIngredientRemove,
                onInstructionsTextChange = onInstructionsTextChange,
            )
            RecipeResultsArea(
                results = state.results,
                hasFilters = query.activeFilterCount > 0,
                onClearFilters = onClearFilters,
                onRetry = onRetry,
                onRecipeClick = onRecipeClick,
                modifier = Modifier.weight(1f),
            )
        }
    }

    if (filtersOpen) {
        FiltersSheet(
            query = query,
            resultCount = state.results.countOrNull(),
            onDismiss = { filtersOpen = false },
            onVegetarianToggle = onVegetarianToggle,
            onServingsChange = onServingsChange,
            onIncludeIngredientAdd = onIncludeIngredientAdd,
            onIncludeIngredientRemove = onIncludeIngredientRemove,
            onExcludeIngredientAdd = onExcludeIngredientAdd,
            onExcludeIngredientRemove = onExcludeIngredientRemove,
            onInstructionsTextChange = onInstructionsTextChange,
            onReset = onClearFilters,
        )
    }
}

@Composable
private fun RecipeResultsArea(
    results: RecipeResults,
    hasFilters: Boolean,
    onClearFilters: () -> Unit,
    onRetry: () -> Unit,
    onRecipeClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxWidth()) {
        when (results) {
            RecipeResults.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            is RecipeResults.Content -> RecipeGrid(results, onRecipeClick)
            RecipeResults.Empty -> MessageState(
                title = stringResource(R.string.empty_title),
                body = stringResource(R.string.empty_body),
                action = if (hasFilters) stringResource(R.string.empty_clear_filters) else null,
                onAction = onClearFilters,
                modifier = Modifier.align(Alignment.Center),
            )
            RecipeResults.Error -> MessageState(
                title = stringResource(R.string.error_title),
                body = stringResource(R.string.error_body),
                action = stringResource(R.string.error_retry),
                onAction = onRetry,
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}

@Composable
private fun RecipeGrid(content: RecipeResults.Content, onRecipeClick: (String) -> Unit) {
    val searching = stringResource(R.string.searching)
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }, contentType = "count") {
            Column {
                // Fixed-height slot so the grid does not jump when a search starts.
                Box(Modifier.fillMaxWidth().height(4.dp)) {
                    if (content.isRefreshing) {
                        LinearProgressIndicator(
                            Modifier.fillMaxWidth().semantics { contentDescription = searching },
                        )
                    }
                }
                Text(
                    text = pluralStringResource(
                        R.plurals.recipe_count,
                        content.recipes.size,
                        content.recipes.size,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
        }
        items(content.recipes, key = Recipe::id, contentType = { "recipe" }) { recipe ->
            RecipeCard(recipe = recipe, onClick = { onRecipeClick(recipe.id) })
        }
    }
}

@Composable
private fun MessageState(
    title: String,
    body: String,
    action: String?,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.widthIn(max = 360.dp).padding(horizontal = 32.dp, vertical = 24.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (action != null) {
            Spacer(Modifier.height(20.dp))
            Button(onClick = onAction) { Text(action) }
        }
    }
}

/** Filters set besides the search text; the badge on the Filters button counts these. */
internal val SearchQuery.activeFilterCount: Int
    get() = listOf(
        vegetarianOnly,
        minServings != null || maxServings != null,
        instructionsText.isNotBlank(),
    ).count { it } + includeIngredients.size + excludeIngredients.size

private fun RecipeResults.countOrNull(): Int? = when (this) {
    is RecipeResults.Content -> recipes.size
    RecipeResults.Empty -> 0
    RecipeResults.Loading, RecipeResults.Error -> null
}
