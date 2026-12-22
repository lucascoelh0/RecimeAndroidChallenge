package com.lcoelho.recime.ui.navigation

import com.lcoelho.recime.ui.recipedetail.RECIPE_ID_ARG
import kotlinx.serialization.ExperimentalSerializationApi
import org.junit.Assert.assertEquals
import org.junit.Test

class RecipeDetailRouteTest {

    /**
     * The detail ViewModel reads the id from SavedStateHandle by key. Navigation stores
     * it under the route property's serial name, so renaming the property must fail here
     * instead of crashing the screen at runtime.
     */
    @OptIn(ExperimentalSerializationApi::class)
    @Test
    fun `the route stores the id under the key the ViewModel reads`() {
        val descriptor = RecipeDetailRoute.serializer().descriptor

        assertEquals(1, descriptor.elementsCount)
        assertEquals(RECIPE_ID_ARG, descriptor.getElementName(0))
    }
}
