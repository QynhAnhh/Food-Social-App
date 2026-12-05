package com.foodsocial.app.features.recipe_detail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.foodsocial.app.domain.model.Recipe
import java.util.Locale
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

internal data class RecipeReview(
    val account: String,
    val stars: Int,
    val comment: String?,
    val createdAt: Long,
    val photos: List<String> = emptyList(),
    val displayName: String? = null,
    val avatarUri: String? = null,
)

internal const val MaxReviewPhotos = 3

internal class RecipeInteractions(private val prefs: SharedPreferences? = null) {
    private var reviews by mutableStateOf(load())

    fun review(recipeId: String, account: String): RecipeReview? = reviews[recipeId to account]

    fun submitReview(recipeId: String, account: String, stars: Int, comment: String, photos: List<String> = emptyList(),
        displayName: String? = null, avatarUri: String? = null): Boolean {
        val text = comment.trim()
        if (stars !in 1..5 || text.length > 1000 || account.isBlank() || photos.size > MaxReviewPhotos || photos.distinct().size != photos.size) return false
        val key = recipeId to account
        val createdAt = reviews[key]?.createdAt ?: System.currentTimeMillis()
        reviews = reviews + (key to RecipeReview(account, stars, text.ifBlank { null }, createdAt, photos.toList(), displayName, avatarUri))
        persist()
        return true
    }

    fun removeRecipe(recipeId: String) {
        reviews = reviews.filterKeys { it.first != recipeId }
        persist()
    }

    fun reviewsFor(recipeId: String): List<RecipeReview> =
        reviews.filterKeys { it.first == recipeId }.values.sortedByDescending { it.createdAt }

    private fun load(): Map<Pair<String, String>, RecipeReview> {
        val raw = prefs?.getString("reviews", null) ?: return emptyMap()
        val items = runCatching { JSONArray(raw) }.getOrNull() ?: return emptyMap()
        return buildMap {
            for (index in 0 until items.length()) {
                val item = items.optJSONObject(index) ?: continue
                val account = item.optString("account")
                val recipe = item.optString("recipe")
                val stars = item.optInt("stars")
                if (recipe.isBlank() || account.isBlank() || stars !in 1..5) continue
                val photos = item.optJSONArray("photos")
                put(recipe to account, RecipeReview(account, stars,
                    item.optString("comment").ifBlank { null }, item.optLong("time"),
                    List(photos?.length() ?: 0) { photos!!.optString(it) }.filter(String::isNotBlank).take(MaxReviewPhotos),
                    item.optString("name").ifBlank { null }, item.optString("avatar").ifBlank { null }))
            }
        }
    }

    private fun persist() {
        val store = prefs ?: return
        val items = JSONArray(reviews.map { (key, review) ->
            JSONObject().put("recipe", key.first).put("account", review.account)
                .put("stars", review.stars).put("comment", review.comment).put("time", review.createdAt)
                .put("photos", JSONArray(review.photos)).put("name", review.displayName).put("avatar", review.avatarUri)
        })
        store.edit().putString("reviews", items.toString()).apply()
    }

    fun reviewed(recipe: Recipe): Recipe {
        val entries = reviewsFor(recipe.id)
        if (entries.isEmpty()) return recipe
        val count = recipe.ratingCount + entries.size
        val average = ((recipe.averageRating ?: 0.0) * recipe.ratingCount + entries.sumOf { it.stars }) / count
        return recipe.copy(rating = String.format(Locale.ROOT, "%.2f", average), ratingCount = count, averageRating = average)
    }
}
