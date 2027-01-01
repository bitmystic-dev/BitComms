@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.sosauce.cinnamon.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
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
    UiCustomizationTarget("screen_background", R.string.customize_background, UiElementStyle(colorHex = null)),
    UiCustomizationTarget("settings_header", R.string.customize_settings_header, UiElementStyle(cornerRadiusDp = 24f, spacingDp = 16f)),
    UiCustomizationTarget("settings_cards", R.string.customize_settings_cards, UiElementStyle(cornerRadiusDp = 24f, spacingDp = 16f)),
    UiCustomizationTarget("badges", R.string.customize_badges, UiElementStyle(cornerRadiusDp = 32f, spacingDp = 8f, sizeScale = 1f)),
    UiCustomizationTarget("buttons", R.string.customize_buttons, UiElementStyle(cornerRadiusDp = 28f, spacingDp = 8f, sizeScale = 1f)),
    UiCustomizationTarget("search_bar", R.string.customize_search_bar, UiElementStyle(cornerRadiusDp = 28f, spacingDp = 12f)),
    UiCustomizationTarget("messages_tab", R.string.messages, UiElementStyle(cornerRadiusDp = 24f, spacingDp = 8f)),
    UiCustomizationTarget("calls_tab", R.string.calls, UiElementStyle(cornerRadiusDp = 24f, spacingDp = 8f)),
    UiCustomizationTarget("contacts_tab", R.string.contacts, UiElementStyle(cornerRadiusDp = 24f, spacingDp = 8f)),
    UiCustomizationTarget("message_bubbles", R.string.customize_message_bubbles, UiElementStyle(cornerRadiusDp = 22f, spacingDp = 8f)),
    UiCustomizationTarget("call_rows", R.string.customize_call_rows, UiElementStyle(cornerRadiusDp = 24f, spacingDp = 12f)),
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
    onSave: (Map<String, UiElementStyle>) -> Unit
) {
    var selectedId by remember { mutableStateOf(initialElement) }
    var style by remember(initialElement, initialStyle) { mutableStateOf(initialStyle) }
    var editedStyles by remember(initialElement, styles) { mutableStateOf(styles) }
    var showColorPicker by remember { mutableStateOf(false) }
    val target = uiCustomizationTargets.first { it.id == selectedId }
    val previewStyles = editedStyles.updateEditedStyle(selectedId, style)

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
                MockUiCanvas(
                    styles = previewStyles,
                    selectedId = selectedId,
                    onSelect = { id ->
                        editedStyles = previewStyles
                        selectedId = id
                        style = previewStyles[id] ?: uiCustomizationTargets.first { it.id == id }.defaultStyle
                    }
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.element_visible))
                    Switch(
                        checked = style.visible,
                        onCheckedChange = { style = style.copy(visible = it) }
                    )
                }
                Text(stringResource(target.title), style = MaterialTheme.typography.titleMedium)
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
                        style = target.defaultStyle
                    },
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text(stringResource(R.string.reset_element))
                }
                TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
                    Text(stringResource(R.string.cancel))
                }
            }
        }
    )
}

