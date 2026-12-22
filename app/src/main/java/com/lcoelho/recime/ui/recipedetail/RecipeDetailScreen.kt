package com.lcoelho.recime.ui.recipedetail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.core.view.WindowCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lcoelho.recime.R
import com.lcoelho.recime.model.DietaryAttribute
import com.lcoelho.recime.model.Ingredient
import com.lcoelho.recime.model.Recipe
import com.lcoelho.recime.ui.common.MessageState
import com.lcoelho.recime.ui.common.RecipePhoto
import com.lcoelho.recime.ui.theme.Ink
import com.lcoelho.recime.ui.theme.Marigold

/** Stateful entry point: gets the ViewModel and hands its state to [RecipeDetailContent]. */
@Composable
fun RecipeDetailScreen(
    onBack: () -> Unit,
    viewModel: RecipeDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    RecipeDetailContent(state = state, onBack = onBack, onRetry = viewModel::onRetry)
}

@Composable
fun RecipeDetailContent(
    state: RecipeDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(Modifier.fillMaxSize()) {
            when (state) {
                RecipeDetailUiState.Loading -> {
                    val loading = stringResource(R.string.detail_loading)
                    CircularProgressIndicator(
                        Modifier.align(Alignment.Center).semantics { contentDescription = loading },
                    )
                }
                is RecipeDetailUiState.Content -> RecipeDetailBody(state.recipe, onBack)
                RecipeDetailUiState.Error -> MessageState(
                    title = stringResource(R.string.detail_error_title),
                    body = stringResource(R.string.detail_error_body),
                    action = stringResource(R.string.error_retry),
                    onAction = onRetry,
                    modifier = Modifier.align(Alignment.Center).windowInsetsPadding(WindowInsets.safeDrawing),
                )
                // Trying again cannot help, so the way out is the only action.
                RecipeDetailUiState.NotFound -> MessageState(
                    title = stringResource(R.string.detail_not_found_title),
                    body = stringResource(R.string.detail_not_found_body),
                    action = stringResource(R.string.detail_not_found_back),
                    onAction = onBack,
                    modifier = Modifier.align(Alignment.Center).windowInsetsPadding(WindowInsets.safeDrawing),
                )
            }
            // Loading, error and not found get the floating button too, so every state has a way out.
            if (state !is RecipeDetailUiState.Content) {
                BackButton(onBack, Modifier.statusBarsPadding().padding(8.dp))
            }
        }
    }
}

@Composable
private fun BackButton(onBack: () -> Unit, modifier: Modifier = Modifier) {
    // A solid disc keeps the arrow readable over any photo.
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
    ) {
        BackIconButton(onBack)
    }
}

/** The Back arrow, mirrored in right-to-left layouts by the drawable itself. */
@Composable
private fun BackIconButton(onBack: () -> Unit) {
    IconButton(onClick = onBack) {
        Icon(
            painterResource(R.drawable.ic_arrow_back),
            contentDescription = stringResource(R.string.navigate_back),
        )
    }
}

/**
 * The floating Back button: 8dp of space around a 48dp disc. The collapsed bar uses
 * the same 8dp, so the arrow stays put when one replaces the other.
 */
private val FloatingBackBottom = 64.dp

/** Content stops growing here, so lines stay readable on a large tablet. */
private val ContentMaxWidth = 1040.dp

/**
 * White status bar icons over the photo; once the bar covers it, the theme's own.
 * Restores the theme's icons when the screen leaves.
 */
@Composable
private fun StatusBarIcons(lightIcons: Boolean) {
    val window = LocalActivity.current?.window ?: return
    val view = LocalView.current
    val themeIconsDark = !isSystemInDarkTheme()
    DisposableEffect(window, lightIcons, themeIconsDark) {
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = if (lightIcons) false else themeIconsDark
        onDispose { controller.isAppearanceLightStatusBars = themeIconsDark }
    }
}

/** A bar over the page once the photo has scrolled away: back arrow and recipe name. */
@Composable
private fun CollapsedTopBar(title: String, titleAlpha: Float, onBack: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                    .padding(8.dp),
            ) {
                BackIconButton(onBack)
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp, end = 8.dp)
                        .graphicsLayer { alpha = titleAlpha },
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

