package com.foodsocial.app.features.feed

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import kotlinx.coroutines.launch

/**
 * Form chia sẻ thành quả sau khi nấu: đăng bình luận kèm tối đa 3 ảnh lên công thức gốc
 * (POST /api/v1/social/recipes/:recipeId/comments), không nhân bản công thức.
 */
@Composable
internal fun ShareCookingScreen(
    cook: PublicCook,
    recipe: Recipe,
    onBack: () -> Unit,
    initialCaption: String = "",
    initialPhotos: List<String> = emptyList(),
    onPublishComment: (content: String, photoUris: List<String>) -> Unit,
) {
    var caption by rememberSaveable { mutableStateOf(initialCaption) }
    var photos by rememberSaveable { mutableStateOf(ArrayList(initialPhotos.take(3))) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { selected ->
        if (selected != null && photos.size < 3) {
            busy = true
            scope.launch {
                try {
                    val (saved, message) = storeLocalPhoto(context, selected, LocalPhotoType.CookingPost)
                    error = message
                    if (saved != null) photos = ArrayList(photos + saved)
                } finally {
                    busy = false
                }
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RecipeHeader("Chia sẻ thành quả nấu ăn", onBack)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PublicCookAvatar(cook, Modifier.size(38.dp))
            Text(cook.name, fontWeight = FontWeight.Bold)
        }
        ListItem(
            headlineContent = { Text(recipe.title) },
            supportingContent = { Text("Công thức gốc · ${recipe.author}") },
            leadingContent = { RecipeImage(recipe, Modifier.size(56.dp)) },
        )
        OutlinedTextField(
            caption,
            { caption = it.take(1000) },
            Modifier.fillMaxWidth(),
            label = { Text("Cảm nhận sau khi nấu món này") },
            minLines = 3,
            shape = MaterialTheme.shapes.small,
        )
        OutlinedButton(
            enabled = !busy && photos.size < 3,
            onClick = { launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
        ) { Text("Thêm ảnh thành quả (${photos.size}/3)") }

        if (photos.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                photos.forEachIndexed { idx, uri ->
                    val bitmap by rememberLocalPhoto(uri)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        bitmap?.let {
                            Image(
                                it,
                                "Ảnh thành quả ${idx + 1}",
                                Modifier.size(88.dp).clip(MaterialTheme.shapes.small),
                                contentScale = ContentScale.Crop,
                            )
                        }
                        TextButton(
                            onClick = { photos = ArrayList(photos.filterNot { it == uri }) },
                            enabled = !busy,
                        ) { Text("Bỏ") }
                    }
                }
            }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        CookMateButton(
            "Đăng bình luận thành quả",
            { onPublishComment(caption.trim(), photos.toList()) },
            Modifier.fillMaxWidth(),
            enabled = !busy && (caption.isNotBlank() || photos.isNotEmpty()),
        )
    }
}
