@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.sosauce.cinnamon.core.ui

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import com.materialkolor.DynamicMaterialExpressiveTheme
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.rememberDynamicMaterialThemeState
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.core.datastore.rememberAppTheme
import com.sosauce.cinnamon.core.datastore.rememberCustomPaletteColor
import com.sosauce.cinnamon.core.datastore.rememberPaletteStyle
import com.sosauce.cinnamon.core.datastore.rememberUseSystemFont
import com.sosauce.cinnamon.core.datastore.rememberUiCustomizations
import com.sosauce.cinnamon.core.utils.CutePaletteStyle
import com.sosauce.cinnamon.core.utils.CuteTheme
import com.sosauce.cinnamon.core.utils.toPaletteStyle

@Composable
fun CinnamonTheme(
    seedColorOverride: Color? = null,
    content: @Composable () -> Unit
) {

    val activity = LocalActivity.current
    val window = activity?.window

    val theme by rememberAppTheme()
    val isSystemInDarkTheme = isSystemInDarkTheme()
    val useSystemFont by rememberUseSystemFont()
    val paletteStyle by rememberPaletteStyle()
    val customPaletteColor by rememberCustomPaletteColor()
    val uiCustomizations by rememberUiCustomizations()

    val isDark = when (theme) {
        CuteTheme.SYSTEM -> isSystemInDarkTheme
        CuteTheme.DARK, CuteTheme.AMOLED -> true
        else -> false
    }
    val seedColor = rememberSeedColor(
        isDark = isDark
    )
    val parsedCustomSeed = customPaletteColor.toHexColor()

    val state = rememberDynamicMaterialThemeState(
        seedColor = seedColorOverride ?: if (paletteStyle == CutePaletteStyle.CUSTOM) {
            parsedCustomSeed ?: seedColor
        } else seedColor,
        isDark = isDark,
        isAmoled = theme == CuteTheme.AMOLED,
        specVersion = ColorSpec.SpecVersion.SPEC_2025,
        style = paletteStyle.toPaletteStyle()
    )

    LaunchedEffect(isDark) {
        if (window == null) return@LaunchedEffect

        SystemUiController.setSystemBarsColors(
            window = window,
            isLight = !isDark
        )
    }

    DynamicMaterialExpressiveTheme(
        state = state,
        motionScheme = MotionScheme.expressive(),
        typography = if (useSystemFont) MaterialTheme.typography else GoogleSansFlexTypography,
        content = {
            CompositionLocalProvider(
                LocalUiCustomizations provides decodeUiCustomizations(uiCustomizations),
                content = content
            )
        }
    )

}

private fun String.toHexColor(): Color? {
    val hex = removePrefix("#")
    if (hex.length !in listOf(6, 8) || hex.any { it.digitToIntOrNull(16) == null }) return null
    return Color(android.graphics.Color.parseColor("#$hex"))
}

val googleSansFlexFontFamily = FontFamily(
    Font(
        resId = R.font.google_sans_flex,
        variationSettings = FontVariation.Settings(
            FontVariation.Setting("ROND", 100f),
            FontVariation.weight(750),
            FontVariation.width(110f)
        )
    )
)

fun sansFlexCustomWidth(width: Float): FontFamily {
    return FontFamily(
        Font(
            resId = R.font.google_sans_flex,
            variationSettings = FontVariation.Settings(
                FontVariation.Setting("ROND", 100f),
                FontVariation.Setting("wght", 900f),
                FontVariation.width(width)
            )
        )
    )
}

val GoogleSansFlexTypography = Typography().run {
    copy(
        displayLarge = displayLarge.copy(fontFamily = googleSansFlexFontFamily),
        displayMedium = displayMedium.copy(fontFamily = googleSansFlexFontFamily),
        displaySmall = displaySmall.copy(fontFamily = googleSansFlexFontFamily),
        headlineLarge = headlineLarge.copy(fontFamily = googleSansFlexFontFamily),
        headlineMedium = headlineMedium.copy(fontFamily = googleSansFlexFontFamily),
        headlineSmall = headlineSmall.copy(fontFamily = googleSansFlexFontFamily),
        titleLarge = titleLarge.copy(fontFamily = googleSansFlexFontFamily),
        titleMedium = titleMedium.copy(fontFamily = googleSansFlexFontFamily),
        titleSmall = titleSmall.copy(fontFamily = googleSansFlexFontFamily),
        bodyLarge = bodyLarge.copy(fontFamily = googleSansFlexFontFamily),
        bodyMedium = bodyMedium.copy(fontFamily = googleSansFlexFontFamily),
        bodySmall = bodySmall.copy(fontFamily = googleSansFlexFontFamily),
        labelLarge = labelLarge.copy(fontFamily = googleSansFlexFontFamily),
        labelMedium = labelMedium.copy(fontFamily = googleSansFlexFontFamily),
        labelSmall = labelSmall.copy(fontFamily = googleSansFlexFontFamily),
        displayLargeEmphasized = displayLargeEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        displayMediumEmphasized = displayMediumEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        displaySmallEmphasized = displaySmallEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        headlineLargeEmphasized = headlineLargeEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        headlineMediumEmphasized = headlineMediumEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        headlineSmallEmphasized = headlineSmallEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        titleLargeEmphasized = titleLargeEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        titleMediumEmphasized = titleMediumEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        titleSmallEmphasized = titleSmallEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        bodyLargeEmphasized = bodyLargeEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        bodyMediumEmphasized = bodyMediumEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        bodySmallEmphasized = bodySmallEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        labelLargeEmphasized = labelLargeEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        labelMediumEmphasized = labelMediumEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        labelSmallEmphasized = labelSmallEmphasized.copy(fontFamily = googleSansFlexFontFamily)
    )
}
