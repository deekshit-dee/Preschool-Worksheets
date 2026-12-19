package com.deekshit.preschool

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

/**
 * How to write each English letter and digit: strokes in order, each a list of points
 * inside the letter's own box (0..1 across, 0..1 down). Used to draw numbered start dots,
 * direction arrows and the "Show me" animation over the tracing letter.
 */
typealias StrokePts = List<Pair<Float, Float>>

private fun ln(vararg p: Float): StrokePts = p.toList().chunked(2).map { it[0] to it[1] }

private fun arc(cx: Float, cy: Float, rx: Float, ry: Float, a0: Float, a1: Float, n: Int = 20): StrokePts =
    (0..n).map { i ->
        val a = Math.toRadians((a0 + (a1 - a0) * i / n).toDouble())
        (cx + rx * cos(a).toFloat()) to (cy + ry * sin(a).toFloat())
    }

private operator fun StrokePts.plus(o: StrokePts): StrokePts = ArrayList(this).apply { addAll(o) }

val STROKES: Map<Char, List<StrokePts>> = mapOf(
    // ---- Capital letters
    'A' to listOf(ln(0.5f, 0f, 0f, 1f), ln(0.5f, 0f, 1f, 1f), ln(0.2f, 0.65f, 0.8f, 0.65f)),
    'B' to listOf(
        ln(0.1f, 0f, 0.1f, 1f),
        ln(0.1f, 0f, 0.55f, 0f) + arc(0.55f, 0.25f, 0.37f, 0.25f, -90f, 90f) + ln(0.55f, 0.5f, 0.1f, 0.5f),
        ln(0.1f, 0.5f, 0.58f, 0.5f) + arc(0.58f, 0.75f, 0.4f, 0.25f, -90f, 90f) + ln(0.58f, 1f, 0.1f, 1f),
    ),
    'C' to listOf(arc(0.53f, 0.5f, 0.47f, 0.5f, -40f, -320f)),
    'D' to listOf(ln(0.1f, 0f, 0.1f, 1f), ln(0.1f, 0f, 0.45f, 0f) + arc(0.45f, 0.5f, 0.5f, 0.5f, -90f, 90f) + ln(0.45f, 1f, 0.1f, 1f)),
    'E' to listOf(ln(0.1f, 0f, 0.1f, 1f), ln(0.1f, 0f, 0.92f, 0f), ln(0.1f, 0.5f, 0.82f, 0.5f), ln(0.1f, 1f, 0.92f, 1f)),
    'F' to listOf(ln(0.12f, 0f, 0.12f, 1f), ln(0.12f, 0f, 0.92f, 0f), ln(0.12f, 0.5f, 0.82f, 0.5f)),
    'G' to listOf(arc(0.52f, 0.5f, 0.47f, 0.5f, -40f, -360f) + ln(0.99f, 0.55f, 0.58f, 0.55f)),
    'H' to listOf(ln(0.1f, 0f, 0.1f, 1f), ln(0.9f, 0f, 0.9f, 1f), ln(0.1f, 0.5f, 0.9f, 0.5f)),
    'I' to listOf(ln(0.5f, 0f, 0.5f, 1f)),
    'J' to listOf(ln(0.82f, 0f, 0.82f, 0.7f) + arc(0.46f, 0.7f, 0.36f, 0.3f, 0f, 170f)),
    'K' to listOf(ln(0.12f, 0f, 0.12f, 1f), ln(0.9f, 0f, 0.14f, 0.62f), ln(0.42f, 0.42f, 0.93f, 1f)),
    'L' to listOf(ln(0.12f, 0f, 0.12f, 1f, 0.92f, 1f)),
    'M' to listOf(ln(0.08f, 1f, 0.08f, 0f, 0.5f, 0.78f, 0.92f, 0f, 0.92f, 1f)),
    'N' to listOf(ln(0.1f, 1f, 0.1f, 0f, 0.9f, 1f, 0.9f, 0f)),
    'O' to listOf(arc(0.5f, 0.5f, 0.48f, 0.5f, -90f, -450f)),
    'P' to listOf(ln(0.12f, 0f, 0.12f, 1f), ln(0.12f, 0f, 0.55f, 0f) + arc(0.55f, 0.28f, 0.4f, 0.28f, -90f, 90f) + ln(0.55f, 0.56f, 0.12f, 0.56f)),
    'Q' to listOf(arc(0.5f, 0.47f, 0.48f, 0.47f, -90f, -450f), ln(0.58f, 0.72f, 0.97f, 1f)),
    'R' to listOf(
        ln(0.12f, 0f, 0.12f, 1f),
        ln(0.12f, 0f, 0.52f, 0f) + arc(0.52f, 0.27f, 0.38f, 0.27f, -90f, 90f) + ln(0.52f, 0.54f, 0.12f, 0.54f),
        ln(0.5f, 0.54f, 0.92f, 1f),
    ),
    'S' to listOf(arc(0.5f, 0.26f, 0.4f, 0.25f, -25f, -270f) + arc(0.5f, 0.75f, 0.42f, 0.25f, -90f, 155f)),
    'T' to listOf(ln(0.04f, 0f, 0.96f, 0f), ln(0.5f, 0f, 0.5f, 1f)),
    'U' to listOf(ln(0.1f, 0f, 0.1f, 0.62f) + arc(0.5f, 0.62f, 0.4f, 0.38f, 180f, 0f) + ln(0.9f, 0.62f, 0.9f, 0f)),
    'V' to listOf(ln(0f, 0f, 0.5f, 1f, 1f, 0f)),
    'W' to listOf(ln(0f, 0f, 0.25f, 1f, 0.5f, 0.3f, 0.75f, 1f, 1f, 0f)),
    'X' to listOf(ln(0.02f, 0f, 0.98f, 1f), ln(0.98f, 0f, 0.02f, 1f)),
    'Y' to listOf(ln(0f, 0f, 0.5f, 0.52f), ln(1f, 0f, 0.5f, 0.52f, 0.5f, 1f)),
    'Z' to listOf(ln(0.05f, 0f, 0.95f, 0f, 0.05f, 1f, 0.95f, 1f)),
    // ---- Small letters
    'a' to listOf(
        arc(0.48f, 0.3f, 0.36f, 0.28f, 200f, 360f) + ln(0.84f, 0.3f, 0.84f, 1f),
        arc(0.47f, 0.74f, 0.37f, 0.26f, -10f, -350f),
    ),
    'b' to listOf(ln(0.12f, 0f, 0.12f, 1f), arc(0.52f, 0.7f, 0.4f, 0.3f, 200f, 520f)),
    'c' to listOf(arc(0.54f, 0.5f, 0.46f, 0.5f, -40f, -320f)),
    'd' to listOf(arc(0.46f, 0.7f, 0.4f, 0.3f, -20f, -380f), ln(0.88f, 0f, 0.88f, 1f)),
    'e' to listOf(ln(0.06f, 0.52f, 0.94f, 0.52f) + arc(0.5f, 0.5f, 0.45f, 0.5f, 0f, -320f)),
    'f' to listOf(arc(0.62f, 0.2f, 0.3f, 0.18f, -30f, -180f) + ln(0.32f, 0.2f, 0.32f, 1f), ln(0.04f, 0.38f, 0.82f, 0.38f)),
    'g' to listOf(arc(0.45f, 0.3f, 0.38f, 0.3f, -20f, -380f), ln(0.86f, 0f, 0.86f, 0.76f) + arc(0.5f, 0.76f, 0.36f, 0.24f, 0f, 160f)),
    'h' to listOf(ln(0.12f, 0f, 0.12f, 1f), ln(0.12f, 0.62f) + arc(0.5f, 0.62f, 0.38f, 0.25f, 180f, 360f) + ln(0.88f, 0.62f, 0.88f, 1f)),
    'i' to listOf(ln(0.5f, 0.35f, 0.5f, 1f), ln(0.5f, 0.06f)),
    'j' to listOf(ln(0.62f, 0.35f, 0.62f, 0.85f) + arc(0.32f, 0.85f, 0.3f, 0.15f, 0f, 160f), ln(0.62f, 0.06f)),
    'k' to listOf(ln(0.12f, 0f, 0.12f, 1f), ln(0.86f, 0.38f, 0.14f, 0.76f), ln(0.42f, 0.62f, 0.9f, 1f)),
    'l' to listOf(ln(0.5f, 0f, 0.5f, 1f)),
    'm' to listOf(
        ln(0.08f, 0f, 0.08f, 1f),
        ln(0.08f, 0.32f) + arc(0.29f, 0.32f, 0.21f, 0.3f, 180f, 360f) + ln(0.5f, 0.32f, 0.5f, 1f),
        ln(0.5f, 0.32f) + arc(0.71f, 0.32f, 0.21f, 0.3f, 180f, 360f) + ln(0.92f, 0.32f, 0.92f, 1f),
    ),
    'n' to listOf(ln(0.1f, 0f, 0.1f, 1f), ln(0.1f, 0.36f) + arc(0.5f, 0.36f, 0.4f, 0.34f, 180f, 360f) + ln(0.9f, 0.36f, 0.9f, 1f)),
    'o' to listOf(arc(0.5f, 0.5f, 0.46f, 0.48f, -90f, -450f)),
    'p' to listOf(ln(0.12f, 0f, 0.12f, 1f), arc(0.52f, 0.3f, 0.4f, 0.3f, 200f, 520f)),
    'q' to listOf(arc(0.46f, 0.3f, 0.4f, 0.3f, -20f, -380f), ln(0.88f, 0f, 0.88f, 1f)),
    'r' to listOf(ln(0.15f, 0f, 0.15f, 1f), ln(0.15f, 0.42f) + arc(0.58f, 0.42f, 0.42f, 0.38f, 180f, 290f)),
    's' to listOf(arc(0.5f, 0.26f, 0.4f, 0.25f, -25f, -270f) + arc(0.5f, 0.75f, 0.42f, 0.25f, -90f, 155f)),
    't' to listOf(ln(0.4f, 0f, 0.4f, 0.84f) + arc(0.66f, 0.84f, 0.26f, 0.16f, 180f, 30f), ln(0.04f, 0.3f, 0.86f, 0.3f)),
    'u' to listOf(ln(0.1f, 0f, 0.1f, 0.64f) + arc(0.48f, 0.64f, 0.38f, 0.36f, 180f, 0f), ln(0.88f, 0f, 0.88f, 1f)),
    'v' to listOf(ln(0f, 0f, 0.5f, 1f, 1f, 0f)),
    'w' to listOf(ln(0f, 0f, 0.25f, 1f, 0.5f, 0.3f, 0.75f, 1f, 1f, 0f)),
    'x' to listOf(ln(0.02f, 0f, 0.98f, 1f), ln(0.98f, 0f, 0.02f, 1f)),
    'y' to listOf(ln(0.02f, 0f, 0.5f, 0.62f), ln(0.98f, 0f, 0.3f, 1f)),
    'z' to listOf(ln(0.05f, 0f, 0.95f, 0f, 0.05f, 1f, 0.95f, 1f)),
    // ---- Digits
    '0' to listOf(arc(0.5f, 0.5f, 0.47f, 0.5f, -90f, -450f)),
    '1' to listOf(ln(0.2f, 0.2f, 0.66f, 0f, 0.66f, 1f)),
    '2' to listOf(arc(0.5f, 0.28f, 0.42f, 0.28f, 200f, 380f) + ln(0.9f, 0.4f, 0.06f, 1f, 0.95f, 1f)),
    '3' to listOf(arc(0.5f, 0.26f, 0.4f, 0.25f, 200f, 450f) + arc(0.5f, 0.75f, 0.43f, 0.25f, 270f, 520f)),
    '4' to listOf(ln(0.7f, 0f, 0.05f, 0.7f, 0.96f, 0.7f), ln(0.72f, 0f, 0.72f, 1f)),
    '5' to listOf(ln(0.86f, 0f, 0.2f, 0f, 0.14f, 0.46f) + arc(0.5f, 0.68f, 0.42f, 0.32f, 240f, 520f)),
    '6' to listOf(arc(0.54f, 0.46f, 0.45f, 0.46f, -50f, -180f) + arc(0.5f, 0.7f, 0.42f, 0.3f, 180f, 540f)),
    '7' to listOf(ln(0.04f, 0f, 0.96f, 0f, 0.36f, 1f)),
    '8' to listOf(
        arc(0.5f, 0.25f, 0.37f, 0.25f, -30f, -270f) + arc(0.5f, 0.75f, 0.42f, 0.25f, 270f, 630f) +
            arc(0.5f, 0.25f, 0.37f, 0.25f, 90f, -30f)
    ),
    '9' to listOf(arc(0.5f, 0.32f, 0.42f, 0.32f, 0f, -360f) + ln(0.92f, 0.32f, 0.9f, 0.75f) + arc(0.5f, 0.75f, 0.4f, 0.25f, 0f, 140f)),
)

