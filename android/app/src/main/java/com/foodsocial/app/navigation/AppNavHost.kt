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
import com.foodsocial.app.features.ai_assistant.AiAssistantScreen
import com.foodsocial.app.features.ai_assistant.AiChatHistoryScreen
import com.foodsocial.app.features.ai_assistant.AiAssistantViewModel
import com.foodsocial.app.features.ai_assistant.AiChatHistoryStore
import com.foodsocial.app.features.ai_assistant.MockAiChatRepository
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.foodsocial.app.core.designsystem.CookMateBottomBar
import com.foodsocial.app.core.designsystem.RecipeEmpty
import com.foodsocial.app.core.designsystem.RecipeHeader
import com.foodsocial.app.data.local.sampleRecipes
import com.foodsocial.app.data.local.sampleIngredients
import com.foodsocial.app.domain.model.Recipe
import com.foodsocial.app.domain.model.RecipeCategory
import com.foodsocial.app.domain.model.ShoppingItem
import com.foodsocial.app.domain.model.ingredientKey
import com.foodsocial.app.domain.model.CatalogRecipeCategory
import com.foodsocial.app.domain.model.planRecipeShopping
import com.foodsocial.app.features.auth.LoginScreen
import com.foodsocial.app.features.auth.OnboardingScreen
import com.foodsocial.app.features.auth.SplashScreen
import com.foodsocial.app.features.profile.PublicCook
import com.foodsocial.app.features.profile.PublicCookScreen
import com.foodsocial.app.features.profile.sampleCooks
import com.foodsocial.app.features.profile.publishedRecipes
import com.foodsocial.app.features.profile.toggleFollow
import com.foodsocial.app.features.feed.*
import com.foodsocial.app.features.feed.HomeRecipeSection
import com.foodsocial.app.features.feed.RecipeCategoriesScreen
import com.foodsocial.app.features.notification.NotificationScreen
import com.foodsocial.app.features.notification.NotificationTarget
import com.foodsocial.app.features.notification.sampleNotifications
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
    val allergyCatalog = remember {
        sampleIngredients.mapNotNull { item -> item.catalogId?.let { AllergyIngredient(it, item.name) } }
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
    val communityStore = remember(context) {
        CommunityStore(context.getSharedPreferences("cookmate-community", Context.MODE_PRIVATE))
    }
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
    val cooks = sampleCooks + otherCooks + listOfNotNull(viewerId?.let {
        PublicCook(it, nickname.orEmpty(), profileName.orEmpty(), bio.orEmpty(), 0, 0, avatarUri)
    })
    var followedAuthors by remember(profilePrefs, viewerId) {
        val initial = if (recipeAccount == "bep_nha") {
            sampleRecipes.filter { it.followedAuthor }.mapNotNull { it.authorId }.toSet()
        } else emptySet()
        mutableStateOf(profilePrefs.getStringSet("followedAuthorIds", initial).orEmpty().toSet())
    }
    val myRecipes = personal.recipesFor(recipeAccount)
    val notifications = remember { sampleNotifications() }
    var readNotifications by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    var favoriteIds by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    var fridge by rememberSaveable(stateSaver = FridgeInventory.saver) {
        mutableStateOf(FridgeInventory())
    }
    val favorites = favoriteIds.toSet()
    val originals = (personal.recipes + sampleRecipes).associateBy(Recipe::id)
    val shares = communityStore.posts.recipeShares()
    val sharedRecipes = shares.mapNotNull { post ->
        val original = (originals[post.recipeId] ?: post.sourceSnapshot)?.takeIf { it.isPublic || it.authorId == post.authorId }
        val author = cooks.firstOrNull { it.id == post.authorId }
        if (original == null || author == null) null else original.copy(
            id = "shared-${post.id}", authorId = author.id, author = author.name,
            localPhotoUri = post.photo ?: original.localPhotoUri, isPublic = !post.draft,
            description = listOf("Công thức gốc: ${original.title} · ${original.author}", post.caption,
                original.description).filter(String::isNotBlank).joinToString("\n\n"),
            createdAt = post.date,
        )
    }
    val allRecipes = (myRecipes.filter { it.isPublic } + sharedRecipes.filter { it.isPublic } + sampleRecipes)
        .distinctBy(Recipe::id).map(personal.interactions::reviewed)
    val allergyNames = allergyCatalog.filter { it.id in allergyIds }.map { it.name }
    val allergyKeys = allergyNames.map(::ingredientKey).toSet()
    val recipesById = (personal.recipes.filter { it.isPublic || it.authorId == viewerId } + allRecipes).associateBy(Recipe::id)
    var afterDiscard by remember { mutableStateOf<(() -> Unit)?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var loginRequired by remember { mutableStateOf(false) }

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
    }

    fun openCook(id: String) {
        navController.navigate("public-profile/${android.net.Uri.encode(id)}") { launchSingleTop = true }
    }

    fun changeFollow(id: String) {
        if (viewerId == null) { loginRequired = true }
        else {
            followedAuthors = toggleFollow(followedAuthors, viewerId, id)
            profilePrefs.edit().putStringSet("followedAuthorIds", followedAuthors).apply()
        }
    }

    fun openAuthor(recipe: Recipe) {
        recipe.authorId?.takeIf { id -> cooks.any { it.id == id } }?.let { id ->
            navController.navigate("public-profile/${android.net.Uri.encode(id)}") { launchSingleTop = true }
        }
    }

    fun openRecipe(recipe: Recipe, source: AppDestination = AppDestination.Home) {
        navController.navigate("${AppDestination.RecipeDetail.route}/${recipe.id}?tab=${source.route}") {
            launchSingleTop = true
        }
    }

    fun openCategory(category: RecipeCategory) {
        navController.navigate("${AppDestination.CategoryRecipes.route}/${category.name}") {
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
        accountKey = if (name == null) GuestAccount else nickname.orEmpty().lowercase(java.util.Locale.ROOT)
        val prefs = context.getSharedPreferences("cookmate-profile-$accountKey", Context.MODE_PRIVATE)
        displayName = if (name == null) null else prefs.getString("name", name)
        guestDisplayName = if (name == null) prefs.getString("name", null) else null
        nickname = if (name == null) null else prefs.getString("nickname", nickname)
        bio = prefs.getString("bio", bio)
        avatar = SampleAvatar.entries.firstOrNull { it.name == prefs.getString("avatar", null) } ?: SampleAvatar.Chef
        avatarUri = prefs.getString("avatarUri", null)
        allergyIds = ArrayList(prefs.getStringSet("allergies", emptySet()).orEmpty().mapNotNull { it.toIntOrNull() })
        navController.replaceFrom(AppDestination.Login, AppDestination.Home)
    }

    fun returnToLogin() {
        AppDestination.bottomBarItems.forEach { navController.clearBackStack(it.route) }
        navController.replaceFrom(AppDestination.Home, AppDestination.Login)
    }

    fun signOut() {
        accountKey = GuestAccount
        displayName = null
        nickname = null
        bio = null
        allergyIds = arrayListOf()
        guestDisplayName = null
        avatar = SampleAvatar.Chef
        avatarUri = null
        favoriteIds = arrayListOf()
        fridge = FridgeInventory()
        personal.reset(keepPublishedRecipes = true)
        readNotifications = arrayListOf()
        returnToLogin()
    }

    fun markRead(id: String) {
        if (id !in readNotifications) readNotifications = ArrayList(readNotifications + id)
    }

    fun editAllergies() {
        if (guest) { loginRequired = true }
        else navController.navigate(AppDestination.Allergies.route) { launchSingleTop = true }
    }

    val aiFactory = remember(context, accountKey) {
        viewModelFactory {
            initializer {
                val preferences = context.getSharedPreferences("cookmate-ai-history-$accountKey", Context.MODE_PRIVATE)
                AiAssistantViewModel(MockAiChatRepository(), AiChatHistoryStore(preferences))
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
                SplashScreen { navController.replaceFrom(AppDestination.Splash, AppDestination.Onboarding) }
            }
            composable(AppDestination.Onboarding.route) {
                OnboardingScreen { navController.replaceFrom(AppDestination.Onboarding, AppDestination.Login) }
            }
            composable(AppDestination.Login.route) {
                LoginScreen(
                    onGoogleLoginClick = { navController.open(AppDestination.ProfileSetup) },
                    onReturningSampleClick = {
                        nickname = "bep_nha"
                        bio = "Thử món mới mỗi tuần."
                        enterHome("Bếp nhà")
                        notify("Đã mở phiên CookMate mẫu")
                    },
                    onGuestClick = { enterHome(null) },
                )
            }
            composable(AppDestination.ProfileSetup.route) {
                ProfileSetupScreen(
                    onComplete = { fullName, newNickname ->
                        nickname = newNickname
                        enterHome(fullName)
                        notify("Đã thiết lập hồ sơ mẫu")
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
                )
            }
            composable(AppDestination.AiAssistant.route) { entry ->
                val model: AiAssistantViewModel = viewModel(viewModelStoreOwner = entry, factory = aiFactory)
                AiAssistantScreen(
                    model,
                    onBack = { navController.popBackStack() },
                    onHistory = { navController.open(AppDestination.AiChatHistory) },
                )
            }
            composable(AppDestination.AiChatHistory.route) { entry ->
                val chatEntry = remember(entry) { navController.getBackStackEntry(AppDestination.AiAssistant.route) }
                val model: AiAssistantViewModel = viewModel(viewModelStoreOwner = chatEntry, factory = aiFactory)
                AiChatHistoryScreen(model, onBack = { navController.popBackStack() })
            }
            composable(AppDestination.Categories.route) {
                RecipeCategoriesScreen(
                    allRecipes, onBack = { navController.popBackStack() }, onCategory = ::openCategory,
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
                    )
                } else MissingRecipe { navController.popBackStack() }
            }
            composable("${AppDestination.CategoryRecipes.route}/{$CategoryName}") { entry ->
                val key = entry.arguments?.getString(CategoryName)
                val category = RecipeCategory.entries.firstOrNull { it.name == key }
                val catalogCategory = CatalogRecipeCategory.entries.firstOrNull { it.slug == key }
                val recipes = remember(category, catalogCategory, allRecipes) {
                    allRecipes.filter { it.category == category || it.catalogCategory == catalogCategory }
                }
                SearchScreen(recipes, favorites, false, { navController.popBackStack() }, { openRecipe(it) }, ::toggleFavorite, filterStore,
                    title = category?.label ?: catalogCategory?.label ?: AppDestination.CategoryRecipes.title, allergyKeys = allergyKeys, allergyIds = allergyIds.toSet(),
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
                            RecipeFeedback(recipe, accountKey.takeUnless { guest }, profileName, avatar, avatarUri,
                                personal.interactions, onLogin = { loginRequired = true })
                        },
                        onShopping = shopping@{
                            if (guest) { loginRequired = true; return@shopping }
                            val plan = planRecipeShopping(recipe, fridge.ingredients)
                            if (plan.items.isNotEmpty()) {
                                personal.addShopping(plan.items)
                                navController.open(AppDestination.ShoppingList)
                            }
                            notify(when {
                                plan.uncheckedCount > 0 -> "Có ${plan.uncheckedCount} nguyên liệu cần kiểm tra định lượng hoặc đơn vị."
                                plan.items.isEmpty() -> "Tủ lạnh đã đủ nguyên liệu."
                                else -> "Đã thêm nguyên liệu còn thiếu vào danh sách mua sắm."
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
                        if (viewerId == null) loginRequired = true
                        else navController.navigate("share-cooking/${recipe.id}")
                    }, onSaveDraft = {
                        if (viewerId == null) loginRequired = true
                        else {
                            val source = shares.firstOrNull { "shared-${it.id}" == recipe.id }?.recipeId ?: recipe.id
                            val existing = shares.firstOrNull { it.authorId == viewerId && it.recipeId == source }
                            if (existing?.draft != false) communityStore.saveShare(viewerId, source,
                                existing?.caption.orEmpty(), existing?.photo, draft = true,
                                sourceSnapshot = originals[source]?.takeIf { it.authorId?.startsWith("local-") == true })
                            navController.popBackStack(AppDestination.Home.route, false)
                            switchTab(AppDestination.Profile)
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
                    catalog = sampleIngredients,
                    onAdd = { ingredient ->
                        val name = ingredientKey(ingredient.name)
                        if (fridge.ingredients.none { ingredientKey(it.name) == name }) {
                            fridge = fridge.upsert(ingredient.copy(id = UUID.randomUUID().toString()))
                            notify("Đã thêm ${ingredient.name}")
                        }
                    },
                    onToggle = { fridge = fridge.toggle(it) },
                    onManage = { navController.open(AppDestination.FridgeManagement) },
                    onRecommend = { navController.open(AppDestination.Recommendations) },
                    onShopping = {
                        personal.addShopping(fridge.selected.map { ShoppingItem(it.name, BigDecimal.ONE, "") })
                        navController.open(AppDestination.ShoppingList)
                        notify("Đã thêm nguyên liệu đã chọn")
                    },
                )
            }
            composable(AppDestination.FridgeManagement.route) {
                IngredientManagementScreen(
                    ingredients = fridge.ingredients,
                    onBack = { navController.popBackStack() },
                    onSave = { ingredient ->
                        val existing = fridge.ingredients.any {
                            it.id == ingredient.id || (ingredient.catalogId != null && it.catalogId == ingredient.catalogId)
                        }
                        fridge = fridge.upsert(ingredient)
                        notify(if (existing) "Đã cập nhật ${ingredient.name}" else "Đã thêm ${ingredient.name}")
                    },
                    onRemove = {
                        fridge = fridge.remove(it)
                        notify("Đã xóa ${it.name}")
                    },
                )
            }
            composable(AppDestination.Recommendations.route) {
                RecipeRecommendationsScreen(
                    recipes = allRecipes,
                    inventory = fridge.ingredients,
                    excludedNames = allergyKeys,
                    excludedIds = allergyIds.toSet(),
                    favorites = favorites,
                    onBack = { navController.popBackStack() },
                    onOpenRecipe = { openRecipe(it, AppDestination.Fridge) },
                    onToggleFavorite = ::toggleFavorite,
                )
            }
            composable(AppDestination.Create.route) {
                RecipeCreationScreen(
                    draft = personal.draft,
                    onChange = { personal.draft = it },
                    onBack = { leaveDraft { navController.popBackStack() } },
                    onPreview = { navController.open(AppDestination.RecipePreview) },
                )
            }
            composable(AppDestination.RecipePreview.route) {
                val author = profileName ?: "Bếp của tôi"
                val preview = personal.draft.toRecipe("draft-preview", author)
                if (preview == null) {
                    MissingRecipe { navController.popBackStack() }
                } else {
                    RecipePreviewScreen(preview, onBack = { navController.popBackStack() }, onSave = {
                        if (personal.saveRecipe(author, recipeAccount) != null) {
                            if (!navController.popBackStack(AppDestination.MyRecipes.route, inclusive = false)) {
                                navController.popBackStack(AppDestination.Home.route, inclusive = false)
                                switchTab(AppDestination.Profile)
                                if (navController.currentDestination?.route != AppDestination.Profile.route) {
                                    navController.popBackStack(AppDestination.Profile.route, inclusive = false)
                                }
                                navController.open(AppDestination.MyRecipes)
                            }
                            notify("Đã lưu công thức")
                        }
                    })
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
                            if (personal.previewRecipeEdit(recipeAccount) == null) notify("Không thể mở bản xem trước")
                            else navController.open(AppDestination.EditRecipePreview)
                        },
                        editMode = true,
                    )
                }
            }
            composable(AppDestination.EditRecipePreview.route) {
                val preview = personal.previewRecipeEdit(recipeAccount)
                if (preview == null) {
                    MissingRecipe { navController.popBackStack() }
                } else {
                    RecipePreviewScreen(preview, onBack = { navController.popBackStack() }, editMode = true) {
                        if (personal.saveRecipeEdit(recipeAccount)) {
                            navController.popBackStack(AppDestination.MyRecipes.route, inclusive = false)
                            notify("Đã lưu thay đổi trên thiết bị")
                        } else {
                            notify("Chưa lưu được. Bản nháp vẫn còn.")
                        }
                    }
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
                    onEdit = if (recipeAccount == null) null else { recipe ->
                        if (personal.beginRecipeEdit(recipe.id, recipeAccount)) navController.open(AppDestination.EditRecipe)
                        else notify("Không có quyền sửa công thức này")
                    },
                    onDelete = if (recipeAccount == null) null else { recipe ->
                        if (personal.deleteRecipe(recipe.id, recipeAccount)) {
                            favoriteIds = ArrayList(favoriteIds - recipe.id)
                            notify("Đã xóa công thức trên thiết bị")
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
                val catalogNames = remember { sampleIngredients.map { ingredientKey(it.name) }.toSet() }
                NewIngredientScreen(
                    usedNames = catalogNames + proposals.all.keys,
                    onBack = { navController.popBackStack() },
                    onSave = { proposal ->
                        val key = ingredientKey(proposal.name)
                        val valid = ingredientProposalNameError(proposal.name, catalogNames + proposals.all.keys) == null
                        if (valid) {
                            proposals.edit().putString(key, proposal.encode()).apply()
                            navController.popBackStack()
                            notify("Đã lưu đề xuất nguyên liệu trên thiết bị.")
                        }
                        valid
                    },
                )
            }
            composable(AppDestination.ShoppingList.route) {
                ShoppingListScreen(
                    shopping = personal.shopping,
                    onBack = { navController.popBackStack() },
                    onSave = {
                        personal.saveShopping(it)
                        notify("Đã lưu mục mua sắm")
                    },
                    onToggle = personal::toggleShopping,
                    onClearPurchased = {
                        val removed = personal.clearPurchasedShopping()
                        if (removed > 0) notify("Đã xóa $removed mục đã mua trên thiết bị")
                    },
                    onRemove = {
                        personal.removeShopping(it)
                        notify("Đã xóa mục mua sắm")
                    },
                )
            }
            composable("share-cooking/{recipeId}") { entry ->
                val id = entry.arguments?.getString("recipeId")
                val share = shares.firstOrNull { "shared-${it.id}" == id }
                val recipe = originals[share?.recipeId ?: id] ?: share?.sourceSnapshot
                if (recipe == null || viewerId == null || (share?.draft == true && share.authorId != viewerId) ||
                    (!recipe.isPublic && recipe.authorId != viewerId)) {
                    MissingRecipe { navController.popBackStack() }
                } else ShareCookingScreen(ownCook, recipe, { navController.popBackStack() }, share?.caption.orEmpty(), share?.photo) { caption, photo ->
                    val saved = communityStore.saveShare(viewerId, recipe.id, caption, photo,
                        sourceSnapshot = recipe.takeIf { it.authorId?.startsWith("local-") == true })
                    navController.popBackStack()
                    navController.navigate("${AppDestination.RecipeDetail.route}/shared-$saved?tab=${AppDestination.Profile.route}") {
                        launchSingleTop = true
                    }
                }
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
                    ownCook.copy(followingCount = followedAuthors.size,
                        followersCount = previousCooks.all.values.filterIsInstance<String>().count { key ->
                            context.getSharedPreferences("cookmate-profile-$key", Context.MODE_PRIVATE)
                                .getStringSet("followedAuthorIds", emptySet()).orEmpty().contains(viewerId)
                        }),
                    (myRecipes + sharedRecipes.filter { it.authorId == viewerId }).map { recipesById[it.id] ?: it }, false, true,
                    onBack = { openTab(AppDestination.Home) },
                    onFollow = {},
                    onRecipe = {
                        if (!it.isPublic) navController.navigate("share-cooking/${it.id}")
                        else openRecipe(it, AppDestination.Profile)
                    },
                    onEdit = { navController.open(AppDestination.EditProfile) },
                    onManagement = { navController.navigate("profile-management") },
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
                            navController.popBackStack()
                            notify("Đã lưu dị ứng trong phiên mẫu")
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
                            null -> Unit
                        }
                    },
                    onReadAll = {
                        readNotifications = ArrayList((readNotifications + notifications.map { it.id }).distinct())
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
