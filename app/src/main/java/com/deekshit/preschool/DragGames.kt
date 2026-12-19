package com.deekshit.preschool

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

// ---------------------------------------------------------------- Shared drag helper

/**
 * A piece the child can drag. [onDrop] gets the piece's centre (in root coordinates) and
 * returns true if it was accepted; otherwise the piece springs back gently.
 */
@Composable
fun Draggable(
    modifier: Modifier,
    dragKey: Any,
    onDrop: (Offset) -> Boolean,
    content: @Composable () -> Unit,
) {
    val anim = remember(dragKey) { Animatable(Offset.Zero, Offset.VectorConverter) }
    val scope = rememberCoroutineScope()
    var origin by remember { mutableStateOf(Offset.Zero) }
    var sz by remember { mutableStateOf(IntSize.Zero) }
    var dragging by remember { mutableStateOf(false) }
    Box(
        modifier
            .zIndex(if (dragging) 10f else 1f)
            .onGloballyPositioned { origin = it.positionInRoot(); sz = it.size }
            .offset { IntOffset(anim.value.x.roundToInt(), anim.value.y.roundToInt()) }
            .pointerInput(dragKey) {
                detectDragGestures(
                    onDragStart = { dragging = true; Sound.pop() },
                    onDragEnd = {
                        dragging = false
                        val centre = origin + anim.value + Offset(sz.width / 2f, sz.height / 2f)
                        if (!onDrop(centre)) scope.launch { anim.animateTo(Offset.Zero, spring(dampingRatio = 0.35f, stiffness = 260f)) }
                    },
                    onDragCancel = {
                        dragging = false
                        scope.launch { anim.animateTo(Offset.Zero, spring(dampingRatio = 0.35f, stiffness = 260f)) }
                    },
                    onDrag = { ch, d -> ch.consume(); scope.launch { anim.snapTo(anim.value + d) } }
                )
            },
        contentAlignment = Alignment.Center
    ) { content() }
}

// ---------------------------------------------------------------- 6. Sort It!

enum class SortRule(val a: L, val b: L, val aIcon: String, val bIcon: String) {
    BIG_SMALL(S.big, S.small, "🐘", "🐜"),
    FRUIT_VEG(S.setFruits, S.vegetables, "🍎", "🥕"),
    ANIMAL_VEHICLE(S.setAnimals, S.setVehicles, "🐶", "🚗"),
    DAY_NIGHT(S.dayL, S.nightL, "☀️", "🌙"),
    LAND_WATER(S.landL, S.waterL, "🌳", "🌊");

    /** 0 = first basket, 1 = second basket, null = does not belong to this rule. */
    fun side(i: Item): Int? = when (this) {
        BIG_SMALL -> i.big?.let { if (it) 0 else 1 }
        FRUIT_VEG -> when (i.cat) { Cat.FRUIT -> 0; Cat.VEG -> 1; else -> null }
        ANIMAL_VEHICLE -> when (i.cat) { Cat.ANIMAL -> 0; Cat.VEHICLE -> 1; else -> null }
        DAY_NIGHT -> i.day?.let { if (it) 0 else 1 }
        LAND_WATER -> when (i.habitat) { Habitat.LAND -> 0; Habitat.WATER -> 1; else -> null }
    }
}

