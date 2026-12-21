package com.lcoelho.recime.model

data class Recipe(
    val id: String,
    val title: String,
    val description: String,
    val servings: Int,
    val imageUrl: String?,
    val dietaryAttributes: Set<DietaryAttribute>,
    val ingredients: List<Ingredient>,
    val instructions: List<String>,
)

data class Ingredient(
    val name: String,
    val quantity: Double?,
    val unit: String?,
)

enum class DietaryAttribute { VEGETARIAN, VEGAN, GLUTEN_FREE, DAIRY_FREE }
