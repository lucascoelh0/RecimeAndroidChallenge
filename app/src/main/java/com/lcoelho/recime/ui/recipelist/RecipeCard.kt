package com.lcoelho.recime.ui.recipelist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.lcoelho.recime.R
import com.lcoelho.recime.model.DietaryAttribute
import com.lcoelho.recime.model.Recipe
import com.lcoelho.recime.ui.common.RecipePhoto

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
