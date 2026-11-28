package com.example.disctest.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

fun fmt(v: Double): String =
    if (v == Math.rint(v)) String.format(Locale.US, "%.0f", v) else String.format(Locale.US, "%.1f", v)

/** Grafik garis D-I-S-C dengan sumbu -8 .. +8 (sama seperti grafik pada sheet Result). */
@Composable
fun LineChart(values: DoubleArray, modifier: Modifier = Modifier) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(values.toList()) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
    }
    val axisPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF9AA8C7.toInt(); textAlign = Paint.Align.RIGHT }
    }
    val letterPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD }
    }
    val valuePaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD; color = 0xFFF1F5F9.toInt() }
    }

    Canvas(modifier) {
        val left = 34.dp.toPx()
        val right = 10.dp.toPx()
        val top = 18.dp.toPx()
        val bottom = 30.dp.toPx()
        val plotW = size.width - left - right
        val plotH = size.height - top - bottom
        val min = -8.0
        val max = 8.0
        fun yOf(v: Double): Float = top + ((max - v) / (max - min)).toFloat() * plotH
        val zeroY = yOf(0.0)

        axisPaint.textSize = 10.sp.toPx()
        letterPaint.textSize = 14.sp.toPx()
        valuePaint.textSize = 11.sp.toPx()

        // grid + label sumbu Y
        for (g in listOf(-8, -4, 0, 4, 8)) {
            val y = yOf(g.toDouble())
            drawLine(
                color = if (g == 0) Color(0x66FFFFFF) else Color(0x1FFFFFFF),
                start = Offset(left, y), end = Offset(left + plotW, y),
                strokeWidth = if (g == 0) 1.5.dp.toPx() else 1.dp.toPx(),
            )
            drawContext.canvas.nativeCanvas.drawText(
                if (g > 0) "+$g" else "$g", left - 6.dp.toPx(), y + 3.5.dp.toPx(), axisPaint,
            )
        }

        val xs = FloatArray(4) { left + plotW * (it + 0.5f) / 4f }
        val ys = FloatArray(4) { zeroY + (yOf(values[it]) - zeroY) * progress.value }

        // garis penghubung
        val path = Path().apply {
            moveTo(xs[0], ys[0])
            for (i in 1..3) lineTo(xs[i], ys[i])
        }
        drawPath(
            path,
            brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                listOf(Palette.Indigo, Palette.Cyan, Palette.Emerald, Palette.Violet),
                startX = xs[0], endX = xs[3],
            ),
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        val letters = "DISC"
        for (i in 0..3) {
            val c = Palette.dim(letters[i])
            drawCircle(c.copy(alpha = 0.3f), radius = 11.dp.toPx(), center = Offset(xs[i], ys[i]))
            drawCircle(c, radius = 6.dp.toPx(), center = Offset(xs[i], ys[i]))
            drawCircle(Color.White, radius = 2.5.dp.toPx(), center = Offset(xs[i], ys[i]))

            // nilai di atas / bawah titik
            val above = values[i] >= 0
            val ty = if (above) ys[i] - 14.dp.toPx() else ys[i] + 22.dp.toPx()
            valuePaint.alpha = (255 * progress.value).toInt()
            drawContext.canvas.nativeCanvas.drawText(fmt(values[i]), xs[i], ty, valuePaint)

            letterPaint.color = c.toArgb()
            drawContext.canvas.nativeCanvas.drawText(letters[i].toString(), xs[i], size.height - 6.dp.toPx(), letterPaint)
        }
    }
}
