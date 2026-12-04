package com.foodsocial.app.core.network

import com.foodsocial.app.domain.model.Ingredient
import com.foodsocial.app.domain.model.IngredientCategory
import com.foodsocial.app.domain.model.RecipeIngredient
import com.foodsocial.app.domain.model.RecipeStatus
import com.foodsocial.app.domain.model.ShoppingItem
import com.foodsocial.app.features.notification.NotificationTarget
import com.foodsocial.app.features.smart_fridge.FridgeInventory
import org.junit.Assert.*
import org.junit.Test
import java.math.BigDecimal

class BackendLogicTest {

    @Test
    fun fridgeCategoryParsesDtoFallsBackToCatalogThenOther() {
        val catalog = mapOf(
            1 to IngredientCategory.Meat,
            2 to IngredientCategory.Greens,
        )
        assertEquals(IngredientCategory.Seafood, resolveFridgeCategory("Hải sản", 1, catalog))
        assertEquals(IngredientCategory.Seasoning, resolveFridgeCategory("Gia vị & nước chấm", null, catalog))
        assertEquals(IngredientCategory.Meat, resolveFridgeCategory(null, 1, catalog))
        assertEquals(IngredientCategory.Greens, resolveFridgeCategory("   ", 2, catalog))
        assertEquals(IngredientCategory.Greens, resolveFridgeCategory("null", 2, catalog))
        assertEquals(IngredientCategory.Other, resolveFridgeCategory(null, 999, catalog))
        assertEquals(IngredientCategory.Other, resolveFridgeCategory("UnknownGroup", null, catalog))
    }

    @Test
    fun fridgeSyncUsesPutForServerItemsAndPostOnlyForGenuinelyNew() {
        val serverUuid = "550e8400-e29b-41d4-a716-446655440000"
        val serverBeef = Ingredient(
            id = serverUuid,
            name = "Thịt bò",
            category = IngredientCategory.Meat,
            catalogId = 10,
            quantity = BigDecimal(200),
            unit = "g",
        )
        val localTempId = newLocalId()
        assertTrue(isLocalId(localTempId))
        assertFalse(isLocalId(serverUuid))

        // Editing an item that already has its server UUID -> UpdateQuantity (PUT)
        val editById = serverBeef.copy(quantity = BigDecimal(500))
        assertEquals(
            FridgeSyncAction.UpdateQuantity(serverUuid, 500.0),
            decideFridgeSyncAction(editById, listOf(serverBeef), listOf(serverBeef)),
        )

        // Editing an item that has a local temp id but matches catalogId on server -> UpdateQuantity (PUT)
        val editByCatalog = serverBeef.copy(id = localTempId, quantity = BigDecimal(350))
        assertEquals(
            FridgeSyncAction.UpdateQuantity(serverUuid, 350.0),
            decideFridgeSyncAction(editByCatalog, listOf(editByCatalog), listOf(serverBeef)),
        )

        // Brand new item with local temp id (length > 36) -> CreateNew (POST), never PUT 404
        val brandNew = Ingredient(
            id = localTempId,
            name = "Cà chua",
            category = IngredientCategory.Fruits,
            catalogId = 25,
            quantity = BigDecimal(3),
            unit = "quả",
        )
        assertEquals(
            FridgeSyncAction.CreateNew(25, 3.0),
            decideFridgeSyncAction(brandNew, listOf(brandNew), listOf(serverBeef)),
        )

        // Item without catalogId and without server id -> None
        val unmapped = brandNew.copy(catalogId = null)
        assertEquals(
            FridgeSyncAction.None,
            decideFridgeSyncAction(unmapped, emptyList(), emptyList()),
        )
    }

    @Test
    fun fridgeReplaceItemSwapsLocalIdForServerIdAndPreservesSelection() {
        val tempId = newLocalId()
        val local = Ingredient(tempId, "Trứng gà", IngredientCategory.Eggs, catalogId = 5, quantity = BigDecimal(2))
        val remote = local.copy(id = "550e8400-e29b-41d4-a716-446655440001", quantity = BigDecimal(6))
        val inv = FridgeInventory().upsert(local).toggle(local).replaceItem(tempId, remote)
        assertEquals(listOf(remote), inv.ingredients)
        assertEquals(setOf(remote.id), inv.selectedIds)
    }

    @Test
    fun shoppingSaveActionTreatsLocalIdsAsCreateAndServerIdsAsUpdate() {
        val localItem = ShoppingItem("Hành lá", BigDecimal(2), "nhánh")
        assertTrue(isLocalId(localItem.id))
        assertEquals(ShoppingSyncAction.CREATE, decideShoppingSaveAction(localItem, emptyList()))
        assertEquals(ShoppingSyncAction.CREATE, decideShoppingSaveAction(localItem, listOf(localItem)))

        val serverItem = localItem.copy(id = "660e8400-e29b-41d4-a716-446655440000")
        assertFalse(isLocalId(serverItem.id))
        assertEquals(ShoppingSyncAction.UPDATE, decideShoppingSaveAction(serverItem, listOf(serverItem)))
    }

