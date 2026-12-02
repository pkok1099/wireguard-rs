/*
 * Copyright © 2017-2025 WireGuard LLC. All Rights Reserved.
 * SPDX-License-Identifier: Apache-2.0
 */
package com.wireguard.android.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import androidx.core.content.ContextCompat
import com.wireguard.android.R
import kotlin.math.ceil

/**
 * A state word set in a striped face with a misregistered colour ghost — the one loud
 * gesture of the SIGNAL theme. Everything else on screen stays quiet.
 */
class SignalWordView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
    }
    private val ghostPaint = Paint(paint)
    private val ghostOffset = dp(4f)
    private var word = ""
    private var inkColor = Color.WHITE
    private var ghostColor = Color.RED

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.SignalWordView)
        val onBand = a.getBoolean(R.styleable.SignalWordView_signalOnBand, false)
        val size = a.getDimension(R.styleable.SignalWordView_signalTextSize, sp(76f))
        a.recycle()
        paint.textSize = size
        ghostPaint.textSize = size
        inkColor = themeColor(if (onBand) R.attr.keyblockOnSignal else R.attr.keyblockInk)
        ghostColor = themeColor(R.attr.keyblockAccent)
        ghostPaint.color = ghostColor
        paint.color = inkColor
        paint.shader = stripeShader()
    }

    fun setWord(value: String) {
        if (word == value) return
        word = value
        requestLayout()
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val fm = paint.fontMetrics
        val w = ceil(paint.measureText(word)).toInt() + ghostOffset.toInt()
        val h = ceil(fm.descent - fm.ascent).toInt() + ghostOffset.toInt()
        setMeasuredDimension(
            resolveSize(w.coerceAtLeast(1), widthMeasureSpec),
            resolveSize(h.coerceAtLeast(1), heightMeasureSpec)
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (word.isEmpty()) return
        val fm = paint.fontMetrics
        val baseline = (height - ghostOffset) / 2f - (fm.ascent + fm.descent) / 2f
        canvas.drawText(word, ghostOffset, baseline + ghostOffset, ghostPaint)
        canvas.drawText(word, 0f, baseline, paint)
    }

    private fun stripeShader(): Shader {
        val stripe = dp(7f).toInt().coerceAtLeast(2)
        val gap = dp(6f).toInt().coerceAtLeast(2)
        val bitmap = Bitmap.createBitmap(1, stripe + gap, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.TRANSPARENT)
        canvas.drawRect(0f, 0f, 1f, stripe.toFloat(), Paint().apply { color = inkColor })
        return BitmapShader(bitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
    }

    private fun themeColor(attr: Int): Int {
        val value = TypedValue()
        if (!context.theme.resolveAttribute(attr, value, true)) return Color.WHITE
        return if (value.resourceId != 0) ContextCompat.getColor(context, value.resourceId) else value.data
    }

    private fun dp(value: Float) = value * resources.displayMetrics.density

    private fun sp(value: Float) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, resources.displayMetrics)
}
