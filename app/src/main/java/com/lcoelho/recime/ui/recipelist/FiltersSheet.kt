package com.lcoelho.recime.ui.recipelist

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.RangeSliderState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.lcoelho.recime.R
import com.lcoelho.recime.model.SearchQuery
import com.lcoelho.recime.ui.theme.Marigold
import kotlin.math.roundToInt

/** The slider's ends mean "no limit": at 1 there is no minimum, at 8 no maximum. */
private const val SERVINGS_MIN = 1
private const val SERVINGS_MAX = 8

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FiltersSheet(
    query: SearchQuery,
    resultCount: Int?,
    onDismiss: () -> Unit,
    onVegetarianToggle: (Boolean) -> Unit,
    onServingsChange: (min: Int?, max: Int?) -> Unit,
    onIncludeIngredientAdd: (String) -> Unit,
    onIncludeIngredientRemove: (String) -> Unit,
    onExcludeIngredientAdd: (String) -> Unit,
    onExcludeIngredientRemove: (String) -> Unit,
    onInstructionsTextChange: (String) -> Unit,
    onReset: () -> Unit,
) {
    // The ingredient fields' text lives here, so closing the sheet in any way (the
    // button, Back, a swipe or the scrim) adds what was typed instead of dropping it.
    var includeDraft by rememberSaveable { mutableStateOf("") }
    var excludeDraft by rememberSaveable { mutableStateOf("") }
    val close = {
        if (includeDraft.isNotBlank()) onIncludeIngredientAdd(includeDraft)
        if (excludeDraft.isNotBlank()) onExcludeIngredientAdd(excludeDraft)
        onDismiss()
    }
    ModalBottomSheet(
        onDismissRequest = close,
        // Opens fully expanded: no half-open stop.
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        ),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        FiltersSheetContent(
            query = query,
            resultCount = resultCount,
            includeDraft = includeDraft,
            onIncludeDraftChange = { includeDraft = it },
            excludeDraft = excludeDraft,
            onExcludeDraftChange = { excludeDraft = it },
            onDone = close,
            onVegetarianToggle = onVegetarianToggle,
            onServingsChange = onServingsChange,
            onIncludeIngredientAdd = onIncludeIngredientAdd,
            onIncludeIngredientRemove = onIncludeIngredientRemove,
            onExcludeIngredientAdd = onExcludeIngredientAdd,
            onExcludeIngredientRemove = onExcludeIngredientRemove,
            onInstructionsTextChange = onInstructionsTextChange,
            onReset = onReset,
        )
    }
}

/**
 * Every change applies at once; the button closes the sheet. The ingredient fields'
 * text is hoisted so the caller can add it when the sheet closes.
 */
@Composable
internal fun FiltersSheetContent(
    query: SearchQuery,
    resultCount: Int?,
    includeDraft: String,
    onIncludeDraftChange: (String) -> Unit,
    excludeDraft: String,
    onExcludeDraftChange: (String) -> Unit,
    onDone: () -> Unit,
    onVegetarianToggle: (Boolean) -> Unit,
    onServingsChange: (min: Int?, max: Int?) -> Unit,
    onIncludeIngredientAdd: (String) -> Unit,
    onIncludeIngredientRemove: (String) -> Unit,
    onExcludeIngredientAdd: (String) -> Unit,
    onExcludeIngredientRemove: (String) -> Unit,
    onInstructionsTextChange: (String) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.imePadding()) {
        Column(
            Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.filters_title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                TextButton(onClick = onReset, enabled = query.activeFilterCount > 0) {
                    Text(stringResource(R.string.filters_reset))
                }
            }

            // The whole row is the switch: TalkBack reads its title and hint, and a tap
            // anywhere on it toggles.
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .heightIn(min = 64.dp)
                    .toggleable(
                        value = query.vegetarianOnly,
                        role = Role.Switch,
                        onValueChange = onVegetarianToggle,
                    ),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.filters_vegetarian), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        stringResource(R.string.filters_vegetarian_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = query.vegetarianOnly, onCheckedChange = null)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            SectionLabel(stringResource(R.string.filters_servings))
            ServingsSlider(query.minServings, query.maxServings, onServingsChange)

            SectionLabel(stringResource(R.string.filters_include))
            IngredientEditor(
                ingredients = query.includeIngredients,
                draft = includeDraft,
                onDraftChange = onIncludeDraftChange,
                struck = false,
                onAdd = onIncludeIngredientAdd,
                onRemove = onIncludeIngredientRemove,
            )

            SectionLabel(stringResource(R.string.filters_exclude))
            IngredientEditor(
                ingredients = query.excludeIngredients,
                draft = excludeDraft,
                onDraftChange = onExcludeDraftChange,
                struck = true,
                onAdd = onExcludeIngredientAdd,
                onRemove = onExcludeIngredientRemove,
            )

            SectionLabel(stringResource(R.string.filters_steps))
            OutlinedTextField(
                value = query.instructionsText,
                onValueChange = onInstructionsTextChange,
                placeholder = { Text(stringResource(R.string.filters_steps_hint)) },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(24.dp))
        }
        Button(
            onClick = onDone,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .heightIn(min = 52.dp),
        ) {
            Text(
                if (resultCount == null) {
                    stringResource(R.string.filters_show)
                } else {
                    pluralStringResource(R.plurals.filters_show_results, resultCount, resultCount)
                },
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .padding(top = 24.dp, bottom = 8.dp)
            .semantics { heading() },
    )
}

