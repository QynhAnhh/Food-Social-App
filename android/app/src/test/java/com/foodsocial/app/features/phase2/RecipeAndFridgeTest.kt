package com.foodsocial.app.features.phase2

import com.foodsocial.app.data.local.sampleIngredients
import com.foodsocial.app.data.local.sampleRecipes
import com.foodsocial.app.domain.model.*
import com.foodsocial.app.features.recipe_creation.RecipeDraft
import com.foodsocial.app.features.recipe_creation.StepMediaDraft
import com.foodsocial.app.features.recipe_creation.RecipeIngredientDraft
import com.foodsocial.app.features.search_filter.RecipeFilters
import com.foodsocial.app.features.search_filter.RecipeSort
import com.foodsocial.app.features.search_filter.filterRecipes
import org.junit.Assert.*
import org.junit.Test
import java.math.BigDecimal

class RecipeAndFridgeTest {
    private val recipe = sampleRecipes.first { it.id == "tomato-eggs" }

    @Test
    fun localIngredientProposalRejectsBlankAndExistingNames() {
        val used = setOf(ingredientKey("Cà chua"))
        assertNotNull(com.foodsocial.app.features.utilities.ingredientProposalNameError("   ", used))
        assertNotNull(com.foodsocial.app.features.utilities.ingredientProposalNameError(" CÀ   CHUA ", used))
        assertNull(com.foodsocial.app.features.utilities.ingredientProposalNameError(" Cải   xoăn ", used))
        assertEquals("Cải xoăn", com.foodsocial.app.features.utilities.ingredientProposalName(" Cải   xoăn "))
    }

