package com.foodsocial.app.features.phase2

import com.foodsocial.app.core.media.recipeThumbnailUri
import com.foodsocial.app.data.local.sampleRecipes
import org.junit.Assert.*
import org.junit.Test

class RecipeImagesTest {
    @Test
    fun everySampleHasItsOwnBundledFallback() {
        assertEquals(45, sampleRecipes.size)
        assertTrue(sampleRecipes.all { it.image != null && it.thumbnailUrl == null })
        assertEquals(sampleRecipes.size, sampleRecipes.map { it.image }.distinct().size)
    }

    @Test
    fun onlyValidHttpsThumbnailsAreAccepted() {
        assertNotNull(recipeThumbnailUri(" https://images.example.org/recipe.webp "))
        listOf(null, "", "http://example.org/a", "https:///a", "file:///tmp/a",
            "https://user@example.org/a", "https://example.org:8080/a", "https://exa mple.org/a"
        ).forEach { assertNull(it, recipeThumbnailUri(it)) }
    }
}
