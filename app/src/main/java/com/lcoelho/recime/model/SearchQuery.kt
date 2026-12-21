package com.lcoelho.recime.model

/**
 * Search filters, shaped like the query parameters of a recipe search endpoint.
 * Every field is optional; the defaults mean "no filter".
 */
data class SearchQuery(
    val text: String = "",
    val vegetarianOnly: Boolean = false,
    val minServings: Int? = null,
    val maxServings: Int? = null,
    val includeIngredients: Set<String> = emptySet(),
    val excludeIngredients: Set<String> = emptySet(),
    val instructionsText: String = "",
)
