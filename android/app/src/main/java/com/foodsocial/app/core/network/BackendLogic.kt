package com.foodsocial.app.core.network

import com.foodsocial.app.domain.model.Ingredient
import com.foodsocial.app.domain.model.IngredientCategory
import com.foodsocial.app.domain.model.RecipeIngredient
import com.foodsocial.app.domain.model.RecipeStatus
import com.foodsocial.app.domain.model.ShoppingItem
import com.foodsocial.app.features.notification.NotificationTarget
import java.util.Locale
import java.util.UUID

internal const val LOCAL_ID_PREFIX = "local-"

internal fun newLocalId(): String = "$LOCAL_ID_PREFIX${UUID.randomUUID()}"

internal fun isLocalId(id: String?): Boolean =
    id.isNullOrBlank() || id.startsWith(LOCAL_ID_PREFIX)

internal class BackendApiException(
    val statusCode: Int,
    val backendMessage: String?,
    message: String,
) : RuntimeException(message)

internal fun mapIngredientCategoryOrNull(raw: String?): IngredientCategory? {
    val trimmed = raw?.trim()?.takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) } ?: return null
    val normalized = trimmed.lowercase(Locale.ROOT)
    IngredientCategory.entries.firstOrNull {
        it.name.lowercase(Locale.ROOT) == normalized || it.label.lowercase(Locale.ROOT) == normalized
    }?.let { return it }

    return when {
        normalized.contains("rau") || normalized.contains("green") || normalized.contains("vegetable") -> IngredientCategory.Greens
        normalized.contains("củ") || normalized.contains("root") -> IngredientCategory.Roots
        normalized.contains("quả") || normalized.contains("trái cây") || normalized.contains("fruit") -> IngredientCategory.Fruits
        normalized.contains("thịt") || normalized.contains("gia cầm") || normalized.contains("meat") || normalized.contains("poultry") -> IngredientCategory.Meat
        normalized.contains("cá") || normalized.contains("fish") -> IngredientCategory.Fish
        normalized.contains("hải sản") || normalized.contains("seafood") -> IngredientCategory.Seafood
        normalized.contains("trứng") || normalized.contains("egg") -> IngredientCategory.Eggs
        normalized.contains("sữa") || normalized.contains("dairy") -> IngredientCategory.Dairy
        normalized.contains("nấm") || normalized.contains("mushroom") -> IngredientCategory.Mushrooms
        normalized.contains("đậu") || normalized.contains("bean") || normalized.contains("legume") -> IngredientCategory.Beans
        normalized.contains("ngũ cốc") || normalized.contains("tinh bột") || normalized.contains("grain") || normalized.contains("bột") -> IngredientCategory.Grains
        normalized.contains("gia vị") || normalized.contains("nước chấm") || normalized.contains("season") || normalized.contains("spice") || normalized.contains("condiment") -> IngredientCategory.Seasoning
        normalized.contains("khác") || normalized.contains("other") -> IngredientCategory.Other
        else -> null
    }
}

internal fun mapIngredientCategory(raw: String?): IngredientCategory =
    mapIngredientCategoryOrNull(raw) ?: IngredientCategory.Other

internal fun resolveFridgeCategory(
    rawCategory: String?,
    ingredientId: Int?,
    catalogCategories: Map<Int, IngredientCategory>,
): IngredientCategory {
    val mapped = mapIngredientCategoryOrNull(rawCategory)
    if (mapped != null) return mapped
    if (ingredientId != null) {
        catalogCategories[ingredientId]?.let { return it }
    }
    return IngredientCategory.Other
}

internal sealed interface FridgeSyncAction {
    data class UpdateQuantity(val serverId: String, val quantity: Double) : FridgeSyncAction
    data class CreateNew(val catalogId: Int, val quantity: Double) : FridgeSyncAction
    data object None : FridgeSyncAction
}

internal fun resolveServerFridgeId(
    item: Ingredient,
    currentLocalItems: List<Ingredient>,
    lastServerItems: List<Ingredient>,
): String? {
    if (!isLocalId(item.id)) {
        if (lastServerItems.any { it.id == item.id } || currentLocalItems.any { it.id == item.id && !isLocalId(it.id) }) {
            return item.id
        }
    }
    val catalogId = item.catalogId ?: return null
    lastServerItems.firstOrNull { it.catalogId == catalogId && !isLocalId(it.id) }?.let { return it.id }
    currentLocalItems.firstOrNull { it.catalogId == catalogId && !isLocalId(it.id) }?.let { return it.id }
    return null
}

