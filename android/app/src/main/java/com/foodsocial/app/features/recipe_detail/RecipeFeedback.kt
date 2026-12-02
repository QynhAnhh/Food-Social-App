package com.foodsocial.app.features.recipe_detail

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.foodsocial.app.core.designsystem.CookMateButton
import com.foodsocial.app.domain.model.Recipe
import com.foodsocial.app.features.profile.ProfileAvatar
import com.foodsocial.app.features.profile.SampleAvatar
import java.text.DateFormat
import java.util.Date

@Composable
internal fun RecipeFeedback(
    recipe: Recipe,
    account: String?,
    displayName: String?,
    avatar: SampleAvatar,
    avatarUri: String?,
    interactions: RecipeInteractions,
) {
    val ownReview = account?.let { interactions.review(recipe.id, it) }
    var stars by rememberSaveable(recipe.id, account) { mutableIntStateOf(ownReview?.stars ?: 0) }
    var comment by rememberSaveable(recipe.id, account) { mutableStateOf(ownReview?.comment.orEmpty()) }
    val reviews = interactions.reviewsFor(recipe.id)
    HorizontalDivider()
    Text("Đánh giá", style = MaterialTheme.typography.titleLarge)
    Text(recipe.rating?.let { "$it / 5 sao · ${recipe.ratingCount} lượt đánh giá" } ?: "Chưa có đánh giá · 0 lượt")
    if (account != null) {
        Row {
            (1..5).forEach { score ->
                IconButton(onClick = { stars = score }, modifier = Modifier.semantics { selected = stars == score }) {
                    Icon(Icons.Rounded.Star, "$score sao", Modifier.size(24.dp),
                        tint = if (score <= stars) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                }
            }
        }
        OutlinedTextField(
            comment, { comment = it.take(1000) }, Modifier.fillMaxWidth(),
            label = { Text("Nhận xét (không bắt buộc)") }, shape = MaterialTheme.shapes.small, minLines = 2,
        )
        CookMateButton(
            if (ownReview == null) "Gửi đánh giá" else "Cập nhật đánh giá",
            { interactions.submitReview(recipe.id, account, stars, comment) }, enabled = stars in 1..5,
        )
    } else Text("Đăng nhập để đánh giá và nhận xét.")
    HorizontalDivider()
    Text("Đánh giá cộng đồng", style = MaterialTheme.typography.titleLarge)
    if (reviews.isEmpty()) Text("Chưa có đánh giá trong phiên")
    reviews.forEach { item ->
        key(item.account) {
            val own = item.account == account
            Card(shape = MaterialTheme.shapes.medium) {
                Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProfileAvatar(if (own) avatar else SampleAvatar.Chef, avatarUri.takeIf { own }, size = 40.dp)
                    Column(Modifier.weight(1f)) {
                        Text(if (own) displayName ?: item.account else item.account, style = MaterialTheme.typography.titleSmall)
                        Text(DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(item.createdAt)),
                            style = MaterialTheme.typography.bodySmall)
                        Text("${item.stars} / 5 sao")
                        item.comment?.let { Text(it) }
                    }
                }
            }
        }
    }
}