@Composable
private fun MockUiCanvas(
    styles: Map<String, UiElementStyle>,
    selectedId: String,
    onSelect: (String) -> Unit
) {
    val screen = styles["screen_background"] ?: uiCustomizationTargets.first().defaultStyle
    val surfaceColor = screen.colorOrNull() ?: MaterialTheme.colorScheme.surface

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect("screen_background") },
        color = surfaceColor,
        shape = RoundedCornerShape(screen.cornerRadiusDp.dp)
    ) {
        Column(
            modifier = Modifier.padding(screen.spacingDp.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CanvasPart("settings_header", selectedId, styles, onSelect) {
                Row(
                    Modifier.fillMaxWidth().padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("BitComms", style = MaterialTheme.typography.titleMedium)
                    Text("v1.1.2")
                }
            }
            CanvasPart("search_bar", selectedId, styles, onSelect) {
                Text(
                    stringResource(R.string.search),
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            CanvasPart("badges", selectedId, styles, onSelect) {
                Row(
                    Modifier.fillMaxWidth().padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    InlineCanvasPart(
                        "messages_tab",
                        stringResource(R.string.messages),
                        selectedId,
                        styles,
                        onSelect
                    )
                    InlineCanvasPart("calls_tab", stringResource(R.string.calls), selectedId, styles, onSelect)
                    InlineCanvasPart(
                        "contacts_tab",
                        stringResource(R.string.contacts),
                        selectedId,
                        styles,
                        onSelect
                    )
                }
            }
            CanvasPart("message_bubbles", selectedId, styles, onSelect) {
                Column(Modifier.fillMaxWidth().padding(8.dp)) {
                    Text(
                        "Hey! How are you?",
                        modifier = Modifier.padding(6.dp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "Doing great, thanks!",
                        modifier = Modifier.align(Alignment.End).padding(6.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            CanvasPart("call_rows", selectedId, styles, onSelect) {
                Text(
                    stringResource(R.string.call) + "  •  Alex",
                    modifier = Modifier.fillMaxWidth().padding(10.dp)
                )
            }
            CanvasPart("contact_rows", selectedId, styles, onSelect) {
                Text(
                    stringResource(R.string.contacts) + "  •  Alex Morgan",
                    modifier = Modifier.fillMaxWidth().padding(10.dp)
                )
            }
            CanvasPart("buttons", selectedId, styles, onSelect) {
                Text(
                    stringResource(R.string.save),
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            CanvasPart("text", selectedId, styles, onSelect) {
                Text(
                    stringResource(R.string.customize_text),
                    modifier = Modifier.fillMaxWidth().padding(8.dp)
                )
            }
            CanvasPart("dialpad_keys", selectedId, styles, onSelect) {
                Row(
                    Modifier.fillMaxWidth().padding(6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf("1", "2", "3").forEach { digit ->
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = CircleShape,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) { Text(digit) }
                        }
                    }
                }
            }
            CanvasPart("icons", selectedId, styles, onSelect) {
                Text(
                    "●  ◉  ◆",
                    modifier = Modifier.padding(8.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(
                Modifier
                    .fillMaxWidth()
                    .size(6.dp)
                    .clickable { onSelect("screen_background") }
            )
        }
    }
}

@Composable
private fun CanvasPart(
    id: String,
    selectedId: String,
    styles: Map<String, UiElementStyle>,
    onSelect: (String) -> Unit,
    content: @Composable () -> Unit
) {
    val style = styles[id] ?: uiCustomizationTargets.first { it.id == id }.defaultStyle
    if (!style.visible) return
    val color = style.colorOrNull() ?: MaterialTheme.colorScheme.surfaceContainerHigh
    val shape: Shape = if (id == "badges") {
        if (style.cornerRadiusDp >= 32f) MaterialShapes.Cookie9Sided.toShape() else CircleShape
    } else RoundedCornerShape(style.cornerRadiusDp.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = style.sizeScale
                scaleY = style.sizeScale
            }
            .clickable { onSelect(id) },
        color = color,
        contentColor = contentColorFor(color),
        border = if (selectedId == id) {
            androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else null,
        shape = shape
    ) {
        CompositionLocalProvider(
            LocalTextStyle provides MaterialTheme.typography.bodyMedium.copy(
                fontSize = MaterialTheme.typography.bodyMedium.fontSize * style.textScale,
                fontWeight = if (style.boldText) FontWeight.Bold else MaterialTheme.typography.bodyMedium.fontWeight
            )
        ) {
            Box(Modifier.padding(style.spacingDp.dp)) { content() }
        }
    }
}

@Composable
private fun InlineCanvasPart(
    id: String,
    label: String,
    selectedId: String,
    styles: Map<String, UiElementStyle>,
    onSelect: (String) -> Unit
) {
    val style = styles[id] ?: uiCustomizationTargets.first { it.id == id }.defaultStyle
    if (!style.visible) return
    val color = style.colorOrNull() ?: MaterialTheme.colorScheme.secondaryContainer
    Surface(
        modifier = Modifier
            .graphicsLayer {
                scaleX = style.sizeScale
                scaleY = style.sizeScale
            }
            .clickable { onSelect(id) },
        color = color,
        shape = RoundedCornerShape(style.cornerRadiusDp.dp),
        border = if (selectedId == id) {
            androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else null
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(style.spacingDp.dp),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = MaterialTheme.typography.bodyMedium.fontSize * style.textScale,
                fontWeight = if (style.boldText) FontWeight.Bold else MaterialTheme.typography.bodyMedium.fontWeight
            )
        )
    }
}

private fun Map<String, UiElementStyle>.updateEditedStyle(
    element: String,
    style: UiElementStyle
): Map<String, UiElementStyle> {
    val defaultStyle = uiCustomizationTargets.first { it.id == element }.defaultStyle
    return if (style == defaultStyle) this - element else this + (element to style)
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
    if (value.length != 7 || value.first() != '#') return null
    val hex = value.drop(1)
    if (hex.any { it.digitToIntOrNull(16) == null }) return null
    return runCatching { Color(android.graphics.Color.parseColor("#$hex")) }.getOrNull()
}

private fun Color.toHexString(): String =
    "#${(toArgb() and 0x00ffffff).toUInt().toString(16).padStart(6, '0')}"
