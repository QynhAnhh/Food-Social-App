package com.foodsocial.app.features.search_filter

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.foodsocial.app.core.designsystem.CookMateButton
import com.foodsocial.app.domain.model.Recipe
import com.foodsocial.app.domain.model.CatalogRecipeCategory
import com.foodsocial.app.domain.model.DietaryRegime
import com.foodsocial.app.domain.model.ingredientKey
import com.foodsocial.app.domain.model.searchableText

internal enum class RecipeSort(val label: String) {
    Newest("Mới nhất"), Rating("Đánh giá cao nhất"), CookingTime("Nấu nhanh nhất")
}

internal data class RecipeFilters(
    val category: CatalogRecipeCategory? = null,
    val maxMinutes: Int? = null,
    val minRating: Double? = null,
    val dietaryIds: List<Int> = emptyList(),
    val excludeAllergies: Boolean? = null,
    val sort: RecipeSort = RecipeSort.Newest,
    val customTime: Boolean = false,
) : java.io.Serializable {
    fun avoidsAllergies(hasAllergies: Boolean): Boolean = hasAllergies && (excludeAllergies ?: true)

    fun usesBrowse(hasAllergies: Boolean): Boolean = category != null || maxMinutes != null || minRating != null ||
        dietaryIds.isNotEmpty() || avoidsAllergies(hasAllergies) || sort != RecipeSort.Newest

    fun matches(recipe: Recipe, allergyKeys: Set<String>, allergyIds: Set<Int>): Boolean =
        (category == null || recipe.catalogCategory == category) &&
            (maxMinutes == null || recipe.minutes <= maxMinutes) &&
            (minRating == null || recipe.ratingNumber?.let { it >= minRating } == true) &&
            (dietaryIds.isEmpty() || recipe.dietaryRegimes.any { it.id in dietaryIds }) &&
            (!avoidsAllergies(allergyKeys.isNotEmpty() || allergyIds.isNotEmpty()) || recipe.ingredients.none { line ->
                line.catalogId?.let { it in allergyIds }
                    ?: (line.fridgeNames + line.name).any { ingredientKey(it) in allergyKeys }
            })
}

internal val Recipe.ratingNumber: Double?
    get() = averageRating

internal fun filterRecipes(
    recipes: List<Recipe>, query: String, filters: RecipeFilters,
    allergyKeys: Set<String>, allergyIds: Set<Int> = emptySet(),
): List<Recipe> {
    val browse = filters.usesBrowse(allergyKeys.isNotEmpty() || allergyIds.isNotEmpty())
    val matches = recipes.filter { filters.matches(it, allergyKeys, allergyIds) &&
            if (browse) searchableText(it.title).contains(searchableText(query.trim()))
            else it.matchesQuery(query) }
    return when (filters.sort) {
        RecipeSort.Newest -> matches.sortedByDescending { it.createdAt }
        RecipeSort.Rating -> matches.sortedByDescending { it.ratingNumber }
        RecipeSort.CookingTime -> matches.sortedBy { it.minutes }
    }
}

internal enum class TimeChoice(val label: String, val minutes: Int? = null) {
    All("Tất cả"), Quick("Nhanh · tối đa 15 phút", 15), Medium("Vừa · tối đa 30 phút", 30),
    Hour("Tối đa 60 phút", 60), Custom("Tùy chỉnh");

