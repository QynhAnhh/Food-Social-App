package com.foodsocial.app.features.recipe_creation

import com.foodsocial.app.domain.model.Recipe
import com.foodsocial.app.domain.model.RecipeIngredient
import com.foodsocial.app.domain.model.DietaryRegime
import com.foodsocial.app.domain.model.CatalogRecipeCategory
import com.foodsocial.app.domain.model.RecipeStepMedia
import com.foodsocial.app.domain.model.ingredientKey
import com.foodsocial.app.domain.model.toShoppingItem
import com.foodsocial.app.data.local.sampleIngredients
import java.net.URI
import java.util.UUID
import com.foodsocial.app.domain.model.parseShoppingQuantity

internal data class StepMediaDraft(
    val image: Int? = null,
    val timer: String = "",
    val note: String = "",
    val localPhotoUri: String? = null,
    val id: String = UUID.randomUUID().toString(),
    val imageUrl: String? = null,
) {
    val seconds: Int? get() = timer.trim().toIntOrNull()?.takeIf { it > 0 }
    val isValid: Boolean get() = timer.isBlank() || seconds != null
}

internal data class RecipeDraft(
    val title: String = "",
    val minutes: String = "",
    val servings: String = "",
    val image: Int? = null,
    val thumbnailUrl: String = "",
    val ingredients: List<RecipeIngredientDraft> = emptyList(),
    val steps: List<String> = emptyList(),
    val description: String = "",
    val dietaryRegimes: Set<DietaryRegime> = emptySet(),
    val stepMedia: Map<Int, StepMediaDraft> = emptyMap(),
    val catalogCategory: CatalogRecipeCategory = CatalogRecipeCategory.Main,
    val localPhotoUri: String? = null,
) {
    val isDirty: Boolean get() = this != RecipeDraft()
    val validMinutes: Int? get() = minutes.trim().toIntOrNull()?.takeIf { it in 1..1440 }
    val validServings: Int? get() = servings.trim().toIntOrNull()?.takeIf { it in 1..100 }
    val validThumbnail: Boolean get() = thumbnailUrl.isBlank() || runCatching {
        val uri = URI(thumbnailUrl.trim())
        uri.scheme in setOf("https", "http") && !uri.host.isNullOrBlank() && uri.userInfo == null
    }.getOrDefault(false)
    val validIngredients: Boolean get() = hasValidIngredients(sampleIngredients)

    fun hasValidIngredients(catalog: List<com.foodsocial.app.domain.model.Ingredient>): Boolean {
        val activeCatalog = catalog.ifEmpty { sampleIngredients }
        val normalized = ingredients.mapNotNull { normalizeDraftIngredient(it, activeCatalog) }
        return ingredients.isNotEmpty() && normalized.size == ingredients.size &&
            normalized.distinctBy { it.catalogId }.size == ingredients.size
    }

    val validSteps: Boolean get() = steps.isNotEmpty() && steps.all(String::isNotBlank) &&
        stepMedia.values.all(StepMediaDraft::isValid)

    val isValid: Boolean get() = isValidFor(sampleIngredients)

    fun isValidFor(catalog: List<com.foodsocial.app.domain.model.Ingredient>): Boolean =
        title.isNotBlank() && validMinutes != null &&
            validServings != null && validThumbnail && hasValidIngredients(catalog) && validSteps

    fun addStep(): RecipeDraft = copy(steps = steps + "", stepMedia = stepMedia + (steps.size to StepMediaDraft()))

    fun removeStep(index: Int): RecipeDraft = copy(
        steps = steps.filterIndexed { i, _ -> i != index },
        stepMedia = stepMedia.filterKeys { it != index }.mapKeys { (i, _) -> if (i > index) i - 1 else i },
    )

    companion object {
        fun fromRecipe(recipe: Recipe) = RecipeDraft(
            title = recipe.title,
            minutes = recipe.minutes.toString(),
            servings = recipe.servings.toString(),
            image = recipe.image,
            thumbnailUrl = recipe.thumbnailUrl.orEmpty(),
            ingredients = recipe.ingredients.map(RecipeIngredientDraft::fromRecipe),
            steps = recipe.steps,
            description = recipe.description,
            dietaryRegimes = recipe.dietaryRegimes,
            stepMedia = recipe.steps.indices.associateWith { index ->
                val media = recipe.stepMedia[index]
                StepMediaDraft(
                    image = media?.image,
                    timer = media?.timerSeconds?.toString().orEmpty(),
                    note = media?.note.orEmpty(),
                    localPhotoUri = media?.localPhotoUri,
                    imageUrl = media?.imageUrl,
                )
            },
            catalogCategory = recipe.catalogCategory,
            localPhotoUri = recipe.localPhotoUri,
        )
    }

    fun toRecipe(
        id: String,
        author: String,
        catalog: List<com.foodsocial.app.domain.model.Ingredient> = sampleIngredients,
    ): Recipe? {
        val activeCatalog = catalog.ifEmpty { sampleIngredients }
        if (!isValidFor(activeCatalog)) return null
        return Recipe(
            id = id,
            title = title.trim(),
            minutes = checkNotNull(validMinutes),
            servings = checkNotNull(validServings),
            image = image,
            author = author,
            thumbnailUrl = thumbnailUrl.trim().ifBlank { null },
            localPhotoUri = localPhotoUri,
            ingredients = ingredients.map { checkNotNull(normalizeDraftIngredient(it, activeCatalog)) },
            steps = steps.map(String::trim),
            description = description.trim(),
            dietaryRegimes = dietaryRegimes,
            stepMedia = stepMedia.mapValues { (_, media) ->
                RecipeStepMedia(
                    image = media.image,
                    timerSeconds = media.seconds,
                    note = media.note.trim().ifBlank { null },
                    localPhotoUri = media.localPhotoUri,
                    imageUrl = media.imageUrl,
                )
            },
            createdAt = System.currentTimeMillis(),
            catalogCategory = catalogCategory,
        )
    }
}


