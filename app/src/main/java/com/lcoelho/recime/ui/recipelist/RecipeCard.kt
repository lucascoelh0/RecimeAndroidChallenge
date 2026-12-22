package com.lcoelho.recime.ui.recipelist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import com.lcoelho.recime.R
import com.lcoelho.recime.model.DietaryAttribute
import com.lcoelho.recime.model.Recipe

/** A square photo with the title and "4 servings · Vegan" under it. No elevation. */
@Composable
internal fun RecipeCard(recipe: Recipe, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(
                onClickLabel = stringResource(R.string.recipe_open),
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        RecipePhoto(
            imageUrl = recipe.imageUrl,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(MaterialTheme.shapes.medium),
        )
        Text(
            text = recipe.title,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            text = recipeSubtitle(recipe),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp, bottom = 4.dp),
        )
    }
}

/**
 * The photo over a neutral placeholder; a missing URL, a failed load or no network
 * shows a plate icon instead of an empty box. Decorative: the title names the recipe.
 */
@Composable
private fun RecipePhoto(imageUrl: String?, modifier: Modifier = Modifier) {
    var failed by remember(imageUrl) { mutableStateOf(imageUrl == null) }
    Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant)) {
        if (imageUrl != null) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                onState = { failed = it is AsyncImagePainter.State.Error },
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (failed) {
            Icon(
                painter = painterResource(R.drawable.ic_restaurant),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(40.dp).align(Alignment.Center),
            )
        }
    }
}

@Composable
private fun recipeSubtitle(recipe: Recipe): String {
    val servings = pluralStringResource(R.plurals.servings, recipe.servings, recipe.servings)
    val diet = when {
        DietaryAttribute.VEGAN in recipe.dietaryAttributes -> stringResource(R.string.diet_vegan)
        DietaryAttribute.VEGETARIAN in recipe.dietaryAttributes -> stringResource(R.string.diet_vegetarian)
        else -> null
    }
    return if (diet == null) servings else stringResource(R.string.recipe_subtitle, servings, diet)
}
