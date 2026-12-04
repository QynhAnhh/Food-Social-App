package com.foodsocial.app.features.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import com.foodsocial.app.core.designsystem.RecipeHeader
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

@Composable
internal fun ProfileScreen(
    guest: Boolean,
    onBack: () -> Unit,
    allergyCount: Int,
    favoriteCount: Int,
    recipeCount: Int,
    unreadCount: Int,
    onRecipes: () -> Unit,
    onFavorites: () -> Unit,
    onNotifications: () -> Unit,
    onSettings: () -> Unit,
    onAllergies: () -> Unit,
    onLogin: () -> Unit,
) {
    var showingCredits by rememberSaveable { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RecipeHeader("Hồ sơ", onBack)
        Column {
            ProfileLink(Icons.AutoMirrored.Rounded.MenuBook, "Công thức của tôi", "$recipeCount công thức", onRecipes)
            HorizontalDivider()
            ProfileLink(Icons.Rounded.FavoriteBorder, "Món yêu thích", "$favoriteCount món đã lưu", onFavorites)
            HorizontalDivider()
            ProfileLink(Icons.Rounded.NotificationsNone, "Thông báo", if (unreadCount == 0) "Đã đọc tất cả" else "$unreadCount chưa đọc", onNotifications)
            HorizontalDivider()
            ProfileLink(Icons.Rounded.VerifiedUser, "Dị ứng thực phẩm", "$allergyCount nguyên liệu đã chọn", onAllergies)
            HorizontalDivider()
            ProfileLink(Icons.Rounded.Settings, "Cài đặt", "Giao diện và phiên sử dụng", onSettings)
        }
        if (guest) OutlinedButton(shape = MaterialTheme.shapes.small, onClick = onLogin) { Text("Đăng nhập mẫu") }
        TextButton(onClick = { showingCredits = true }) { Text("Nguồn ảnh mẫu") }
    }
    if (showingCredits) SamplePhotoCredits(onDismiss = { showingCredits = false })
}

@Composable
private fun ProfileLink(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(role = Role.Button, onClick = onClick),
        leadingContent = { Icon(icon, null, tint = MaterialTheme.colorScheme.primary) },
        headlineContent = { Text(title, style = MaterialTheme.typography.titleMedium) },
        supportingContent = { Text(subtitle) },
        trailingContent = { Text("›") },
    )
}
