package com.lcoelho.recime.ui.recipelist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lcoelho.recime.R
import com.lcoelho.recime.model.Recipe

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
) {
    var filtersOpen by rememberSaveable { mutableStateOf(false) }
    val query = state.query

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // A tablet, or a phone on its side: one-row header and wider margins.
            val wide = maxWidth >= 600.dp || maxHeight < 480.dp
            val margin = if (maxWidth >= 600.dp) 24.dp else 16.dp
            Column(Modifier.fillMaxSize()) {
                RecipeListHeader(
                    query = query,
                    wide = wide,
                    margin = margin,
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
                    margin = margin,
                    modifier = Modifier.weight(1f),
                )
            }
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
    margin: Dp,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxWidth()) {
        // Messages stay clear of the system bars, the camera cutout and the keyboard.
        val messageModifier = Modifier
            .align(Alignment.Center)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
        when (results) {
            RecipeResults.Loading -> {
                val loading = stringResource(R.string.loading)
                CircularProgressIndicator(messageModifier.semantics { contentDescription = loading })
            }
            is RecipeResults.Content -> RecipeGrid(results, margin, onRecipeClick)
            RecipeResults.Empty -> MessageState(
                title = stringResource(R.string.empty_title),
                body = stringResource(R.string.empty_body),
                action = if (hasFilters) stringResource(R.string.empty_clear_filters) else null,
                onAction = onClearFilters,
                modifier = messageModifier,
            )
            RecipeResults.Error -> MessageState(
                title = stringResource(R.string.error_title),
                body = stringResource(R.string.error_body),
                action = stringResource(R.string.error_retry),
                onAction = onRetry,
                modifier = messageModifier,
            )
        }
    }
}

@Composable
private fun RecipeGrid(content: RecipeResults.Content, margin: Dp, onRecipeClick: (String) -> Unit) {
    val searching = stringResource(R.string.searching)
    val gridState = rememberLazyGridState()
    val focusManager = LocalFocusManager.current
    // Scrolling the results means the user is done typing: put the keyboard away.
    LaunchedEffect(gridState.isScrollInProgress) {
        if (gridState.isScrollInProgress) focusManager.clearFocus()
    }
    // Columns widen with the font size, so large text gets fewer, wider cards
    // instead of titles broken over four lines.
    val minCardWidth = 160.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = minCardWidth),
        state = gridState,
        // The grid scrolls under the navigation bar and the keyboard; the padding
        // keeps its last row reachable above them.
        contentPadding = gridPadding(margin),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.fillMaxSize(),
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
            RecipeCard(
                recipe = recipe,
                onClick = { onRecipeClick(recipe.id) },
                modifier = Modifier.animateItem(),
            )
        }
    }
}

@Composable
private fun gridPadding(margin: Dp): PaddingValues {
    val insets = WindowInsets.safeDrawing
        .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
        .asPaddingValues()
    val direction = LocalLayoutDirection.current
    return PaddingValues(
        start = margin + insets.calculateStartPadding(direction),
        end = margin + insets.calculateEndPadding(direction),
        bottom = 24.dp + insets.calculateBottomPadding(),
    )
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
            // Announced when the state appears, without moving TalkBack's focus.
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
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

private fun RecipeResults.countOrNull(): Int? = when (this) {
    is RecipeResults.Content -> recipes.size
    RecipeResults.Empty -> 0
    RecipeResults.Loading, RecipeResults.Error -> null
}
