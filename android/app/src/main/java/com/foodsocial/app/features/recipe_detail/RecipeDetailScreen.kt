package com.foodsocial.app.features.recipe_detail

import com.foodsocial.app.core.designsystem.IngredientThumbnail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import java.util.Locale

@Composable
internal fun RecipeDetailScreen(
    recipe: Recipe,
    saved: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onStartCooking: () -> Unit,
    onShopping: () -> Unit,
    onOpenAuthor: (() -> Unit)? = null,
    feedback: @Composable () -> Unit,
) {
    RecipeOverview(
        recipe = recipe,
        title = "Chi tiết món ăn",
        onBack = onBack,
        favorite = { FavoriteButton(recipe, saved, onToggleFavorite) },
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
        OutlinedButton(shape = MaterialTheme.shapes.small, onClick = onShopping, modifier = Modifier.fillMaxWidth()) {
            Text("Thêm nguyên liệu còn thiếu vào danh sách mua sắm")
        }
        feedback()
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
                "${recipe.minutes} phút · ${recipe.servings} khẩu phần" + recipe.difficulty?.let { " · ${it.label}" }.orEmpty(),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
            )
            favorite()
        }
        recipe.kcal?.let { kcal ->
            Text(
                "Tổng: $kcal kcal",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium,
            )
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
            IngredientRow(
                "Nguyên liệu", "Định lượng",
                if (recipe.ingredients.any { it.kcal != null }) "kcal" else null,
                header = true,
            )
            recipe.ingredients.forEach { ingredient ->
                IngredientRow(ingredient.name, ingredient.amount, ingredient.kcal?.toString(), catalogId = ingredient.catalogId)
                ingredient.note?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            }
        }
    }
}

internal fun formatCookingTime(seconds: Int): String =
    String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60)

@Composable
private fun IngredientRow(name: String, amount: String, kcal: String?, header: Boolean = false, catalogId: Int? = null) {
    val style = if (header) MaterialTheme.typography.labelLarge else MaterialTheme.typography.bodyMedium
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.weight(1.2f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (!header) IngredientThumbnail(name, Modifier.size(24.dp), catalogId)
            Text(name, style = style)
        }
        Text(amount, Modifier.weight(1f), style = style)
        if (kcal != null) Text(kcal, Modifier.weight(0.5f), style = style, textAlign = TextAlign.End)
    }
}

@Composable
internal fun RecipeStepPhoto(media: RecipeStepMedia) {
    val photo by rememberLocalPhoto(media.localPhotoUri)
    val modifier = Modifier.fillMaxWidth().heightIn(max = 160.dp)
    photo?.let {
        Image(it, "Ảnh bước nấu", modifier.clip(MaterialTheme.shapes.medium), contentScale = ContentScale.Fit)
    } ?: media.image?.let { CookMateArtwork(it, modifier) }
}
