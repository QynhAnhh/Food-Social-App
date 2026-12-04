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

@Composable
internal fun ShareCookingScreen(cook: PublicCook, recipe: Recipe, onBack: () -> Unit,
                                initialCaption: String = "", initialPhoto: String? = null,
                                onPublish: (String, String?) -> Unit) {
    var caption by rememberSaveable { mutableStateOf(initialCaption) }
    var uri by rememberSaveable { mutableStateOf(initialPhoto) }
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
        RecipeHeader("Chia sẻ công thức nấu ăn", onBack)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PublicCookAvatar(cook, Modifier.size(38.dp))
            Text(cook.name, fontWeight = FontWeight.Bold)
        }
        Text(recipe.title, style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(caption, { caption = it.take(1500) }, Modifier.fillMaxWidth(),
            label = { Text("Mô tả hoặc cảm nhận") }, minLines = 3, shape = MaterialTheme.shapes.small)
        OutlinedButton(enabled = !busy, onClick = {
            launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }) { Text(if (uri == null) "Chọn ảnh món ăn" else "Đổi ảnh thành quả") }
        preview?.let {
            Image(it, "Xem trước ảnh thành quả", Modifier.fillMaxWidth().aspectRatio(4f / 3f)
                .clip(MaterialTheme.shapes.medium), contentScale = ContentScale.Crop)
            TextButton(onClick = { uri = null; error = null }, enabled = !busy) { Text("Bỏ ảnh") }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        ListItem(headlineContent = { Text(recipe.title) }, supportingContent = { Text("Công thức gốc · ${recipe.author}") },
            leadingContent = { RecipeImage(recipe, Modifier.size(56.dp)) })
        CookMateButton("Đăng công thức", { onPublish(caption, uri) }, Modifier.fillMaxWidth(),
            enabled = !busy)
    }
}
