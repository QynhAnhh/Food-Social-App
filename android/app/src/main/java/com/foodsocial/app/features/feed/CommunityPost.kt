package com.foodsocial.app.features.feed

import com.foodsocial.app.core.designsystem.IngredientThumbnail

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.foodsocial.app.core.designsystem.*
import com.foodsocial.app.core.media.*
import com.foodsocial.app.domain.model.Recipe
import com.foodsocial.app.features.profile.*
import com.foodsocial.app.features.recipe_detail.RecipeStepPhoto
import com.foodsocial.app.features.recipe_detail.formatCookingTime
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.launch

@Composable
internal fun PostPhoto(post: CookingPost, recipe: Recipe, modifier: Modifier) {
    val bitmap by rememberLocalPhoto(post.photo)
    val photo = bitmap
    if (photo == null) RecipeImage(recipe, modifier)
    else Image(photo, "Ảnh thành quả ${recipe.title}", modifier.clip(MaterialTheme.shapes.medium),
        contentScale = ContentScale.Crop)
}

internal class CommunityActions(
    val viewer: String?,
    val followed: Set<String>,
    val favorites: Set<String>,
    val cooks: Map<String, PublicCook>,
    val author: (String) -> Unit,
    val open: (CookingPost) -> Unit,
    val follow: (String) -> Unit,
    val cook: (Recipe) -> Unit,
    val shopping: (Recipe) -> Unit,
    val favorite: (Recipe) -> Unit,
    val like: (CookingPost) -> Unit,
    val comment: (CookingPost, String) -> Unit,
)

@Composable
internal fun CommunityPost(post: CookingPost, recipe: Recipe, actions: CommunityActions, detail: Boolean = false) {
    var ingredients by rememberSaveable(post.id) { mutableStateOf(detail) }
    var steps by rememberSaveable(post.id) { mutableStateOf(detail) }
    var expanded by rememberSaveable(post.id) { mutableStateOf(detail) }
    var showComments by rememberSaveable(post.id) { mutableStateOf(false) }
    var comment by rememberSaveable(post.id) { mutableStateOf("") }
    val cook = actions.cooks[post.authorId]
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f).clickable(enabled = cook != null) { actions.author(post.authorId) },
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (cook != null) PublicCookAvatar(cook, Modifier.size(34.dp))
                Column {
                    Text(cook?.name ?: "Thành viên CookMate", fontWeight = FontWeight.Bold)
                    Text(listOfNotNull(cook?.nickname?.takeIf { detail }?.let { "@$it" },
                        DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(post.date))).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (actions.viewer != post.authorId && cook != null) TextButton(onClick = { actions.follow(post.authorId) }) {
                Text(if (post.authorId in actions.followed) "Đang theo dõi" else "Theo dõi")
            }
        }
        if (post.caption.isNotBlank()) {
            Text(if (expanded) post.caption else post.caption.take(160))
            if (post.caption.length > 160) TextButton(onClick = { expanded = !expanded }) {
                Text(if (expanded) "Thu gọn trạng thái" else "Xem thêm")
            }
        }
        PostPhoto(post, recipe, Modifier.fillMaxWidth().aspectRatio(4f / 3f)
            .clickable(enabled = !detail) { actions.open(post) })
        Text(recipe.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("${recipe.minutes} phút · ${recipe.servings} người" + recipe.difficulty?.let { " · ${it.label}" }.orEmpty(),
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (detail) {
            Text("Công thức của ${recipe.author}", style = MaterialTheme.typography.labelLarge)
            if (recipe.description.isNotBlank()) Text(recipe.description)
        }
        Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.small) {
            Column(Modifier.fillMaxWidth().padding(10.dp)) {
                Text("Nguyên liệu", fontWeight = FontWeight.Bold)
                (if (ingredients) recipe.ingredients else recipe.ingredients.take(3)).forEach {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IngredientThumbnail(it.name, Modifier.size(24.dp), it.catalogId)
                        Text(it.name, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                        Text(it.amount, style = MaterialTheme.typography.bodySmall)
                    }
                    if (detail) it.note?.let { note -> Text(note, style = MaterialTheme.typography.bodySmall) }
                }
                if (recipe.ingredients.size > 3) TextButton(onClick = { ingredients = !ingredients }) {
                    Text(if (ingredients) "Thu gọn nguyên liệu" else "Xem tất cả nguyên liệu")
                }
            }
        }
        TextButton(onClick = { steps = !steps }, contentPadding = PaddingValues(0.dp)) {
            Text(if (steps) "Cách nấu ▴" else "Cách nấu ▾", fontWeight = FontWeight.Bold)
        }
        if (steps) recipe.steps.forEachIndexed { index, instruction ->
            Text("${index + 1}. $instruction")
            recipe.stepMedia[index]?.let {
                it.note?.let { note -> Text(note, style = MaterialTheme.typography.bodySmall) }
                it.timerSeconds?.let { seconds -> Text("Hẹn giờ: ${formatCookingTime(seconds)}") }
                RecipeStepPhoto(it)
            }
        }
        CookMateButton("Bắt đầu nấu", { actions.cook(recipe) }, Modifier.fillMaxWidth())
        if (detail) OutlinedButton(onClick = { actions.shopping(recipe) }, modifier = Modifier.fillMaxWidth()) {
            Text("Thêm nguyên liệu còn thiếu vào danh sách mua sắm")
        }
        FlowRow {
            TextButton(onClick = { actions.like(post) }) {
                Text((if (actions.viewer in post.likes) "Bỏ thích" else "Thích") + " · ${post.likes.size}")
            }
            TextButton(onClick = { showComments = !showComments }) { Text("Bình luận · ${post.comments.size}") }
            TextButton(onClick = { actions.favorite(recipe) }) {
                Text(if (recipe.id in actions.favorites) "Bỏ lưu món" else "Lưu món ăn")
            }
        }
        if (showComments) {
            post.comments.forEach { (author, text) ->
                Text("${actions.cooks[author]?.name ?: "Thành viên CookMate"}: $text",
                    modifier = Modifier.clickable(enabled = author in actions.cooks) { actions.author(author) })
            }
            if (actions.viewer != null) {
                OutlinedTextField(comment, { comment = it.take(500) }, Modifier.fillMaxWidth(),
                    label = { Text("Viết bình luận") })
                TextButton(enabled = comment.isNotBlank(), onClick = {
                    actions.comment(post, comment)
                    comment = ""
                }) { Text("Gửi bình luận") }
            } else Text("Đăng nhập để bình luận.")
        }
        HorizontalDivider()
    }
}

