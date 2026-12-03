package com.foodsocial.app.features.feed

import androidx.compose.foundation.layout.*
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
    posts: List<Pair<CookingPost, Recipe>>,
    publicRecipes: List<Recipe>,
    community: CommunityActions,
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
) {
    var tab by rememberSaveable { mutableIntStateOf(1) }
    var loaded by rememberSaveable { mutableStateOf(false) }
    val following = tab == 0
    val sections = remember(recipes) {
        HomeRecipeSection.entries.map { it to it.recipesFrom(recipes, null) }.filter { it.second.isNotEmpty() }
    }
    val followedRecipes = publicRecipes.filter { it.isPublic && it.authorId in followedAuthors }.sortedByDescending { it.createdAt }
    val followedIds = posts.map { it.first }.byAuthors(followedAuthors).map { it.id }.toSet()
    val followedPosts = posts.filter { it.first.id in followedIds }
    val followingScroll = rememberLazyListState()
    val discoveryScroll = rememberLazyListState()
    val communityScroll = rememberLazyListState()
    LaunchedEffect(Unit) {
        if (!loaded) {
            delay(250)
            loaded = true
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = when (tab) { 0 -> followingScroll; 1 -> discoveryScroll; else -> communityScroll },
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 80.dp),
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
                Text(
                    displayName?.let { "Chào, $it!" } ?: "Bạn đang dùng CookMate ở chế độ khách.",
                    modifier = Modifier.padding(horizontal = 4.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
                PrimaryTabRow(selectedTabIndex = tab) {
                    Tab(following, onClick = { tab = 0 }, text = { Text("Đang theo dõi", maxLines = 1, style = MaterialTheme.typography.labelMedium) })
                    Tab(tab == 1, onClick = { tab = 1 }, text = { Text("Đề xuất", maxLines = 1, style = MaterialTheme.typography.labelMedium) })
                    Tab(tab == 2, onClick = { tab = 2 }, text = { Text("Cộng đồng", maxLines = 1, style = MaterialTheme.typography.labelMedium) })
                }
            }
        }

        if (!loaded) {
            item(key = "loading") { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        } else if (tab == 2) {
            if (posts.isEmpty()) item { RecipeEmpty("Chưa có bài đăng", "Thành quả nấu ăn sẽ xuất hiện tại đây.") }
            items(posts, key = { "community-${it.first.id}" }) { (post, recipe) ->
                CommunityPost(post, recipe, community)
            }
        } else if (following) {
            if (followedRecipes.isEmpty() && followedPosts.isEmpty()) item {
                RecipeEmpty(if (guest) "Đăng nhập để theo dõi tác giả" else if (followedAuthors.isEmpty())
                    "Bạn chưa theo dõi người dùng nào." else "Chưa có món từ tác giả đang theo dõi", "")
                TextButton(onClick = { tab = 2 }) { Text("Khám phá cộng đồng") }
            } else item { Text("Món ăn đang theo dõi", style = MaterialTheme.typography.titleLarge) }
            val cards = followedPosts.map { (post, recipe) -> post to recipe } +
                followedRecipes.map { null to it }
            items(cards.chunked(2), key = { pair -> pair.first().let { it.first?.id ?: it.second.id } }) { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    pair.forEach { (post, recipe) ->
                        val author = community.cooks[post?.authorId ?: recipe.authorId]
                        RecipeCard(
                            if (author == null) recipe else recipe.copy(author = author.name),
                            recipe.id in favorites,
                            { if (post == null) onOpenRecipe(recipe) else community.open(post) },
                            { onToggleFavorite(recipe) },
                            modifier = Modifier.weight(1f),
                            onOpenAuthor = author?.let { { community.author(it.id) } },
                            authorAvatar = author?.let { { PublicCookAvatar(it, Modifier.size(18.dp)) } },
                            image = post?.let { { PostPhoto(it, recipe, Modifier.fillMaxWidth().aspectRatio(1f)) } },
                            imageRatio = 1f,
                            favoriteFirst = true,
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
                        items(sectionRecipes.take(8), key = { it.id }) { recipe ->
                            RecipeCard(
                                recipe = recipe,
                                saved = recipe.id in favorites,
                                onOpenAuthor = onOpenAuthor?.takeIf { recipe.authorId != null }?.let { { it(recipe) } },
                                authorAvatar = community.cooks[recipe.authorId]?.let { { PublicCookAvatar(it, Modifier.size(18.dp)) } },
                                onOpen = { onOpenRecipe(recipe) },
                                onToggleFavorite = { onToggleFavorite(recipe) },
                                modifier = Modifier.width(168.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
