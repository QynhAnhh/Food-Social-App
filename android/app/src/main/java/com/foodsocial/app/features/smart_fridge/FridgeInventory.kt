package com.foodsocial.app.features.smart_fridge

import android.os.Bundle
import androidx.compose.runtime.saveable.Saver
import com.foodsocial.app.domain.model.Ingredient
import com.foodsocial.app.domain.model.IngredientCategory
import com.foodsocial.app.domain.model.standardUnit
import java.math.BigDecimal

internal data class FridgeInventory(
    val ingredients: List<Ingredient> = emptyList(),
    val selectedIds: Set<String> = emptySet(),
) {
    val selected: List<Ingredient> get() = ingredients.filter { it.id in selectedIds }

    fun toggle(ingredient: Ingredient): FridgeInventory = copy(
        selectedIds = if (ingredient.id in selectedIds) selectedIds - ingredient.id else selectedIds + ingredient.id,
    )

    fun upsert(ingredient: Ingredient): FridgeInventory {
        val existing = ingredients.firstOrNull { it.id == ingredient.id }
            ?: ingredient.catalogId?.let { id -> ingredients.firstOrNull { it.catalogId == id } }
        return if (existing == null) copy(ingredients = ingredients + ingredient) else copy(
            ingredients = ingredients.map { if (it.id == existing.id) existing.copy(
                quantity = ingredient.quantity, expiryDate = ingredient.expiryDate,
            ) else it },
        )
    }

    fun replaceItem(oldId: String, replacement: Ingredient): FridgeInventory {
        val wasSelected = oldId in selectedIds || replacement.id in selectedIds
        val filtered = ingredients.filterNot {
            it.id == oldId || it.id == replacement.id || (replacement.catalogId != null && it.catalogId == replacement.catalogId)
        }
        return copy(
            ingredients = filtered + replacement,
            selectedIds = (selectedIds - oldId).let { if (wasSelected) it + replacement.id else it },
        )
    }

    fun remove(ingredient: Ingredient): FridgeInventory = copy(
        ingredients = ingredients.filterNot { it.id == ingredient.id },
        selectedIds = selectedIds - ingredient.id,
    )

    companion object {
        val saver = Saver<FridgeInventory, Bundle>(
            save = { inventory ->
                Bundle().apply {
                    putStringArrayList("ingredients", ArrayList(inventory.ingredients.flatMap {
                        listOf(it.id, it.name, it.category.name)
                    }))
                    putStringArrayList("selected", ArrayList(inventory.selectedIds))
                    putStringArrayList("stock", ArrayList(inventory.ingredients.flatMap {
                        listOf(it.catalogId?.toString().orEmpty(), it.quantity.toPlainString(), it.unit, it.expiryDate.orEmpty())
                    }))
                }
            },
            restore = { saved ->
                FridgeInventory(
                    ingredients = saved.getStringArrayList("ingredients").orEmpty().chunked(3).mapIndexed { index, item ->
                        val category = IngredientCategory.entries.firstOrNull { it.name == item[2] } ?: IngredientCategory.Other
                        val stock = saved.getStringArrayList("stock")
                        val offset = index * 4
                        Ingredient(
                            item[0], item[1], category,
                            catalogId = stock?.getOrNull(offset)?.toIntOrNull(),
                            quantity = stock?.getOrNull(offset + 1)?.toBigDecimalOrNull() ?: BigDecimal.ONE,
                            unit = stock?.getOrNull(offset + 2) ?: category.standardUnit,
                            expiryDate = stock?.getOrNull(offset + 3)?.ifBlank { null },
                        )
                    },
                    selectedIds = saved.getStringArrayList("selected").orEmpty().toSet(),
                )
            },
        )
    }
}
