package com.foodsocial.app.features.phase2

import com.foodsocial.app.data.local.sampleRecipes
import com.foodsocial.app.domain.model.CatalogRecipeCategory
import com.foodsocial.app.domain.model.DietaryRegime
import com.foodsocial.app.domain.model.RecipeIngredient
import com.foodsocial.app.features.recipe_detail.RecipeInteractions
import com.foodsocial.app.features.search_filter.RecipeFilters
import com.foodsocial.app.features.search_filter.RecipeSort
import com.foodsocial.app.features.search_filter.TimeChoice
import com.foodsocial.app.features.search_filter.filterRecipes
import com.foodsocial.app.features.search_filter.FilterPreset
import com.foodsocial.app.features.search_filter.FilterSelection
import com.foodsocial.app.features.search_filter.upsertPreset
import com.foodsocial.app.features.search_filter.positiveMinutes
import org.junit.Assert.*
import org.junit.Test

class LeaderFeedbackTest {
    private val sample = sampleRecipes.first()

    @Test
    fun updatingPresetKeepsIdAndRemovingAppliedPresetClearsAssociation() {
        val first = FilterPreset("first", "Mặc định cũ", RecipeFilters(excludeAllergies = true), true)
        val second = FilterPreset("second", "Bộ lọc", RecipeFilters(excludeAllergies = false), false)
        val updated = second.copy(name = "Tên mới", isDefault = true, filters = second.filters.copy(maxMinutes = 30))
        val presets = listOf(first, second).upsertPreset(updated)
        assertEquals(listOf("first", "second"), presets.map { it.id })
        assertEquals(listOf(updated), presets.filter { it.isDefault })
        val applied = FilterSelection(second.filters, second.id)
        assertEquals(updated.filters, applied.resolve(presets))
        assertFalse(applied.resolve(presets).avoidsAllergies(true))
        val afterDelete = presets.filterNot { it.id == second.id }
        assertFalse(afterDelete.any { it.isDefault })
        assertEquals(FilterSelection(), applied.withoutPreset(second.id))
        assertEquals(RecipeFilters(), applied.resolve(afterDelete))
        assertEquals(applied, applied.withoutPreset(first.id))
    }

    @Test
    fun filtersCombineCategoryDietTimeRatingQueryAndAllergenId() {
        val base = sample.copy(minutes = 15, catalogCategory = CatalogRecipeCategory.Main,
            averageRating = 4.5, dietaryRegimes = setOf(DietaryRegime.Keto))
        val allergen = base.copy(id = "allergen", ingredients = listOf(RecipeIngredient("Alias", "1", catalogId = 7)))
        val unrated = base.copy(id = "unrated", rating = null, averageRating = null)
        val input = listOf(base, allergen, unrated, base.copy(id = "slow", minutes = 31))
        val filters = RecipeFilters(category = CatalogRecipeCategory.Main, maxMinutes = 30,
            minRating = 4.5, dietaryIds = listOf(DietaryRegime.Vegan.id, DietaryRegime.Keto.id))
        assertEquals(listOf(base), filterRecipes(input, sample.title, filters.copy(excludeAllergies = true), emptySet(), setOf(7)))
        assertEquals(listOf(base, allergen), filterRecipes(input, "", filters.copy(excludeAllergies = false), emptySet(), setOf(7)))
        assertEquals(emptyList<Any>(), filterRecipes(input, "", filters.copy(category = CatalogRecipeCategory.Bakery), emptySet()))
    }

    @Test
    fun sortsUseActualRecipeFieldsAndPutUnratedLast() {
        val oldest = sample.copy(id = "old", createdAt = 1, minutes = 35, averageRating = 5.0)
        val newest = sample.copy(id = "new", createdAt = 2, minutes = 15, averageRating = null)
        val input = listOf(newest, oldest)
        fun sortedBy(sort: RecipeSort) = filterRecipes(input, "", RecipeFilters(sort = sort), emptySet())
        assertEquals(input, sortedBy(RecipeSort.Newest))
        assertEquals(input.reversed(), sortedBy(RecipeSort.Rating))
        assertEquals(input, sortedBy(RecipeSort.CookingTime))
    }

    @Test
    fun customTimeRequiresPositiveDigitsAndRestoresCustomChoice() {
        listOf("", "0", "-15", "+15", "15.5", "abc", "2147483648").forEach { assertNull(positiveMinutes(it)) }
        assertEquals(15, positiveMinutes("15"))
        assertEquals(TimeChoice.Custom, TimeChoice.from(RecipeFilters(maxMinutes = 15, customTime = true)))
    }

    @Test
    fun reviewsRequireStarsAndUpdateTheSameRecord() {
        val interactions = RecipeInteractions()
        val recipe = sample.copy(id = "test-recipe", rating = null, ratingCount = 0, averageRating = null)
        assertFalse(interactions.submitReview(recipe.id, "one", 0, "No stars"))
        assertFalse(interactions.submitReview(recipe.id, "one", 5, "x".repeat(1001)))
        assertEquals(0, interactions.reviewed(recipe).ratingCount)
        assertTrue(interactions.submitReview(recipe.id, "one", 1, "First"))
        val createdAt = interactions.review(recipe.id, "one")?.createdAt
        assertTrue(interactions.submitReview(recipe.id, "one", 5, "  Good  "))
        assertTrue(interactions.submitReview(recipe.id, "two", 4, " "))
        val rated = interactions.reviewed(recipe)
        assertEquals(2, rated.ratingCount)
        assertEquals(4.5, rated.averageRating)
        assertEquals("Good", interactions.review(recipe.id, "one")?.comment)
        assertEquals(createdAt, interactions.review(recipe.id, "one")?.createdAt)
        assertNull(interactions.review(recipe.id, "two")?.comment)
        assertEquals(2, interactions.reviewsFor(recipe.id).size)
    }
}