@Composable
fun SortItGame(s: AppState) {
    val g = BrainGame.SORT_IT
    val band = ageBand(s.current?.age ?: 4)
    val count = when (band) {
        0 -> 4
        1 -> 6
        else -> 8
    }
    var round by remember { mutableIntStateOf(0) }
    val rule = remember(round) {
        when (band) {
            0 -> listOf(SortRule.ANIMAL_VEHICLE, SortRule.DAY_NIGHT, SortRule.BIG_SMALL)
            1 -> listOf(SortRule.ANIMAL_VEHICLE, SortRule.DAY_NIGHT, SortRule.BIG_SMALL, SortRule.FRUIT_VEG)
            else -> SortRule.entries
        }.random()
    }
    val items = remember(round) {
        val a = ITEMS.filter { rule.side(it) == 0 }.shuffled().take(count / 2)
        val b = ITEMS.filter { rule.side(it) == 1 }.shuffled().take(count - a.size)
        (a + b).shuffled()
    }
    val placed = remember(round) { mutableStateMapOf<Item, Int>() }
    val baskets = remember { mutableStateListOf(Rect.Zero, Rect.Zero) }
    var star by remember(round) { mutableStateOf(false) }
    val ruleText = String.format(S.sortRule.get(s.lang), rule.a.get(s.lang), rule.b.get(s.lang))

    LaunchedEffect(round) { s.sayText(ruleText) }
    LaunchedEffect(star) { if (star) { delay(1800); round++ } }

    GameFrame(s, g, ruleText, { s.sayText(ruleText) }, celebrate = star, scroll = false) {
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f).padding(8.dp)) {
            val cols = 4
            val tile = (maxWidth - 8.dp) / cols
            // Baskets at the bottom
            Row(Modifier.fillMaxWidth().height(170.dp).align(Alignment.BottomCenter), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(0, 1).forEach { b ->
                    Column(
                        Modifier.weight(1f).fillMaxSize().shadow(6.dp, RoundedCornerShape(26.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFFFFE0B2), Color(0xFFD7A86E))))
                            .onGloballyPositioned { baskets[b] = it.boundsInRoot() }
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text((if (b == 0) rule.aIcon else rule.bIcon) + " " + (if (b == 0) rule.a else rule.b).get(s.lang),
                            fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink, textAlign = TextAlign.Center)
                        Text("🧺", fontSize = 40.sp)
                        Text(placed.filterValues { it == b }.keys.joinToString(" ") { it.emoji }, fontSize = 22.sp, textAlign = TextAlign.Center)
                    }
                }
            }
            // Pictures to sort, in a grid at the top
            items.forEachIndexed { i, item ->
                if (item !in placed) {
                    key(round, item.emoji) {
                        Draggable(
                            Modifier.offset(tile * (i % cols), tile * (i / cols)).size(tile).padding(5.dp)
                                .shadow(5.dp, RoundedCornerShape(18.dp)).background(Color.White, RoundedCornerShape(18.dp)),
                            dragKey = "$round-${item.emoji}",
                            onDrop = { c ->
                                val b = baskets.indexOfFirst { it.contains(c) }
                                when {
                                    b < 0 -> false
                                    b == rule.side(item) -> {
                                        placed[item] = b
                                        Sound.happy(); s.sayText(item.name.get(s.lang))
                                        if (placed.size == items.size) {
                                            star = true; s.award(Act.LOGIC, 1, g.key); s.say(S.sortDone)
                                        }
                                        true
                                    }
                                    else -> { Sound.soft(); s.say(S.otherBasket); false }
                                }
                            }
                        ) { Text(item.emoji, fontSize = 40.sp) }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- 7. Puzzle (drag pieces)

@Composable
fun DragJigsawGame(s: AppState) {
    val g = BrainGame.JIGSAW
    val band = ageBand(s.current?.age ?: 4)
    var round by remember { mutableIntStateOf(0) }
    val (rows, cols) = remember(round) {
        when (band) {
            0 -> 2 to 2
            1 -> 2 to 3
            else -> if ((0..1).random() == 0) 3 to 3 else 3 to 4
        }
    }
    val picIdx = remember(round) { PICTURES.indices.random() }
    val pic = PICTURES[picIdx]
    val colours = remember(round) { autoColours(pic, picIdx) }
    val trayOrder = remember(round) { (0 until rows * cols).shuffled() }
    val placed = remember(round) { mutableStateListOf<Int>() }
    var board by remember { mutableStateOf(Offset.Zero) }
    var star by remember(round) { mutableStateOf(false) }

    LaunchedEffect(round) { s.say(S.jigsawDrag) }
    LaunchedEffect(star) { if (star) { delay(1600); star = false } }

    GameFrame(s, g, s.t(S.jigsawDrag), { s.say(S.jigsawDrag) }, celebrate = star, scroll = false) {
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 12.dp, vertical = 6.dp)) {
            val boardDp = minOf(maxWidth, maxHeight * 0.52f, 340.dp)
            val cellW = boardDp / cols
            val cellH = boardDp / rows
            val k = 0.8f
            val density = LocalDensity.current
            val cellWpx = with(density) { cellW.toPx() }
            val cellHpx = with(density) { cellH.toPx() }
            val left = (maxWidth - boardDp) / 2
            // Board with faded picture
            Box(
                Modifier.offset(left, 0.dp).size(boardDp).shadow(6.dp, RoundedCornerShape(10.dp)).background(Color.White)
                    .onGloballyPositioned { board = it.positionInRoot() }
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    drawPicture(pic, colours, size.width)
                    for (r in 0 until rows) for (c in 0 until cols) {
                        val cell = r * cols + c
                        if (cell !in placed) {
                            drawRect(Color.White.copy(alpha = 0.72f), Offset(c * cellWpx, r * cellHpx), Size(cellWpx, cellHpx))
                            drawRect(Color(0xFF9E9EC8), Offset(c * cellWpx, r * cellHpx), Size(cellWpx, cellHpx),
                                style = Stroke(2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))))
                        }
                    }
                }
            }
            // Tray of pieces under the board
            val trayTop = boardDp + 14.dp
            val pw = cellW * k
            val ph = cellH * k
            val gapX = (maxWidth - pw * cols) / (cols + 1)
            trayOrder.forEachIndexed { slot, piece ->
                if (piece !in placed) {
                    key(round, piece) {
                        Draggable(
                            Modifier.offset(gapX + (pw + gapX) * (slot % cols), trayTop + (ph + 8.dp) * (slot / cols))
                                .width(pw).height(ph).shadow(6.dp, RoundedCornerShape(8.dp)).clip(RoundedCornerShape(8.dp)),
                            dragKey = "$round-$piece",
                            onDrop = { c ->
                                val pr = piece / cols
                                val pc = piece % cols
                                val target = board + Offset((pc + 0.5f) * cellWpx, (pr + 0.5f) * cellHpx)
                                if (hypot(c.x - target.x, c.y - target.y) < 0.45f * min(cellWpx, cellHpx)) {
                                    placed.add(piece); Sound.happy()
                                    if (placed.size == rows * cols) {
                                        star = true; s.award(Act.SPATIAL, 1, g.key); s.say(S.solved)
                                    }
                                    true
                                } else {
                                    if (Rect(board, Size(cellWpx * cols, cellHpx * rows)).contains(c)) Sound.soft()
                                    false
                                }
                            }
                        ) {
                            Canvas(Modifier.fillMaxSize()) {
                                val pr = piece / cols
                                val pc = piece % cols
                                clipRect {
                                    translate(-pc * size.width, -pr * size.height) {
                                        drawPicture(pic, colours, size.width * cols)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (placed.size == rows * cols) {
                BigButton("🔄 " + s.t(S.newPuzzle), color = Good,
                    modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter)) { round++ }
            }
        }
    }
}

// ---------------------------------------------------------------- 8. Help the Animal (finger maze)

private class MazeLayout(val main: List<Offset>, val deadEnd: List<Offset>?, val width: Float)

private fun densify(pts: List<Offset>, step: Float = 0.015f): List<Offset> {
    val out = mutableListOf(pts[0])
    for (i in 1 until pts.size) {
        val a = pts[i - 1]
        val b = pts[i]
        val n = (hypot(b.x - a.x, b.y - a.y) / step).toInt().coerceAtLeast(1)
        for (j in 1..n) out.add(a + (b - a) * (j / n.toFloat()))
    }
    return out
}

private fun distToPoly(p: Offset, pts: List<Offset>): Float {
    var best = Float.MAX_VALUE
    for (i in 1 until pts.size) {
        val a = pts[i - 1]
        val b = pts[i]
        val ab = b - a
        val len2 = ab.x * ab.x + ab.y * ab.y
        val t = if (len2 == 0f) 0f else (((p.x - a.x) * ab.x + (p.y - a.y) * ab.y) / len2).coerceIn(0f, 1f)
        val q = a + ab * t
        best = min(best, hypot(p.x - q.x, p.y - q.y))
    }
    return best
}

private fun makeMaze(band: Int): MazeLayout {
    val flipX = (0..1).random() == 0
    val flipY = (0..1).random() == 0
    val swap = (0..1).random() == 0
    fun tf(p: Offset): Offset {
        var q = if (swap) Offset(p.y, p.x) else p
        if (flipX) q = Offset(1f - q.x, q.y)
        if (flipY) q = Offset(q.x, 1f - q.y)
        return q
    }
    return when (band) {
        0 -> {
            val amp = 0.2f + Math.random().toFloat() * 0.08f
            val ph = Math.random().toFloat() * 6.28f
            val pts = (0..40).map { i ->
                val x = 0.12f + 0.76f * i / 40f
                Offset(x, 0.5f + amp * sin(ph + x * 2f * PI.toFloat() * 0.9f))
            }
            MazeLayout(pts.map(::tf), null, 0.2f)
        }
        1 -> {
            val t = listOf(
                listOf(Offset(0.15f, 0.18f), Offset(0.82f, 0.18f), Offset(0.82f, 0.84f)),
                listOf(Offset(0.15f, 0.2f), Offset(0.5f, 0.2f), Offset(0.5f, 0.8f), Offset(0.85f, 0.8f)),
                listOf(Offset(0.18f, 0.15f), Offset(0.18f, 0.82f), Offset(0.82f, 0.82f), Offset(0.82f, 0.3f)),
            ).random()
            MazeLayout(t.map(::tf), null, 0.18f)
        }
        else -> {
            val main = listOf(
                Offset(0.15f, 0.15f), Offset(0.85f, 0.15f), Offset(0.85f, 0.5f),
                Offset(0.15f, 0.5f), Offset(0.15f, 0.85f), Offset(0.85f, 0.85f)
            )
            val dead = if ((0..1).random() == 0) listOf(Offset(0.5f, 0.5f), Offset(0.5f, 0.66f))
            else listOf(Offset(0.5f, 0.15f), Offset(0.5f, 0.32f))
            MazeLayout(main.map(::tf), dead.map(::tf), 0.14f)
        }
    }
}

private val MAZE_PAIRS = listOf("🐰" to "🥕", "🐶" to "🦴", "🐒" to "🍌", "🐭" to "🧀", "🐝" to "🌻", "🐱" to "🐟", "🐄" to "🌾")

@Composable
fun FingerMazeGame(s: AppState) {
    val g = BrainGame.MAZE
    val band = ageBand(s.current?.age ?: 4)
    var round by remember { mutableIntStateOf(0) }
    val maze = remember(round) { makeMaze(band) }
    val samples = remember(round) { densify(maze.main) }
    val pair = remember(round) { MAZE_PAIRS.random() }
    val animalName = (ITEMS.firstOrNull { it.emoji == pair.first }?.name ?: L("animal", "జంతువు", "जानवर")).get(s.lang)
    var progress by remember(round) { mutableIntStateOf(0) }
    var checkpoint by remember(round) { mutableIntStateOf(0) }
    var drawing by remember(round) { mutableStateOf(false) }
    var won by remember(round) { mutableStateOf(false) }
    var lastNudge by remember { mutableStateOf(0L) }
    val prompt = String.format(S.mazePrompt.get(s.lang), animalName)

    LaunchedEffect(round) { s.sayText(prompt) }

    GameFrame(s, g, prompt, { s.sayText(prompt) }, celebrate = won, scroll = false) {
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f).padding(12.dp)) {
            val sideDp = minOf(maxWidth, maxHeight - 70.dp)
            val density = LocalDensity.current
            val side = with(density) { sideDp.toPx() }
            val w = maze.width
            fun onPath(p: Offset): Boolean {
                val r = w / 2f * 1.15f
                return distToPoly(p, maze.main) < r || (maze.deadEnd != null && distToPoly(p, maze.deadEnd) < r)
            }
            Box(
                Modifier.align(Alignment.TopCenter).size(sideDp).shadow(6.dp, RoundedCornerShape(20.dp))
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFB9F6CA), Color(0xFF69F0AE))))
                    .pointerInput(round) {
                        detectDragGestures(
                            onDragStart = { o ->
                                val p = o / side
                                val cp = samples[checkpoint]
                                if (!won && hypot(p.x - cp.x, p.y - cp.y) < w * 0.9f) {
                                    drawing = true
                                } else if (!won) {
                                    val now = System.currentTimeMillis()
                                    if (now - lastNudge > 1500) { lastNudge = now; s.say(S.startAtDot) }
                                }
                            },
                            onDragEnd = { drawing = false },
                            onDragCancel = { drawing = false },
                            onDrag = { ch, _ ->
                                if (!drawing || won) return@detectDragGestures
                                ch.consume()
                                val p = ch.position / side
                                if (!onPath(p)) {
                                    drawing = false
                                    progress = checkpoint
                                    Sound.soft(); s.say(S.stayOnPath)
                                    return@detectDragGestures
                                }
                                val lo = (progress - 3).coerceAtLeast(0)
                                val hi = (progress + 10).coerceAtMost(samples.size - 1)
                                var bestI = -1
                                var bestD = Float.MAX_VALUE
                                for (i in lo..hi) {
                                    val d = hypot(p.x - samples[i].x, p.y - samples[i].y)
                                    if (d < bestD) { bestD = d; bestI = i }
                                }
                                if (bestI > progress && bestD < w * 0.6f) {
                                    progress = bestI
                                    val newCp = (progress / 10) * 10
                                    if (newCp > checkpoint) checkpoint = newCp
                                }
                                val goal = samples.last()
                                if (hypot(p.x - goal.x, p.y - goal.y) < w * 0.6f && progress > samples.size - 12) {
                                    progress = samples.size - 1
                                    won = true; drawing = false
                                    Sound.happy(); s.award(Act.SPATIAL, 1, g.key); s.say(S.great)
                                }
                            }
                        )
                    }
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    fun poly(pts: List<Offset>): Path = Path().apply {
                        moveTo(pts[0].x * side, pts[0].y * side)
                        for (i in 1 until pts.size) lineTo(pts[i].x * side, pts[i].y * side)
                    }
                    val paths = listOfNotNull(poly(maze.main), maze.deadEnd?.let { poly(it) })
                    paths.forEach { drawPath(it, Color(0xFF8D6E63), style = Stroke(w * side + 10f, cap = StrokeCap.Round, join = StrokeJoin.Round)) }
                    paths.forEach { drawPath(it, Color(0xFFFFE9B8), style = Stroke(w * side, cap = StrokeCap.Round, join = StrokeJoin.Round)) }
                    if (progress > 0) {
                        drawPath(poly(samples.subList(0, progress + 1)), Indigo.copy(alpha = 0.55f),
                            style = Stroke(w * side * 0.42f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                    if (!drawing && !won) {
                        val cp = samples[checkpoint]
                        drawCircle(Color(0xFFFFD600).copy(alpha = 0.7f), w * side * 0.45f, Offset(cp.x * side, cp.y * side))
                    }
                }
                val emojiDp = with(density) { (w * side * 0.9f).toDp() }
                val goal = samples.last()
                val at = samples[progress]
                Text(pair.second, fontSize = (emojiDp.value * 0.75f).sp,
                    modifier = Modifier.offset { IntOffset((goal.x * side - w * side * 0.45f).roundToInt(), (goal.y * side - w * side * 0.5f).roundToInt()) })
                Text(pair.first, fontSize = (emojiDp.value * 0.75f).sp,
                    modifier = Modifier.offset { IntOffset((at.x * side - w * side * 0.45f).roundToInt(), (at.y * side - w * side * 0.5f).roundToInt()) })
            }
            if (won) {
                BigButton("🔄 " + s.t(S.newPuzzle), color = Good, modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter)) { round++ }
            }
        }
    }
}