internal data class RecipeIngredientDraft(
    val name: String = "",
    val quantity: String = "",
    val unit: String = "",
    val note: String = "",
    val original: RecipeIngredient? = null,
    val catalogId: Int? = original?.catalogId,
) {
    companion object {
        fun fromRecipe(line: RecipeIngredient): RecipeIngredientDraft {
            val item = line.toShoppingItem()
            return RecipeIngredientDraft(
                name = line.name,
                quantity = item.quantity?.stripTrailingZeros()?.toPlainString().orEmpty(),
                unit = item.unit.ifBlank { catalogIngredient(line.name)?.unit.orEmpty() },
                note = line.note.orEmpty(),
                original = line,
                catalogId = line.catalogId,
            )
        }
    }
}

internal fun catalogIngredient(
    name: String,
    catalog: List<com.foodsocial.app.domain.model.Ingredient> = sampleIngredients,
): com.foodsocial.app.domain.model.Ingredient? {
    val activeCatalog = catalog.ifEmpty { sampleIngredients }
    return activeCatalog.firstOrNull {
        it.catalogId != null && ingredientKey(it.name) == ingredientKey(name)
    } ?: sampleIngredients.firstOrNull {
        it.catalogId != null && ingredientKey(it.name) == ingredientKey(name)
    }
}

internal fun recipeQuantity(value: String) = value.trim().takeIf {
    it.matches(Regex("[0-9]+([.,][0-9]+)?"))
}?.let(::parseShoppingQuantity)

internal fun normalizeDraftIngredient(
    line: RecipeIngredientDraft,
    catalogList: List<com.foodsocial.app.domain.model.Ingredient> = sampleIngredients,
): RecipeIngredient? {
    val activeCatalog = catalogList.ifEmpty { sampleIngredients }
    val catalog = line.catalogId?.let { cid -> activeCatalog.firstOrNull { it.catalogId == cid } }
        ?: catalogIngredient(line.name, activeCatalog)
        ?: return null
    val unit = line.unit.ifBlank { catalog.unit }
    val quantity = recipeQuantity(line.quantity) ?: return null
    val original = line.original
    val previous = original?.let(RecipeIngredientDraft::fromRecipe)
    val note = line.note.trim().ifBlank { null }
    if (previous != null && ingredientKey(previous.name) == ingredientKey(line.name) &&
        recipeQuantity(previous.quantity)?.compareTo(quantity) == 0 && ingredientKey(previous.unit) == ingredientKey(unit)) {
        if (original.catalogId == catalog.catalogId) return original.copy(note = note)
        return RecipeIngredient(catalog.name, "${quantity.stripTrailingZeros().toPlainString()} ${unit}",
            catalogId = catalog.catalogId, note = note)
    }
    return RecipeIngredient(
        name = catalog.name,
        amount = "${quantity.stripTrailingZeros().toPlainString()} ${unit}",
        catalogId = catalog.catalogId,
        note = note,
    )
}
