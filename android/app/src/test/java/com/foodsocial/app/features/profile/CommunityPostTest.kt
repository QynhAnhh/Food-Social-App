package com.foodsocial.app.features.profile

import com.foodsocial.app.features.feed.CookingPost
import com.foodsocial.app.features.feed.byAuthors
import org.junit.Assert.assertEquals
import org.junit.Test

class CommunityPostTest {
    @Test
    fun followUsesPostAuthorIndependentlyOfOriginalRecipe() {
        val recipeId = "recipe-by-an"
        val resultByMinh = CookingPost("post-minh", "sample-minh", recipeId, "Bữa tối", null, 1)
        val resultByAn = CookingPost("post-an", "sample-an", recipeId, "", null, 2)
        val posts = listOf(resultByMinh, resultByAn)
        assertEquals(listOf(resultByMinh), posts.byAuthors(setOf("sample-minh")))
        assertEquals(emptyList<CookingPost>(), posts.byAuthors(emptySet()))
        assertEquals(recipeId, posts.byAuthors(setOf("sample-minh")).single().recipeId)
    }
}
