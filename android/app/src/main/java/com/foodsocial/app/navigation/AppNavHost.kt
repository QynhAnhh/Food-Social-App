package com.foodsocial.app.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.compose.ui.unit.dp
import com.foodsocial.app.BuildConfig
import com.foodsocial.app.features.ai_assistant.AiAssistantScreen
import com.foodsocial.app.features.ai_assistant.AiChatHistoryScreen
import com.foodsocial.app.features.ai_assistant.AiAssistantViewModel
import com.foodsocial.app.features.ai_assistant.AiChatHistoryStore
import com.foodsocial.app.features.ai_assistant.RemoteAiChatRepository
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.foodsocial.app.core.designsystem.CookMateBottomBar
import com.foodsocial.app.core.designsystem.RecipeEmpty
import com.foodsocial.app.core.designsystem.RecipeHeader
import com.foodsocial.app.core.firebase.AuthSessionStore
import com.foodsocial.app.core.firebase.FcmNotificationHelper
import com.foodsocial.app.core.firebase.FirebaseAuthManager
import com.foodsocial.app.core.firebase.FirebaseTelemetry
import com.foodsocial.app.core.firebase.RealtimeFavoritesManager
import com.foodsocial.app.core.firebase.RemoteConfigManager
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.foodsocial.app.core.network.CookMateBackendClient
import com.foodsocial.app.core.network.FridgeSyncAction
import com.foodsocial.app.core.network.ShoppingSyncAction
import com.foodsocial.app.core.network.decideFridgeSyncAction
import com.foodsocial.app.core.network.decideShoppingSaveAction
import com.foodsocial.app.core.network.isLocalId
import com.foodsocial.app.core.network.isValidRemoteImageUrl
import com.foodsocial.app.core.network.newLocalId
import com.foodsocial.app.core.network.resolveServerFridgeId
import com.foodsocial.app.domain.model.Ingredient
import com.foodsocial.app.domain.model.Recipe
import com.foodsocial.app.domain.model.RecipeStatus
import com.foodsocial.app.domain.model.ShoppingItem
import com.foodsocial.app.domain.model.ingredientKey
import com.foodsocial.app.domain.model.CatalogRecipeCategory
import com.foodsocial.app.domain.model.planRecipeShopping
import com.foodsocial.app.features.auth.LoginScreen
import com.foodsocial.app.features.auth.OnboardingScreen
import com.foodsocial.app.features.auth.SplashScreen
import com.foodsocial.app.features.profile.PublicCook
import com.foodsocial.app.features.profile.PublicCookScreen
import com.foodsocial.app.features.profile.publishedRecipes
import com.foodsocial.app.features.profile.toggleFollow
import com.foodsocial.app.features.feed.*
import com.foodsocial.app.features.feed.HomeRecipeSection
import com.foodsocial.app.features.feed.RecipeCategoriesScreen
import com.foodsocial.app.features.notification.NotificationScreen
import com.foodsocial.app.features.notification.NotificationTarget
import com.foodsocial.app.features.notification.SampleNotification
import com.foodsocial.app.features.profile.EditProfileScreen
import com.foodsocial.app.features.profile.AllergiesScreen
import com.foodsocial.app.features.profile.AllergyIngredient
import com.foodsocial.app.features.profile.FavoriteRecipesScreen
import com.foodsocial.app.features.profile.MyRecipesScreen
import com.foodsocial.app.features.profile.ProfileSetupScreen
import com.foodsocial.app.features.profile.ProfileScreen
import com.foodsocial.app.features.profile.SampleAvatar
import com.foodsocial.app.features.recipe_detail.CookingGuideScreen
import com.foodsocial.app.features.recipe_detail.RecipeDetailScreen
import com.foodsocial.app.features.recipe_detail.RecipeFeedback
import com.foodsocial.app.features.recipe_creation.RecipeCreationScreen
import com.foodsocial.app.features.recipe_creation.RecipeDraft
import com.foodsocial.app.features.recipe_creation.RecipePreviewScreen
import com.foodsocial.app.features.search_filter.*
import androidx.compose.ui.platform.LocalContext
import android.content.Context
import com.foodsocial.app.features.settings.SettingsScreen
import com.foodsocial.app.features.shopping_list.ShoppingListScreen
import com.foodsocial.app.features.smart_fridge.FridgeInventory
import com.foodsocial.app.features.smart_fridge.IngredientManagementScreen
import com.foodsocial.app.features.smart_fridge.RecipeRecommendationsScreen
import com.foodsocial.app.features.smart_fridge.SmartFridgeScreen
import com.foodsocial.app.features.utilities.PersonalCookingState
import com.foodsocial.app.features.utilities.UtilitiesScreen
import com.foodsocial.app.features.utilities.NewIngredientScreen
import com.foodsocial.app.features.utilities.ingredientProposalNameError
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.util.UUID

private val commonAllergenNames = setOf("Tôm sú", "Tôm", "Trứng gà", "Sữa tươi", "Đậu phộng",
    "Hạt điều", "Cua", "Mực", "Cá hồi", "Đậu nành", "Bột mì", "Mè")

private const val GuestAccount = "~guest"
private const val RecipeId = "recipeId"
private const val CategoryName = "categoryName"
private const val SectionName = "sectionName"
private const val Following = "following"
private const val SourceTab = "sourceTab"
private val recipeDetailRoute = "${AppDestination.RecipeDetail.route}/{$RecipeId}?tab={$SourceTab}"
private val cookingGuideRoute = "${AppDestination.CookingGuide.route}/{$RecipeId}?tab={$SourceTab}"

@Composable
internal fun AppNavHost() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val personal: PersonalCookingState = viewModel(factory = viewModelFactory {
        initializer {
            PersonalCookingState(com.foodsocial.app.features.recipe_detail.RecipeInteractions(
                context.getSharedPreferences("cookmate-reviews", Context.MODE_PRIVATE),
            ))
        }
    })
    var largeText by rememberSaveable { mutableStateOf(false) }
    val deviceDensity = LocalDensity.current
    val appDensity = remember(deviceDensity, largeText) {
        if (largeText) Density(deviceDensity.density, deviceDensity.fontScale * 1.15f) else deviceDensity
    }
    CompositionLocalProvider(LocalDensity provides appDensity) {
        CookMateNavigation(personal, largeText) { largeText = it }
    }
}

