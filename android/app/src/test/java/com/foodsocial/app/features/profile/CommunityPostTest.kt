package com.foodsocial.app.features.profile

import com.foodsocial.app.features.feed.CookingPost
import com.foodsocial.app.features.feed.recipeShares
import org.junit.Assert.assertEquals
import org.junit.Test

class CommunityPostTest {
    @Test
    fun onlyExplicitRecipeSharesAreExposedKeepingOriginalRecipeId() {
        val recipeId = "tomato-eggs"
        val old = CookingPost("post-minh", "sample-minh", recipeId, "Bữa tối", null, 1)
        val draft = CookingPost("post-an", "sample-an", recipeId, "", null, 2, recipeShare = true, draft = true)
        assertEquals(listOf(draft), listOf(old, draft).recipeShares())
        assertEquals(recipeId, draft.recipeId)
        assertEquals("sample-an", draft.authorId)
    }
}