/** True if every character of [glyph] has writing guides. */
fun hasStrokes(glyph: String) = glyph.isNotEmpty() && glyph.all { it in STROKES }

val STROKE_COLOURS = intArrayOf(0xFF2E9E44.toInt(), 0xFF1E63E9.toInt(), 0xFFFF8F00.toInt(), 0xFF8E24AA.toInt())

/** Strokes of [glyph] in canvas coordinates, using the same layout as the tracing letter. */
fun glyphStrokes(glyph: String, paint: Paint, x: Float, y: Float): List<List<Pair<Float, Float>>> {
    val out = mutableListOf<List<Pair<Float, Float>>>()
    val r = android.graphics.Rect()
    glyph.forEachIndexed { i, ch ->
        val strokes = STROKES[ch] ?: return@forEachIndexed
        val off = paint.measureText(glyph, 0, i)
        paint.getTextBounds(ch.toString(), 0, 1, r)
        val box = RectF(x + off + r.left, y + r.top, x + off + r.right, y + r.bottom)
        strokes.forEach { s -> out.add(s.map { (px, py) -> (box.left + px * box.width()) to (box.top + py * box.height()) }) }
    }
    return out
}

/**
 * Draws numbered start dots and direction arrows for each stroke. If [demo] is between 0 and 1,
 * also draws the part of the strokes written so far, with a moving pencil dot.
 */
