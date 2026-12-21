package com.lcoelho.recime.data.remote

import com.lcoelho.recime.model.SearchQuery
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Guards the JSON shipped in assets/ against edits that break parsing. */
class BundledRecipesTest {

    @Test
    fun `bundled recipes parse and have unique ids`() = runTest {
        val api = FakeRecipeApi(
            loadJson = { File("src/main/assets/recipes.json").readText() },
            ioDispatcher = StandardTestDispatcher(testScheduler),
        )

        val recipes = api.searchRecipes(SearchQuery())

        assertTrue(recipes.isNotEmpty())
        assertEquals(recipes.size, recipes.map { it.id }.toSet().size)
    }
}
