package com.sosauce.cinnamon.settings

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.core.datastore.rememberAppTheme
import com.sosauce.cinnamon.core.datastore.PreferencesKeys
import com.sosauce.cinnamon.core.datastore.dataStore
import com.sosauce.cinnamon.core.datastore.rememberIncomingCallFullscreen
import com.sosauce.cinnamon.core.datastore.rememberIconPack
import com.sosauce.cinnamon.core.datastore.rememberPaletteStyle
import com.sosauce.cinnamon.core.datastore.rememberSwipeToRespond
import com.sosauce.cinnamon.core.datastore.rememberUiCustomizations
import com.sosauce.cinnamon.core.datastore.rememberUseSystemFont
import com.sosauce.cinnamon.core.datastore.exportSettingsJson
import com.sosauce.cinnamon.core.datastore.importSettingsJson
import com.sosauce.cinnamon.core.ui.anyDarkColorScheme
import com.sosauce.cinnamon.core.ui.anyLightColorScheme
import com.sosauce.cinnamon.core.ui.decodeUiCustomizations
import com.sosauce.cinnamon.core.ui.encodeUiCustomizations
import com.sosauce.cinnamon.core.utils.CutePaletteStyle
import com.sosauce.cinnamon.core.utils.CuteTheme
import com.sosauce.cinnamon.settings.components.PaletteTile
import com.sosauce.cinnamon.settings.components.UiCustomizationEditorDialog
import com.sosauce.cinnamon.settings.components.uiCustomizationTargets
import com.sosauce.nekobites.components.settings.SelectableTile
import com.sosauce.nekobites.components.settings.SettingsGroup
import com.sosauce.nekobites.components.settings.SettingsItem
import com.sosauce.nekobites.components.settings.SettingsRow
import com.sosauce.nekobites.components.settings.SettingsPicker
import com.sosauce.nekobites.components.settings.SettingsSwitch
import com.sosauce.nekobites.components.settings.SettingsClickable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.datastore.preferences.core.edit