    companion object {
        fun from(filters: RecipeFilters) = if (filters.customTime) Custom
        else entries.firstOrNull { it != Custom && it.minutes == filters.maxMinutes } ?: Custom
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RecipeFilterSheet(
    applied: RecipeFilters,
    appliedPresetId: String?,
    allergies: List<String>,
    onEditAllergies: () -> Unit,
    canEditAllergies: Boolean,
    store: FilterStore,
    onPresetDeleted: (String) -> Unit,
    onApply: (FilterSelection) -> Unit,
    onDismiss: () -> Unit,
) {
    var draft by rememberSaveable { mutableStateOf(applied) }
    var time by rememberSaveable { mutableStateOf(TimeChoice.from(applied)) }
    var custom by rememberSaveable { mutableStateOf(applied.maxMinutes?.toString().orEmpty()) }
    var chosenPresetId by rememberSaveable { mutableStateOf(appliedPresetId) }
    var editingPresetId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingDelete by rememberSaveable { mutableStateOf<String?>(null) }
    var editError by rememberSaveable { mutableStateOf(false) }
    var saveDialog by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    var defaultEnabled by rememberSaveable { mutableStateOf(store.defaultEnabled) }
    var makeDefault by rememberSaveable { mutableStateOf(false) }
    val minutes = if (time == TimeChoice.Custom) positiveMinutes(custom) else time.minutes
    val valid = time != TimeChoice.Custom || minutes != null
    val configured = draft.copy(maxMinutes = minutes, customTime = time == TimeChoice.Custom)

    fun load(filters: RecipeFilters, presetId: String?) {
        draft = filters
        chosenPresetId = presetId
        time = TimeChoice.from(filters)
        custom = filters.maxMinutes?.toString().orEmpty()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        sheetGesturesEnabled = false,
        dragHandle = null,
    ) {
        Column(Modifier.fillMaxHeight(0.94f).fillMaxWidth().imePadding().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Lọc công thức", style = MaterialTheme.typography.titleLarge)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Đóng")
                }
            }
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Dị ứng thực phẩm", style = MaterialTheme.typography.titleMedium)
                if (allergies.isEmpty()) {
                    Text("Chưa có nguyên liệu dị ứng nào")
                    Text("Thiết lập dị ứng trong hồ sơ để lọc món theo nguyên liệu.",
                        style = MaterialTheme.typography.bodySmall)
                }
                else {
                    val avoiding = draft.avoidsAllergies(allergies.isNotEmpty())
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text("Ẩn món chứa nguyên liệu tôi bị dị ứng", Modifier.weight(1f))
                        Switch(avoiding, { draft = draft.copy(excludeAllergies = it) })
                    }
                    val extra = if (allergies.size > 2) ", +${allergies.size - 2}" else ""
                    val summary = if (avoiding) "Đang tránh" else "Dị ứng đã lưu"
                    Text("$summary: ${allergies.take(2).joinToString()}$extra")
                    Text("Bộ lọc dựa trên danh sách nguyên liệu có trong công thức.",
                        style = MaterialTheme.typography.bodySmall)
                }
                TextButton(onClick = onEditAllergies) {
                    Text(if (!canEditAllergies) "Đăng nhập để thiết lập ›"
                        else if (allergies.isEmpty()) "Thiết lập ngay ›" else "Chỉnh sửa ›")
                }
                Choices("Danh mục món ăn", listOf(null) + CatalogRecipeCategory.entries, draft.category,
                    { it?.label ?: "Tất cả" }) { draft = draft.copy(category = it) }
                Text("Chế độ ăn kiêng", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DietaryRegime.entries.forEach { diet ->
                        val selected = diet.id in draft.dietaryIds
                        FilterChip(selected, {
                            draft = draft.copy(dietaryIds = if (selected) draft.dietaryIds - diet.id else draft.dietaryIds + diet.id)
                        }, label = { Text(diet.label) })
                    }
                }
                Choices("Thời gian nấu tối đa", TimeChoice.entries, time, { it.label }) { time = it }
                if (time == TimeChoice.Custom) {
                    OutlinedTextField(custom, { custom = it }, Modifier.fillMaxWidth(), singleLine = true,
                        shape = MaterialTheme.shapes.small, label = { Text("Số phút tối đa") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = !valid, supportingText = { if (!valid) Text("Nhập số phút nguyên dương.") })
                }
                Choices("Điểm đánh giá tối thiểu", listOf(null, 3.0, 4.0, 4.5), draft.minRating,
                    { if (it == null) "Tất cả" else "Từ $it sao trở lên" }) { draft = draft.copy(minRating = it) }
                Choices("Sắp xếp kết quả", RecipeSort.entries, draft.sort, { it.label }) { draft = draft.copy(sort = it) }
                Text("Bộ lọc cá nhân đã lưu", style = MaterialTheme.typography.titleMedium)
                store.presets.filter { canEditAllergies }.forEach { preset ->
                    OutlinedCard(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
                      Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = { load(preset.filters, preset.id) }, enabled = editingPresetId == null) {
                            Text(preset.name, style = MaterialTheme.typography.titleMedium,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                        }
                        if (preset.isDefault || chosenPresetId == preset.id) Text(
                            listOfNotNull("Mặc định".takeIf { preset.isDefault },
                                "Đang áp dụng".takeIf { appliedPresetId == preset.id },
                                "Đang chọn".takeIf { chosenPresetId == preset.id && appliedPresetId != preset.id }).joinToString(" · "),
                            style = MaterialTheme.typography.labelMedium,
                        )
                        FlowRow {
                            TextButton(onClick = {
                                load(preset.filters, preset.id)
                                editingPresetId = preset.id
                                name = preset.name
                                makeDefault = preset.isDefault
                                editError = false
                            }, enabled = editingPresetId == null) { Text("Sửa") }
                            TextButton(onClick = { pendingDelete = preset.id }, enabled = editingPresetId == null) {
                                Text("Xóa")
                            }
                        }
                      }
                    }
                }
                if (editingPresetId != null) {
                    OutlinedTextField(name, { name = it.take(60) }, label = { Text("Tên bộ lọc") },
                        singleLine = true, shape = MaterialTheme.shapes.small)
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text("Đặt làm bộ lọc mặc định", Modifier.weight(1f))
                        Switch(makeDefault, { makeDefault = it })
                    }
                    if (editError) Text("Bộ lọc này không còn tồn tại.", color = MaterialTheme.colorScheme.error)
                } else {
                    if (canEditAllergies && store.presets.any { it.isDefault }) {
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Text("Tự dùng bộ lọc mặc định", Modifier.weight(1f))
                            Switch(defaultEnabled, { enabled ->
                                defaultEnabled = enabled
                                val preset = store.presets.first { it.isDefault }
                                if (enabled) load(preset.filters, preset.id)
                                else if (chosenPresetId == preset.id) load(RecipeFilters(), null)
                            })
                        }
                    }
                    TextButton(onClick = {
                        if (!canEditAllergies) { onEditAllergies(); return@TextButton }
                        name = ""
                        makeDefault = false
                        saveDialog = true
                    }, enabled = valid) { Text("Lưu bộ lọc mới") }
                }
            }
            HorizontalDivider()
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val editingId = editingPresetId
                OutlinedButton(onClick = {
                    if (editingId == null) {
                        load(RecipeFilters(), null)
                    } else {
                        editingPresetId = null
                        editError = false
                        load(applied, appliedPresetId)
                    }
                }, modifier = Modifier.weight(1f), shape = MaterialTheme.shapes.small) {
                    Text(if (editingId == null) "Đặt lại bộ lọc" else "Hủy chỉnh sửa")
                }
                CookMateButton(if (editingId == null) "Áp dụng" else "Lưu chỉnh sửa", {
                    if (editingId != null) {
                        val updated = FilterPreset(editingId, name.trim(), configured, makeDefault)
                        editError = !store.update(updated)
                        if (!editError) {
                            editingPresetId = null
                            defaultEnabled = store.defaultEnabled
                            load(updated.filters, updated.id)
                        }
                    } else {
                        if (canEditAllergies) store.enableDefault(defaultEnabled)
                        // Modified conditions are an independent search, not a preset association.
                        val presetId = chosenPresetId?.takeIf { id ->
                            store.presets.any { it.id == id && it.filters == configured }
                        }
                        onApply(FilterSelection(configured, presetId))
                    }
                }, Modifier.weight(1f), enabled = valid && (editingId == null || name.isNotBlank()))
            }
        }
    }
    store.presets.firstOrNull { it.id == pendingDelete }?.let { preset ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            shape = MaterialTheme.shapes.medium,
            title = { Text("Xóa bộ lọc?") },
            text = { Text("Xóa bộ lọc ${preset.name} trên thiết bị.") },
            confirmButton = {
                TextButton(onClick = {
                    store.remove(preset.id)
                    onPresetDeleted(preset.id)
                    if (chosenPresetId == preset.id) load(RecipeFilters(), null)
                    pendingDelete = null
                }) { Text("Xác nhận xóa") }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Hủy") } },
        )
    }
    if (saveDialog) {
        AlertDialog(
            onDismissRequest = { saveDialog = false },
            shape = MaterialTheme.shapes.medium,
            title = { Text("Lưu bộ lọc mới") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it.take(60) }, label = { Text("Tên bộ lọc") },
                        singleLine = true, shape = MaterialTheme.shapes.small)
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text("Đặt làm bộ lọc mặc định", Modifier.weight(1f))
                        Switch(makeDefault, { makeDefault = it })
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = name.isNotBlank(), onClick = {
                    val saved = store.save(name.trim(), configured, makeDefault)
                    chosenPresetId = saved.id
                    if (makeDefault) defaultEnabled = true
                    saveDialog = false
                    name = ""
                    makeDefault = false
                }) { Text("Lưu") }
            },
            dismissButton = { TextButton(onClick = { saveDialog = false }) { Text("Hủy") } },
        )
    }
}

internal fun positiveMinutes(value: String): Int? =
    value.takeIf { it.all { char -> char in '0'..'9' } }?.toIntOrNull()?.takeIf { it > 0 }

@Composable
private fun <T> Choices(title: String, options: List<T>, selected: T, label: (T) -> String, select: (T) -> Unit) {
    Column {
        Text(title, style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option -> FilterChip(selected == option, { select(option) }, label = { Text(label(option)) }) }
        }
    }
}
