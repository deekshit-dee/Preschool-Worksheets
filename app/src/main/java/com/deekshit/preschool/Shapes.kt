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
