package com.foodsocial.app.features.recipe_creation

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.foodsocial.app.core.designsystem.CookMateButton
import com.foodsocial.app.core.network.isValidRemoteImageUrl
import com.foodsocial.app.domain.model.Recipe
import com.foodsocial.app.features.recipe_detail.RecipeOverview

@Composable
internal fun RecipePreviewScreen(
    recipe: Recipe,
    onBack: () -> Unit,
    editMode: Boolean = false,
    onSave: () -> Unit,
    onSaveDraft: (() -> Unit)? = null,
) {
    val hasCover = !recipe.localPhotoUri.isNullOrBlank() || isValidRemoteImageUrl(recipe.thumbnailUrl) || recipe.image != null
    RecipeOverview(recipe, "Xem trước công thức", onBack) {
        if (!hasCover) {
            Text(
                "Cần có ảnh bìa để đăng công khai (PUBLISHED). Bạn vẫn có thể lưu bản nháp (DRAFT).",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        CookMateButton(
            if (editMode) "Lưu & Công khai (PUBLISHED)" else "Đăng công khai (PUBLISHED)",
            onSave,
            Modifier.fillMaxWidth(),
            enabled = hasCover,
        )
        if (onSaveDraft != null) {
            OutlinedButton(
                onClick = onSaveDraft,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
            ) { Text("Lưu bản nháp (DRAFT)") }
        }
    }
}
