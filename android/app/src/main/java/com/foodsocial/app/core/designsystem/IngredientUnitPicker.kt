package com.foodsocial.app.core.designsystem

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

internal val ingredientUnits = listOf(
    "g", "kg", "mg", "ml", "l", "gói", "túi", "hộp", "lon", "chai", "lọ",
    "quả", "trái", "củ", "cây", "bó", "lá", "thìa cà phê", "thìa canh", "nhúm",
    "cái", "miếng", "lát", "tép", "con",
)

@Composable
internal fun IngredientUnitPicker(
    unit: String,
    onSelect: (String) -> Unit,
    allowBlank: Boolean = false,
    options: List<String> = ingredientUnits,
    error: Boolean = false,
) {
    val units = (listOfNotNull("".takeIf { allowBlank }) + options +
        listOfNotNull(unit.takeIf { it.isNotBlank() })).distinct()
    IngredientDropdown("Đơn vị", unit, units, ::unitLabel, onSelect, error)
}

private fun unitLabel(value: String) = when (value) {
    "" -> "Không ghi đơn vị"
    "l" -> "Lít (l)"
    else -> value
}

@Composable
internal fun <T> IngredientDropdown(
    title: String,
    selected: T,
    options: List<T>,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    error: Boolean = false,
) {
    var expanded by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth()) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val menuWidth = maxWidth
            OutlinedButton(
                onClick = { expanded = true },
                enabled = options.isNotEmpty(),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("$title: ${label(selected)} ▾") }
            DropdownMenu(expanded, { expanded = false }, Modifier.width(menuWidth).heightIn(max = 280.dp)) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                label(option) + if (option == selected) " · Đang chọn" else "",
                                color = if (option == selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface,
                            )
                        },
                        onClick = {
                            expanded = false
                            onSelect(option)
                        },
                    )
                }
            }
        }
        if (error) Text("Vui lòng chọn ${title.lowercase()}.",
            color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }
}