@Composable
internal fun ShareCookingScreen(cook: PublicCook, recipe: Recipe, onBack: () -> Unit,
                                onPublish: (String, String?) -> Unit) {
    var caption by rememberSaveable { mutableStateOf("") }
    var uri by rememberSaveable { mutableStateOf<String?>(null) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { selected ->
        if (selected != null) {
            busy = true
            scope.launch {
                try {
                    val (saved, message) = storeLocalPhoto(context, selected, LocalPhotoType.CookingPost)
                    error = message
                    if (saved != null) uri = saved
                } finally { busy = false }
            }
        }
    }
    val preview by rememberLocalPhoto(uri)
    Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        RecipeHeader("Chia sẻ thành quả nấu ăn", onBack)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PublicCookAvatar(cook, Modifier.size(38.dp))
            Text(cook.name, fontWeight = FontWeight.Bold)
        }
        Text(recipe.title, style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(caption, { caption = it.take(1500) }, Modifier.fillMaxWidth(),
            label = { Text("Nội dung trạng thái") }, minLines = 3, shape = MaterialTheme.shapes.small)
        OutlinedButton(enabled = !busy, onClick = {
            launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }) { Text(if (uri == null) "Chọn ảnh thành quả" else "Đổi ảnh thành quả") }
        preview?.let {
            Image(it, "Xem trước ảnh thành quả", Modifier.fillMaxWidth().aspectRatio(4f / 3f)
                .clip(MaterialTheme.shapes.medium), contentScale = ContentScale.Crop)
            TextButton(onClick = { uri = null; error = null }, enabled = !busy) { Text("Bỏ ảnh") }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        ListItem(headlineContent = { Text(recipe.title) }, supportingContent = { Text("Công thức gốc · ${recipe.author}") },
            leadingContent = { RecipeImage(recipe, Modifier.size(56.dp)) })
        CookMateButton("Đăng bài", { onPublish(caption, uri) }, Modifier.fillMaxWidth(),
            enabled = !busy && (caption.isNotBlank() || uri != null))
    }
}
