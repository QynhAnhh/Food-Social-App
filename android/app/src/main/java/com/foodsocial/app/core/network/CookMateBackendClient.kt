package com.foodsocial.app.core.network

import android.content.Context
import android.net.Uri
import com.foodsocial.app.BuildConfig
import com.foodsocial.app.core.firebase.FirebaseTelemetry
import com.foodsocial.app.domain.model.CatalogRecipeCategory
import com.foodsocial.app.domain.model.DietaryRegime
import com.foodsocial.app.domain.model.Ingredient
import com.foodsocial.app.domain.model.IngredientCategory
import com.foodsocial.app.domain.model.Recipe
import com.foodsocial.app.domain.model.RecipeIngredient
import com.foodsocial.app.domain.model.RecipeStatus
import com.foodsocial.app.domain.model.RecipeStepMedia
import com.foodsocial.app.domain.model.ShoppingItem
import com.foodsocial.app.domain.model.ShoppingSource
import com.foodsocial.app.domain.model.standardUnit
import com.foodsocial.app.features.notification.NotificationTarget
import com.foodsocial.app.features.notification.SampleNotification
import com.foodsocial.app.features.profile.PublicCook
import com.foodsocial.app.features.search_filter.FilterPreset
import com.foodsocial.app.features.search_filter.RecipeFilters
import com.foodsocial.app.features.search_filter.RecipeSort
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

data class GoogleSyncResult(
    val userId: String,
    val email: String,
    val fullName: String,
    val nickname: String?,
    val avatarUrl: String?,
    val requireNicknameSetup: Boolean,
)

data class UserProfileApiResult(
    val id: String,
    val email: String,
    val fullName: String,
    val nickname: String?,
    val avatarUrl: String?,
    val bio: String?,
    val followersCount: Int,
    val followingCount: Int,
)

data class FavoriteToggleApiResult(
    val recipeId: String,
    val isFavorited: Boolean,
    val favoritesCount: Long,
)

data class RatingApiResult(
    val rating: Int?,
    val averageRating: Double,
    val ratingCount: Int,
)

data class RecipeCommentItem(
    val id: String,
    val recipeId: String,
    val userId: String,
    val authorName: String,
    val authorNickname: String?,
    val authorAvatarUrl: String?,
    val content: String?,
    val imageUrls: List<String>,
    val createdAt: Long,
)

internal data class DbRecipesBundle(
    val recipes: List<Recipe>,
    val cooks: List<PublicCook>,
    val page: Int = 1,
    val totalPages: Int = 1,
)

internal data class DbNotificationsBundle(
    val items: List<SampleNotification>,
    val readIds: Set<String>,
)

data class RemoteCategory(
    val id: Int,
    val name: String,
    val slug: String,
)

data class RemoteDietaryRegime(
    val id: Int,
    val name: String,
    val slug: String,
)

/**
 * HTTP client đồng bộ toàn bộ dữ liệu giữa Android và Food Social Backend API (/api/v1).
 */
object CookMateBackendClient {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val baseUrl: String = BuildConfig.API_BASE_URL.trimEnd('/')

    @Volatile
    private var cachedCatalogCategories: Map<Int, IngredientCategory> = emptyMap()

    private fun throwBackendError(code: Int, bodyStr: String, fallback: String): Nothing {
        val backendMsg = runCatching {
            JSONObject(bodyStr).optString("message").takeIf { it.isNotBlank() && it != "null" }
        }.getOrNull()
        throw BackendApiException(
            statusCode = code,
            backendMessage = backendMsg,
            message = backendMsg ?: "$fallback ($code)",
        )
    }

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    // ==================== RECIPES & FEED ====================

    internal suspend fun fetchRecipes(
        page: Int = 1,
        limit: Int = 20,
        idToken: String? = null,
    ): Result<DbRecipesBundle> =
        FirebaseTelemetry.traceSuspend("api_fetch_recipes") {
            withContext(Dispatchers.IO) {
                runCatching {
                    val reqBuilder = Request.Builder()
                        .url("$baseUrl/recipes?page=$page&limit=$limit&useDefaultFilter=false")
                        .get()
                    if (!idToken.isNullOrBlank()) {
                        reqBuilder.header("Authorization", "Bearer $idToken")
                    }
                    executeRecipesBundleRequest(reqBuilder.build())
                }
            }
        }