// ---------------------------------------------------------------- 9. Spot the Difference

private class SpotAdd(val kind: ShapeKind, val x: Float, val y: Float, val size: Float, val color: Color)

private class SpotDiff(val rect: Rect)

private class SpotScene(
    val pic: Picture, val colours: List<Color>,
    val removed: Set<Int>, val recolour: Map<Int, Color>, val added: List<SpotAdd>,
    val diffs: List<SpotDiff>,
)

private fun makeScene(n: Int): SpotScene {
    val unit = 1f
    var best: SpotScene? = null
    repeat(10) {
        val idx = PICTURES.indices.random()
        val pic = PICTURES[idx]
        val colours = autoColours(pic, idx)
        val paths = pic.parts.map { partPath(it, unit) }
        val cands = pic.parts.indices.filter { i ->
            val b = paths[i].getBounds()
            i > 0 && b.width < 0.6f && b.height < 0.6f && b.width > 0.05f && b.height > 0.04f
        }.shuffled()
        val nRemove = minOf(cands.size, (n + 1) / 3)
        val nRecolour = minOf(cands.size - nRemove, (n + 1) / 3)
        val removed = cands.take(nRemove).toSet()
        val recolourIdx = cands.drop(nRemove).take(nRecolour)
        val palette = listOf(Color(0xFFE53935), Color(0xFF1E63E9), Color(0xFF2E9E44), Color(0xFFFFD600), Color(0xFF8E24AA), Color(0xFFFF6FB0))
        val recolour = recolourIdx.associateWith { i -> palette.filter { it != colours[i] }.random() }
        val diffs = (removed + recolourIdx).map { i ->
            val b = paths[i].getBounds()
            SpotDiff(Rect(b.left - 0.04f, b.top - 0.04f, b.right + 0.04f, b.bottom + 0.04f))
        }.toMutableList()
        val added = mutableListOf<SpotAdd>()
        var tries = 0
        while (diffs.size + 0 < n && tries < 300) {
            tries++
            val sz = 0.09f
            val x = 0.06f + Math.random().toFloat() * 0.8f
            val y = 0.06f + Math.random().toFloat() * 0.8f
            val r = Rect(x - 0.04f, y - 0.04f, x + sz + 0.04f, y + sz + 0.04f)
            if (diffs.any { it.rect.overlaps(r) }) continue
            val c = Offset(x + sz / 2, y + sz / 2)
            if (tries < 220 && (1 until pic.parts.size).any { paths[it].getBounds().contains(c) }) continue
            added.add(SpotAdd(listOf(ShapeKind.STAR, ShapeKind.HEART, ShapeKind.CIRCLE).random(), x, y, sz, palette.random()))
            diffs.add(SpotDiff(r))
        }
        val scene = SpotScene(pic, colours, removed, recolour, added, diffs)
        if (best == null || scene.diffs.size > best!!.diffs.size) best = scene
        if (scene.diffs.size >= n) return scene
    }
    return best!!
}

