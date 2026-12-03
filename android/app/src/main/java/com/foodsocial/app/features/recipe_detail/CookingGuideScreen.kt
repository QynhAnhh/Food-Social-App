package com.foodsocial.app.features.recipe_detail

import android.os.SystemClock
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.foodsocial.app.core.designsystem.*
import com.foodsocial.app.domain.model.Recipe
import kotlinx.coroutines.delay

@Composable
internal fun CookingGuideScreen(recipe: Recipe, onBack: () -> Unit, onShare: (() -> Unit)? = null, onSaveDraft: (() -> Unit)? = null) {
    var step by rememberSaveable(recipe.id) { mutableIntStateOf(0) }
    var completedSteps by rememberSaveable(recipe.id) { mutableIntStateOf(0) }
    val total = recipe.steps.size
    val finished = completedSteps == total
    if (total == 0) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            RecipeHeader("Hướng dẫn nấu", onBack)
            RecipeEmpty("Chưa có bước nấu", "Quay lại để xem nguyên liệu hoặc chọn món khác.")
        }
        return
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        RecipeHeader("Hướng dẫn nấu", onBack)
        Text(recipe.title, style = MaterialTheme.typography.titleLarge)
        RecipeImage(recipe, Modifier.widthIn(max = 220.dp).fillMaxWidth().aspectRatio(1.65f))
        Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = MaterialTheme.shapes.medium) {
            Text(
                "Thời gian dự kiến: ${recipe.minutes} phút",
                Modifier.fillMaxWidth().padding(12.dp),
                style = MaterialTheme.typography.titleSmall,
            )
        }
        LinearProgressIndicator(
            progress = { completedSteps.toFloat() / total },
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            "Đã hoàn thành $completedSteps/$total bước",
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.labelLarge,
        )
        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.large) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (finished) {
                    Text("Bạn đã nấu xong!", style = MaterialTheme.typography.titleLarge)
                    Text("Chúc bạn ngon miệng.")
                } else {
                    Text("Bước ${step + 1} / $total", style = MaterialTheme.typography.titleLarge)
                    Text(recipe.steps[step], style = MaterialTheme.typography.bodyLarge)
                    recipe.stepMedia[step]?.let { media ->
                        media.note?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
                        RecipeStepPhoto(media)
                        media.timerSeconds?.let { seconds -> key(step) { CookingTimer(seconds) } }
                    }
                }
            }
        }
        if (finished) {
            onShare?.let { CookMateButton("Chia sẻ công thức nấu ăn", it, Modifier.fillMaxWidth()) }
            onSaveDraft?.let {
                OutlinedButton(onClick = it, modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.small) { Text("Lưu nháp công thức") }
            }
            TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Về chi tiết món") }
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    shape = MaterialTheme.shapes.small,
                    onClick = { step-- },
                    enabled = step > 0,
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                ) { Text("Bước trước") }
                CookMateButton(
                    label = if (step == total - 1) "Hoàn thành" else "Bước tiếp theo",
                    onClick = {
                        completedSteps = maxOf(completedSteps, step + 1)
                        if (step < total - 1) step++
                    },
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.primary,
                    textColor = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }
    }
}

@Composable
private fun CookingTimer(durationSeconds: Int) {
    var deadline by rememberSaveable { mutableLongStateOf(0L) }
    var remaining by rememberSaveable { mutableIntStateOf(durationSeconds) }
    LaunchedEffect(deadline) {
        while (deadline != 0L) {
            remaining = ((deadline - SystemClock.elapsedRealtime() + 999L) / 1000L).coerceAtLeast(0L).toInt()
            if (remaining == 0) {
                deadline = 0L
                break
            }
            delay(250)
        }
    }
    Text(
        if (remaining == 0) "Hết giờ" else "Hẹn giờ: ${formatCookingTime(remaining)}",
        modifier = Modifier.semantics { if (remaining == 0) liveRegion = LiveRegionMode.Polite },
        style = MaterialTheme.typography.titleMedium,
    )
    TextButton(onClick = {
        if (deadline != 0L) deadline = 0L
        else {
            if (remaining == 0) remaining = durationSeconds
            deadline = SystemClock.elapsedRealtime() + remaining * 1000L
        }
    }) { Text(if (deadline != 0L) "Tạm dừng" else if (remaining == durationSeconds || remaining == 0) "Bắt đầu hẹn giờ" else "Tiếp tục hẹn giờ") }
    if (remaining != durationSeconds || deadline != 0L) {
        TextButton(onClick = { deadline = 0L; remaining = durationSeconds }) { Text("Đặt lại hẹn giờ") }
    }
}
