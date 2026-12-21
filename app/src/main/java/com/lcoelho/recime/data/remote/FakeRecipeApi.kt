package com.lcoelho.recime.data.remote

import com.lcoelho.recime.data.remote.dto.RecipeDto
import com.lcoelho.recime.model.SearchQuery
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.serialization.json.Json
import kotlin.time.Duration

/**
 * Serves recipes from a bundled JSON document and applies search filters itself,
 * the way a server would.
 */
class FakeRecipeApi(
    private val loadJson: suspend () -> String,
    private val ioDispatcher: CoroutineDispatcher,
    private val latency: Duration = Duration.ZERO,
    private val json: Json = Json { ignoreUnknownKeys = true },
) : RecipeApi {

    override suspend fun getRecipe(id: String): RecipeDto = TODO()

    override suspend fun searchRecipes(query: SearchQuery): List<RecipeDto> = TODO()
}
