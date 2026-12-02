package com.foodsocial.app.features.feed

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.foodsocial.app.core.designsystem.RecipeHeader
import com.foodsocial.app.domain.model.Recipe
import com.foodsocial.app.domain.model.RecipeCategory
import com.foodsocial.app.domain.model.CatalogRecipeCategory

@Composable
internal fun RecipeCategoriesScreen(
    recipes: List<Recipe>,
    onBack: () -> Unit,
    onCategory: (RecipeCategory) -> Unit,
    onCatalogCategory: (CatalogRecipeCategory) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item { RecipeHeader("Danh mục món ăn", onBack) }
        item { Text("Nhóm danh mục", style = MaterialTheme.typography.titleMedium) }
        items(CatalogRecipeCategory.entries, key = { it.slug }) { category ->
            CategoryCard(category.label, recipes.count { it.catalogCategory == category }) { onCatalogCategory(category) }
        }
        item { Text("Theo loại món", style = MaterialTheme.typography.titleMedium) }
        items(RecipeCategory.entries, key = { it.name }) { category ->
            CategoryCard(category.label, recipes.count { it.category == category }) { onCategory(category) }
        }
    }
}

@Composable
private fun CategoryCard(label: String, count: Int, onClick: () -> Unit) {
    Card(onClick = onClick, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
        ListItem(
            headlineContent = { Text(label) },
            supportingContent = { Text("$count công thức") },
            trailingContent = { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, Modifier.size(24.dp)) },
            colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        )
    }
}
