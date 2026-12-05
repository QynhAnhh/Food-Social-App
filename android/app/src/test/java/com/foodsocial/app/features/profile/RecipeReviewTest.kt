package com.foodsocial.app.features.profile

import com.foodsocial.app.data.local.sampleRecipes
import com.foodsocial.app.features.recipe_detail.RecipeInteractions
import org.junit.Assert.*
import org.junit.Test

class RecipeReviewTest {
    @Test
    fun reviewUpdateKeepsOneEntryAndReplacesAttachments() {
        val interactions = RecipeInteractions()
        val recipe = sampleRecipes.first().copy(rating = null, ratingCount = 0, averageRating = null)
        assertTrue(interactions.submitReview(recipe.id, "a", 4, "", listOf("file:a")))
        assertTrue(interactions.submitReview(recipe.id, "b", 2, "Ổn"))
        assertTrue(interactions.submitReview(recipe.id, "a", 5, "Tốt", listOf("file:b", "file:c")))
        assertEquals(2, interactions.reviewed(recipe).ratingCount)
        assertEquals(3.5, interactions.reviewed(recipe).averageRating!!, 0.001)
        assertEquals(listOf("file:b", "file:c"), interactions.review(recipe.id, "a")?.photos)
        assertEquals(emptyList<String>(), interactions.review(recipe.id, "b")?.photos)
        assertTrue(interactions.submitReview(recipe.id, "a", 5, "Tốt"))
        assertEquals(emptyList<String>(), interactions.review(recipe.id, "a")?.photos)
    }

    @Test
    fun invalidStarsGuestAndTooManyPhotosAreRejected() {
        val interactions = RecipeInteractions()
        assertFalse(interactions.submitReview("recipe", "", 5, ""))
        assertFalse(interactions.submitReview("recipe", "a", 0, ""))
        assertFalse(interactions.submitReview("recipe", "a", 5, "", listOf("1", "2", "3", "4")))
        assertFalse(interactions.submitReview("recipe", "a", 5, "", listOf("1", "1")))
        assertTrue(interactions.reviewsFor("recipe").isEmpty())
    }
}
