@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.sosauce.cinnamon.settings.components

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.github.skydoves.colorpicker.compose.HsvColorPicker
import com.github.skydoves.colorpicker.compose.rememberColorPickerController
import com.sosauce.cinnamon.R
import kotlin.random.Random

@Composable
fun ColorPickerDialog(
    initialColor: Color,
    onDismissRequest: () -> Unit,
    onSave: (Color) -> Unit
) {
    val context = LocalContext.current
    val clipboard = remember { context.getSystemService(ClipboardManager::class.java) }
    val controller = rememberColorPickerController()
    var hexInput by remember(initialColor) { mutableStateOf(initialColor.toHexString()) }
    val parsedInput = hexInput.toHexColor()

    AlertDialog(
        onDismissRequest = onDismissRequest,
        icon = {
            Icon(
                painter = painterResource(R.drawable.colorize),
                contentDescription = null
            )
        },
        title = { Text(stringResource(R.string.color_picker)) },
        dismissButton = {
            TextButton(onClick = onDismissRequest, shapes = ButtonDefaults.shapes()) {
                Text(stringResource(R.string.cancel))
            }
        },
        confirmButton = {
            TextButton(
                onClick = { parsedInput?.let(onSave) },
                enabled = parsedInput != null,
                shapes = ButtonDefaults.shapes()
            ) {
                Text(stringResource(R.string.save))
            }
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HsvColorPicker(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp),
                    controller = controller,
                    initialColor = initialColor,
                    onColorChanged = { colorEnvelope ->
                        hexInput = colorEnvelope.color.toHexString()
                    }
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(parsedInput ?: controller.selectedColor.value, RoundedCornerShape(10.dp))
                    )
                    OutlinedTextField(
                        value = hexInput,
                        onValueChange = { input ->
                            if (input.length <= 7 && input.all { it == '#' || it.digitToIntOrNull(16) != null }) {
                                hexInput = input
                                input.toHexColor()?.let { controller.selectByColor(it, true) }
                            }
                        },
                        label = { Text(stringResource(R.string.hex_color)) },
                        isError = parsedInput == null,
                        supportingText = if (parsedInput == null) {
                            { Text(stringResource(R.string.invalid_hex_color)) }
                        } else null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            keyboardType = KeyboardType.Ascii
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            clipboard.setPrimaryClip(
                                ClipData.newPlainText("hex", controller.selectedColor.value.toHexString())
                            )
                        }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.copy),
                            contentDescription = stringResource(R.string.copy)
                        )
                    }
                    IconButton(
                        onClick = {
                            clipboard.primaryClip
                                ?.takeIf { it.itemCount > 0 }
                                ?.getItemAt(0)
                                ?.coerceToText(context)
                                ?.toString()
                                ?.trim()
                                ?.let { pasted ->
                                    pasted.toHexColor()?.let { color ->
                                        hexInput = color.toHexString()
                                        controller.selectByColor(color, true)
                                    }
                                }
                        }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.paste),
                            contentDescription = stringResource(R.string.paste)
                        )
                    }
                    IconButton(
                        onClick = {
                            val randomColor = Color(
                                android.graphics.Color.rgb(
                                    Random.nextInt(256),
                                    Random.nextInt(256),
                                    Random.nextInt(256)
                                )
                            )
                            hexInput = randomColor.toHexString()
                            controller.selectByColor(randomColor, true)
                        }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.shuffle),
                            contentDescription = stringResource(R.string.randomize)
                        )
                    }
                }
            }
        }
    )
}

private fun String.toHexColor(): Color? {
    if (length != 7 || first() != '#') return null
    val hex = drop(1)
    if (hex.any { it.digitToIntOrNull(16) == null }) return null
    return Color(android.graphics.Color.parseColor("#$hex"))
}

private fun Color.toHexString(): String =
    "#${(toArgb() and 0x00ffffff).toUInt().toString(16).padStart(6, '0')}"
