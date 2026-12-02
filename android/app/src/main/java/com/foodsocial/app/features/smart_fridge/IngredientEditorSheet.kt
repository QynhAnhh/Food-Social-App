package com.foodsocial.app.features.smart_fridge

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.foodsocial.app.core.designsystem.CookMateButton
import com.foodsocial.app.domain.model.Ingredient
import com.foodsocial.app.domain.model.IngredientCategory
import com.foodsocial.app.domain.model.ingredientKey
import com.foodsocial.app.domain.model.parseShoppingQuantity
import com.foodsocial.app.domain.model.standardUnit
import com.foodsocial.app.domain.model.validExpiryDate
import com.foodsocial.app.data.local.sampleIngredients
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun IngredientEditorSheet(
    ingredient: Ingredient?,
    ingredients: List<Ingredient>,
    onSave: (Ingredient) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(ingredient?.name.orEmpty()) }
    var category by rememberSaveable { mutableStateOf(ingredient?.category ?: IngredientCategory.Greens) }
    var quantity by rememberSaveable { mutableStateOf(ingredient?.quantity?.toPlainString() ?: "1") }
    var expiry by rememberSaveable { mutableStateOf(ingredient?.expiryDate.orEmpty()) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    val normalizedName = ingredientKey(name)
    val catalogItem = sampleIngredients.firstOrNull { ingredientKey(it.name) == normalizedName }
    val unit = catalogItem?.unit ?: category.standardUnit
    val parsedQuantity = parseShoppingQuantity(quantity)
    val expiryValid = expiry.isBlank() || validExpiryDate(expiry.trim())
    val error = when {
        name.isBlank() -> "Vui lòng nhập tên nguyên liệu."
        ingredients.any { it.id != ingredient?.id && ingredientKey(it.name) == normalizedName } ->
            "Tên nguyên liệu đã có trong tủ lạnh."
        else -> null
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                if (ingredient == null) "Thêm nguyên liệu" else "Sửa nguyên liệu",
                style = MaterialTheme.typography.titleLarge,
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Tên nguyên liệu") },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = submitted && error != null,
                supportingText = { if (submitted && error != null) Text(error) },
            )
            if (normalizedName.isNotEmpty() && catalogItem == null) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    sampleIngredients.filter { ingredientKey(it.name).contains(normalizedName) }.take(5).forEach { option ->
                        SuggestionChip(onClick = { name = option.name; category = option.category }, label = { Text(option.name) })
                    }
                }
            }
            if (catalogItem == null) {
                Text("Danh mục", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IngredientCategory.entries.forEach { option ->
                        FilterChip(category == option, { category = option }, label = { Text(option.label) })
                    }
                }
            } else {
                Text(catalogItem.category.label, style = MaterialTheme.typography.bodyMedium)
            }
            OutlinedTextField(
                value = quantity,
                onValueChange = { quantity = it },
                label = { Text("Số lượng ($unit)") },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = submitted && parsedQuantity == null,
                supportingText = { if (submitted && parsedQuantity == null) Text("Nhập số lượng lớn hơn 0.") },
            )
            OutlinedTextField(
                value = expiry,
                onValueChange = { expiry = it },
                label = { Text("Hạn sử dụng") },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
                singleLine = true,
                isError = submitted && !expiryValid,
                supportingText = { Text(if (submitted && !expiryValid) "Ngày không hợp lệ. Dùng YYYY-MM-DD." else "YYYY-MM-DD · Có thể để trống") },
            )
            CookMateButton(
                label = "Lưu nguyên liệu",
                onClick = {
                    submitted = true
                    if (error == null && parsedQuantity != null && expiryValid) {
                        onSave(Ingredient(
                            id = ingredient?.id ?: UUID.randomUUID().toString(),
                            name = catalogItem?.name ?: name.trim(),
                            category = catalogItem?.category ?: category,
                            catalogId = catalogItem?.catalogId,
                            quantity = parsedQuantity,
                            unit = unit,
                            expiryDate = expiry.trim().ifBlank { null },
                        ))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
