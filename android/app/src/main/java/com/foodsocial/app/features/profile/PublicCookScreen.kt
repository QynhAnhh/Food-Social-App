package com.foodsocial.app.features.profile

import android.content.ClipData
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.foodsocial.app.core.designsystem.RecipeImage
import com.foodsocial.app.core.media.rememberLocalPhoto
import com.foodsocial.app.core.media.rememberRemoteRecipePhoto
import com.foodsocial.app.core.network.CookMateBackendClient
import com.foodsocial.app.domain.model.Recipe
import com.foodsocial.app.domain.model.RecipeStatus
import kotlinx.coroutines.launch

@Composable
internal fun PublicCookAvatar(cook: PublicCook, modifier: Modifier = Modifier, large: Boolean = false) {
    val localPhoto by rememberLocalPhoto(cook.avatarUri.takeUnless { it?.startsWith("http") == true })
    val remotePhoto by rememberRemoteRecipePhoto(cook.avatarUri.takeIf { it?.startsWith("http") == true })
    val photo = localPhoto ?: remotePhoto
    Surface(modifier, shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.primary) {
        if (photo != null) Image(photo, "Ảnh đại diện ${cook.name}", contentScale = ContentScale.Crop)
        else Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.PersonOutline, "Ảnh đại diện mặc định", Modifier.size(if (large) 40.dp else 24.dp))
        }
    }
}

