package com.foodsocial.app.domain.model

import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Locale

internal enum class IngredientCategory(val label: String, val glyph: String) {
    Greens("Rau", "🥬"),
    Roots("Củ", "🥕"),
    Fruits("Quả", "🍅"),
    Meat("Thịt", "🥩"),
    Fish("Cá", "🐟"),
    Seafood("Hải sản", "🦐"),
    Eggs("Trứng", "🥚"),
    Dairy("Sữa", "🥛"),
    Mushrooms("Nấm", "🍄"),
    Beans("Đậu", "🫘"),
    Grains("Ngũ cốc", "🌾"),
    Seasoning("Gia vị", "🧂"),
    Other("Khác", "🥣"),
}

internal data class Ingredient(
    val id: String,
    val name: String,
    val category: IngredientCategory,
    val catalogId: Int? = null,
    val quantity: BigDecimal = BigDecimal.ONE,
    val unit: String = category.standardUnit,
    val expiryDate: String? = null,
)

internal val IngredientCategory.standardUnit: String
    get() = when (this) {
        IngredientCategory.Eggs, IngredientCategory.Fruits -> "quả"
        IngredientCategory.Dairy -> "ml"
        else -> "g"
    }

internal fun validExpiryDate(value: String): Boolean {
    if (!Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}").matches(value)) return false
    val format = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply { isLenient = false }
    return runCatching { format.parse(value)?.let(format::format) == value }.getOrDefault(false)
}

internal fun expiryToUtc(date: String): String? =
    date.trim().takeIf(::validExpiryDate)?.let { "${it}T00:00:00Z" }

internal fun expiryDay(value: String?): String = value.orEmpty().substringBefore('T')

internal fun ingredientKey(name: String): String =
    searchableText(name.trim()).replace(Regex("\\s+"), " ")

internal fun canonicalUnit(unit: String): String = when (val key = ingredientKey(unit)) {
    "g", "gram" -> "gram"
    else -> key
}

internal data class RecipeMatch(
    val recipe: Recipe,
    val available: List<String>,
    val missing: List<String>,
    val partial: List<String> = emptyList(),
) {
    val total: Int get() = available.size + partial.size + missing.size
    val coverage: Double get() = if (total == 0) 0.0 else (available.size + partial.size).toDouble() / total
}

internal fun recommendRecipes(
    recipes: List<Recipe>,
    selected: List<Ingredient>,
    excludedNames: Set<String> = emptySet(),
    excludedIds: Set<Int> = emptySet(),
): List<RecipeMatch> {
    val inventory = selected.associateBy { ingredientKey(it.name) }
    return recipes.mapNotNull { recipe ->
        val requirements = recipe.ingredients.flatMap { line -> line.fridgeNames.map { it to line } }
            .distinctBy { ingredientKey(it.first) }
        if (requirements.any { (name, line) ->
            line.catalogId?.let { it in excludedIds } ?: (ingredientKey(name) in excludedNames)
        }) return@mapNotNull null
        val available = mutableListOf<String>()
        val partial = mutableListOf<String>()
        val missing = mutableListOf<String>()
        for ((name, line) in requirements) {
            val owned = stockForIngredient(selected, line.catalogId, name, inventory)
            val amount = line.toShoppingItem()
            when {
                owned == null -> missing += name
                line.fridgeNames.size > 1 -> partial += "$name (chưa có định lượng riêng)"
                amount.quantity == null || canonicalUnit(amount.unit) != canonicalUnit(owned.unit) ->
                    partial += "$name (chưa đối chiếu được đơn vị)"
                owned.quantity >= amount.quantity -> available += name
                else -> partial += "$name (thiếu ${(amount.quantity - owned.quantity).stripTrailingZeros().toPlainString()} ${owned.unit})"
            }
        }
        if (available.isEmpty() && partial.isEmpty()) null else RecipeMatch(recipe, available, missing, partial)
    }.sortedWith(
        compareByDescending<RecipeMatch> { it.coverage }
            .thenBy { it.missing.size }
            .thenByDescending { it.recipe.averageRating },
    )
}

internal fun stockForIngredient(
    inventory: List<Ingredient>,
    catalogId: Int?,
    name: String,
    byName: Map<String, Ingredient> = inventory.associateBy { ingredientKey(it.name) },
): Ingredient? {
    if (catalogId != null) inventory.firstOrNull { it.catalogId == catalogId }?.let { return it }
    return byName[ingredientKey(name)]?.takeIf { catalogId == null || it.catalogId == null }
}
