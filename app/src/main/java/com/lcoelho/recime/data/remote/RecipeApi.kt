package com.lcoelho.recime.data.remote

import com.lcoelho.recime.data.remote.dto.RecipeDto
import com.lcoelho.recime.model.SearchQuery

/** The recipes backend. [FakeRecipeApi] stands in for a real HTTP implementation. */
interface RecipeApi {
    suspend fun getRecipe(id: String): RecipeDto
    suspend fun searchRecipes(query: SearchQuery): List<RecipeDto>
}

/** Part of the [RecipeApi] contract: a real backend would throw it for a 404. */
class RecipeNotFoundException(id: String) : Exception("Recipe not found: $id")
