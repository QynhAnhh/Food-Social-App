package com.foodsocial.app.features.profile

import com.foodsocial.app.core.designsystem.IngredientThumbnail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.foodsocial.app.core.designsystem.CookMateButton
import com.foodsocial.app.core.designsystem.RecipeEmpty
import com.foodsocial.app.core.designsystem.RecipeHeader
import com.foodsocial.app.domain.model.ingredientKey

@Composable
internal fun AllergiesScreen(
    catalog: List<AllergyIngredient>,
    initialIds: List<Int>,
    onBack: () -> Unit,
    onSave: (List<Int>) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selected by rememberSaveable { mutableStateOf(ArrayList(initialIds)) }
    val matches = catalog.filter { ingredientKey(it.name).contains(ingredientKey(query.trim())) }

    Column(Modifier.fillMaxSize().imePadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        RecipeHeader("Dị ứng thực phẩm", onBack)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.Center) {
            Text(
                "Dữ liệu mẫu · Đã chọn ${selected.size}",
                modifier = Modifier.align(Alignment.CenterVertically),
                style = MaterialTheme.typography.bodyMedium,
            )
            if (selected.isNotEmpty()) {
                TextButton(onClick = { selected = arrayListOf() }) { Text("Bỏ chọn tất cả") }
            }
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Tìm nguyên liệu") },
            singleLine = true,
            shape = MaterialTheme.shapes.small,
        )
        LazyColumn(Modifier.weight(1f)) {
            if (matches.isEmpty()) {
                item { RecipeEmpty("Không tìm thấy nguyên liệu", "Thử tên nguyên liệu khác.") }
            }
            items(matches, key = { it.id }) { item ->
                val checked = item.id in selected
                ListItem(
                    modifier = Modifier.toggleable(checked, role = Role.Checkbox, onValueChange = { value ->
                        selected = ArrayList(if (value) selected + item.id else selected - item.id)
                    }),
                    headlineContent = { Text(item.name) },
                    leadingContent = {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked, onCheckedChange = null)
                            IngredientThumbnail(item.name, Modifier.size(36.dp), item.id)
                        }
                    },
                )
            }
        }
        CookMateButton("Lưu dị ứng", { onSave(selected.sorted()) }, Modifier.fillMaxWidth())
    }
}
