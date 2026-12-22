package com.lcoelho.recime.data

import com.lcoelho.recime.data.remote.RecipeApi
import com.lcoelho.recime.data.remote.RecipeNotFoundException
import com.lcoelho.recime.data.remote.dto.IngredientDto
import com.lcoelho.recime.data.remote.dto.RecipeDto
import com.lcoelho.recime.model.DietaryAttribute
import com.lcoelho.recime.model.Ingredient
import com.lcoelho.recime.model.Recipe
import com.lcoelho.recime.model.SearchQuery
import javax.inject.Inject
import kotlinx.coroutines.CancellationException

/** Maps API DTOs to app models and failures to [Result]s. Does not filter. */
class RecipeRepository @Inject constructor(private val api: RecipeApi) {

    suspend fun searchRecipes(query: SearchQuery): Result<List<Recipe>> =
        resultOf { api.searchRecipes(query).map { it.toRecipe() } }

    /** Fails with [UnknownRecipeException] when the backend does not know [id]. */
    suspend fun getRecipe(id: String): Result<Recipe> = resultOf {
        try {
            api.getRecipe(id).toRecipe()
        } catch (e: RecipeNotFoundException) {
            throw UnknownRecipeException(id, e)
        }
    }

    /** Like runCatching, but lets cancellation through so cancelled work stays cancelled. */
    private inline fun <T> resultOf(block: () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
}

private fun RecipeDto.toRecipe() = Recipe(
    id = id,
    title = title,
    description = description,
    servings = servings,
    imageUrl = imageUrl,
    dietaryAttributes = dietaryAttributes.mapNotNullTo(mutableSetOf(), ::dietaryAttributeOrNull),
    ingredients = ingredients.map { it.toIngredient() },
    instructions = instructions,
)

private fun IngredientDto.toIngredient() = Ingredient(name = name, quantity = quantity, unit = unit)

/** Unknown values are dropped so a new attribute on the server does not break the app. */
private fun dietaryAttributeOrNull(value: String): DietaryAttribute? =
    DietaryAttribute.entries.firstOrNull { it.name.equals(value, ignoreCase = true) }
