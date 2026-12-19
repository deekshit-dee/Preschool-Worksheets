package com.deekshit.preschool

import android.graphics.Bitmap
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Region
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.key
import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawTransform
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.min

// ---------------------------------------------------------------- Letter sets

class GlyphSet(val label: String, val items: List<String>)

val EN_CAPS = ('A'..'Z').map { it.toString() }
val EN_SMALL = ('a'..'z').map { it.toString() }
val NUMBERS = (0..10).map { it.toString() }
val TE_VOWELS = "అ ఆ ఇ ఈ ఉ ఊ ఋ ఎ ఏ ఐ ఒ ఓ ఔ అం అః".split(" ")
val TE_CONS = "క ఖ గ ఘ ఙ చ ఛ జ ఝ ఞ ట ఠ డ ఢ ణ త థ ద ధ న ప ఫ బ భ మ య ర ల వ శ ష స హ ళ క్ష ఱ".split(" ")
val HI_VOWELS = "अ आ इ ई उ ऊ ऋ ए ऐ ओ औ अं अः".split(" ")
val HI_CONS = "क ख ग घ ङ च छ ज झ ञ ट ठ ड ढ ण त थ द ध न प फ ब भ म य र ल व श ष स ह क्ष त्र ज्ञ".split(" ")

/** Letter sets for tracing at a letters level: capitals + vowels first, small letters and consonants from UKG. */
fun letterSets(lang: Lang, level: Int = 4): List<GlyphSet> {
    val en = if (level >= 3) listOf(GlyphSet("A B C", EN_CAPS), GlyphSet("a b c", EN_SMALL)) else listOf(GlyphSet("A B C", EN_CAPS))
    return when (lang) {
        Lang.TE -> listOf(GlyphSet("అ ఆ ఇ", TE_VOWELS)) + (if (level >= 3) listOf(GlyphSet("క ఖ గ", TE_CONS)) else emptyList()) + en
        Lang.HI -> listOf(GlyphSet("अ आ इ", HI_VOWELS)) + (if (level >= 3) listOf(GlyphSet("क ख ग", HI_CONS)) else emptyList()) + en
        Lang.EN -> en
    }
}

/** Paint and position that fit [glyph] into a w×h box (used for drawing, scoring and PDFs). */
fun glyphLayout(glyph: String, w: Float, h: Float, fill: Float = 0.78f): Triple<Paint, Float, Float> {
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    p.typeface = Typeface.DEFAULT_BOLD
    p.textSize = min(w, h) * 0.7f
    val b = android.graphics.Rect()
    p.getTextBounds(glyph, 0, glyph.length, b)
    val k = min(w * fill / b.width().coerceAtLeast(1), h * fill / b.height().coerceAtLeast(1))
    p.textSize = p.textSize * k
    p.getTextBounds(glyph, 0, glyph.length, b)
    val x = (w - b.width()) / 2f - b.left
    val y = (h - b.height()) / 2f - b.top
    return Triple(p, x, y)
}

/** Returns (coverage of the letter, share of the child's ink that stayed on the letter). */
fun scoreTrace(glyph: String, w: Int, h: Int, strokes: List<List<Offset>>, strokePx: Float): Pair<Float, Float> {
    if (w <= 0 || h <= 0 || strokes.isEmpty()) return 0f to 0f
    val k = 0.5f
    val bw = (w * k).toInt().coerceAtLeast(1)
    val bh = (h * k).toInt().coerceAtLeast(1)
    val (paint, x, y) = glyphLayout(glyph, w.toFloat(), h.toFloat())

    val glyphBmp = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888)
    android.graphics.Canvas(glyphBmp).apply { scale(k, k); drawText(glyph, x, y, paint) }

    val tolPaint = Paint(paint).apply { style = Paint.Style.FILL_AND_STROKE; strokeWidth = strokePx * 1.1f }
    val tolBmp = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888)
    android.graphics.Canvas(tolBmp).apply { scale(k, k); drawText(glyph, x, y, tolPaint) }

    val inkPaint = Paint().apply {
        style = Paint.Style.STROKE; strokeWidth = strokePx; strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND; color = android.graphics.Color.BLACK
    }
    val inkBmp = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888)
    val ic = android.graphics.Canvas(inkBmp)
    ic.scale(k, k)
    strokes.forEach { pts ->
        if (pts.isEmpty()) return@forEach
        val path = android.graphics.Path()
        path.moveTo(pts[0].x, pts[0].y)
        if (pts.size == 1) path.lineTo(pts[0].x + 0.1f, pts[0].y)
        for (i in 1 until pts.size) path.lineTo(pts[i].x, pts[i].y)
        ic.drawPath(path, inkPaint)
    }

    var g = 0; var gHit = 0; var ink = 0; var inkOn = 0
    val step = 2
    var yy = 0
    while (yy < bh) {
        var xx = 0
        while (xx < bw) {
            val isGlyph = (glyphBmp.getPixel(xx, yy) ushr 24) > 60
            val isInk = (inkBmp.getPixel(xx, yy) ushr 24) > 60
            if (isGlyph) { g++; if (isInk) gHit++ }
            if (isInk) { ink++; if ((tolBmp.getPixel(xx, yy) ushr 24) > 0) inkOn++ }
            xx += step
        }
        yy += step
    }
    glyphBmp.recycle(); tolBmp.recycle(); inkBmp.recycle()
    val coverage = if (g == 0) 0f else gHit.toFloat() / g
    val accuracy = if (ink == 0) 0f else inkOn.toFloat() / ink
    return coverage to accuracy
}

