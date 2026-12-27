package com.sosauce.cinnamon.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.core.ui.UiElementStyle

data class UiCustomizationTarget(
    val id: String,
    val title: Int,
    val defaultStyle: UiElementStyle
)

val uiCustomizationTargets = listOf(
    UiCustomizationTarget("settings_header", R.string.customize_settings_header, UiElementStyle(cornerRadiusDp = 24f, spacingDp = 16f)),
    UiCustomizationTarget("settings_cards", R.string.customize_settings_cards, UiElementStyle(cornerRadiusDp = 24f, spacingDp = 16f)),
    UiCustomizationTarget("badges", R.string.customize_badges, UiElementStyle(cornerRadiusDp = 32f, spacingDp = 8f, sizeScale = 1f)),
    UiCustomizationTarget("buttons", R.string.customize_buttons, UiElementStyle(cornerRadiusDp = 28f, spacingDp = 8f, sizeScale = 1f)),
    UiCustomizationTarget("dialpad_keys", R.string.customize_dialpad_keys, UiElementStyle(cornerRadiusDp = 50f, spacingDp = 5f, sizeScale = 1f)),
    UiCustomizationTarget("contact_rows", R.string.customize_contact_rows, UiElementStyle(cornerRadiusDp = 24f, spacingDp = 12f, sizeScale = 1f)),
    UiCustomizationTarget("text", R.string.customize_text, UiElementStyle(textScale = 1f)),
    UiCustomizationTarget("icons", R.string.customize_icons, UiElementStyle(sizeScale = 1f))
)

@Composable
fun UiCustomizationEditorDialog(
    initialElement: String,
    initialStyle: UiElementStyle,
    styles: Map<String, UiElementStyle>,
    onDismiss: () -> Unit,
    onSave: (Map<String, UiElementStyle>) -> Unit,
    onResetElement: (Map<String, UiElementStyle>) -> Unit
) {
    var selectedId by remember { mutableStateOf(initialElement) }
    var style by remember(initialElement, initialStyle) { mutableStateOf(initialStyle) }
    var editedStyles by remember(initialElement, styles) { mutableStateOf(styles) }
    var showTargets by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(false) }
    val target = uiCustomizationTargets.first { it.id == selectedId }

    if (showColorPicker) {
        ColorPickerDialog(
            initialColor = style.colorHex.toColorOr(MaterialTheme.colorScheme.primary),
            onDismissRequest = { showColorPicker = false },
            onSave = { color ->
                style = style.copy(colorHex = color.toHexString())
                showColorPicker = false
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.ui_customization_editor)) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showTargets = true },
                    modifier = Modifier.fillMaxWidth(),
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text(stringResource(target.title))
                }
                DropdownMenu(
                    expanded = showTargets,
                    onDismissRequest = { showTargets = false }
                ) {
                    uiCustomizationTargets.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(stringResource(item.title)) },
                            onClick = {
                                editedStyles = editedStyles.updateEditedStyle(selectedId, style)
                                selectedId = item.id
                                style = editedStyles[item.id] ?: item.defaultStyle
                                showTargets = false
                            }
                        )
                    }
                }
                OutlinedButton(
                    onClick = { showColorPicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = style.colorHex ?: stringResource(R.string.use_theme_color),
                        color = style.colorHex.toColorOrNull() ?: MaterialTheme.colorScheme.onSurface
                    )
                }
                EditorSlider(
                    label = stringResource(R.string.corner_radius),
                    value = style.cornerRadiusDp,
                    valueRange = 0f..64f,
                    onValueChange = { style = style.copy(cornerRadiusDp = it) }
                )
                EditorSlider(
                    label = stringResource(R.string.spacing_padding),
                    value = style.spacingDp,
                    valueRange = 0f..48f,
                    onValueChange = { style = style.copy(spacingDp = it) }
                )
                EditorSlider(
                    label = stringResource(R.string.element_size),
                    value = style.sizeScale,
                    valueRange = 0.5f..2f,
                    onValueChange = { style = style.copy(sizeScale = it) }
                )
                EditorSlider(
                    label = stringResource(R.string.text_size),
                    value = style.textScale,
                    valueRange = 0.5f..2f,
                    onValueChange = { style = style.copy(textScale = it) }
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.bold_text))
                    Switch(
                        checked = style.boldText,
                        onCheckedChange = { style = style.copy(boldText = it) }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(editedStyles.updateEditedStyle(selectedId, style))
                },
                shapes = ButtonDefaults.shapes()
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            Row {
                TextButton(
                    onClick = {
                        editedStyles = editedStyles - selectedId
                        onResetElement(editedStyles)
                        style = target.defaultStyle
                    },
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text(stringResource(R.string.reset_element))
                }

                private fun Map<String, UiElementStyle>.updateEditedStyle(
                    element: String,
                    style: UiElementStyle
                ): Map<String, UiElementStyle> {
                    val defaultStyle = uiCustomizationTargets.first { it.id == element }.defaultStyle
                    return if (style == defaultStyle) this - element else this + (element to style)
                }
                TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
                    Text(stringResource(R.string.cancel))
                }
            }
        }
    )
}

@Composable
private fun EditorSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column {
        Text("$label: ${"%.1f".format(value)}")
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange
        )
    }
}

private fun String?.toColorOr(default: Color): Color = toColorOrNull() ?: default

private fun String?.toColorOrNull(): Color? {
    val value = this ?: return null
    val hex = value.removePrefix("#")
    if (hex.length !in setOf(6, 8) || hex.any { it.digitToIntOrNull(16) == null }) return null
    return runCatching { Color(android.graphics.Color.parseColor("#$hex")) }.getOrNull()
}

private fun Color.toHexString(): String =
    "#${toArgb().toUInt().toString(16).padStart(8, '0')}"