    @Test
    fun stockMatchesCompatibleQuantityAndExcludesAllergy() {
        val tomato = sampleIngredients.first { it.name == "Cà chua" }
        val partialRecipe = recipe.copy(ingredients = listOf(RecipeIngredient("Cà chua", "2 quả")))
        val partial = recommendRecipes(listOf(partialRecipe), listOf(tomato)).single()
        assertEquals(1.0, partial.coverage, 0.0)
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
    fun shoppingFromRecipeSubtractsMatchingStockAndFlagsUncertainUnits() {
        val tomato = sampleIngredients.first { it.name == "Cà chua" }
        val dish = recipe.copy(ingredients = listOf(RecipeIngredient("Cà chua", "2 quả", catalogId = tomato.catalogId)))
        val stock = tomato.copy(name = "Tên hiển thị khác")
        val plan = planRecipeShopping(dish, listOf(stock))
        assertEquals(0, plan.uncheckedCount)
        assertEquals(0, BigDecimal.ONE.compareTo(plan.items.single().quantity))
        assertTrue(planRecipeShopping(dish, listOf(stock.copy(quantity = BigDecimal(2)))).items.isEmpty())
        val uncertain = planRecipeShopping(dish, listOf(stock.copy(unit = "g")))
        assertTrue(uncertain.items.isEmpty())
        assertEquals(1, uncertain.uncheckedCount)
        val beefDish = recipe.copy(ingredients = listOf(RecipeIngredient("Thịt bò", "500 gram", catalogId = 1)))
        val beefStock = tomato.copy(id = "beef", name = "Thịt bò", catalogId = 1, quantity = BigDecimal(200), unit = "g")
        val beefPlan = planRecipeShopping(beefDish, listOf(beefStock))
        assertEquals(0, beefPlan.uncheckedCount)
        assertEquals(0, BigDecimal(300).compareTo(beefPlan.items.single().quantity))
    }

    @Test
    fun expiryUsesStrictCalendarDate() {
        assertTrue(validExpiryDate("2028-02-29"))
        assertEquals("2028-02-29T00:00:00Z", expiryToUtc("2028-02-29"))
        assertEquals("2028-02-29", expiryDay("2028-02-29T00:00:00Z"))
        assertFalse(validExpiryDate("2026-02-29"))
        assertFalse(validExpiryDate("2026-2-09"))
        assertFalse(validExpiryDate("2026-02-09extra"))
    }

    @Test
    fun recipeDraftValidatesDuplicatesAndStepDurationAndMapsCatalog() {
        val draft = RecipeDraft(
            title = "Món thử",
            thumbnailUrl = "https://example.com/recipe.jpg",
            minutes = "20",
            servings = "2",
            ingredients = listOf(RecipeIngredientDraft("Ca chua", "2", "quả", note = "Thái nhỏ")),
            steps = listOf("Trộn đều"),
            stepMedia = mapOf(0 to StepMediaDraft(timer = "15")),
            catalogCategory = CatalogRecipeCategory.Bakery,
        )
        assertFalse(draft.copy(stepMedia = mapOf(0 to StepMediaDraft(timer = "0"))).isValid)
        assertFalse(draft.copy(ingredients = draft.ingredients + RecipeIngredientDraft("Cà chua", "1", "quả")).isValid)
        assertFalse(draft.copy(ingredients = listOf(RecipeIngredientDraft("Cà chua", "0", "quả"))).isValid)
        assertFalse(draft.copy(thumbnailUrl = "file:///recipe.jpg").isValid)
        assertFalse(draft.copy(ingredients = listOf(RecipeIngredientDraft("Tên tự do", "2", "quả"))).isValid)
        val grams = requireNotNull(draft.copy(ingredients = listOf(RecipeIngredientDraft("Cà chua", "50", "g")))
            .toRecipe("grams", "Bếp thử"))
        assertEquals("50 g", grams.ingredients.single().amount)
        assertEquals("g", RecipeDraft.fromRecipe(grams).ingredients.single().unit)
        val noPhoto = requireNotNull(draft.copy(thumbnailUrl = "").toRecipe("local", "Bếp thử"))
        assertNull(noPhoto.thumbnailUrl)
        val selectedUri = "file:///local/recipe-photo.image"
        val localPhoto = requireNotNull(draft.copy(thumbnailUrl = "", localPhotoUri = selectedUri)
            .toRecipe("local-photo", "Bếp thử"))
        assertEquals(selectedUri, localPhoto.localPhotoUri)
        assertNull(localPhoto.thumbnailUrl)
        val saved = requireNotNull(draft.toRecipe("mock", "Bếp thử"))
        assertNotNull(saved.ingredients.single().catalogId)
        assertEquals("https://example.com/recipe.jpg", saved.thumbnailUrl)
        assertEquals("Thái nhỏ", saved.ingredients.single().note)
        assertEquals(15, saved.stepMedia[0]?.timerSeconds)
        assertEquals(CatalogRecipeCategory.Bakery, saved.catalogCategory)
    }

    @Test
    fun structuredDraftKeepsStepMediaAndCatalogAmounts() {
        val original = RecipeDraft(
            title = "Món thử", minutes = "20", servings = "2",
            ingredients = listOf(RecipeIngredientDraft("Cà chua", "1,5", "quả")),
        ).addStep().addStep()
        val first = original.stepMedia.getValue(0).copy(localPhotoUri = "file:///first")
        val second = original.stepMedia.getValue(1).copy(timer = "120", note = "Đảo đều", localPhotoUri = "file:///second")
        val reduced = original.copy(steps = listOf("Rửa", "Nấu"), stepMedia = mapOf(0 to first, 1 to second))
            .removeStep(0)
        assertEquals(second.id, reduced.stepMedia.getValue(0).id)
        val recipe = requireNotNull(reduced.toRecipe("local", "Bếp nhà"))
        assertEquals("1.5 quả", recipe.ingredients.single().amount)
        assertEquals(120, recipe.stepMedia[0]?.timerSeconds)
        assertEquals("file:///second", recipe.stepMedia[0]?.localPhotoUri)
        assertEquals("Đảo đều", RecipeDraft.fromRecipe(recipe).stepMedia[0]?.note)
        for (quantity in listOf("-1", "0", "1/2", "1e2", "2 quả")) {
            assertFalse(reduced.copy(ingredients = listOf(RecipeIngredientDraft("Cà chua", quantity, "quả"))).isValid)
        }
    }

    @Test
    fun followingFeedStaysEmptyWithoutFollowedAuthors() {
        val source = com.foodsocial.app.data.local.sampleRecipes
        val section = com.foodsocial.app.features.feed.HomeRecipeSection.Recommended
        assertEquals(source, section.recipesFrom(source, null))
        assertTrue(section.recipesFrom(source, emptySet()).isEmpty())
        val author = requireNotNull(source.first().authorId)
        assertEquals(source.filter { it.authorId == author }.sortedByDescending { it.createdAt },
            section.recipesFrom(source, setOf(author)))
    }

    @Test
    fun allergyFilterDefaultsToProfileAndHonorsExplicitChoices() {
        val allergenId = 27
        val dish = recipe.copy(ingredients = listOf(RecipeIngredient("Alias", "1", catalogId = allergenId)))
        val defaults = RecipeFilters()
        val offPreset = defaults.copy(excludeAllergies = false)
        val onPreset = defaults.copy(excludeAllergies = true)
        assertFalse(defaults.avoidsAllergies(false))
        assertTrue(defaults.avoidsAllergies(true))
        assertTrue(filterRecipes(listOf(dish), "", defaults, emptySet(), setOf(allergenId)).isEmpty())
        assertEquals(listOf(dish), filterRecipes(listOf(dish), "", offPreset, emptySet(), setOf(allergenId)))
        assertTrue(filterRecipes(listOf(dish), "", onPreset, emptySet(), setOf(allergenId)).isEmpty())
        assertEquals(listOf(dish), filterRecipes(listOf(dish), "", onPreset, emptySet()))
        assertNull(defaults.excludeAllergies)
    }

    @Test
    fun discoveryFiltersAndSortsFixturesAndPreservesAccentlessSearch() {
        val tofu = sampleRecipes.first { it.id == "tomato-tofu" }
        val input = listOf(recipe, tofu)
        val filters = RecipeFilters(maxMinutes = 30, minRating = 4.0, sort = RecipeSort.Rating)
        assertEquals(listOf(recipe), filterRecipes(input, "hanh la va gia vi", RecipeFilters(), emptySet()))
        assertTrue(filterRecipes(input, "hanh la va gia vi", filters, emptySet()).isEmpty())
        assertEquals(listOf(tofu), filterRecipes(input, "", filters, setOf(ingredientKey("Trứng gà"))))
        assertEquals(listOf(tofu, recipe), filterRecipes(input, "ca chua", filters, emptySet()))
        assertEquals(listOf(tofu), filterRecipes(input, "", filters.copy(dietaryIds = listOf(DietaryRegime.Vegan.id)), emptySet()))
        assertEquals(listOf(tofu), filterRecipes(input, "", filters.copy(excludeAllergies = true), setOf(ingredientKey("Trứng gà"))))
    }
}