fun drawWritingGuides(cv: Canvas, strokes: List<List<Pair<Float, Float>>>, size: Float, demo: Float = -1f) {
    if (strokes.isEmpty()) return
    val arrowGap = size * 0.09f
    val head = size * 0.028f
    val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = size * 0.008f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    val num = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE; textSize = size * 0.045f; textAlign = Paint.Align.CENTER
        typeface = android.graphics.Typeface.DEFAULT_BOLD
    }
    strokes.forEachIndexed { si, s ->
        val col = STROKE_COLOURS[si % STROKE_COLOURS.size]
        line.color = col; fill.color = col
        // arrows along the stroke
        var dist = arrowGap * 0.8f
        var acc = 0f
        for (i in 1 until s.size) {
            val (x0, y0) = s[i - 1]
            val (x1, y1) = s[i]
            val seg = hypot(x1 - x0, y1 - y0)
            while (seg > 0 && acc + seg >= dist) {
                val t = (dist - acc) / seg
                val ax = x0 + (x1 - x0) * t
                val ay = y0 + (y1 - y0) * t
                val ang = atan2(y1 - y0, x1 - x0)
                val p = Path()
                p.moveTo(ax + cos(ang) * head, ay + sin(ang) * head)
                p.lineTo(ax + cos(ang + 2.5f) * head, ay + sin(ang + 2.5f) * head)
                p.lineTo(ax + cos(ang - 2.5f) * head, ay + sin(ang - 2.5f) * head)
                p.close()
                cv.drawPath(p, fill)
                dist += arrowGap
            }
            acc += seg
        }
        // start dot with stroke number
        val (sx, sy) = s.first()
        val r = size * 0.035f
        cv.drawCircle(sx, sy, r, fill)
        cv.drawText("${si + 1}", sx, sy + num.textSize * 0.36f, num)
    }
    if (demo in 0f..1f) {
        // "Show me": draw the strokes up to the current point
        val lens = strokes.map { s -> (1 until s.size).sumOf { i -> hypot(s[i].first - s[i - 1].first, s[i].second - s[i - 1].second).toDouble() }.toFloat() }
        val total = lens.sum().coerceAtLeast(1f)
        var remain = demo * total
        val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = size * 0.05f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
            color = 0xCCFF6B3D.toInt()
        }
        var tip: Pair<Float, Float>? = null
        for ((si, s) in strokes.withIndex()) {
            if (remain <= 0f) break
            val path = Path()
            path.moveTo(s[0].first, s[0].second)
            tip = s[0]
            if (s.size == 1) { remain -= 1f; continue }
            for (i in 1 until s.size) {
                val (x0, y0) = s[i - 1]
                val (x1, y1) = s[i]
                val seg = hypot(x1 - x0, y1 - y0)
                if (remain >= seg) {
                    path.lineTo(x1, y1); remain -= seg; tip = x1 to y1
                } else {
                    val t = remain / seg
                    val px = x0 + (x1 - x0) * t
                    val py = y0 + (y1 - y0) * t
                    path.lineTo(px, py); tip = px to py; remain = 0f
                    break
                }
            }
            cv.drawPath(path, pen)
            if (si == strokes.size - 1) break
        }
        tip?.let { (tx, ty) ->
            fill.color = 0xFFFFD600.toInt()
            cv.drawCircle(tx, ty, size * 0.04f, fill)
            line.color = 0xFF5D4037.toInt()
            cv.drawCircle(tx, ty, size * 0.04f, line)
        }
    }
}

@Suppress("unused")
private fun keep() = min(1, 2)