// ---------------------------------------------------------------- Tracing

@Composable
fun TracingScreen(s: AppState, numbers: Boolean) {
    val act = if (numbers) Act.TRACE_NUMBERS else Act.TRACE_LETTERS
    val sets = if (numbers) numberSets(s.lvl(Subject.NUMBERS)) else letterSets(s.lang, s.lvl(Subject.LETTERS))
    // Start at a letter chosen by the day plan, if any
    val startPos = remember {
        s.traceGlyph?.let { g ->
            val si = sets.indexOfFirst { g in it.items }
            if (si >= 0) si to sets[si].items.indexOf(g) else null
        }
    }
    var setIdx by remember { mutableIntStateOf(startPos?.first ?: 0) }
    val set = sets[setIdx.coerceIn(0, sets.size - 1)]
    var idx by remember(setIdx) { mutableIntStateOf(if (startPos != null && startPos.first == setIdx) startPos.second else 0) }
    val glyph = set.items[idx.coerceIn(0, set.items.size - 1)]
    val demo = remember { Animatable(-1f) }
    val scope = rememberCoroutineScope()
    val guided = hasStrokes(glyph)
    fun showMe() {
        if (!guided) return
        scope.launch {
            demo.snapTo(0f)
            demo.animateTo(1f, tween(durationMillis = 1800 + 900 * (STROKES[glyph.first()]?.size ?: 1) * glyph.length, easing = LinearEasing))
            delay(700)
            demo.snapTo(-1f)
        }
    }
    LaunchedEffect(Unit) { s.traceGlyph = null }
    val strokes = remember(glyph) { mutableStateListOf<SnapshotStateList<Offset>>() }
    var board by remember { mutableStateOf(IntSize.Zero) }
    var celebrate by remember { mutableStateOf(false) }
    var message by remember(glyph) { mutableStateOf(s.t(S.traceHint)) }
    val strokePx = with(LocalDensity.current) { 24.dp.toPx() }
    val inkColor = Color(0xFFFF6B3D)

    LaunchedEffect(glyph) {
        s.sayText(spokenGlyph(glyph, s.lang))
        delay(900)
        showMe()
    }
    LaunchedEffect(celebrate) {
        if (celebrate) {
            delay(1300); celebrate = false
            idx = (idx + 1) % set.items.size
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            TopBar(s, act.emoji + " " + s.t(act.title))
            if (sets.size > 1) {
                Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp)) {
                    sets.forEachIndexed { i, g -> Chip(g.label, i == setIdx) { setIdx = i } }
                }
            }
            Text(message, Modifier.fillMaxWidth().padding(8.dp), fontSize = 20.sp, color = Ink,
                textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
            Box(
                Modifier.fillMaxWidth().aspectRatio(1f).padding(12.dp).clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
            ) {
                Canvas(
                    Modifier.fillMaxSize().onSizeChanged { board = it }.pointerInput(glyph) {
                        detectDragGestures(
                            onDragStart = { o -> strokes.add(mutableStateListOf(o)) },
                            onDrag = { change, _ -> change.consume(); strokes.lastOrNull()?.add(change.position) }
                        )
                    }
                ) {
                    drawIntoCanvas { c ->
                        val (p, x, y) = glyphLayout(glyph, size.width, size.height)
                        p.color = 0xFFE6E6F5.toInt()
                        c.nativeCanvas.drawText(glyph, x, y, p)
                        p.style = Paint.Style.STROKE
                        p.strokeWidth = 5f
                        p.pathEffect = DashPathEffect(floatArrayOf(20f, 14f), 0f)
                        p.color = 0xFF8C8CC4.toInt()
                        c.nativeCanvas.drawText(glyph, x, y, p)
                        if (guided) {
                            val (gp, gx, gy) = glyphLayout(glyph, size.width, size.height)
                            drawWritingGuides(c.nativeCanvas, glyphStrokes(glyph, gp, gx, gy), size.minDimension, demo.value)
                        }
                    }
                    strokes.forEach { st ->
                        if (st.size == 1) {
                            drawCircle(inkColor, strokePx / 2f, st[0])
                        } else if (st.size > 1) {
                            val path = Path()
                            path.moveTo(st[0].x, st[0].y)
                            for (i in 1 until st.size) path.lineTo(st[i].x, st[i].y)
                            drawPath(path, inkColor.copy(alpha = 0.85f),
                                style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        }
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoundIcon("◀") { idx = (idx - 1 + set.items.size) % set.items.size }
                RoundIcon("🔊") { s.sayText(spokenGlyph(glyph, s.lang)) }
                if (guided) RoundIcon("👆") { showMe() }
                BigButton(s.t(S.clear), color = Color.Gray, modifier = Modifier.weight(1f)) { strokes.clear() }
                RoundIcon("▶") { idx = (idx + 1) % set.items.size }
            }
            Spacer(Modifier.height(8.dp))
            BigButton("✔ " + s.t(S.check), color = Good, modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                val (cov, acc) = scoreTrace(glyph, board.width, board.height, strokes.map { it.toList() }, strokePx)
                when {
                    cov >= 0.5f && acc >= 0.55f -> {
                        message = s.t(S.great); s.say(S.great); s.award(act); celebrate = true
                    }
                    acc < 0.55f && strokes.isNotEmpty() -> { message = s.t(S.stayOnLine); s.say(S.stayOnLine); strokes.clear() }
                    else -> { message = s.t(S.traceMore); s.say(S.traceMore) }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        Celebrate(celebrate)
    }
}

@Composable
fun RoundIcon(text: String, onClick: () -> Unit) {
    Box(
        Modifier.size(56.dp).clip(CircleShape).background(Color.White).border(2.dp, Indigo, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text(text, fontSize = 24.sp, color = Indigo) }
}

// ---------------------------------------------------------------- Choice games

class Round<T>(
    val prompt: String,
    val options: List<T>,
    val answer: T,
    val praise: String,
    /** What the voice says at the start; null = the prompt, "" = say nothing (the header speaks). */
    val speak: String? = null,
) {
    /** True once the child has picked the right answer. */
    val solved = androidx.compose.runtime.mutableStateOf(false)
}

@Composable
fun <T> ChoiceGame(
    s: AppState,
    act: Act,
    columns: Int,
    makeRound: () -> Round<T>,
    header: @Composable (Round<T>) -> Unit,
    option: @Composable (T) -> Unit,
    extra: @Composable () -> Unit = {},
    game: String? = null,
    title: String? = null,
    tileHeight: Float = 1f,
) {
    var n by remember { mutableIntStateOf(0) }
    val r = remember(n) { makeRound() }
    var wrong by remember(n) { mutableStateOf(setOf<Int>()) }
    var won by remember(n) { mutableStateOf(false) }

    LaunchedEffect(n) { val sp = r.speak ?: r.prompt; if (sp.isNotEmpty()) s.sayText(sp) }
    LaunchedEffect(won) { if (won) { delay(1500); n++ } }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            TopBar(s, title ?: (act.emoji + " " + s.t(act.title)))
            extra()
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(r.prompt, Modifier.weight(1f), fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
                RoundIcon("🔊") { s.sayText(r.speak?.takeIf { it.isNotEmpty() } ?: r.prompt) }
            }
            header(r)
            Spacer(Modifier.height(8.dp))
            r.options.withIndex().toList().chunked(columns).forEach { row ->
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                    row.forEach { (i, opt) ->
                        val border = when {
                            won && opt == r.answer -> Good
                            i in wrong -> Bad
                            else -> Color(0xFFDADAEA)
                        }
                        Box(
                            Modifier.weight(1f).aspectRatio(1f / tileHeight).padding(6.dp).clip(RoundedCornerShape(22.dp))
                                .background(if (i in wrong) Color(0xFFFFEBEE) else Color.White)
                                .border(4.dp, border, RoundedCornerShape(22.dp))
                                .clickable {
                                    if (won) return@clickable
                                    if (opt == r.answer) {
                                        won = true; r.solved.value = true
                                        Sound.happy(); s.award(act, 1, game); s.sayText(r.praise)
                                    } else {
                                        wrong = wrong + i; Sound.soft(); s.say(S.tryAgain)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) { option(opt) }
                    }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        Celebrate(won)
    }
}

@Composable
fun CountingScreen(s: AppState) {
    val maxN = maxCount(s.lvl(Subject.NUMBERS))
    val emoji = remember { arrayOf(EMOJIS.random()) }
    ChoiceGame(
        s, Act.COUNTING, columns = 3,
        makeRound = {
            emoji[0] = EMOJIS.random()
            val n = (1..maxN).random()
            val others = (1..maxN).filter { it != n }.shuffled().take(2)
            Round(s.t(S.countPrompt), (others + n).shuffled(), n, "$n! " + s.t(S.great))
        },
        header = { r ->
            Column(
                Modifier.fillMaxWidth().padding(12.dp).clip(RoundedCornerShape(22.dp)).background(Color(0xFFFFF0F0))
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                List(r.answer) { emoji[0] }.chunked(5).forEach { row ->
                    Row { row.forEach { Text(it, fontSize = if (r.answer > 10) 32.sp else 40.sp, modifier = Modifier.padding(4.dp)) } }
                }
            }
        },
        option = { Text("$it", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = Indigo) }
    )
}

enum class MatchMode(val label: L) {
    SAME(S.samePicture), SHADOW(S.shadow), COUNT(S.numberCount), LETTERS(S.bigSmall), OUTLINE(S.shapeOutline)
}

/** Draws its content as a solid black silhouette. */
fun Modifier.silhouette(): Modifier = this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent {
        drawContent()
        drawRect(Color(0xFF263238), blendMode = BlendMode.SrcIn)
    }

@Composable
fun MatchingScreen(s: AppState) {
    val count = if (s.lvl(Subject.THINKING) <= 2) 4 else 6
    val cols = if (count == 4) 2 else 3
    var mode by remember { mutableStateOf(MatchMode.SAME) }
    val modeChips: @Composable () -> Unit = {
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp)) {
            MatchMode.entries.forEach { m -> Chip(s.t(m.label), mode == m) { mode = m } }
        }
    }
    val bigTile: @Composable (@Composable () -> Unit) -> Unit = { inner ->
        Box(Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier.size(140.dp).clip(RoundedCornerShape(26.dp)).background(Color(0xFFD9F2C7)),
                contentAlignment = Alignment.Center
            ) { inner() }
        }
    }
    key(mode) {
        when (mode) {
            MatchMode.SAME -> ChoiceGame(
                s, Act.MATCHING, cols,
                makeRound = {
                    val pick = EMOJIS.shuffled().take(count)
                    Round(s.t(S.matchPrompt), pick, pick.random(), s.t(S.great))
                },
                header = { r -> bigTile { Text(r.answer, fontSize = 80.sp) } },
                option = { Text(it, fontSize = 56.sp) },
                extra = modeChips
            )
            MatchMode.SHADOW -> ChoiceGame(
                s, Act.MATCHING, cols,
                makeRound = {
                    val pick = EMOJIS.shuffled().take(count)
                    Round(s.t(S.shadowPrompt), pick, pick.random(), s.t(S.great))
                },
                header = { r -> bigTile { Text(r.answer, fontSize = 84.sp, modifier = Modifier.silhouette()) } },
                option = { Text(it, fontSize = 56.sp) },
                extra = modeChips
            )
            MatchMode.COUNT -> {
                val maxN = minOf(10, maxCount(s.lvl(Subject.NUMBERS)))
                val emoji = remember { arrayOf(EMOJIS.random()) }
                ChoiceGame(
                    s, Act.MATCHING, 2,
                    makeRound = {
                        emoji[0] = EMOJIS.random()
                        val opts = (1..maxN).shuffled().take(4)
                        val n = opts.random()
                        Round(String.format(S.countMatchPrompt.get(s.lang), n), opts, n, "$n! " + s.t(S.great))
                    },
                    header = { r -> bigTile { Text("${r.answer}", fontSize = 84.sp, fontWeight = FontWeight.Bold, color = Indigo) } },
                    option = { n ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            List(n) { emoji[0] }.chunked(4).forEach { row ->
                                Row { row.forEach { Text(it, fontSize = 22.sp) } }
                            }
                        }
                    },
                    extra = modeChips
                )
            }
            MatchMode.LETTERS -> ChoiceGame(
                s, Act.MATCHING, cols,
                makeRound = {
                    val pick = EN_SMALL.shuffled().take(count)
                    val ans = pick.random()
                    Round(String.format(S.smallLetterPrompt.get(s.lang), ans.uppercase()), pick, ans, ans.uppercase() + ", " + ans + ". " + s.t(S.great))
                },
                header = { r -> bigTile { Text(r.answer.uppercase(), fontSize = 84.sp, fontWeight = FontWeight.Bold, color = Indigo) } },
                option = { Text(it, fontSize = 52.sp, fontWeight = FontWeight.Bold, color = Ink) },
                extra = modeChips
            )
            MatchMode.OUTLINE -> {
                val palette = COLOURS.filter { it.color != Color.White && it.color != Color(0xFF212121) }
                ChoiceGame(
                    s, Act.MATCHING, 2,
                    makeRound = {
                        val kinds = ShapeKind.entries.shuffled().take(4)
                        val ans = kinds.random()
                        Round(s.t(S.outlinePrompt), kinds, ans, ans.label.get(s.lang) + ". " + s.t(S.great))
                    },
                    header = { r ->
                        bigTile {
                            Canvas(Modifier.fillMaxSize().padding(16.dp)) {
                                drawPath(shapePath(r.answer, size), Ink,
                                    style = Stroke(width = 8f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f))))
                            }
                        }
                    },
                    option = { kind ->
                        val col = palette[kind.ordinal % palette.size].color
                        Canvas(Modifier.fillMaxSize().padding(14.dp)) { drawPath(shapePath(kind, size), col) }
                    },
                    extra = modeChips
                )
            }
        }
    }
}

@Composable
fun ShapesScreen(s: AppState) {
    val palette = COLOURS.filter { it.color != Color.White && it.color != Color(0xFF212121) }
    var solid by remember { mutableStateOf(false) }
    val chips: @Composable () -> Unit = {
        Row(Modifier.padding(horizontal = 8.dp)) {
            Chip("🔺 " + s.t(S.flatShapes), !solid) { solid = false }
            if (s.lvl(Subject.SHAPES) >= 3) Chip("🧊 " + s.t(S.shapes3d), solid) { solid = true }
        }
    }
    key(solid) {
        if (!solid) {
            ChoiceGame(
                s, Act.SHAPES, columns = 2,
                makeRound = {
                    val kinds = shapesFor(s.lvl(Subject.SHAPES)).shuffled().take(4)
                    val cols = palette.shuffled()
                    val opts = kinds.mapIndexed { i, k -> k to cols[i % cols.size].color }
                    val ans = opts.random()
                    Round(String.format(S.wherePrompt.get(s.lang), ans.first.label.get(s.lang)), opts, ans,
                        ans.first.label.get(s.lang) + ". " + s.t(S.great))
                },
                header = {},
                option = { (kind, color) ->
                    Canvas(Modifier.fillMaxSize().padding(14.dp)) {
                        drawShadedPart(shapePath(kind, size), color, size.width)
                    }
                },
                extra = chips
            )
        } else {
            ChoiceGame(
                s, Act.SHAPES, columns = 2,
                makeRound = {
                    val kinds = Solid.entries.shuffled().take(4)
                    val cols = palette.shuffled()
                    val opts = kinds.mapIndexed { i, k -> k to cols[i % cols.size].color }
                    val ans = opts.random()
                    Round(String.format(S.wherePrompt.get(s.lang), ans.first.label.get(s.lang)), opts, ans,
                        ans.first.label.get(s.lang) + ". " + s.t(S.great))
                },
                header = {},
                option = { (kind, color) ->
                    Canvas(Modifier.fillMaxSize().padding(10.dp)) { drawSolid(kind, color) }
                },
                extra = chips
            )
        }
    }
}

@Composable
fun ColoursScreen(s: AppState) {
    ChoiceGame(
        s, Act.COLOURS, columns = 2,
        makeRound = {
            val opts = coloursFor(s.lvl(Subject.SHAPES)).shuffled().take(4)
            val ans = opts.random()
            Round(String.format(S.wherePrompt.get(s.lang), ans.label.get(s.lang)), opts, ans,
                ans.label.get(s.lang) + ". " + s.t(S.great))
        },
        header = {},
        option = { item ->
            Canvas(Modifier.fillMaxSize().padding(18.dp)) {
                drawCircle(item.color)
                drawCircle(Color(0xFFBDBDBD), style = Stroke(width = 4f))
            }
        }
    )
}

// ---------------------------------------------------------------- Colouring

fun hitPart(pic: Picture, side: Float, o: Offset): Int {
    for (i in pic.parts.indices.reversed()) {
        val ap = partPath(pic.parts[i], side).asAndroidPath()
        val rf = RectF()
        @Suppress("DEPRECATION")
        ap.computeBounds(rf, true)
        val clip = Region(rf.left.toInt() - 1, rf.top.toInt() - 1, rf.right.toInt() + 1, rf.bottom.toInt() + 1)
        val r = Region()
        r.setPath(ap, clip)
        if (r.contains(o.x.toInt(), o.y.toInt())) return i
    }
    return -1
}

@Composable
fun ColouringScreen(s: AppState) {
    var pic by remember { mutableIntStateOf(s.colourPic?.coerceIn(0, PICTURES.size - 1) ?: 0) }
    LaunchedEffect(Unit) { s.colourPic = null }
    val picture = PICTURES[pic]
    val fills = remember(pic) { mutableStateListOf<Color>().apply { repeat(picture.parts.size) { add(Color.White) } } }
    var brush by remember { mutableStateOf(PALETTE[0]) }
    val awarded = remember { mutableStateListOf<Int>() }
    var celebrate by remember { mutableStateOf(false) }
    var playing by remember(pic) { mutableStateOf(false) }
    val clock = rememberInfiniteTransition(label = "pictureMoves")
    val tAnim = clock.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "t"
    )

    LaunchedEffect(Unit) { s.say(S.colouringPrompt) }
    LaunchedEffect(celebrate) { if (celebrate) { delay(1300); celebrate = false } }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            TopBar(s, Act.COLOURING.emoji + " " + s.t(Act.COLOURING.title))
            Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp)) {
                PICTURES.forEachIndexed { i, pc ->
                    Box(
                        Modifier.padding(4.dp).size(64.dp).clip(RoundedCornerShape(12.dp)).background(Color.White)
                            .border(if (i == pic) 3.dp else 1.dp, if (i == pic) Indigo else Color.LightGray, RoundedCornerShape(12.dp))
                            .clickable { pic = i }
                    ) {
                        Canvas(Modifier.fillMaxSize().padding(4.dp)) {
                            pc.parts.forEach { part -> drawPath(partPath(part, size.width), Ink, style = Stroke(width = 1.5f)) }
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundIcon("◀") { pic = (pic - 1 + PICTURES.size) % PICTURES.size }
                Text(picture.name.get(s.lang) + "  (${pic + 1}/${PICTURES.size})", Modifier.weight(1f), fontSize = 22.sp, fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center, color = Ink)
                RoundIcon("▶") { pic = (pic + 1) % PICTURES.size }
            }
            Box(
                Modifier.fillMaxWidth().aspectRatio(1f).padding(12.dp).clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
            ) {
                Canvas(
                    Modifier.fillMaxSize().pointerInput(pic) {
                        detectTapGestures { o ->
                            if (!playing) {
                                val i = hitPart(picture, size.width.toFloat(), o)
                                if (i >= 0) fills[i] = brush.color
                            }
                        }
                    }
                ) {
                    val side = size.width
                    val t = if (playing) tAnim.value else 0f
                    drawPicture(picture, fills, side, playing, t)
                    if (playing) {
                        for (k in 0 until 18) {
                            val x = ((k * 0.137f + 0.05f) % 1f) * side
                            val y = ((t + k * 0.071f) % 1f) * side
                            drawCircle(PALETTE[k % PALETTE.size].color, radius = side * 0.012f, center = Offset(x, y))
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BigButton("↺ " + s.t(S.clearAll), color = Color.Gray, modifier = Modifier.weight(1f)) {
                    playing = false
                    for (i in fills.indices) fills[i] = Color.White
                }
                if (!playing) {
                    BigButton("✔ " + s.t(S.done), color = Good, modifier = Modifier.weight(1f)) {
                        s.say(S.great)
                        celebrate = true
                        playing = true
                        if (pic !in awarded && fills.any { it != Color.White }) {
                            awarded.add(pic); s.award(Act.COLOURING)
                        }
                    }
                } else {
                    BigButton("🎨 " + s.t(S.colourAgain), color = Indigo, modifier = Modifier.weight(1f)) { playing = false }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("🖌️ " + brush.label.get(s.lang), Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            PALETTE.chunked(6).forEach { row ->
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    row.forEach { item ->
                        Box(
                            Modifier.padding(3.dp).size(46.dp).clip(CircleShape).background(item.color)
                                .border(if (brush == item) 5.dp else 2.dp, if (brush == item) Indigo else Color.LightGray, CircleShape)
                                .clickable { brush = item; s.sayText(item.label.get(s.lang)) }
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        Celebrate(celebrate)
    }
}

fun groupBounds(paths: List<Path>, from: Int, to: Int): Rect {
    var r: Rect? = null
    for (i in from..to) {
        if (i !in paths.indices) continue
        val b = paths[i].getBounds()
        r = r?.let { Rect(minOf(it.left, b.left), minOf(it.top, b.top), maxOf(it.right, b.right), maxOf(it.bottom, b.bottom)) } ?: b
    }
    return r ?: Rect.Zero
}

/** Moves a group of picture parts; t runs 0→1 and repeats. */
fun DrawTransform.applyMove(kind: Anim, t: Float, side: Float, b: Rect) {
    val ph = (2.0 * PI * t).toFloat()
    val base = Offset(b.center.x, b.bottom)
    when (kind) {
        Anim.SWIM -> { translate(sin(ph) * 0.1f * side, sin(2 * ph) * 0.03f * side); rotate(cos(ph) * 6f, b.center) }
        Anim.DRIVE -> translate(sin(ph) * 0.12f * side, -abs(sin(8 * ph)) * 0.008f * side)
        Anim.FLY -> translate(sin(16 * ph) * 0.004f * side, -(0.5f - 0.5f * cos(ph)) * 0.18f * side)
        Anim.FLAP -> { translate(0f, sin(ph) * 0.04f * side); scale(0.6f + 0.4f * abs(cos(2 * ph)), 1f, b.center) }
        Anim.FLOAT -> translate(sin(ph) * 0.02f * side, sin(ph) * 0.05f * side)
        Anim.ROCK -> rotate(sin(ph) * 7f, base)
        Anim.BOUNCE -> {
            val h = abs(sin(2 * ph))
            translate(0f, -h * 0.1f * side)
            scale(1f + 0.06f * (1f - h), 1f - 0.06f * (1f - h), base)
        }
        Anim.PULSE -> { val k = 1f + 0.1f * sin(2 * ph); scale(k, k, b.center) }
        Anim.SPIN -> rotate(360f * t, b.center)
        Anim.SWAY -> rotate(sin(ph) * 5f, base)
        Anim.HOP -> translate(sin(ph) * 0.06f * side, -abs(sin(2 * ph)) * 0.1f * side)
        Anim.DRIFT -> translate(sin(ph) * 0.08f * side, 0f)
        Anim.FALL -> translate(0f, t * 0.3f * side)
    }
}

/** What the voice says for a tracing letter: "zero" (not "O") for 0, and "small a" for small letters. */
fun spokenGlyph(g: String, lang: Lang): String = when {
    g == "0" -> S.zero.get(lang)
    g.length == 1 && g[0] in 'a'..'z' -> String.format(S.smallLetter.get(lang), g.uppercase())
    else -> g
}
