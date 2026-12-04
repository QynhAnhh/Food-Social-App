package com.foodsocial.app.domain.model

import java.text.Normalizer
import java.util.Locale

internal data class RecipeIngredient(
    val name: String,
    val amount: String,
    val fridgeNames: List<String> = listOf(name),
    val catalogId: Int? = null,
    val note: String? = null,
)

internal enum class DietaryRegime(val id: Int, val label: String) {
    EatClean(1, "Eat Clean"),
    Keto(2, "Keto (Ketogenic)"),
    Vegetarian(3, "Ăn chay"),
    LowCarb(4, "Low-Carb"),
    Vegan(5, "Thuần chay"),
}

internal enum class CatalogRecipeCategory(val id: Int, val slug: String, val label: String) {
    Main(1, "bua-chinh", "Bữa chính"),
    Dessert(2, "mon-trang-mieng", "Món tráng miệng"),
    Bakery(3, "cac-loai-banh", "Các loại bánh"),
}

internal data class RecipeStepMedia(
    val image: Int? = null,
    val timerSeconds: Int? = null,
    val note: String? = null,
    val localPhotoUri: String? = null,
    val imageUrl: String? = null,
)

internal enum class RecipeStatus {
    PUBLISHED,
    DRAFT,
    HIDDEN,
}

internal data class Recipe(
    val id: String,
    val title: String,
    val image: Int? = null,
    val author: String,
    val rating: String? = null,
    val minutes: Int,
    val servings: Int,
    val ingredients: List<RecipeIngredient>,
    val steps: List<String>,
    val followedAuthor: Boolean = false,
    val description: String = "",
    val dietaryRegimes: Set<DietaryRegime> = emptySet(),
    val stepMedia: Map<Int, RecipeStepMedia> = emptyMap(),
    val ratingCount: Int = 0,
    val averageRating: Double? = rating?.replace(',', '.')?.toDoubleOrNull(),
    val createdAt: Long = 0L,
    val catalogCategory: CatalogRecipeCategory = CatalogRecipeCategory.Main,
    val authorId: String? = null,
    val isPublic: Boolean = true,
    val status: RecipeStatus = if (isPublic) RecipeStatus.PUBLISHED else RecipeStatus.DRAFT,
    val thumbnailUrl: String? = null,
    val localPhotoUri: String? = null,
) {
    val effectiveStatus: RecipeStatus
        get() = when {
            status == RecipeStatus.HIDDEN -> RecipeStatus.HIDDEN
            status == RecipeStatus.DRAFT || !isPublic -> RecipeStatus.DRAFT
            else -> RecipeStatus.PUBLISHED
        }

    fun matchesQuery(query: String): Boolean {
        val target = searchableText(query.trim())
        return searchableText(title).contains(target) || searchableText(description).contains(target) ||
            ingredients.any { searchableText(it.name).contains(target) }
    }
}

private val accentMarks = Regex("\\p{M}+")

internal fun searchableText(value: String): String =
    Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
        .replace(accentMarks, "")
        .replace('đ', 'd')
