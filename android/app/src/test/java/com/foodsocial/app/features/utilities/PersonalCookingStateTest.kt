package com.foodsocial.app.features.utilities

import com.foodsocial.app.data.local.sampleRecipes
import com.foodsocial.app.domain.model.Ingredient
import com.foodsocial.app.domain.model.IngredientCategory
import com.foodsocial.app.domain.model.RecipeIngredient
import com.foodsocial.app.domain.model.ShoppingItem
import com.foodsocial.app.features.recipe_creation.RecipeDraft
import com.foodsocial.app.features.smart_fridge.FridgeInventory
import org.junit.Assert.*
import org.junit.Test
import java.math.BigDecimal

class PersonalCookingStateTest {
    @Test
    fun recipeDraftValidatesAndResetsOnlyAfterSave() {
        val state = PersonalCookingState()
        state.draft = RecipeDraft(title = "  Món mẫu  ", minutes = "0")
        assertNull(state.saveRecipe("Bếp mẫu"))
        assertTrue(state.draft.isDirty)
        state.draft = state.draft.copy(
            minutes = "15",
            servings = "2",
            ingredients = listOf(RecipeIngredient(" Trứng ", " 2 quả ")),
            steps = listOf(" Luộc "),
        )
        val recipe = requireNotNull(state.saveRecipe("Bếp mẫu"))
        assertEquals("Món mẫu", recipe.title)
        assertEquals(listOf("Luộc"), recipe.steps)
        assertEquals(listOf(recipe), state.recipes)
        assertFalse(state.draft.isDirty)
    }

    @Test
    fun shoppingMergesEditsTogglesAndRemovesItems() {
        val state = PersonalCookingState()
        val item = ShoppingItem("Trứng", BigDecimal.ONE, "quả")
        state.saveShopping(item)
        state.addShopping(listOf(ShoppingItem("Trứng", BigDecimal.ONE, "quả")))
        assertEquals(BigDecimal(2), state.shopping.single().quantity)
        state.saveShopping(state.shopping.single().copy(quantity = BigDecimal(3)))
        assertEquals(BigDecimal(3), state.shopping.single().quantity)
        state.toggleShopping(state.shopping.single())
        assertTrue(state.shopping.single().purchased)
        state.removeShopping(state.shopping.single())
        assertTrue(state.shopping.isEmpty())
    }

    @Test
    fun diaryRejectsDuplicateForTodayAndAllowsAddingAgainAfterRemoval() {
        val state = PersonalCookingState()
        val recipe = sampleRecipes.first()
        assertTrue(state.addDiary(recipe))
        assertFalse(state.addDiary(recipe))
        state.removeDiary(state.diary.first())
        assertTrue(state.addDiary(recipe))
        state.reset()
        assertTrue(state.diary.none { it.id != "sample-diary" })
    }

    @Test
    fun fridgeUpdatesSelectedItemAndClearsSelectionWhenRemoved() {
        val ingredient = Ingredient("sample", "Cá", IngredientCategory.Fish)
        val edited = ingredient.copy(name = "Cá thu")
        val inventory = FridgeInventory().upsert(ingredient).toggle(ingredient).upsert(edited)
        assertEquals(listOf(edited), inventory.ingredients)
        assertEquals(listOf(edited), inventory.selected)
        val removed = inventory.remove(edited)
        assertTrue(removed.ingredients.isEmpty())
        assertTrue(removed.selectedIds.isEmpty())
    }
}
