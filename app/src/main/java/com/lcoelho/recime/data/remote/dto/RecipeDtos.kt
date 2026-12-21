package com.lcoelho.recime.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class RecipesResponseDto(
    val recipes: List<RecipeDto> = emptyList(),
)

@Serializable
data class RecipeDto(
    val id: String,
    val title: String,
    val description: String = "",
    val servings: Int,
    val imageUrl: String? = null,
    val dietaryAttributes: List<String> = emptyList(),
    val ingredients: List<IngredientDto> = emptyList(),
    val instructions: List<String> = emptyList(),
)

@Serializable
data class IngredientDto(
    val name: String,
    val quantity: Double? = null,
    val unit: String? = null,
)
