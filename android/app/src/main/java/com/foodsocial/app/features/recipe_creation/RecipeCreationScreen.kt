package com.foodsocial.app.features.recipe_creation

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.foodsocial.app.core.media.LocalPhotoType
import com.foodsocial.app.core.media.rememberLocalPhoto
import com.foodsocial.app.core.media.storeLocalPhoto
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.foodsocial.app.core.designsystem.*
import com.foodsocial.app.domain.model.Recipe
import com.foodsocial.app.domain.model.RecipeCategory
import com.foodsocial.app.domain.model.RecipeDifficulty
import com.foodsocial.app.domain.model.RecipeIngredient
import com.foodsocial.app.domain.model.DietaryRegime
import com.foodsocial.app.domain.model.CatalogRecipeCategory
import com.foodsocial.app.domain.model.defaultCatalogCategory
import com.foodsocial.app.domain.model.ingredientKey
import com.foodsocial.app.data.local.sampleIngredients

@Composable
internal fun RecipeCreationScreen(
    draft: RecipeDraft,
    photoChoices: List<Recipe>,
    onChange: (RecipeDraft) -> Unit,
    onBack: () -> Unit,
    onPreview: () -> Unit,
    editMode: Boolean = false,
) {
    var submitted by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val latestDraft by rememberUpdatedState(draft)
    val latestOnChange by rememberUpdatedState(onChange)
    var photoError by rememberSaveable { mutableStateOf<String?>(null) }
    var isSavingPhoto by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            isSavingPhoto = true
            scope.launch {
                try {
                    val (localUri, error) = storeLocalPhoto(context, uri, LocalPhotoType.Recipe)
                    photoError = error
                    if (localUri != null) latestOnChange(latestDraft.copy(localPhotoUri = localUri, image = null))
                } finally {
                    isSavingPhoto = false
                }
            }
        }
    }
    BackHandler(onBack = onBack)

    LazyColumn(
        modifier = Modifier.fillMaxSize().imePadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item("head") {
            RecipeHeader(if (editMode) "Chỉnh sửa công thức" else "Tạo công thức", onBack)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                RecipeField("Tên món", draft.title, { onChange(draft.copy(title = it)) },
                    error = "Vui lòng nhập tên món.".takeIf { submitted && draft.title.isBlank() })
                RecipeField("Mô tả (tùy chọn)", draft.description, { onChange(draft.copy(description = it)) }, singleLine = false)
                FormChoice("Danh mục", draft.category, RecipeCategory.entries, { it.label }) {
                    onChange(draft.copy(category = it))
                }
                FormChoice(
                    "Nhóm danh mục",
                    draft.catalogCategory ?: draft.category.defaultCatalogCategory,
                    CatalogRecipeCategory.entries,
                    { it.label },
                ) { onChange(draft.copy(catalogCategory = it)) }
                FormChoice("Độ khó", draft.difficulty, RecipeDifficulty.entries, { it.label }) {
                    onChange(draft.copy(difficulty = it))
                }
                RecipeField(
                    "Thời gian nấu (phút)", draft.minutes, { onChange(draft.copy(minutes = it)) },
                    error = "Nhập số phút từ 1 đến 1440.".takeIf { submitted && draft.validMinutes == null },
                    numeric = true,
                )
                RecipeField(
                    "Khẩu phần", draft.servings, { onChange(draft.copy(servings = it)) },
                    error = "Nhập số khẩu phần từ 1 đến 100.".takeIf { submitted && draft.validServings == null },
                    numeric = true,
                )
            }
        }
        item("artwork") {
            Text("Ảnh công thức", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(
                onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                enabled = !isSavingPhoto,
                shape = MaterialTheme.shapes.small,
            ) { Text(if (draft.localPhotoUri == null) "Chọn ảnh công thức từ thiết bị" else "Đổi ảnh công thức") }
            if (isSavingPhoto) Text("Đang kiểm tra ảnh…")
            photoError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            val localPhoto by rememberLocalPhoto(draft.localPhotoUri)
            localPhoto?.let {
                Image(
                    bitmap = it,
                    contentDescription = "Xem trước ảnh công thức",
                    modifier = Modifier.width(160.dp).height(100.dp).clip(MaterialTheme.shapes.medium),
                    contentScale = ContentScale.Crop,
                )
            }
            val images = photoChoices.filter { it.image != null }.distinctBy { it.image }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = draft.image == null && draft.localPhotoUri == null,
                    onClick = {
                        photoError = null
                        onChange(draft.copy(image = null, localPhotoUri = null))
                    },
                    enabled = !isSavingPhoto,
                    label = { Text("Hình giữ chỗ") },
                )
                images.forEach { example ->
                    FilterChip(
                        draft.image == example.image,
                        {
                            photoError = null
                            onChange(draft.copy(image = example.image, localPhotoUri = null))
                        },
                        enabled = !isSavingPhoto,
                        label = { Text("Ảnh mẫu: ${example.title}") },
                        shape = MaterialTheme.shapes.small,
                    )
                }
            }
            images.firstOrNull { it.image == draft.image }?.let {
                RecipeImage(it, Modifier.width(160.dp).height(100.dp))
            }
        }
        item("dietary-tags") {
            Text("Chế độ ăn", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DietaryRegime.entries.forEach { tag ->
                    val selected = tag in draft.dietaryRegimes
                    FilterChip(selected, {
                        onChange(draft.copy(dietaryRegimes = if (selected) draft.dietaryRegimes - tag else draft.dietaryRegimes + tag))
                    }, label = { Text(tag.label) })
                }
            }
        }
        item("ingredients-title") {
            Text("Nguyên liệu", style = MaterialTheme.typography.titleLarge)
            if (submitted && draft.ingredients.isEmpty()) {
                FormError("Thêm ít nhất một nguyên liệu.")
            }
        }
        itemsIndexed(draft.ingredients) { index, ingredient ->
            val nameKey = ingredientKey(ingredient.name)
            val duplicates = nameKey.isNotBlank() && draft.ingredients.count { ingredientKey(it.name) == nameKey } > 1
            Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.secondaryContainer) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RecipeField("Nguyên liệu ${index + 1}", ingredient.name, { name ->
                        onChange(draft.copy(ingredients = draft.ingredients.replacing(index, ingredient.copy(name = name))))
                    }, error = when {
                        submitted && sampleIngredients.none { ingredientKey(it.name) == nameKey } -> "Chọn nguyên liệu từ danh mục."
                        submitted && duplicates -> "Nguyên liệu đã có trong công thức."
                        else -> null
                    })
                    if (nameKey.isNotEmpty() && sampleIngredients.none { ingredientKey(it.name) == nameKey }) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            sampleIngredients.filter { ingredientKey(it.name).contains(nameKey) }.take(4).forEach { item ->
                                SuggestionChip(onClick = {
                                    onChange(draft.copy(ingredients = draft.ingredients.replacing(index, ingredient.copy(name = item.name))))
                                }, label = { Text(item.name) })
                            }
                        }
                    }
                    RecipeField("Định lượng ${index + 1}", ingredient.amount, { amount ->
                        onChange(draft.copy(ingredients = draft.ingredients.replacing(index, ingredient.copy(amount = amount))))
                    }, error = "Nhập lượng dương theo đơn vị chuẩn của nguyên liệu."
                        .takeIf { submitted && nameKey.isNotBlank() && normalizeDraftIngredient(ingredient) == null })
                    sampleIngredients.firstOrNull { ingredientKey(it.name) == nameKey }?.let { catalog ->
                        Text("Đơn vị chuẩn: ${catalog.unit}", style = MaterialTheme.typography.bodySmall)
                    }
                    RecipeField("Ghi chú (tùy chọn)", ingredient.note.orEmpty(), { note ->
                        onChange(draft.copy(ingredients = draft.ingredients.replacing(index, ingredient.copy(note = note))))
                    })
                    TextButton(onClick = {
                        onChange(draft.copy(ingredients = draft.ingredients.filterIndexed { i, _ -> i != index }))
                    }) { Text("Xóa nguyên liệu ${index + 1}") }
                }
            }
        }
        item("add-ingredient") {
            OutlinedButton(shape = MaterialTheme.shapes.small, onClick = { onChange(draft.copy(ingredients = draft.ingredients + RecipeIngredient("", ""))) }) {
                Text("Thêm nguyên liệu")
            }
        }
        item("steps-title") {
            Text("Các bước nấu", style = MaterialTheme.typography.titleLarge)
            if (submitted && draft.steps.isEmpty()) FormError("Thêm ít nhất một bước nấu.")
        }
        itemsIndexed(draft.steps) { index, step ->
            val media = draft.stepMedia[index] ?: StepMediaDraft()
            fun updateMedia(value: StepMediaDraft) {
                onChange(draft.copy(stepMedia = draft.stepMedia + (index to value)))
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RecipeField("Bước ${index + 1}", step, {
                    onChange(draft.copy(steps = draft.steps.replacing(index, it)))
                }, error = "Vui lòng nhập nội dung bước nấu.".takeIf { submitted && step.isBlank() }, singleLine = false)
                RecipeField(
                    "Hẹn giờ (giây, tùy chọn)", media.timer, { updateMedia(media.copy(timer = it)) },
                    error = "Nhập số giây nguyên dương.".takeIf { submitted && !media.isValid },
                    numeric = true,
                )
                val stepImages = photoChoices.filter { it.image != null }.distinctBy { it.image }
                FormChoice("Ảnh bước", media.image, listOf(null) + stepImages.map { it.image }, { image ->
                    stepImages.firstOrNull { it.image == image }?.title ?: "Không có ảnh"
                }) { updateMedia(media.copy(image = it)) }
                TextButton(onClick = {
                    val shiftedMedia = draft.stepMedia.filterKeys { it != index }.mapKeys { (i, _) -> if (i > index) i - 1 else i }
                    onChange(draft.copy(steps = draft.steps.filterIndexed { i, _ -> i != index }, stepMedia = shiftedMedia))
                }) { Text("Xóa bước ${index + 1}") }
            }
        }
        item("submit") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(shape = MaterialTheme.shapes.small, onClick = { onChange(draft.copy(steps = draft.steps + "")) }) { Text("Thêm bước nấu") }
                if (submitted && !draft.isValid) FormError("Kiểm tra các trường còn trống hoặc sai định dạng.")
                CookMateButton(
                    "Xem trước",
                    {
                        submitted = true
                        if (!isSavingPhoto && draft.isValid) onPreview()
                    },
                    Modifier.fillMaxWidth(),
                    enabled = !isSavingPhoto,
                )
            }
        }
    }
}

@Composable
private fun RecipeField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    error: String? = null,
    numeric: Boolean = false,
    singleLine: Boolean = true,
) {
    OutlinedTextField(
        value, onChange, Modifier.fillMaxWidth(),
        label = { Text(label) },
        shape = MaterialTheme.shapes.small,
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 2,
        isError = error != null,
        supportingText = { if (error != null) Text(error) },
        keyboardOptions = KeyboardOptions(keyboardType = if (numeric) KeyboardType.Number else KeyboardType.Text),
    )
}

@Composable
private fun FormError(message: String) = Text(message, color = MaterialTheme.colorScheme.error)

@Composable
private fun <T> FormChoice(title: String, value: T, options: List<T>, label: (T) -> String, onSelect: (T) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(shape = MaterialTheme.shapes.small, onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text("$title: ${label(value)} ▾")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach {
                DropdownMenuItem(text = { Text(label(it)) }, onClick = {
                    expanded = false
                    onSelect(it)
                })
            }
        }
    }
}

private fun <T> List<T>.replacing(index: Int, value: T): List<T> =
    mapIndexed { i, current -> if (i == index) value else current }
