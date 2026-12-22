package com.lcoelho.recime.data.remote

import com.lcoelho.recime.model.SearchQuery
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.time.Duration.Companion.milliseconds

/**
 * The search rules of the recipes endpoint. These tests are the specification:
 * agree on a rule change before editing them.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class FakeRecipeApiTest {

    private fun TestScope.api(json: String = FIXTURE) = FakeRecipeApi(
        loadJson = { json },
        ioDispatcher = StandardTestDispatcher(testScheduler),
    )

    private suspend fun TestScope.search(query: SearchQuery): List<String> =
        api().searchRecipes(query).map { it.id }

    // No filters

    @Test
    fun `empty query returns every recipe in source order`() = runTest {
        assertEquals(ALL, search(SearchQuery()))
    }

    @Test
    fun `blank text is treated as no filter`() = runTest {
        assertEquals(ALL, search(SearchQuery(text = "   ", instructionsText = " ")))
    }

    // Free text: title and description, every word must match

    @Test
    fun `text matches the title ignoring case`() = runTest {
        assertEquals(listOf(RISOTTO), search(SearchQuery(text = "RISOTTO")))
    }

    @Test
    fun `text matches the description`() = runTest {
        assertEquals(listOf(CONGEE), search(SearchQuery(text = "porridge")))
    }

    @Test
    fun `every word of the text must match, in any order`() = runTest {
        assertEquals(listOf(CONGEE), search(SearchQuery(text = "rice chicken")))
        assertEquals(listOf(CONGEE), search(SearchQuery(text = "chicken rice")))
    }

    @Test
    fun `text matches part of a word`() = runTest {
        assertEquals(listOf(CURRY, CONGEE, ROAST_CHICKEN), search(SearchQuery(text = "chick")))
    }

    // Vegetarian

    @Test
    fun `vegetarian filter keeps vegetarian recipes, ignoring the attribute's case`() = runTest {
        val result = search(SearchQuery(vegetarianOnly = true))
        assertTrue(RISOTTO in result && LEMON_TART in result)
    }

    @Test
    fun `vegetarian filter also keeps vegan recipes without a vegetarian tag`() = runTest {
        assertEquals(
            listOf(RISOTTO, CURRY, LEMON_TART, STOCK),
            search(SearchQuery(vegetarianOnly = true)),
        )
    }

    @Test
    fun `vegetarian filter off does not filter`() = runTest {
        assertEquals(ALL, search(SearchQuery(vegetarianOnly = false)))
    }

    // Servings: optional min/max range, inclusive

    @Test
    fun `min servings keeps recipes serving at least that many`() = runTest {
        assertEquals(
            listOf(RISOTTO, CONGEE, ROAST_CHICKEN, LEMON_TART),
            search(SearchQuery(minServings = 4)),
        )
    }

    @Test
    fun `max servings keeps recipes serving at most that many`() = runTest {
        assertEquals(listOf(CURRY, STOCK), search(SearchQuery(maxServings = 2)))
    }

    @Test
    fun `min and max servings form an inclusive range`() = runTest {
        assertEquals(
            listOf(RISOTTO, CONGEE, ROAST_CHICKEN),
            search(SearchQuery(minServings = 3, maxServings = 6)),
        )
    }

    // Include / exclude ingredients

    @Test
    fun `include matches part of an ingredient name ignoring case`() = runTest {
        assertEquals(
            listOf(CONGEE, ROAST_CHICKEN),
            search(SearchQuery(includeIngredients = setOf("Chicken"))),
        )
    }

    @Test
    fun `include several ingredients requires all of them`() = runTest {
        assertEquals(
            listOf(ROAST_CHICKEN),
            search(SearchQuery(includeIngredients = setOf("garlic", "lemon"))),
        )
    }

    @Test
    fun `exclude removes recipes containing the ingredient`() = runTest {
        assertEquals(
            listOf(RISOTTO, CURRY, CONGEE, STOCK),
            search(SearchQuery(excludeIngredients = setOf("butter"))),
        )
    }

    @Test
    fun `exclude matches part of an ingredient name`() = runTest {
        assertEquals(
            listOf(RISOTTO, CURRY, LEMON_TART, STOCK),
            search(SearchQuery(excludeIngredients = setOf("chicken"))),
        )
    }

    @Test
    fun `exclude wins over include`() = runTest {
        assertEquals(
            emptyList<String>(),
            search(
                SearchQuery(
                    includeIngredients = setOf("garlic"),
                    excludeIngredients = setOf("garlic"),
                ),
            ),
        )
    }

    @Test
    fun `blank ingredient names are ignored`() = runTest {
        assertEquals(
            ALL,
            search(SearchQuery(includeIngredients = setOf(" "), excludeIngredients = setOf(""))),
        )
    }

    // Instructions

    @Test
    fun `instructions text matches any step ignoring case`() = runTest {
        assertEquals(
            listOf(ROAST_CHICKEN, LEMON_TART),
            search(SearchQuery(instructionsText = "OVEN")),
        )
    }

    @Test
    fun `free text and instructions text search their own fields only`() = runTest {
        assertEquals(emptyList<String>(), search(SearchQuery(text = "oven")))
        assertEquals(emptyList<String>(), search(SearchQuery(instructionsText = "porridge")))
    }

    // Accents: every text field ignores them, in the query and in the data.
    // Letters that are not a letter plus an accent (ø, æ, ß) are out of scope.

    private suspend fun TestScope.searchAccented(query: SearchQuery): List<String> =
        api(ACCENTED_FIXTURE).searchRecipes(query).map { it.id }

    @Test
    fun `text without accents matches accented text`() = runTest {
        assertEquals(listOf(LASAGNE), searchAccented(SearchQuery(text = "bechamel")))
    }

    @Test
    fun `accented text matches text without accents`() = runTest {
        assertEquals(listOf(POPPERS), searchAccented(SearchQuery(text = "jalapeño")))
    }

    @Test
    fun `accents and case are ignored together`() = runTest {
        assertEquals(listOf(LASAGNE), searchAccented(SearchQuery(text = "BÉCHAMEL")))
    }

    @Test
    fun `include ignores accents in ingredient names`() = runTest {
        assertEquals(
            listOf(LASAGNE),
            searchAccented(SearchQuery(includeIngredients = setOf("creme fraiche"))),
        )
    }

    @Test
    fun `exclude ignores accents in ingredient names`() = runTest {
        assertEquals(
            listOf(POPPERS, ACAI, PINA),
            searchAccented(SearchQuery(excludeIngredients = setOf("creme fraiche"))),
        )
    }

    @Test
    fun `instructions text ignores accents`() = runTest {
        assertEquals(listOf(LASAGNE), searchAccented(SearchQuery(instructionsText = "ragu")))
    }

    @Test
    fun `cedilla and tilde are ignored like other accents`() = runTest {
        assertEquals(listOf(ACAI), searchAccented(SearchQuery(text = "acai")))
        assertEquals(listOf(PINA), searchAccented(SearchQuery(text = "pina")))
    }

    // Combining filters and edge cases

    @Test
    fun `all filters must match together`() = runTest {
        val query = SearchQuery(
            vegetarianOnly = true,
            maxServings = 4,
            includeIngredients = setOf("garlic"),
        )
        assertEquals(listOf(RISOTTO, CURRY), search(query))
        assertEquals(listOf(CURRY), search(query.copy(text = "curry")))
    }

    @Test
    fun `no match returns an empty list`() = runTest {
        assertEquals(emptyList<String>(), search(SearchQuery(text = "xyz")))
    }

    @Test
    fun `getRecipe returns the recipe with that id`() = runTest {
        val recipe = api().getRecipe(CONGEE)
        assertEquals("Chicken Congee", recipe.title)
    }

    @Test
    fun `getRecipe with an unknown id throws RecipeNotFoundException`() = runTest {
        val error = runCatching { api().getRecipe("missing") }.exceptionOrNull()
        assertTrue(error is RecipeNotFoundException)
    }

    @Test
    fun `malformed JSON throws SerializationException`() = runTest {
        val error = runCatching { api(json = "{ not json").searchRecipes(SearchQuery()) }
            .exceptionOrNull()
        assertTrue(error is SerializationException)
    }

    @Test
    fun `a malformed recipe is skipped and the others are returned`() = runTest {
        val json = """
            {
              "recipes": [
                { "id": "ok", "title": "Valid", "description": "Fine.", "servings": 2 },
                { "id": "no-servings", "title": "Broken", "description": "No servings." },
                { "id": "no-description", "title": "Broken", "servings": 2 },
                "not a recipe"
              ]
            }
        """.trimIndent()

        assertEquals(listOf("ok"), api(json).searchRecipes(SearchQuery()).map { it.id })
    }

    @Test
    fun `a response without a recipes list throws SerializationException`() = runTest {
        for (document in listOf("""{ "items": [] }""", "[]")) {
            val error = runCatching { api(json = document).searchRecipes(SearchQuery()) }
                .exceptionOrNull()
            assertTrue(error is SerializationException)
        }
    }

    @Test
    fun `the JSON is loaded and parsed once across calls`() = runTest {
        var loads = 0
        val api = FakeRecipeApi(
            loadJson = { loads++; FIXTURE },
            ioDispatcher = StandardTestDispatcher(testScheduler),
        )

        api.searchRecipes(SearchQuery())
        api.searchRecipes(SearchQuery(text = "rice"))
        api.getRecipe(CONGEE)

        assertEquals(1, loads)
    }

    @Test
    fun `a failed load is retried on the next call`() = runTest {
        var loads = 0
        val api = FakeRecipeApi(
            loadJson = { if (loads++ == 0) "{ not json" else FIXTURE },
            ioDispatcher = StandardTestDispatcher(testScheduler),
        )

        runCatching { api.searchRecipes(SearchQuery()) }

        assertEquals(ALL, api.searchRecipes(SearchQuery()).map { it.id })
    }

    @Test
    fun `every call waits for the simulated latency`() = runTest {
        val api = FakeRecipeApi(
            loadJson = { FIXTURE },
            ioDispatcher = StandardTestDispatcher(testScheduler),
            latency = 300.milliseconds,
        )

        api.searchRecipes(SearchQuery())
        api.getRecipe(CONGEE)

        assertEquals(600L, testScheduler.currentTime)
    }

    private companion object {
        const val RISOTTO = "risotto"
        const val CURRY = "curry"
        const val CONGEE = "congee"
        const val ROAST_CHICKEN = "roast-chicken"
        const val LEMON_TART = "lemon-tart"
        const val STOCK = "stock"
        val ALL = listOf(RISOTTO, CURRY, CONGEE, ROAST_CHICKEN, LEMON_TART, STOCK)

        const val LASAGNE = "lasagne"
        const val POPPERS = "poppers"
        const val ACAI = "acai"
        const val PINA = "pina"

        val ACCENTED_FIXTURE = """
            {
              "recipes": [
                {
                  "id": "lasagne", "title": "Lasagne",
                  "description": "Layers of ragù and béchamel.", "servings": 6,
                  "ingredients": [{ "name": "crème fraîche" }, { "name": "pasta sheets" }],
                  "instructions": ["Spoon the ragù over the pasta."]
                },
                {
                  "id": "poppers", "title": "Jalapeno Poppers",
                  "description": "Stuffed chillies.", "servings": 4,
                  "ingredients": [{ "name": "cream cheese" }],
                  "instructions": ["Bake until golden."]
                },
                {
                  "id": "acai", "title": "Açaí Bowl",
                  "description": "Frozen berries with granola.", "servings": 1,
                  "ingredients": [{ "name": "berries" }],
                  "instructions": ["Blend and top."]
                },
                {
                  "id": "pina", "title": "Piña Colada",
                  "description": "Pineapple and coconut.", "servings": 2,
                  "ingredients": [{ "name": "pineapple" }],
                  "instructions": ["Shake with ice."]
                }
              ]
            }
        """.trimIndent()

        val FIXTURE = """
            {
              "recipes": [
                {
                  "id": "risotto", "title": "Mushroom Risotto",
                  "description": "Creamy rice with mushrooms.", "servings": 4,
                  "dietaryAttributes": ["vegetarian", "gluten_free"],
                  "ingredients": [
                    { "name": "arborio rice" }, { "name": "mushrooms" },
                    { "name": "parmesan" }, { "name": "garlic" }
                  ],
                  "instructions": ["Toast the rice.", "Add stock slowly and stir."]
                },
                {
                  "id": "curry", "title": "Chickpea Curry",
                  "description": "Spiced chickpeas in a tomato sauce.", "servings": 2,
                  "dietaryAttributes": ["vegan"],
                  "ingredients": [
                    { "name": "chickpeas" }, { "name": "tomato" },
                    { "name": "garlic" }, { "name": "ginger" }
                  ],
                  "instructions": ["Fry the spices.", "Simmer for 20 minutes."]
                },
                {
                  "id": "congee", "title": "Chicken Congee",
                  "description": "Rice porridge with poached chicken.", "servings": 6,
                  "dietaryAttributes": [],
                  "ingredients": [
                    { "name": "jasmine rice" }, { "name": "chicken breast" }, { "name": "ginger" }
                  ],
                  "instructions": ["Simmer the rice in stock.", "Poach the chicken."]
                },
                {
                  "id": "roast-chicken", "title": "Roast Chicken",
                  "description": "Whole chicken roasted with lemon.", "servings": 4,
                  "dietaryAttributes": ["gluten_free"],
                  "ingredients": [
                    { "name": "chicken" }, { "name": "lemon" },
                    { "name": "garlic" }, { "name": "butter" }
                  ],
                  "instructions": ["Heat the oven to 200°C.", "Roast for 90 minutes."]
                },
                {
                  "id": "lemon-tart", "title": "Lemon Tart",
                  "description": "Sharp lemon curd in a crisp pastry case.", "servings": 8,
                  "dietaryAttributes": ["Vegetarian"],
                  "ingredients": [
                    { "name": "plain flour" }, { "name": "butter" },
                    { "name": "lemon" }, { "name": "egg" }
                  ],
                  "instructions": ["Bake the pastry in the oven.", "Fill with lemon curd."]
                },
                {
                  "id": "stock", "title": "Vegetable Stock",
                  "description": "A base for soups.", "servings": 1,
                  "dietaryAttributes": ["vegan"],
                  "ingredients": [{ "name": "carrot" }, { "name": "onion" }, { "name": "celery" }],
                  "instructions": ["Simmer everything for an hour."]
                }
              ]
            }
        """.trimIndent()
    }
}
