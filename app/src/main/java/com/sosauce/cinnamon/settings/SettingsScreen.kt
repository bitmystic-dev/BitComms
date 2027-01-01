@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.sosauce.cinnamon.settings

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEachIndexed
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.sosauce.cinnamon.BuildConfig
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.app.navigation.SettingsScreens
import com.sosauce.cinnamon.app.navigation.navigateBack
import com.sosauce.cinnamon.core.ui.components.buttons.CuteNavigationButton
import com.sosauce.cinnamon.core.ui.navBackTransition
import com.sosauce.cinnamon.core.ui.navForwardTransition
import com.sosauce.cinnamon.core.ui.LocalUiCustomizations
import com.sosauce.cinnamon.settings.components.SettingsNavigation
import com.sosauce.nekobites.animations.rememberAnimatedShape
import com.sosauce.nekobites.components.settings.SettingsCard
import com.sosauce.nekobites.components.settings.SettingsEntry
import com.sosauce.nekobites.components.settings.SettingsPage
import kotlin.random.Random

@Composable
fun SettingsScreen(
    onNavigateUp: () -> Unit,
    onNavigateToGlobalChatTheme: () -> Unit
) {
    val backStack = rememberNavBackStack(SettingsScreens.Settings)
    val goBack: () -> Unit = {
        if (backStack.size == 1) onNavigateUp() else backStack.navigateBack()
    }

    Scaffold(
        bottomBar = { CuteNavigationButton(onNavigateUp = goBack) }
    ) { paddingValues ->
        NavDisplay(
            backStack = backStack,
            onBack = goBack,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            transitionSpec = { navForwardTransition() },
            predictivePopTransitionSpec = { navBackTransition() },
            popTransitionSpec = { navBackTransition() },
            entryProvider = entryProvider {
                entry<SettingsScreens.Settings> {
                    SettingsHome(
                        backStack = backStack,
                        contentPadding = paddingValues
                    )
                }
                entry<SettingsScreens.Messages> {
                    ScrollPage(paddingValues) { SettingsMessages() }
                }
                entry<SettingsScreens.Navigation> {
                    ScrollPage(paddingValues) { SettingsNavigation() }
                }
                entry<SettingsScreens.Contacts> {
                    ScrollPage(paddingValues) {
                        SettingsContacts(onNavigateToBlocked = { backStack.add(SettingsScreens.Blocked) })
                    }
                }
                entry<SettingsScreens.Blocked> {
                    ScrollPage(paddingValues) { SettingsBlocked() }
                }
                entry<SettingsScreens.Phone> {
                    ScrollPage(paddingValues) { SettingsPhone() }
                }
                entry<SettingsScreens.LookAndFeel> {
                    ScrollPage(paddingValues) { SettingsLookAndFeel(onNavigateToGlobalChatTheme) }
                }
                entry<SettingsScreens.Behavior> {
                    ScrollPage(paddingValues) { SettingsBehavior() }
                }
                entry<SettingsScreens.Permissions> {
                    ScrollPage(paddingValues) { SettingsPermissions() }
                }
                entry<SettingsScreens.Backup> {
                    ScrollPage(paddingValues) { SettingsBackup() }
                }
                entry<SettingsScreens.Privacy> {
                    ScrollPage(paddingValues) { SettingsPrivacy() }
                }
            }
        )
    }
}

@Composable
private fun ScrollPage(
    contentPadding: PaddingValues,
    content: @Composable ColumnScope.() -> Unit
) {
    SettingsPage(
        contentPadding = contentPadding,
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        content = content
    )
}

