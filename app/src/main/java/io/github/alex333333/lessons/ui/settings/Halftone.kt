package io.github.alex333333.lessons.ui.settings

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.ceil
import kotlin.math.min

/** Samples per dot, in each direction. */
private const val SAMPLES = 4

private class Dot(val x: Int, val y: Int, val level: Float)

/** How strongly each cell of a [columns]×[rows] grid is covered by [text], with a soft halo. */
private fun rasterize(text: String, face: android.graphics.Typeface, columns: Int, rows: Int): List<Dot> {
    if (columns <= 0 || rows <= 0 || text.isEmpty()) return emptyList()
    val width = columns * SAMPLES
    val height = rows * SAMPLES
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = face
        textAlign = Paint.Align.CENTER
        textSize = height * 0.9f
        color = android.graphics.Color.WHITE
    }
    val measured = paint.measureText(text)
    if (measured > width * 0.9f) paint.textSize *= width * 0.9f / measured
    val baseline = height / 2f - (paint.ascent() + paint.descent()) / 2f
    Canvas(bitmap).drawText(text, width / 2f, baseline, paint)
    val pixels = IntArray(width * height)
    bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
    bitmap.recycle()

    val cover = Array(rows) { row ->
        FloatArray(columns) { column ->
            var sum = 0
            for (y in 0 until SAMPLES) {
                for (x in 0 until SAMPLES) sum += pixels[(row * SAMPLES + y) * width + column * SAMPLES + x] ushr 24
            }
            sum / (255f * SAMPLES * SAMPLES)
        }
    }
    val dots = ArrayList<Dot>()
    for (row in 0 until rows) {
        for (column in 0 until columns) {
            var around = 0f
            for (y in row - 1..row + 1) {
                for (x in column - 1..column + 1) around += cover.getOrNull(y)?.getOrNull(x) ?: 0f
            }
            val level = min(1f, cover[row][column] * 0.8f + around / 9f * 0.45f)
            if (level > 0.03f) dots += Dot(column, row, level)
        }
    }
    return dots
}

/** [text] as a picture made of dots. */
@Composable
internal fun Halftone(text: String, modifier: Modifier, pitch: Dp = 8.dp, ghost: Boolean = false) {
    val context = LocalContext.current
    Spacer(
        modifier
            .semantics { contentDescription = text }
            .drawWithCache {
                val step = pitch.toPx()
                val columns = (size.width / step).toInt()
                val rows = ceil(size.height / step).toInt()
                val dots = rasterize(text, montserrat(context, 900), columns, rows)
                onDrawBehind {
                    val ink = Palette.Text
                    if (ghost) {
                        for (row in 0 until rows) {
                            for (column in 0 until columns) {
                                drawCircle(Palette.Border, step * 0.12f, Offset((column + 0.5f) * step, (row + 0.5f) * step))
                            }
                        }
                    }
                    for (dot in dots) {
                        drawCircle(
                            color = ink.copy(alpha = min(1f, 0.2f + dot.level)),
                            radius = step * 0.46f * min(1f, 0.25f + dot.level),
                            center = Offset((dot.x + 0.5f) * step, (dot.y + 0.5f) * step),
                        )
                    }
                }
            },
    )
}
