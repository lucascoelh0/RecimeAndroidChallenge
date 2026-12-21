package com.lcoelho.recime.data.remote

import com.lcoelho.recime.data.remote.dto.RecipeDto
import com.lcoelho.recime.model.DietaryAttribute
import com.lcoelho.recime.model.SearchQuery
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Guards the JSON shipped in assets/. The app tolerates bad data at runtime
 * (malformed recipes are skipped, unknown attributes dropped), so these checks
 * make such mistakes in our own data fail the build instead of disappearing.
 */
class BundledRecipesTest {

    // Unit tests run from the module directory.
    private val document = File("src/main/assets/recipes.json").readText()

    private suspend fun TestScope.bundledRecipes(): List<RecipeDto> =
        FakeRecipeApi(
            loadJson = { document },
            ioDispatcher = StandardTestDispatcher(testScheduler),
        ).searchRecipes(SearchQuery())

    @Test
    fun `every bundled recipe parses`() = runTest {
        val entries = Json.parseToJsonElement(document).jsonObject.getValue("recipes").jsonArray

        assertTrue(entries.isNotEmpty())
        assertEquals(entries.size, bundledRecipes().size)
    }

    @Test
    fun `bundled recipe ids are unique`() = runTest {
        val ids = bundledRecipes().map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun `every bundled dietary attribute is a known value`() = runTest {
        val known = DietaryAttribute.entries.map { it.name.lowercase() }.toSet()
        val unknown = bundledRecipes()
            .flatMap { it.dietaryAttributes }
            .filterNot { it.lowercase() in known }

        assertEquals(emptyList<String>(), unknown)
    }
}
