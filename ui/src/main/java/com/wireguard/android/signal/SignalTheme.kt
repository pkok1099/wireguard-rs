/*
 * Copyright © 2017-2025 WireGuard LLC. All Rights Reserved.
 * SPDX-License-Identifier: Apache-2.0
 */
package com.wireguard.android.signal

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Paint
import android.graphics.Shader
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
 * The switch from the approved sheet: a 40x22 rectangle with a square knob. Track and
 * border are drawn on a Canvas; the knob is a laid-out box whose x offset is driven by
 * an animated progress value, so it visibly slides when [checked] flips instead of
 * relying on the draw pass to reposition it. 48x40 touch target.
 */
@Composable
fun SignalSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onSignal: Boolean = false
) {
    val track = when {
        checked && onSignal -> SignalOnSignal
        checked -> SignalYellow
        else -> androidx.compose.ui.graphics.Color.Transparent
    }
    val borderColor = if (onSignal) SignalOnSignal else SignalInk
    val knob = when {
        checked && onSignal -> SignalYellow
        checked -> SignalOnSignal
        else -> if (onSignal) SignalOnSignal else SignalInk
    }
    val progress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "signalSwitchKnob"
    )
    // Rumus: D = H - 2g = 22 - 4 = 18dp; T = W - H = 40 - 22 = 18dp;
    // g + D + T + g = 2 + 18 + 18 + 2 = 40 = W, jadi jarak knob ke tepi
    // track sama 2dp di atas, bawah, kiri, dan kanan.
    val knobX = 2.dp + 18.dp * progress
    Box(
        Modifier
            .size(width = 48.dp, height = 40.dp)
            .toggleable(
                value = checked,
                role = Role.Switch,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onValueChange = onCheckedChange
            ),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        Box(Modifier.size(width = 40.dp, height = 22.dp)) {
            androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                val stroke = 1.5.dp.toPx()
                if (checked) drawRect(color = track)
                drawRect(
                    color = borderColor,
                    topLeft = androidx.compose.ui.geometry.Offset(stroke / 2f, stroke / 2f),
                    size = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(stroke)
                )
            }
            Box(
                Modifier
                    .offset(x = knobX, y = 2.dp)
                    .size(18.dp)
                    .background(knob)
            )
        }
    }
}
