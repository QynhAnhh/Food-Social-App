package com.foodsocial.app.features.utilities

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.foodsocial.app.domain.model.*
import com.foodsocial.app.features.recipe_creation.RecipeDraft
import java.util.UUID

internal data class RecipeEdit(val recipeId: String, val original: RecipeDraft, val draft: RecipeDraft)

internal class PersonalCookingState(
    val interactions: com.foodsocial.app.features.recipe_detail.RecipeInteractions =
        com.foodsocial.app.features.recipe_detail.RecipeInteractions(),
) : ViewModel() {
    var draft by mutableStateOf(RecipeDraft())
    var recipes by mutableStateOf(emptyList<Recipe>())
        private set
    private var recipeOwners by mutableStateOf(emptyMap<String, String?>())
    var recipeEdit by mutableStateOf<RecipeEdit?>(null)
        private set
    var shopping by mutableStateOf(emptyList<ShoppingItem>())
        private set

    fun addShopping(items: List<ShoppingItem>) {
        shopping = items.fold(shopping) { list, item -> list.addShoppingItem(item) }
    }

    fun replaceShopping(items: List<ShoppingItem>) {
        shopping = items
    }

    fun replaceShoppingItem(localId: String, remote: ShoppingItem) {
        shopping = shopping.map { if (it.id == localId) remote else it }
    }

    fun saveShopping(item: ShoppingItem) {
        if (shopping.any { it.id == item.id }) {
            shopping = shopping.map { if (it.id == item.id) it.copy(quantity = item.quantity, unit = item.unit) else it }
        } else {
            addShopping(listOf(item))
        }
    }

    fun toggleShopping(item: ShoppingItem) {
        shopping = shopping.map { if (it.id == item.id) it.copy(purchased = !it.purchased) else it }
    }

    fun clearPurchasedShopping(): Int {
        val before = shopping.size
        shopping = shopping.filterNot { it.purchased }
        return before - shopping.size
    }

    fun removeShopping(item: ShoppingItem) {
        shopping = shopping.filterNot { it.id == item.id }
    }

    fun saveRecipe(author: String, account: String? = null): Recipe? {
        val recipe = draft.toRecipe("personal-${UUID.randomUUID()}", author)
            ?.copy(authorId = account?.let { "local-$it" }) ?: return null
        recipeOwners = recipeOwners + (recipe.id to account)
        recipes = listOf(recipe) + recipes
        draft = RecipeDraft()
        return recipe
    }

    fun recipesFor(account: String?): List<Recipe> = recipes.filter { recipeOwners[it.id] == account }

    fun renameRecipeAuthor(account: String?, name: String) {
        recipes = recipes.map { if (recipeOwners[it.id] == account) it.copy(author = name) else it }
    }

    private fun ownedRecipe(id: String, account: String?): Recipe? =
        if (account != null && recipeOwners[id] == account) recipes.firstOrNull { it.id == id } else null

    fun beginRecipeEdit(id: String, account: String?): Boolean {
        val recipe = ownedRecipe(id, account) ?: return false
        val initial = RecipeDraft.fromRecipe(recipe)
        recipeEdit = RecipeEdit(id, initial, initial)
        return true
    }

    fun changeRecipeEdit(draft: RecipeDraft) {
        recipeEdit = recipeEdit?.copy(draft = draft)
    }

    fun cancelRecipeEdit() {
        recipeEdit = null
    }

    fun previewRecipeEdit(account: String?): Recipe? {
        val edit = recipeEdit ?: return null
        val original = ownedRecipe(edit.recipeId, account) ?: return null
        val updated = edit.draft.toRecipe(original.id, original.author) ?: return null
        return updated.copy(
            authorId = original.authorId,
            isPublic = original.isPublic,
            createdAt = original.createdAt,
            followedAuthor = original.followedAuthor,
            rating = original.rating,
            ratingCount = original.ratingCount,
            averageRating = original.averageRating,
        )
    }

    fun saveRecipeEdit(account: String?): Boolean {
        val updated = previewRecipeEdit(account) ?: return false
        recipes = recipes.map { if (it.id == updated.id) updated else it }
        cancelRecipeEdit()
        return true
    }

    fun deleteRecipe(id: String, account: String?): Boolean {
        if (ownedRecipe(id, account) == null) return false
        recipes = recipes.filterNot { it.id == id }
        recipeOwners = recipeOwners - id
        if (recipeEdit?.recipeId == id) cancelRecipeEdit()
        interactions.removeRecipe(id)
        return true
    }

    fun reset(keepPublishedRecipes: Boolean = false) {
        shopping = emptyList()
        recipes = if (keepPublishedRecipes) recipes.filter { it.authorId != null && it.isPublic } else emptyList()
        recipeOwners = recipeOwners.filterKeys { id -> recipes.any { it.id == id } }
        cancelRecipeEdit()
        draft = RecipeDraft()
    }
}
