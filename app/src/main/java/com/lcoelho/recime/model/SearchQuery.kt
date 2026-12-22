package com.lcoelho.recime.model

import kotlinx.serialization.Serializable

/**
 * Search filters, shaped like the query parameters of a recipe search endpoint.
 * Every field is optional; the defaults mean "no filter". Serializable so the list
 * screen can keep it in its saved state.
 */
@Serializable
data class SearchQuery(
    val text: String = "",
    val vegetarianOnly: Boolean = false,
    val minServings: Int? = null,
    val maxServings: Int? = null,
    val includeIngredients: Set<String> = emptySet(),
    val excludeIngredients: Set<String> = emptySet(),
    val instructionsText: String = "",
) {
    /**
     * How many filters are set besides the search text: the servings range counts
     * once, each ingredient counts on its own.
     */
    val activeFilterCount: Int
        get() = listOf(
            vegetarianOnly,
            minServings != null || maxServings != null,
            instructionsText.isNotBlank(),
        ).count { it } + includeIngredients.size + excludeIngredients.size
}
