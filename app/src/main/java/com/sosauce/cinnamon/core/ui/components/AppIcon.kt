package com.sosauce.cinnamon.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.sosauce.cinnamon.R

@Composable
fun AppIcon(
    size: Dp
) {
    Image(
        painter = painterResource(R.drawable.bitcomms_icon),
        contentDescription = null,
        modifier = Modifier.size(size)
    )
}