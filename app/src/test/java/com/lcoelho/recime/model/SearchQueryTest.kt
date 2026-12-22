package com.lcoelho.recime.model

import org.junit.Assert.assertEquals
import org.junit.Test

class SearchQueryTest {

    @Test
    fun `no filters count as zero`() {
        assertEquals(0, SearchQuery().activeFilterCount)
    }

    @Test
    fun `search text is not a filter`() {
        assertEquals(0, SearchQuery(text = "curry").activeFilterCount)
    }

    @Test
    fun `a servings range counts once, whichever bounds are set`() {
        assertEquals(1, SearchQuery(minServings = 2).activeFilterCount)
        assertEquals(1, SearchQuery(maxServings = 4).activeFilterCount)
        assertEquals(1, SearchQuery(minServings = 2, maxServings = 4).activeFilterCount)
    }

    @Test
    fun `each ingredient counts on its own`() {
        val query = SearchQuery(
            includeIngredients = setOf("garlic", "onion"),
            excludeIngredients = setOf("mushroom"),
        )
        assertEquals(3, query.activeFilterCount)
    }

    @Test
    fun `blank instructions text is not a filter`() {
        assertEquals(0, SearchQuery(instructionsText = "  ").activeFilterCount)
        assertEquals(1, SearchQuery(instructionsText = "oven").activeFilterCount)
    }

    @Test
    fun `every kind of filter adds up`() {
        val query = SearchQuery(
            text = "soup",
            vegetarianOnly = true,
            minServings = 2,
            includeIngredients = setOf("garlic"),
            excludeIngredients = setOf("mushroom"),
            instructionsText = "blender",
        )
        assertEquals(5, query.activeFilterCount)
    }
}
