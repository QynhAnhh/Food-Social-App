package com.foodsocial.app.core.firebase

import com.foodsocial.app.core.network.CookMateBackendClient
import com.foodsocial.app.core.network.FavoriteToggleApiResult
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Đồng bộ số lượt thả tim theo thời gian thực qua Firebase Realtime Database:
 * - Gọi POST /api/v1/recipes/:id/favorite khi người dùng bấm tim.
 * - Lắng nghe đường dẫn recipes/<recipeId>/favoritesCount (kiểu Long).
 */
object RealtimeFavoritesManager {

    /**
     * Lắng nghe trực tiếp recipes/<recipeId>/favoritesCount (kiểu Long) từ Firebase Realtime Database.
     */
    fun observeFavoritesCount(recipeId: String): Flow<Long?> = callbackFlow {
        val ref = runCatching {
            Firebase.database.reference
                .child("recipes")
                .child(recipeId)
                .child("favoritesCount")
        }.getOrNull()

        if (ref == null) {
            trySend(null)
            close()
            return@callbackFlow
        }

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val value = when (val raw = snapshot.value) {
                    is Long -> raw
                    is Number -> raw.toLong()
                    is String -> raw.toLongOrNull()
                    else -> null
                }
                trySend(value)
            }

            override fun onCancelled(error: DatabaseError) {
                FirebaseTelemetry.recordNonFatal("rtdb_favorites_cancelled", error.toException())
            }
        }

        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    /**
     * Bấm tim: gọi POST /api/v1/recipes/:id/favorite để lưu PostgreSQL và đồng bộ Realtime DB.
     */
    suspend fun toggleFavoriteRemote(recipeId: String): Result<FavoriteToggleApiResult>? {
        val idToken = FirebaseAuthManager.getFreshIdToken() ?: return null
        val result = CookMateBackendClient.toggleRecipeFavorite(recipeId, idToken)
        result.onFailure { err ->
            FirebaseTelemetry.recordNonFatal("toggle_favorite_api", err)
        }
        return result
    }
}
