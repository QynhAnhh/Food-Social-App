package com.foodsocial.app.features.feed

import com.foodsocial.app.domain.model.Recipe
import com.foodsocial.app.domain.model.RecipeDifficulty

internal enum class HomeRecipeSection(val title: String) {
    Recommended("Món ăn đề xuất"),
    Popular("Món Việt phổ biến"),
    Easy("Món dễ nấu"),
    Quick("Món dưới 30 phút"),
    Discover("Khám phá thêm");

    fun titleFor(following: Boolean): String = if (following && this == Recommended) "Món từ người đang theo dõi" else title

    fun recipesFrom(recipes: List<Recipe>, followedAuthors: Set<String>?): List<Recipe> {
        val feed = if (followedAuthors != null) {
            recipes.filter { it.isPublic && it.authorId in followedAuthors }.sortedByDescending { it.createdAt }
        } else recipes
        return when (this) {
            Recommended -> feed
            Popular -> feed.filter { it.id in popularIds }
            Easy -> feed.filter { it.difficulty == RecipeDifficulty.Easy }
            Quick -> feed.filter { it.minutes < 30 }.sortedBy { it.minutes }
            Discover -> feed.asReversed()
        }
    }
}

private val popularIds = setOf(
    "sour-fish-soup", "water-spinach-garlic", "fried-spring-rolls", "braised-pork-eggs",
    "boiled-chicken", "homestyle-beef-pho", "sticky-rice-mung-bean", "sweet-sour-ribs",
    "banana-coconut-dessert", "green-papaya-salad",
)
