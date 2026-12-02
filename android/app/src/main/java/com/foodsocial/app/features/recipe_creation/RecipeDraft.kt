package com.foodsocial.app.features.recipe_creation

import com.foodsocial.app.domain.model.Recipe
import com.foodsocial.app.domain.model.RecipeCategory
import com.foodsocial.app.domain.model.RecipeDifficulty
import com.foodsocial.app.domain.model.RecipeIngredient
import com.foodsocial.app.domain.model.DietaryRegime
import com.foodsocial.app.domain.model.CatalogRecipeCategory
import com.foodsocial.app.domain.model.defaultCatalogCategory
import com.foodsocial.app.domain.model.RecipeStepMedia
import com.foodsocial.app.domain.model.ingredientKey
import com.foodsocial.app.domain.model.toShoppingItem
import com.foodsocial.app.data.local.sampleIngredients

internal data class StepMediaDraft(val image: Int? = null, val timer: String = "") {
    val seconds: Int? get() = timer.trim().toIntOrNull()?.takeIf { it > 0 }
    val isValid: Boolean get() = timer.isBlank() || seconds != null
}

internal data class RecipeDraft(
    val title: String = "",
    val category: RecipeCategory = RecipeCategory.Family,
    val minutes: String = "",
    val servings: String = "",
    val difficulty: RecipeDifficulty = RecipeDifficulty.Easy,
    val image: Int? = null,
    val ingredients: List<RecipeIngredient> = emptyList(),
    val steps: List<String> = emptyList(),
    val description: String = "",
    val dietaryRegimes: Set<DietaryRegime> = emptySet(),
    val stepMedia: Map<Int, StepMediaDraft> = emptyMap(),
    val catalogCategory: CatalogRecipeCategory? = null,
) {
    val isDirty: Boolean get() = this != RecipeDraft()
    val validMinutes: Int? get() = minutes.trim().toIntOrNull()?.takeIf { it in 1..1440 }
    val validServings: Int? get() = servings.trim().toIntOrNull()?.takeIf { it in 1..100 }
    val validIngredients: Boolean get() = ingredients.isNotEmpty() && ingredients.all {
        it.name.isNotBlank() && it.toShoppingItem().quantity != null
    } && ingredients.distinctBy { ingredientKey(it.name) }.size == ingredients.size
    val validSteps: Boolean get() = steps.isNotEmpty() && steps.all(String::isNotBlank) &&
        stepMedia.values.all(StepMediaDraft::isValid)
    val isValid: Boolean get() = title.isNotBlank() && validMinutes != null &&
        validServings != null && validIngredients && validSteps

    fun toRecipe(id: String, author: String): Recipe? {
        if (!isValid) return null
        return Recipe(
            id = id,
            title = title.trim(),
            category = category,
            minutes = checkNotNull(validMinutes),
            servings = checkNotNull(validServings),
            difficulty = difficulty,
            image = image,
            author = author,
            ingredients = ingredients.map { line ->
                val catalog = sampleIngredients.firstOrNull { ingredientKey(it.name) == ingredientKey(line.name) }
                RecipeIngredient(catalog?.name ?: line.name.trim(), line.amount.trim(),
                    catalogId = catalog?.catalogId, note = line.note?.trim()?.ifBlank { null })
            },
            steps = steps.map(String::trim),
            description = description.trim(),
            dietaryRegimes = dietaryRegimes,
            stepMedia = stepMedia.mapValues { (_, media) -> RecipeStepMedia(media.image, media.seconds) },
            catalogCategory = catalogCategory ?: category.defaultCatalogCategory,
        )
    }
}
