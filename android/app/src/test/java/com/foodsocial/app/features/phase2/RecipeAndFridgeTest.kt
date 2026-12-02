package com.foodsocial.app.features.phase2

import com.foodsocial.app.data.local.sampleIngredients
import com.foodsocial.app.data.local.sampleRecipes
import com.foodsocial.app.domain.model.*
import com.foodsocial.app.features.recipe_creation.RecipeDraft
import com.foodsocial.app.features.recipe_creation.StepMediaDraft
import com.foodsocial.app.features.search_filter.RecipeFilters
import com.foodsocial.app.features.search_filter.RecipeSort
import com.foodsocial.app.features.search_filter.filterRecipes
import org.junit.Assert.*
import org.junit.Test
import java.math.BigDecimal

class RecipeAndFridgeTest {
    private val recipe = sampleRecipes.first { it.id == "tomato-eggs" }

    @Test
    fun stockMatchesCompatibleQuantityAndExcludesAllergy() {
        val tomato = sampleIngredients.first { it.name == "Cà chua" }
        val partialRecipe = recipe.copy(ingredients = listOf(RecipeIngredient("Cà chua", "2 quả")))
        val partial = recommendRecipes(listOf(partialRecipe), listOf(tomato)).single()
        assertEquals(0.0, partial.coverage, 0.0)
        assertEquals(listOf("Cà chua (thiếu 1 quả)"), partial.partial)
        val enough = recommendRecipes(listOf(partialRecipe), listOf(tomato.copy(quantity = BigDecimal(2)))).single()
        assertEquals(1.0, enough.coverage, 0.0)
        assertTrue(recommendRecipes(listOf(partialRecipe), listOf(tomato), setOf(ingredientKey(tomato.name))).isEmpty())
        val unknown = recommendRecipes(listOf(partialRecipe), listOf(tomato.copy(unit = "g"))).single()
        assertTrue(unknown.partial.single().contains("chưa đối chiếu"))
        val grouped = partialRecipe.copy(ingredients = listOf(
            RecipeIngredient("Cà chua và gia vị", "2 quả", fridgeNames = listOf("Cà chua", "Gia vị")),
        ))
        assertTrue(recommendRecipes(listOf(grouped), listOf(tomato)).single().partial.single().contains("định lượng riêng"))
    }

    @Test
    fun expiryUsesStrictCalendarDate() {
        assertTrue(validExpiryDate("2028-02-29"))
        assertFalse(validExpiryDate("2026-02-29"))
        assertFalse(validExpiryDate("2026-2-09"))
        assertFalse(validExpiryDate("2026-02-09extra"))
    }

    @Test
    fun recipeDraftValidatesDuplicatesAndStepDurationAndMapsCatalog() {
        val draft = RecipeDraft(
            title = "Món thử",
            minutes = "20",
            servings = "2",
            ingredients = listOf(RecipeIngredient("Ca chua", "2 quả", note = "Thái nhỏ")),
            steps = listOf("Trộn đều"),
            stepMedia = mapOf(0 to StepMediaDraft(timer = "15")),
            catalogCategory = CatalogRecipeCategory.Bakery,
        )
        assertFalse(draft.copy(stepMedia = mapOf(0 to StepMediaDraft(timer = "0"))).isValid)
        assertFalse(draft.copy(ingredients = draft.ingredients + RecipeIngredient("Cà chua", "1 quả")).isValid)
        assertFalse(draft.copy(ingredients = listOf(RecipeIngredient("Cà chua", "0 quả"))).isValid)
        val saved = requireNotNull(draft.toRecipe("mock", "Bếp thử"))
        assertNotNull(saved.ingredients.single().catalogId)
        assertEquals("Thái nhỏ", saved.ingredients.single().note)
        assertEquals(15, saved.stepMedia[0]?.timerSeconds)
        assertEquals(CatalogRecipeCategory.Bakery, saved.catalogCategory)
    }

    @Test
    fun discoveryFiltersAndSortsFixturesAndPreservesAccentlessSearch() {
        val tofu = sampleRecipes.first { it.id == "tomato-tofu" }
        val input = listOf(recipe, tofu)
        val filters = RecipeFilters(maxMinutes = 30, minRating = 4.0, sort = RecipeSort.Rating)
        assertEquals(listOf(tofu, recipe), filterRecipes(input, "ca chua", filters, emptySet()))
        assertEquals(listOf(tofu), filterRecipes(input, "", filters.copy(dietaryIds = listOf(DietaryRegime.Vegan.id)), emptySet()))
        assertEquals(listOf(tofu), filterRecipes(input, "", filters.copy(excludeAllergies = true), setOf(ingredientKey("Trứng gà"))))
    }
}
