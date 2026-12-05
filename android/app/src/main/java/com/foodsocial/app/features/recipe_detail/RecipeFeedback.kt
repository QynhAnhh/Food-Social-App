package com.foodsocial.app.features.recipe_detail

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.foodsocial.app.core.designsystem.CookMateButton
import com.foodsocial.app.core.designsystem.RecipeRating
import com.foodsocial.app.core.designsystem.ReportDialog
import com.foodsocial.app.core.firebase.FirebaseAuthManager
import com.foodsocial.app.core.firebase.FirebaseTelemetry
import com.foodsocial.app.core.media.*
import com.foodsocial.app.core.network.CookMateBackendClient
import com.foodsocial.app.core.network.RecipeCommentItem
import com.foodsocial.app.domain.model.Recipe
import com.foodsocial.app.features.profile.ProfileAvatar
import com.foodsocial.app.features.profile.SampleAvatar
import com.foodsocial.app.ui.theme.RatingGold
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date
import java.util.Locale

/**
 * Màn Chi tiết món — Tách rõ 2 khối độc lập:
 * 1. Khối Chấm sao (1..5 sao, cập nhật, và nút Xóa sao)
 * 2. Khối Bình luận đa phương tiện (tối đa 3 ảnh, lọc "Có ảnh", Sửa/Xóa & Báo cáo bình luận)
 */
