package com.foodsocial.app.features.recipe_detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.foodsocial.app.core.firebase.RealtimeFavoritesManager
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.foodsocial.app.core.designsystem.*
import com.foodsocial.app.domain.model.Recipe
import com.foodsocial.app.domain.model.RecipeStepMedia
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.runtime.getValue
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import com.foodsocial.app.core.media.rememberLocalPhoto
import com.foodsocial.app.core.media.rememberRemoteRecipePhoto
import java.util.Locale

@Composable
internal fun RecipeDetailScreen(
    recipe: Recipe,
    saved: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onStartCooking: () -> Unit,
    onShopping: (servingsMultiplier: Double) -> Unit,
    onOpenAuthor: (() -> Unit)? = null,
    onReportRecipe: ((reasonCode: String, details: String) -> Unit)? = null,
    feedback: @Composable () -> Unit,
) {
    val liveFavoritesCount by remember(recipe.id) {
        RealtimeFavoritesManager.observeFavoritesCount(recipe.id)
    }.collectAsState(initial = null)
    var showServingsDialog by remember { mutableStateOf(false) }
    var selectedMultiplier by remember { mutableDoubleStateOf(1.0) }
    var showReportDialog by remember { mutableStateOf(false) }

    RecipeOverview(
        recipe = recipe,
        title = "Chi tiết món ăn",
        onBack = onBack,
        favorite = {
            FavoriteButtonWithCount(
                recipe = recipe,
                saved = saved,
                liveFavoritesCount = liveFavoritesCount,
                onToggle = onToggleFavorite,
            )
        },
        showDetailsShortcut = true,
        onOpenAuthor = onOpenAuthor,
    ) {
        CookMateButton(
            "Bắt đầu nấu",
            onStartCooking,
            Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primary,
            textColor = MaterialTheme.colorScheme.onPrimary,
        )
        OutlinedButton(
            shape = MaterialTheme.shapes.small,
            onClick = { showServingsDialog = true },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Thêm nguyên liệu vào danh sách mua sắm")
        }
        if (onReportRecipe != null) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { showReportDialog = true }) {
                    Text("Báo cáo công thức", color = MaterialTheme.colorScheme.error)
                }
            }
        }
        feedback()
    }

    if (showServingsDialog) {
        val options = listOf(0.5, 1.0, 1.5, 2.0, 3.0)
        AlertDialog(
            onDismissRequest = { showServingsDialog = false },
            title = { Text("Chọn hệ số khẩu phần") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Công thức gốc: ${recipe.servings} khẩu phần. Chọn mức nhân định lượng để cộng dồn vào giỏ đi chợ:",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        options.forEach { mult ->
                            val label = if (mult % 1.0 == 0.0) "${mult.toInt()}x (${(recipe.servings * mult).toInt()} phần)"
                                        else "${mult}x"
                            FilterChip(
                                selected = selectedMultiplier == mult,
                                onClick = { selectedMultiplier = mult },
                                label = { Text(label) },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showServingsDialog = false
                    onShopping(selectedMultiplier)
                }) { Text("Thêm vào giỏ") }
            },
            dismissButton = {
                TextButton(onClick = { showServingsDialog = false }) { Text("Hủy") }
            },
        )
    }

    if (showReportDialog && onReportRecipe != null) {
        ReportDialog(
            title = "Báo cáo công thức",
            onDismiss = { showReportDialog = false },
            onSubmit = { reason, details ->
                showReportDialog = false
                onReportRecipe(reason, details)
            },
        )
    }
}

@Composable
internal fun RecipeOverview(
    recipe: Recipe,
    title: String,
    onBack: () -> Unit,
    favorite: @Composable () -> Unit = {},
    showDetailsShortcut: Boolean = false,
    onOpenAuthor: (() -> Unit)? = null,
    actions: @Composable () -> Unit,
) {
    val ingredientAnchor = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    Column(
        Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RecipeHeader(title, onBack)
        RecipeImage(recipe, Modifier.fillMaxWidth().heightIn(max = 320.dp).aspectRatio(1.85f))
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(
                recipe.title,
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge,
            )
        }
        Text(recipe.author, modifier = onOpenAuthor?.let { Modifier.clickable(onClick = it) } ?: Modifier, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (recipe.description.isNotBlank()) Text(recipe.description, style = MaterialTheme.typography.bodyMedium)
        if (recipe.dietaryRegimes.isNotEmpty()) {
            Text(recipe.dietaryRegimes.joinToString(" · ") { it.label }, style = MaterialTheme.typography.labelLarge)
        }
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "${recipe.minutes} phút · ${recipe.servings} khẩu phần",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
            )
            favorite()
        }
        if (showDetailsShortcut) {
            OutlinedButton(
                onClick = { scope.launch { ingredientAnchor.bringIntoView() } },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
            ) { Text("Chi tiết công thức") }
        }
        IngredientTable(recipe, Modifier.bringIntoViewRequester(ingredientAnchor))
        Text("Các bước nấu", style = MaterialTheme.typography.titleLarge)
        recipe.steps.forEachIndexed { index, step ->
            Text("${index + 1}. $step", style = MaterialTheme.typography.bodyMedium)
            recipe.stepMedia[index]?.let { media ->
                media.note?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                RecipeStepPhoto(media)
                media.timerSeconds?.let { Text("Hẹn giờ: ${formatCookingTime(it)}", style = MaterialTheme.typography.labelMedium) }
            }
        }
        actions()
    }
}

@Composable
private fun IngredientTable(recipe: Recipe, modifier: Modifier) {
    Surface(modifier = modifier, color = MaterialTheme.colorScheme.surfaceContainer, shape = MaterialTheme.shapes.medium) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            IngredientRow("Nguyên liệu", "Định lượng", header = true)
            recipe.ingredients.forEach { ingredient ->
                IngredientRow(ingredient.name, ingredient.amount)
                ingredient.note?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            }
        }
    }
}

internal fun formatCookingTime(seconds: Int): String =
    String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60)

@Composable
private fun IngredientRow(name: String, amount: String, header: Boolean = false) {
    val style = if (header) MaterialTheme.typography.labelLarge else MaterialTheme.typography.bodyMedium
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(name, Modifier.weight(1.4f), style = style)
        Text(amount, Modifier.weight(1f), style = style, textAlign = TextAlign.End)
    }
}

@Composable
internal fun RecipeStepPhoto(media: RecipeStepMedia) {
    val localPhoto by rememberLocalPhoto(media.localPhotoUri)
    val remotePhoto by rememberRemoteRecipePhoto(media.imageUrl.takeIf { localPhoto == null })
    val photo = localPhoto ?: remotePhoto
    val modifier = Modifier.fillMaxWidth().heightIn(max = 160.dp)
    photo?.let {
        Image(it, "Ảnh bước nấu", modifier.clip(MaterialTheme.shapes.medium), contentScale = ContentScale.Fit)
    } ?: media.image?.let { CookMateArtwork(it, modifier) }
}