/**
 * The photo runs edge to edge under the status bar, then the title, ingredients and
 * steps on one scrolling page. On a wide window ingredients and steps sit side by side.
 * Once the photo scrolls away, a bar with the back arrow and the name covers the
 * status bar, so text never runs under the clock.
 */
@Composable
private fun RecipeDetailBody(recipe: Recipe, onBack: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 600.dp
        val margin = if (wide) 24.dp else 16.dp
        // 4:3, but never more than half of a short window, so the title stays in view.
        val photoHeight = min(min(maxWidth * 0.75f, maxHeight * 0.5f), 480.dp)
        val scrollState = rememberScrollState()
        val density = LocalDensity.current
        val statusBarHeight = with(density) { WindowInsets.statusBars.getTop(this).toDp() }
        // Collapse when the photo's bottom edge reaches the floating button, so the
        // button never sits on the title, however short the photo is.
        val collapseAtPx = with(density) {
            (photoHeight - statusBarHeight - FloatingBackBottom).coerceAtLeast(0.dp).toPx()
        }
        val collapsed by remember(collapseAtPx) {
            derivedStateOf { scrollState.value > collapseAtPx }
        }
        // The bar shows the name only once the page title has gone under the bar,
        // so the two titles never show at once.
        var titleHeightPx by remember { mutableIntStateOf(0) }
        val titleUnderBarAtPx = with(density) {
            (photoHeight + TitleTop - statusBarHeight - FloatingBackBottom).toPx() + titleHeightPx
        }
        val titleUnderBar by remember(titleUnderBarAtPx) {
            derivedStateOf { scrollState.value > titleUnderBarAtPx }
        }
        val barTitleAlpha by animateFloatAsState(if (titleUnderBar) 1f else 0f, label = "barTitle")
        StatusBarIcons(lightIcons = !collapsed)
        Column(Modifier.fillMaxSize().verticalScroll(scrollState)) {
            RecipePhoto(
                imageUrl = recipe.imageUrl,
                modifier = Modifier.fillMaxWidth().height(photoHeight),
            )
            Column(
                Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                    )
                    .wrapContentWidth()
                    .widthIn(max = ContentMaxWidth)
                    .padding(start = margin, end = margin, top = TitleTop, bottom = 32.dp),
            ) {
                Text(
                    text = recipe.title,
                    // A step above the section titles, so the two stay apart at 200% font.
                    style = if (wide) {
                        MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.SemiBold)
                    } else {
                        MaterialTheme.typography.headlineLarge
                    },
                    modifier = Modifier
                        .semantics { heading() }
                        .onSizeChanged { titleHeightPx = it.height },
                )
                // The list's marigold, carried into the first view of the recipe.
                Box(
                    Modifier
                        .padding(top = 12.dp)
                        .size(width = 40.dp, height = 4.dp)
                        .background(Marigold, RoundedCornerShape(2.dp)),
                )
                Text(
                    text = recipeFacts(recipe),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp),
                )
                if (recipe.description.isNotBlank()) {
                    Text(
                        text = recipe.description,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(top = 16.dp).widthIn(max = 720.dp),
                    )
                }
                if (wide) {
                    Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                        IngredientsSection(recipe.ingredients, Modifier.weight(2f))
                        StepsSection(recipe.instructions, Modifier.weight(3f))
                    }
                } else {
                    IngredientsSection(recipe.ingredients)
                    StepsSection(recipe.instructions)
                }
            }
        }
        AnimatedVisibility(visible = !collapsed, enter = fadeIn(), exit = fadeOut()) {
            Box {
                // Fixed behind the status bar while the white icons show, so the clock
                // stays readable on a light photo at any scroll position. Full strength
                // across the status bar, then a short fade.
                val shadeHeight = statusBarHeight + 24.dp
                val solidUntil = statusBarHeight / shadeHeight
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(shadeHeight)
                        .background(
                            Brush.verticalGradient(
                                0f to StatusBarShade,
                                solidUntil to StatusBarShade,
                                1f to Color.Transparent,
                            ),
                        ),
                )
                BackButton(onBack, Modifier.statusBarsPadding().padding(8.dp))
            }
        }
        AnimatedVisibility(visible = collapsed, enter = fadeIn(), exit = fadeOut()) {
            CollapsedTopBar(recipe.title, barTitleAlpha, onBack)
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier
            .padding(top = 28.dp, bottom = 8.dp)
            .semantics { heading() },
    )
}