@Composable
internal fun RecipeFeedback(
    recipe: Recipe,
    account: String?,
    displayName: String?,
    avatar: SampleAvatar,
    avatarUri: String?,
    interactions: RecipeInteractions,
    onLogin: () -> Unit,
    currentUserId: String? = null,
    onNotify: (String) -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // ================= 1. KHỐI CHẤM SAO =================
    val ownReview = account?.let { interactions.review(recipe.id, it) }
    var myRating by rememberSaveable(recipe.id, account) { mutableIntStateOf(ownReview?.stars ?: 0) }
    var displayedAvg by remember(recipe.id, recipe.averageRating) { mutableStateOf(recipe.averageRating) }
    var displayedCount by remember(recipe.id, recipe.ratingCount) { mutableIntStateOf(recipe.ratingCount) }
    var ratingBusy by remember { mutableStateOf(false) }

    // ================= 2. KHỐI BÌNH LUẬN (TỐI ĐA 3 ẢNH, LỌC CÓ ẢNH, SỬA/XÓA) =================
    var comments by remember(recipe.id) { mutableStateOf<List<RecipeCommentItem>>(emptyList()) }
    var commentsLoading by remember(recipe.id) { mutableStateOf(false) }
    var commentsError by remember(recipe.id) { mutableStateOf<String?>(null) }
    var filterHasImage by rememberSaveable(recipe.id) { mutableStateOf(false) }
    var commentText by rememberSaveable(recipe.id, account) { mutableStateOf("") }
    var photos by rememberSaveable(recipe.id, account) { mutableStateOf(arrayListOf<String>()) }
    var editingCommentId by rememberSaveable(recipe.id) { mutableStateOf<String?>(null) }
    var reportCommentId by remember { mutableStateOf<String?>(null) }
    var focusPhoto by rememberSaveable { mutableStateOf<String?>(null) }
    var photoError by rememberSaveable(recipe.id, account) { mutableStateOf<String?>(null) }
    var commentBusy by remember { mutableStateOf(false) }

    fun reloadComments() {
        scope.launch {
            commentsLoading = true
            commentsError = null
            CookMateBackendClient.fetchRecipeComments(recipe.id, hasImage = filterHasImage)
                .onSuccess { comments = it }
                .onFailure { commentsError = "Không thể tải bình luận từ máy chủ." }
            commentsLoading = false
        }
    }

    LaunchedEffect(recipe.id, filterHasImage) {
        reloadComments()
    }

    LaunchedEffect(recipe.id, account) {
        val token = FirebaseAuthManager.getFreshIdToken() ?: return@LaunchedEffect
        CookMateBackendClient.fetchMyRecipeRating(recipe.id, token).onSuccess { score ->
            if (score != null) myRating = score
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null && account != null && photos.size < MaxReviewPhotos) {
            commentBusy = true
            scope.launch {
                try {
                    val (photo, message) = storeLocalPhoto(context, uri, LocalPhotoType.Review)
                    photoError = message
                    if (photo != null) {
                        photos = ArrayList(photos + photo)
                    }
                } finally {
                    commentBusy = false
                }
            }
        }
    }

    // ---------- RENDER KHỐI 1: CHẤM SAO ----------
    HorizontalDivider()
    Text("Chấm sao công thức", style = MaterialTheme.typography.titleLarge)
    val ratingDisplay = displayedAvg?.takeIf { it > 0.0 }?.let { String.format(Locale.ROOT, "%.1f", it) } ?: recipe.rating
    RecipeRating(ratingDisplay, " / 5 · $displayedCount lượt đánh giá")

    if (account != null) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            (1..5).forEach { score ->
                IconButton(
                    onClick = {
                        if (ratingBusy) return@IconButton
                        val previousRating = myRating
                        myRating = score
                        ratingBusy = true
                        scope.launch {
                            val token = FirebaseAuthManager.getFreshIdToken()
                            if (token != null) {
                                CookMateBackendClient.upsertRecipeRating(recipe.id, score, token)
                                    .onSuccess { res ->
                                        displayedAvg = res.averageRating
                                        displayedCount = res.ratingCount
                                        onNotify("Đã chấm $score sao cho món ăn.")
                                    }
                                    .onFailure { err ->
                                        myRating = previousRating
                                        onNotify(err.message ?: "Không thể lưu đánh giá lên máy chủ.")
                                    }
                            } else {
                                interactions.submitReview(recipe.id, account, score, "", emptyList(), displayName, avatarUri)
                                onNotify("Đã chấm $score sao.")
                            }
                            FirebaseTelemetry.logEvent("recipe_rating_submit", mapOf("recipe_id" to recipe.id, "rating" to score))
                            ratingBusy = false
                        }
                    },
                    modifier = Modifier.semantics { selected = myRating == score },
                ) {
                    Icon(
                        if (score <= myRating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        "$score sao",
                        Modifier.size(32.dp),
                        tint = if (score <= myRating) RatingGold else MaterialTheme.colorScheme.outline,
                    )
                }
            }
        }
        if (myRating in 1..5) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Đánh giá của bạn: $myRating / 5 sao", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                TextButton(
                    enabled = !ratingBusy,
                    onClick = {
                        ratingBusy = true
                        scope.launch {
                            val token = FirebaseAuthManager.getFreshIdToken()
                            if (token != null) {
                                CookMateBackendClient.deleteMyRecipeRating(recipe.id, token)
                                    .onSuccess { res ->
                                        myRating = 0
                                        displayedAvg = res.averageRating
                                        displayedCount = res.ratingCount
                                        onNotify("Đã xóa đánh giá sao của bạn.")
                                    }
                                    .onFailure { err -> onNotify(err.message ?: "Không thể xóa sao trên máy chủ.") }
                            } else {
                                myRating = 0
                                onNotify("Đã xóa sao.")
                            }
                            ratingBusy = false
                        }
                    },
                ) {
                    Icon(Icons.Rounded.DeleteOutline, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Xóa sao", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    } else {
        TextButton(onClick = onLogin) { Text("Đăng nhập để chấm sao món ăn") }
    }

    // ---------- RENDER KHỐI 2: BÌNH LUẬN & COOKSNAP (TỐI ĐA 3 ẢNH) ----------
    HorizontalDivider()
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Bình luận (${comments.size})", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        FilterChip(
            selected = filterHasImage,
            onClick = { filterHasImage = !filterHasImage },
            label = { Text("Có ảnh") },
        )
    }

    if (account != null) {
        if (editingCommentId != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Đang chỉnh sửa bình luận", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                TextButton(onClick = {
                    editingCommentId = null
                    commentText = ""
                    photos = arrayListOf()
                }) { Text("Hủy sửa") }
            }
        }
        OutlinedTextField(
            value = commentText,
            onValueChange = { commentText = it.take(1000) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Viết bình luận hoặc chia sẻ thành quả...") },
            shape = MaterialTheme.shapes.small,
            minLines = 2,
        )
        Text("Ảnh thành quả (${photos.size}/$MaxReviewPhotos ảnh)", style = MaterialTheme.typography.bodySmall)
        if (photos.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                photos.forEachIndexed { index, photo ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ReviewPhoto(photo, "Ảnh xem trước ${index + 1}", Modifier.size(76.dp)) { focusPhoto = photo }
                        TextButton(
                            onClick = { photos = ArrayList(photos.filterNot { it == photo }) },
                            enabled = !commentBusy,
                        ) { Text("Bỏ ảnh", modifier = Modifier.semantics { contentDescription = "Bỏ ảnh ${index + 1}" }) }
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                shape = MaterialTheme.shapes.small,
                enabled = !commentBusy && photos.size < MaxReviewPhotos,
            ) { Text(if (commentBusy) "Đang xử lý…" else "Thêm ảnh (${photos.size}/3)") }
        }
        photoError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        CookMateButton(
            label = if (editingCommentId != null) "Lưu chỉnh sửa" else "Gửi bình luận",
            onClick = {
                if (commentText.isBlank() && photos.isEmpty()) return@CookMateButton
                commentBusy = true
                scope.launch {
                    try {
                        val token = FirebaseAuthManager.getFreshIdToken()
                        if (token == null) {
                            onNotify("Vui lòng đăng nhập Google để gửi bình luận lên máy chủ.")
                            return@launch
                        }
                        val uploadedUrls = mutableListOf<String>()
                        for (uri in photos.take(3)) {
                            val uploadedUrl = CookMateBackendClient.uploadImageUri(context, uri, token).getOrElse { err ->
                                onNotify(err.message ?: "Không thể tải ảnh bình luận lên máy chủ.")
                                return@launch
                            }
                            uploadedUrls += uploadedUrl
                        }
                        val editId = editingCommentId
                        if (editId != null) {
                            CookMateBackendClient.updateRecipeComment(editId, commentText, uploadedUrls, token)
                                .onSuccess {
                                    editingCommentId = null
                                    commentText = ""
                                    photos = arrayListOf()
                                    onNotify("Đã cập nhật bình luận.")
                                    reloadComments()
                                }
                                .onFailure { err -> onNotify(err.message ?: "Không thể cập nhật bình luận.") }
                        } else {
                            CookMateBackendClient.createRecipeComment(recipe.id, commentText, uploadedUrls, token)
                                .onSuccess {
                                    commentText = ""
                                    photos = arrayListOf()
                                    onNotify("Đã đăng bình luận thành công.")
                                    reloadComments()
                                }
                                .onFailure { err -> onNotify(err.message ?: "Không thể gửi bình luận.") }
                        }
                    } finally {
                        commentBusy = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !commentBusy && (commentText.isNotBlank() || photos.isNotEmpty()),
        )
    } else {
        TextButton(onClick = onLogin) { Text("Đăng nhập để bình luận & đăng ảnh thành quả") }
    }

    if (commentsLoading) {
        LinearProgressIndicator(Modifier.fillMaxWidth())
    } else if (commentsError != null) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(commentsError.orEmpty(), color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f))
            TextButton(onClick = ::reloadComments) { Text("Thử lại") }
        }
    } else if (comments.isEmpty()) {
        Text(
            if (filterHasImage) "Chưa có bình luận kèm ảnh nào." else "Chưa có bình luận nào. Hãy là người đầu tiên!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    comments.forEach { item ->
        key(item.id) {
            val own = currentUserId != null && item.userId == currentUserId
            Card(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        ProfileAvatar(if (own) avatar else SampleAvatar.Chef, item.authorAvatarUrl, size = 36.dp, neutral = true)
                        Column(Modifier.weight(1f)) {
                            Text(item.authorName, style = MaterialTheme.typography.titleSmall)
                            Text(
                                DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, Locale.forLanguageTag("vi-VN"))
                                    .format(Date(item.createdAt)),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        if (own) {
                            IconButton(onClick = {
                                editingCommentId = item.id
                                commentText = item.content.orEmpty()
                                photos = ArrayList(item.imageUrls)
                            }) { Icon(Icons.Rounded.Edit, "Sửa bình luận", Modifier.size(18.dp)) }
                            IconButton(onClick = {
                                scope.launch {
                                    val token = FirebaseAuthManager.getFreshIdToken() ?: return@launch
                                    CookMateBackendClient.deleteRecipeComment(item.id, token)
                                        .onSuccess {
                                            comments = comments.filterNot { it.id == item.id }
                                            onNotify("Đã xóa bình luận.")
                                        }
                                        .onFailure { err -> onNotify(err.message ?: "Không thể xóa bình luận.") }
                                }
                            }) { Icon(Icons.Rounded.DeleteOutline, "Xóa bình luận", Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error) }
                        } else if (account != null) {
                            IconButton(onClick = { reportCommentId = item.id }) {
                                Icon(Icons.Rounded.Flag, "Báo cáo bình luận", Modifier.size(18.dp))
                            }
                        }
                    }
                    item.content?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
                    if (item.imageUrls.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item.imageUrls.forEachIndexed { index, url ->
                                ReviewPhoto(url, "Ảnh bình luận ${index + 1}", Modifier.size(72.dp)) { focusPhoto = url }
                            }
                        }
                    }
                }
            }
        }
    }

    reportCommentId?.let { targetCommentId ->
        ReportDialog(
            title = "Báo cáo bình luận",
            onDismiss = { reportCommentId = null },
            onSubmit = { reason, details ->
                reportCommentId = null
                scope.launch {
                    val token = FirebaseAuthManager.getFreshIdToken()
                    if (token != null) {
                        CookMateBackendClient.reportComment(targetCommentId, reason, details, token)
                            .onSuccess { onNotify("Đã gửi báo cáo bình luận tới quản trị viên.") }
                            .onFailure { err -> onNotify(err.message ?: "Không thể gửi báo cáo.") }
                    } else {
                        onNotify("Vui lòng đăng nhập Google để báo cáo vi phạm.")
                    }
                }
            },
        )
    }

    focusPhoto?.let { photo ->
        Dialog(onDismissRequest = { focusPhoto = null }) {
            Surface(shape = MaterialTheme.shapes.medium) {
                Column(Modifier.padding(12.dp)) {
                    ReviewPhoto(photo, "Ảnh bình luận phóng to", Modifier.fillMaxWidth().aspectRatio(1f), scale = ContentScale.Fit)
                    TextButton(onClick = { focusPhoto = null }, modifier = Modifier.align(Alignment.End)) { Text("Đóng") }
                }
            }
        }
    }
}

@Composable
private fun ReviewPhoto(
    uri: String,
    label: String,
    modifier: Modifier,
    scale: ContentScale = ContentScale.Crop,
    onOpen: (() -> Unit)? = null,
) {
    val localPhoto by rememberLocalPhoto(uri.takeUnless { it.startsWith("http") })
    val remotePhoto by rememberRemoteRecipePhoto(uri.takeIf { it.startsWith("http") })
    val frame = modifier.clip(MaterialTheme.shapes.small)
    val clickable = onOpen?.let { frame.clickable(onClick = it) } ?: frame
    (localPhoto ?: remotePhoto)?.let { Image(it, label, clickable, contentScale = scale) }
        ?: Surface(clickable, color = MaterialTheme.colorScheme.surfaceVariant) {
            Box(contentAlignment = Alignment.Center) { Text("Ảnh", style = MaterialTheme.typography.labelSmall) }
        }
}
