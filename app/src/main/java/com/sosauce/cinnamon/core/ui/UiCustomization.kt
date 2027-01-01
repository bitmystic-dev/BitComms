package com.sosauce.cinnamon.core.ui

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import org.json.JSONObject

@Immutable
data class UiElementStyle(
    val colorHex: String? = null,
    val cornerRadiusDp: Float = 24f,
    val spacingDp: Float = 16f,
    val sizeScale: Float = 1f,
    val textScale: Float = 1f,
    val boldText: Boolean = false,
    val visible: Boolean = true
) {
    fun colorOrNull(): Color? = colorHex?.toComposeColor()
}

@Immutable
data class UiCustomizations(val elements: Map<String, UiElementStyle> = emptyMap()) {
    fun style(element: String): UiElementStyle = elements[element] ?: UiElementStyle()
}

val LocalUiCustomizations = staticCompositionLocalOf { UiCustomizations() }

fun decodeUiCustomizations(json: String): UiCustomizations {
    if (json.isBlank()) return UiCustomizations()
    val root = JSONObject(json)
    val elements = mutableMapOf<String, UiElementStyle>()
    root.keys().forEach { element ->
        val value = root.optJSONObject(element) ?: return@forEach
        elements[element] = UiElementStyle(
            colorHex = value.optString("colorHex").takeIf { it.isNotBlank() && it != "null" },
            cornerRadiusDp = value.optDouble("cornerRadiusDp", 24.0).toFloat().coerceIn(0f, 64f),
            spacingDp = value.optDouble("spacingDp", 16.0).toFloat().coerceIn(0f, 48f),
            sizeScale = value.optDouble("sizeScale", 1.0).toFloat().coerceIn(0.5f, 2f),
            textScale = value.optDouble("textScale", 1.0).toFloat().coerceIn(0.5f, 2f),
            boldText = value.optBoolean("boldText", false),
            visible = value.optBoolean("visible", true)
        )
    }
    return UiCustomizations(elements)
}

fun encodeUiCustomizations(styles: Map<String, UiElementStyle>): String {
    val root = JSONObject()
    styles.forEach { (element, style) ->
        root.put(
            element,
            JSONObject()
                .put("colorHex", style.colorHex)
                .put("cornerRadiusDp", style.cornerRadiusDp.toDouble())
                .put("spacingDp", style.spacingDp.toDouble())
                .put("sizeScale", style.sizeScale.toDouble())
                .put("textScale", style.textScale.toDouble())
                .put("boldText", style.boldText)
                .put("visible", style.visible)
        )
    }
    return root.toString()
}

private fun String.toComposeColor(): Color? {
    if (length != 7 || first() != '#') return null
    val hex = drop(1)
    if (hex.any { it.digitToIntOrNull(16) == null }) return null
    return runCatching { Color(android.graphics.Color.parseColor("#$hex")) }.getOrNull()
}
