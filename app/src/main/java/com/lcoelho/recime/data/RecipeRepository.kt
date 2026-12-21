package com.lcoelho.recime.data

import com.lcoelho.recime.data.remote.RecipeApi
import com.lcoelho.recime.model.Recipe
import com.lcoelho.recime.model.SearchQuery

/** Maps API DTOs to app models and failures to [Result]s. Does not filter. */
class RecipeRepository(private val api: RecipeApi) {

    suspend fun searchRecipes(query: SearchQuery): Result<List<Recipe>> = TODO()

    suspend fun getRecipe(id: String): Result<Recipe> = TODO()
}
