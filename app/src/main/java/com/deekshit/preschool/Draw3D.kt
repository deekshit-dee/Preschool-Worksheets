package com.deekshit.preschool

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import kotlin.math.max
import kotlin.math.min

fun Color.lighter(k: Float) = lerp(this, Color.White, k)
fun Color.darker(k: Float) = lerp(this, Color.Black, k)

/** Fills a picture part with light-and-shade and a soft shadow, so it looks 3D. */
fun DrawScope.drawShadedPart(p: Path, c: Color, side: Float, outline: Boolean = true) {
    val b = p.getBounds()
    val background = b.width > side * 0.85f || b.height > side * 0.85f
    if (!background) {
        translate(side * 0.012f, side * 0.016f) { drawPath(p, Color.Black.copy(alpha = 0.16f)) }
    }
    val brush = if (background) {
        Brush.verticalGradient(listOf(c.lighter(0.18f), c.darker(0.12f)), startY = b.top, endY = b.bottom)
    } else {
        Brush.radialGradient(
            listOf(c.lighter(0.55f), c, c.darker(0.3f)),
            center = Offset(b.left + b.width * 0.35f, b.top + b.height * 0.3f),
            radius = max(max(b.width, b.height), 1f) * 0.85f
        )
    }
    drawPath(p, brush)
    if (outline) drawPath(p, Ink, style = Stroke(width = max(1.5f, side * 0.006f), join = StrokeJoin.Round))
}

/** Draws a whole colouring picture (3D shaded), optionally with its movement at time t. */
fun DrawScope.drawPicture(pic: Picture, fills: List<Color>, side: Float, playing: Boolean = false, t: Float = 0f) {
    val paths = pic.parts.map { partPath(it, side) }
    val moves = pic.moves
    val bounds = moves.map { m -> groupBounds(paths, m.from, m.to) }
    paths.forEachIndexed { i, p ->
        val c = fills.getOrElse(i) { Color.White }
        val mi = if (playing) moves.indexOfFirst { i in it.from..it.to } else -1
        if (mi >= 0) {
            withTransform({ applyMove(moves[mi].kind, t, side, bounds[mi]) }) { drawShadedPart(p, c, side) }
        } else {
            drawShadedPart(p, c, side)
        }
    }
}

/** Ready-made colours for a picture (used by the jigsaw). */
fun autoColours(pic: Picture, seed: Int): List<Color> {
    val nice = listOf(
        0xFFE53935, 0xFF1E63E9, 0xFF2E9E44, 0xFFFFD600, 0xFFFF8F00, 0xFF8E24AA,
        0xFFFF6FB0, 0xFF795548, 0xFF8FD3FF, 0xFF9BE08F, 0xFFFFCBA4, 0xFFD4A017
    ).map { Color(it) }
    return pic.parts.indices.map { i ->
        if (i == 0) Color(0xFFBDE3FF) else nice[(i * 5 + seed) % nice.size]
    }
}

// ---------------------------------------------------------------- 3D solids

enum class Solid(val label: L) {
    SPHERE(L("ball (sphere)", "బంతి (గోళం)", "गेंद (गोलक)")),
    CUBE(L("cube", "ఘనం", "घन")),
    CYLINDER(L("cylinder", "స్థూపం", "बेलन")),
    CONE(L("cone", "శంఖువు", "शंकु")),
    PYRAMID(L("pyramid", "పిరమిడ్", "पिरामिड")),
}

