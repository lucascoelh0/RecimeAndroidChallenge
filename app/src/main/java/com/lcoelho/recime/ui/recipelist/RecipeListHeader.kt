package com.lcoelho.recime.ui.recipelist

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.lcoelho.recime.R
import com.lcoelho.recime.model.SearchQuery

/**
 * The marigold field: title, Filters button, search field, and one chip per active
 * filter, so whatever narrows the results stays in sight.
 */
@Composable
internal fun RecipeListHeader(
    query: SearchQuery,
    onQueryChange: (String) -> Unit,
    onOpenFilters: () -> Unit,
    onVegetarianToggle: (Boolean) -> Unit,
    onServingsChange: (min: Int?, max: Int?) -> Unit,
    onIncludeIngredientRemove: (String) -> Unit,
    onExcludeIngredientRemove: (String) -> Unit,
    onInstructionsTextChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            Modifier
                .statusBarsPadding()
                .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.recipe_list_title),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f),
                )
                FiltersButton(count = query.activeFilterCount, onClick = onOpenFilters)
            }
            Spacer(Modifier.height(8.dp))
            SearchField(
                text = query.text,
                onTextChange = onQueryChange,
                modifier = Modifier.padding(end = 8.dp),
            )
            ActiveFilterChips(
                query = query,
                onVegetarianToggle = onVegetarianToggle,
                onServingsChange = onServingsChange,
                onIncludeIngredientRemove = onIncludeIngredientRemove,
                onExcludeIngredientRemove = onExcludeIngredientRemove,
                onInstructionsTextChange = onInstructionsTextChange,
            )
        }
    }
}

@Composable
private fun FiltersButton(count: Int, onClick: () -> Unit) {
    val description = if (count == 0) {
        stringResource(R.string.filters_open)
    } else {
        pluralStringResource(R.plurals.filters_open_with_count, count, count)
    }
    IconButton(onClick = onClick, modifier = Modifier.semantics { contentDescription = description }) {
        BadgedBox(
            badge = {
                // A dot, not a number: a number grows over the icon at large font
                // sizes; the chips show the filters and TalkBack reads the count.
                if (count > 0) Badge(containerColor = MaterialTheme.colorScheme.onPrimaryContainer)
            },
        ) {
            Icon(painterResource(R.drawable.ic_tune), contentDescription = null)
        }
    }
}

@Composable
private fun SearchField(text: String, onTextChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val focusManager = LocalFocusManager.current
    TextField(
        value = text,
        onValueChange = onTextChange,
        placeholder = { Text(stringResource(R.string.search_placeholder)) },
        leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
        trailingIcon = {
            if (text.isNotEmpty()) {
                IconButton(onClick = { onTextChange("") }) {
                    Icon(
                        painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.search_clear),
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(28.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedIndicatorColor = MaterialTheme.colorScheme.surface,
            unfocusedIndicatorColor = MaterialTheme.colorScheme.surface,
            focusedLeadingIconColor = MaterialTheme.colorScheme.onSurface,
            unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        modifier = modifier.fillMaxWidth(),
    )
}

/** One removable chip per filter. Excluded ingredients stay visible, struck through. */
@Composable
private fun ActiveFilterChips(
    query: SearchQuery,
    onVegetarianToggle: (Boolean) -> Unit,
    onServingsChange: (min: Int?, max: Int?) -> Unit,
    onIncludeIngredientRemove: (String) -> Unit,
    onExcludeIngredientRemove: (String) -> Unit,
    onInstructionsTextChange: (String) -> Unit,
) {
    if (query.activeFilterCount == 0) return
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .padding(top = 12.dp)
            .horizontalScroll(rememberScrollState()),
    ) {
        if (query.vegetarianOnly) {
            val label = stringResource(R.string.chip_vegetarian)
            FilterChip(label, label, onRemove = { onVegetarianToggle(false) })
        }
        if (query.minServings != null || query.maxServings != null) {
            val label = stringResource(R.string.chip_servings, servingsLabel(query.minServings, query.maxServings))
            FilterChip(label, label, onRemove = { onServingsChange(null, null) })
        }
        query.includeIngredients.forEach { name ->
            FilterChip(
                label = stringResource(R.string.chip_include, name),
                description = stringResource(R.string.chip_include_description, name),
                onRemove = { onIncludeIngredientRemove(name) },
            )
        }
        query.excludeIngredients.forEach { name ->
            FilterChip(
                label = name,
                description = stringResource(R.string.chip_exclude_description, name),
                struck = true,
                onRemove = { onExcludeIngredientRemove(name) },
            )
        }
        if (query.instructionsText.isNotBlank()) {
            val label = stringResource(R.string.chip_steps, query.instructionsText.trim())
            FilterChip(label, label, onRemove = { onInstructionsTextChange("") })
        }
    }
}

@Composable
private fun FilterChip(
    label: String,
    description: String,
    onRemove: () -> Unit,
    struck: Boolean = false,
) {
    val removeLabel = stringResource(R.string.chip_remove, description)
    InputChip(
        selected = false,
        onClick = onRemove,
        label = {
            Text(
                text = label,
                textDecoration = if (struck) TextDecoration.LineThrough else null,
            )
        },
        trailingIcon = {
            Icon(
                painterResource(R.drawable.ic_close),
                contentDescription = null,
                modifier = Modifier.size(InputChipDefaults.IconSize),
            )
        },
        shape = RoundedCornerShape(16.dp),
        colors = InputChipDefaults.inputChipColors(
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.onSurface,
            trailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        border = null,
        modifier = Modifier.semantics { contentDescription = removeLabel },
    )
}

/** "2 to 4", "3 or more", "Up to 4", or "Any number". */
@Composable
internal fun servingsLabel(min: Int?, max: Int?): String = when {
    min != null && max != null -> stringResource(R.string.servings_between, min, max)
    min != null -> stringResource(R.string.servings_at_least, min)
    max != null -> stringResource(R.string.servings_up_to, max)
    else -> stringResource(R.string.servings_any)
}