@Composable
private fun IngredientsSection(ingredients: List<Ingredient>, modifier: Modifier = Modifier) {
    Column(modifier) {
        SectionTitle(stringResource(R.string.detail_ingredients))
        BoxWithConstraints {
            // Grows with the font size, but leaves the name at least 60% of the row.
            val quantityWidth = min(
                QuantityColumn * LocalDensity.current.fontScale.coerceAtLeast(1f),
                maxWidth * 0.4f,
            )
            Column {
                ingredients.forEachIndexed { index, ingredient ->
                    if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    IngredientRow(ingredient, quantityWidth)
                }
            }
        }
    }
}

/** Quantity in a fixed column so the names line up; "to taste" when there is none. */
@Composable
private fun IngredientRow(ingredient: Ingredient, quantityWidth: Dp) {
    val quantity = formatQuantity(ingredient.quantity, ingredient.unit)
    val spoken = spokenIngredient(ingredient)
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .clearAndSetSemantics { contentDescription = spoken },
    ) {
        Text(
            text = quantity ?: stringResource(R.string.detail_to_taste),
            // Medium weight, so the amounts scan quickly down the column.
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = if (quantity == null) FontWeight.Normal else FontWeight.Medium,
            ),
            color = if (quantity == null) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            modifier = Modifier.width(quantityWidth).padding(end = 12.dp),
        )
        Text(
            text = ingredient.name,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
    }
}

private val QuantityColumn: Dp = 88.dp

@Composable
private fun StepsSection(steps: List<String>, modifier: Modifier = Modifier) {
    Column(modifier) {
        SectionTitle(stringResource(R.string.detail_steps))
        steps.forEachIndexed { index, step -> StepRow(number = index + 1, text = step) }
    }
}

/**
 * A marigold disc with the step number, centred on the whole step text, then the step.
 * TalkBack reads "Step 2: …".
 */
@Composable
private fun StepRow(number: Int, text: String) {
    val description = stringResource(R.string.detail_step_description, number, text)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            // The gap grows with the font, so steps stay apart at 200%.
            .padding(vertical = 8.dp * LocalDensity.current.fontScale.coerceAtLeast(1f))
            .clearAndSetSemantics { contentDescription = description },
    ) {
        Surface(
            shape = CircleShape,
            color = Marigold,
            // Ink on marigold in both themes: light text on this yellow is unreadable.
            contentColor = Ink,
            // Grows with the font size so a large number still has room inside.
            modifier = Modifier
                .size(32.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(number.toString(), style = MaterialTheme.typography.labelLarge)
            }
        }
        Spacer(Modifier.size(16.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
    }
}

/** "4 servings · Vegan · Dairy-free": every diet the data gives, not only the first. */
@Composable
private fun recipeFacts(recipe: Recipe): String {
    val facts = buildList {
        add(pluralStringResource(R.plurals.servings, recipe.servings, recipe.servings))
        val diets = recipe.dietaryAttributes
        if (DietaryAttribute.VEGAN in diets) {
            add(stringResource(R.string.diet_vegan))
        } else if (DietaryAttribute.VEGETARIAN in diets) {
            add(stringResource(R.string.diet_vegetarian))
        }
        if (DietaryAttribute.GLUTEN_FREE in diets) add(stringResource(R.string.diet_gluten_free))
        if (DietaryAttribute.DAIRY_FREE in diets) add(stringResource(R.string.diet_dairy_free))
    }
    return facts.joinToString(stringResource(R.string.facts_separator))
}

/**
 * What TalkBack says for an ingredient row: "2 teaspoons smoked paprika", not "2 t s p".
 * Units with no spoken form, such as "cloves", are read as written.
 */
@Composable
private fun spokenIngredient(ingredient: Ingredient): String {
    val quantity = ingredient.quantity
        ?: return stringResource(R.string.detail_ingredient_to_taste, ingredient.name)
    val unitRes = spokenUnit(ingredient.unit)
        ?: return "${formatQuantity(quantity, ingredient.unit)} ${ingredient.name}"
    val number = checkNotNull(formatQuantity(quantity, ingredient.unit)).substringBefore(' ')
    val unit = pluralStringResource(unitRes, if (quantity > 1.0) 2 else 1)
    return "$number $unit ${ingredient.name}"
}

private val TitleTop = 20.dp
private val StatusBarShade = Color.Black.copy(alpha = 0.5f)