@Composable
private fun ServingsSlider(min: Int?, max: Int?, onChange: (min: Int?, max: Int?) -> Unit) {
    val range = (min ?: SERVINGS_MIN).toFloat()..(max ?: SERVINGS_MAX).toFloat()
    val sliderName = stringResource(R.string.filters_servings)
    Text(
        text = servingsLabel(min, max),
        style = MaterialTheme.typography.bodyLarge,
        // TalkBack announces "2 to 4" as a thumb moves, instead of bare numbers.
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
    val sliderState = remember {
        RangeSliderState(
            startValue = range.start,
            endValue = range.endInclusive,
            steps = SERVINGS_MAX - SERVINGS_MIN - 1,
            trackRange = SERVINGS_MIN.toFloat()..SERVINGS_MAX.toFloat(),
        )
    }
    // The query is the source of truth: a reset or a removed chip moves the thumbs.
    // Written in an effect keyed on the range, never during composition, and only
    // when the range changes.
    LaunchedEffect(range) {
        sliderState.startValue = range.start
        sliderState.endValue = range.endInclusive
    }
    RangeSlider(
        state = sliderState,
        onValueChange = { value ->
            val start = value.start.roundToInt()
            val end = value.endInclusive.roundToInt()
            onChange(start.takeIf { it > SERVINGS_MIN }, end.takeIf { it < SERVINGS_MAX })
        },
        startThumb = { RoundThumb() },
        endThumb = { RoundThumb() },
        track = { state -> ServingsTrack(state) },
        modifier = Modifier.semantics { contentDescription = sliderName },
    )
}

/** A round handle in ink with a ring of the sheet colour, so it reads as "grab me". */
@Composable
private fun RoundThumb() {
    Box(
        Modifier
            .size(24.dp)
            .border(3.dp, MaterialTheme.colorScheme.surface, CircleShape)
            .padding(1.dp)
            .background(MaterialTheme.colorScheme.onSurface, CircleShape),
    )
}

/**
 * A thin, light rail with the chosen range drawn over it as a thick marigold line,
 * so the selection is the stretch between the two handles and nothing else.
 */
@Composable
private fun ServingsTrack(state: RangeSliderState) {
    val rail = MaterialTheme.colorScheme.outlineVariant
    val span = state.trackRange.endInclusive - state.trackRange.start
    val startFraction = (state.startValue - state.trackRange.start) / span
    val endFraction = (state.endValue - state.trackRange.start) / span
    Canvas(Modifier.fillMaxWidth().height(24.dp)) {
        val y = size.height / 2
        val rtl = layoutDirection == LayoutDirection.Rtl
        fun x(fraction: Float) = size.width * if (rtl) 1 - fraction else fraction
        drawLine(rail, Offset(0f, y), Offset(size.width, y), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        drawLine(
            Marigold,
            Offset(x(startFraction), y),
            Offset(x(endFraction), y),
            strokeWidth = 6.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

/** A text field that adds an ingredient on the keyboard's Done key, plus its chips. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IngredientEditor(
    ingredients: Set<String>,
    draft: String,
    onDraftChange: (String) -> Unit,
    struck: Boolean,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
) {
    val submit = {
        onAdd(draft)
        onDraftChange("")
    }
    OutlinedTextField(
        value = draft,
        onValueChange = onDraftChange,
        placeholder = { Text(stringResource(R.string.filters_ingredient_hint)) },
        trailingIcon = {
            if (draft.isNotBlank()) {
                IconButton(onClick = submit) {
                    Icon(
                        painterResource(R.drawable.ic_add),
                        contentDescription = stringResource(R.string.filters_ingredient_add, draft.trim()),
                    )
                }
            }
        },
        singleLine = true,
        shape = MaterialTheme.shapes.small,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { submit() }),
        modifier = Modifier.fillMaxWidth(),
    )
    if (ingredients.isNotEmpty()) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 8.dp),
        ) {
            ingredients.forEach { name ->
                val removeAction = stringResource(R.string.chip_remove_action)
                InputChip(
                    selected = !struck,
                    onClick = { onRemove(name) },
                    label = {
                        Text(name, textDecoration = if (struck) TextDecoration.LineThrough else null)
                    },
                    trailingIcon = {
                        Icon(
                            painterResource(R.drawable.ic_close),
                            contentDescription = null,
                            modifier = Modifier.size(InputChipDefaults.IconSize),
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.semantics {
                        onClick(label = removeAction) { onRemove(name); true }
                    },
                )
            }
        }
    }
}