    internal suspend fun fetchMyRecipes(
        authorId: String,
        idToken: String,
    ): Result<List<Recipe>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url("$baseUrl/recipes?authorId=$authorId&status=ALL&limit=50&useDefaultFilter=false")
                    .header("Authorization", "Bearer $idToken")
                    .get()
                    .build()
                executeRecipesBundleRequest(request).recipes
            }
        }

    internal suspend fun fetchSocialFeed(
        page: Int = 1,
        limit: Int = 10,
        idToken: String,
    ): Result<DbRecipesBundle> =
        FirebaseTelemetry.traceSuspend("api_fetch_social_feed") {
            withContext(Dispatchers.IO) {
                runCatching {
                    val request = Request.Builder()
                        .url("$baseUrl/social/feed?page=$page&limit=$limit")
                        .header("Authorization", "Bearer $idToken")
                        .get()
                        .build()
                    executeRecipesBundleRequest(request)
                }
            }
        }

    private fun executeRecipesBundleRequest(request: Request): DbRecipesBundle {
        httpClient.newCall(request).execute().use { response ->
            val bodyStr = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                error("Fetch recipes failed (${response.code}): $bodyStr")
            }
            val root = JSONObject(bodyStr)
            val data = root.optJSONObject("data")
            val items = data?.optJSONArray("items") ?: JSONArray()
            val pagination = data?.optJSONObject("pagination")
            val recipes = mutableListOf<Recipe>()
            val cooksMap = linkedMapOf<String, PublicCook>()

            for (i in 0 until items.length()) {
                val obj = items.optJSONObject(i) ?: continue
                recipes += parseRecipeObject(obj)
                obj.optJSONObject("author")?.let { authorObj ->
                    val authorId = authorObj.optString("id")
                    if (authorId.isNotBlank() && authorId !in cooksMap) {
                        cooksMap[authorId] = PublicCook(
                            id = authorId,
                            nickname = authorObj.optString("nickname").takeIf { it.isNotBlank() && it != "null" } ?: authorId,
                            name = authorObj.optString("fullName").ifBlank { "Đầu bếp CookMate" },
                            bio = authorObj.optString("bio").takeIf { it != "null" }.orEmpty(),
                            followersCount = 0,
                            followingCount = 0,
                            avatarUri = authorObj.optString("avatarUrl").takeIf { it.isNotBlank() && it != "null" },
                        )
                    }
                }
            }
            return DbRecipesBundle(
                recipes = recipes,
                cooks = cooksMap.values.toList(),
                page = pagination?.optInt("page", 1) ?: 1,
                totalPages = pagination?.optInt("totalPages", 1) ?: 1,
            )
        }
    }

    internal suspend fun fetchRecipeDetail(
        recipeId: String,
        idToken: String? = null,
    ): Result<Recipe> =
        FirebaseTelemetry.traceSuspend("api_fetch_recipe_detail") {
            withContext(Dispatchers.IO) {
                runCatching {
                    val reqBuilder = Request.Builder()
                        .url("$baseUrl/recipes/$recipeId")
                        .get()
                    if (!idToken.isNullOrBlank()) {
                        reqBuilder.header("Authorization", "Bearer $idToken")
                    }
                    httpClient.newCall(reqBuilder.build()).execute().use { response ->
                        val bodyStr = response.body?.string().orEmpty()
                        if (!response.isSuccessful) throwBackendError(response.code, bodyStr, "Không thể tải chi tiết công thức")
                        val root = JSONObject(bodyStr)
                        parseRecipeObject(root.getJSONObject("data"))
                    }
                }
            }
        }

    internal suspend fun createOrUpdateRecipe(
        recipe: Recipe,
        status: RecipeStatus,
        idToken: String,
        editingId: String? = null,
    ): Result<Recipe> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (recipe.steps.isEmpty()) {
                    error("Công thức cần có ít nhất một bước nấu.")
                }
                if (status == RecipeStatus.PUBLISHED && !isValidRemoteImageUrl(recipe.thumbnailUrl)) {
                    error("Cần có ảnh bìa hợp lệ để đăng công khai công thức.")
                }
                val preparedIngredients = when (val prep = prepareRecipeIngredientsForBackend(recipe.ingredients)) {
                    is RecipeIngredientsPrepResult.Empty ->
                        error("Công thức cần có ít nhất một nguyên liệu.")
                    is RecipeIngredientsPrepResult.MissingCatalog ->
                        error("Nguyên liệu chưa có trong danh mục hệ thống: ${prep.unmappedNames.joinToString(", ")}. Vui lòng chọn nguyên liệu từ danh mục.")
                    is RecipeIngredientsPrepResult.Valid -> prep.items
                }

                val payload = JSONObject().apply {
                    put("title", recipe.title)
                    put("description", recipe.description)
                    put("categoryId", recipe.catalogCategory.id)
                    put("cookingTime", recipe.minutes)
                    put("servings", recipe.servings)
                    put("status", status.name)
                    if (isValidRemoteImageUrl(recipe.thumbnailUrl)) {
                        put("thumbnailUrl", recipe.thumbnailUrl)
                    }
                    put("dietaryTagIds", JSONArray(recipe.dietaryRegimes.map { it.id }))
                    put(
                        "ingredients",
                        JSONArray().apply {
                            preparedIngredients.forEach { ing ->
                                put(
                                    JSONObject().apply {
                                        put("ingredientId", ing.ingredientId)
                                        put("quantity", ing.quantity)
                                        if (!ing.note.isNullOrBlank()) put("note", ing.note)
                                    },
                                )
                            }
                        },
                    )
                    put(
                        "steps",
                        JSONArray().apply {
                            recipe.steps.forEachIndexed { idx, stepText ->
                                val media = recipe.stepMedia[idx]
                                put(
                                    JSONObject().apply {
                                        put("stepNumber", idx + 1)
                                        put("instruction", stepText)
                                        media?.timerSeconds?.let { put("timerSeconds", it) }
                                        media?.imageUrl?.takeIf(::isValidRemoteImageUrl)?.let { put("imageUrl", it) }
                                    },
                                )
                            }
                        },
                    )
                }.toString()

                val builder = Request.Builder()
                    .header("Authorization", "Bearer $idToken")
                val request = if (editingId.isNullOrBlank()) {
                    builder.url("$baseUrl/recipes").post(payload.toRequestBody(jsonMediaType)).build()
                } else {
                    builder.url("$baseUrl/recipes/$editingId").put(payload.toRequestBody(jsonMediaType)).build()
                }

                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) throwBackendError(response.code, bodyStr, "Không thể lưu công thức")
                    val root = JSONObject(bodyStr)
                    parseRecipeObject(root.getJSONObject("data"))
                }
            }
        }

    suspend fun deleteRecipe(recipeId: String, idToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url("$baseUrl/recipes/$recipeId")
                    .header("Authorization", "Bearer $idToken")
                    .delete()
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) error("Delete recipe failed (${response.code})")
                }
            }
        }

    // ==================== MASTER DATA (INGREDIENTS, CATEGORIES, DIETARY) ====================

    internal suspend fun fetchStandardIngredients(limit: Int = 200): Result<List<Ingredient>> =
        FirebaseTelemetry.traceSuspend("api_fetch_ingredients") {
            withContext(Dispatchers.IO) {
                runCatching {
                    val request = Request.Builder()
                        .url("$baseUrl/ingredients?limit=$limit&isVerified=true")
                        .get()
                        .build()

                    httpClient.newCall(request).execute().use { response ->
                        val bodyStr = response.body?.string().orEmpty()
                        if (!response.isSuccessful) error("Fetch ingredients failed (${response.code}): $bodyStr")
                        val root = JSONObject(bodyStr)
                        val arr = root.optJSONArray("data") ?: JSONArray()
                        val list = mutableListOf<Ingredient>()
                        for (i in 0 until arr.length()) {
                            val obj = arr.optJSONObject(i) ?: continue
                            val catalogId = obj.optInt("id", -1).takeIf { it > 0 } ?: continue
                            val name = obj.optString("name").trim()
                            if (name.isBlank()) continue
                            val category = mapIngredientCategory(obj.optString("category", "Other"))
                            val unit = obj.optString("standardUnit").takeIf { it.isNotBlank() && it != "null" }
                                ?: category.standardUnit
                            list += Ingredient(
                                id = "ing-$catalogId",
                                name = name,
                                category = category,
                                catalogId = catalogId,
                                quantity = BigDecimal.ONE,
                                unit = unit,
                            )
                        }
                        if (list.isNotEmpty()) {
                            cachedCatalogCategories = list.mapNotNull { ing ->
                                ing.catalogId?.let { it to ing.category }
                            }.toMap()
                        }
                        list
                    }
                }
            }
        }

    suspend fun createCustomIngredient(
        name: String,
        category: String,
        standardUnit: String,
        isAllergenCommon: Boolean,
        idToken: String,
    ): Result<Int> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = JSONObject()
                    .put("name", name)
                    .put("category", category)
                    .put("standardUnit", standardUnit)
                    .put("isAllergenCommon", isAllergenCommon)
                    .toString()
                val request = Request.Builder()
                    .url("$baseUrl/ingredients")
                    .header("Authorization", "Bearer $idToken")
                    .post(payload.toRequestBody(jsonMediaType))
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) error("Create ingredient failed (${response.code}): $bodyStr")
                    JSONObject(bodyStr).getJSONObject("data").getInt("id")
                }
            }
        }

    suspend fun fetchCategories(): Result<List<RemoteCategory>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url("$baseUrl/categories")
                    .get()
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) error("Fetch categories failed (${response.code}): $bodyStr")
                    val arr = JSONObject(bodyStr).optJSONArray("data") ?: JSONArray()
                    val list = mutableListOf<RemoteCategory>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val id = obj.optInt("id", -1).takeIf { it > 0 } ?: continue
                        val name = obj.optString("name").trim().ifBlank { continue }
                        val slug = obj.optString("slug").trim()
                        list += RemoteCategory(id = id, name = name, slug = slug)
                    }
                    list
                }
            }
        }

    suspend fun fetchDietaryRegimes(): Result<List<RemoteDietaryRegime>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url("$baseUrl/dietary-regimes")
                    .get()
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) error("Fetch dietary regimes failed (${response.code}): $bodyStr")
                    val arr = JSONObject(bodyStr).optJSONArray("data") ?: JSONArray()
                    val list = mutableListOf<RemoteDietaryRegime>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val id = obj.optInt("id", -1).takeIf { it > 0 } ?: continue
                        val name = obj.optString("name").trim().ifBlank { continue }
                        val slug = obj.optString("slug").trim()
                        list += RemoteDietaryRegime(id = id, name = name, slug = slug)
                    }
                    list
                }
            }
        }

    // ==================== RATINGS & COMMENTS (SEPARATED) ====================

    suspend fun fetchMyRecipeRating(recipeId: String, idToken: String): Result<Int?> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url("$baseUrl/social/recipes/$recipeId/ratings/me")
                    .header("Authorization", "Bearer $idToken")
                    .get()
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) error("Fetch my rating failed (${response.code})")
                    val data = JSONObject(bodyStr).optJSONObject("data")
                    data?.optInt("rating", 0)?.takeIf { it in 1..5 }
                }
            }
        }

    suspend fun upsertRecipeRating(recipeId: String, rating: Int, idToken: String): Result<RatingApiResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = JSONObject().put("rating", rating).toString()
                val request = Request.Builder()
                    .url("$baseUrl/social/recipes/$recipeId/ratings")
                    .header("Authorization", "Bearer $idToken")
                    .post(payload.toRequestBody(jsonMediaType))
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) throwBackendError(response.code, bodyStr, "Không thể lưu đánh giá")
                    val data = JSONObject(bodyStr).getJSONObject("data")
                    RatingApiResult(
                        rating = rating,
                        averageRating = data.optDouble("averageRating", 0.0),
                        ratingCount = data.optInt("ratingCount", 0),
                    )
                }
            }
        }

    suspend fun deleteMyRecipeRating(recipeId: String, idToken: String): Result<RatingApiResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url("$baseUrl/social/recipes/$recipeId/ratings/me")
                    .header("Authorization", "Bearer $idToken")
                    .delete()
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) throwBackendError(response.code, bodyStr, "Không thể xóa đánh giá")
                    val data = JSONObject(bodyStr).getJSONObject("data")
                    RatingApiResult(
                        rating = null,
                        averageRating = data.optDouble("averageRating", 0.0),
                        ratingCount = data.optInt("ratingCount", 0),
                    )
                }
            }
        }

    suspend fun fetchRecipeComments(
        recipeId: String,
        hasImage: Boolean = false,
        page: Int = 1,
        limit: Int = 20,
    ): Result<List<RecipeCommentItem>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "$baseUrl/social/recipes/$recipeId/comments?page=$page&limit=$limit" +
                    if (hasImage) "&hasImage=true" else ""
                val request = Request.Builder().url(url).get().build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) error("Fetch comments failed (${response.code}): $bodyStr")
                    val items = JSONObject(bodyStr).optJSONObject("data")?.optJSONArray("items") ?: JSONArray()
                    val list = mutableListOf<RecipeCommentItem>()
                    for (i in 0 until items.length()) {
                        val obj = items.optJSONObject(i) ?: continue
                        list += parseCommentObject(obj, recipeId)
                    }
                    list
                }
            }
        }

    suspend fun createRecipeComment(
        recipeId: String,
        content: String?,
        imageUrls: List<String>,
        idToken: String,
    ): Result<RecipeCommentItem> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = JSONObject().apply {
                    if (!content.isNullOrBlank()) put("content", content.trim())
                    if (imageUrls.isNotEmpty()) put("imageUrls", JSONArray(imageUrls.take(3)))
                }.toString()
                val request = Request.Builder()
                    .url("$baseUrl/social/recipes/$recipeId/comments")
                    .header("Authorization", "Bearer $idToken")
                    .post(payload.toRequestBody(jsonMediaType))
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) throwBackendError(response.code, bodyStr, "Không thể gửi bình luận")
                    parseCommentObject(JSONObject(bodyStr).getJSONObject("data"), recipeId)
                }
            }
        }

    suspend fun updateRecipeComment(
        commentId: String,
        content: String?,
        imageUrls: List<String>?,
        idToken: String,
    ): Result<RecipeCommentItem> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = JSONObject().apply {
                    if (content != null) put("content", content.trim())
                    if (imageUrls != null) put("imageUrls", JSONArray(imageUrls.take(3)))
                }.toString()
                val request = Request.Builder()
                    .url("$baseUrl/social/comments/$commentId")
                    .header("Authorization", "Bearer $idToken")
                    .patch(payload.toRequestBody(jsonMediaType))
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) throwBackendError(response.code, bodyStr, "Không thể cập nhật bình luận")
                    val obj = JSONObject(bodyStr).getJSONObject("data")
                    parseCommentObject(obj, obj.optString("recipeId"))
                }
            }
        }

    suspend fun deleteRecipeComment(commentId: String, idToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url("$baseUrl/social/comments/$commentId")
                    .header("Authorization", "Bearer $idToken")
                    .delete()
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) throwBackendError(response.code, bodyStr, "Không thể xóa bình luận")
                }
            }
        }

    // ==================== IMAGE UPLOAD (CLOUDINARY VIA BACKEND) ====================

    suspend fun uploadImageUri(
        context: Context,
        uriString: String,
        idToken: String,
    ): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (uriString.startsWith("http://") || uriString.startsWith("https://")) {
                    return@runCatching uriString
                }
                val uri = Uri.parse(uriString)
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: java.io.File(uri.path ?: uriString).takeIf { it.exists() }?.readBytes()
                    ?: error("Không thể đọc tệp ảnh để tải lên.")
                val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
                val multipart = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart(
                        "file",
                        "upload_${System.currentTimeMillis()}.jpg",
                        bytes.toRequestBody(mime.toMediaTypeOrNull()),
                    )
                    .build()
                val request = Request.Builder()
                    .url("$baseUrl/upload/image")
                    .header("Authorization", "Bearer $idToken")
                    .post(multipart)
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) throwBackendError(response.code, bodyStr, "Không thể tải ảnh lên máy chủ")
                    val url = JSONObject(bodyStr).getJSONObject("data").getString("url")
                    if (!isValidRemoteImageUrl(url)) {
                        error("Máy chủ trả về địa chỉ ảnh không hợp lệ.")
                    }
                    url
                }
            }
        }

    // ==================== FOLLOWERS / FOLLOWING ====================

    internal suspend fun fetchFollowList(userId: String, followers: Boolean): Result<List<PublicCook>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val suffix = if (followers) "followers" else "following"
                val request = Request.Builder()
                    .url("$baseUrl/social/users/$userId/$suffix?limit=50")
                    .get()
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) error("Fetch $suffix failed (${response.code})")
                    val items = JSONObject(bodyStr).optJSONObject("data")?.optJSONArray("items") ?: JSONArray()
                    val list = mutableListOf<PublicCook>()
                    for (i in 0 until items.length()) {
                        val obj = items.optJSONObject(i) ?: continue
                        val id = obj.optString("id").ifBlank { continue }
                        list += PublicCook(
                            id = id,
                            nickname = obj.optString("nickname").takeIf { it.isNotBlank() && it != "null" } ?: id,
                            name = obj.optString("fullName").ifBlank { "Đầu bếp CookMate" },
                            bio = obj.optString("bio").takeIf { it != "null" }.orEmpty(),
                            followersCount = 0,
                            followingCount = 0,
                            avatarUri = obj.optString("avatarUrl").takeIf { it.isNotBlank() && it != "null" },
                        )
                    }
                    list
                }
            }
        }

    internal suspend fun fetchPublicProfileStats(nickname: String): Result<Pair<Int, Int>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val encoded = android.net.Uri.encode(nickname.trim())
                val request = Request.Builder()
                    .url("$baseUrl/users/$encoded")
                    .get()
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) error("Fetch user stats failed (${response.code})")
                    val stats = JSONObject(bodyStr).optJSONObject("data")?.optJSONObject("stats")
                    val followers = stats?.optInt("followersCount", 0) ?: 0
                    val following = stats?.optInt("followingCount", 0) ?: 0
                    followers to following
                }
            }
        }

    // ==================== REPORTS (RECIPE & COMMENT) ====================

    suspend fun reportRecipe(
        recipeId: String,
        reason: String,
        details: String?,
        idToken: String,
    ): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = JSONObject().apply {
                    put("reason", reason)
                    if (!details.isNullOrBlank()) put("details", details.trim())
                }.toString()
                val request = Request.Builder()
                    .url("$baseUrl/reports/recipes/$recipeId")
                    .header("Authorization", "Bearer $idToken")
                    .post(payload.toRequestBody(jsonMediaType))
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) throwBackendError(response.code, bodyStr, "Không thể gửi báo cáo công thức")
                }
            }
        }

    suspend fun reportComment(
        commentId: String,
        reason: String,
        details: String?,
        idToken: String,
    ): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = JSONObject().apply {
                    put("reason", reason)
                    if (!details.isNullOrBlank()) put("details", details.trim())
                }.toString()
                val request = Request.Builder()
                    .url("$baseUrl/reports/comments/$commentId")
                    .header("Authorization", "Bearer $idToken")
                    .post(payload.toRequestBody(jsonMediaType))
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) throwBackendError(response.code, bodyStr, "Không thể gửi báo cáo bình luận")
                }
            }
        }

    // ==================== SHOPPING LIST ====================

    internal suspend fun fetchShoppingList(idToken: String): Result<List<ShoppingItem>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url("$baseUrl/shopping-list")
                    .header("Authorization", "Bearer $idToken")
                    .get()
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) error("Fetch shopping list failed (${response.code})")
                    val items = JSONObject(bodyStr).optJSONObject("data")?.optJSONArray("items") ?: JSONArray()
                    val list = mutableListOf<ShoppingItem>()
                    for (i in 0 until items.length()) {
                        val obj = items.optJSONObject(i) ?: continue
                        list += parseShoppingItemObject(obj)
                    }
                    list
                }
            }
        }

    suspend fun addRecipeToShoppingList(
        recipeId: String,
        servingsMultiplier: Double,
        idToken: String,
    ): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = JSONObject()
                    .put("subtractFridge", true)
                    .put("servingsMultiplier", servingsMultiplier)
                    .toString()
                val request = Request.Builder()
                    .url("$baseUrl/shopping-list/from-recipe/$recipeId")
                    .header("Authorization", "Bearer $idToken")
                    .post(payload.toRequestBody(jsonMediaType))
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) error("Add recipe to shopping list failed (${response.code})")
                }
            }
        }

    internal suspend fun addShoppingItem(
        item: ShoppingItem,
        idToken: String,
    ): Result<ShoppingItem> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = JSONObject().apply {
                    if (item.ingredientId != null) {
                        put("ingredientId", item.ingredientId)
                    } else {
                        put("customName", item.name)
                    }
                    put("quantity", item.quantity?.toDouble()?.takeIf { it > 0.0 } ?: 1.0)
                    if (item.unit.isNotBlank()) put("unit", item.unit)
                }.toString()
                val request = Request.Builder()
                    .url("$baseUrl/shopping-list")
                    .header("Authorization", "Bearer $idToken")
                    .post(payload.toRequestBody(jsonMediaType))
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) error("Add shopping item failed (${response.code}): $bodyStr")
                    parseShoppingItemObject(JSONObject(bodyStr).getJSONObject("data"))
                }
            }
        }

    internal suspend fun toggleShoppingItem(
        itemId: String,
        isChecked: Boolean,
        idToken: String,
    ): Result<ShoppingItem> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = JSONObject().put("isChecked", isChecked).toString()
                val request = Request.Builder()
                    .url("$baseUrl/shopping-list/$itemId/toggle")
                    .header("Authorization", "Bearer $idToken")
                    .patch(payload.toRequestBody(jsonMediaType))
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) error("Toggle shopping item failed (${response.code}): $bodyStr")
                    parseShoppingItemObject(JSONObject(bodyStr).getJSONObject("data"))
                }
            }
        }

    internal suspend fun updateShoppingItem(
        itemId: String,
        quantity: Double?,
        unit: String?,
        isChecked: Boolean?,
        idToken: String,
    ): Result<ShoppingItem> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = JSONObject().apply {
                    if (quantity != null && quantity > 0.0) put("quantity", quantity)
                    if (unit != null) put("unit", unit)
                    if (isChecked != null) put("isChecked", isChecked)
                }.toString()
                val request = Request.Builder()
                    .url("$baseUrl/shopping-list/$itemId")
                    .header("Authorization", "Bearer $idToken")
                    .patch(payload.toRequestBody(jsonMediaType))
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) error("Update shopping item failed (${response.code}): $bodyStr")
                    parseShoppingItemObject(JSONObject(bodyStr).getJSONObject("data"))
                }
            }
        }

    suspend fun deleteShoppingItem(itemId: String, idToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url("$baseUrl/shopping-list/$itemId")
                    .header("Authorization", "Bearer $idToken")
                    .delete()
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) error("Delete shopping item failed (${response.code})")
                }
            }
        }

    suspend fun clearCheckedShoppingItems(idToken: String): Result<Int> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url("$baseUrl/shopping-list/checked")
                    .header("Authorization", "Bearer $idToken")
                    .delete()
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) error("Clear checked shopping items failed (${response.code})")
                    JSONObject(bodyStr).optJSONObject("data")?.optInt("deletedCount", 0) ?: 0
                }
            }
        }

    // ==================== USER PROFILE, AVATAR & ALLERGIES ====================

    suspend fun uploadUserAvatar(
        context: Context,
        uriString: String,
        idToken: String,
    ): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (uriString.startsWith("http://") || uriString.startsWith("https://")) {
                    return@runCatching uriString
                }
                val uri = Uri.parse(uriString)
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: java.io.File(uri.path ?: uriString).takeIf { it.exists() }?.readBytes()
                    ?: error("Không thể đọc tệp ảnh đại diện.")
                val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
                val multipart = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart(
                        "avatar",
                        "avatar_${System.currentTimeMillis()}.jpg",
                        bytes.toRequestBody(mime.toMediaTypeOrNull()),
                    )
                    .build()
                val request = Request.Builder()
                    .url("$baseUrl/users/avatar")
                    .header("Authorization", "Bearer $idToken")
                    .post(multipart)
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) error("Upload avatar failed (${response.code}): $bodyStr")
                    JSONObject(bodyStr).getJSONObject("data").getString("avatarUrl")
                }
            }
        }

    suspend fun fetchMyProfileStats(idToken: String): Result<UserProfileApiResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url("$baseUrl/users/me")
                    .header("Authorization", "Bearer $idToken")
                    .get()
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) error("Fetch profile failed (${response.code}): $bodyStr")
                    val data = JSONObject(bodyStr).getJSONObject("data")
                    val stats = data.optJSONObject("stats")
                    UserProfileApiResult(
                        id = data.optString("id"),
                        email = data.optString("email"),
                        fullName = data.optString("fullName"),
                        nickname = data.optString("nickname").takeIf { it.isNotBlank() && it != "null" },
                        avatarUrl = data.optString("avatarUrl").takeIf { it.isNotBlank() && it != "null" },
                        bio = data.optString("bio").takeIf { it != "null" },
                        followersCount = stats?.optInt("followersCount", 0) ?: 0,
                        followingCount = stats?.optInt("followingCount", 0) ?: 0,
                    )
                }
            }
        }

    suspend fun updateUserProfile(
        fullName: String?,
        nickname: String?,
        bio: String?,
        avatarUrl: String?,
        idToken: String,
    ): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = JSONObject().apply {
                    if (!fullName.isNullOrBlank()) put("fullName", fullName.trim())
                    if (!nickname.isNullOrBlank()) put("nickname", nickname.trim().lowercase(Locale.ROOT))
                    if (bio != null) put("bio", bio.trim())
                    if (!avatarUrl.isNullOrBlank() && (avatarUrl.startsWith("http://") || avatarUrl.startsWith("https://"))) {
                        put("avatarUrl", avatarUrl)
                    }
                }.toString()
                val request = Request.Builder()
                    .url("$baseUrl/users/profile")
                    .header("Authorization", "Bearer $idToken")
                    .put(payload.toRequestBody(jsonMediaType))
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        val bodyStr = response.body?.string().orEmpty()
                        error("Update profile failed (${response.code}): $bodyStr")
                    }
                }
            }
        }

    suspend fun fetchMyAllergies(idToken: String): Result<List<Int>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url("$baseUrl/users/me/allergies")
                    .header("Authorization", "Bearer $idToken")
                    .get()
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) error("Fetch allergies failed (${response.code}): $bodyStr")
                    val arr = JSONObject(bodyStr).optJSONArray("data") ?: JSONArray()
                    val ids = mutableListOf<Int>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val id = obj.optInt("id", -1).takeIf { it > 0 } ?: continue
                        ids += id
                    }
                    ids
                }
            }
        }

    suspend fun updateMyAllergies(ingredientIds: List<Int>, idToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = JSONObject()
                    .put("ingredientIds", JSONArray(ingredientIds.distinct()))
                    .toString()
                val request = Request.Builder()
                    .url("$baseUrl/users/me/allergies")
                    .header("Authorization", "Bearer $idToken")
                    .put(payload.toRequestBody(jsonMediaType))
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) error("Update allergies failed (${response.code})")
                }
            }
        }

    // ==================== SAVED FILTERS ====================

    internal suspend fun fetchSavedFilters(idToken: String): Result<List<FilterPreset>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url("$baseUrl/saved-filters")
                    .header("Authorization", "Bearer $idToken")
                    .get()
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) error("Fetch saved filters failed (${response.code}): $bodyStr")
                    val arr = JSONObject(bodyStr).optJSONArray("data") ?: JSONArray()
                    val list = mutableListOf<FilterPreset>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        parseSavedFilterObject(obj)?.let { list += it }
                    }
                    list
                }
            }
        }

    internal suspend fun createSavedFilter(
        name: String,
        filters: RecipeFilters,
        isDefault: Boolean,
        idToken: String,
    ): Result<FilterPreset> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = buildSavedFilterPayload(name, filters, isDefault).toString()
                val request = Request.Builder()
                    .url("$baseUrl/saved-filters")
                    .header("Authorization", "Bearer $idToken")
                    .post(payload.toRequestBody(jsonMediaType))
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) error("Create saved filter failed (${response.code}): $bodyStr")
                    parseSavedFilterObject(JSONObject(bodyStr).getJSONObject("data"))
                        ?: error("Invalid saved filter payload")
                }
            }
        }

    internal suspend fun updateSavedFilter(
        preset: FilterPreset,
        idToken: String,
    ): Result<FilterPreset> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = buildSavedFilterPayload(preset.name, preset.filters, preset.isDefault).toString()
                val request = Request.Builder()
                    .url("$baseUrl/saved-filters/${preset.id}")
                    .header("Authorization", "Bearer $idToken")
                    .put(payload.toRequestBody(jsonMediaType))
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) error("Update saved filter failed (${response.code}): $bodyStr")
                    parseSavedFilterObject(JSONObject(bodyStr).getJSONObject("data"))
                        ?: preset
                }
            }
        }

    suspend fun setDefaultSavedFilter(filterId: String, idToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url("$baseUrl/saved-filters/$filterId/default")
                    .header("Authorization", "Bearer $idToken")
                    .patch("{}".toRequestBody(jsonMediaType))
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) error("Set default filter failed (${response.code})")
                }
            }
        }

    suspend fun deleteSavedFilter(filterId: String, idToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url("$baseUrl/saved-filters/$filterId")
                    .header("Authorization", "Bearer $idToken")
                    .delete()
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) error("Delete saved filter failed (${response.code})")
                }
            }
        }

    // ==================== FAVORITES, NOTIFICATIONS, FOLLOW, FRIDGE, AUTH ====================

    suspend fun fetchFavoriteRecipeIds(idToken: String): Result<List<String>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url("$baseUrl/recipes/favorites/my?limit=50")
                    .header("Authorization", "Bearer $idToken")
                    .get()
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) error("Fetch favorites failed (${response.code}): $bodyStr")
                    val root = JSONObject(bodyStr)
                    val dataObj = root.optJSONObject("data")
                    val arr = dataObj?.optJSONArray("items")
                        ?: dataObj?.optJSONArray("data")
                        ?: root.optJSONArray("data")
                        ?: JSONArray()
                    val ids = mutableListOf<String>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val id = obj.optString("id")
                        if (id.isNotBlank()) ids += id
                    }
                    ids
                }
            }
        }

    internal suspend fun fetchNotifications(idToken: String): Result<DbNotificationsBundle> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url("$baseUrl/notifications?limit=30")
                    .header("Authorization", "Bearer $idToken")
                    .get()
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) error("Fetch notifications failed (${response.code}): $bodyStr")
                    val root = JSONObject(bodyStr)
                    val itemsArr = root.optJSONObject("data")?.optJSONArray("items") ?: JSONArray()
                    val items = mutableListOf<SampleNotification>()
                    val readIds = mutableSetOf<String>()

                    for (i in 0 until itemsArr.length()) {
                        val obj = itemsArr.optJSONObject(i) ?: continue
                        val id = obj.optString("id").ifBlank { continue }
                        val title = obj.optString("title", "Thông báo")
                        val body = obj.optString("body", "")
                        if (obj.optBoolean("isRead", false)) readIds += id
                        val createdAt = parseIsoTimestamp(obj.optString("createdAt"))
                        val type = obj.optString("type")
                        val extraData = obj.optJSONObject("data")
                        val referenceId = obj.optString("referenceId").takeIf { it.isNotBlank() && it != "null" }
                        val target = resolveNotificationTarget(
                            type = type,
                            referenceId = referenceId,
                            dataRecipeId = extraData?.optString("recipeId"),
                            dataFollowerId = extraData?.optString("followerId")?.takeIf { it.isNotBlank() && it != "null" }
                                ?: extraData?.optString("userId"),
                        )
                        items += SampleNotification(
                            id = id,
                            title = title,
                            message = body,
                            receivedAt = createdAt,
                            target = target,
                        )
                    }
                    DbNotificationsBundle(items = items, readIds = readIds)
                }
            }
        }

    suspend fun markNotificationRead(notificationId: String, idToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url("$baseUrl/notifications/$notificationId/read")
                    .header("Authorization", "Bearer $idToken")
                    .patch("{}".toRequestBody(jsonMediaType))
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) error("Mark read failed (${response.code})")
                }
            }
        }

    suspend fun markAllNotificationsRead(idToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url("$baseUrl/notifications/read-all")
                    .header("Authorization", "Bearer $idToken")
                    .patch("{}".toRequestBody(jsonMediaType))
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) error("Mark all read failed (${response.code})")
                }
            }
        }

    suspend fun toggleFollowUser(userId: String, follow: Boolean, idToken: String): Result<Boolean> =
        withContext(Dispatchers.IO) {
            runCatching {
                val builder = Request.Builder()
                    .url("$baseUrl/social/users/$userId/follow")
                    .header("Authorization", "Bearer $idToken")
                val request = if (follow) {
                    builder.post("{}".toRequestBody(jsonMediaType)).build()
                } else {
                    builder.delete().build()
                }
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    resolveFollowHttpResult(follow, response.code)
                        ?: throwBackendError(response.code, bodyStr, "Không thể cập nhật theo dõi")
                }
            }
        }

    internal suspend fun fetchFridgeItems(
        idToken: String,
        catalogCategories: Map<Int, IngredientCategory> = emptyMap(),
    ): Result<List<Ingredient>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val mergedCatalog = if (catalogCategories.isEmpty()) cachedCatalogCategories else cachedCatalogCategories + catalogCategories
                val request = Request.Builder()
                    .url("$baseUrl/fridge/items")
                    .header("Authorization", "Bearer $idToken")
                    .get()
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) throwBackendError(response.code, bodyStr, "Không thể tải nguyên liệu tủ lạnh")
                    val arr = JSONObject(bodyStr).optJSONArray("data") ?: JSONArray()
                    val list = mutableListOf<Ingredient>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val id = obj.optString("id").ifBlank { continue }
                        val ingId = obj.optInt("ingredientId", -1).takeIf { it > 0 } ?: continue
                        val name = obj.optString("name").ifBlank { continue }
                        val qty = obj.optDouble("quantity", 1.0)
                        val unit = obj.optString("unit", "gram").takeIf { it.isNotBlank() && it != "null" } ?: "gram"
                        val rawCategory = obj.optString("category").takeIf { it.isNotBlank() && it != "null" }
                            ?: obj.optJSONObject("ingredient")?.optString("category")
                        list += Ingredient(
                            id = id,
                            name = name,
                            category = resolveFridgeCategory(rawCategory, ingId, mergedCatalog),
                            quantity = BigDecimal.valueOf(qty),
                            unit = unit,
                            catalogId = ingId,
                        )
                    }
                    list
                }
            }
        }

    internal suspend fun upsertFridgeItem(
        ingredientId: Int,
        quantity: Double,
        idToken: String,
        catalogCategories: Map<Int, IngredientCategory> = emptyMap(),
    ): Result<Ingredient> =
        withContext(Dispatchers.IO) {
            runCatching {
                val mergedCatalog = if (catalogCategories.isEmpty()) cachedCatalogCategories else cachedCatalogCategories + catalogCategories
                val payload = JSONObject()
                    .put("ingredientId", ingredientId)
                    .put("quantity", quantity)
                    .toString()
                val request = Request.Builder()
                    .url("$baseUrl/fridge/items")
                    .header("Authorization", "Bearer $idToken")
                    .post(payload.toRequestBody(jsonMediaType))
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) throwBackendError(response.code, bodyStr, "Không thể thêm nguyên liệu vào tủ lạnh")
                    val obj = JSONObject(bodyStr).getJSONObject("data")
                    val resolvedIngId = obj.optInt("ingredientId", ingredientId)
                    val rawCategory = obj.optString("category").takeIf { it.isNotBlank() && it != "null" }
                        ?: obj.optJSONObject("ingredient")?.optString("category")
                    Ingredient(
                        id = obj.optString("id"),
                        name = obj.optString("name"),
                        category = resolveFridgeCategory(rawCategory, resolvedIngId, mergedCatalog),
                        quantity = BigDecimal.valueOf(obj.optDouble("quantity", quantity)),
                        unit = obj.optString("unit", "gram").takeIf { it.isNotBlank() && it != "null" } ?: "gram",
                        catalogId = resolvedIngId,
                    )
                }
            }
        }

    internal suspend fun updateFridgeItem(
        fridgeItemId: String,
        quantity: Double,
        idToken: String,
        catalogCategories: Map<Int, IngredientCategory> = emptyMap(),
    ): Result<Ingredient> =
        withContext(Dispatchers.IO) {
            runCatching {
                val mergedCatalog = if (catalogCategories.isEmpty()) cachedCatalogCategories else cachedCatalogCategories + catalogCategories
                val payload = JSONObject()
                    .put("quantity", quantity)
                    .toString()
                val request = Request.Builder()
                    .url("$baseUrl/fridge/items/$fridgeItemId")
                    .header("Authorization", "Bearer $idToken")
                    .put(payload.toRequestBody(jsonMediaType))
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) throwBackendError(response.code, bodyStr, "Không thể cập nhật nguyên liệu tủ lạnh")
                    val obj = JSONObject(bodyStr).getJSONObject("data")
                    val resolvedIngId = obj.optInt("ingredientId", -1).takeIf { it > 0 }
                    val rawCategory = obj.optString("category").takeIf { it.isNotBlank() && it != "null" }
                        ?: obj.optJSONObject("ingredient")?.optString("category")
                    Ingredient(
                        id = obj.optString("id", fridgeItemId),
                        name = obj.optString("name"),
                        category = resolveFridgeCategory(rawCategory, resolvedIngId, mergedCatalog),
                        quantity = BigDecimal.valueOf(obj.optDouble("quantity", quantity)),
                        unit = obj.optString("unit", "gram").takeIf { it.isNotBlank() && it != "null" } ?: "gram",
                        catalogId = resolvedIngId,
                    )
                }
            }
        }

    suspend fun deleteFridgeItem(fridgeItemId: String, idToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url("$baseUrl/fridge/items/$fridgeItemId")
                    .header("Authorization", "Bearer $idToken")
                    .delete()
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) error("Fridge delete failed (${response.code})")
                }
            }
        }

    suspend fun syncGoogleLogin(idToken: String): Result<GoogleSyncResult> =
        FirebaseTelemetry.traceSuspend("api_google_login") {
            withContext(Dispatchers.IO) {
                runCatching {
                    val payload = JSONObject().put("idToken", idToken).toString()
                    val request = Request.Builder()
                        .url("$baseUrl/auth/google")
                        .post(payload.toRequestBody(jsonMediaType))
                        .build()

                    httpClient.newCall(request).execute().use { response ->
                        val bodyStr = response.body?.string().orEmpty()
                        if (!response.isSuccessful) error("Google login sync failed (${response.code}): $bodyStr")
                        val root = JSONObject(bodyStr)
                        val data = root.getJSONObject("data")
                        val user = data.getJSONObject("user")
                        GoogleSyncResult(
                            userId = user.getString("id"),
                            email = user.optString("email"),
                            fullName = user.optString("fullName"),
                            nickname = user.optString("nickname").takeIf { it.isNotBlank() && it != "null" },
                            avatarUrl = user.optString("avatarUrl").takeIf { it.isNotBlank() && it != "null" },
                            requireNicknameSetup = data.optBoolean("requireNicknameSetup", false),
                        )
                    }
                }
            }
        }

    suspend fun toggleRecipeFavorite(
        recipeId: String,
        idToken: String,
    ): Result<FavoriteToggleApiResult> =
        FirebaseTelemetry.traceSuspend("api_toggle_favorite") {
            withContext(Dispatchers.IO) {
                runCatching {
                    val request = Request.Builder()
                        .url("$baseUrl/recipes/$recipeId/favorite")
                        .header("Authorization", "Bearer $idToken")
                        .post("{}".toRequestBody(jsonMediaType))
                        .build()

                    httpClient.newCall(request).execute().use { response ->
                        val bodyStr = response.body?.string().orEmpty()
                        if (!response.isSuccessful) error("Toggle favorite failed (${response.code}): $bodyStr")
                        val data = JSONObject(bodyStr).getJSONObject("data")
                        FavoriteToggleApiResult(
                            recipeId = data.optString("recipeId", recipeId),
                            isFavorited = data.optBoolean("isFavorited", false),
                            favoritesCount = data.optLong("favoritesCount", 0L),
                        )
                    }
                }
            }
        }

    suspend fun registerFcmDeviceToken(
        fcmToken: String,
        idToken: String,
    ): Result<Unit> =
        FirebaseTelemetry.traceSuspend("api_register_fcm_token") {
            withContext(Dispatchers.IO) {
                runCatching {
                    val payload = JSONObject()
                        .put("token", fcmToken)
                        .put("platform", "android")
                        .toString()
                    val request = Request.Builder()
                        .url("$baseUrl/notifications/device-token")
                        .header("Authorization", "Bearer $idToken")
                        .post(payload.toRequestBody(jsonMediaType))
                        .build()
                    httpClient.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) error("Register FCM token failed (${response.code})")
                    }
                }
            }
        }

    suspend fun unregisterFcmDeviceToken(
        fcmToken: String,
        idToken: String,
    ): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = JSONObject().put("token", fcmToken).toString()
                val request = Request.Builder()
                    .url("$baseUrl/notifications/device-token")
                    .header("Authorization", "Bearer $idToken")
                    .delete(payload.toRequestBody(jsonMediaType))
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) error("Unregister FCM token failed (${response.code})")
                }
            }
        }

    private fun parseShoppingItemObject(obj: JSONObject): ShoppingItem {
        val sourcesArr = obj.optJSONArray("sources") ?: JSONArray()
        val sources = mutableListOf<ShoppingSource>()
        for (j in 0 until sourcesArr.length()) {
            val s = sourcesArr.optJSONObject(j) ?: continue
            val rId = s.optString("recipeId")
            val rTitle = s.optString("recipeTitle").takeIf { it.isNotBlank() && it != "null" } ?: "Công thức"
            sources += ShoppingSource(
                recipeId = rId,
                recipeTitle = rTitle,
                addedQuantity = s.optDouble("addedQuantity", 0.0)
                    .takeIf { it > 0 }?.let { BigDecimal.valueOf(it) },
            )
        }
        val qty = obj.optDouble("quantity", obj.optDouble("totalQuantity", 0.0))
            .takeIf { it > 0 }?.let { BigDecimal.valueOf(it) }
        return ShoppingItem(
            id = obj.optString("id"),
            name = obj.optString("name").takeIf { it.isNotBlank() && it != "null" }
                ?: obj.optString("customName", "Nguyên liệu"),
            quantity = qty,
            unit = obj.optString("unit").takeIf { it.isNotBlank() && it != "null" }
                ?: obj.optString("standardUnit", "").takeIf { it != "null" }.orEmpty(),
            purchased = obj.optBoolean("isChecked", obj.optBoolean("isPurchased", false)),
            ingredientId = obj.optInt("ingredientId", -1).takeIf { it > 0 },
            sources = sources,
        )
    }

    private fun buildSavedFilterPayload(
        name: String,
        filters: RecipeFilters,
        isDefault: Boolean,
    ): JSONObject = JSONObject().apply {
        put("name", name.trim())
        put("categoryId", filters.category?.id ?: JSONObject.NULL)
        put("dietaryRegimeIds", JSONArray(filters.dietaryIds))
        put("maxCookingTime", filters.maxMinutes ?: JSONObject.NULL)
        put("minRating", filters.minRating ?: JSONObject.NULL)
        put("excludeAllergies", filters.excludeAllergies ?: false)
        put(
            "sortBy",
            when (filters.sort) {
                RecipeSort.Newest -> "newest"
                RecipeSort.Rating -> "rating"
                RecipeSort.CookingTime -> "cooking_time"
            },
        )
        put("isDefault", isDefault)
    }

    private fun parseSavedFilterObject(obj: JSONObject): FilterPreset? {
        val id = obj.optString("id").takeIf { it.isNotBlank() && it != "null" } ?: return null
        val name = obj.optString("name").takeIf { it.isNotBlank() && it != "null" }
            ?: obj.optString("filterName").takeIf { it.isNotBlank() && it != "null" }
            ?: return null
        val catId = if (obj.isNull("categoryId")) null else obj.optInt("categoryId", -1).takeIf { it > 0 }
        val category = catId?.let { cid -> CatalogRecipeCategory.entries.firstOrNull { it.id == cid } }
        val maxMinutes = if (obj.isNull("maxCookingTime")) null else obj.optInt("maxCookingTime", 0).takeIf { it > 0 }
        val minRating = if (obj.isNull("minRating")) null else obj.optDouble("minRating", Double.NaN).takeIf { it.isFinite() && it > 0.0 }
        val dietArr = obj.optJSONArray("dietaryRegimeIds") ?: obj.optJSONArray("dietaryIds") ?: JSONArray()
        val dietIds = mutableListOf<Int>()
        for (i in 0 until dietArr.length()) {
            val d = dietArr.optInt(i, -1)
            if (d > 0) dietIds += d
        }
        val excludeAllergies = if (obj.has("excludeAllergies") && !obj.isNull("excludeAllergies")) {
            obj.optBoolean("excludeAllergies")
        } else null
        val sort = when (obj.optString("sortBy", "newest").lowercase(Locale.ROOT)) {
            "rating" -> RecipeSort.Rating
            "cooking_time", "cookingtime" -> RecipeSort.CookingTime
            else -> RecipeSort.Newest
        }
        return FilterPreset(
            id = id,
            name = name,
            filters = RecipeFilters(
                category = category,
                maxMinutes = maxMinutes,
                minRating = minRating,
                dietaryIds = dietIds,
                excludeAllergies = excludeAllergies,
                sort = sort,
            ),
            isDefault = obj.optBoolean("isDefault", false),
        )
    }

    private fun parseCommentObject(obj: JSONObject, fallbackRecipeId: String): RecipeCommentItem {
        val userObj = obj.optJSONObject("user")
        val urls = mutableListOf<String>()
        val arr = obj.optJSONArray("imageUrls")
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val u = arr.optString(i)
                if (u.isNotBlank() && u != "null") urls += u
            }
        }
        val legacy = obj.optString("imageUrl").takeIf { it.isNotBlank() && it != "null" }
        if (legacy != null && legacy !in urls) urls += legacy

        return RecipeCommentItem(
            id = obj.optString("id"),
            recipeId = obj.optString("recipeId", fallbackRecipeId),
            userId = obj.optString("userId", userObj?.optString("id").orEmpty()),
            authorName = userObj?.optString("fullName")?.takeIf { it.isNotBlank() && it != "null" }
                ?: userObj?.optString("nickname")?.takeIf { it.isNotBlank() && it != "null" }
                ?: "Thành viên CookMate",
            authorNickname = userObj?.optString("nickname")?.takeIf { it.isNotBlank() && it != "null" },
            authorAvatarUrl = userObj?.optString("avatarUrl")?.takeIf { it.isNotBlank() && it != "null" },
            content = obj.optString("content").takeIf { it.isNotBlank() && it != "null" },
            imageUrls = urls.take(3),
            createdAt = parseIsoTimestamp(obj.optString("createdAt")),
        )
    }

    private fun parseRecipeObject(obj: JSONObject): Recipe {
        val id = obj.getString("id")
        val title = obj.optString("title", "Công thức")
        val description = obj.optString("description").takeIf { it != "null" }.orEmpty()
        val thumbnailUrl = obj.optString("thumbnailUrl").takeIf { it.isNotBlank() && it != "null" }
        val minutes = obj.optInt("cookingTime", 30).coerceAtLeast(1)
        val servings = obj.optInt("servings", 2).coerceAtLeast(1)
        val avgRating = if (obj.isNull("averageRating")) null else obj.optDouble("averageRating", 0.0)
        val statsObj = obj.optJSONObject("stats")
        val ratingCount = obj.optInt("ratingCount", statsObj?.optInt("ratingsCount", 0) ?: 0)
        val ratingText = if (avgRating != null && avgRating > 0.0) {
            String.format(Locale.ROOT, "%.1f", avgRating)
        } else null

        val rawStatus = if (obj.has("status") && !obj.isNull("status")) obj.optString("status") else "PUBLISHED"
        val status = parseRecipeStatus(rawStatus)

        val authorObj = obj.optJSONObject("author")
        val authorId = authorObj?.optString("id")?.takeIf { it.isNotBlank() && it != "null" }
        val authorName = authorObj?.optString("fullName")?.takeIf { it.isNotBlank() && it != "null" }
            ?: authorObj?.optString("nickname")?.takeIf { it.isNotBlank() && it != "null" }
            ?: "Đầu bếp CookMate"

        val catObj = obj.optJSONObject("category")
        val catId = catObj?.optInt("id", 1) ?: 1
        val catSlug = catObj?.optString("slug").orEmpty()
        val catalogCategory = CatalogRecipeCategory.entries.firstOrNull {
            it.id == catId || (catSlug.isNotBlank() && it.slug.equals(catSlug, ignoreCase = true))
        } ?: CatalogRecipeCategory.Main

        val dietarySet = mutableSetOf<DietaryRegime>()
        val tagsArr = obj.optJSONArray("dietaryTags")
        if (tagsArr != null) {
            for (j in 0 until tagsArr.length()) {
                val tagObj = tagsArr.optJSONObject(j) ?: continue
                val inner = tagObj.optJSONObject("dietaryRegime") ?: tagObj
                val tagId = inner.optInt("id", -1)
                DietaryRegime.entries.firstOrNull { it.id == tagId }?.let { dietarySet += it }
            }
        }

        val ingredients = mutableListOf<RecipeIngredient>()
        val ingArr = obj.optJSONArray("ingredients")
        if (ingArr != null) {
            for (j in 0 until ingArr.length()) {
                val item = ingArr.optJSONObject(j) ?: continue
                val ingObj = item.optJSONObject("ingredient") ?: item
                val ingName = ingObj.optString("name").ifBlank { continue }
                val ingCatalogId = ingObj.optInt("id", item.optInt("ingredientId", -1)).takeIf { it > 0 }
                val qty = item.optDouble("quantity", 0.0)
                val unit = ingObj.optString("standardUnit", item.optString("unit", "gram"))
                    .takeIf { it.isNotBlank() && it != "null" } ?: "gram"
                val qtyStr = if (qty % 1.0 == 0.0) qty.toInt().toString() else qty.toString()
                val amount = if (qty > 0.0) "$qtyStr $unit" else unit
                val note = item.optString("note").takeIf { it.isNotBlank() && it != "null" }
                ingredients += RecipeIngredient(
                    name = ingName,
                    amount = amount,
                    fridgeNames = listOf(ingName),
                    catalogId = ingCatalogId,
                    note = note,
                )
            }
        }

        val steps = mutableListOf<String>()
        val stepMedia = mutableMapOf<Int, RecipeStepMedia>()
        val stepsArr = obj.optJSONArray("steps")
        if (stepsArr != null) {
            for (j in 0 until stepsArr.length()) {
                val stepObj = stepsArr.optJSONObject(j) ?: continue
                val instruction = stepObj.optString("instruction").trim()
                if (instruction.isBlank()) continue
                val idx = steps.size
                steps += instruction
                val timer = if (stepObj.isNull("timerSeconds")) null else stepObj.optInt("timerSeconds", 0).takeIf { it > 0 }
                val stepImgUrl = stepObj.optString("imageUrl").takeIf { it.isNotBlank() && it != "null" }
                if (timer != null || stepImgUrl != null) {
                    stepMedia[idx] = RecipeStepMedia(timerSeconds = timer, imageUrl = stepImgUrl)
                }
            }
        }

        return Recipe(
            id = id,
            title = title,
            image = null,
            author = authorName,
            rating = ratingText,
            minutes = minutes,
            servings = servings,
            ingredients = ingredients,
            steps = steps,
            followedAuthor = false,
            description = description,
            dietaryRegimes = dietarySet,
            stepMedia = stepMedia,
            ratingCount = ratingCount,
            averageRating = avgRating,
            createdAt = parseIsoTimestamp(obj.optString("createdAt")),
            catalogCategory = catalogCategory,
            authorId = authorId,
            isPublic = status == RecipeStatus.PUBLISHED,
            status = status,
            thumbnailUrl = thumbnailUrl,
            localPhotoUri = null,
        )
    }

    private fun parseIsoTimestamp(iso: String?): Long {
        if (iso.isNullOrBlank() || iso == "null") return System.currentTimeMillis()
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
        )
        for (pattern in patterns) {
            runCatching {
                val fmt = SimpleDateFormat(pattern, Locale.ROOT).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                return fmt.parse(iso)?.time ?: continue
            }
        }
        return System.currentTimeMillis()
    }
}
