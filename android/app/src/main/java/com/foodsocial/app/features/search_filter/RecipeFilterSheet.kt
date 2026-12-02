package com.foodsocial.app.features.search_filter

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.foodsocial.app.core.designsystem.CookMateButton
import com.foodsocial.app.domain.model.Recipe
import com.foodsocial.app.domain.model.RecipeCategory
import com.foodsocial.app.domain.model.RecipeDifficulty
import com.foodsocial.app.domain.model.DietaryRegime
import com.foodsocial.app.domain.model.ingredientKey

internal enum class RecipeSort(val label: String) {
    Newest("Mới nhất"), Rating("Điểm cao"), CookingTime("Thời gian nấu")
}

internal enum class CookTime(val label: String) {
    Quick("Tối đa 20 phút"),
    Medium("21–30 phút"),
    Long("Trên 30 phút");

    fun matches(minutes: Int) = when (this) {
        Quick -> minutes <= 20
        Medium -> minutes in 21..30
        Long -> minutes > 30
    }
}

internal data class RecipeFilters(
    val category: RecipeCategory? = null,
    val time: CookTime? = null,
    val difficulty: RecipeDifficulty? = null,
    val maxMinutes: Int? = null,
    val minRating: Double? = null,
    val dietaryIds: List<Int> = emptyList(),
    val excludeAllergies: Boolean = false,
    val sort: RecipeSort = RecipeSort.Newest,
) {
    fun matches(recipe: Recipe, allergyKeys: Set<String> = emptySet()): Boolean =
        (category == null || recipe.category == category) &&
            (time == null || time.matches(recipe.minutes)) &&
            (difficulty == null || recipe.difficulty == difficulty) &&
            (maxMinutes == null || recipe.minutes <= maxMinutes) &&
            (minRating == null || (recipe.ratingNumber ?: 0.0) >= minRating) &&
            (dietaryIds.isEmpty() || recipe.dietaryRegimes.any { it.id in dietaryIds }) &&
            (!excludeAllergies || recipe.ingredients.none { line ->
                line.fridgeNames.any { ingredientKey(it) in allergyKeys } || ingredientKey(line.name) in allergyKeys
            })
}

internal val Recipe.ratingNumber: Double?
    get() = rating?.replace(',', '.')?.toDoubleOrNull()

internal fun filterRecipes(recipes: List<Recipe>, query: String, filters: RecipeFilters, allergyKeys: Set<String>): List<Recipe> {
    val matches = recipes.filter { filters.matches(it, allergyKeys) && it.matchesQuery(query) }
    return when (filters.sort) {
        RecipeSort.Newest -> matches
        RecipeSort.Rating -> matches.sortedByDescending { it.ratingNumber ?: -1.0 }
        RecipeSort.CookingTime -> matches.sortedBy { it.minutes }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RecipeFilterSheet(
    filters: RecipeFilters,
    onApply: (RecipeFilters) -> Unit,
    onDismiss: () -> Unit,
) {
    var category by rememberSaveable { mutableStateOf(filters.category) }
    var time by rememberSaveable { mutableStateOf(filters.time) }
    var difficulty by rememberSaveable { mutableStateOf(filters.difficulty) }
    var maxMinutes by rememberSaveable { mutableStateOf(filters.maxMinutes?.toString().orEmpty()) }
    var minRating by rememberSaveable { mutableStateOf(filters.minRating?.toString().orEmpty()) }
    var diets by rememberSaveable { mutableStateOf(ArrayList(filters.dietaryIds)) }
    var excludeAllergies by rememberSaveable { mutableStateOf(filters.excludeAllergies) }
    var sort by rememberSaveable { mutableStateOf(filters.sort) }
    val minutes = maxMinutes.trim().toIntOrNull()?.takeIf { it > 0 }
    val rating = minRating.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it in 0.0..5.0 }
    val invalidMinutes = maxMinutes.isNotBlank() && minutes == null
    val invalidRating = minRating.isNotBlank() && rating == null

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Lọc công thức", style = MaterialTheme.typography.titleLarge)
            FilterChoices("Danh mục", RecipeCategory.entries, category, { it.label }) { category = it }
            FilterChoices("Thời gian nấu", CookTime.entries, time, { it.label }) { time = it }
            FilterChoices("Độ khó", RecipeDifficulty.entries, difficulty, { it.label }) { difficulty = it }
            OutlinedTextField(
                maxMinutes, { maxMinutes = it }, Modifier.fillMaxWidth(),
                label = { Text("Tối đa (phút)") }, singleLine = true, shape = MaterialTheme.shapes.small,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = invalidMinutes,
                supportingText = { if (invalidMinutes) Text("Nhập số phút nguyên dương.") },
            )
            OutlinedTextField(
                minRating, { minRating = it }, Modifier.fillMaxWidth(),
                label = { Text("Điểm tối thiểu") }, singleLine = true, shape = MaterialTheme.shapes.small,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = invalidRating,
                supportingText = { if (invalidRating) Text("Nhập điểm từ 0 đến 5.") },
            )
            Text("Chế độ ăn", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DietaryRegime.entries.forEach { option ->
                    FilterChip(option.id in diets, {
                        diets = ArrayList(if (option.id in diets) diets - option.id else diets + option.id)
                    }, label = { Text(option.label) })
                }
            }
            FilterChip(excludeAllergies, { excludeAllergies = !excludeAllergies }, label = { Text("Loại nguyên liệu dị ứng đã lưu") })
            FilterChoices("Sắp xếp", RecipeSort.entries, sort, { it.label }) { sort = it ?: RecipeSort.Newest }
            TextButton(onClick = {
                category = null
                time = null
                difficulty = null
                maxMinutes = ""
                minRating = ""
                diets = arrayListOf()
                excludeAllergies = false
                sort = RecipeSort.Newest
            }) { Text("Đặt lại bộ lọc") }
            CookMateButton(
                "Áp dụng",
                { onApply(RecipeFilters(category, time, difficulty, minutes, rating, diets.toList(), excludeAllergies, sort)) },
                Modifier.fillMaxWidth(),
                enabled = !invalidMinutes && !invalidRating,
            )
        }
    }
}

@Composable
private fun <T> FilterChoices(
    title: String,
    options: List<T>,
    selected: T?,
    label: (T) -> String,
    onSelect: (T?) -> Unit,
) {
    Column {
        Text(title, style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected == null, { onSelect(null) }, label = { Text("Tất cả") })
            options.forEach { option ->
                FilterChip(selected == option, { onSelect(option) }, label = { Text(label(option)) })
            }
        }
    }
}
