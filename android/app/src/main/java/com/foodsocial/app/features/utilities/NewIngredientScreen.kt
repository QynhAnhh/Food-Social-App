package com.foodsocial.app.features.utilities

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.foodsocial.app.core.designsystem.*
import com.foodsocial.app.domain.model.IngredientCategory
import com.foodsocial.app.domain.model.ingredientKey
import org.json.JSONObject

internal data class IngredientProposal(
    val name: String,
    val category: IngredientCategory,
    val unit: String,
    val isAllergenCommon: Boolean,
) {
    fun encode(): String = JSONObject().put("name", name).put("category", category.name)
        .put("standardUnit", unit).put("isAllergenCommon", isAllergenCommon).toString()
}

internal fun ingredientProposalName(name: String): String = name.trim().replace(Regex("\\s+"), " ")

internal fun ingredientProposalNameError(name: String, names: Set<String>): String? {
    val normalized = ingredientProposalName(name)
    return when {
        normalized.isBlank() -> "Vui lòng nhập tên nguyên liệu."
        ingredientKey(normalized) in names -> "Tên nguyên liệu này đã tồn tại trong danh mục."
        else -> null
    }
}

@Composable
internal fun NewIngredientScreen(
    usedNames: Set<String>,
    onBack: () -> Unit,
    onSave: (IngredientProposal) -> Boolean,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf<IngredientCategory?>(null) }
    var unit by rememberSaveable { mutableStateOf("") }
    var allergen by rememberSaveable { mutableStateOf(false) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    var saveError by rememberSaveable { mutableStateOf(false) }
    val nameError = ingredientProposalNameError(name, usedNames)
    Column(
        Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RecipeHeader("Thêm nguyên liệu mới", onBack)
        Text(
            "Nguyên liệu mới có thể dùng ngay trong Tủ lạnh và Tạo công thức, đồng thời được gửi lên hệ thống để quản trị viên duyệt.",
            style = MaterialTheme.typography.bodyMedium,
        )
        OutlinedTextField(
            name, { name = it; saveError = false }, Modifier.fillMaxWidth(),
            label = { Text("Tên nguyên liệu") },
            singleLine = true,
            shape = MaterialTheme.shapes.small,
            isError = submitted && nameError != null,
            supportingText = { if (submitted) nameError?.let { Text(it) } },
        )
        IngredientDropdown("Loại nguyên liệu", category, IngredientCategory.entries,
            { it?.label ?: "Chưa chọn" }, { category = it }, submitted && category == null)
        IngredientUnitPicker(unit, { unit = it }, error = submitted && unit.isBlank())
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Nguyên liệu dễ gây dị ứng", Modifier.weight(1f))
            Switch(allergen, { allergen = it })
        }
        Text("Đây là thông tin đề xuất. Danh sách dị ứng cá nhân được quản lý trong Hồ sơ.",
            style = MaterialTheme.typography.bodySmall)
        if (saveError) Text("Chưa lưu được đề xuất. Hãy thử lại.", color = MaterialTheme.colorScheme.error)
        CookMateButton("Lưu nguyên liệu", {
            submitted = true
            val selected = category
            if (nameError == null && selected != null && unit in ingredientUnits) {
                saveError = !onSave(IngredientProposal(ingredientProposalName(name), selected, unit, allergen))
            }
        }, Modifier.fillMaxWidth())
        TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Hủy") }
    }
}
