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
import com.foodsocial.app.domain.model.DietaryRegime
import com.foodsocial.app.domain.model.CatalogRecipeCategory
import com.foodsocial.app.domain.model.Ingredient
import com.foodsocial.app.domain.model.ingredientKey
import com.foodsocial.app.data.local.sampleIngredients

@Composable
internal fun RecipeCreationScreen(
    draft: RecipeDraft,
    onChange: (RecipeDraft) -> Unit,
    onBack: () -> Unit,
    onPreview: () -> Unit,
    editMode: Boolean = false,
    ingredientCatalog: List<Ingredient> = sampleIngredients,
    onSaveDraft: (() -> Unit)? = null,
) {
    val activeCatalog = remember(ingredientCatalog) {
        ingredientCatalog.ifEmpty { sampleIngredients }
    }
    fun findCatalog(name: String): Ingredient? = activeCatalog.firstOrNull {
        it.catalogId != null && ingredientKey(it.name) == ingredientKey(name)
    } ?: catalogIngredient(name, activeCatalog)
    val draftValid = draft.isValidFor(activeCatalog)
    val hasCoverPhoto = !draft.localPhotoUri.isNullOrBlank() || draft.thumbnailUrl.isNotBlank() || draft.image != null
    var submitted by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val latestDraft by rememberUpdatedState(draft)
    val latestOnChange by rememberUpdatedState(onChange)
    var photoErrorTarget by rememberSaveable { mutableStateOf<String?>(null) }
    var photoError by rememberSaveable { mutableStateOf<String?>(null) }
    var isSavingPhoto by remember { mutableStateOf(false) }
    var photoTarget by rememberSaveable { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val target = photoTarget
        photoTarget = null
        if (uri != null && target != null) {
            isSavingPhoto = true
            scope.launch {
                try {
                    val (localUri, error) = storeLocalPhoto(context, uri, LocalPhotoType.Recipe)
                    photoError = error
                    photoErrorTarget = target
                    if (localUri != null) {
                        val current = latestDraft
                        if (target == "cover") {
                            latestOnChange(current.copy(localPhotoUri = localUri, image = null))
                        } else {
                            current.stepMedia.entries.firstOrNull { it.value.id == target }?.let { (index, media) ->
                                latestOnChange(current.copy(stepMedia = current.stepMedia +
                                    (index to media.copy(image = null, localPhotoUri = localUri))))
                            }
                        }
                    }
                } finally {
                    isSavingPhoto = false
                }
            }
        }
    }
    fun choosePhoto(target: String) {
        photoTarget = target
        photoError = null
        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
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
                RecipeField("Mô tả : ", draft.description, { onChange(draft.copy(description = it)) }, singleLine = false)
                FormChoice(
                    "Danh mục món ăn",
                    draft.catalogCategory,
                    CatalogRecipeCategory.entries,
                    { it.label },
                ) { onChange(draft.copy(catalogCategory = it)) }
                RecipeField(
                    "Thời gian nấu (giờ/phút)", draft.minutes, { onChange(draft.copy(minutes = it)) },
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
            Text("Ảnh bìa công thức (bắt buộc khi đăng công khai)", style = MaterialTheme.typography.titleMedium)
            PhotoControls(
                draft.localPhotoUri, draft.image, "ảnh công thức", isSavingPhoto,
                remoteUrl = draft.thumbnailUrl.takeIf { it.isNotBlank() },
                onChoose = { choosePhoto("cover") },
                onRemove = {
                    photoError = null
                    onChange(draft.copy(localPhotoUri = null, image = null, thumbnailUrl = ""))
                },
            )
            if (isSavingPhoto) Text("Đang kiểm tra ảnh…")
            if (submitted && !hasCoverPhoto) FormError("Vui lòng chọn ảnh bìa trước khi đăng công khai (hoặc chọn Lưu bản nháp).")
            if (photoErrorTarget == "cover") photoError?.let { FormError(it) }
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
                    RecipeField("Tên nguyên liệu ${index + 1}", ingredient.name, { name ->
                        val matched = findCatalog(name)
                        onChange(draft.copy(ingredients = draft.ingredients.replacing(index, ingredient.copy(
                            name = name,
                            unit = matched?.unit.orEmpty(),
                            catalogId = matched?.catalogId,
                        ))))
                    }, error = when {
                        submitted && findCatalog(ingredient.name) == null -> "Chọn nguyên liệu từ danh mục."
                        submitted && duplicates -> "Nguyên liệu đã có trong công thức."
                        else -> null
                    })
                    if (nameKey.isNotEmpty() && findCatalog(ingredient.name) == null) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            activeCatalog.filter { ingredientKey(it.name).contains(nameKey) }.take(4).forEach { item ->
                                SuggestionChip(onClick = {
                                    onChange(draft.copy(ingredients = draft.ingredients.replacing(index, ingredient.copy(
                                        name = item.name,
                                        unit = item.unit,
                                        catalogId = item.catalogId,
                                    ))))
                                }, label = { Text("${item.name} (${item.unit})") })
                            }
                        }
                    }
                    RecipeField("Số lượng ", ingredient.quantity, { quantity ->
                        onChange(draft.copy(ingredients = draft.ingredients.replacing(index, ingredient.copy(quantity = quantity))))
                    }, error = "Nhập số lượng dương, ví dụ 1,5.".takeIf {
                        submitted && recipeQuantity(ingredient.quantity) == null
                    }, numeric = true, decimal = true)
                    val catalogUnit = findCatalog(ingredient.name)?.unit ?: ingredient.unit
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(
                            text = if (catalogUnit.isNotBlank()) "Đơn vị chuẩn (khóa theo từ điển): $catalogUnit"
                                   else "Đơn vị chuẩn: chọn nguyên liệu để tự điền",
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    RecipeField("Ghi chú : ", ingredient.note, { note ->
                        onChange(draft.copy(ingredients = draft.ingredients.replacing(index, ingredient.copy(note = note))))
                    })
                    TextButton(onClick = {
                        onChange(draft.copy(ingredients = draft.ingredients.filterIndexed { i, _ -> i != index }))
                    }) { Text("Xóa nguyên liệu ${index + 1}") }
                }
            }
        }
        item("add-ingredient") {
            OutlinedButton(shape = MaterialTheme.shapes.small, onClick = { onChange(draft.copy(ingredients = draft.ingredients + RecipeIngredientDraft())) }) {
                Text("Thêm nguyên liệu")
            }
        }
        item("steps-title") {
            Text("Các bước nấu", style = MaterialTheme.typography.titleLarge)
            if (submitted && draft.steps.isEmpty()) FormError("Thêm ít nhất một bước nấu.")
        }
        itemsIndexed(draft.steps, key = { index, _ -> draft.stepMedia[index]?.id ?: "step-$index" }) { index, step ->
            val media = draft.stepMedia[index] ?: StepMediaDraft()
            fun updateMedia(value: StepMediaDraft) {
                onChange(draft.copy(stepMedia = draft.stepMedia + (index to value)))
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Bước ${index + 1}", style = MaterialTheme.typography.titleMedium)
                RecipeField("Mô tả bước ${index + 1}", step, {
                    onChange(draft.copy(steps = draft.steps.replacing(index, it)))
                }, error = "Vui lòng nhập nội dung bước nấu.".takeIf { submitted && step.isBlank() }, singleLine = false)
                RecipeField(
                    "Thời gian (giờ /phút)", media.timer, { updateMedia(media.copy(timer = it)) },
                    error = "Nhập số giây nguyên dương.".takeIf { submitted && !media.isValid },
                    numeric = true,
                )
                RecipeField("Ghi chú bước ${index + 1} ", media.note,
                    { updateMedia(media.copy(note = it)) }, singleLine = false)
                PhotoControls(
                    media.localPhotoUri, media.image, "ảnh bước ${index + 1}", isSavingPhoto,
                    remoteUrl = media.imageUrl,
                    onChoose = { choosePhoto(media.id) },
                    onRemove = { updateMedia(media.copy(localPhotoUri = null, image = null, imageUrl = null)) },
                )
                if (photoErrorTarget == media.id) photoError?.let { FormError(it) }
                TextButton(onClick = { onChange(draft.removeStep(index)) }) { Text("Xóa bước ${index + 1}") }
            }
        }
        item("submit") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(shape = MaterialTheme.shapes.small, onClick = { onChange(draft.addStep()) }) { Text("Thêm bước nấu") }
                if (submitted && !draftValid) FormError("Kiểm tra các trường còn trống hoặc sai định dạng.")
                if (onSaveDraft != null) {
                    OutlinedButton(
                        shape = MaterialTheme.shapes.small,
                        onClick = {
                            submitted = true
                            if (!isSavingPhoto && draftValid) onSaveDraft()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isSavingPhoto,
                    ) { Text("Lưu bản nháp (DRAFT)") }
                }
                CookMateButton(
                    "Xem trước & Đăng công khai",
                    {
                        submitted = true
                        if (!isSavingPhoto && draftValid && hasCoverPhoto) onPreview()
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
    decimal: Boolean = false,
) {
    OutlinedTextField(
        value, onChange, Modifier.fillMaxWidth(),
        label = { Text(label) },
        shape = MaterialTheme.shapes.small,
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 2,
        isError = error != null,
        supportingText = { if (error != null) Text(error) },
        keyboardOptions = KeyboardOptions(keyboardType = when {
            decimal -> KeyboardType.Decimal
            numeric -> KeyboardType.Number
            else -> KeyboardType.Text
        }),
    )
}

@Composable
private fun FormError(message: String) = Text(message, color = MaterialTheme.colorScheme.error)

@Composable
private fun <T> FormChoice(title: String, value: T, options: List<T>, label: (T) -> String, onSelect: (T) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(shape = MaterialTheme.shapes.small, onClick = { expanded = true }, enabled = options.isNotEmpty(), modifier = Modifier.fillMaxWidth()) {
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

@Composable
private fun PhotoControls(
    uri: String?,
    artwork: Int?,
    label: String,
    busy: Boolean,
    remoteUrl: String? = null,
    onChoose: () -> Unit,
    onRemove: () -> Unit,
) {
    val hasPhoto = uri != null || artwork != null || !remoteUrl.isNullOrBlank()
    OutlinedButton(onClick = onChoose, enabled = !busy, shape = MaterialTheme.shapes.small) {
        Text(if (hasPhoto) "Đổi $label" else "Chọn $label từ thiết bị")
    }
    if (hasPhoto) {
        val localPhoto by rememberLocalPhoto(uri)
        val remotePhoto by com.foodsocial.app.core.media.rememberRemoteRecipePhoto(
            remoteUrl.takeIf { localPhoto == null },
        )
        val photo = localPhoto ?: remotePhoto
        val modifier = Modifier.width(160.dp).height(100.dp)
        photo?.let {
            Image(it, "Xem trước $label", modifier.clip(MaterialTheme.shapes.medium), contentScale = ContentScale.Crop)
        } ?: artwork?.let { CookMateArtwork(it, modifier) }
        TextButton(onClick = onRemove, enabled = !busy) { Text("Xóa $label") }
    }
}
