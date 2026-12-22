package com.lcoelho.recime.ui.recipedetail

import com.lcoelho.recime.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QuantityFormatTest {

    @Test
    fun `whole numbers drop the decimals`() {
        assertEquals("400 g", formatQuantity(400.0, "g"))
        assertEquals("2 tbsp", formatQuantity(2.0, "tbsp"))
    }

    @Test
    fun `no unit shows the number alone`() {
        assertEquals("2", formatQuantity(2.0, null))
    }

    @Test
    fun `spoons and counted items use fractions`() {
        assertEquals("½ tsp", formatQuantity(0.5, "tsp"))
        assertEquals("¼", formatQuantity(0.25, null))
        assertEquals("¾ tbsp", formatQuantity(0.75, "tbsp"))
        assertEquals("⅓ tsp", formatQuantity(1.0 / 3, "tsp"))
        assertEquals("⅔", formatQuantity(2.0 / 3, null))
    }

    @Test
    fun `a whole part joins its fraction`() {
        assertEquals("1½", formatQuantity(1.5, null))
        assertEquals("2¼ tbsp", formatQuantity(2.25, "tbsp"))
    }

    @Test
    fun `thirds written with two decimals still read as fractions`() {
        assertEquals("⅓ cup", formatQuantity(0.33, "cup"))
        assertEquals("⅔ tsp", formatQuantity(0.67, "tsp"))
        assertEquals("1⅓", formatQuantity(1.33, null))
    }

    @Test
    fun `metric units keep decimals`() {
        assertEquals("1.5 l", formatQuantity(1.5, "l"))
        assertEquals("0.5 ml", formatQuantity(0.5, "ml"))
        assertEquals("0.25 kg", formatQuantity(0.25, "kg"))
        assertEquals("2.5 G", formatQuantity(2.5, "G"))
    }

    @Test
    fun `a value with no common fraction keeps up to two decimals`() {
        assertEquals("0.3 tsp", formatQuantity(0.3, "tsp"))
        assertEquals("1.13", formatQuantity(1.125, null))
    }

    @Test
    fun `a missing quantity means to taste`() {
        assertNull(formatQuantity(null, null))
        assertNull(formatQuantity(null, "g"))
    }

    @Test
    fun `spoon and metric units have a spoken form, whatever their case`() {
        assertEquals(R.plurals.unit_teaspoon, spokenUnit("tsp"))
        assertEquals(R.plurals.unit_tablespoon, spokenUnit("TBSP"))
        assertEquals(R.plurals.unit_gram, spokenUnit("g"))
        assertEquals(R.plurals.unit_kilogram, spokenUnit("kg"))
        assertEquals(R.plurals.unit_milliliter, spokenUnit("ml"))
        assertEquals(R.plurals.unit_liter, spokenUnit("l"))
    }

    @Test
    fun `units that read as written have no spoken form`() {
        assertNull(spokenUnit("cloves"))
        assertNull(spokenUnit(null))
    }
}
