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
import java.net.URI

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
    val thumbnailUrl: String = "",
    val ingredients: List<RecipeIngredient> = emptyList(),
    val steps: List<String> = emptyList(),
    val description: String = "",
    val dietaryRegimes: Set<DietaryRegime> = emptySet(),
    val stepMedia: Map<Int, StepMediaDraft> = emptyMap(),
    val catalogCategory: CatalogRecipeCategory? = null,
    val localPhotoUri: String? = null,
) {
    val isDirty: Boolean get() = this != RecipeDraft()
    val validMinutes: Int? get() = minutes.trim().toIntOrNull()?.takeIf { it in 1..1440 }
    val validServings: Int? get() = servings.trim().toIntOrNull()?.takeIf { it in 1..100 }
    val validThumbnail: Boolean get() = thumbnailUrl.isBlank() || runCatching {
        val uri = URI(thumbnailUrl.trim())
        uri.scheme in setOf("https", "http") && !uri.host.isNullOrBlank() && uri.userInfo == null
    }.getOrDefault(false)
    val validIngredients: Boolean get() {
        val normalized = ingredients.mapNotNull(::normalizeDraftIngredient)
        return ingredients.isNotEmpty() && normalized.size == ingredients.size &&
            normalized.distinctBy { it.catalogId }.size == ingredients.size
    }
    val validSteps: Boolean get() = steps.isNotEmpty() && steps.all(String::isNotBlank) &&
        stepMedia.values.all(StepMediaDraft::isValid)
    val isValid: Boolean get() = title.isNotBlank() && validMinutes != null &&
        validServings != null && validThumbnail && validIngredients && validSteps

    companion object {
        fun fromRecipe(recipe: Recipe) = RecipeDraft(
            title = recipe.title,
            category = recipe.category,
            minutes = recipe.minutes.toString(),
            servings = recipe.servings.toString(),
            difficulty = recipe.difficulty,
            image = recipe.image,
            thumbnailUrl = recipe.thumbnailUrl.orEmpty(),
            ingredients = recipe.ingredients,
            steps = recipe.steps,
            description = recipe.description,
            dietaryRegimes = recipe.dietaryRegimes,
            stepMedia = recipe.stepMedia.mapValues { (_, media) ->
                StepMediaDraft(media.image, media.timerSeconds?.toString().orEmpty())
            },
            catalogCategory = recipe.catalogCategory,
            localPhotoUri = recipe.localPhotoUri,
        )
    }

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
            thumbnailUrl = thumbnailUrl.trim().ifBlank { null },
            localPhotoUri = localPhotoUri,
            ingredients = ingredients.map { checkNotNull(normalizeDraftIngredient(it)) },
            steps = steps.map(String::trim),
            description = description.trim(),
            dietaryRegimes = dietaryRegimes,
            stepMedia = stepMedia.mapValues { (_, media) -> RecipeStepMedia(media.image, media.seconds) },
            createdAt = System.currentTimeMillis(),
            catalogCategory = catalogCategory ?: category.defaultCatalogCategory,
        )
    }
}

internal fun normalizeDraftIngredient(line: RecipeIngredient): RecipeIngredient? {
    val catalog = sampleIngredients.firstOrNull { ingredientKey(it.name) == ingredientKey(line.name) }
        ?.takeIf { it.catalogId != null } ?: return null
    val item = line.toShoppingItem()
    val quantity = item.quantity ?: return null
    if (item.unit.isNotBlank() && ingredientKey(item.unit) != ingredientKey(catalog.unit)) return null
    return RecipeIngredient(
        name = catalog.name,
        amount = "${quantity.stripTrailingZeros().toPlainString()} ${catalog.unit}",
        kcal = line.kcal,
        catalogId = catalog.catalogId,
        note = line.note?.trim()?.ifBlank { null },
    )
}
