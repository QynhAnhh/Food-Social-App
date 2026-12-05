package com.foodsocial.app.features.profile

import com.foodsocial.app.data.local.sampleRecipes
import org.junit.Assert.*
import org.junit.Test

class PublicCookTest {
    @Test
    fun fixturesHaveDistinctAuthorsAndPrivateRecipesAreExcluded() {
        assertEquals(3, sampleCooks.map { it.id }.distinct().size)
        assertEquals(sampleCooks.map { it.id }.toSet(), sampleRecipes.mapNotNull { it.authorId }.toSet())
        sampleCooks.forEach { cook ->
            val recipes = publishedRecipes(sampleRecipes, cook.id)
            assertTrue(recipes.isNotEmpty())
            assertTrue(recipes.all { it.authorId == cook.id })
            assertTrue(publishedRecipes(listOf(recipes.first().copy(isPublic = false)), cook.id).isEmpty())
        }
    }

    @Test
    fun followingIsReversibleAndRejectsGuestsAndSelf() {
        val empty = emptySet<String>()
        assertEquals(empty, toggleFollow(empty, null, "sample-an"))
        assertEquals(empty, toggleFollow(empty, "sample-an", "sample-an"))
        val followed = toggleFollow(empty, "viewer", "sample-an")
        assertEquals(setOf("sample-an"), followed)
        assertEquals(empty, toggleFollow(followed, "viewer", "sample-an"))
    }
}
