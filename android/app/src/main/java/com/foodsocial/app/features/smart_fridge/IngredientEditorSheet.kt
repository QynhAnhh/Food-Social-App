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
import com.foodsocial.app.core.designsystem.IngredientUnitPicker
import com.foodsocial.app.domain.model.Ingredient
import com.foodsocial.app.domain.model.ingredientKey
import com.foodsocial.app.domain.model.parseShoppingQuantity
import com.foodsocial.app.domain.model.expiryDay
import com.foodsocial.app.domain.model.expiryToUtc
import com.foodsocial.app.data.local.sampleIngredients
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun IngredientEditorSheet(
    ingredient: Ingredient?,
    onSave: (Ingredient) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(ingredient?.name.orEmpty()) }
    var quantity by rememberSaveable { mutableStateOf(ingredient?.quantity?.toPlainString() ?: "1") }
    var expiry by rememberSaveable { mutableStateOf(expiryDay(ingredient?.expiryDate)) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    val normalizedName = ingredientKey(name)
    val catalogItem = sampleIngredients.firstOrNull { ingredientKey(it.name) == normalizedName }
    val target = ingredient ?: catalogItem
    val unit = target?.unit.orEmpty()
    val parsedQuantity = parseShoppingQuantity(quantity)
    val expiryValue = expiryToUtc(expiry)
    val expiryValid = expiry.isBlank() || expiryValue != null
    val error = if (target == null) "Chọn nguyên liệu từ danh mục." else null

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
                placeholder = { Text(if (ingredient == null) "Tìm trong danh mục nguyên liệu" else "Tên nguyên liệu trong tủ") },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                readOnly = ingredient != null,
                isError = submitted && error != null,
                supportingText = { if (submitted && error != null) Text(error) },
            )
            if (ingredient == null && normalizedName.isNotEmpty() && catalogItem == null) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    sampleIngredients.filter { ingredientKey(it.name).contains(normalizedName) }.take(5).forEach { option ->
                        SuggestionChip(onClick = { name = option.name }, label = { Text(option.name) })
                    }
                }
            }
            target?.let { Text(it.category.label, style = MaterialTheme.typography.bodyMedium) }
            OutlinedTextField(
                value = quantity,
                onValueChange = { quantity = it },
                label = { Text("Số lượng") },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = submitted && parsedQuantity == null,
                supportingText = { if (submitted && parsedQuantity == null) Text("Nhập số lượng lớn hơn 0.") },
            )
            if (target != null) IngredientUnitPicker(unit, {}, options = listOf(unit))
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
                    if (target != null && parsedQuantity != null && expiryValid) {
                        onSave(target.copy(
                            id = ingredient?.id ?: UUID.randomUUID().toString(),
                            quantity = parsedQuantity,
                            expiryDate = expiryValue,
                        ))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
