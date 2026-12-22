package com.lcoelho.recime.ui.recipedetail

import com.lcoelho.recime.R
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.math.floor

/** Units measured with decimals; spoons and counted items read better as fractions. */
private val METRIC_UNITS = setOf("g", "kg", "ml", "l")

private val FRACTIONS = listOf(
    1.0 / 4 to "¼",
    1.0 / 3 to "⅓",
    1.0 / 2 to "½",
    2.0 / 3 to "⅔",
    3.0 / 4 to "¾",
)

/**
 * "400 g", "½ tsp", "1½", "1.5 l". Returns null when there is no quantity, which the
 * screen shows as "to taste".
 */
internal fun formatQuantity(quantity: Double?, unit: String?): String? {
    if (quantity == null) return null
    val number = if (unit?.lowercase() in METRIC_UNITS) decimal(quantity) else fraction(quantity)
    return if (unit == null) number else "$number $unit"
}

private fun fraction(value: Double): String {
    val whole = floor(value)
    val part = FRACTIONS.firstOrNull { abs(value - whole - it.first) < 0.01 }?.second
        ?: return decimal(value)
    return if (whole == 0.0) part else "${whole.toLong()}$part"
}

private fun decimal(value: Double): String =
    value.toBigDecimal().setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()

/**
 * The plural resource that spells out [unit] for TalkBack, or null when the unit
 * reads fine as written ("cloves", "slices") or is unknown.
 */
internal fun spokenUnit(unit: String?): Int? = when (unit?.lowercase()) {
    "tsp" -> R.plurals.unit_teaspoon
    "tbsp" -> R.plurals.unit_tablespoon
    "g" -> R.plurals.unit_gram
    "kg" -> R.plurals.unit_kilogram
    "ml" -> R.plurals.unit_milliliter
    "l" -> R.plurals.unit_liter
    else -> null
}

