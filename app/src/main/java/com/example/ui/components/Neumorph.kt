package com.example.ui.components

import android.graphics.BlurMaskFilter
import android.graphics.Paint
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * High-fidelity Neumorphic outset (raised) modifier.
 * Uses Android native canvas's paint shadow layer for gorgeous soft dual-shadows.
 */
fun Modifier.neumorphicOutset(
    cornerRadius: Dp = 20.dp,
    backgroundColor: Color = Color(0xFFE8ECF1),
    shadowColorDark: Color = Color(0xFFCCD4E0),
    shadowColorLight: Color = Color(0xFFFFFFFF),
    dx: Dp = 5.dp,
    dy: Dp = 5.dp,
    blur: Dp = 8.dp
): Modifier = this.drawBehind {
    val cornerRadiusPx = cornerRadius.toPx()
    val dxPx = dx.toPx()
    val dyPx = dy.toPx()
    val blurPx = blur.toPx()

    // 1. Draw bottom-right dark shadow
    drawIntoCanvas { canvas ->
        val paint = Paint().apply {
            color = backgroundColor.toArgb()
            isAntiAlias = true
            // Native shadow layer requires hardware acceleration
            setShadowLayer(blurPx, dxPx, dyPx, shadowColorDark.toArgb())
        }
        canvas.nativeCanvas.drawRoundRect(
            0f, 0f, size.width, size.height,
            cornerRadiusPx, cornerRadiusPx,
            paint
        )
    }

    // 2. Draw top-left light shadow
    drawIntoCanvas { canvas ->
        val paint = Paint().apply {
            color = backgroundColor.toArgb()
            isAntiAlias = true
            setShadowLayer(blurPx, -dxPx, -dyPx, shadowColorLight.toArgb())
        }
        canvas.nativeCanvas.drawRoundRect(
            0f, 0f, size.width, size.height,
            cornerRadiusPx, cornerRadiusPx,
            paint
        )
    }

    // 3. Draw background solid round-rect on top of shadows to prevent overlaps inside the card
    drawRoundRect(
        color = backgroundColor,
        cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
    )
}

/**
 * High-fidelity Neumorphic inset (pressed / recessed) modifier.
 * Simulates a concave well punched into the canvas.
 */
fun Modifier.neumorphicInset(
    cornerRadius: Dp = 20.dp,
    backgroundColor: Color = Color(0xFFE8ECF1),
    shadowColorDark: Color = Color(0xFFCCD4E0),
    shadowColorLight: Color = Color(0xFFFFFFFF),
    strokeWidth: Dp = 3.dp
): Modifier = this.drawBehind {
    val cornerRadiusPx = cornerRadius.toPx()
    val strokeWidthPx = strokeWidth.toPx()

    // 1. Draw solid background
    drawRoundRect(
        color = backgroundColor,
        cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
    )

    // 2. To simulate inner shadow depth, draw overlapping offset strokes
    // Top-left dark shadow stroke
    drawIntoCanvas { canvas ->
        val paintDark = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidthPx
            color = shadowColorDark.copy(alpha = 0.5f).toArgb()
            setShadowLayer(4.dp.toPx(), 2.dp.toPx(), 2.dp.toPx(), shadowColorDark.toArgb())
        }
        canvas.nativeCanvas.drawRoundRect(
            strokeWidthPx / 2f, strokeWidthPx / 2f,
            size.width - strokeWidthPx / 2f, size.height - strokeWidthPx / 2f,
            cornerRadiusPx, cornerRadiusPx,
            paintDark
        )
    }

    // Bottom-right light shadow stroke
    drawIntoCanvas { canvas ->
        val paintLight = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidthPx
            color = shadowColorLight.copy(alpha = 0.8f).toArgb()
            setShadowLayer(4.dp.toPx(), -2.dp.toPx(), -2.dp.toPx(), shadowColorLight.toArgb())
        }
        canvas.nativeCanvas.drawRoundRect(
            strokeWidthPx / 2f, strokeWidthPx / 2f,
            size.width - strokeWidthPx / 2f, size.height - strokeWidthPx / 2f,
            cornerRadiusPx, cornerRadiusPx,
            paintLight
        )
    }
}
