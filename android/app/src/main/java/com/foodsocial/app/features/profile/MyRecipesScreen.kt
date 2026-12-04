package com.foodsocial.app.features.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import com.foodsocial.app.core.designsystem.*
import com.foodsocial.app.domain.model.Recipe
import com.foodsocial.app.domain.model.RecipeStatus

@Composable
internal fun MyRecipesScreen(
    recipes: List<Recipe>,
    favorites: Set<String>,
    onBack: () -> Unit,
    onCreate: () -> Unit,
    onOpen: (Recipe) -> Unit,
    onToggle: (Recipe) -> Unit,
    onEdit: ((Recipe) -> Unit)? = null,
    onDelete: ((Recipe) -> Unit)? = null,
) {
    var pendingDelete by rememberSaveable { mutableStateOf<String?>(null) }
    RecipeGrid(
        recipes, favorites, onOpen, onToggle,
        header = {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    RecipeHeader("Công thức của tôi", onBack)
                    OutlinedButton(shape = MaterialTheme.shapes.small, onClick = onCreate) { Text("Tạo công thức mới") }
                }
            }
        },
        actions = { recipe ->
            Column {
                when (recipe.effectiveStatus) {
                    RecipeStatus.HIDDEN -> Text(
                        "HIDDEN · Bị Admin ẩn (khóa chỉnh sửa)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                    RecipeStatus.DRAFT -> Text(
                        "DRAFT · Bản nháp",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    RecipeStatus.PUBLISHED -> Unit
                }
                if (onEdit != null && onDelete != null) {
                    val lockedByAdmin = recipe.effectiveStatus == RecipeStatus.HIDDEN
                    FlowRow {
                        TextButton(onClick = { onEdit(recipe) }, enabled = !lockedByAdmin) { Text("Sửa") }
                        TextButton(onClick = { pendingDelete = recipe.id }) { Text("Xóa") }
                    }
                }
            }
        },
        empty = { RecipeEmpty("Chưa có công thức cá nhân", "Lưu một công thức để xem lại ở đây.") },
    )
    recipes.firstOrNull { it.id == pendingDelete }?.let { recipe ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            shape = MaterialTheme.shapes.medium,
            title = { Text("Xóa công thức?") },
            text = { Text("Xóa ${recipe.title} khỏi danh sách công thức trên thiết bị.") },
            confirmButton = {
                TextButton(onClick = {
                    pendingDelete = null
                    onDelete?.invoke(recipe)
                }) { Text("Xác nhận xóa") }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Hủy") } },
        )
    }
}
