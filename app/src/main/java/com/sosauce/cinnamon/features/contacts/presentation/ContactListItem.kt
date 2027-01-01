@file:OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)

package com.sosauce.cinnamon.features.contacts.presentation

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.sosauce.cinnamon.core.ui.components.DefaultContactIcon
import com.sosauce.cinnamon.core.ui.components.items.CuteListItem
import com.sosauce.cinnamon.core.ui.LocalUiCustomizations
import com.sosauce.cinnamon.core.utils.SharedTransitionKeys
import com.sosauce.cinnamon.features.contacts.domain.CuteContact
import com.sosauce.nekobites.components.AnimatedSelectedIcon

@Composable
fun ContactListItem(
    modifier: Modifier = Modifier,
    contact: CuteContact,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    showNumber: Boolean = false
) {
    val uiStyles = LocalUiCustomizations.current.elements
    val rowStyle = uiStyles["contact_rows"]
    val textStyle = uiStyles["text"]

    val scale by animateFloatAsState(
        targetValue = if (isSelected) 0.95f else 1f
    )

    CuteListItem(
        modifier = modifier.padding(
            vertical = ((rowStyle?.spacingDp ?: 0f) / 2f).dp
        )
            .graphicsLayer {
                scaleX = scale * (rowStyle?.sizeScale ?: 1f)
                scaleY = scale * (rowStyle?.sizeScale ?: 1f)
            },
        shape = rowStyle?.let { androidx.compose.foundation.shape.RoundedCornerShape(it.cornerRadiusDp.dp) }
            ?: androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
        backgroundColor = rowStyle?.colorOrNull() ?: androidx.compose.ui.graphics.Color.Transparent,
        onClick = onClick,
        onLongClick = onLongClick,
        leadingContent = {
            AnimatedSelectedIcon(
                isSelected = isSelected
            ) {
                DefaultContactIcon(
                    firstLetter = contact.displayName.firstOrNull(),
                    contactPfp = contact.thumbnail
                )
            }
        }
    ) {
        Text(
            text = contact.displayName,
            style = MaterialTheme.typography.titleMediumEmphasized.copy(
                fontSize = MaterialTheme.typography.titleMediumEmphasized.fontSize *
                    (textStyle?.textScale ?: 1f),
                fontWeight = if (textStyle?.boldText == true) {
                    androidx.compose.ui.text.font.FontWeight.Bold
                } else MaterialTheme.typography.titleMediumEmphasized.fontWeight
            ),
            maxLines = 1,
            modifier = Modifier.basicMarquee()
        )
        if (showNumber && contact.phoneNumbers.isNotEmpty()) {
            Text(
                text = buildString {
                    append(contact.phoneNumbers.first().number)
                    if (contact.phoneNumbers.size > 1) {
                        append(" and ${contact.phoneNumbers.size - 1} more")
                    }
                },
                maxLines = 1,
                style = MaterialTheme.typography.bodyMediumEmphasized.copy(
                    fontSize = MaterialTheme.typography.bodyMediumEmphasized.fontSize *
                        (textStyle?.textScale ?: 1f),
                    fontWeight = if (textStyle?.boldText == true) {
                        androidx.compose.ui.text.font.FontWeight.Bold
                    } else MaterialTheme.typography.bodyMediumEmphasized.fontWeight
                ),
                modifier = Modifier.basicMarquee(),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}