private fun DrawScope.drawScene(sc: SpotScene, changed: Boolean) {
    val side = size.width
    sc.pic.parts.forEachIndexed { i, part ->
        if (changed && i in sc.removed) return@forEachIndexed
        val c = if (changed) sc.recolour[i] ?: sc.colours[i] else sc.colours[i]
        drawShadedPart(partPath(part, side), c, side)
    }
    if (changed) sc.added.forEach { a ->
        translate(a.x * side, a.y * side) {
            drawShadedPart(shapePath(a.kind, Size(a.size * side, a.size * side)), a.color, side)
        }
    }
}

@Composable
fun SpotGame(s: AppState) {
    val g = BrainGame.SPOT
    val n = 3 + ageBand(s.current?.age ?: 4)
    var round by remember { mutableIntStateOf(0) }
    val scene = remember(round) { makeScene(n) }
    val found = remember(round) { mutableStateListOf<Int>() }
    var won by remember(round) { mutableStateOf(false) }
    var lastMiss by remember { mutableStateOf(0L) }
    val total = scene.diffs.size
    val prompt = String.format(S.spotPrompt.get(s.lang), total)

    LaunchedEffect(round) { s.sayText(prompt) }

    @Composable
    fun Pic(label: String, changed: Boolean) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp), verticalAlignment = Alignment.Top) {
            Text(label, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Indigo, modifier = Modifier.width(30.dp))
            Box(
                Modifier.weight(1f).aspectRatio(1f).shadow(5.dp, RoundedCornerShape(14.dp)).clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .pointerInput(round) {
                        detectTapGestures { o ->
                            if (won) return@detectTapGestures
                            val p = Offset(o.x / size.width, o.y / size.height)
                            val hit = scene.diffs.indices.firstOrNull { it !in found && scene.diffs[it].rect.contains(p) }
                            if (hit != null) {
                                found.add(hit); Sound.happy()
                                if (found.size == total) {
                                    won = true; s.award(Act.SPATIAL, 1, g.key); s.say(S.great)
                                }
                            } else if (scene.diffs.indices.none { it in found && scene.diffs[it].rect.contains(p) }) {
                                val now = System.currentTimeMillis()
                                if (now - lastMiss > 1500) { lastMiss = now; Sound.soft(); s.say(S.tryAgain) }
                            }
                        }
                    }
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    drawScene(scene, changed)
                    found.forEach { i ->
                        val r = scene.diffs[i].rect
                        val side = size.width
                        drawCircle(Good, radius = maxOf(r.width, r.height) * side / 2f + 6f,
                            center = Offset(r.center.x * side, r.center.y * side), style = Stroke(7f))
                    }
                }
            }
        }
    }

    GameFrame(s, g, prompt, { s.sayText(prompt) }, celebrate = won) {
        StarsRow(found.size, total)
        Pic("A", false)
        Pic("B", true)
        if (won) {
            BigButton("🔄 " + s.t(S.newPuzzle), color = Good, modifier = Modifier.fillMaxWidth().padding(12.dp)) { round++ }
        }
        Spacer(Modifier.height(16.dp))
    }
}
