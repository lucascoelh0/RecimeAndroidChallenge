package com.lcoelho.recime.data.remote

import com.lcoelho.recime.data.remote.dto.RecipeDto
import com.lcoelho.recime.model.SearchQuery
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlin.time.Duration

/**
 * Serves recipes from a bundled JSON document and applies search filters itself,
 * the way a server would. [latency] simulates the network round trip.
 */
class FakeRecipeApi(
    private val loadJson: suspend () -> String,
    private val ioDispatcher: CoroutineDispatcher,
    private val latency: Duration = Duration.ZERO,
    private val json: Json = Json { ignoreUnknownKeys = true },
) : RecipeApi {

    private val cacheLock = Mutex()
    private var cachedRecipes: List<RecipeDto>? = null

    override suspend fun getRecipe(id: String): RecipeDto =
        loadRecipes().firstOrNull { it.id == id } ?: throw RecipeNotFoundException(id)

    override suspend fun searchRecipes(query: SearchQuery): List<RecipeDto> {
        val filter = RecipeFilter(query)
        return loadRecipes().filter(filter::matches)
    }

    /**
     * Parses the document once and serves later calls from memory; each call still
     * pays [latency]. A failed parse is not cached, so the next call retries.
     */
    private suspend fun loadRecipes(): List<RecipeDto> = withContext(ioDispatcher) {
        delay(latency)
        cacheLock.withLock {
            cachedRecipes ?: parseRecipes(loadJson()).also { cachedRecipes = it }
        }
    }

    /**
     * Decodes each recipe on its own so one malformed entry is skipped instead of
     * failing the whole response. A document without a `recipes` list still fails.
     */
    private fun parseRecipes(document: String): List<RecipeDto> {
        val root = json.parseToJsonElement(document) as? JsonObject
        val recipes = root?.get("recipes") as? JsonArray
            ?: throw SerializationException("Response has no \"recipes\" list")
        return recipes.mapNotNull(::decodeRecipeOrNull)
    }

    private fun decodeRecipeOrNull(element: JsonElement): RecipeDto? =
        try {
            json.decodeFromJsonElement(RecipeDto.serializer(), element)
        } catch (e: SerializationException) {
            null
        }
}

/** The server-side search rules. FakeRecipeApiTest is their specification. */
private class RecipeFilter(query: SearchQuery) {
    private val words = query.text.split(WHITESPACE).filter { it.isNotBlank() }
    private val vegetarianOnly = query.vegetarianOnly
    private val minServings = query.minServings
    private val maxServings = query.maxServings
    private val included = query.includeIngredients.cleaned()
    private val excluded = query.excludeIngredients.cleaned()
    private val instructionsText = query.instructionsText.trim()

    fun matches(recipe: RecipeDto): Boolean =
        matchesText(recipe) &&
            matchesDiet(recipe) &&
            matchesServings(recipe) &&
            matchesIngredients(recipe) &&
            matchesInstructions(recipe)

    private fun matchesText(recipe: RecipeDto): Boolean = words.all { word ->
        recipe.title.contains(word, ignoreCase = true) ||
            recipe.description.contains(word, ignoreCase = true)
    }

    private fun matchesDiet(recipe: RecipeDto): Boolean =
        !vegetarianOnly || recipe.dietaryAttributes.any { attribute ->
            VEGETARIAN_ATTRIBUTES.any { it.equals(attribute, ignoreCase = true) }
        }

    private fun matchesServings(recipe: RecipeDto): Boolean =
        (minServings == null || recipe.servings >= minServings) &&
            (maxServings == null || recipe.servings <= maxServings)

    private fun matchesIngredients(recipe: RecipeDto): Boolean {
        val names = recipe.ingredients.map { it.name }
        fun contains(ingredient: String) = names.any { it.contains(ingredient, ignoreCase = true) }
        return included.all(::contains) && excluded.none(::contains)
    }

    private fun matchesInstructions(recipe: RecipeDto): Boolean =
        instructionsText.isEmpty() ||
            recipe.instructions.any { it.contains(instructionsText, ignoreCase = true) }

    private fun Set<String>.cleaned(): List<String> = map { it.trim() }.filter { it.isNotEmpty() }

    private companion object {
        val WHITESPACE = Regex("\\s+")
        val VEGETARIAN_ATTRIBUTES = listOf("vegetarian", "vegan")
    }
}