@Composable
fun SettingsLookAndFeel(onNavigateToGlobalChatTheme: () -> Unit) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var theme by rememberAppTheme()
    var useSystemFont by rememberUseSystemFont()
    var paletteStyle by rememberPaletteStyle()
    var uiCustomizationJson by rememberUiCustomizations()
    var iconPack by rememberIconPack()
    var showIconPackDialog by remember { mutableStateOf(false) }
    val uiStyles = remember(uiCustomizationJson) {
        decodeUiCustomizations(uiCustomizationJson).elements
    }
    var editingElement by remember { mutableStateOf<String?>(null) }
    var showResetAllConfirmation by remember { mutableStateOf(false) }
    var pendingExport by remember { mutableStateOf<String?>(null) }
    var incomingFullscreen by rememberIncomingCallFullscreen()
    var swipeToRespond by rememberSwipeToRespond()
    val isSystemDark = isSystemInDarkTheme()
    val anyDark = anyDarkColorScheme()
    val anyLight = anyLightColorScheme()

    val themeExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) writeSettingsFile(context, uri, pendingExport, scope)
        pendingExport = null
    }
    val fullExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) writeSettingsFile(context, uri, pendingExport, scope)
        pendingExport = null
    }
    val themeImportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) importSettingsFile(context, uri, true, scope)
    }
    val fullImportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) importSettingsFile(context, uri, false, scope)
    }
    val iconPackExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) writeSettingsFile(
            context,
            uri,
            """{"iconPack":"$iconPack"}""",
            scope
        )
    }
    val iconPackImportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch(Dispatchers.IO) {
            val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
            val imported = when {
                json.contains("\"round\"") -> "round"
                json.contains("\"filled\"") -> "filled"
                else -> "bitcomms"
            }
            withContext(kotlinx.coroutines.Dispatchers.Main) { iconPack = imported }
        }
    }

    val themes = listOf(
        ThemeOption(
            value = CuteTheme.SYSTEM,
            label = R.string.system,
            icon = R.drawable.system_theme,
            background = if (isSystemDark) anyDark.surfaceContainerHighest else anyLight.surfaceContainerHighest,
            iconColor = if (isSystemDark) anyDark.onSurface else anyLight.onSurface
        ),
        ThemeOption(
            value = CuteTheme.DARK,
            label = R.string.dark,
            icon = R.drawable.dark_mode,
            background = anyDark.surfaceContainerHighest,
            iconColor = anyDark.onSurface
        ),
        ThemeOption(
            value = CuteTheme.LIGHT,
            label = R.string.light,
            icon = R.drawable.light_mode,
            background = anyLight.surfaceContainerHighest,
            iconColor = anyLight.onSurface
        ),
        ThemeOption(
            value = CuteTheme.AMOLED,
            label = R.string.amoled,
            icon = R.drawable.amoled,
            background = Color.Black,
            iconColor = Color.White
        )
    )

    val palettes = listOf(
        CutePaletteStyle.TONAL_SPOT,
        CutePaletteStyle.EXPRESSIVE,
        CutePaletteStyle.VIBRANT,
        CutePaletteStyle.FIDELITY,
        CutePaletteStyle.NEUTRAL,
        CutePaletteStyle.MONOCHROME,
        CutePaletteStyle.FRUIT_SALAD
    )

    editingElement?.let { element ->
        UiCustomizationEditorDialog(
            initialElement = element,
            initialStyle = uiStyles[element]
                ?: uiCustomizationTargets.first { it.id == element }.defaultStyle,
            styles = uiStyles,
            onDismiss = { editingElement = null },
            onSave = { styles ->
                uiCustomizationJson = encodeUiCustomizations(styles)
                editingElement = null
            }
        )
    }

    if (showIconPackDialog) {
        AlertDialog(
            onDismissRequest = { showIconPackDialog = false },
            title = { Text(stringResource(R.string.icon_packs)) },
            text = {
                androidx.compose.foundation.layout.Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("bitcomms", "round", "filled").forEach { pack ->
                        val label = when (pack) {
                            "round" -> R.string.icon_pack_round
                            "filled" -> R.string.icon_pack_filled
                            else -> R.string.icon_pack_bitcomms
                        }
                        Row(
                            modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            SettingsClickable(
                                title = stringResource(label),
                                icon = if (pack == "filled") R.drawable.contacts_filled
                                else R.drawable.contacts,
                                onClick = { iconPack = pack }
                            )
                            if (iconPack == pack) {
                                Icon(
                                    painter = painterResource(R.drawable.check),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(onClick = { iconPackImportLauncher.launch(arrayOf("application/json")) }) {
                            Text(stringResource(R.string.import_icon_pack))
                        }
                        TextButton(onClick = { iconPackExportLauncher.launch("BitComms-icon-pack.json") }) {
                            Text(stringResource(R.string.export_icon_pack))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showIconPackDialog = false }) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showIconPackDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showResetAllConfirmation) {
        AlertDialog(
            onDismissRequest = { showResetAllConfirmation = false },
            title = { Text(stringResource(R.string.reset_customizations)) },
            text = { Text(stringResource(R.string.reset_customizations_confirmation)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch { context.dataStore.edit { preferences ->
                            preferences[PreferencesKeys.THEME] = CuteTheme.SYSTEM
                            preferences[PreferencesKeys.USE_SYSTEM_FONT] = false
                            preferences[PreferencesKeys.PALETTE_STYLE] = CutePaletteStyle.TONAL_SPOT
                            preferences[PreferencesKeys.CUSTOM_PALETTE_COLOR] = "#6750a4"
                            preferences.remove(PreferencesKeys.UI_CUSTOMIZATIONS)
                        } }
                        showResetAllConfirmation = false
                    }
                ) { Text(stringResource(R.string.reset_to_default)) }
            },
            dismissButton = {
                TextButton(onClick = { showResetAllConfirmation = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    SettingsGroup(title = stringResource(R.string.appearance)) {
        SettingsPicker(title = stringResource(R.string.theme)) {
            items(themes, key = { it.value }, contentType = { "theme" }) { option ->
                SelectableTile(
                    selected = theme == option.value,
                    onClick = { theme = option.value },
                    label = stringResource(option.label),
                    containerColor = option.background
                ) {
                    Icon(
                        painter = painterResource(option.icon),
                        contentDescription = null,
                        tint = option.iconColor
                    )
                }
            }
        }
        SettingsPicker(title = stringResource(R.string.palette)) {
            items(palettes, key = { it }, contentType = { "palette" }) { palette ->
                PaletteTile(
                    paletteStyle = palette,
                    selected = palette == paletteStyle,
                    seedColor = MaterialTheme.colorScheme.primary,
                    onClick = {
                        paletteStyle = palette
                    }
                )
            }

        }
        SettingsPicker(title = stringResource(R.string.font)) {
            item {
                FontTile(
                    selected = !useSystemFont,
                    onClick = { useSystemFont = false },
                    icon = R.drawable.match_case,
                    label = R.string.default_text
                )
            }
            item {
                FontTile(
                    selected = useSystemFont,
                    onClick = { useSystemFont = true },
                    icon = R.drawable.system_font,
                    label = R.string.system_font_option
                )
            }
        }
        SettingsItem(onClick = onNavigateToGlobalChatTheme) {
            SettingsRow(
                title = stringResource(R.string.global_chat_theme),
                description = stringResource(R.string.global_chat_theme_desc),
                icon = R.drawable.palette
            )
        }
    }

    SettingsGroup(title = stringResource(R.string.calls)) {
        SettingsSwitch(
            title = stringResource(R.string.incoming_call_fullscreen),
            description = stringResource(R.string.incoming_call_fullscreen_desc),
            checked = incomingFullscreen,
            onCheckedChange = { incomingFullscreen = !incomingFullscreen }
        )
        SettingsSwitch(
            title = stringResource(R.string.swipe_to_respond),
            checked = swipeToRespond,
            onCheckedChange = { swipeToRespond = !swipeToRespond }
        )
    }

    SettingsGroup(title = stringResource(R.string.ui_customization)) {
        SettingsClickable(
            title = stringResource(R.string.ui_customization_editor),
            description = stringResource(R.string.ui_customization_editor_desc),
            icon = R.drawable.draw,
            onClick = { editingElement = uiCustomizationTargets.first().id }
        )
        SettingsClickable(
            title = stringResource(R.string.icon_packs),
            description = stringResource(R.string.icon_pack_desc),
            icon = R.drawable.palette,
            onClick = { showIconPackDialog = true }
        )
        SettingsClickable(
            title = stringResource(R.string.export_theme),
            description = stringResource(R.string.export_theme_desc),
            icon = R.drawable.backup,
            onClick = {
                scope.launch {
                    try {
                        pendingExport = exportSettingsJson(context, themeOnly = true)
                        themeExportLauncher.launch("BitComms-theme.json")
                    } catch (exception: Exception) {
                        showTransferError(context, exception)
                    }
                }
            }
        )
        SettingsClickable(
            title = stringResource(R.string.import_theme),
            description = stringResource(R.string.import_theme_desc),
            icon = R.drawable.download,
            onClick = { themeImportLauncher.launch(arrayOf("application/json", "text/plain")) }
        )
        SettingsClickable(
            title = stringResource(R.string.export_settings),
            description = stringResource(R.string.export_settings_desc),
            icon = R.drawable.backup,
            onClick = {
                scope.launch {
                    try {
                        pendingExport = exportSettingsJson(context, themeOnly = false)
                        fullExportLauncher.launch("BitComms-settings.json")
                    } catch (exception: Exception) {
                        showTransferError(context, exception)
                    }
                }
            }
        )
        SettingsClickable(
            title = stringResource(R.string.import_settings),
            description = stringResource(R.string.import_settings_desc),
            icon = R.drawable.download,
            onClick = { fullImportLauncher.launch(arrayOf("application/json", "text/plain")) }
        )
        SettingsClickable(
            title = stringResource(R.string.reset_to_default),
            description = stringResource(R.string.reset_customizations_desc),
            icon = R.drawable.settings_filled,
            onClick = { showResetAllConfirmation = true }
        )
    }
}

private fun writeSettingsFile(
    context: Context,
    uri: Uri,
    content: String?,
    scope: CoroutineScope
) {
    if (content == null) {
        showTransferError(context, IllegalStateException(context.getString(R.string.unknown_error)))
        return
    }
    scope.launch(Dispatchers.IO) {
        val error = try {
            val output = context.contentResolver.openOutputStream(uri)
                ?: throw IllegalStateException("Unable to open the selected file.")
            output.bufferedWriter().use { it.write(content) }
            null
        } catch (exception: Exception) {
            exception
        }
        withContext(Dispatchers.Main) {
            if (error == null) {
                Toast.makeText(context, R.string.settings_exported, Toast.LENGTH_LONG).show()
            } else showTransferError(context, error)
        }
    }
}

private fun importSettingsFile(
    context: Context,
    uri: Uri,
    themeOnly: Boolean,
    scope: CoroutineScope
) {
    scope.launch(Dispatchers.IO) {
        val error = try {
            val input = context.contentResolver.openInputStream(uri)
                ?: throw IllegalStateException("Unable to open the selected file.")
            val json = input.bufferedReader().use { it.readText() }
            importSettingsJson(context, json, themeOnly)
            null
        } catch (exception: Exception) {
            exception
        }
        withContext(Dispatchers.Main) {
            if (error == null) {
                Toast.makeText(context, R.string.settings_imported, Toast.LENGTH_LONG).show()
            } else showTransferError(context, error)
        }
    }
}

private fun showTransferError(context: Context, exception: Exception) {
    Toast.makeText(
        context,
        context.getString(
            R.string.settings_transfer_failed,
            exception.localizedMessage ?: context.getString(R.string.unknown_error)
        ),
        Toast.LENGTH_LONG
    ).show()
}

private fun Color.toHexString(): String =
    "#${(toArgb() and 0x00ffffff).toUInt().toString(16).padStart(6, '0')}"

@Composable
private fun FontTile(
    selected: Boolean,
    onClick: () -> Unit,
    @DrawableRes icon: Int,
    @StringRes label: Int
) {
    SelectableTile(
        selected = selected,
        onClick = onClick,
        label = stringResource(label)
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(26.dp)
        )
    }
}

private data class ThemeOption(
    val value: String,
    @param:StringRes val label: Int,
    @param:DrawableRes val icon: Int,
    val background: Color,
    val iconColor: Color
)