    @Test
    fun prepareRecipeIngredientsDetectsMissingCatalogAndDeduplicatesBySumming() {
        assertEquals(RecipeIngredientsPrepResult.Empty, prepareRecipeIngredientsForBackend(emptyList()))

        val missing = prepareRecipeIngredientsForBackend(
            listOf(
                RecipeIngredient("Thịt bò", "200 g", catalogId = 1),
                RecipeIngredient("Gia vị bí truyền", "1 thìa", catalogId = null),
            ),
        )
        assertEquals(
            RecipeIngredientsPrepResult.MissingCatalog(listOf("Gia vị bí truyền")),
            missing,
        )

        val valid = prepareRecipeIngredientsForBackend(
            listOf(
                RecipeIngredient("Thịt bò", "200 g", catalogId = 1, note = "Thái mỏng"),
                RecipeIngredient("Cà chua", "2 quả", catalogId = 2),
                RecipeIngredient("Thịt bò", "150,5 g", catalogId = 1, note = "Ướp trước"),
            ),
        )
        assertTrue(valid is RecipeIngredientsPrepResult.Valid)
        val items = (valid as RecipeIngredientsPrepResult.Valid).items
        assertEquals(2, items.size)
        assertEquals(1, items[0].ingredientId)
        assertEquals(350.5, items[0].quantity, 0.0001)
        assertEquals("Thái mỏng; Ướp trước", items[0].note)
        assertEquals(2, items[1].ingredientId)
        assertEquals(2.0, items[1].quantity, 0.0001)
    }

    @Test
    fun remoteImageUrlValidationRejectsDataUrls() {
        assertTrue(isValidRemoteImageUrl("https://res.cloudinary.com/demo/image.jpg"))
        assertTrue(isValidRemoteImageUrl("http://localhost:3000/img.png"))
        assertFalse(isValidRemoteImageUrl("data:image/jpeg;base64,/9j/4AAQ"))
        assertFalse(isValidRemoteImageUrl("file:///storage/emulated/0/img.jpg"))
        assertFalse(isValidRemoteImageUrl(""))
        assertFalse(isValidRemoteImageUrl(null))
    }

    @Test
    fun recipeStatusDoesNotMapPendingReviewOrUnknownToPublished() {
        assertEquals(RecipeStatus.PUBLISHED, parseRecipeStatus("PUBLISHED"))
        assertEquals(RecipeStatus.HIDDEN, parseRecipeStatus("HIDDEN"))
        assertEquals(RecipeStatus.DRAFT, parseRecipeStatus("DRAFT"))
        assertEquals(RecipeStatus.DRAFT, parseRecipeStatus("PENDING_REVIEW"))
        assertEquals(RecipeStatus.DRAFT, parseRecipeStatus("UNKNOWN_STATUS"))
        assertEquals(RecipeStatus.DRAFT, parseRecipeStatus(null))
    }

    @Test
    fun followHttpResultTreats409OnFollowAnd404OnUnfollowAsSuccess() {
        assertEquals(true, resolveFollowHttpResult(follow = true, statusCode = 200))
        assertEquals(true, resolveFollowHttpResult(follow = true, statusCode = 409))
        assertNull(resolveFollowHttpResult(follow = true, statusCode = 404))
        assertEquals(false, resolveFollowHttpResult(follow = false, statusCode = 200))
        assertEquals(false, resolveFollowHttpResult(follow = false, statusCode = 404))
        assertNull(resolveFollowHttpResult(follow = false, statusCode = 500))
    }

    @Test
    fun notificationTargetMapsNewFollowerToProfileAndRecipeEventsToRecipe() {
        assertEquals(
            NotificationTarget.Profile("user-123"),
            resolveNotificationTarget("NEW_FOLLOWER", referenceId = "user-123", dataRecipeId = null, dataFollowerId = null),
        )
        assertEquals(
            NotificationTarget.Profile("follower-456"),
            resolveNotificationTarget("NEW_FOLLOWER", referenceId = "ref-1", dataRecipeId = null, dataFollowerId = "follower-456"),
        )
        assertEquals(
            NotificationTarget.Recipe("recipe-789"),
            resolveNotificationTarget("NEW_COMMENT", referenceId = "recipe-789", dataRecipeId = null, dataFollowerId = null),
        )
        assertEquals(
            NotificationTarget.Recipe("recipe-999"),
            resolveNotificationTarget("NEW_RATING", referenceId = null, dataRecipeId = "recipe-999", dataFollowerId = null),
        )
    }
}
