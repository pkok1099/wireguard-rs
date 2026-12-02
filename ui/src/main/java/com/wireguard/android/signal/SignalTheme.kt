/*
 * Copyright © 2017-2025 WireGuard LLC. All Rights Reserved.
 * SPDX-License-Identifier: Apache-2.0
 */
package com.wireguard.android.signal

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Paint
import android.graphics.Shader
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/** SIGNAL, night: warm sumi ground, paper ink, one signal yellow, one coral. */
val SignalGround = Color(0xFF101010)
val SignalCard = Color(0xFF191917)
val SignalInk = Color(0xFFF2EDE0)
val SignalMuted = Color(0xFFA29C8D)
val SignalRule = Color(0xFF35342C)
val SignalYellow = Color(0xFFE7FF3D)
val SignalOnSignal = Color(0xFF121210)
val SignalDanger = Color(0xFFFF7A5C)

@Composable
fun SignalTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = SignalYellow,
            onPrimary = SignalOnSignal,
            background = SignalGround,
            onBackground = SignalInk,
            surface = SignalCard,
            onSurface = SignalInk,
            surfaceVariant = SignalCard,
            onSurfaceVariant = SignalMuted,
            outline = SignalRule,
            error = SignalDanger
        ),
        content = content
    )
}

/**
 * The state word in a striped face with a misregistered ghost — the one loud gesture.
 * [onSignal] flips the stripes to ink so the word still reads on the yellow band.
 */
@Composable
fun SignalWord(
    word: String,
    modifier: Modifier = Modifier,
    onSignal: Boolean = false,
    fontSize: TextUnit = 68.sp
) {
    if (word.isEmpty()) return
    val density = LocalDensity.current
    val brush = remember(onSignal, density) {
        val stripe = with(density) { 7.dp.toPx() }.toInt().coerceAtLeast(2)
        val gap = with(density) { 6.dp.toPx() }.toInt().coerceAtLeast(2)
        val bitmap = Bitmap.createBitmap(1, stripe + gap, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        val paint = Paint().apply {
            color = if (onSignal) 0xFF121210.toInt() else 0xFFF2EDE0.toInt()
        }
        canvas.drawRect(0f, 0f, 1f, stripe.toFloat(), paint)
        ShaderBrush(BitmapShader(bitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT))
    }
    val base = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Black,
        fontSize = fontSize,
        letterSpacing = (-0.045).em,
        brush = brush
    )
    Box(modifier) {
        Text(
            word,
            style = base.copy(brush = SolidColor(SignalDanger)),
            modifier = Modifier.offset(4.dp, 4.dp)
        )
        Text(word, style = base)
    }
}


/**
 * The switch: a yellow track with a dark thumb when on. Built on the Material switch so
 * the thumb movement is guaranteed; colours are pinned explicitly so the theme primary
 * cannot leak into the border or the check icon.
 */
@Composable
fun SignalSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onSignal: Boolean = false
) {
    androidx.compose.material3.Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        thumbContent = null,
        colors = androidx.compose.material3.SwitchDefaults.colors(
            checkedThumbColor = if (onSignal) SignalYellow else SignalOnSignal,
            checkedTrackColor = if (onSignal) SignalOnSignal else SignalYellow,
            checkedBorderColor = if (onSignal) SignalOnSignal else SignalYellow,
            checkedIconColor = androidx.compose.ui.graphics.Color.Transparent,
            uncheckedThumbColor = SignalInk,
            uncheckedTrackColor = SignalCard,
            uncheckedBorderColor = SignalInk,
            uncheckedIconColor = androidx.compose.ui.graphics.Color.Transparent
        )
    )
}
