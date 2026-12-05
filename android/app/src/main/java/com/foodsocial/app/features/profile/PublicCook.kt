package com.foodsocial.app.features.profile

import com.foodsocial.app.domain.model.Recipe

internal data class PublicCook(
    val id: String,
    val nickname: String,
    val name: String,
    val bio: String,
    val followersCount: Int,
    val followingCount: Int,
    val avatarUri: String? = null,
)

internal val sampleCooks = listOf(
    PublicCook("sample-an", "bepnhaan", "Bếp nhà An", "Yêu nấu ăn và chia sẻ những món ngon mỗi ngày.", 128, 45),
    PublicCook("sample-cookmate", "bepcookmate", "Bếp CookMate", "Công thức dễ làm cho những bữa cơm tại nhà.", 95, 21),
    PublicCook("sample-minh", "gocbepminh", "Góc bếp Minh", "Ghi lại những món ngon từ căn bếp nhỏ.", 38, 16),
)

internal fun publishedRecipes(recipes: List<Recipe>, authorId: String): List<Recipe> =
    recipes.filter { it.authorId == authorId && it.isPublic }

internal fun toggleFollow(ids: Set<String>, viewerId: String?, authorId: String): Set<String> =
    when {
        viewerId == null || viewerId == authorId -> ids
        authorId in ids -> ids - authorId
        else -> ids + authorId
    }