internal fun decideFridgeSyncAction(
    edited: Ingredient,
    currentLocalItems: List<Ingredient>,
    lastServerItems: List<Ingredient>,
): FridgeSyncAction {
    val qty = edited.quantity.toDouble()
    val serverId = resolveServerFridgeId(edited, currentLocalItems, lastServerItems)
    if (serverId != null) {
        return FridgeSyncAction.UpdateQuantity(serverId = serverId, quantity = qty)
    }
    val catalogId = edited.catalogId
    if (catalogId != null) {
        return FridgeSyncAction.CreateNew(catalogId = catalogId, quantity = qty)
    }
    return FridgeSyncAction.None
}

internal enum class ShoppingSyncAction {
    CREATE,
    UPDATE,
}

internal fun decideShoppingSaveAction(
    item: ShoppingItem,
    existingItems: List<ShoppingItem>,
): ShoppingSyncAction {
    val exists = existingItems.any { it.id == item.id }
    return if (exists && !isLocalId(item.id)) ShoppingSyncAction.UPDATE else ShoppingSyncAction.CREATE
}

internal data class PreparedRecipeIngredient(
    val ingredientId: Int,
    val quantity: Double,
    val note: String?,
)

internal sealed interface RecipeIngredientsPrepResult {
    data class Valid(val items: List<PreparedRecipeIngredient>) : RecipeIngredientsPrepResult
    data class MissingCatalog(val unmappedNames: List<String>) : RecipeIngredientsPrepResult
    data object Empty : RecipeIngredientsPrepResult
}

internal fun prepareRecipeIngredientsForBackend(
    ingredients: List<RecipeIngredient>,
): RecipeIngredientsPrepResult {
    if (ingredients.isEmpty()) return RecipeIngredientsPrepResult.Empty

    val unmapped = ingredients.filter { it.catalogId == null }.map { it.name.ifBlank { "(Không tên)" } }
    if (unmapped.isNotEmpty()) {
        return RecipeIngredientsPrepResult.MissingCatalog(unmapped)
    }

    val deduped = linkedMapOf<Int, PreparedRecipeIngredient>()
    for (ing in ingredients) {
        val catId = ing.catalogId ?: continue
        val parsedQty = ing.amount.trim().substringBefore(' ')
            .replace(',', '.').toDoubleOrNull()?.takeIf { it > 0.0 } ?: 1.0
        val cleanNote = ing.note?.trim()?.takeIf { it.isNotBlank() }
        val existing = deduped[catId]
        if (existing == null) {
            deduped[catId] = PreparedRecipeIngredient(
                ingredientId = catId,
                quantity = parsedQty,
                note = cleanNote,
            )
        } else {
            val mergedNote = listOfNotNull(existing.note, cleanNote).distinct().joinToString("; ").ifBlank { null }
            deduped[catId] = existing.copy(
                quantity = existing.quantity + parsedQty,
                note = mergedNote,
            )
        }
    }
    return RecipeIngredientsPrepResult.Valid(deduped.values.toList())
}

internal fun isValidRemoteImageUrl(url: String?): Boolean {
    val trimmed = url?.trim() ?: return false
    if (trimmed.isBlank()) return false
    if (trimmed.startsWith("data:", ignoreCase = true)) return false
    return trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true)
}

internal fun parseRecipeStatus(raw: String?): RecipeStatus =
    when (raw?.trim()?.uppercase(Locale.ROOT)) {
        "PUBLISHED" -> RecipeStatus.PUBLISHED
        "HIDDEN" -> RecipeStatus.HIDDEN
        "DRAFT", "PENDING_REVIEW" -> RecipeStatus.DRAFT
        else -> RecipeStatus.DRAFT
    }

internal fun resolveFollowHttpResult(follow: Boolean, statusCode: Int): Boolean? = when {
    statusCode in 200..299 -> follow
    follow && statusCode == 409 -> true
    !follow && statusCode == 404 -> false
    else -> null
}

internal fun resolveNotificationTarget(
    type: String?,
    referenceId: String?,
    dataRecipeId: String?,
    dataFollowerId: String?,
): NotificationTarget? {
    val cleanRef = referenceId?.trim()?.takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
    val cleanRecipeId = dataRecipeId?.trim()?.takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
    val cleanFollowerId = dataFollowerId?.trim()?.takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
    val normalizedType = type?.trim()?.uppercase(Locale.ROOT)

    return when (normalizedType) {
        "NEW_FOLLOWER" -> (cleanFollowerId ?: cleanRef)?.let { NotificationTarget.Profile(it) }
        "NEW_RATING", "NEW_COMMENT" -> (cleanRecipeId ?: cleanRef)?.let { NotificationTarget.Recipe(it) }
        else -> cleanRecipeId?.let { NotificationTarget.Recipe(it) }
    }
}