@Composable
private fun SettingsHome(
    backStack: NavBackStack<NavKey>,
    contentPadding: PaddingValues
) {
    var showAboutDialog by remember { mutableStateOf(false) }
    val showFlowerBadge = remember { Random.nextBoolean() }
    val colors = MaterialTheme.colorScheme
    val uiStyles = LocalUiCustomizations.current.elements
    val headerStyle = uiStyles["settings_header"]
    val badgeStyle = uiStyles["badges"]
    val textStyle = uiStyles["text"]
    val badgeShape = if (showFlowerBadge) MaterialShapes.Cookie9Sided.toShape() else CircleShape
    val headerColor = headerStyle?.colorOrNull() ?: colors.surfaceContainerHigh
    val badgeColor = badgeStyle?.colorOrNull() ?: colors.secondaryContainer
    val palettes = listOf(
        colors.primary,
        colors.secondary,
        colors.tertiary
    )
    val entries = listOf(
        SettingsEntry(
            icon = R.drawable.palette,
            name = stringResource(R.string.look_and_feel),
            description = stringResource(R.string.look_and_feel_desc),
            onClick = { backStack.add(SettingsScreens.LookAndFeel) }
        ),
        SettingsEntry(
            icon = R.drawable.navigation,
            name = stringResource(R.string.navigation),
            description = stringResource(R.string.navigation_desc),
            onClick = { backStack.add(SettingsScreens.Navigation) }
        ),
        SettingsEntry(
            icon = R.drawable.message_rounded,
            name = stringResource(R.string.messages),
            description = stringResource(R.string.messages_settings_desc),
            onClick = { backStack.add(SettingsScreens.Messages) }
        ),
        SettingsEntry(
            icon = R.drawable.contacts,
            name = stringResource(R.string.contacts),
            description = stringResource(R.string.contacts_settings_desc),
            onClick = { backStack.add(SettingsScreens.Contacts) }
        ),
        SettingsEntry(
            icon = R.drawable.phone,
            name = stringResource(R.string.phone),
            description = stringResource(R.string.phone_settings_desc),
            onClick = { backStack.add(SettingsScreens.Phone) }
        ),
        SettingsEntry(
            icon = R.drawable.security,
            name = stringResource(R.string.privacy_security),
            description = stringResource(R.string.privacy_security_desc),
            onClick = { backStack.add(SettingsScreens.Privacy) }
        ),
        SettingsEntry(
            icon = R.drawable.backup,
            name = stringResource(R.string.backup_and_restore),
            description = stringResource(R.string.backup_desc),
            onClick = { backStack.add(SettingsScreens.Backup) }
        )
    )

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text(stringResource(R.string.about_bitcomms)) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(R.drawable.profile_picture),
                        contentDescription = null,
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(stringResource(R.string.made_with_by_bitmystic))
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text(stringResource(R.string.close))
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                uiStyles["screen_background"]?.colorOrNull()
                    ?: MaterialTheme.colorScheme.background
            )
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(bottom = contentPadding.calculateBottomPadding() + 16.dp)
            .padding(horizontal = 16.dp)
    ) {
        if (headerStyle?.visible != false) Surface(
            modifier = Modifier.fillMaxWidth(),
            color = headerColor,
            shape = headerStyle?.let { RoundedCornerShape(it.cornerRadiusDp.dp) }
                ?: RoundedCornerShape(24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding((headerStyle?.spacingDp ?: 16f).dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.bitcomms_icon),
                    contentDescription = null,
                    modifier = Modifier
                        .size((64f * (headerStyle?.sizeScale ?: 1f)).dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLargeEmphasized.copy(
                            fontSize = MaterialTheme.typography.titleLargeEmphasized.fontSize *
                                (textStyle?.textScale ?: 1f),
                            fontWeight = if (textStyle?.boldText == true) {
                                androidx.compose.ui.text.font.FontWeight.Bold
                            } else MaterialTheme.typography.titleLargeEmphasized.fontWeight
                        )
                    )
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.bodyMediumEmphasized.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = textStyle?.let {
                                MaterialTheme.typography.bodyMediumEmphasized.fontSize * it.textScale
                            } ?: MaterialTheme.typography.bodyMediumEmphasized.fontSize,
                            fontWeight = if (textStyle?.boldText == true) {
                                androidx.compose.ui.text.font.FontWeight.Bold
                            } else MaterialTheme.typography.bodyMediumEmphasized.fontWeight
                        )
                    )
                }
                if (badgeStyle?.visible != false) Surface(
                    onClick = { showAboutDialog = true },
                    shape = badgeShape,
                    color = badgeColor,
                    modifier = Modifier
                        .size((40f * (badgeStyle?.sizeScale ?: 1f)).dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.info),
                            contentDescription = stringResource(R.string.about_bitcomms),
                            tint = contentColorFor(badgeColor),
                            modifier = Modifier.size(
                                (20f * (uiStyles["icons"]?.sizeScale ?: 1f)).dp
                            )
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        if (uiStyles["settings_cards"]?.visible != false) {
            FeaturedCard(
                icon = R.drawable.check,
                title = stringResource(R.string.default_apps),
                description = stringResource(R.string.permissions_desc),
                onClick = { backStack.add(SettingsScreens.Permissions) }
            )
        }
        Spacer(Modifier.height(20.dp))
        if (uiStyles["settings_cards"]?.visible != false) Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            entries.fastForEachIndexed { index, entry ->
                val containerColor = palettes[index % palettes.size]
                SettingsCard(
                    entry = entry,
                    isFirst = index == 0,
                    isLast = index == entries.lastIndex,
                    badgeContainer = containerColor
                )
            }
        }
    }
}

