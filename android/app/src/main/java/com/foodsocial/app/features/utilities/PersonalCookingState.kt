package com.foodsocial.app.features.utilities

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.foodsocial.app.data.local.sampleIngredients
import com.foodsocial.app.domain.model.*
import com.foodsocial.app.features.recipe_creation.RecipeDraft
import java.util.UUID

internal data class RecipeEdit(
    val recipeId: String,
    val original: RecipeDraft,
    val draft: RecipeDraft,
    val sourceRecipe: Recipe? = null,
    val editAccount: String? = null,
)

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

    fun saveRecipe(
        author: String,
        account: String? = null,
        catalog: List<Ingredient> = sampleIngredients,
    ): Recipe? {
        val recipe = draft.toRecipe("personal-${UUID.randomUUID()}", author, catalog)
            ?.copy(authorId = account?.let { "local-$it" }) ?: return null
        recipeOwners = recipeOwners + (recipe.id to account)
        recipes = listOf(recipe) + recipes
        draft = RecipeDraft()
        return recipe
    }

    fun replaceRecipe(oldId: String, remote: Recipe, account: String? = null) {
        val resolvedAccount = account ?: recipeOwners[oldId]
        val exists = recipes.any { it.id == oldId || it.id == remote.id }
        recipes = if (exists) {
            recipes.map { if (it.id == oldId || it.id == remote.id) remote else it }
        } else {
            listOf(remote) + recipes
        }
        recipeOwners = (recipeOwners - oldId) + (remote.id to resolvedAccount)
    }

    fun recipesFor(account: String?): List<Recipe> = recipes.filter { recipeOwners[it.id] == account }

    fun renameRecipeAuthor(account: String?, name: String) {
        recipes = recipes.map { if (recipeOwners[it.id] == account) it.copy(author = name) else it }
    }

    private fun ownedRecipe(id: String, account: String?): Recipe? =
        if (account != null && recipeOwners[id] == account) recipes.firstOrNull { it.id == id } else null

    fun beginRecipeEdit(id: String, account: String?): Boolean {
        val recipe = ownedRecipe(id, account) ?: return false
        return beginRecipeEdit(recipe, account)
    }

    fun beginRecipeEdit(recipe: Recipe, account: String?): Boolean {
        if (account == null) return false
        val initial = RecipeDraft.fromRecipe(recipe)
        recipeEdit = RecipeEdit(recipe.id, initial, initial, sourceRecipe = recipe, editAccount = account)
        return true
    }

    fun changeRecipeEdit(draft: RecipeDraft) {
        recipeEdit = recipeEdit?.copy(draft = draft)
    }

    fun cancelRecipeEdit() {
        recipeEdit = null
    }

    fun previewRecipeEdit(
        account: String?,
        catalog: List<Ingredient> = sampleIngredients,
    ): Recipe? {
        if (account == null) return null
        val edit = recipeEdit ?: return null
        val original = ownedRecipe(edit.recipeId, account)
            ?: edit.sourceRecipe?.takeIf { edit.editAccount == account }
            ?: return null
        val updated = edit.draft.toRecipe(original.id, original.author, catalog) ?: return null
        return updated.copy(
            authorId = original.authorId,
            isPublic = original.isPublic,
            status = original.status,
            createdAt = original.createdAt,
            followedAuthor = original.followedAuthor,
            rating = original.rating,
            ratingCount = original.ratingCount,
            averageRating = original.averageRating,
        )
    }

    fun saveRecipeEdit(
        account: String?,
        catalog: List<Ingredient> = sampleIngredients,
        remoteReplacement: Recipe? = null,
    ): Boolean {
        val updated = remoteReplacement ?: previewRecipeEdit(account, catalog) ?: return false
        val editId = recipeEdit?.recipeId ?: updated.id
        if (recipes.any { it.id == editId || it.id == updated.id }) {
            recipes = recipes.map { if (it.id == editId || it.id == updated.id) updated else it }
        } else if (account != null) {
            recipes = listOf(updated) + recipes
            recipeOwners = recipeOwners + (updated.id to account)
        }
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
