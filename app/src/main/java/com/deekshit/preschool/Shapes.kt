package com.deekshit.preschool

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

enum class ShapeKind(val label: L) {
    CIRCLE(L("circle", "వృత్తం", "गोला")),
    SQUARE(L("square", "చతురస్రం", "वर्ग")),
    TRIANGLE(L("triangle", "త్రిభుజం", "त्रिभुज")),
    RECTANGLE(L("rectangle", "దీర్ఘచతురస్రం", "आयत")),
    STAR(L("star", "నక్షత్రం", "तारा")),
    HEART(L("heart", "హృదయం", "दिल")),
}

/** Shape outline fitted inside a box of [size] with a small margin. */
fun shapePath(kind: ShapeKind, size: Size): Path {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val m = min(w, h)
    val p = Path()
    when (kind) {
        ShapeKind.CIRCLE -> p.addOval(Rect(Offset(cx, cy), m * 0.42f))
        ShapeKind.SQUARE -> p.addRect(Rect(cx - m * 0.38f, cy - m * 0.38f, cx + m * 0.38f, cy + m * 0.38f))
        ShapeKind.RECTANGLE -> p.addRect(Rect(cx - m * 0.45f, cy - m * 0.26f, cx + m * 0.45f, cy + m * 0.26f))
        ShapeKind.TRIANGLE -> {
            p.moveTo(cx, cy - m * 0.42f)
            p.lineTo(cx + m * 0.45f, cy + m * 0.38f)
            p.lineTo(cx - m * 0.45f, cy + m * 0.38f)
            p.close()
        }
        ShapeKind.STAR -> {
            val outer = m * 0.46f
            val inner = outer * 0.42f
            for (i in 0 until 10) {
                val r = if (i % 2 == 0) outer else inner
                val a = Math.toRadians(-90.0 + i * 36.0)
                val x = cx + (r * cos(a)).toFloat()
                val y = cy + 0.04f * m + (r * sin(a)).toFloat()
                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            p.close()
        }
        ShapeKind.HEART -> {
            val l = cx - m / 2f
            val t = cy - m / 2f
            p.moveTo(l + m * 0.5f, t + m * 0.88f)
            p.cubicTo(l + m * 0.02f, t + m * 0.55f, l + m * 0.05f, t + m * 0.12f, l + m * 0.5f, t + m * 0.3f)
            p.cubicTo(l + m * 0.95f, t + m * 0.12f, l + m * 0.98f, t + m * 0.55f, l + m * 0.5f, t + m * 0.88f)
            p.close()
        }
    }
    return p
}

class ColourItem(val label: L, val color: Color)

val COLOURS = listOf(
    ColourItem(L("red", "ఎరుపు", "लाल"), Color(0xFFE53935)),
    ColourItem(L("blue", "నీలం", "नीला"), Color(0xFF1E63E9)),
    ColourItem(L("green", "ఆకుపచ్చ", "हरा"), Color(0xFF2E9E44)),
    ColourItem(L("yellow", "పసుపు", "पीला"), Color(0xFFFFD600)),
    ColourItem(L("orange", "నారింజ", "नारंगी"), Color(0xFFFF8F00)),
    ColourItem(L("purple", "ఊదా", "बैंगनी"), Color(0xFF8E24AA)),
    ColourItem(L("pink", "గులాబీ", "गुलाबी"), Color(0xFFFF6FB0)),
    ColourItem(L("brown", "గోధుమ", "भूरा"), Color(0xFF795548)),
    ColourItem(L("black", "నలుపు", "काला"), Color(0xFF212121)),
    ColourItem(L("white", "తెలుపు", "सफ़ेद"), Color(0xFFFFFFFF)),
)

val EMOJIS = listOf(
    "🍎", "🍌", "🐟", "⭐", "🌸", "🚗", "🎈", "🐶", "🐱", "🦋", "🍊", "🐥",
    "⚽", "🍓", "🐘", "🦁", "🐰", "🍇", "🌻", "🐢", "🚌", "🥭", "🦜", "🐄",
)

// ---------------------------------------------------------------- Colouring pictures
// Each part is a closed shape in 0..1 coordinates of a square canvas. Later parts sit on top.

sealed class Part {
    class R(val l: Float, val t: Float, val r: Float, val b: Float) : Part()
    class O(val l: Float, val t: Float, val r: Float, val b: Float) : Part()
    class C(val x: Float, val y: Float, val rad: Float) : Part()
    class P(vararg val pts: Float) : Part()
}

fun partPath(part: Part, s: Float): Path {
    val p = Path()
    when (part) {
        is Part.R -> p.addRect(Rect(part.l * s, part.t * s, part.r * s, part.b * s))
        is Part.O -> p.addOval(Rect(part.l * s, part.t * s, part.r * s, part.b * s))
        is Part.C -> p.addOval(Rect(Offset(part.x * s, part.y * s), part.rad * s))
        is Part.P -> {
            val a = part.pts
            p.moveTo(a[0] * s, a[1] * s)
            var i = 2
            while (i + 1 < a.size) {
                p.lineTo(a[i] * s, a[i + 1] * s); i += 2
            }
            p.close()
        }
    }
    return p
}

class Picture(val name: L, val parts: List<Part>)

private fun petals(): List<Part> {
    val out = mutableListOf<Part>()
    for (i in 0 until 6) {
        val a = Math.toRadians(i * 60.0)
        out.add(Part.C(0.5f + 0.12f * cos(a).toFloat(), 0.33f + 0.12f * sin(a).toFloat(), 0.085f))
    }
    return out
}

val PICTURES = listOf(
    Picture(
        L("House", "ఇల్లు", "घर"), listOf(
            Part.R(0f, 0f, 1f, 0.72f),
            Part.R(0f, 0.72f, 1f, 1f),
            Part.C(0.85f, 0.15f, 0.08f),
            Part.R(0.24f, 0.44f, 0.76f, 0.84f),
            Part.P(0.16f, 0.46f, 0.5f, 0.16f, 0.84f, 0.46f),
            Part.R(0.44f, 0.62f, 0.56f, 0.84f),
            Part.R(0.29f, 0.52f, 0.4f, 0.62f),
            Part.R(0.6f, 0.52f, 0.71f, 0.62f),
        )
    ),
    Picture(
        L("Fish", "చేప", "मछली"), listOf(
            Part.R(0f, 0f, 1f, 1f),
            Part.P(0.66f, 0.5f, 0.92f, 0.3f, 0.92f, 0.7f),
            Part.P(0.38f, 0.36f, 0.5f, 0.2f, 0.58f, 0.37f),
            Part.O(0.16f, 0.32f, 0.72f, 0.68f),
            Part.C(0.3f, 0.46f, 0.035f),
            Part.C(0.14f, 0.2f, 0.035f),
            Part.C(0.08f, 0.1f, 0.025f),
            Part.O(0.3f, 0.78f, 0.7f, 0.95f),
        )
    ),
    Picture(
        L("Flower", "పువ్వు", "फूल"),
        listOf<Part>(Part.R(0f, 0f, 1f, 0.8f), Part.R(0f, 0.8f, 1f, 1f), Part.R(0.48f, 0.4f, 0.52f, 0.86f)) +
            listOf<Part>(Part.O(0.28f, 0.6f, 0.48f, 0.7f), Part.O(0.52f, 0.54f, 0.72f, 0.64f)) +
            petals() + listOf<Part>(Part.C(0.5f, 0.33f, 0.075f), Part.C(0.15f, 0.15f, 0.07f))
    ),
    Picture(
        L("Car", "కారు", "कार"), listOf(
            Part.R(0f, 0f, 1f, 0.75f),
            Part.R(0f, 0.75f, 1f, 1f),
            Part.P(0.3f, 0.52f, 0.38f, 0.34f, 0.66f, 0.34f, 0.74f, 0.52f),
            Part.R(0.12f, 0.5f, 0.88f, 0.72f),
            Part.R(0.41f, 0.38f, 0.63f, 0.5f),
            Part.C(0.3f, 0.73f, 0.08f),
            Part.C(0.7f, 0.73f, 0.08f),
            Part.C(0.86f, 0.58f, 0.025f),
        )
    ),
    Picture(
        L("Tree", "చెట్టు", "पेड़"), listOf(
            Part.R(0f, 0f, 1f, 0.8f),
            Part.R(0f, 0.8f, 1f, 1f),
            Part.C(0.12f, 0.12f, 0.07f),
            Part.R(0.44f, 0.5f, 0.56f, 0.86f),
            Part.C(0.33f, 0.43f, 0.14f),
            Part.C(0.67f, 0.43f, 0.14f),
            Part.C(0.5f, 0.3f, 0.19f),
            Part.C(0.42f, 0.27f, 0.035f),
            Part.C(0.6f, 0.38f, 0.035f),
            Part.C(0.35f, 0.47f, 0.035f),
            Part.C(0.66f, 0.5f, 0.035f),
        )
    ),
    Picture(
        L("Butterfly", "సీతాకోకచిలుక", "तितली"), listOf(
            Part.R(0f, 0f, 1f, 1f),
            Part.P(0.485f, 0.14f, 0.4f, 0.05f, 0.42f, 0.04f, 0.5f, 0.13f),
            Part.P(0.515f, 0.14f, 0.6f, 0.05f, 0.58f, 0.04f, 0.5f, 0.13f),
            Part.O(0.1f, 0.18f, 0.5f, 0.52f),
            Part.O(0.5f, 0.18f, 0.9f, 0.52f),
            Part.O(0.18f, 0.48f, 0.5f, 0.8f),
            Part.O(0.5f, 0.48f, 0.82f, 0.8f),
            Part.C(0.3f, 0.34f, 0.07f),
            Part.C(0.7f, 0.34f, 0.07f),
            Part.C(0.35f, 0.64f, 0.05f),
            Part.C(0.65f, 0.64f, 0.05f),
            Part.O(0.46f, 0.2f, 0.54f, 0.82f),
            Part.C(0.5f, 0.17f, 0.05f),
        )
    ),
    Picture(
        L("Boat", "పడవ", "नाव"), listOf(
            Part.R(0f, 0f, 1f, 0.66f),
            Part.R(0f, 0.66f, 1f, 1f),
            Part.C(0.15f, 0.15f, 0.07f),
            Part.R(0.49f, 0.14f, 0.51f, 0.62f),
            Part.P(0.53f, 0.17f, 0.53f, 0.58f, 0.82f, 0.58f),
            Part.P(0.47f, 0.25f, 0.47f, 0.58f, 0.24f, 0.58f),
            Part.P(0.14f, 0.62f, 0.86f, 0.62f, 0.72f, 0.79f, 0.28f, 0.79f),
            Part.O(0.05f, 0.84f, 0.35f, 0.91f),
            Part.O(0.6f, 0.87f, 0.92f, 0.94f),
        )
    ),
    Picture(
        L("Ice cream", "ఐస్ క్రీమ్", "आइसक्रीम"), listOf(
            Part.R(0f, 0f, 1f, 1f),
            Part.P(0.35f, 0.5f, 0.65f, 0.5f, 0.5f, 0.94f),
            Part.C(0.5f, 0.45f, 0.17f),
            Part.O(0.36f, 0.5f, 0.46f, 0.6f),
            Part.O(0.55f, 0.5f, 0.65f, 0.62f),
            Part.C(0.5f, 0.27f, 0.13f),
            Part.C(0.5f, 0.12f, 0.045f),
        )
    ),
    Picture(
        L("Rocket", "రాకెట్", "रॉकेट"), listOf(
            Part.R(0f, 0f, 1f, 1f),
            Part.C(0.82f, 0.18f, 0.08f),
            Part.C(0.15f, 0.2f, 0.02f),
            Part.C(0.25f, 0.6f, 0.02f),
            Part.C(0.8f, 0.7f, 0.02f),
            Part.P(0.43f, 0.75f, 0.57f, 0.75f, 0.5f, 0.94f),
            Part.P(0.4f, 0.58f, 0.27f, 0.8f, 0.4f, 0.75f),
            Part.P(0.6f, 0.58f, 0.73f, 0.8f, 0.6f, 0.75f),
            Part.R(0.4f, 0.3f, 0.6f, 0.76f),
            Part.P(0.4f, 0.3f, 0.5f, 0.08f, 0.6f, 0.3f),
            Part.C(0.5f, 0.43f, 0.06f),
        )
    ),
    Picture(
        L("Balloons", "బెలూన్లు", "गुब्बारे"), listOf(
            Part.R(0f, 0f, 1f, 0.9f),
            Part.R(0f, 0.9f, 1f, 1f),
            Part.P(0.27f, 0.5f, 0.495f, 0.9f, 0.505f, 0.9f, 0.285f, 0.5f),
            Part.P(0.5f, 0.44f, 0.495f, 0.9f, 0.505f, 0.9f, 0.51f, 0.44f),
            Part.P(0.72f, 0.52f, 0.495f, 0.9f, 0.505f, 0.9f, 0.735f, 0.52f),
            Part.O(0.14f, 0.16f, 0.4f, 0.5f),
            Part.O(0.37f, 0.08f, 0.63f, 0.43f),
            Part.O(0.6f, 0.18f, 0.86f, 0.52f),
            Part.C(0.8f, 0.1f, 0.06f),
        )
    ),
    Picture(
        L("Apple", "ఆపిల్", "सेब"), listOf(
            Part.R(0f, 0f, 1f, 1f),
            Part.R(0.48f, 0.1f, 0.53f, 0.3f),
            Part.O(0.53f, 0.11f, 0.75f, 0.22f),
            Part.O(0.18f, 0.25f, 0.82f, 0.88f),
            Part.O(0.3f, 0.36f, 0.4f, 0.52f),
        )
    ),
    Picture(
        L("Cat", "పిల్లి", "बिल्ली"), listOf(
            Part.R(0f, 0f, 1f, 1f),
            Part.P(0.2f, 0.45f, 0.27f, 0.1f, 0.47f, 0.3f),
            Part.P(0.8f, 0.45f, 0.73f, 0.1f, 0.53f, 0.3f),
            Part.P(0.26f, 0.32f, 0.29f, 0.18f, 0.39f, 0.28f),
            Part.P(0.74f, 0.32f, 0.71f, 0.18f, 0.61f, 0.28f),
            Part.O(0.16f, 0.24f, 0.84f, 0.88f),
            Part.O(0.31f, 0.43f, 0.43f, 0.56f),
            Part.O(0.57f, 0.43f, 0.69f, 0.56f),
            Part.P(0.45f, 0.62f, 0.55f, 0.62f, 0.5f, 0.68f),
            Part.C(0.29f, 0.7f, 0.05f),
            Part.C(0.71f, 0.7f, 0.05f),
        )
    ),
    Picture(
        L("Kite", "గాలిపటం", "पतंग"), listOf(
            Part.R(0f, 0f, 1f, 1f),
            Part.O(0.6f, 0.62f, 0.92f, 0.74f),
            Part.O(0.68f, 0.56f, 0.86f, 0.7f),
            Part.P(0.5f, 0.75f, 0.495f, 0.95f, 0.505f, 0.95f, 0.51f, 0.75f),
            Part.P(0.5f, 0.1f, 0.5f, 0.4f, 0.28f, 0.4f),
            Part.P(0.5f, 0.1f, 0.72f, 0.4f, 0.5f, 0.4f),
            Part.P(0.28f, 0.4f, 0.5f, 0.4f, 0.5f, 0.76f),
            Part.P(0.5f, 0.4f, 0.72f, 0.4f, 0.5f, 0.76f),
            Part.P(0.5f, 0.8f, 0.43f, 0.77f, 0.43f, 0.83f),
            Part.P(0.5f, 0.8f, 0.57f, 0.77f, 0.57f, 0.83f),
            Part.P(0.5f, 0.9f, 0.43f, 0.87f, 0.43f, 0.93f),
            Part.P(0.5f, 0.9f, 0.57f, 0.87f, 0.57f, 0.93f),
        )
    ),
    Picture(
        L("Train", "రైలు", "रेलगाड़ी"), listOf(
            Part.R(0f, 0f, 1f, 0.82f),
            Part.R(0f, 0.82f, 1f, 1f),
            Part.R(0f, 0.84f, 1f, 0.87f),
            Part.C(0.2f, 0.26f, 0.05f),
            Part.C(0.28f, 0.17f, 0.065f),
            Part.R(0.15f, 0.36f, 0.22f, 0.5f),
            Part.R(0.3f, 0.32f, 0.46f, 0.5f),
            Part.R(0.08f, 0.5f, 0.46f, 0.79f),
            Part.R(0.34f, 0.36f, 0.42f, 0.46f),
            Part.R(0.5f, 0.46f, 0.92f, 0.79f),
            Part.R(0.55f, 0.52f, 0.66f, 0.63f),
            Part.R(0.76f, 0.52f, 0.87f, 0.63f),
            Part.C(0.17f, 0.8f, 0.055f),
            Part.C(0.37f, 0.8f, 0.055f),
            Part.C(0.6f, 0.8f, 0.055f),
            Part.C(0.82f, 0.8f, 0.055f),
        )
    ),
    Picture(
        L("Sun", "సూర్యుడు", "सूरज"),
        listOf<Part>(Part.R(0f, 0f, 1f, 1f)) + rays(0.5f, 0.5f, 0.27f, 0.43f, 8) + listOf<Part>(
            Part.C(0.5f, 0.5f, 0.22f), Part.C(0.42f, 0.45f, 0.03f), Part.C(0.58f, 0.45f, 0.03f),
            Part.O(0.4f, 0.55f, 0.6f, 0.63f), Part.O(0.02f, 0.82f, 0.3f, 0.94f), Part.O(0.7f, 0.84f, 0.98f, 0.96f),
        )
    ),
    Picture(
        L("Duck", "బాతు", "बत्तख"), listOf(
            Part.R(0f, 0f, 1f, 0.6f), Part.R(0f, 0.6f, 1f, 1f),
            Part.P(0.22f, 0.56f, 0.1f, 0.42f, 0.3f, 0.5f),
            Part.O(0.18f, 0.44f, 0.74f, 0.74f), Part.C(0.7f, 0.36f, 0.12f),
            Part.P(0.79f, 0.33f, 0.94f, 0.38f, 0.79f, 0.42f), Part.C(0.72f, 0.32f, 0.022f),
            Part.O(0.32f, 0.5f, 0.58f, 0.64f), Part.C(0.12f, 0.12f, 0.07f),
        )
    ),
    Picture(
        L("Snail", "నత్త", "घोंघा"), listOf(
            Part.R(0f, 0f, 1f, 0.75f), Part.R(0f, 0.75f, 1f, 1f),
            Part.P(0.2f, 0.55f, 0.12f, 0.38f, 0.14f, 0.37f, 0.23f, 0.55f),
            Part.P(0.25f, 0.55f, 0.24f, 0.37f, 0.26f, 0.37f, 0.28f, 0.55f),
            Part.O(0.1f, 0.62f, 0.85f, 0.77f), Part.C(0.22f, 0.6f, 0.08f),
            Part.C(0.55f, 0.52f, 0.2f), Part.C(0.57f, 0.52f, 0.13f), Part.C(0.59f, 0.52f, 0.06f),
            Part.C(0.2f, 0.58f, 0.015f), Part.C(0.13f, 0.375f, 0.02f), Part.C(0.25f, 0.37f, 0.02f),
        )
    ),
    Picture(
        L("Turtle", "తాబేలు", "कछुआ"), listOf(
            Part.R(0f, 0f, 1f, 0.72f), Part.R(0f, 0.72f, 1f, 1f),
            Part.O(0.22f, 0.6f, 0.34f, 0.78f), Part.O(0.62f, 0.6f, 0.74f, 0.78f),
            Part.C(0.84f, 0.52f, 0.08f), Part.P(0.15f, 0.6f, 0.06f, 0.64f, 0.15f, 0.66f),
            Part.O(0.14f, 0.32f, 0.86f, 0.68f),
            Part.C(0.38f, 0.46f, 0.07f), Part.C(0.6f, 0.46f, 0.07f), Part.C(0.5f, 0.58f, 0.06f),
            Part.C(0.87f, 0.5f, 0.015f),
        )
    ),
    Picture(
        L("Ladybug", "లేడీబగ్", "लेडीबग"), listOf(
            Part.R(0f, 0f, 1f, 1f), Part.O(0.05f, 0.15f, 0.95f, 0.9f),
            Part.P(0.45f, 0.26f, 0.4f, 0.12f, 0.42f, 0.11f, 0.48f, 0.25f),
            Part.P(0.55f, 0.26f, 0.6f, 0.12f, 0.58f, 0.11f, 0.52f, 0.25f),
            Part.C(0.5f, 0.3f, 0.09f),
            Part.O(0.28f, 0.32f, 0.52f, 0.8f), Part.O(0.48f, 0.32f, 0.72f, 0.8f),
            Part.C(0.38f, 0.45f, 0.04f), Part.C(0.62f, 0.45f, 0.04f), Part.C(0.36f, 0.62f, 0.035f),
            Part.C(0.64f, 0.62f, 0.035f), Part.C(0.42f, 0.73f, 0.025f), Part.C(0.58f, 0.73f, 0.025f),
        )
    ),
    Picture(
        L("Bird", "పక్షి", "चिड़िया"), listOf(
            Part.R(0f, 0f, 1f, 1f), Part.P(0f, 0.72f, 1f, 0.62f, 1f, 0.67f, 0f, 0.77f),
            Part.O(0.75f, 0.55f, 0.9f, 0.63f),
            Part.P(0.3f, 0.55f, 0.12f, 0.62f, 0.16f, 0.68f),
            Part.O(0.28f, 0.4f, 0.66f, 0.66f), Part.C(0.65f, 0.38f, 0.1f),
            Part.P(0.73f, 0.35f, 0.85f, 0.39f, 0.73f, 0.42f), Part.O(0.35f, 0.46f, 0.56f, 0.6f),
            Part.C(0.67f, 0.35f, 0.018f), Part.C(0.15f, 0.15f, 0.07f),
        )
    ),
    Picture(
        L("Owl", "గుడ్లగూబ", "उल्लू"), listOf(
            Part.R(0f, 0f, 1f, 1f), Part.C(0.82f, 0.16f, 0.08f), Part.R(0f, 0.82f, 1f, 0.88f),
            Part.P(0.3f, 0.3f, 0.32f, 0.14f, 0.42f, 0.26f), Part.P(0.7f, 0.3f, 0.68f, 0.14f, 0.58f, 0.26f),
            Part.O(0.26f, 0.2f, 0.74f, 0.86f), Part.O(0.36f, 0.5f, 0.64f, 0.82f),
            Part.C(0.41f, 0.37f, 0.08f), Part.C(0.59f, 0.37f, 0.08f),
            Part.C(0.41f, 0.37f, 0.035f), Part.C(0.59f, 0.37f, 0.035f),
            Part.P(0.47f, 0.45f, 0.53f, 0.45f, 0.5f, 0.52f),
            Part.O(0.38f, 0.82f, 0.46f, 0.88f), Part.O(0.54f, 0.82f, 0.62f, 0.88f),
        )
    ),
    Picture(
        L("Elephant", "ఏనుగు", "हाथी"), listOf(
            Part.R(0f, 0f, 1f, 0.78f), Part.R(0f, 0.78f, 1f, 1f),
            Part.R(0.22f, 0.6f, 0.32f, 0.82f), Part.R(0.36f, 0.6f, 0.46f, 0.82f),
            Part.R(0.5f, 0.6f, 0.6f, 0.82f), Part.R(0.62f, 0.6f, 0.71f, 0.8f),
            Part.P(0.15f, 0.45f, 0.08f, 0.6f, 0.11f, 0.6f),
            Part.O(0.14f, 0.32f, 0.72f, 0.7f),
            Part.P(0.78f, 0.45f, 0.9f, 0.5f, 0.92f, 0.78f, 0.86f, 0.78f, 0.84f, 0.55f, 0.74f, 0.52f),
            Part.C(0.72f, 0.38f, 0.14f), Part.O(0.58f, 0.26f, 0.74f, 0.52f), Part.C(0.77f, 0.34f, 0.018f),
        )
    ),
    Picture(
        L("Rabbit", "కుందేలు", "खरगोश"), listOf(
            Part.R(0f, 0f, 1f, 0.8f), Part.R(0f, 0.8f, 1f, 1f),
            Part.O(0.36f, 0.06f, 0.46f, 0.36f), Part.O(0.54f, 0.06f, 0.64f, 0.36f),
            Part.O(0.385f, 0.1f, 0.435f, 0.32f), Part.O(0.565f, 0.1f, 0.615f, 0.32f),
            Part.O(0.3f, 0.5f, 0.7f, 0.84f), Part.C(0.7f, 0.74f, 0.05f), Part.C(0.5f, 0.42f, 0.15f),
            Part.O(0.4f, 0.6f, 0.6f, 0.8f), Part.C(0.44f, 0.4f, 0.022f), Part.C(0.56f, 0.4f, 0.022f),
            Part.P(0.48f, 0.47f, 0.52f, 0.47f, 0.5f, 0.5f),
            Part.P(0.75f, 0.86f, 0.95f, 0.82f, 0.95f, 0.88f),
        )
    ),
    Picture(
        L("Teddy bear", "టెడ్డీ బేర్", "टेडी बियर"), listOf(
            Part.R(0f, 0f, 1f, 1f), Part.C(0.33f, 0.18f, 0.08f), Part.C(0.67f, 0.18f, 0.08f),
            Part.O(0.16f, 0.5f, 0.34f, 0.7f), Part.O(0.66f, 0.5f, 0.84f, 0.7f),
            Part.C(0.36f, 0.86f, 0.08f), Part.C(0.64f, 0.86f, 0.08f),
            Part.O(0.28f, 0.45f, 0.72f, 0.88f), Part.O(0.38f, 0.55f, 0.62f, 0.8f),
            Part.C(0.5f, 0.32f, 0.18f), Part.O(0.42f, 0.34f, 0.58f, 0.46f), Part.O(0.47f, 0.35f, 0.53f, 0.39f),
            Part.C(0.43f, 0.28f, 0.02f), Part.C(0.57f, 0.28f, 0.02f),
        )
    ),
    Picture(
        L("Night star", "రాత్రి నక్షత్రం", "रात का तारा"), listOf(
            Part.R(0f, 0f, 1f, 1f), Part.C(0.2f, 0.2f, 0.1f), Part.C(0.25f, 0.17f, 0.085f),
            Part.C(0.8f, 0.15f, 0.025f), Part.C(0.15f, 0.72f, 0.025f), Part.C(0.86f, 0.82f, 0.025f), Part.C(0.6f, 0.1f, 0.02f),
            starPart(0.55f, 0.56f, 0.3f),
        )
    ),
    Picture(
        L("Umbrella", "గొడుగు", "छाता"),
        listOf<Part>(
            Part.R(0f, 0f, 1f, 1f),
            Part.O(0.08f, 0.08f, 0.11f, 0.14f), Part.O(0.28f, 0.03f, 0.31f, 0.09f), Part.O(0.84f, 0.1f, 0.87f, 0.16f),
            Part.O(0.13f, 0.36f, 0.16f, 0.42f), Part.O(0.87f, 0.42f, 0.9f, 0.48f), Part.O(0.68f, 0.05f, 0.71f, 0.11f),
            Part.R(0.49f, 0.45f, 0.51f, 0.82f), Part.R(0.42f, 0.8f, 0.51f, 0.83f),
        ) + (0 until 4).map { wedge(0.5f, 0.47f, 0.38f, 180f + it * 45f, 225f + it * 45f) } +
            listOf<Part>(Part.O(0.25f, 0.88f, 0.75f, 0.96f))
    ),
    Picture(
        L("Cupcake", "కప్ కేక్", "कपकेक"), listOf(
            Part.R(0f, 0f, 1f, 1f), Part.P(0.28f, 0.55f, 0.72f, 0.55f, 0.66f, 0.88f, 0.34f, 0.88f),
            Part.O(0.22f, 0.42f, 0.78f, 0.6f), Part.O(0.3f, 0.3f, 0.7f, 0.48f), Part.O(0.38f, 0.2f, 0.62f, 0.34f),
            Part.C(0.5f, 0.16f, 0.05f), Part.P(0.5f, 0.12f, 0.56f, 0.04f, 0.57f, 0.05f, 0.51f, 0.12f),
            Part.R(0.35f, 0.47f, 0.38f, 0.5f), Part.R(0.6f, 0.5f, 0.63f, 0.53f), Part.R(0.45f, 0.38f, 0.48f, 0.41f),
        )
    ),
    Picture(
        L("Truck", "లారీ", "ट्रक"), listOf(
            Part.R(0f, 0f, 1f, 0.76f), Part.R(0f, 0.76f, 1f, 1f),
            Part.R(0.06f, 0.38f, 0.6f, 0.72f),
            Part.P(0.6f, 0.72f, 0.6f, 0.45f, 0.78f, 0.45f, 0.9f, 0.58f, 0.9f, 0.72f),
            Part.P(0.64f, 0.48f, 0.76f, 0.48f, 0.85f, 0.58f, 0.64f, 0.58f),
            Part.C(0.2f, 0.74f, 0.07f), Part.C(0.45f, 0.74f, 0.07f), Part.C(0.76f, 0.74f, 0.07f),
            Part.C(0.88f, 0.65f, 0.02f), Part.C(0.15f, 0.13f, 0.07f),
        )
    ),
    Picture(
        L("Bus", "బస్సు", "बस"), listOf(
            Part.R(0f, 0f, 1f, 0.76f), Part.R(0f, 0.76f, 1f, 1f),
            Part.R(0.06f, 0.32f, 0.92f, 0.72f),
            Part.R(0.1f, 0.38f, 0.24f, 0.5f), Part.R(0.28f, 0.38f, 0.42f, 0.5f),
            Part.R(0.46f, 0.38f, 0.6f, 0.5f), Part.R(0.64f, 0.38f, 0.76f, 0.5f),
            Part.R(0.8f, 0.38f, 0.89f, 0.68f), Part.R(0.06f, 0.56f, 0.8f, 0.6f),
            Part.C(0.24f, 0.74f, 0.07f), Part.C(0.72f, 0.74f, 0.07f), Part.O(0.6f, 0.08f, 0.9f, 0.2f),
        )
    ),
    Picture(
        L("Helicopter", "హెలికాప్టర్", "हेलीकॉप्टर"), listOf(
            Part.R(0f, 0f, 1f, 1f), Part.O(0.05f, 0.72f, 0.35f, 0.84f), Part.O(0.62f, 0.1f, 0.95f, 0.22f),
            Part.R(0.1f, 0.44f, 0.45f, 0.5f), Part.P(0.08f, 0.32f, 0.16f, 0.44f, 0.08f, 0.5f),
            Part.R(0.53f, 0.28f, 0.57f, 0.36f), Part.R(0.25f, 0.25f, 0.85f, 0.29f),
            Part.R(0.38f, 0.7f, 0.75f, 0.73f), Part.R(0.45f, 0.62f, 0.47f, 0.7f), Part.R(0.66f, 0.62f, 0.68f, 0.7f),
            Part.O(0.38f, 0.34f, 0.8f, 0.66f), Part.O(0.6f, 0.38f, 0.76f, 0.52f),
        )
    ),
    Picture(
        L("Aeroplane", "విమానం", "हवाई जहाज़"), listOf(
            Part.R(0f, 0f, 1f, 1f), Part.O(0.05f, 0.1f, 0.35f, 0.22f), Part.O(0.6f, 0.76f, 0.95f, 0.88f),
            Part.P(0.45f, 0.48f, 0.62f, 0.48f, 0.5f, 0.3f), Part.P(0.1f, 0.5f, 0.06f, 0.3f, 0.2f, 0.48f),
            Part.O(0.08f, 0.42f, 0.9f, 0.58f), Part.P(0.42f, 0.52f, 0.6f, 0.52f, 0.48f, 0.75f),
            Part.C(0.55f, 0.48f, 0.02f), Part.C(0.63f, 0.48f, 0.02f), Part.C(0.71f, 0.48f, 0.02f),
            Part.O(0.78f, 0.44f, 0.86f, 0.5f),
        )
    ),
    Picture(
        L("Snowman", "మంచు బొమ్మ", "स्नोमैन"), listOf(
            Part.R(0f, 0f, 1f, 0.75f), Part.R(0f, 0.75f, 1f, 1f),
            Part.C(0.5f, 0.72f, 0.2f), Part.C(0.5f, 0.45f, 0.14f), Part.C(0.5f, 0.24f, 0.1f),
            Part.R(0.36f, 0.13f, 0.64f, 0.16f), Part.R(0.41f, 0.02f, 0.59f, 0.14f),
            Part.P(0.5f, 0.25f, 0.62f, 0.27f, 0.5f, 0.29f),
            Part.C(0.46f, 0.21f, 0.015f), Part.C(0.54f, 0.21f, 0.015f),
            Part.C(0.5f, 0.42f, 0.02f), Part.C(0.5f, 0.5f, 0.02f), Part.R(0.4f, 0.32f, 0.6f, 0.36f),
        )
    ),
    Picture(
        L("Watermelon", "పుచ్చకాయ", "तरबूज़"), listOf(
            Part.R(0f, 0f, 1f, 1f),
            wedge(0.5f, 0.32f, 0.42f, 0f, 180f), wedge(0.5f, 0.32f, 0.35f, 0f, 180f),
            Part.O(0.34f, 0.4f, 0.37f, 0.45f), Part.O(0.46f, 0.46f, 0.49f, 0.51f), Part.O(0.58f, 0.42f, 0.61f, 0.47f),
            Part.O(0.4f, 0.55f, 0.43f, 0.6f), Part.O(0.56f, 0.56f, 0.59f, 0.61f),
        )
    ),
)

/** Big palette for colouring: the 10 named colours plus shades. */
val PALETTE = COLOURS + listOf(
    ColourItem(L("dark red", "ముదురు ఎరుపు", "गहरा लाल"), Color(0xFF8E1B1B)),
    ColourItem(L("light pink", "లేత గులాబీ", "हल्का गुलाबी"), Color(0xFFFFC1DA)),
    ColourItem(L("peach", "పీచ్", "आड़ू"), Color(0xFFFFCBA4)),
    ColourItem(L("cream", "క్రీమ్", "क्रीम"), Color(0xFFFFF3B0)),
    ColourItem(L("light green", "లేత ఆకుపచ్చ", "हल्का हरा"), Color(0xFF9BE08F)),
    ColourItem(L("dark green", "ముదురు ఆకుపచ్చ", "गहरा हरा"), Color(0xFF1B5E20)),
    ColourItem(L("sky blue", "ఆకాశ నీలం", "आसमानी"), Color(0xFF8FD3FF)),
    ColourItem(L("dark blue", "ముదురు నీలం", "गहरा नीला"), Color(0xFF14286B)),
    ColourItem(L("light purple", "లేత ఊదా", "हल्का बैंगनी"), Color(0xFFCDB4F5)),
    ColourItem(L("light brown", "లేత గోధుమ", "हल्का भूरा"), Color(0xFFC89B6D)),
    ColourItem(L("skin colour", "చర్మం రంగు", "त्वचा का रंग"), Color(0xFFE8B48F)),
    ColourItem(L("grey", "బూడిద", "स्लेटी"), Color(0xFF8A8A8A)),
    ColourItem(L("light grey", "లేత బూడిద", "हल्का स्लेटी"), Color(0xFFD6D6D6)),
    ColourItem(L("gold", "బంగారు", "सुनहरा"), Color(0xFFD4A017)),
)

// ---------------------------------------------------------------- Shape helpers for pictures

fun rays(cx: Float, cy: Float, rIn: Float, rOut: Float, n: Int): List<Part> = (0 until n).map { i ->
    val a = Math.toRadians(i * 360.0 / n)
    val w = Math.toRadians(360.0 / n / 4)
    Part.P(
        cx + (rIn * cos(a - w)).toFloat(), cy + (rIn * sin(a - w)).toFloat(),
        cx + (rOut * cos(a)).toFloat(), cy + (rOut * sin(a)).toFloat(),
        cx + (rIn * cos(a + w)).toFloat(), cy + (rIn * sin(a + w)).toFloat(),
    )
}

/** Pie slice from angle a0 to a1 (degrees; 0 = right, 90 = down). */
fun wedge(cx: Float, cy: Float, r: Float, a0: Float, a1: Float, steps: Int = 10): Part {
    val pts = mutableListOf(cx, cy)
    for (i in 0..steps) {
        val a = Math.toRadians((a0 + (a1 - a0) * i / steps).toDouble())
        pts.add(cx + (r * cos(a)).toFloat()); pts.add(cy + (r * sin(a)).toFloat())
    }
    return Part.P(*pts.toFloatArray())
}

fun starPart(cx: Float, cy: Float, r: Float): Part {
    val pts = mutableListOf<Float>()
    for (i in 0 until 10) {
        val rr = if (i % 2 == 0) r else r * 0.42f
        val a = Math.toRadians(-90.0 + i * 36.0)
        pts.add(cx + (rr * cos(a)).toFloat()); pts.add(cy + (rr * sin(a)).toFloat())
    }
    return Part.P(*pts.toFloatArray())
}

// ---------------------------------------------------------------- Movement after colouring

enum class Anim { SWIM, DRIVE, FLY, FLAP, FLOAT, ROCK, BOUNCE, PULSE, SPIN, SWAY, HOP, DRIFT, FALL }

/** Parts [from]..[to] of a picture move together with [kind]. */
class Move(val from: Int, val to: Int, val kind: Anim)

private val MOVES: Map<String, List<Move>> = mapOf(
    "House" to listOf(Move(2, 2, Anim.PULSE), Move(3, 7, Anim.BOUNCE)),
    "Fish" to listOf(Move(1, 4, Anim.SWIM), Move(5, 6, Anim.FLOAT)),
    "Flower" to listOf(Move(2, 11, Anim.SWAY), Move(12, 12, Anim.PULSE)),
    "Car" to listOf(Move(2, 7, Anim.DRIVE)),
    "Tree" to listOf(Move(2, 2, Anim.PULSE), Move(3, 10, Anim.SWAY)),
    "Butterfly" to listOf(Move(1, 12, Anim.FLAP)),
    "Boat" to listOf(Move(2, 2, Anim.PULSE), Move(3, 6, Anim.ROCK), Move(7, 8, Anim.DRIFT)),
    "Ice cream" to listOf(Move(1, 6, Anim.BOUNCE)),
    "Rocket" to listOf(Move(2, 4, Anim.PULSE), Move(5, 10, Anim.FLY)),
    "Balloons" to listOf(Move(2, 7, Anim.FLOAT), Move(8, 8, Anim.PULSE)),
    "Apple" to listOf(Move(1, 4, Anim.BOUNCE)),
    "Cat" to listOf(Move(1, 10, Anim.ROCK)),
    "Kite" to listOf(Move(1, 2, Anim.DRIFT), Move(3, 11, Anim.SWAY)),
    "Train" to listOf(Move(3, 4, Anim.FLOAT), Move(5, 15, Anim.DRIVE)),
    "Sun" to listOf(Move(1, 8, Anim.SPIN), Move(9, 12, Anim.PULSE), Move(13, 14, Anim.DRIFT)),
    "Duck" to listOf(Move(2, 7, Anim.SWIM), Move(8, 8, Anim.PULSE)),
    "Snail" to listOf(Move(2, 11, Anim.DRIFT)),
    "Turtle" to listOf(Move(2, 11, Anim.DRIFT)),
    "Ladybug" to listOf(Move(2, 12, Anim.ROCK)),
    "Bird" to listOf(Move(3, 8, Anim.HOP), Move(9, 9, Anim.PULSE)),
    "Owl" to listOf(Move(1, 1, Anim.PULSE), Move(3, 13, Anim.ROCK)),
    "Elephant" to listOf(Move(2, 11, Anim.HOP)),
    "Rabbit" to listOf(Move(2, 12, Anim.HOP)),
    "Teddy bear" to listOf(Move(1, 13, Anim.ROCK)),
    "Night star" to listOf(Move(1, 2, Anim.FLOAT), Move(3, 6, Anim.PULSE), Move(7, 7, Anim.SPIN)),
    "Umbrella" to listOf(Move(1, 6, Anim.FALL), Move(7, 12, Anim.ROCK)),
    "Cupcake" to listOf(Move(1, 9, Anim.BOUNCE)),
    "Truck" to listOf(Move(2, 8, Anim.DRIVE), Move(9, 9, Anim.PULSE)),
    "Bus" to listOf(Move(2, 10, Anim.DRIVE), Move(11, 11, Anim.DRIFT)),
    "Helicopter" to listOf(Move(1, 2, Anim.DRIFT), Move(3, 11, Anim.FLOAT)),
    "Aeroplane" to listOf(Move(1, 2, Anim.DRIFT), Move(3, 10, Anim.SWIM)),
    "Snowman" to listOf(Move(2, 12, Anim.ROCK)),
    "Watermelon" to listOf(Move(1, 7, Anim.BOUNCE)),
)

val Picture.moves: List<Move>
    get() = MOVES[name.en] ?: listOf(Move(1, parts.size - 1, Anim.BOUNCE))