fun DrawScope.drawSolid(kind: Solid, c: Color) {
    val w = size.width
    val h = size.height
    val m = min(w, h)
    val cx = w / 2f
    val light = c.lighter(0.45f)
    val dark = c.darker(0.35f)
    val line = Stroke(width = 3f, join = StrokeJoin.Round)
    drawOval(Color.Black.copy(alpha = 0.15f), topLeft = Offset(cx - m * 0.38f, h * 0.84f), size = Size(m * 0.76f, m * 0.1f))
    when (kind) {
        Solid.SPHERE -> {
            val r = m * 0.38f
            val ctr = Offset(cx, h * 0.48f)
            drawCircle(
                Brush.radialGradient(listOf(c.lighter(0.75f), c, dark), center = Offset(ctr.x - r * 0.35f, ctr.y - r * 0.4f), radius = r * 1.5f),
                r, ctr
            )
            drawCircle(Ink, r, ctr, style = line)
        }
        Solid.CUBE -> {
            val s = m * 0.5f
            val d = m * 0.2f
            val x0 = cx - (s + d) / 2f
            val y0 = h * 0.88f - s
            val top = Path().apply { moveTo(x0, y0); lineTo(x0 + d, y0 - d); lineTo(x0 + s + d, y0 - d); lineTo(x0 + s, y0); close() }
            val right = Path().apply { moveTo(x0 + s, y0); lineTo(x0 + s + d, y0 - d); lineTo(x0 + s + d, y0 + s - d); lineTo(x0 + s, y0 + s); close() }
            drawRect(c, Offset(x0, y0), Size(s, s))
            drawPath(top, light)
            drawPath(right, dark)
            drawRect(Ink, Offset(x0, y0), Size(s, s), style = line)
            drawPath(top, Ink, style = line)
            drawPath(right, Ink, style = line)
        }
        Solid.CYLINDER -> {
            val rw = m * 0.28f
            val eh = m * 0.09f
            val top = h * 0.2f
            val bot = h * 0.8f
            val body = Brush.horizontalGradient(listOf(dark, light, c, dark), startX = cx - rw, endX = cx + rw)
            drawOval(body, topLeft = Offset(cx - rw, bot - eh), size = Size(2 * rw, 2 * eh))
            drawRect(body, Offset(cx - rw, top), Size(2 * rw, bot - top))
            drawOval(light, topLeft = Offset(cx - rw, top - eh), size = Size(2 * rw, 2 * eh))
            drawOval(Ink, topLeft = Offset(cx - rw, top - eh), size = Size(2 * rw, 2 * eh), style = line)
            drawLine(Ink, Offset(cx - rw, top), Offset(cx - rw, bot), 3f)
            drawLine(Ink, Offset(cx + rw, top), Offset(cx + rw, bot), 3f)
            drawArc(Ink, 0f, 180f, false, topLeft = Offset(cx - rw, bot - eh), size = Size(2 * rw, 2 * eh), style = line)
        }
        Solid.CONE -> {
            val rw = m * 0.32f
            val eh = m * 0.09f
            val bot = h * 0.8f
            val body = Brush.horizontalGradient(listOf(dark, light, c, dark), startX = cx - rw, endX = cx + rw)
            drawOval(body, topLeft = Offset(cx - rw, bot - eh), size = Size(2 * rw, 2 * eh))
            val tri = Path().apply { moveTo(cx, h * 0.1f); lineTo(cx + rw, bot); lineTo(cx - rw, bot); close() }
            drawPath(tri, body)
            drawLine(Ink, Offset(cx, h * 0.1f), Offset(cx - rw, bot), 3f)
            drawLine(Ink, Offset(cx, h * 0.1f), Offset(cx + rw, bot), 3f)
            drawArc(Ink, 0f, 180f, false, topLeft = Offset(cx - rw, bot - eh), size = Size(2 * rw, 2 * eh), style = line)
        }
        Solid.PYRAMID -> {
            val apex = Offset(cx, h * 0.1f)
            val fl = Offset(cx - m * 0.4f, h * 0.8f)
            val fr = Offset(cx + m * 0.12f, h * 0.87f)
            val br = Offset(cx + m * 0.4f, h * 0.74f)
            val left = Path().apply { moveTo(apex.x, apex.y); lineTo(fl.x, fl.y); lineTo(fr.x, fr.y); close() }
            val right = Path().apply { moveTo(apex.x, apex.y); lineTo(fr.x, fr.y); lineTo(br.x, br.y); close() }
            drawPath(left, Brush.linearGradient(listOf(light, c), start = apex, end = fl))
            drawPath(right, dark)
            drawPath(left, Ink, style = line)
            drawPath(right, Ink, style = line)
        }
    }
}
