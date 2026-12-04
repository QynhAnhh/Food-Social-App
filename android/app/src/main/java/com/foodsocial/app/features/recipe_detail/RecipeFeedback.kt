package com.foodsocial.app.features.recipe_detail

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog
import com.foodsocial.app.core.media.*
import com.foodsocial.app.core.designsystem.RecipeRating
import com.foodsocial.app.ui.theme.RatingGold
import kotlinx.coroutines.launch
import java.util.Locale
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.foodsocial.app.core.designsystem.CookMateButton
import com.foodsocial.app.domain.model.Recipe
import com.foodsocial.app.features.profile.ProfileAvatar
import com.foodsocial.app.features.profile.SampleAvatar
import java.text.DateFormat
import java.util.Date

@Composable
internal fun RecipeFeedback(
    recipe: Recipe,
    account: String?,
    displayName: String?,
    avatar: SampleAvatar,
    avatarUri: String?,
    interactions: RecipeInteractions,
    onLogin: () -> Unit,
) {
    val ownReview = account?.let { interactions.review(recipe.id, it) }
    var stars by rememberSaveable(recipe.id, account) { mutableIntStateOf(ownReview?.stars ?: 0) }
    var comment by rememberSaveable(recipe.id, account) { mutableStateOf(ownReview?.comment.orEmpty()) }
    var photos by rememberSaveable(recipe.id, account) { mutableStateOf(ArrayList(ownReview?.photos.orEmpty())) }
    var error by rememberSaveable(recipe.id, account) { mutableStateOf<String?>(null) }
    var focusPhoto by rememberSaveable { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var saved by rememberSaveable(recipe.id, account) { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null && account != null && photos.size < MaxReviewPhotos) {
            busy = true
            scope.launch {
                try {
                    val (photo, message) = storeLocalPhoto(context, uri, LocalPhotoType.Review)
                    error = message
                    if (photo != null) {
                        photos = ArrayList(photos + photo)
                        saved = false
                    }
                } finally { busy = false }
            }
        }
    }
    val reviews = interactions.reviewsFor(recipe.id)
    HorizontalDivider()
    Text("Đánh giá", style = MaterialTheme.typography.titleLarge)
    RecipeRating(recipe.rating, " / 5 · ${recipe.ratingCount} lượt đánh giá")
    if (account != null) {
        Text("Trải nghiệm của bạn", style = MaterialTheme.typography.titleMedium)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            (1..5).forEach { score ->
                IconButton(onClick = { stars = score; saved = false }, modifier = Modifier.semantics { selected = stars == score }) {
                    Icon(if (score <= stars) Icons.Rounded.Star else Icons.Rounded.StarBorder, "$score sao", Modifier.size(32.dp),
                        tint = if (score <= stars) RatingGold else MaterialTheme.colorScheme.outline)
                }
            }
        }
        OutlinedTextField(
            comment, { comment = it.take(1000); saved = false }, Modifier.fillMaxWidth(),
            label = { Text("Nhận xét (không bắt buộc)") }, shape = MaterialTheme.shapes.small, minLines = 2,
        )
        Text("Hình ảnh món ăn", style = MaterialTheme.typography.titleSmall)
        Text("${photos.size}/$MaxReviewPhotos ảnh · Không bắt buộc", style = MaterialTheme.typography.bodySmall)
        if (photos.isNotEmpty()) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            photos.forEachIndexed { index, photo ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    ReviewPhoto(photo, "Ảnh xem trước ${index + 1}", Modifier.size(76.dp)) { focusPhoto = photo }
                    TextButton(onClick = { photos = ArrayList(photos.filterNot { it == photo }); saved = false },
                        enabled = !busy) { Text("Bỏ ảnh", modifier = Modifier.semantics { contentDescription = "Bỏ ảnh ${index + 1}" }) }
                }
            }
        }
        OutlinedButton(
            onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            shape = MaterialTheme.shapes.small, enabled = !busy && photos.size < MaxReviewPhotos,
        ) { Text(if (busy) "Đang xử lý ảnh…" else "Thêm ảnh") }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        CookMateButton(
            if (ownReview == null) "Gửi đánh giá" else "Cập nhật đánh giá",
            { saved = interactions.submitReview(recipe.id, account, stars, comment, photos, displayName, avatarUri) },
            Modifier.fillMaxWidth(), enabled = !busy && stars in 1..5,
        )
        if (saved) Text("Đã lưu đánh giá trên thiết bị", style = MaterialTheme.typography.bodySmall)
    } else TextButton(onClick = onLogin) { Text("Đăng nhập để đánh giá và nhận xét") }
    reviews.forEach { item ->
        key(item.account) {
            val own = item.account == account
            Card(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProfileAvatar(if (own) avatar else SampleAvatar.Chef, if (own) avatarUri else item.avatarUri, size = 40.dp, neutral = true)
                    Column(Modifier.weight(1f)) {
                        Text(if (own) displayName ?: item.account else item.displayName ?: "Thành viên CookMate", style = MaterialTheme.typography.titleSmall)
                        Text(DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, Locale.forLanguageTag("vi-VN")).format(Date(item.createdAt)),
                            style = MaterialTheme.typography.bodySmall)
                        RecipeRating(item.stars.toString(), " / 5 sao")
                        item.comment?.let { Text(it) }
                        if (item.photos.isNotEmpty()) Row(
                            Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            item.photos.forEachIndexed { index, photo ->
                                ReviewPhoto(photo, "Ảnh đánh giá ${index + 1}", Modifier.size(64.dp)) { focusPhoto = photo }
                            }
                        }
                    }
                }
            }
        }
    }
    focusPhoto?.let { photo ->
        Dialog(onDismissRequest = { focusPhoto = null }) {
            Surface(shape = MaterialTheme.shapes.medium) {
                Column(Modifier.padding(12.dp)) {
                    ReviewPhoto(photo, "Ảnh đánh giá phóng to", Modifier.fillMaxWidth().aspectRatio(1f), scale = ContentScale.Fit)
                    TextButton(onClick = { focusPhoto = null }, modifier = Modifier.align(Alignment.End)) { Text("Đóng") }
                }
            }
        }
    }
}

@Composable
private fun ReviewPhoto(
    uri: String, label: String, modifier: Modifier, scale: ContentScale = ContentScale.Crop, onOpen: (() -> Unit)? = null,
) {
    val photo by rememberLocalPhoto(uri)
    val frame = modifier.clip(MaterialTheme.shapes.small)
    val clickable = onOpen?.let { frame.clickable(onClick = it) } ?: frame
    photo?.let { Image(it, label, clickable, contentScale = scale) }
        ?: Surface(clickable, color = MaterialTheme.colorScheme.surfaceVariant) {
            Box(contentAlignment = Alignment.Center) { Text("Ảnh", style = MaterialTheme.typography.labelSmall) }
        }
}
