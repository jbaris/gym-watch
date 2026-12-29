package com.gymwatch.app

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

val Blue = Color(0xFF0A84FF)
val DeepBlue = Color(0xFF0050C8)

private fun circle(center: Offset, radius: Float) =
    Path().apply { addOval(Rect(center, radius)) }

/** Tapered blue arc on the bezel. Angles in degrees, 0 at 3 o'clock, clockwise. */
fun DrawScope.crescent(angle: Float, halfSpan: Float, thickness: Dp) {
    val r = size.minDimension / 2
    val t = thickness.toPx()
    val half = Math.toRadians(halfSpan.toDouble())
    val chord = r * sin(half).toFloat()
    // Inner circle meets the bezel at both ends and is t away from it in the middle.
    val sagitta = r * (1 - cos(half).toFloat()) - t
    val innerRadius = (chord * chord + sagitta * sagitta) / (2 * sagitta)
    val a = Math.toRadians(angle.toDouble())
    val direction = Offset(cos(a).toFloat(), sin(a).toFloat())
    val tangent = Offset(-direction.y, direction.x)
    val shape = Path.combine(
        PathOperation.Difference,
        circle(center, r),
        circle(center + direction * (r - t - innerRadius), innerRadius),
    )
    val middle = center + direction * r
    drawPath(
        shape,
        Brush.linearGradient(
            listOf(DeepBlue.copy(alpha = 0.2f), Blue, DeepBlue.copy(alpha = 0.2f)),
            start = middle - tangent * chord,
            end = middle + tangent * chord,
        ),
    )
}

/** Diagonal stripes on the right side of a pill. */
fun DrawScope.stripes(color: Color) {
    val w = 9.dp.toPx()
    val slant = size.height * 0.6f
    listOf(0.80f, 0.90f).forEach { start ->
        val x = size.width * start
        drawPath(
            Path().apply {
                moveTo(x, 0f)
                lineTo(x + w, 0f)
                lineTo(x + w - slant, size.height)
                lineTo(x - slant, size.height)
                close()
            },
            color,
        )
    }
}

/** Opaque caps above and below the list; rows scroll behind them. */
fun DrawScope.caps(top: Dp, bottom: Dp) {
    drawRect(Color.Black, size = Size(size.width, top.toPx()))
    drawRect(
        Color.Black,
        topLeft = Offset(0f, size.height - bottom.toPx()),
        size = Size(size.width, bottom.toPx()),
    )
    crescent(angle = 232f, halfSpan = 40f, thickness = 9.dp)
    crescent(angle = 312f, halfSpan = 24f, thickness = 2.dp)
    crescent(angle = 62f, halfSpan = 40f, thickness = 9.dp)
    // Dark cut through the bottom arc.
    drawLine(
        Color.Black,
        start = Offset(size.width * 0.56f, size.height),
        end = Offset(size.width * 0.70f, size.height * 0.86f),
        strokeWidth = 3.dp.toPx(),
    )
}
