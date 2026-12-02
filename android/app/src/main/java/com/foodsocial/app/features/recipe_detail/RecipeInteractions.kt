package com.foodsocial.app.features.recipe_detail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.foodsocial.app.domain.model.Recipe
import java.util.Locale

internal data class RecipeReview(
    val account: String,
    val stars: Int,
    val comment: String?,
    val createdAt: Long,
)

internal class RecipeInteractions {
    private var reviews by mutableStateOf(emptyMap<Pair<String, String>, RecipeReview>())

    fun review(recipeId: String, account: String): RecipeReview? = reviews[recipeId to account]

    fun submitReview(recipeId: String, account: String, stars: Int, comment: String): Boolean {
        val text = comment.trim()
        if (stars !in 1..5 || text.length > 1000) return false
        val key = recipeId to account
        val createdAt = reviews[key]?.createdAt ?: System.currentTimeMillis()
        reviews = reviews + (key to RecipeReview(account, stars, text.ifBlank { null }, createdAt))
        return true
    }

    fun removeRecipe(recipeId: String) {
        reviews = reviews.filterKeys { it.first != recipeId }
    }

    fun reviewsFor(recipeId: String): List<RecipeReview> =
        reviews.filterKeys { it.first == recipeId }.values.sortedByDescending { it.createdAt }

    fun reviewed(recipe: Recipe): Recipe {
        val entries = reviewsFor(recipe.id)
        if (entries.isEmpty()) return recipe
        val count = recipe.ratingCount + entries.size
        val average = ((recipe.averageRating ?: 0.0) * recipe.ratingCount + entries.sumOf { it.stars }) / count
        return recipe.copy(rating = String.format(Locale.ROOT, "%.2f", average), ratingCount = count, averageRating = average)
    }
}
