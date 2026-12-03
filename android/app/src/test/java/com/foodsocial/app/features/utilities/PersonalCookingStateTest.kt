package com.foodsocial.app.features.utilities

import com.foodsocial.app.data.local.sampleRecipes
import com.foodsocial.app.domain.model.Ingredient
import com.foodsocial.app.domain.model.IngredientCategory
import com.foodsocial.app.domain.model.RecipeIngredient
import com.foodsocial.app.domain.model.ShoppingItem
import com.foodsocial.app.features.recipe_creation.RecipeDraft
import com.foodsocial.app.features.recipe_creation.RecipeIngredientDraft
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
            thumbnailUrl = "https://example.com/recipe.jpg",
            servings = "2",
            ingredients = listOf(RecipeIngredientDraft.fromRecipe(RecipeIngredient(" Trứng gà ", " 2 quả "))),
            steps = listOf(" Luộc "),
        )
        val recipe = requireNotNull(state.saveRecipe("Bếp mẫu"))
        assertEquals("Món mẫu", recipe.title)
        assertEquals(listOf("Luộc"), recipe.steps)
        assertEquals(listOf(recipe), state.recipes)
        assertFalse(state.draft.isDirty)
    }

    @Test
    fun onlySignedInOwnerCanEditOrDeleteAndAnUpdateKeepsOneRecipe() {
        val state = PersonalCookingState()
        val ownedDraft = RecipeDraft(
            title = "Món của tôi", minutes = "15", servings = "2",
            ingredients = listOf(RecipeIngredientDraft.fromRecipe(RecipeIngredient("Trứng gà", "2 quả", note = "Ghi chú thử"))),
            steps = listOf("Luộc"),
        )
        state.draft = ownedDraft
        val original = requireNotNull(state.saveRecipe("Tên hiển thị", "owner"))
        state.draft = ownedDraft.copy(title = "Nháp tạo riêng")
        assertFalse(state.beginRecipeEdit(original.id, null))
        assertFalse(state.beginRecipeEdit(original.id, "another"))
        assertFalse(state.deleteRecipe(original.id, "another"))
        assertFalse(state.beginRecipeEdit(sampleRecipes.first().id, "owner"))
        assertTrue(state.recipesFor("another").isEmpty())
        assertTrue(state.beginRecipeEdit(original.id, "owner"))

        val edit = requireNotNull(state.recipeEdit)
        val invalid = edit.draft.copy(title = "")
        state.changeRecipeEdit(invalid)
        assertFalse(state.saveRecipeEdit("owner"))
        assertEquals(invalid, state.recipeEdit?.draft)
        assertEquals(original, state.recipes.single())

        state.changeRecipeEdit(edit.draft.copy(title = "Món đã sửa", minutes = "21"))
        assertFalse(state.saveRecipeEdit("another"))
        assertNotNull(state.recipeEdit)
        assertTrue(state.saveRecipeEdit("owner"))
        assertNull(state.recipeEdit)
        val updated = state.recipes.single()
        assertEquals(original.id, updated.id)
        assertEquals(original.createdAt, updated.createdAt)
        assertEquals("Món đã sửa", updated.title)
        assertEquals(21, updated.minutes)
        assertEquals("Ghi chú thử", updated.ingredients.single().note)
        assertEquals("Nháp tạo riêng", state.draft.title)
        assertFalse(state.deleteRecipe(original.id, null))
        assertTrue(state.deleteRecipe(original.id, "owner"))
        assertTrue(state.recipes.isEmpty())
        assertFalse(state.deleteRecipe(original.id, "owner"))

        state.draft = ownedDraft
        val guestRecipe = requireNotNull(state.saveRecipe("Khách"))
        assertEquals(listOf(guestRecipe), state.recipesFor(null))
        assertFalse(state.beginRecipeEdit(guestRecipe.id, null))
        assertFalse(state.deleteRecipe(guestRecipe.id, null))
    }

    @Test
    fun clearingPurchasedItemsLeavesEveryUncheckedItem() {
        val state = PersonalCookingState()
        val bought = ShoppingItem("Trứng", BigDecimal.ONE, "quả", purchased = true)
        val bought2 = ShoppingItem("Cà chua", BigDecimal.ONE, "quả", purchased = true)
        val unchecked = ShoppingItem("Gạo", BigDecimal(100), "g")
        state.addShopping(listOf(bought, bought2, unchecked))
        assertEquals(2, state.clearPurchasedShopping())
        assertEquals(listOf(unchecked), state.shopping)
        assertEquals(0, state.clearPurchasedShopping())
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
    fun fridgeUpdatesSelectedItemAndClearsSelectionWhenRemoved() {
        val ingredient = Ingredient("sample", "Cá", IngredientCategory.Fish, catalogId = 2)
        val edited = ingredient.copy(quantity = BigDecimal(2))
        val inventory = FridgeInventory().upsert(ingredient).toggle(ingredient).upsert(edited.copy(id = "other", name = "Cá thu"))
        assertEquals(listOf(edited), inventory.ingredients)
        assertEquals(listOf(edited), inventory.selected)
        val removed = inventory.remove(edited)
        assertTrue(removed.ingredients.isEmpty())
        assertTrue(removed.selectedIds.isEmpty())
    }
}
