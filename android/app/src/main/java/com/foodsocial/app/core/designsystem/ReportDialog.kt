package com.foodsocial.app.core.designsystem

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

internal enum class ReportReasonOption(val code: String, val label: String) {
    INAPPROPRIATE_CONTENT("INAPPROPRIATE_CONTENT", "Nội dung phản cảm / không phù hợp"),
    SPAM("SPAM", "Spam / quảng cáo lừa đảo"),
    HARASSMENT("HARASSMENT", "Quấy rối / ngôn từ xúc phạm"),
    FALSE_INFORMATION("FALSE_INFORMATION", "Thông tin sai lệch / nguy hại"),
    COPYRIGHT("COPYRIGHT", "Vi phạm bản quyền"),
    OTHER("OTHER", "Lý do khác"),
}

@Composable
internal fun ReportDialog(
    title: String,
    onDismiss: () -> Unit,
    onSubmit: (reasonCode: String, details: String) -> Unit,
) {
    var selected by remember { mutableStateOf(ReportReasonOption.INAPPROPRIATE_CONTENT) }
    var details by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Chọn lý do báo cáo:", style = MaterialTheme.typography.labelLarge)
                ReportReasonOption.entries.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = selected == option,
                                role = Role.RadioButton,
                                onClick = { selected = option },
                            )
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selected == option, onClick = null)
                        Spacer(Modifier.width(8.dp))
                        Text(option.label, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it.take(500) },
                    label = { Text("Mô tả thêm (không bắt buộc)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    shape = MaterialTheme.shapes.small,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSubmit(selected.code, details.trim()) }) {
                Text("Gửi báo cáo", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        },
    )
}