//TODO: Import from Nekobites next release
@Composable
fun FeaturedCard(
    @DrawableRes icon: Int,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val uiStyles = LocalUiCustomizations.current.elements
    val cardStyle = uiStyles["settings_cards"]
    val badgeStyle = uiStyles["badges"]
    val textStyle = uiStyles["text"]
    val iconScale = uiStyles["icons"]?.sizeScale ?: 1f
    val cardBackground = cardStyle?.colorOrNull() ?: colors.surfaceContainerHigh
    val interactionSource = com.sosauce.nekobites.helpers.rememberInteractionSource()
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f
    )
    val shape = rememberAnimatedShape(
        condition = isPressed,
        shapeA = MaterialShapes.Cookie9Sided,
        shapeB = MaterialShapes.Circle
    )

    Surface(
        onClick = onClick,
        shape = cardStyle?.let { RoundedCornerShape(it.cornerRadiusDp.dp) }
            ?: RoundedCornerShape(24.dp),
        color = cardBackground,
        contentColor = contentColorFor(cardBackground),
        interactionSource = interactionSource,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding((cardStyle?.spacingDp ?: 16f).dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size((64f * iconScale).dp)
                    .background(colors.secondaryContainer, shape)
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = colors.onSecondaryContainer,
                    modifier = Modifier.size((32f * iconScale).dp)
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLargeEmphasized.copy(
                        fontSize = MaterialTheme.typography.titleLargeEmphasized.fontSize *
                            (textStyle?.textScale ?: 1f),
                        fontWeight = if (textStyle?.boldText == true) {
                            androidx.compose.ui.text.font.FontWeight.Bold
                        } else MaterialTheme.typography.titleLargeEmphasized.fontWeight
                    )
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMediumEmphasized.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = MaterialTheme.typography.bodyMediumEmphasized.fontSize *
                            (textStyle?.textScale ?: 1f),
                        fontWeight = if (textStyle?.boldText == true) {
                            androidx.compose.ui.text.font.FontWeight.Bold
                        } else MaterialTheme.typography.bodyMediumEmphasized.fontWeight
                    )
                )
            }
            Spacer(Modifier.width((badgeStyle?.spacingDp ?: 12f).dp))
            val trailingBadgeColor = badgeStyle?.colorOrNull() ?: colors.secondaryContainer
            if (badgeStyle?.visible != false) Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size((40f * (badgeStyle?.sizeScale ?: 1f)).dp)
                    .background(
                        trailingBadgeColor,
                        badgeStyle?.let { RoundedCornerShape(it.cornerRadiusDp.dp) } ?: CircleShape
                    )
            ) {
                Icon(
                    painter = painterResource(com.sosauce.nekobites.R.drawable.arrow_right),
                    contentDescription = null,
                    tint = contentColorFor(trailingBadgeColor),
                    modifier = Modifier.size((20f * iconScale).dp)
                )
            }
        }
    }
}
