package com.foodsocial.app.features.feed

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.foodsocial.app.core.designsystem.*
import com.foodsocial.app.domain.model.Recipe
import com.foodsocial.app.features.profile.PublicCookAvatar
import kotlinx.coroutines.delay

@Composable
internal fun HomeScreen(
    publicRecipes: List<Recipe>,
    cooks: Map<String, com.foodsocial.app.features.profile.PublicCook>,
    onLogin: () -> Unit,
    onOpenAi: () -> Unit,
    displayName: String?,
    guest: Boolean,
    recipes: List<Recipe>,
    followedAuthors: Set<String>,
    favorites: Set<String>,
    onSearch: () -> Unit,
    onFilter: () -> Unit,
    onSection: (HomeRecipeSection, Boolean) -> Unit,
    onOpenAuthor: ((Recipe) -> Unit)?,
    onOpenRecipe: (Recipe) -> Unit,
    onToggleFavorite: (Recipe) -> Unit,
    homeBannerText: String = "",
    feedPageSize: Int = 10,
    isLoadingRemote: Boolean = false,
    remoteError: String? = null,
    onRetryRemote: (() -> Unit)? = null,
    hasMoreRecipes: Boolean = false,
    onLoadMoreRecipes: (() -> Unit)? = null,
) {
    var tab by rememberSaveable { mutableIntStateOf(1) }
    var loaded by rememberSaveable { mutableStateOf(false) }
    val following = tab == 0
    val sections = remember(recipes) {
        HomeRecipeSection.entries.map { it to it.recipesFrom(recipes, null) }.filter { it.second.isNotEmpty() }
    }
    val followedRecipes = publicRecipes.filter { it.isPublic && it.authorId in followedAuthors }.sortedByDescending { it.createdAt }
    val followingScroll = rememberLazyListState()
    val discoveryScroll = rememberLazyListState()
    LaunchedEffect(tab) { if (tab !in 0..1) tab = 1 }
    LaunchedEffect(Unit) {
        if (!loaded) {
            delay(250)
            loaded = true
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = if (following) followingScroll else discoveryScroll,
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(if (tab == 1) 16.dp else 10.dp),
    ) {
        item(key = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CookMateLogo(Modifier.size(40.dp), badge = true)
                    OutlinedButton(shape = MaterialTheme.shapes.small, onClick = onSearch, modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                        Text("Tìm món hoặc người dùng")
                    }
                    TextButton(onClick = onFilter) { Text("Lọc") }
                }
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        displayName?.let { "Chào, $it!" } ?: "Bạn đang dùng CookMate ở chế độ khách.",
                        modifier = Modifier.weight(1f).padding(start = 4.dp),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    SmallFloatingActionButton(
                        onClick = onOpenAi, modifier = Modifier.size(48.dp),
                        shape = CircleShape, containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ) { Icon(Icons.Rounded.SmartToy, "Mở CookMate AI") }
                }
                if (homeBannerText.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    ) {
                        Text(
                            text = homeBannerText,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
                PrimaryTabRow(selectedTabIndex = if (following) 0 else 1) {
                    Tab(following, onClick = { tab = 0 }, text = { Text("Đang theo dõi", maxLines = 1, style = MaterialTheme.typography.labelMedium) })
                    Tab(tab == 1, onClick = { tab = 1 }, text = { Text("Đề xuất", maxLines = 1, style = MaterialTheme.typography.labelMedium) })
                }
            }
        }

        if (!loaded || (isLoadingRemote && recipes.isEmpty())) {
            item(key = "loading") { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        } else if (remoteError != null && recipes.isEmpty()) {
            item(key = "remote-error") {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RecipeEmpty("Không thể tải dữ liệu", remoteError)
                    if (onRetryRemote != null) {
                        Button(onClick = onRetryRemote) { Text("Thử lại") }
                    }
                }
            }
        } else if (following) {
            if (guest || followedRecipes.isEmpty()) item {
                RecipeEmpty(if (guest) "Đăng nhập để theo dõi tác giả" else if (followedAuthors.isEmpty())
                    "Bạn chưa theo dõi người dùng nào." else "Chưa có món từ tác giả đang theo dõi", "")
                TextButton(onClick = if (guest) onLogin else { { tab = 1 } }) {
                    Text(if (guest) "Đăng nhập" else "Khám phá món ăn")
                }
            } else item { Text("Món ăn đang theo dõi", style = MaterialTheme.typography.titleLarge) }
            items(if (guest) emptyList() else followedRecipes.chunked(2), key = { it.first().id }) { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { recipe ->
                        val author = cooks[recipe.authorId]
                        RecipeCard(
                            if (author == null) recipe else recipe.copy(author = author.name),
                            recipe.id in favorites,
                            { onOpenRecipe(recipe) },
                            { onToggleFavorite(recipe) },
                            modifier = Modifier.weight(1f),
                            onOpenAuthor = onOpenAuthor?.let { { it(recipe) } },
                            authorAvatar = author?.let { { PublicCookAvatar(it, Modifier.size(18.dp)) } },
                            imageRatio = 1f,
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        } else {
            items(sections, key = { it.first.name }) { (section, sectionRecipes) ->
                val sectionTitle = section.titleFor(following)
                Column {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(sectionTitle, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                        TextButton(
                            onClick = { onSection(section, following) },
                            modifier = Modifier.semantics { contentDescription = "Xem tất cả ${sectionTitle}" },
                        ) { Text("Xem tất cả") }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(sectionRecipes.take(feedPageSize.coerceAtLeast(1)), key = { it.id }) { recipe ->
                            RecipeCard(
                                recipe = recipe,
                                saved = recipe.id in favorites,
                                onOpenAuthor = onOpenAuthor?.takeIf { recipe.authorId != null }?.let { { it(recipe) } },
                                authorAvatar = cooks[recipe.authorId]?.let { { PublicCookAvatar(it, Modifier.size(18.dp)) } },
                                onOpen = { onOpenRecipe(recipe) },
                                onToggleFavorite = { onToggleFavorite(recipe) },
                                modifier = Modifier.width(168.dp),
                            )
                        }
                    }
                }
            }
            if (hasMoreRecipes && onLoadMoreRecipes != null) {
                item(key = "load-more") {
                    OutlinedButton(
                        onClick = onLoadMoreRecipes,
                        enabled = !isLoadingRemote,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.small,
                    ) { Text(if (isLoadingRemote) "Đang tải thêm..." else "Tải thêm công thức") }
                }
            }
        }
    }
}
