package com.foodsocial.app.core.designsystem

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.foodsocial.app.core.media.rememberLocalPhoto
import com.foodsocial.app.core.media.rememberRemoteRecipePhoto
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp
import com.foodsocial.app.domain.model.Recipe

@Composable
internal fun RecipeHeader(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Quay lại", Modifier.size(24.dp))
        }
        Text(title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall)
    }
}

@Composable
internal fun RecipeImage(recipe: Recipe, modifier: Modifier = Modifier) {
    val localPhoto by rememberLocalPhoto(recipe.localPhotoUri)
    val remotePhoto by rememberRemoteRecipePhoto(recipe.thumbnailUrl.takeIf { localPhoto == null })
    (localPhoto ?: remotePhoto)?.let { photo ->
        Image(
            bitmap = photo,
            contentDescription = "Ảnh ${recipe.title}",
            modifier = modifier.clip(MaterialTheme.shapes.medium),
            contentScale = ContentScale.Crop,
        )
        return
    }
    val artwork = recipe.image
    if (artwork == null) {
        SamplePhotoPlaceholder("🍽", "Chưa có ảnh món ăn", modifier)
        return
    }
    Image(
        painter = painterResource(artwork),
        contentDescription = "Ảnh ${recipe.title}",
        modifier = modifier.clip(MaterialTheme.shapes.medium),
        contentScale = ContentScale.Crop,
    )
}

@Composable
internal fun SamplePhotoPlaceholder(symbol: String, label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.semantics(mergeDescendants = true) { contentDescription = label },
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (symbol == "🍽") {
                Icon(Icons.Rounded.Restaurant, null, Modifier.size(24.dp))
            } else {
                Text(symbol, style = MaterialTheme.typography.headlineSmall)
            }
        }
    }
}

@Composable
internal fun FavoriteButton(recipe: Recipe, saved: Boolean, onToggle: () -> Unit) =
    FavoriteButtonWithCount(
        recipe = recipe,
        saved = saved,
        liveFavoritesCount = null,
        onToggle = onToggle,
    )

@Composable
internal fun FavoriteButtonWithCount(
    recipe: Recipe,
    saved: Boolean,
    liveFavoritesCount: Long?,
    onToggle: () -> Unit,
) {
    val label = if (saved) "Bỏ lưu ${recipe.title}" else "Lưu ${recipe.title}"
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = onToggle,
            modifier = Modifier.semantics {
                contentDescription = label
                selected = saved
            },
        ) {
            Icon(
                if (saved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = if (saved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (liveFavoritesCount != null) {
            Text(
                text = liveFavoritesCount.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(end = 4.dp),
            )
        }
    }
}

@Composable
internal fun RecipeGrid(
    recipes: List<Recipe>,
    favorites: Set<String>,
    onOpen: (Recipe) -> Unit,
    onToggleFavorite: (Recipe) -> Unit,
    header: LazyGridScope.() -> Unit,
    empty: @Composable () -> Unit,
    actions: (@Composable (Recipe) -> Unit)? = null,
    onOpenAuthor: ((Recipe) -> Unit)? = null,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 144.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        header()
        if (recipes.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) { empty() }
        }
        items(recipes, key = { it.id }) { recipe ->
            RecipeCard(recipe, recipe.id in favorites, { onOpen(recipe) }, { onToggleFavorite(recipe) },
                actions = { actions?.invoke(recipe) },
                onOpenAuthor = onOpenAuthor?.takeIf { recipe.authorId != null }?.let { { it(recipe) } })
        }
    }
}

@Composable
internal fun RecipeCard(
    recipe: Recipe,
    saved: Boolean,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {},
    onOpenAuthor: (() -> Unit)? = null,
    authorAvatar: (@Composable () -> Unit)? = null,
    imageRatio: Float = 1.35f,
) {
    Card(
        onClick = onOpen,
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            RecipeImage(recipe, Modifier.fillMaxWidth().aspectRatio(imageRatio))
            Text(recipe.title, style = MaterialTheme.typography.titleSmall, minLines = 2, maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            Row(onOpenAuthor?.let { Modifier.clickable(onClick = it) } ?: Modifier,
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) {
                    if (authorAvatar != null) authorAvatar()
                    else Icon(Icons.Rounded.PersonOutline, null, Modifier.fillMaxSize(),
                        tint = MaterialTheme.colorScheme.primary)
                }
                Text(recipe.author, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            RecipeRating(recipe.rating)
            Text("${recipe.minutes} phút", style = MaterialTheme.typography.bodySmall)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    recipe.catalogCategory.label,
                    modifier = Modifier.weight(1f),
                    maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelMedium,
                )
                FavoriteButton(recipe, saved, onToggleFavorite)
            }
            actions()
        }
    }
}

@Composable
internal fun RecipeEmpty(title: String, message: String) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 32.dp, horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