@Composable
internal fun PublicCookScreen(
    cook: PublicCook,
    recipes: List<Recipe>,
    following: Boolean,
    ownProfile: Boolean,
    onBack: () -> Unit,
    onFollow: () -> Unit,
    onRecipe: (Recipe) -> Unit,
    onEdit: (() -> Unit)? = null,
    onManagement: (() -> Unit)? = null,
    onOpenCook: ((String) -> Unit)? = null,
    onUsersLoaded: ((List<PublicCook>) -> Unit)? = null,
) {
    var menu by remember { mutableStateOf(false) }
    var followModalMode by remember { mutableStateOf<String?>(null) } // "followers" | "following"
    var followList by remember { mutableStateOf<List<PublicCook>>(emptyList()) }
    var followLoading by remember { mutableStateOf(false) }
    var liveFollowersCount by remember(cook.id) { mutableStateOf<Int?>(null) }
    var liveFollowingCount by remember(cook.id) { mutableStateOf<Int?>(null) }
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(cook.id, cook.nickname, following) {
        if (cook.nickname.isNotBlank()) {
            // Đợi nhẹ nếu vừa bấm theo dõi/hủy theo dõi để backend kịp lưu DB
            if (liveFollowersCount != null) kotlinx.coroutines.delay(350)
            CookMateBackendClient.fetchPublicProfileStats(cook.nickname).onSuccess { (followers, followings) ->
                liveFollowersCount = followers
                liveFollowingCount = followings
            }
        }
    }

    fun openFollowModal(mode: String) {
        followModalMode = mode
        followLoading = true
        followList = emptyList()
        scope.launch {
            CookMateBackendClient.fetchFollowList(cook.id, followers = mode == "followers")
                .onSuccess { list ->
                    followList = list
                    if (mode == "followers") liveFollowersCount = list.size
                    else liveFollowingCount = list.size
                    onUsersLoaded?.invoke(list)
                }
            followLoading = false
        }
    }
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column {
            Row(Modifier.fillMaxWidth().heightIn(min = 52.dp),
                verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Quay lại") }
                Text("Trang cá nhân", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold)
                if (onManagement != null) IconButton(onClick = onManagement) { Icon(Icons.Rounded.Settings, "Mở Hồ sơ") }
                else Box {
                    IconButton(onClick = { menu = true }) { Icon(Icons.Rounded.MoreVert, "Tùy chọn trang cá nhân") }
                    DropdownMenu(menu, { menu = false }) {
                        DropdownMenuItem(text = { Text("Sao chép nickname") }, onClick = {
                            menu = false
                            scope.launch { clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("Nickname", "@${cook.nickname}"))) }
                        })
                    }
                }
            }
            LazyVerticalGrid(
                modifier = Modifier.weight(1f),
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Spacer(Modifier.height(8.dp))
                        PublicCookAvatar(cook, Modifier.size(76.dp), large = true)
                        Spacer(Modifier.height(8.dp))
                        Text(cook.name, style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(4.dp))
                        if (cook.nickname.isNotBlank()) Text("@${cook.nickname}", style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                        if (cook.bio.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(cook.bio, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(Modifier.fillMaxWidth()) {
                            ProfileCount(recipes.count { it.effectiveStatus == RecipeStatus.PUBLISHED }, "Công thức", Modifier.weight(1f))
                            ProfileCount(
                                liveFollowersCount ?: (cook.followersCount + if (following) 1 else 0),
                                "Người theo dõi",
                                Modifier.weight(1f).clickable { openFollowModal("followers") },
                            )
                            ProfileCount(
                                liveFollowingCount ?: cook.followingCount,
                                "Đang theo dõi",
                                Modifier.weight(1f).clickable { openFollowModal("following") },
                            )
                        }
                        if (!ownProfile) {
                            Spacer(Modifier.height(14.dp))
                            Button(onClick = onFollow, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                                shape = MaterialTheme.shapes.small) {
                                Icon(if (following) Icons.Rounded.PersonRemove else Icons.Rounded.PersonAdd, null)
                                Spacer(Modifier.width(8.dp))
                                Text(if (following) "Đang theo dõi" else "Theo dõi",
                                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (onEdit != null) {
                            Spacer(Modifier.height(10.dp))
                            Button(onClick = onEdit, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.small) {
                                Text("Chỉnh sửa trang cá nhân", fontWeight = FontWeight.Bold)
                            }
                        }
                        if (onManagement != null) OutlinedButton(onClick = onManagement, modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.small) {
                            Icon(Icons.Rounded.PersonOutline, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Hồ sơ", Modifier.weight(1f))
                            Text("›")
                        }
                    }
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        HorizontalDivider()
                        Text(if (ownProfile) "Công thức" else "Công thức đã đăng tải",
                            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                }
                if (recipes.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
                    Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = MaterialTheme.shapes.medium) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Chưa có công thức", style = MaterialTheme.typography.titleMedium)
                            Text(if (ownProfile) "Công thức bạn đăng và lưu nháp sẽ xuất hiện ở đây."
                                else "Công thức công khai của người dùng sẽ xuất hiện ở đây.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                items(recipes, key = { it.id }) { recipe ->
                    Column(Modifier.clickable { onRecipe(recipe) }, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        RecipeImage(recipe, Modifier.fillMaxWidth().aspectRatio(4f / 3f))
                        Text(recipe.title, Modifier.padding(horizontal = 6.dp), fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        when (recipe.effectiveStatus) {
                            RecipeStatus.HIDDEN -> Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 6.dp),
                            ) {
                                Icon(Icons.Rounded.Lock, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                                Text("HIDDEN · Bị Admin ẩn", style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.error)
                            }
                            RecipeStatus.DRAFT -> Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 6.dp),
                            ) {
                                Icon(Icons.Rounded.Lock, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                Text("Bản nháp (DRAFT)", style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary)
                            }
                            RecipeStatus.PUBLISHED -> Unit
                        }
                        com.foodsocial.app.core.designsystem.RecipeRating(recipe.rating)
                        Text("${recipe.minutes} phút", Modifier.padding(horizontal = 6.dp),
                            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
    followModalMode?.let { mode ->
        AlertDialog(
            onDismissRequest = { followModalMode = null },
            title = { Text(if (mode == "followers") "Người theo dõi" else "Đang theo dõi") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (followLoading) {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                    } else if (followList.isEmpty()) {
                        Text("Chưa có người dùng nào trong danh sách này.")
                    } else {
                        followList.forEach { person ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        followModalMode = null
                                        onOpenCook?.invoke(person.id)
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                PublicCookAvatar(person, Modifier.size(36.dp))
                                Column {
                                    Text(person.name, style = MaterialTheme.typography.titleSmall)
                                    if (person.nickname.isNotBlank()) {
                                        Text("@${person.nickname}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { followModalMode = null }) { Text("Đóng") }
            },
        )
    }
}

@Composable
private fun ProfileCount(count: Int, label: String, modifier: Modifier) {
    Column(modifier.padding(horizontal = 2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(count.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center)
    }
}
