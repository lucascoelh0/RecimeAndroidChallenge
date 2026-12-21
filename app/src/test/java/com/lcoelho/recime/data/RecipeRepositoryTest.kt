package com.lcoelho.recime.data

import com.lcoelho.recime.data.remote.RecipeApi
import com.lcoelho.recime.data.remote.RecipeNotFoundException
import com.lcoelho.recime.data.remote.dto.IngredientDto
import com.lcoelho.recime.data.remote.dto.RecipeDto
import com.lcoelho.recime.model.DietaryAttribute
import com.lcoelho.recime.model.Ingredient
import com.lcoelho.recime.model.Recipe
import com.lcoelho.recime.model.SearchQuery
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException

class RecipeRepositoryTest {

    @Test
    fun `maps a DTO to the app model`() = runTest {
        val repository = RecipeRepository(apiReturning(RISOTTO_DTO))

        val recipe = repository.getRecipe("risotto").getOrThrow()

        assertEquals(
            Recipe(
                id = "risotto",
                title = "Mushroom Risotto",
                description = "Creamy rice.",
                servings = 4,
                imageUrl = "https://example.com/risotto.jpg",
                dietaryAttributes = setOf(DietaryAttribute.VEGETARIAN, DietaryAttribute.GLUTEN_FREE),
                ingredients = listOf(
                    Ingredient(name = "arborio rice", quantity = 300.0, unit = "g"),
                    Ingredient(name = "salt", quantity = null, unit = null),
                ),
                instructions = listOf("Toast the rice.", "Add stock."),
            ),
            recipe,
        )
    }

    @Test
    fun `unknown dietary attributes are dropped and the recipe is kept`() = runTest {
        val dto = RISOTTO_DTO.copy(dietaryAttributes = listOf("vegan", "keto"))

        val recipes = RecipeRepository(apiReturning(dto)).searchRecipes(SearchQuery()).getOrThrow()

        assertEquals(setOf(DietaryAttribute.VEGAN), recipes.single().dietaryAttributes)
    }

    @Test
    fun `dietary attributes are read ignoring case`() = runTest {
        val dto = RISOTTO_DTO.copy(dietaryAttributes = listOf("Vegan", "DAIRY_FREE"))

        val recipe = RecipeRepository(apiReturning(dto)).getRecipe("risotto").getOrThrow()

        assertEquals(setOf(DietaryAttribute.VEGAN, DietaryAttribute.DAIRY_FREE), recipe.dietaryAttributes)
    }

    @Test
    fun `an API error becomes a failure`() = runTest {
        val repository = RecipeRepository(apiThrowing(IOException("offline")))

        val result = repository.searchRecipes(SearchQuery())

        assertTrue(result.exceptionOrNull() is IOException)
    }

    @Test
    fun `a not-found error from the API becomes a failure`() = runTest {
        val repository = RecipeRepository(apiReturning(RISOTTO_DTO))

        val result = repository.getRecipe("missing")

        assertTrue(result.exceptionOrNull() is RecipeNotFoundException)
    }

    @Test
    fun `cancellation is propagated, not turned into a failure`() = runTest {
        val repository = RecipeRepository(apiThrowing(CancellationException("search replaced")))

        try {
            repository.searchRecipes(SearchQuery())
            fail("Expected CancellationException")
        } catch (expected: CancellationException) {
            // A cancelled search (e.g. replaced by a newer one) must stay cancelled.
        }
    }

    private fun apiReturning(vararg recipes: RecipeDto) = object : RecipeApi {
        override suspend fun getRecipe(id: String) =
            recipes.firstOrNull { it.id == id } ?: throw RecipeNotFoundException(id)

        override suspend fun searchRecipes(query: SearchQuery) = recipes.toList()
    }

    private fun apiThrowing(error: Throwable) = object : RecipeApi {
        override suspend fun getRecipe(id: String): RecipeDto = throw error
        override suspend fun searchRecipes(query: SearchQuery): List<RecipeDto> = throw error
    }

    private companion object {
        val RISOTTO_DTO = RecipeDto(
            id = "risotto",
            title = "Mushroom Risotto",
            description = "Creamy rice.",
            servings = 4,
            imageUrl = "https://example.com/risotto.jpg",
            dietaryAttributes = listOf("vegetarian", "gluten_free"),
            ingredients = listOf(
                IngredientDto(name = "arborio rice", quantity = 300.0, unit = "g"),
                IngredientDto(name = "salt"),
            ),
            instructions = listOf("Toast the rice.", "Add stock."),
        )
    }
}