@Composable
private fun CookMateNavigation(
    personal: PersonalCookingState,
    largeText: Boolean,
    onLargeText: (Boolean) -> Unit,
) {
    val navController = rememberNavController()
    val currentEntry by navController.currentBackStackEntryAsState()
    val route = currentEntry?.destination?.route
    val current = AppDestination.bottomBarItems.firstOrNull { it.route == route }
    val bottomSelection = current ?: when (route) {
        recipeDetailRoute, cookingGuideRoute -> AppDestination.bottomBarItems.firstOrNull {
            it.route == currentEntry?.arguments?.getString(SourceTab)
        } ?: AppDestination.Home
        AppDestination.FridgeManagement.route, AppDestination.Recommendations.route -> AppDestination.Fridge
        AppDestination.ShoppingList.route, AppDestination.NewIngredient.route -> AppDestination.Utilities
        AppDestination.MyRecipes.route, AppDestination.EditProfile.route,
        AppDestination.Notifications.route, AppDestination.Settings.route,
        AppDestination.Allergies.route -> AppDestination.Profile
        else -> null
    }
    var displayName by rememberSaveable { mutableStateOf<String?>(null) }
    var guestDisplayName by rememberSaveable { mutableStateOf<String?>(null) }
    var avatar by rememberSaveable { mutableStateOf(SampleAvatar.Chef) }
    var avatarUri by rememberSaveable { mutableStateOf<String?>(null) }
    var nickname by rememberSaveable { mutableStateOf<String?>(null) }
    var bio by rememberSaveable { mutableStateOf<String?>(null) }
    var allergyIds by rememberSaveable { mutableStateOf(arrayListOf<Int>()) }
    var dbRecipes by remember { mutableStateOf<List<Recipe>>(emptyList()) }
    var dbRecipeDetails by remember { mutableStateOf<Map<String, Recipe>>(emptyMap()) }
    var dbIngredients by remember { mutableStateOf<List<Ingredient>>(emptyList()) }
    var dbCategories by remember { mutableStateOf<List<com.foodsocial.app.core.network.RemoteCategory>>(emptyList()) }
    var dbDietaryRegimes by remember { mutableStateOf<List<com.foodsocial.app.core.network.RemoteDietaryRegime>>(emptyList()) }
    var dbCooks by remember { mutableStateOf<List<PublicCook>>(emptyList()) }
    var myBackendRecipes by remember { mutableStateOf<List<Recipe>>(emptyList()) }
    var dbNotifications by remember { mutableStateOf<List<SampleNotification>>(emptyList()) }
    var currentBackendUserId by rememberSaveable { mutableStateOf<String?>(null) }
    var ownFollowersCount by rememberSaveable { mutableIntStateOf(0) }
    var ownFollowingCount by rememberSaveable { mutableIntStateOf(0) }
    var recipesLoading by remember { mutableStateOf(false) }
    var recipesError by remember { mutableStateOf<String?>(null) }
    var recipesPage by remember { mutableIntStateOf(1) }
    var recipesTotalPages by remember { mutableIntStateOf(1) }
    val allergyCatalog = remember(dbIngredients) {
        dbIngredients.mapNotNull { item -> item.catalogId?.let { AllergyIngredient(it, item.name) } }
            .sortedByDescending { it.name in commonAllergenNames }
    }
    val context = LocalContext.current
    var accountKey by rememberSaveable { mutableStateOf(GuestAccount) }
    val profilePrefs = remember(accountKey) {
        context.getSharedPreferences("cookmate-profile-$accountKey", Context.MODE_PRIVATE)
    }
    val filterStore = remember(accountKey) {
        FilterStore(context.getSharedPreferences("cookmate-filters-$accountKey", Context.MODE_PRIVATE))
    }
    val guest = accountKey == GuestAccount
    val recipeAccount = accountKey.takeUnless { guest }
    val viewerId = recipeAccount?.let { "local-$it" }
    val profileName = displayName ?: guestDisplayName
    val previousCooks = remember(context) {
        context.getSharedPreferences("cookmate-community-authors", Context.MODE_PRIVATE)
    }
    val ownCook = PublicCook(viewerId ?: GuestAccount, nickname.orEmpty(), profileName ?: "Khách CookMate",
        bio.orEmpty(), 0, 0, avatarUri)
    SideEffect {
        if (viewerId != null) previousCooks.edit().putString(viewerId, recipeAccount).apply()
    }
    val otherCooks = previousCooks.all.mapNotNull { (id, key) ->
        if (id == viewerId || key !is String) null else {
            val profile = context.getSharedPreferences("cookmate-profile-$key", Context.MODE_PRIVATE)
            PublicCook(id, profile.getString("nickname", key).orEmpty(),
                profile.getString("name", key).orEmpty(), profile.getString("bio", "").orEmpty(),
                0, profile.getStringSet("followedAuthorIds", emptySet()).orEmpty().size,
                profile.getString("avatarUri", null))
        }
    }
    val cooks = (dbCooks + otherCooks + listOfNotNull(viewerId?.let {
        PublicCook(it, nickname.orEmpty(), profileName.orEmpty(), bio.orEmpty(), 0, 0, avatarUri)
    })).distinctBy { it.id }
    var followedAuthors by remember(profilePrefs, viewerId) {
        mutableStateOf(profilePrefs.getStringSet("followedAuthorIds", emptySet()).orEmpty().toSet())
    }
    val hydratedMyBackendRecipes = remember(myBackendRecipes, dbRecipeDetails) {
        myBackendRecipes.map { base -> dbRecipeDetails[base.id] ?: base }
    }
    val myRecipes = (personal.recipesFor(recipeAccount) + hydratedMyBackendRecipes).distinctBy { it.id }
    val notifications = dbNotifications
    var readNotifications by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    var favoriteIds by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    var fridge by rememberSaveable(stateSaver = FridgeInventory.saver) {
        mutableStateOf(FridgeInventory())
    }
    var serverFridgeItems by remember { mutableStateOf<List<Ingredient>>(emptyList()) }
    var isLoadingEditRecipe by remember { mutableStateOf(false) }
    var isSavingRecipe by remember { mutableStateOf(false) }
    val catalogCategories = remember(dbIngredients) {
        dbIngredients.mapNotNull { ing -> ing.catalogId?.let { it to ing.category } }.toMap()
    }
    val favorites = favoriteIds.toSet()
    val hydratedDbRecipes = remember(dbRecipes, dbRecipeDetails) {
        dbRecipes.map { base -> dbRecipeDetails[base.id] ?: base }
    }
    val allRecipes = (myRecipes.filter { it.effectiveStatus == RecipeStatus.PUBLISHED } + hydratedDbRecipes)
        .distinctBy(Recipe::id).map(personal.interactions::reviewed)
    val allergyNames = allergyCatalog.filter { it.id in allergyIds }.map { it.name }
    val allergyKeys = allergyNames.map(::ingredientKey).toSet()
    val recipesById = (myRecipes + allRecipes).associateBy(Recipe::id)
    var afterDiscard by remember { mutableStateOf<(() -> Unit)?>(null) }
    var isGoogleSigningIn by remember { mutableStateOf(false) }
    val remoteConfig by RemoteConfigManager.config.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var loginRequired by remember { mutableStateOf(false) }

    fun loadInitialDbData(resetPage: Boolean = true) {
        scope.launch {
            recipesLoading = true
            recipesError = null
            val targetPage = if (resetPage) 1 else recipesPage + 1
            val idToken = FirebaseAuthManager.getFreshIdToken()
            CookMateBackendClient.fetchRecipes(
                page = targetPage,
                limit = remoteConfig.feedPageSize.coerceAtLeast(10),
                idToken = idToken,
            ).onSuccess { bundle ->
                recipesPage = bundle.page
                recipesTotalPages = bundle.totalPages
                dbRecipes = if (resetPage) bundle.recipes else (dbRecipes + bundle.recipes).distinctBy { it.id }
                dbCooks = (dbCooks + bundle.cooks).distinctBy { it.id }
            }.onFailure { err ->
                recipesError = "Không thể kết nối Backend API (${err.message ?: "Lỗi mạng"})."
            }
            if (resetPage) {
                CookMateBackendClient.fetchStandardIngredients(limit = 200).onSuccess { items ->
                    dbIngredients = items
                }
                CookMateBackendClient.fetchCategories().onSuccess { cats ->
                    dbCategories = cats
                }
                CookMateBackendClient.fetchDietaryRegimes().onSuccess { diets ->
                    dbDietaryRegimes = diets
                }
            }
            recipesLoading = false
        }
    }

    // Nạp dữ liệu thật từ PostgreSQL DB qua Backend API
    LaunchedEffect(Unit) {
        loadInitialDbData(resetPage = true)
    }

    // Đồng bộ hồ sơ, công thức cá nhân, tủ lạnh, follow, yêu thích, giỏ đi chợ, dị ứng, bộ lọc & thông báo từ DB khi đăng nhập
    LaunchedEffect(accountKey, currentBackendUserId) {
        val idToken = FirebaseAuthManager.getFreshIdToken() ?: return@LaunchedEffect
        var resolvedUserId = currentBackendUserId
        CookMateBackendClient.fetchMyProfileStats(idToken).onSuccess { me ->
            resolvedUserId = me.id
            currentBackendUserId = me.id
            ownFollowersCount = me.followersCount
            ownFollowingCount = me.followingCount
            if (me.fullName.isNotBlank()) displayName = me.fullName
            if (!me.nickname.isNullOrBlank()) nickname = me.nickname
            if (me.bio != null) bio = me.bio
            if (!me.avatarUrl.isNullOrBlank()) avatarUri = me.avatarUrl
        }
        CookMateBackendClient.fetchFavoriteRecipeIds(idToken).onSuccess { ids ->
            favoriteIds = ArrayList(ids)
        }
        CookMateBackendClient.fetchNotifications(idToken).onSuccess { bundle ->
            dbNotifications = bundle.items
            readNotifications = ArrayList(bundle.readIds)
        }
        CookMateBackendClient.fetchShoppingList(idToken).onSuccess { remoteShopping ->
            personal.replaceShopping(remoteShopping)
        }
        CookMateBackendClient.fetchFridgeItems(idToken, catalogCategories).onSuccess { remoteFridge ->
            serverFridgeItems = remoteFridge
            fridge = FridgeInventory(ingredients = remoteFridge)
        }
        CookMateBackendClient.fetchMyAllergies(idToken).onSuccess { remoteAllergyIds ->
            allergyIds = ArrayList(remoteAllergyIds)
            profilePrefs.edit().putStringSet("allergies", remoteAllergyIds.map(Int::toString).toSet()).apply()
        }
        CookMateBackendClient.fetchSavedFilters(idToken).onSuccess { remoteFilters ->
            filterStore.replacePresetsFromRemote(remoteFilters)
        }
        if (!resolvedUserId.isNullOrBlank()) {
            CookMateBackendClient.fetchMyRecipes(resolvedUserId!!, idToken).onSuccess { remoteMine ->
                myBackendRecipes = remoteMine
            }
            CookMateBackendClient.fetchFollowList(resolvedUserId!!, followers = false).onSuccess { followingCooks ->
                followedAuthors = followingCooks.map { it.id }.toSet()
                profilePrefs.edit().putStringSet("followedAuthorIds", followedAuthors).apply()
                dbCooks = (dbCooks + followingCooks).distinctBy { it.id }
            }
        }
    }

    // Gắn đồng bộ 2 chiều cho Saved Filters khi đã đăng nhập
    LaunchedEffect(filterStore, accountKey) {
        if (guest) {
            filterStore.onRemoteCreate = null
            filterStore.onRemoteUpdate = null
            filterStore.onRemoteDelete = null
        } else {
            filterStore.onRemoteCreate = { localPreset ->
                scope.launch {
                    val token = FirebaseAuthManager.getFreshIdToken() ?: return@launch
                    CookMateBackendClient.createSavedFilter(
                        name = localPreset.name,
                        filters = localPreset.filters,
                        isDefault = localPreset.isDefault,
                        idToken = token,
                    ).onSuccess { created ->
                        filterStore.rebindPresetId(localPreset.id, created.id)
                    }
                }
            }
            filterStore.onRemoteUpdate = { updatedPreset ->
                scope.launch {
                    val token = FirebaseAuthManager.getFreshIdToken() ?: return@launch
                    CookMateBackendClient.updateSavedFilter(updatedPreset, token)
                    if (updatedPreset.isDefault) {
                        CookMateBackendClient.setDefaultSavedFilter(updatedPreset.id, token)
                    }
                }
            }
            filterStore.onRemoteDelete = { presetId ->
                scope.launch {
                    val token = FirebaseAuthManager.getFreshIdToken() ?: return@launch
                    CookMateBackendClient.deleteSavedFilter(presetId, token)
                }
            }
        }
    }

    LaunchedEffect(route) {
        if (!route.isNullOrBlank()) {
            FirebaseTelemetry.logScreenView(route)
        }
    }

    fun notify(message: String) {
        snackbar.currentSnackbarData?.dismiss()
        scope.launch { snackbar.showSnackbar(message) }
    }

    fun toggleFavorite(recipe: Recipe) {
        if (guest) { loginRequired = true; return }
        val saved = recipe.id !in favoriteIds
        favoriteIds = ArrayList(
            if (saved) favoriteIds + recipe.id else favoriteIds - recipe.id,
        )
        notify(if (saved) "Đã lưu ${recipe.title}" else "Đã bỏ lưu ${recipe.title}")
        FirebaseTelemetry.logEvent(
            "recipe_favorite_toggle",
            mapOf("recipe_id" to recipe.id, "saved" to saved),
        )
        scope.launch {
            RealtimeFavoritesManager.toggleFavoriteRemote(recipe.id)
        }
    }

    fun openCook(id: String) {
        navController.navigate("public-profile/${android.net.Uri.encode(id)}") { launchSingleTop = true }
    }

    fun changeFollow(id: String) {
        if (viewerId == null) { loginRequired = true }
        else {
            val previousFollowed = followedAuthors
            val willFollow = id !in followedAuthors
            followedAuthors = toggleFollow(followedAuthors, viewerId, id)
            profilePrefs.edit().putStringSet("followedAuthorIds", followedAuthors).apply()
            FirebaseTelemetry.logEvent(
                "follow_chef",
                mapOf("target_user_id" to id, "following" to willFollow),
            )
            scope.launch {
                val token = FirebaseAuthManager.getFreshIdToken() ?: return@launch
                CookMateBackendClient.toggleFollowUser(id, willFollow, token)
                    .onSuccess { isNowFollowing ->
                        followedAuthors = if (isNowFollowing) followedAuthors + id else followedAuthors - id
                        profilePrefs.edit().putStringSet("followedAuthorIds", followedAuthors).apply()
                    }
                    .onFailure { err ->
                        followedAuthors = previousFollowed
                        profilePrefs.edit().putStringSet("followedAuthorIds", followedAuthors).apply()
                        notify(err.message ?: "Không thể cập nhật trạng thái theo dõi.")
                    }
            }
        }
    }

    fun openAuthor(recipe: Recipe) {
        recipe.authorId?.takeIf { id -> cooks.any { it.id == id } }?.let { id ->
            navController.navigate("public-profile/${android.net.Uri.encode(id)}") { launchSingleTop = true }
        }
    }

    fun openRecipe(recipe: Recipe, source: AppDestination = AppDestination.Home) {
        FirebaseTelemetry.logEvent(
            "recipe_view",
            mapOf("recipe_id" to recipe.id, "source_tab" to source.route),
        )
        if (recipe.id !in dbRecipeDetails && !recipe.id.startsWith("local-") && !recipe.id.startsWith("shared-")) {
            scope.launch {
                val idToken = FirebaseAuthManager.getFreshIdToken()
                CookMateBackendClient.fetchRecipeDetail(recipe.id, idToken).onSuccess { detail ->
                    dbRecipeDetails = dbRecipeDetails + (detail.id to detail)
                }
            }
        }
        navController.navigate("${AppDestination.RecipeDetail.route}/${recipe.id}?tab=${source.route}") {
            launchSingleTop = true
        }
    }

    fun switchTab(destination: AppDestination) {
        if (destination.route == navController.currentDestination?.route) return
        if (destination == AppDestination.Home) {
            navController.popBackStack(destination.route, inclusive = false, saveState = true)
            return
        }
        if (destination == bottomSelection && navController.popBackStack(destination.route, inclusive = false)) return
        navController.navigate(destination.route) {
            popUpTo(AppDestination.Home.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun leaveDraft(onLeave: () -> Unit) {
        if (personal.draft.isDirty) {
            afterDiscard = {
                personal.draft = RecipeDraft()
                onLeave()
            }
        } else {
            onLeave()
        }
    }

    fun openTab(destination: AppDestination) {
        if (guest && destination in listOf(AppDestination.Create, AppDestination.Fridge, AppDestination.Utilities)) {
            loginRequired = true
            return
        }
        if (navController.currentDestination?.route == AppDestination.Create.route && destination != AppDestination.Create) {
            leaveDraft {
                navController.popBackStack()
                switchTab(destination)
            }
        } else {
            switchTab(destination)
        }
    }

    fun enterHome(name: String?) {
        accountKey = if (name == null) {
            GuestAccount
        } else {
            nickname.orEmpty()
                .ifBlank { currentBackendUserId.orEmpty() }
                .ifBlank { name }
                .lowercase(java.util.Locale.ROOT)
        }
        val prefs = context.getSharedPreferences("cookmate-profile-$accountKey", Context.MODE_PRIVATE)
        displayName = if (name == null) null else (prefs.getString("name", name)?.takeIf { it.isNotBlank() } ?: name)
        guestDisplayName = if (name == null) prefs.getString("name", null) else null
        nickname = if (name == null) null else (prefs.getString("nickname", nickname)?.takeIf { it.isNotBlank() } ?: nickname)
        bio = prefs.getString("bio", bio) ?: bio
        avatar = SampleAvatar.entries.firstOrNull { it.name == prefs.getString("avatar", null) } ?: SampleAvatar.Chef
        avatarUri = avatarUri?.takeIf { it.isNotBlank() } ?: prefs.getString("avatarUri", null)
        allergyIds = ArrayList(prefs.getStringSet("allergies", emptySet()).orEmpty().mapNotNull { it.toIntOrNull() })
        if (name != null) {
            prefs.edit()
                .putString("name", displayName)
                .putString("nickname", nickname)
                .putString("bio", bio)
                .putString("avatarUri", avatarUri)
                .apply()
        }
        FirebaseTelemetry.setUserProfile(
            userId = if (name == null) null else (currentBackendUserId ?: accountKey),
            accountType = if (name == null) "guest" else "authenticated",
        )
        if (name != null) {
            scope.launch { FcmNotificationHelper.syncCurrentFcmToken() }
        }
        navController.navigate(AppDestination.Home.route) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun returnToLogin() {
        AppDestination.bottomBarItems.forEach { navController.clearBackStack(it.route) }
        navController.navigate(AppDestination.Login.route) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun signOut() {
        AuthSessionStore.clearSession(context)
        scope.launch { FirebaseAuthManager.signOut(context) }
        accountKey = GuestAccount
        currentBackendUserId = null
        displayName = null
        nickname = null
        bio = null
        allergyIds = arrayListOf()
        guestDisplayName = null
        avatar = SampleAvatar.Chef
        avatarUri = null
        favoriteIds = arrayListOf()
        fridge = FridgeInventory()
        serverFridgeItems = emptyList()
        personal.reset(keepPublishedRecipes = true)
        myBackendRecipes = emptyList()
        currentBackendUserId = null
        ownFollowersCount = 0
        ownFollowingCount = 0
        dbNotifications = emptyList()
        readNotifications = arrayListOf()
        returnToLogin()
    }

    fun markRead(id: String) {
        if (id !in readNotifications) {
            readNotifications = ArrayList(readNotifications + id)
            scope.launch {
                val token = FirebaseAuthManager.getFreshIdToken() ?: return@launch
                CookMateBackendClient.markNotificationRead(id, token)
            }
        }
    }

    fun editAllergies() {
        if (guest) { loginRequired = true }
        else navController.navigate(AppDestination.Allergies.route) { launchSingleTop = true }
    }

    val aiFactory = remember(context, accountKey) {
        viewModelFactory {
            initializer {
                val preferences = context.getSharedPreferences("cookmate-ai-history-$accountKey", Context.MODE_PRIVATE)
                AiAssistantViewModel(
                    RemoteAiChatRepository(
                        baseUrl = BuildConfig.AI_BASE_URL,
                        tokenProvider = { forceRefresh -> FirebaseAuthManager.getFreshIdToken(forceRefresh) },
                    ),
                    AiChatHistoryStore(preferences),
                )
            }
        }
    }

    if (loginRequired) AlertDialog(
        onDismissRequest = { loginRequired = false },
        title = { Text("Đăng nhập CookMate") },
        text = { Text("Đăng nhập để sử dụng tính năng này.") },
        confirmButton = { TextButton(onClick = { loginRequired = false; returnToLogin() }) { Text("Đăng nhập") } },
        dismissButton = { TextButton(onClick = { loginRequired = false }) { Text("Để sau") } },
    )
    if (remoteConfig.maintenanceMode) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.fillMaxSize().padding(28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp, androidx.compose.ui.Alignment.CenterVertically),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
            ) {
                Text("Hệ thống đang bảo trì", style = MaterialTheme.typography.headlineSmall)
                Text(
                    remoteConfig.homeBannerText.ifBlank {
                        "CookMate đang được nâng cấp để phục vụ tốt hơn. Vui lòng quay lại sau ít phút."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
                Button(onClick = { scope.launch { RemoteConfigManager.fetchAndActivate() } }) {
                    Text("Kiểm tra lại")
                }
            }
        }
        return
    }

    Scaffold(
        containerColor = when (route) {
            null, AppDestination.Splash.route, AppDestination.Onboarding.route, AppDestination.Login.route ->
                com.foodsocial.app.ui.theme.LoginCream
            else -> MaterialTheme.colorScheme.background
        },
        contentWindowInsets = when (route) {
            null, AppDestination.Splash.route, AppDestination.Onboarding.route,
            AppDestination.Login.route, AppDestination.ProfileSetup.route -> WindowInsets(0, 0, 0, 0)
            else -> ScaffoldDefaults.contentWindowInsets
        },
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (bottomSelection != null) CookMateBottomBar(bottomSelection, ::openTab)
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.Splash.route,
            modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),
        ) {
            composable(AppDestination.Splash.route) {
                SplashScreen {
                    val restored = FirebaseAuthManager.getPersistedSession(context)
                    if (restored != null) {
                        currentBackendUserId = restored.backendUserId ?: restored.uid
                        displayName = restored.fullName
                        nickname = restored.nickname
                        avatarUri = restored.avatarUrl
                        bio = AuthSessionStore.loadBio(context)
                        if (restored.requireNicknameSetup || restored.nickname.isNullOrBlank()) {
                            navController.replaceFrom(AppDestination.Splash, AppDestination.ProfileSetup)
                        } else {
                            enterHome(restored.fullName)
                        }
                        scope.launch {
                            FirebaseAuthManager.refreshSessionInBackground(context)
                                .onSuccess { synced ->
                                    currentBackendUserId = synced.backendUserId ?: synced.uid
                                    if (synced.fullName.isNotBlank()) displayName = synced.fullName
                                    if (!synced.nickname.isNullOrBlank()) nickname = synced.nickname
                                    if (!synced.avatarUrl.isNullOrBlank()) avatarUri = synced.avatarUrl
                                }
                                .onFailure { err ->
                                    if (err is FirebaseAuthInvalidUserException) {
                                        signOut()
                                        notify("Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.")
                                    }
                                }
                        }
                    } else if (AuthSessionStore.isOnboardingCompleted(context)) {
                        navController.replaceFrom(AppDestination.Splash, AppDestination.Login)
                    } else {
                        navController.replaceFrom(AppDestination.Splash, AppDestination.Onboarding)
                    }
                }
            }
            composable(AppDestination.Onboarding.route) {
                OnboardingScreen {
                    AuthSessionStore.markOnboardingCompleted(context)
                    navController.replaceFrom(AppDestination.Onboarding, AppDestination.Login)
                }
            }
            composable(AppDestination.Login.route) {
                LoginScreen(
                    isSigningIn = isGoogleSigningIn,
                    onGuestClick = {
                        FirebaseTelemetry.logEvent("guest_continue")
                        enterHome(null)
                    },
                    onGoogleLoginClick = {
                        if (isGoogleSigningIn) return@LoginScreen
                        isGoogleSigningIn = true
                        scope.launch {
                            val result = FirebaseAuthManager.signInWithGoogle(context)
                            isGoogleSigningIn = false
                            result.onSuccess { signedIn ->
                                currentBackendUserId = signedIn.backendUserId ?: signedIn.uid
                                avatarUri = signedIn.avatarUrl
                                if (signedIn.requireNicknameSetup || signedIn.nickname.isNullOrBlank()) {
                                    displayName = signedIn.fullName
                                    navController.open(AppDestination.ProfileSetup)
                                } else {
                                    nickname = signedIn.nickname
                                    enterHome(signedIn.fullName)
                                    notify("Chào mừng ${signedIn.fullName}!")
                                }
                            }.onFailure { err ->
                                notify(err.message ?: "Không thể đăng nhập Google. Vui lòng thử lại.")
                            }
                        }
                    },
                )
            }
            composable(AppDestination.ProfileSetup.route) {
                ProfileSetupScreen(
                    onComplete = { fullName, newNickname ->
                        nickname = newNickname
                        AuthSessionStore.updateProfile(
                            context = context,
                            fullName = fullName,
                            nickname = newNickname,
                        )
                        enterHome(fullName)
                        scope.launch {
                            val token = FirebaseAuthManager.getFreshIdToken() ?: return@launch
                            CookMateBackendClient.updateUserProfile(
                                fullName = fullName,
                                nickname = newNickname,
                                bio = null,
                                avatarUrl = null,
                                idToken = token,
                            )
                        }
                        notify("Đã thiết lập hồ sơ thành công")
                    },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(AppDestination.Home.route) {
                HomeScreen(
                    displayName = profileName,
                    guest = guest,
                    recipes = allRecipes,
                    publicRecipes = recipesById.values.toList(),
                    cooks = cooks.associateBy { it.id },
                    onLogin = { loginRequired = true },
                    onOpenAi = { navController.open(AppDestination.AiAssistant) },
                    followedAuthors = followedAuthors,
                    favorites = favorites,
                    onSearch = { navController.open(AppDestination.Search) },
                    onFilter = { navController.open(AppDestination.SearchFilters) },
                    onSection = { section, following ->
                        navController.navigate("${AppDestination.HomeSection.route}/${section.name}/$following") {
                            launchSingleTop = true
                        }
                    },
                    onOpenAuthor = ::openAuthor,
                    onOpenRecipe = { openRecipe(it) },
                    onToggleFavorite = ::toggleFavorite,
                    homeBannerText = remoteConfig.homeBannerText,
                    feedPageSize = remoteConfig.feedPageSize,
                    isLoadingRemote = recipesLoading,
                    remoteError = recipesError,
                    onRetryRemote = { loadInitialDbData(resetPage = true) },
                    hasMoreRecipes = recipesPage < recipesTotalPages,
                    onLoadMoreRecipes = { loadInitialDbData(resetPage = false) },
                )
            }
            composable(AppDestination.AiAssistant.route) { entry ->
                val model: AiAssistantViewModel = viewModel(viewModelStoreOwner = entry, key = accountKey, factory = aiFactory)
                AiAssistantScreen(
                    model,
                    onBack = { navController.popBackStack() },
                    onHistory = { navController.open(AppDestination.AiChatHistory) },
                )
            }
            composable(AppDestination.AiChatHistory.route) { entry ->
                val chatEntry = remember(entry) { navController.getBackStackEntry(AppDestination.AiAssistant.route) }
                val model: AiAssistantViewModel = viewModel(viewModelStoreOwner = chatEntry, key = accountKey, factory = aiFactory)
                AiChatHistoryScreen(model, onBack = { navController.popBackStack() })
            }
            composable(AppDestination.Categories.route) {
                RecipeCategoriesScreen(
                    allRecipes,
                    onBack = { navController.popBackStack() },
                    onCatalogCategory = { category ->
                        navController.navigate("${AppDestination.CategoryRecipes.route}/${category.slug}") { launchSingleTop = true }
                    },
                )
            }
            listOf(AppDestination.Search, AppDestination.SearchFilters).forEach { destination ->
                composable(destination.route) {
                    SearchScreen(
                        allRecipes, favorites, destination == AppDestination.SearchFilters,
                        { navController.popBackStack() }, { openRecipe(it) }, ::toggleFavorite, filterStore,
                        allergyKeys = allergyKeys, allergyIds = allergyIds.toSet(), allergyNames = allergyNames,
                        canEditAllergies = !guest, onEditAllergies = ::editAllergies, cooks = cooks,
                        onOpenAuthor = ::openAuthor,
                        onOpenCook = { navController.navigate("public-profile/${android.net.Uri.encode(it.id)}") },
                    )
                }
            }
            composable("public-profile/{userId}") { entry ->
                val cook = cooks.firstOrNull { it.id == entry.arguments?.getString("userId") }
                if (cook != null) {
                    PublicCookScreen(
                        cook = cook,
                        recipes = publishedRecipes(recipesById.values.toList(), cook.id),
                        following = cook.id in followedAuthors,
                        ownProfile = viewerId == cook.id,
                        onBack = { navController.popBackStack() },
                        onFollow = { changeFollow(cook.id) },
                        onRecipe = { navController.navigate("${AppDestination.RecipeDetail.route}/${it.id}?tab=public-profile") },
                        onOpenCook = ::openCook,
                        onUsersLoaded = { loaded -> dbCooks = (dbCooks + loaded).distinctBy { it.id } },
                    )
                } else MissingRecipe { navController.popBackStack() }
            }
            composable("${AppDestination.CategoryRecipes.route}/{$CategoryName}") { entry ->
                val key = entry.arguments?.getString(CategoryName)
                val catalogCategory = CatalogRecipeCategory.entries.firstOrNull { it.slug == key }
                val recipes = remember(catalogCategory, allRecipes) {
                    allRecipes.filter { it.catalogCategory == catalogCategory }
                }
                SearchScreen(recipes, favorites, false, { navController.popBackStack() }, { openRecipe(it) }, ::toggleFavorite, filterStore,
                    title = catalogCategory?.label ?: AppDestination.CategoryRecipes.title, allergyKeys = allergyKeys, allergyIds = allergyIds.toSet(),
                    allergyNames = allergyNames, canEditAllergies = !guest, onEditAllergies = ::editAllergies)
            }
            composable("${AppDestination.HomeSection.route}/{$SectionName}/{$Following}") { entry ->
                val section = HomeRecipeSection.entries.firstOrNull { it.name == entry.arguments?.getString(SectionName) }
                val following = entry.arguments?.getString(Following) == "true"
                val recipes = remember(section, following, allRecipes, followedAuthors) {
                    section?.recipesFrom(allRecipes, followedAuthors.takeIf { following }).orEmpty()
                }
                SearchScreen(recipes, favorites, false, { navController.popBackStack() }, { openRecipe(it) }, ::toggleFavorite, filterStore,
                    title = section?.titleFor(following) ?: AppDestination.HomeSection.title, allergyKeys = allergyKeys, allergyIds = allergyIds.toSet(),
                    allergyNames = allergyNames, canEditAllergies = !guest, onEditAllergies = ::editAllergies)
            }
            composable(recipeDetailRoute) { entry ->
                val recipe = recipesById[entry.arguments?.getString(RecipeId)]
                if (recipe == null) {
                    MissingRecipe { navController.popBackStack() }
                } else {
                    RecipeDetailScreen(
                        recipe = recipe,
                        onOpenAuthor = recipe.authorId?.let { { openAuthor(recipe) } },
                        saved = recipe.id in favorites,
                        onBack = { navController.popBackStack() },
                        onToggleFavorite = { toggleFavorite(recipe) },
                        onStartCooking = {
                            val source = entry.arguments?.getString(SourceTab) ?: AppDestination.Home.route
                            navController.navigate("${AppDestination.CookingGuide.route}/${recipe.id}?tab=$source") {
                                launchSingleTop = true
                            }
                        },
                        feedback = {
                            RecipeFeedback(
                                recipe = recipe,
                                account = accountKey.takeUnless { guest },
                                displayName = profileName,
                                avatar = avatar,
                                avatarUri = avatarUri,
                                interactions = personal.interactions,
                                onLogin = { loginRequired = true },
                                currentUserId = currentBackendUserId,
                                onNotify = ::notify,
                            )
                        },
                        onReportRecipe = if (guest) null else { reason, details ->
                            scope.launch {
                                val token = FirebaseAuthManager.getFreshIdToken()
                                if (token != null) {
                                    CookMateBackendClient.reportRecipe(recipe.id, reason, details, token)
                                        .onSuccess { notify("Đã gửi báo cáo công thức tới quản trị viên.") }
                                        .onFailure { err -> notify(err.message ?: "Không thể gửi báo cáo công thức.") }
                                } else {
                                    notify("Vui lòng đăng nhập Google để báo cáo vi phạm.")
                                }
                            }
                        },
                        onShopping = shopping@{ multiplier ->
                            if (guest) { loginRequired = true; return@shopping }
                            val plan = planRecipeShopping(recipe, fridge.ingredients, servingsMultiplier = multiplier)
                            if (plan.items.isNotEmpty()) {
                                personal.addShopping(plan.items)
                                navController.open(AppDestination.ShoppingList)
                            }
                            scope.launch {
                                val token = FirebaseAuthManager.getFreshIdToken() ?: return@launch
                                CookMateBackendClient.addRecipeToShoppingList(recipe.id, multiplier, token)
                                    .onSuccess {
                                        CookMateBackendClient.fetchShoppingList(token).onSuccess { remote ->
                                            personal.replaceShopping(remote)
                                        }
                                    }
                            }
                            notify(when {
                                plan.uncheckedCount > 0 -> "Có ${plan.uncheckedCount} nguyên liệu cần kiểm tra định lượng hoặc đơn vị."
                                plan.items.isEmpty() -> "Tủ lạnh đã đủ nguyên liệu."
                                else -> "Đã thêm nguyên liệu (${multiplier}x) vào danh sách mua sắm."
                            })
                        },
                    )
                }
            }
            composable(cookingGuideRoute) { entry ->
                val recipe = recipesById[entry.arguments?.getString(RecipeId)]
                if (recipe == null) {
                    MissingRecipe { navController.popBackStack() }
                } else {
                    CookingGuideScreen(recipe, onBack = { navController.popBackStack() }, onShare = {
                        if (!remoteConfig.enableCooksnapUpload) {
                            notify("Tính năng đăng ảnh Cooksnap đang tạm khóa từ cấu hình hệ thống.")
                        } else if (viewerId == null) {
                            loginRequired = true
                        } else {
                            FirebaseTelemetry.logEvent("cooksnap_share_open", mapOf("recipe_id" to recipe.id))
                            navController.navigate("share-cooking/${recipe.id}")
                        }
                    })
                }
            }
            composable(AppDestination.Favorites.route) {
                FavoriteRecipesScreen(
                    allRecipes, favorites, { navController.popBackStack() },
                    { openRecipe(it, AppDestination.Profile) }, ::toggleFavorite,
                )
            }
            composable(AppDestination.Fridge.route) {
                SmartFridgeScreen(
                    inventory = fridge,
                    catalog = dbIngredients,
                    onAdd = { ingredient ->
                        val name = ingredientKey(ingredient.name)
                        if (fridge.ingredients.none { ingredientKey(it.name) == name }) {
                            val tempId = newLocalId()
                            val localAdded = ingredient.copy(id = tempId)
                            val syncAction = decideFridgeSyncAction(localAdded, fridge.ingredients, serverFridgeItems)
                            fridge = fridge.upsert(localAdded)
                            notify("Đã thêm ${ingredient.name}")
                            scope.launch {
                                val token = FirebaseAuthManager.getFreshIdToken() ?: return@launch
                                val remoteResult = when (syncAction) {
                                    is FridgeSyncAction.UpdateQuantity -> CookMateBackendClient.updateFridgeItem(
                                        syncAction.serverId, syncAction.quantity, token, catalogCategories,
                                    )
                                    is FridgeSyncAction.CreateNew -> CookMateBackendClient.upsertFridgeItem(
                                        syncAction.catalogId, syncAction.quantity, token, catalogCategories,
                                    )
                                    FridgeSyncAction.None -> null
                                }
                                remoteResult
                                    ?.onSuccess { remoteItem ->
                                        fridge = fridge.replaceItem(tempId, remoteItem)
                                        serverFridgeItems = serverFridgeItems.filterNot {
                                            it.id == remoteItem.id || (remoteItem.catalogId != null && it.catalogId == remoteItem.catalogId)
                                        } + remoteItem
                                    }
                                    ?.onFailure { err ->
                                        notify(err.message ?: "Không thể đồng bộ nguyên liệu tủ lạnh.")
                                    }
                            }
                        }
                    },
                    onToggle = { fridge = fridge.toggle(it) },
                    onManage = { navController.open(AppDestination.FridgeManagement) },
                    onRecommend = { navController.open(AppDestination.Recommendations) },
                    onShopping = {
                        val added = fridge.selected.map {
                            ShoppingItem(
                                name = it.name,
                                quantity = BigDecimal.ONE,
                                unit = it.unit,
                                ingredientId = it.catalogId,
                            )
                        }
                        personal.addShopping(added)
                        scope.launch {
                            val token = FirebaseAuthManager.getFreshIdToken() ?: return@launch
                            added.forEach { item ->
                                CookMateBackendClient.addShoppingItem(item, token)
                            }
                            CookMateBackendClient.fetchShoppingList(token).onSuccess { remote ->
                                personal.replaceShopping(remote)
                            }
                        }
                        navController.open(AppDestination.ShoppingList)
                        notify("Đã thêm nguyên liệu đã chọn")
                    },
                )
            }
            composable(AppDestination.FridgeManagement.route) {
                IngredientManagementScreen(
                    ingredients = fridge.ingredients,
                    onBack = { navController.popBackStack() },
                    catalog = dbIngredients,
                    onSave = { ingredient ->
                        val existingItem = fridge.ingredients.firstOrNull {
                            it.id == ingredient.id || (ingredient.catalogId != null && it.catalogId == ingredient.catalogId)
                        }
                        val localId = existingItem?.id ?: ingredient.id.takeUnless { it.isBlank() } ?: newLocalId()
                        val syncAction = decideFridgeSyncAction(
                            edited = ingredient.copy(id = localId),
                            currentLocalItems = fridge.ingredients,
                            lastServerItems = serverFridgeItems,
                        )
                        fridge = fridge.upsert(ingredient.copy(id = localId))
                        notify(if (existingItem != null) "Đã cập nhật ${ingredient.name}" else "Đã thêm ${ingredient.name}")
                        scope.launch {
                            val token = FirebaseAuthManager.getFreshIdToken() ?: return@launch
                            val remoteResult = when (syncAction) {
                                is FridgeSyncAction.UpdateQuantity -> CookMateBackendClient.updateFridgeItem(
                                    syncAction.serverId, syncAction.quantity, token, catalogCategories,
                                )
                                is FridgeSyncAction.CreateNew -> CookMateBackendClient.upsertFridgeItem(
                                    syncAction.catalogId, syncAction.quantity, token, catalogCategories,
                                )
                                FridgeSyncAction.None -> null
                            }
                            remoteResult
                                ?.onSuccess { remoteItem ->
                                    fridge = fridge.replaceItem(localId, remoteItem)
                                    serverFridgeItems = serverFridgeItems.filterNot {
                                        it.id == remoteItem.id || (remoteItem.catalogId != null && it.catalogId == remoteItem.catalogId)
                                    } + remoteItem
                                }
                                ?.onFailure { err ->
                                    notify(err.message ?: "Không thể đồng bộ nguyên liệu tủ lạnh.")
                                }
                        }
                    },
                    onRemove = {
                        val serverId = resolveServerFridgeId(it, fridge.ingredients, serverFridgeItems)
                        fridge = fridge.remove(it)
                        notify("Đã xóa ${it.name}")
                        if (serverId != null) {
                            scope.launch {
                                val token = FirebaseAuthManager.getFreshIdToken() ?: return@launch
                                CookMateBackendClient.deleteFridgeItem(serverId, token)
                                    .onSuccess {
                                        serverFridgeItems = serverFridgeItems.filterNot { item -> item.id == serverId }
                                    }
                                    .onFailure { err ->
                                        notify(err.message ?: "Không thể xóa nguyên liệu trên máy chủ.")
                                    }
                            }
                        }
                    },
                )
            }
            composable(AppDestination.Recommendations.route) {
                val selectedFridge = remember(fridge.ingredients, fridge.selectedIds) {
                    fridge.ingredients.filter { it.id in fridge.selectedIds }
                }
                RecipeRecommendationsScreen(
                    recipes = allRecipes,
                    inventory = selectedFridge,
                    excludedNames = allergyKeys,
                    excludedIds = allergyIds.toSet(),
                    favorites = favorites,
                    onBack = { navController.popBackStack() },
                    onOpenRecipe = { openRecipe(it, AppDestination.Fridge) },
                    onToggleFavorite = ::toggleFavorite,
                )
            }
            composable(AppDestination.Create.route) {
                val author = profileName ?: "Bếp của tôi"
                RecipeCreationScreen(
                    draft = personal.draft,
                    onChange = { personal.draft = it },
                    onBack = { leaveDraft { navController.popBackStack() } },
                    onPreview = { navController.open(AppDestination.RecipePreview) },
                    ingredientCatalog = dbIngredients,
                    onSaveDraft = {
                        if (isSavingRecipe) return@RecipeCreationScreen
                        val candidate = personal.draft.toRecipe("personal-${UUID.randomUUID()}", author, dbIngredients)
                            ?.copy(authorId = recipeAccount?.let { "local-$it" }) ?: return@RecipeCreationScreen
                        isSavingRecipe = true
                        scope.launch {
                            try {
                                val token = FirebaseAuthManager.getFreshIdToken()
                                if (token == null) {
                                    personal.saveRecipe(author, recipeAccount, dbIngredients)
                                    navController.popBackStack()
                                    notify("Đã lưu bản nháp công thức trên thiết bị.")
                                    return@launch
                                }
                                var uploadedCover = candidate.thumbnailUrl
                                if (!candidate.localPhotoUri.isNullOrBlank()) {
                                    val coverResult = CookMateBackendClient.uploadImageUri(context, candidate.localPhotoUri, token)
                                    uploadedCover = coverResult.getOrElse { err ->
                                        notify("Tải ảnh bìa thất bại: ${err.message ?: "Lỗi tải ảnh"}")
                                        return@launch
                                    }
                                }
                                val uploadedSteps = mutableMapOf<Int, com.foodsocial.app.domain.model.RecipeStepMedia>()
                                for ((idx, media) in candidate.stepMedia) {
                                    val stepUrl = if (!media.localPhotoUri.isNullOrBlank()) {
                                        CookMateBackendClient.uploadImageUri(context, media.localPhotoUri, token).getOrElse { err ->
                                            notify("Tải ảnh bước ${idx + 1} thất bại: ${err.message ?: "Lỗi tải ảnh"}")
                                            return@launch
                                        }
                                    } else media.imageUrl
                                    uploadedSteps[idx] = media.copy(imageUrl = stepUrl)
                                }
                                CookMateBackendClient.createOrUpdateRecipe(
                                    candidate.copy(thumbnailUrl = uploadedCover, stepMedia = uploadedSteps),
                                    RecipeStatus.DRAFT,
                                    token,
                                ).onSuccess { remote ->
                                    personal.replaceRecipe(candidate.id, remote, recipeAccount)
                                    personal.draft = RecipeDraft()
                                    myBackendRecipes = (listOf(remote) + myBackendRecipes).distinctBy { it.id }
                                    dbRecipeDetails = dbRecipeDetails + (remote.id to remote)
                                    loadInitialDbData(resetPage = true)
                                    navController.popBackStack()
                                    notify("Đã lưu bản nháp công thức (DRAFT).")
                                }.onFailure { err ->
                                    notify(err.message ?: "Không thể lưu bản nháp lên máy chủ.")
                                }
                            } finally {
                                isSavingRecipe = false
                            }
                        }
                    },
                )
            }
            composable(AppDestination.RecipePreview.route) {
                val author = profileName ?: "Bếp của tôi"
                val preview = personal.draft.toRecipe("draft-preview", author, dbIngredients)
                if (preview == null) {
                    MissingRecipe { navController.popBackStack() }
                } else {
                    fun persistRecipe(targetStatus: RecipeStatus) {
                        if (isSavingRecipe) return
                        val candidate = personal.draft.toRecipe("personal-${UUID.randomUUID()}", author, dbIngredients)
                            ?.copy(authorId = recipeAccount?.let { "local-$it" }) ?: return
                        if (targetStatus == RecipeStatus.PUBLISHED &&
                            candidate.localPhotoUri.isNullOrBlank() &&
                            !isValidRemoteImageUrl(candidate.thumbnailUrl)
                        ) {
                            notify("Cần có ảnh bìa để đăng công khai (PUBLISHED). Bạn vẫn có thể lưu bản nháp (DRAFT).")
                            return
                        }
                        isSavingRecipe = true
                        scope.launch {
                            try {
                                val token = FirebaseAuthManager.getFreshIdToken()
                                if (token == null) {
                                    personal.saveRecipe(author, recipeAccount, dbIngredients)
                                    if (!navController.popBackStack(AppDestination.MyRecipes.route, inclusive = false)) {
                                        navController.popBackStack(AppDestination.Home.route, inclusive = false)
                                        switchTab(AppDestination.Profile)
                                        if (navController.currentDestination?.route != AppDestination.Profile.route) {
                                            navController.popBackStack(AppDestination.Profile.route, inclusive = false)
                                        }
                                        navController.open(AppDestination.MyRecipes)
                                    }
                                    notify("Đã lưu công thức trên thiết bị.")
                                    return@launch
                                }
                                var uploadedCover = candidate.thumbnailUrl
                                if (!candidate.localPhotoUri.isNullOrBlank()) {
                                    val coverResult = CookMateBackendClient.uploadImageUri(context, candidate.localPhotoUri, token)
                                    uploadedCover = coverResult.getOrElse { err ->
                                        val errMsg = err.message ?: "Lỗi tải ảnh bìa"
                                        if (targetStatus == RecipeStatus.PUBLISHED) {
                                            notify("Tải ảnh bìa thất bại: $errMsg. Công thức chưa được đăng công khai và được giữ ở bản nháp.")
                                        } else {
                                            notify("Tải ảnh bìa thất bại: $errMsg")
                                        }
                                        return@launch
                                    }
                                }
                                val uploadedSteps = mutableMapOf<Int, com.foodsocial.app.domain.model.RecipeStepMedia>()
                                for ((idx, media) in candidate.stepMedia) {
                                    val stepUrl = if (!media.localPhotoUri.isNullOrBlank()) {
                                        CookMateBackendClient.uploadImageUri(context, media.localPhotoUri, token).getOrElse { err ->
                                            notify("Tải ảnh bước ${idx + 1} thất bại: ${err.message ?: "Lỗi tải ảnh"}")
                                            return@launch
                                        }
                                    } else media.imageUrl
                                    uploadedSteps[idx] = media.copy(imageUrl = stepUrl)
                                }
                                CookMateBackendClient.createOrUpdateRecipe(
                                    candidate.copy(thumbnailUrl = uploadedCover, stepMedia = uploadedSteps),
                                    targetStatus,
                                    token,
                                ).onSuccess { remote ->
                                    personal.replaceRecipe(candidate.id, remote, recipeAccount)
                                    personal.draft = RecipeDraft()
                                    myBackendRecipes = (listOf(remote) + myBackendRecipes).distinctBy { it.id }
                                    dbRecipeDetails = dbRecipeDetails + (remote.id to remote)
                                    loadInitialDbData(resetPage = true)
                                    if (!navController.popBackStack(AppDestination.MyRecipes.route, inclusive = false)) {
                                        navController.popBackStack(AppDestination.Home.route, inclusive = false)
                                        switchTab(AppDestination.Profile)
                                        if (navController.currentDestination?.route != AppDestination.Profile.route) {
                                            navController.popBackStack(AppDestination.Profile.route, inclusive = false)
                                        }
                                        navController.open(AppDestination.MyRecipes)
                                    }
                                    notify(if (targetStatus == RecipeStatus.DRAFT) "Đã lưu bản nháp (DRAFT)" else "Đã đăng công thức công khai (PUBLISHED)")
                                }.onFailure { err ->
                                    notify(err.message ?: "Không thể lưu công thức lên máy chủ.")
                                }
                            } finally {
                                isSavingRecipe = false
                            }
                        }
                    }

                    RecipePreviewScreen(
                        recipe = preview,
                        onBack = { navController.popBackStack() },
                        onSave = { persistRecipe(RecipeStatus.PUBLISHED) },
                        onSaveDraft = { persistRecipe(RecipeStatus.DRAFT) },
                    )
                }
            }
            composable(AppDestination.EditRecipe.route) {
                val edit = personal.recipeEdit
                if (edit == null) {
                    MissingRecipe { navController.popBackStack() }
                } else {
                    RecipeCreationScreen(
                        draft = edit.draft,
                        onChange = personal::changeRecipeEdit,
                        onBack = {
                            val leave = {
                                personal.cancelRecipeEdit()
                                navController.popBackStack()
                                Unit
                            }
                            if (edit.draft != edit.original) afterDiscard = leave else leave()
                        },
                        onPreview = {
                            if (personal.previewRecipeEdit(recipeAccount, dbIngredients) == null) notify("Không thể mở bản xem trước")
                            else navController.open(AppDestination.EditRecipePreview)
                        },
                        editMode = true,
                        ingredientCatalog = dbIngredients,
                    )
                }
            }
            composable(AppDestination.EditRecipePreview.route) {
                val preview = personal.previewRecipeEdit(recipeAccount, dbIngredients)
                if (preview == null) {
                    MissingRecipe { navController.popBackStack() }
                } else {
                    fun persistEditedRecipe(targetStatus: RecipeStatus) {
                        if (isSavingRecipe) return
                        val edited = personal.previewRecipeEdit(recipeAccount, dbIngredients)
                        if (edited == null) {
                            notify("Chưa lưu được. Bản nháp vẫn còn.")
                            return
                        }
                        if (targetStatus == RecipeStatus.PUBLISHED &&
                            edited.localPhotoUri.isNullOrBlank() &&
                            !isValidRemoteImageUrl(edited.thumbnailUrl)
                        ) {
                            notify("Cần có ảnh bìa để đăng công khai (PUBLISHED). Bạn vẫn có thể lưu bản nháp (DRAFT).")
                            return
                        }
                        isSavingRecipe = true
                        scope.launch {
                            try {
                                val token = FirebaseAuthManager.getFreshIdToken()
                                if (token == null) {
                                    if (personal.saveRecipeEdit(recipeAccount, dbIngredients)) {
                                        navController.popBackStack(AppDestination.MyRecipes.route, inclusive = false)
                                        notify("Đã lưu thay đổi trên thiết bị.")
                                    } else {
                                        notify("Chưa lưu được. Bản nháp vẫn còn.")
                                    }
                                    return@launch
                                }
                                var uploadedCover = edited.thumbnailUrl
                                if (!edited.localPhotoUri.isNullOrBlank()) {
                                    val coverResult = CookMateBackendClient.uploadImageUri(context, edited.localPhotoUri, token)
                                    uploadedCover = coverResult.getOrElse { err ->
                                        val errMsg = err.message ?: "Lỗi tải ảnh bìa"
                                        if (targetStatus == RecipeStatus.PUBLISHED) {
                                            notify("Tải ảnh bìa thất bại: $errMsg. Công thức chưa được đăng công khai và được giữ ở bản nháp.")
                                        } else {
                                            notify("Tải ảnh bìa thất bại: $errMsg")
                                        }
                                        return@launch
                                    }
                                }
                                val uploadedSteps = mutableMapOf<Int, com.foodsocial.app.domain.model.RecipeStepMedia>()
                                for ((idx, media) in edited.stepMedia) {
                                    val stepUrl = if (!media.localPhotoUri.isNullOrBlank()) {
                                        CookMateBackendClient.uploadImageUri(context, media.localPhotoUri, token).getOrElse { err ->
                                            notify("Tải ảnh bước ${idx + 1} thất bại: ${err.message ?: "Lỗi tải ảnh"}")
                                            return@launch
                                        }
                                    } else media.imageUrl
                                    uploadedSteps[idx] = media.copy(imageUrl = stepUrl)
                                }
                                val editingBackendId = edited.id.takeUnless { it.startsWith("personal-") }
                                CookMateBackendClient.createOrUpdateRecipe(
                                    edited.copy(thumbnailUrl = uploadedCover, stepMedia = uploadedSteps),
                                    targetStatus,
                                    token,
                                    editingId = editingBackendId,
                                ).onSuccess { remote ->
                                    personal.saveRecipeEdit(recipeAccount, dbIngredients, remoteReplacement = remote)
                                    personal.replaceRecipe(edited.id, remote, recipeAccount)
                                    myBackendRecipes = myBackendRecipes.map { if (it.id == remote.id) remote else it }
                                        .let { list -> if (list.any { it.id == remote.id }) list else listOf(remote) + list }
                                    dbRecipeDetails = dbRecipeDetails + (remote.id to remote)
                                    loadInitialDbData(resetPage = true)
                                    navController.popBackStack(AppDestination.MyRecipes.route, inclusive = false)
                                    notify("Đã lưu thay đổi lên máy chủ")
                                }.onFailure { err ->
                                    notify(err.message ?: "Không thể lưu thay đổi lên máy chủ. Bản nháp vẫn được giữ nguyên.")
                                }
                            } finally {
                                isSavingRecipe = false
                            }
                        }
                    }

                    RecipePreviewScreen(
                        recipe = preview,
                        onBack = { navController.popBackStack() },
                        editMode = true,
                        onSave = { persistEditedRecipe(RecipeStatus.PUBLISHED) },
                        onSaveDraft = { persistEditedRecipe(RecipeStatus.DRAFT) },
                    )
                }
            }
            composable(AppDestination.MyRecipes.route) {
                MyRecipesScreen(
                    recipes = myRecipes,
                    favorites = favorites,
                    onBack = { navController.popBackStack() },
                    onCreate = { navController.open(AppDestination.Create) },
                    onOpen = { openRecipe(it, AppDestination.Profile) },
                    onToggle = ::toggleFavorite,
                    onEdit = if (recipeAccount == null) null else editHandler@{ recipe ->
                        val isServerRecipe = !recipe.id.startsWith("personal-") &&
                            !recipe.id.startsWith("local-") &&
                            !recipe.id.startsWith("shared-")
                        val cachedDetail = dbRecipeDetails[recipe.id]
                        val readyRecipe = when {
                            !isServerRecipe -> recipe
                            cachedDetail != null && cachedDetail.ingredients.isNotEmpty() && cachedDetail.steps.isNotEmpty() -> cachedDetail
                            recipe.ingredients.isNotEmpty() && recipe.steps.isNotEmpty() -> recipe
                            else -> null
                        }
                        if (readyRecipe != null) {
                            if (personal.beginRecipeEdit(readyRecipe, recipeAccount)) navController.open(AppDestination.EditRecipe)
                            else notify("Không có quyền sửa công thức này")
                            return@editHandler
                        }
                        if (isLoadingEditRecipe) return@editHandler
                        isLoadingEditRecipe = true
                        notify("Đang tải chi tiết công thức...")
                        scope.launch {
                            try {
                                val token = FirebaseAuthManager.getFreshIdToken()
                                CookMateBackendClient.fetchRecipeDetail(recipe.id, token)
                                    .onSuccess { detail ->
                                        dbRecipeDetails = dbRecipeDetails + (detail.id to detail)
                                        myBackendRecipes = myBackendRecipes.map { if (it.id == detail.id) detail else it }
                                        if (personal.beginRecipeEdit(detail, recipeAccount)) {
                                            navController.open(AppDestination.EditRecipe)
                                        } else {
                                            notify("Không có quyền sửa công thức này")
                                        }
                                    }
                                    .onFailure { err ->
                                        notify(err.message ?: "Không thể tải chi tiết công thức để chỉnh sửa.")
                                    }
                            } finally {
                                isLoadingEditRecipe = false
                            }
                        }
                    },
                    onDelete = if (recipeAccount == null) null else { recipe ->
                        val localDeleted = personal.deleteRecipe(recipe.id, recipeAccount)
                        val isBackendOwned = myBackendRecipes.any { it.id == recipe.id }
                        if (localDeleted || isBackendOwned) {
                            favoriteIds = ArrayList(favoriteIds - recipe.id)
                            myBackendRecipes = myBackendRecipes.filterNot { it.id == recipe.id }
                            dbRecipes = dbRecipes.filterNot { it.id == recipe.id }
                            scope.launch {
                                val token = FirebaseAuthManager.getFreshIdToken() ?: return@launch
                                if (!recipe.id.startsWith("personal-")) {
                                    CookMateBackendClient.deleteRecipe(recipe.id, token)
                                        .onSuccess { loadInitialDbData(resetPage = true) }
                                }
                            }
                            notify("Đã xóa công thức")
                        } else notify("Không thể xóa công thức này")
                    },
                )
            }
            composable(AppDestination.Utilities.route) {
                UtilitiesScreen(
                    onShopping = { navController.open(AppDestination.ShoppingList) },
                    onNewIngredient = { navController.open(AppDestination.NewIngredient) },
                )
            }
            composable(AppDestination.NewIngredient.route) {
                val proposals = remember(context) {
                    context.getSharedPreferences("cookmate-ingredient-proposals", Context.MODE_PRIVATE)
                }
                val catalogNames = remember(dbIngredients) { dbIngredients.map { ingredientKey(it.name) }.toSet() }
                NewIngredientScreen(
                    usedNames = catalogNames + proposals.all.keys,
                    onBack = { navController.popBackStack() },
                    onSave = { proposal ->
                        val key = ingredientKey(proposal.name)
                        val valid = ingredientProposalNameError(proposal.name, catalogNames + proposals.all.keys) == null
                        if (valid) {
                            val trimmedName = proposal.name.trim()
                            val unit = proposal.unit.ifBlank { "g" }
                            val tempId = "custom-$key"
                            proposals.edit().putString(key, proposal.encode()).apply()
                            // Thêm ngay vào danh mục trong RAM để dùng lập tức ở Tủ lạnh & Tạo món
                            if (dbIngredients.none { ingredientKey(it.name) == key }) {
                                dbIngredients = dbIngredients + Ingredient(
                                    id = tempId,
                                    name = trimmedName,
                                    category = proposal.category,
                                    unit = unit,
                                )
                            }
                            scope.launch {
                                val token = FirebaseAuthManager.getFreshIdToken() ?: return@launch
                                CookMateBackendClient.createCustomIngredient(
                                    name = trimmedName,
                                    category = proposal.category.name,
                                    standardUnit = unit,
                                    isAllergenCommon = proposal.isAllergenCommon,
                                    idToken = token,
                                ).onSuccess { createdId ->
                                    dbIngredients = dbIngredients.map { ing ->
                                        if (ing.id == tempId || ingredientKey(ing.name) == key) {
                                            ing.copy(id = "ing-$createdId", catalogId = createdId)
                                        } else ing
                                    }
                                }
                            }
                            navController.popBackStack()
                            notify("Đã thêm nguyên liệu mới. Bạn có thể dùng ngay trong Tủ lạnh và Tạo món!")
                        }
                        valid
                    },
                )
            }
            composable(AppDestination.ShoppingList.route) {
                ShoppingListScreen(
                    shopping = personal.shopping,
                    onBack = { navController.popBackStack() },
                    onSave = { item ->
                        val action = decideShoppingSaveAction(item, personal.shopping)
                        personal.saveShopping(item)
                        scope.launch {
                            val token = FirebaseAuthManager.getFreshIdToken() ?: return@launch
                            if (action == ShoppingSyncAction.UPDATE) {
                                CookMateBackendClient.updateShoppingItem(
                                    itemId = item.id,
                                    quantity = item.quantity?.toDouble(),
                                    unit = item.unit,
                                    isChecked = item.purchased,
                                    idToken = token,
                                )
                            } else {
                                CookMateBackendClient.addShoppingItem(item, token).onSuccess { remote ->
                                    personal.replaceShoppingItem(item.id, remote)
                                }
                            }
                        }
                        notify("Đã lưu mục mua sắm")
                    },
                    onToggle = { item ->
                        val nextChecked = !item.purchased
                        personal.toggleShopping(item)
                        if (!isLocalId(item.id)) {
                            scope.launch {
                                val token = FirebaseAuthManager.getFreshIdToken() ?: return@launch
                                CookMateBackendClient.toggleShoppingItem(item.id, nextChecked, token)
                            }
                        }
                    },
                    onClearPurchased = {
                        val removed = personal.clearPurchasedShopping()
                        scope.launch {
                            val token = FirebaseAuthManager.getFreshIdToken() ?: return@launch
                            CookMateBackendClient.clearCheckedShoppingItems(token)
                        }
                        if (removed > 0) notify("Đã xóa $removed mục đã mua")
                    },
                    onRemove = { item ->
                        personal.removeShopping(item)
                        if (!isLocalId(item.id)) {
                            scope.launch {
                                val token = FirebaseAuthManager.getFreshIdToken() ?: return@launch
                                CookMateBackendClient.deleteShoppingItem(item.id, token)
                            }
                        }
                        notify("Đã xóa mục mua sắm")
                    },
                )
            }
            composable("share-cooking/{recipeId}") { entry ->
                val id = entry.arguments?.getString("recipeId")
                val recipe = id?.let { recipesById[it] }
                if (recipe == null || viewerId == null) {
                    MissingRecipe { navController.popBackStack() }
                } else ShareCookingScreen(
                    cook = ownCook,
                    recipe = recipe,
                    onBack = { navController.popBackStack() },
                    onPublishComment = { caption, photoUris ->
                        scope.launch {
                            val token = FirebaseAuthManager.getFreshIdToken()
                            if (token == null) {
                                notify("Vui lòng đăng nhập Google để gửi bình luận thành quả.")
                                return@launch
                            }
                            val uploadedUrls = mutableListOf<String>()
                            for (uri in photoUris.take(3)) {
                                val uploadedUrl = CookMateBackendClient.uploadImageUri(context, uri, token).getOrElse { err ->
                                    notify(err.message ?: "Không thể tải ảnh thành quả lên máy chủ.")
                                    return@launch
                                }
                                uploadedUrls += uploadedUrl
                            }
                            CookMateBackendClient.createRecipeComment(recipe.id, caption, uploadedUrls, token)
                                .onSuccess {
                                    notify("Đã chia sẻ bình luận thành quả lên công thức gốc!")
                                    navController.popBackStack()
                                }
                                .onFailure { err -> notify(err.message ?: "Không thể đăng bình luận thành quả.") }
                        }
                    },
                )
            }
            composable(AppDestination.Profile.route) {
                if (guest) Column(
                    Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp, androidx.compose.ui.Alignment.CenterVertically),
                ) {
                    com.foodsocial.app.core.designsystem.CookMateLogo(Modifier.size(88.dp), badge = true)
                    Text("Chào mừng đến CookMate", style = MaterialTheme.typography.headlineSmall,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Text("Đăng nhập để lưu món yêu thích và quản lý công thức của bạn.",
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Button(onClick = ::returnToLogin, modifier = Modifier.fillMaxWidth()) { Text("Đăng nhập") }
                    TextButton(onClick = { openTab(AppDestination.Home) }) { Text("Tiếp tục khám phá") }
                } else PublicCookScreen(
                    ownCook.copy(
                        id = currentBackendUserId ?: ownCook.id,
                        followingCount = maxOf(ownFollowingCount, followedAuthors.size),
                        followersCount = ownFollowersCount,
                    ),
                    myRecipes.map { recipesById[it.id] ?: it },
                    false,
                    true,
                    onBack = { openTab(AppDestination.Home) },
                    onFollow = {},
                    onRecipe = { openRecipe(it, AppDestination.Profile) },
                    onEdit = { navController.open(AppDestination.EditProfile) },
                    onManagement = { navController.navigate("profile-management") },
                    onOpenCook = ::openCook,
                    onUsersLoaded = { loaded -> dbCooks = (dbCooks + loaded).distinctBy { it.id } },
                )
            }
            composable("profile-management") {
                ProfileScreen(
                    guest = guest,
                    onBack = { navController.popBackStack() },
                    allergyCount = allergyIds.size,
                    favoriteCount = favorites.size,
                    recipeCount = myRecipes.size,
                    unreadCount = notifications.count { it.id !in readNotifications },
                    onRecipes = { navController.open(AppDestination.MyRecipes) },
                    onFavorites = { navController.open(AppDestination.Favorites) },
                    onNotifications = { navController.open(AppDestination.Notifications) },
                    onSettings = { navController.open(AppDestination.Settings) },
                    onAllergies = ::editAllergies,
                    onLogin = ::returnToLogin,
                )
            }
            composable(AppDestination.EditProfile.route) {
                EditProfileScreen(
                    initialName = profileName.orEmpty(),
                    initialAvatarUri = avatarUri,
                    initialNickname = nickname,
                    initialBio = bio,
                    guest = guest,
                    onBack = { navController.popBackStack() },
                    onSave = { edits ->
                        if (guest) {
                            guestDisplayName = edits.fullName
                        } else {
                            displayName = edits.fullName
                            nickname = edits.nickname
                            bio = edits.bio
                        }
                        personal.renameRecipeAuthor(recipeAccount, edits.fullName)
                        avatar = edits.avatar
                        avatarUri = edits.avatarUri
                        profilePrefs.edit()
                            .putString("name", edits.fullName).putString("nickname", edits.nickname)
                            .putString("bio", edits.bio).putString("avatar", edits.avatar.name)
                            .putString("avatarUri", edits.avatarUri).apply()
                        if (!guest) {
                            AuthSessionStore.updateProfile(
                                context = context,
                                fullName = edits.fullName,
                                nickname = edits.nickname,
                                bio = edits.bio,
                                avatarUrl = edits.avatarUri,
                            )
                            scope.launch {
                                val token = FirebaseAuthManager.getFreshIdToken() ?: return@launch
                                val uploadedAvatar = edits.avatarUri?.takeIf { it.isNotBlank() }?.let { rawUri ->
                                    if (rawUri.startsWith("http://") || rawUri.startsWith("https://")) {
                                        rawUri
                                    } else {
                                        CookMateBackendClient.uploadUserAvatar(context, rawUri, token)
                                            .onSuccess { remoteUrl ->
                                                avatarUri = remoteUrl
                                                profilePrefs.edit().putString("avatarUri", remoteUrl).apply()
                                                AuthSessionStore.updateProfile(context = context, avatarUrl = remoteUrl)
                                            }
                                            .getOrNull()
                                    }
                                }
                                CookMateBackendClient.updateUserProfile(
                                    fullName = edits.fullName,
                                    nickname = edits.nickname,
                                    bio = edits.bio,
                                    avatarUrl = uploadedAvatar,
                                    idToken = token,
                                )
                            }
                        }
                        navController.popBackStack()
                        notify("Đã cập nhật hồ sơ")
                    },
                )
            }
            composable(AppDestination.Allergies.route) {
                if (!guest) {
                    AllergiesScreen(
                        catalog = allergyCatalog,
                        initialIds = allergyIds,
                        onBack = { navController.popBackStack() },
                        onSave = { ids ->
                            allergyIds = ArrayList(ids)
                            profilePrefs.edit().putStringSet("allergies", ids.map(Int::toString).toSet()).apply()
                            scope.launch {
                                val token = FirebaseAuthManager.getFreshIdToken() ?: return@launch
                                CookMateBackendClient.updateMyAllergies(ids, token)
                            }
                            navController.popBackStack()
                            notify("Đã lưu danh sách dị ứng")
                        },
                    )
                } else {
                    LaunchedEffect(Unit) { navController.popBackStack() }
                }
            }
            composable(AppDestination.Notifications.route) {
                NotificationScreen(
                    notifications = notifications,
                    readIds = readNotifications.toSet(),
                    isTargetAvailable = { target ->
                        when (target) {
                            is NotificationTarget.Recipe -> target.recipeId in recipesById
                            is NotificationTarget.Profile -> cooks.any { it.id == target.userId }
                        }
                    },
                    onBack = { navController.popBackStack() },
                    onRead = { markRead(it.id) },
                    onOpen = { notification ->
                        markRead(notification.id)
                        when (val target = notification.target) {
                            is NotificationTarget.Recipe -> recipesById[target.recipeId]?.let {
                                openRecipe(it, AppDestination.Profile)
                            }
                            is NotificationTarget.Profile -> openCook(target.userId)
                            null -> Unit
                        }
                    },
                    onReadAll = {
                        readNotifications = ArrayList((readNotifications + notifications.map { it.id }).distinct())
                        scope.launch {
                            val token = FirebaseAuthManager.getFreshIdToken() ?: return@launch
                            CookMateBackendClient.markAllNotificationsRead(token)
                        }
                    },
                )
            }
            composable(AppDestination.Settings.route) {
                SettingsScreen(
                    guest = guest,
                    largeText = largeText,
                    onLargeText = onLargeText,
                    onBack = { navController.popBackStack() },
                    onLogin = ::returnToLogin,
                    onSignOut = ::signOut,
                )
            }
        }
    }

    afterDiscard?.let { onLeave ->
        AlertDialog(
            onDismissRequest = { afterDiscard = null },
            title = { Text("Bỏ công thức chưa lưu?") },
            text = { Text("Nội dung bạn đã nhập sẽ bị mất khi rời màn này.") },
            dismissButton = { TextButton(onClick = { afterDiscard = null }) { Text("Tiếp tục sửa") } },
            confirmButton = {
                TextButton(onClick = {
                    afterDiscard = null
                    onLeave()
                }) { Text("Bỏ thay đổi") }
            },
        )
    }
}

private fun NavHostController.open(destination: AppDestination) {
    navigate(destination.route) { launchSingleTop = true }
}

private fun NavHostController.replaceFrom(source: AppDestination, target: AppDestination) {
    navigate(target.route) {
        popUpTo(source.route) { inclusive = true }
        launchSingleTop = true
    }
}

@Composable
private fun MissingRecipe(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        RecipeHeader("Công thức", onBack)
        RecipeEmpty("Không tìm thấy công thức", "Quay lại danh sách để chọn một món khác.")
    }
}
