package com.foodsocial.app.domain.model

import com.foodsocial.app.core.network.newLocalId
import java.math.BigDecimal
import java.math.MathContext

internal data class ShoppingSource(
    val recipeId: String,
    val recipeTitle: String,
    val addedQuantity: BigDecimal? = null,
)

internal data class ShoppingItem(
    val name: String,
    val quantity: BigDecimal?,
    val unit: String,
    val id: String = newLocalId(),
    val purchased: Boolean = false,
    val ingredientId: Int? = null,
    val sources: List<ShoppingSource> = emptyList(),
) {
    val amountLabel: String get() = listOfNotNull(
        quantity?.stripTrailingZeros()?.toPlainString()?.replace('.', ','),
        unit.takeIf { it.isNotBlank() },
    ).joinToString(" ")
}

private val recipeAmount = Regex("""^\s*(\d+(?:\s*/\s*\d+|[.,]\d+)?)\s*(.*)$""")

internal fun RecipeIngredient.toShoppingItem(): ShoppingItem {
    val match = recipeAmount.matchEntire(amount)
    val quantity = match?.groupValues?.get(1)?.let(::parseShoppingQuantity)
    val unit = if (quantity == null) amount.trim()
    else match?.groupValues?.get(2).orEmpty().substringBefore(" (").trim()
    return ShoppingItem(name, quantity, unit)
}

internal fun parseShoppingQuantity(input: String): BigDecimal? {
    val text = input.trim().replace(',', '.')
    if (text.length > 24) return null
    val fraction = text.split('/')
    if (fraction.size !in 1..2) return null
    val numerator = fraction[0].trim().toBigDecimalOrNull() ?: return null
    val result = if (fraction.size == 2) {
        val denominator = fraction[1].trim().toBigDecimalOrNull() ?: return null
        if (denominator.signum() <= 0) return null
        numerator.divide(denominator, MathContext.DECIMAL64)
    } else numerator
    return result.takeIf { it.signum() > 0 && it.scale() in -6..20 && it <= BigDecimal("1000000000") }
}

internal fun List<ShoppingItem>.addShoppingItem(item: ShoppingItem): List<ShoppingItem> {
    val existing = firstOrNull {
        ingredientKey(it.name) == ingredientKey(item.name) &&
            ingredientKey(it.unit) == ingredientKey(item.unit) &&
            (it.quantity == null) == (item.quantity == null)
    } ?: return this + item
    val total = if (existing.quantity == null || item.quantity == null) null else existing.quantity + item.quantity
    val mergedSources = (existing.sources + item.sources)
        .groupBy { it.recipeId }
        .map { (recId, group) ->
            val first = group.first()
            val summed = group.mapNotNull { it.addedQuantity }
                .takeIf { it.isNotEmpty() }
                ?.reduce(BigDecimal::add)
            ShoppingSource(recId, first.recipeTitle, summed)
        }
    return map {
        if (it.id == existing.id) {
            it.copy(
                quantity = total,
                purchased = it.purchased && item.purchased,
                sources = mergedSources,
            )
        } else it
    }
}

internal data class RecipeShoppingPlan(val items: List<ShoppingItem>, val uncheckedCount: Int)

internal fun planRecipeShopping(
    recipe: Recipe,
    inventory: List<Ingredient>,
    servingsMultiplier: Double = 1.0,
): RecipeShoppingPlan {
    val multiplier = BigDecimal.valueOf(servingsMultiplier.coerceAtLeast(0.25))
    var unchecked = 0
    val byName = inventory.associateBy { ingredientKey(it.name) }
    val items = recipe.ingredients.mapNotNull { line ->
        val item = line.toShoppingItem()
        val baseRequired = item.quantity
        if (baseRequired == null) {
            unchecked++
            return@mapNotNull null
        }
        val required = baseRequired.multiply(multiplier).setScale(2, java.math.RoundingMode.HALF_UP)
        val stock = stockForIngredient(inventory, line.catalogId, line.name, byName)
        if (stock == null) {
            return@mapNotNull item.copy(
                quantity = required,
                ingredientId = line.catalogId,
                sources = listOf(ShoppingSource(recipe.id, recipe.title, required)),
            )
        }
        if (canonicalUnit(item.unit) != canonicalUnit(stock.unit)) {
            unchecked++
            return@mapNotNull null
        }
        val missing = required.subtract(stock.quantity).setScale(2, java.math.RoundingMode.HALF_UP)
        item.copy(
            quantity = missing,
            ingredientId = line.catalogId,
            sources = listOf(ShoppingSource(recipe.id, recipe.title, missing)),
        ).takeIf { missing.signum() > 0 }
    }
    return RecipeShoppingPlan(items, unchecked)
}
