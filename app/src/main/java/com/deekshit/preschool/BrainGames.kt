package com.deekshit.preschool

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ---------------------------------------------------------------- Game list

enum class BrainGame(val key: String, val emoji: String, val title: L, val group: Act, val minAge: Int = 0) {
    MEMORY_MATCH("memory_match", "🃏", L("Memory Match", "జ్ఞాపక జతలు", "याद का खेल"), Act.MEMORY),
    WHATS_MISSING("whats_missing", "🎩", L("What's Missing?", "ఏది తప్పిపోయింది?", "क्या गायब है?"), Act.MEMORY),
    COPY_PATTERN("copy_pattern", "🔴", L("Copy the Pattern", "నమూనా కాపీ చేయి", "पैटर्न दोहराओ"), Act.MEMORY),
    WHAT_NEXT("what_next", "❓", L("What Comes Next?", "తర్వాత ఏది?", "आगे क्या आएगा?"), Act.LOGIC),
    ODD_ONE("odd_one", "🔍", L("Odd One Out", "వేరుగా ఉన్నది", "अलग कौन?"), Act.LOGIC),
    SORT_IT("sort_it", "🧺", L("Sort It!", "వేరు చేయి!", "छाँटो!"), Act.LOGIC),
    JIGSAW("jigsaw", "🧩", L("Puzzle", "పజిల్", "पहेली"), Act.SPATIAL),
    MAZE("maze", "🐰", L("Help the Animal", "జంతువుకు సాయం చేయి", "जानवर की मदद करो"), Act.SPATIAL),
    SPOT("spot", "👀", L("Spot the Difference", "తేడాలు కనుగొను", "अंतर ढूँढो"), Act.SPATIAL),
    FIRST_SOUND("first_sound", "🔤", L("First Sound", "మొదటి అక్షరం", "पहला अक्षर"), Act.MATHS),
    MISSING_NUMBER("missing_number", "🔢", L("Missing Number", "తప్పిపోయిన సంఖ్య", "छूटी संख्या"), Act.MATHS),
    COUNT_ADD("count_add", "➕", L("Count and Add", "లెక్కించి కలుపు", "गिनो और जोड़ो"), Act.MATHS, minAge = 5),
    LISTEN_DO("listen_do", "👂", L("Listen and Do", "విని చేయి", "सुनो और करो"), Act.MATHS),
}

val GAME_GROUPS = listOf(Act.MEMORY, Act.LOGIC, Act.SPATIAL, Act.MATHS)

@Composable
fun GameScreen(s: AppState, g: BrainGame) {
    when (g) {
        BrainGame.MEMORY_MATCH -> MemoryMatchGame(s)
        BrainGame.WHATS_MISSING -> WhatsMissingGame(s)
        BrainGame.COPY_PATTERN -> CopyPatternGame(s)
        BrainGame.WHAT_NEXT -> WhatNextGame(s)
        BrainGame.ODD_ONE -> OddOneGame(s)
        BrainGame.SORT_IT -> SortItGame(s)
        BrainGame.JIGSAW -> DragJigsawGame(s)
        BrainGame.MAZE -> FingerMazeGame(s)
        BrainGame.SPOT -> SpotGame(s)
        BrainGame.FIRST_SOUND -> FirstSoundGame(s)
        BrainGame.MISSING_NUMBER -> MissingNumberGame(s)
        BrainGame.COUNT_ADD -> CountAddGame(s)
        BrainGame.LISTEN_DO -> ListenDoGame(s)
    }
}

/** The Brain games hub: all four groups, or just one group from Today's plan. */
@Composable
fun BrainHubScreen(s: AppState, group: Act?) {
    val c = s.current ?: return
    s.tick
    Column(Modifier.fillMaxSize()) {
        TopBar(s, "🧠 " + s.t(group?.title ?: S.brainGames))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp)) {
            (if (group == null) GAME_GROUPS else listOf(group)).forEach { gr ->
                Text(gr.emoji + " " + s.t(gr.title), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink,
                    modifier = Modifier.padding(top = 10.dp, bottom = 4.dp))
                BrainGame.entries.filter { it.group == gr }.chunked(2).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { g ->
                            Column(
                                Modifier.weight(1f).padding(vertical = 5.dp).height(124.dp)
                                    .shadow(6.dp, RoundedCornerShape(22.dp))
                                    .background(Brush.verticalGradient(listOf(Color(gr.color).lighter(0.4f), Color(gr.color))))
                                    .clickable { s.screen = Screen.Game(g) }.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(g.emoji, fontSize = 38.sp)
                                Text(s.t(g.title), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink, textAlign = TextAlign.Center)
                                Text("⭐ ${c.stars["g_" + g.key] ?: 0}" + if (g.minAge > 0) "   ${g.minAge}+" else "",
                                    fontSize = 13.sp, color = Ink)
                            }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
            if (group != null) {
                Spacer(Modifier.height(12.dp))
                BigButton("🧠 " + s.t(S.allGames), modifier = Modifier.fillMaxWidth()) { s.screen = Screen.Play(Act.PUZZLES) }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

/** Shared screen frame for brain games: title, spoken prompt with a replay button, celebration. */
@Composable
fun GameFrame(
    s: AppState, g: BrainGame, prompt: String, onHear: () -> Unit,
    celebrate: Boolean = false, scroll: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        Column(if (scroll) Modifier.fillMaxSize().verticalScroll(rememberScrollState()) else Modifier.fillMaxSize()) {
            TopBar(s, g.emoji + " " + s.t(g.title))
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(prompt, Modifier.weight(1f), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
                RoundIcon("🔊", onHear)
            }
            content()
        }
        Celebrate(celebrate)
    }
}

@Composable
fun StarsRow(n: Int, max: Int = 3) {
    Text("⭐".repeat(n) + "☆".repeat((max - n).coerceAtLeast(0)), fontSize = 36.sp,
        modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
}

// ---------------------------------------------------------------- 1. Memory Match

@Composable
fun MemoryMatchGame(s: AppState) {
    val g = BrainGame.MEMORY_MATCH
    val pairs = when (s.lvl(Subject.THINKING)) {
        1 -> 2
        2 -> 3
        3 -> 4
        else -> 6
    }
    val cols = when (pairs) {
        2 -> 2
        3 -> 3
        else -> 4
    }
    var round by remember { mutableIntStateOf(0) }
    val setIdx = remember(round) { (0..2).random() }
    val setLabel = listOf(S.setAnimals, S.setFruits, S.setVehicles)[setIdx]
    val cards = remember(round) {
        val e = listOf(ANIMALS, FRUITS, VEHICLES)[setIdx].shuffled().take(pairs)
        (e + e).shuffled()
    }
    val open = remember(round) { mutableStateListOf<Int>() }
    val matched = remember(round) { mutableStateListOf<Int>() }
    var tries by remember(round) { mutableIntStateOf(0) }
    var stars by remember(round) { mutableIntStateOf(0) }
    var star by remember(round) { mutableStateOf(false) }

    LaunchedEffect(round) { s.say(S.memoryPrompt) }
    LaunchedEffect(open.size, round) {
        if (open.size == 2) {
            val a = open[0]
            val b = open[1]
            if (cards[a] == cards[b]) {
                delay(450)
                matched.add(a); matched.add(b); open.clear()
                Sound.happy(); s.sayText(cards[a].name.get(s.lang))
                if (matched.size == cards.size) {
                    stars = when {
                        tries <= pairs + 1 -> 3
                        tries <= pairs * 2 -> 2
                        else -> 1
                    }
                    s.award(Act.MEMORY, stars, g.key)
                    delay(1100); star = true; s.say(S.memoryDone)
                }
            } else {
                delay(1000)
                open.clear()
            }
        }
    }
    LaunchedEffect(star) { if (star) { delay(1600); star = false } }

    GameFrame(s, g, s.t(S.memoryPrompt), { s.say(S.memoryPrompt) }, celebrate = star) {
        Text(s.t(setLabel) + " · " + s.t(S.moves) + ": $tries", Modifier.fillMaxWidth().padding(6.dp),
            fontSize = 16.sp, color = Color.Gray, textAlign = TextAlign.Center)
        cards.indices.chunked(cols).forEach { row ->
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                row.forEach { i ->
                    val faceUp = i in open || i in matched
                    val rot by animateFloatAsState(if (faceUp) 180f else 0f, tween(380), label = "flip")
                    Box(
                        Modifier.weight(1f).aspectRatio(0.8f).padding(6.dp)
                            .graphicsLayer { rotationY = rot; cameraDistance = 12f * density }
                            .shadow(if (i in matched) 2.dp else 7.dp, RoundedCornerShape(18.dp))
                            .background(
                                if (rot > 90f) Brush.verticalGradient(listOf(Color.White, Color(0xFFEDEBFF)))
                                else Brush.linearGradient(listOf(Color(0xFF9C9CF5), Indigo, Color(0xFF3A3AA8)))
                            )
                            .border(if (i in matched) 4.dp else 0.dp, Good, RoundedCornerShape(18.dp))
                            .clickable {
                                if (stars == 0 && open.size < 2 && i !in open && i !in matched) {
                                    Sound.pop()
                                    open.add(i)
                                    if (open.size == 2) tries++
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (rot > 90f) {
                            Text(cards[i].emoji, fontSize = if (cols == 2) 60.sp else 40.sp,
                                modifier = Modifier.graphicsLayer { rotationY = 180f })
                        } else {
                            Text("✨", fontSize = 30.sp)
                        }
                    }
                }
            }
        }
        if (stars > 0) {
            StarsRow(stars)
            Text(s.t(S.memoryDone), Modifier.fillMaxWidth(), fontSize = 20.sp, fontWeight = FontWeight.Bold,
                color = Good, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(10.dp))
        BigButton("🔄 " + s.t(S.playAgain), color = if (stars > 0) Good else Color.Gray,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) { round++ }
        Spacer(Modifier.height(16.dp))
    }
}

// ---------------------------------------------------------------- 2. What's Missing?

private enum class MissPhase { SHOW, COVER, ASK }

@Composable
fun WhatsMissingGame(s: AppState) {
    val g = BrainGame.WHATS_MISSING
    val count = 3 + s.band(Subject.THINKING)
    var round by remember { mutableIntStateOf(0) }
    val pool = remember { ITEMS.filter { it.cat != Cat.OTHER } }
    val shown = remember(round) { pool.shuffled().take(count) }
    val missing = remember(round) { shown.random() }
    val choices = remember(round) { (pool.filter { it !in shown }.shuffled().take(2) + missing).shuffled() }
    var phase by remember(round) { mutableStateOf(MissPhase.SHOW) }
    var wrong by remember(round) { mutableStateOf(setOf<Item>()) }
    var won by remember(round) { mutableStateOf(false) }
    val curtain by animateFloatAsState(if (phase == MissPhase.COVER) 1f else 0f, tween(550), label = "curtain")

    LaunchedEffect(round) {
        phase = MissPhase.SHOW
        s.sayText(s.t(S.watchRemember) + " " + shown.joinToString(", ") { it.name.get(s.lang) })
        delay(5000)
        phase = MissPhase.COVER
        delay(1300)
        phase = MissPhase.ASK
        s.say(S.whatWentAway)
    }
    LaunchedEffect(won) { if (won) { delay(1800); round++ } }

    val prompt = s.t(if (phase == MissPhase.ASK) S.whatWentAway else S.watchRemember)
    GameFrame(s, g, prompt, { s.sayText(prompt) }, celebrate = won) {
        Box(
            Modifier.fillMaxWidth().padding(12.dp).height(220.dp).shadow(6.dp, RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFFFFF8E1), Color(0xFFFFE0B2))))
        ) {
            val visible = if (phase == MissPhase.ASK) shown.filter { it != missing } else shown
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                visible.chunked(3).forEach { row ->
                    Row {
                        row.forEach {
                            Text(it.emoji, fontSize = 52.sp, modifier = Modifier.padding(8.dp))
                        }
                    }
                }
            }
            Box(
                Modifier.fillMaxWidth().fillMaxHeight(curtain)
                    .background(Brush.verticalGradient(listOf(Color(0xFFB71C1C), Color(0xFFE53935), Color(0xFF8E0000))))
            )
        }
        if (phase == MissPhase.ASK) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                choices.forEach { item ->
                    Box(
                        Modifier.weight(1f).aspectRatio(1f).padding(6.dp).shadow(5.dp, RoundedCornerShape(22.dp))
                            .background(if (item in wrong) Color(0xFFFFF3E0) else Color.White)
                            .border(4.dp, if (won && item == missing) Good else Color(0xFFDADAEA), RoundedCornerShape(22.dp))
                            .clickable {
                                if (won) return@clickable
                                if (item == missing) {
                                    won = true; Sound.happy(); s.award(Act.MEMORY, 1, g.key)
                                    s.sayText(item.name.get(s.lang) + "! " + s.t(S.great))
                                } else {
                                    wrong = wrong + item; Sound.soft(); s.say(S.tryAgain)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) { Text(item.emoji, fontSize = 56.sp) }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ---------------------------------------------------------------- 3. Copy the Pattern

@Composable
fun CopyPatternGame(s: AppState) {
    val g = BrainGame.COPY_PATTERN
    val maxLen = when (s.lvl(Subject.THINKING)) {
        1 -> 3
        2 -> 4
        3 -> 6
        else -> 8
    }
    val buttons = listOf(COLOURS[0], COLOURS[1], COLOURS[2], COLOURS[3])
    val freqs = listOf(392.0, 523.25, 659.25, 783.99)
    val scope = rememberCoroutineScope()
    var seq by remember { mutableStateOf(List(2) { (0..3).random() }) }
    var lit by remember { mutableIntStateOf(-1) }
    var input by remember { mutableIntStateOf(0) }
    var watching by remember { mutableStateOf(true) }
    var replay by remember { mutableIntStateOf(0) }
    var star by remember { mutableStateOf(false) }

    LaunchedEffect(seq, replay) {
        watching = true; input = 0
        s.say(S.copyWatch)
        delay(1300)
        for (k in seq) {
            lit = k; Sound.tone(freqs[k]); s.sayText(buttons[k].label.get(s.lang))
            delay(700); lit = -1; delay(320)
        }
        watching = false
        s.say(S.copyYourTurn)
    }
    LaunchedEffect(star) { if (star) { delay(1300); star = false } }

    val prompt = s.t(if (watching) S.copyWatch else S.copyYourTurn)
    GameFrame(s, g, prompt, { replay++ }, celebrate = star) {
        Text(s.t(S.level) + " ${seq.size - 1}  ·  " + "●".repeat(input) + "○".repeat(seq.size - input),
            Modifier.fillMaxWidth().padding(8.dp), fontSize = 20.sp, color = Ink, textAlign = TextAlign.Center)
        listOf(0, 1).forEach { r ->
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                listOf(0, 1).forEach { c ->
                    val k = r * 2 + c
                    val on = lit == k
                    val scale by animateFloatAsState(if (on) 1.06f else 1f, tween(120), label = "press")
                    val col = buttons[k].color
                    Box(
                        Modifier.weight(1f).aspectRatio(1f).padding(8.dp)
                            .graphicsLayer { scaleX = scale; scaleY = scale }
                            .shadow(if (on) 16.dp else 6.dp, RoundedCornerShape(28.dp))
                            .background(
                                Brush.radialGradient(
                                    if (on) listOf(Color.White, col.lighter(0.4f), col)
                                    else listOf(col.lighter(0.25f), col.darker(0.1f), col.darker(0.35f))
                                )
                            )
                            .clickable {
                                if (watching) return@clickable
                                lit = k
                                Sound.tone(freqs[k])
                                scope.launch { delay(250); if (lit == k) lit = -1 }
                                if (k == seq[input]) {
                                    input++
                                    if (input == seq.size) {
                                        watching = true
                                        star = true
                                        s.award(Act.MEMORY, 1, g.key)
                                        scope.launch {
                                            delay(400); Sound.happy(); s.say(S.great)
                                            delay(1400)
                                            seq = if (seq.size >= maxLen) List(2) { (0..3).random() } else seq + (0..3).random()
                                        }
                                    }
                                } else {
                                    watching = true
                                    scope.launch {
                                        delay(300); Sound.soft(); s.say(S.copyAgain)
                                        delay(1500); replay++
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(buttons[k].label.get(s.lang), fontSize = 18.sp, fontWeight = FontWeight.Bold,
                            color = if (k == 3) Ink else Color.White)
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ---------------------------------------------------------------- 4. What Comes Next?

data class Tok(val shape: ShapeKind? = null, val emoji: String? = null, val color: Color = Color.Gray, val big: Boolean = true, val count: Int = 1)

@Composable
fun TokView(t: Tok, size: Dp) {
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        if (t.emoji != null) {
            if (t.count <= 1) {
                Text(t.emoji, fontSize = (size.value * (if (t.big) 0.62f else 0.38f)).sp)
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    List(t.count) { t.emoji }.chunked(3).forEach { row ->
                        Row { row.forEach { Text(it, fontSize = (size.value * 0.2f).sp) } }
                    }
                }
            }
        } else if (t.shape != null) {
            Canvas(Modifier.fillMaxSize()) {
                val k = if (t.big) 0.9f else 0.5f
                val sz = Size(size.toPx() * k, size.toPx() * k)
                translate((this.size.width - sz.width) / 2f, (this.size.height - sz.height) / 2f) {
                    drawShadedPart(shapePath(t.shape, sz), t.color, sz.width)
                }
            }
        }
    }
}

private val PATTERN_COLOURS get() = COLOURS.take(7).filter { it.color != Color.White }.map { it.color }
private val PATTERN_SHAPES = listOf(ShapeKind.CIRCLE, ShapeKind.SQUARE, ShapeKind.TRIANGLE, ShapeKind.STAR, ShapeKind.HEART)

/** Returns (shown items, answer, three choices). */
fun makePattern(band: Int): Triple<List<Tok>, Tok, List<Tok>> {
    val cols = PATTERN_COLOURS.shuffled()
    val shapes = PATTERN_SHAPES.shuffled()
    val emojis = (FRUITS + ANIMALS).shuffled().map { it.emoji }
    fun finish(unit: List<Tok>, extra: Tok, len: Int): Triple<List<Tok>, Tok, List<Tok>> {
        val shown = List(len) { unit[it % unit.size] }
        val ans = unit[len % unit.size]
        val opts = (unit.distinct() + extra).distinct().filter { it != ans }.shuffled().take(2) + ans
        return Triple(shown, ans, opts.shuffled())
    }
    return when (band) {
        0 -> if ((0..1).random() == 0) {
            val a = Tok(ShapeKind.CIRCLE, color = cols[0]); val b = Tok(ShapeKind.CIRCLE, color = cols[1])
            finish(listOf(a, b), Tok(ShapeKind.CIRCLE, color = cols[2]), (4..5).random())
        } else {
            val a = Tok(emoji = emojis[0]); val b = Tok(emoji = emojis[1])
            finish(listOf(a, b), Tok(emoji = emojis[2]), (4..5).random())
        }
        1 -> {
            val a = Tok(shapes[0], color = cols[0]); val b = Tok(shapes[1], color = cols[1]); val c = Tok(shapes[2], color = cols[2])
            if ((0..1).random() == 0) finish(listOf(a, a, b), c, (5..6).random())
            else finish(listOf(a, b, c), Tok(shapes[3], color = cols[3]), (5..6).random())
        }
        else -> when ((0..2).random()) {
            0 -> { // growing pattern: 1, 2, 3, 4 → 5
                val e = emojis[0]
                val start = (1..2).random()
                val shown = List(4) { Tok(emoji = e, count = start + it) }
                val ans = Tok(emoji = e, count = start + 4)
                val opts = listOf(ans, Tok(emoji = e, count = start + 3), Tok(emoji = e, count = start + 5)).shuffled()
                Triple(shown, ans, opts)
            }
            1 -> { // size + colour + shape
                val a = Tok(shapes[0], color = cols[0], big = true); val b = Tok(shapes[1], color = cols[1], big = false)
                val shown = List(5) { if (it % 2 == 0) a else b }
                val opts = listOf(b, b.copy(big = true), b.copy(color = cols[2])).shuffled()
                Triple(shown, b, opts)
            }
            else -> {
                val a = Tok(shapes[0], color = cols[0], big = true)
                val b = Tok(shapes[0], color = cols[0], big = false)
                val c = Tok(shapes[1], color = cols[1], big = true)
                finish(listOf(a, b, c), c.copy(big = false), 6)
            }
        }
    }
}

@Composable
fun WhatNextGame(s: AppState) {
    val g = BrainGame.WHAT_NEXT
    val band = s.band(Subject.THINKING)
    val holder = remember { arrayOf<List<Tok>>(emptyList()) }
    ChoiceGame(
        s, g.group, 3,
        makeRound = {
            val (shown, ans, opts) = makePattern(band)
            holder[0] = shown
            Round(s.t(S.nextPrompt), opts, ans, s.t(S.great))
        },
        header = { r ->
            val grow by animateFloatAsState(if (r.solved.value) 1f else 0f, spring(dampingRatio = 0.45f), label = "slot")
            Column(
                Modifier.fillMaxWidth().padding(12.dp).shadow(5.dp, RoundedCornerShape(20.dp))
                    .background(Color(0xFFF1F8FF)).padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val cells: List<Tok?> = holder[0] + listOf(null)
                cells.chunked(4).forEach { row ->
                    Row {
                        row.forEach { t ->
                            Box(
                                Modifier.padding(4.dp).size(68.dp).clip(RoundedCornerShape(14.dp))
                                    .background(if (t == null) Color(0xFFFFF3C4) else Color.White)
                                    .border(if (t == null) 3.dp else 0.dp, Color(0xFFFFB300), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (t != null) TokView(t, 62.dp)
                                else if (grow > 0.01f) Box(Modifier.graphicsLayer { scaleX = grow; scaleY = grow }) { TokView(r.answer, 62.dp) }
                                else Text("?", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF8F00))
                            }
                        }
                    }
                }
            }
        },
        option = { TokView(it, 84.dp) },
        game = g.key,
        title = g.emoji + " " + s.t(g.title),
    )
}

// ---------------------------------------------------------------- 5. Odd One Out

data class OddTok(val item: Item? = null, val shape: ShapeKind? = null, val color: Color = Color.Gray)

@Composable
fun OddOneGame(s: AppState) {
    val g = BrainGame.ODD_ONE
    val band = s.band(Subject.THINKING)
    val named = COLOURS.take(7).filter { it.color != Color.White }
    ChoiceGame(
        s, g.group, 2,
        makeRound = {
            val l = s.lang
            val kinds = buildList {
                add(0); add(1); add(2)
                if (band >= 1) add(3)
                if (band >= 2) { add(4); add(4); add(3) }
            }
            val why: String
            val odd: OddTok
            val same: List<OddTok>
            when (kinds.random()) {
                0 -> { // obvious categories
                    val cats = listOf(Cat.FRUIT, Cat.ANIMAL, Cat.VEHICLE).shuffled()
                    same = itemsOf(cats[0]).shuffled().take(3).map { OddTok(item = it) }
                    val o = itemsOf(cats[1]).random()
                    odd = OddTok(item = o)
                    why = String.format(S.whyNot.get(l), o.name.get(l), cats[0].label.get(l))
                }
                1 -> { // colours
                    val c = named.shuffled()
                    same = PATTERN_SHAPES.shuffled().take(3).map { OddTok(shape = it, color = c[0].color) }
                    odd = OddTok(shape = PATTERN_SHAPES.random(), color = c[1].color)
                    why = String.format(S.whyColour.get(l), c[0].label.get(l))
                }
                2 -> { // shapes
                    val sh = PATTERN_SHAPES.shuffled()
                    same = named.shuffled().take(3).map { OddTok(shape = sh[0], color = it.color) }
                    odd = OddTok(shape = sh[1], color = named.random().color)
                    why = String.format(S.whyShape.get(l), sh[0].label.get(l))
                }
                3 -> { // fruits vs vegetables
                    val fruitSame = (0..1).random() == 0
                    val a = if (fruitSame) Cat.FRUIT else Cat.VEG
                    val b = if (fruitSame) Cat.VEG else Cat.FRUIT
                    same = itemsOf(a).shuffled().take(3).map { OddTok(item = it) }
                    val o = itemsOf(b).random()
                    odd = OddTok(item = o)
                    why = String.format(S.whyNot.get(l), o.name.get(l), a.label.get(l))
                }
                else -> { // land / water / bird
                    val hs = Habitat.entries.shuffled()
                    same = ANIMALS.filter { it.habitat == hs[0] }.shuffled().take(3).map { OddTok(item = it) }
                    val o = ANIMALS.filter { it.habitat == hs[1] }.random()
                    odd = OddTok(item = o)
                    why = String.format(S.whyNot.get(l), o.name.get(l), hs[0].label.get(l))
                }
            }
            Round(s.t(S.oddPrompt), (same + odd).shuffled(), odd, s.t(S.great) + " " + why)
        },
        header = {},
        option = { t ->
            if (t.item != null) Text(t.item.emoji, fontSize = 72.sp)
            else Canvas(Modifier.fillMaxSize().padding(22.dp)) { drawShadedPart(shapePath(t.shape!!, size), t.color, size.width) }
        },
        game = g.key,
        title = g.emoji + " " + s.t(g.title),
    )
}

// ---------------------------------------------------------------- 10. First Sound

@Composable
fun FirstSoundGame(s: AppState) {
    val g = BrainGame.FIRST_SOUND
    val n = when (s.lvl(Subject.LETTERS)) {
        1, 2 -> 2
        3 -> 3
        else -> 4
    }
    val holder = remember { arrayOf(ITEMS[0]) }
    ChoiceGame(
        s, g.group, 2,
        makeRound = {
            val l = s.lang
            val item = ITEMS.filter { firstLetter(it, l) != null }.random()
            holder[0] = item
            val letter = firstLetter(item, l)!!
            val opts = (lettersFor(l).filter { it != letter }.shuffled().take(n - 1) + letter).shuffled()
            val word = item.name.get(l)
            Round(
                s.t(S.firstSoundShort), opts, letter,
                s.t(S.great) + " " + String.format(S.startsWith.get(l), word, letter),
                speak = String.format(S.firstSoundQ.get(l), word)
            )
        },
        header = {
            Box(Modifier.fillMaxWidth().padding(10.dp), contentAlignment = Alignment.Center) {
                Box(
                    Modifier.size(150.dp).shadow(8.dp, CircleShape)
                        .background(Brush.radialGradient(listOf(Color.White, Color(0xFFFFF3C4), Color(0xFFFFD54F)))),
                    contentAlignment = Alignment.Center
                ) { Text(holder[0].emoji, fontSize = 86.sp) }
            }
        },
        option = { Text(it, fontSize = 56.sp, fontWeight = FontWeight.Bold, color = Indigo) },
        game = g.key,
        title = g.emoji + " " + s.t(g.title),
        tileHeight = 0.7f,
    )
}

// ---------------------------------------------------------------- 11. Missing Number

@Composable
fun MissingNumberGame(s: AppState) {
    val g = BrainGame.MISSING_NUMBER
    val level = s.lvl(Subject.NUMBERS)
    val band = bandOf(level)
    val max = maxNumber(level)
    val len = if (level == 1) 4 else 5
    val holder = remember { arrayOf<List<Int>>(emptyList()) }
    val hideAt = remember { intArrayOf(0) }
    ChoiceGame(
        s, g.group, 3,
        makeRound = {
            val kind = when {
                level >= 4 -> (0..3).random()   // 0 forward, 1 backward, 2 in 2s, 3 in 10s
                level == 3 -> (0..2).random().let { if (it == 1) 2 else it }
                else -> 0
            }
            val step = when (kind) {
                2 -> 2
                3 -> 10
                else -> 1
            }
            val nums = if (kind != 1) {
                val start = if (step == 10) 10 else (1..(max - (len - 1) * step).coerceAtLeast(1)).random()
                List(len) { start + it * step }
            } else {
                val start = (len..max).random()
                List(len) { start - it }
            }
            val hide = (1 until len).random()
            holder[0] = nums; hideAt[0] = hide
            val ans = nums[hide]
            val d = if (step == 1) 1 else step
            val opts = (listOf(ans + d, ans - d, ans + 2 * d, ans + 1).filter { it in 1..max && it != ans }.distinct().shuffled().take(2) + ans).shuffled()
            val spoken = nums.mapIndexed { i, v -> if (i == hide) "…" else "$v" }.joinToString(", ")
            Round(s.t(S.missingPrompt), opts, ans, "$ans! " + s.t(S.great), speak = "$spoken. " + s.t(S.missingPrompt))
        },
        header = { r ->
            val grow by animateFloatAsState(if (r.solved.value) 1f else 0f, spring(dampingRatio = 0.45f), label = "num")
            Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.Center) {
                holder[0].forEachIndexed { i, v ->
                    val gap = i == hideAt[0]
                    Box(
                        Modifier.padding(3.dp).size(58.dp).shadow(4.dp, RoundedCornerShape(14.dp))
                            .background(if (gap) Color(0xFFFFF3C4) else Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            !gap -> Text("$v", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Ink)
                            grow > 0.01f -> Text("$v", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Good,
                                modifier = Modifier.graphicsLayer { scaleX = grow; scaleY = grow })
                            else -> Text("?", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF8F00))
                        }
                    }
                }
            }
        },
        option = { Text("$it", fontSize = 46.sp, fontWeight = FontWeight.Bold, color = Indigo) },
        game = g.key,
        title = g.emoji + " " + s.t(g.title),
    )
}

// ---------------------------------------------------------------- 12. Count and Add

private class AddQ(val a: Int, val b: Int, val emoji: String, val subtract: Boolean)

@Composable
fun CountAddGame(s: AppState) {
    val g = BrainGame.COUNT_ADD
    val level = s.lvl(Subject.NUMBERS)
    val band = bandOf(level)
    val max = when (level) {
        1 -> 3
        2 -> 5
        else -> 10
    }
    val holder = remember { arrayOf(AddQ(1, 1, "🍎", false)) }
    ChoiceGame(
        s, g.group, 3,
        makeRound = {
            val sub = level >= 4 && (0..1).random() == 0
            val q = if (!sub) {
                val a = (1 until max).random()
                val b = (1..(max - a)).random()
                AddQ(a, b, (FRUITS + ANIMALS).random().emoji, false)
            } else {
                val n = (3..max).random()
                AddQ(n, (1 until n).random(), "🐦", true)
            }
            holder[0] = q
            val ans = if (q.subtract) q.a - q.b else q.a + q.b
            val opts = (listOf(ans + 1, ans - 1, ans + 2).filter { it >= 0 && it != ans }.shuffled().take(2) + ans).shuffled()
            val prompt = if (q.subtract) String.format(S.flyAway.get(s.lang), q.b) else s.t(S.countAll)
            Round(prompt, opts, ans, "$ans! " + s.t(S.great), speak = "")
        },
        header = { r ->
            val q = holder[0]
            var hi by remember(r) { mutableIntStateOf(-1) }
            var flown by remember(r) { mutableStateOf(false) }
            LaunchedEffect(r) {
                delay(400)
                for (i in 0 until q.a + (if (q.subtract) 0 else q.b)) {
                    hi = i; s.sayText("${i + 1}"); delay(800)
                }
                hi = -1
                if (q.subtract) flown = true
                delay(300)
                s.sayText(r.prompt)
            }
            Column(Modifier.fillMaxWidth().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                if (level <= 2) Text(s.t(S.agesFivePlus), fontSize = 13.sp, color = Color.Gray)
                @Composable
                fun obj(index: Int, faded: Boolean) {
                    val on = hi == index
                    val sc by animateFloatAsState(if (on) 1.35f else 1f, tween(180), label = "count")
                    val fly by animateFloatAsState(if (faded) 1f else 0f, tween(800), label = "fly")
                    Box(
                        Modifier.padding(3.dp).size(46.dp)
                            .graphicsLayer { scaleX = sc; scaleY = sc; translationY = -60f * fly; alpha = 1f - 0.75f * fly }
                            .clip(CircleShape).background(if (on) Color(0xFFFFE082) else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) { Text(q.emoji, fontSize = 30.sp) }
                }
                if (!q.subtract) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column { (0 until q.a).chunked(3).forEach { row -> Row { row.forEach { obj(it, false) } } } }
                        Text("  +  ", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Indigo)
                        Column { (q.a until q.a + q.b).chunked(3).forEach { row -> Row { row.forEach { obj(it, false) } } } }
                        Text("  = ?", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Indigo)
                    }
                } else {
                    (0 until q.a).chunked(5).forEach { row ->
                        Row { row.forEach { obj(it, flown && it >= q.a - q.b) } }
                    }
                }
            }
        },
        option = { Text("$it", fontSize = 46.sp, fontWeight = FontWeight.Bold, color = Indigo) },
        game = g.key,
        title = g.emoji + " " + s.t(g.title),
    )
}

// ---------------------------------------------------------------- 13. Listen and Do

data class Obj(val shape: ShapeKind, val colour: ColourItem)

fun describe(o: Obj, l: Lang) = o.colour.label.get(l) + " " + o.shape.label.get(l)

fun instruction(targets: List<Obj>, l: Lang): String = when (l) {
    Lang.EN -> "Tap the " + targets.joinToString(", then the ") { describe(it, l) } + "."
    Lang.TE -> targets.joinToString(", తర్వాత ") { describe(it, l) } + " నొక్కు."
    Lang.HI -> targets.joinToString(", फिर ") { describe(it, l) } + " दबाओ।"
}

@Composable
fun ListenDoGame(s: AppState) {
    val g = BrainGame.LISTEN_DO
    val steps = s.band(Subject.THINKING) + 1
    var round by remember { mutableIntStateOf(0) }
    val objs = remember(round) {
        val combos = PATTERN_SHAPES.flatMap { sh -> COLOURS.take(6).map { Obj(sh, it) } }.shuffled()
        combos.take(6)
    }
    val targets = remember(round) { objs.shuffled().take(steps) }
    val marks = remember(round) { mutableStateMapOf<Obj, Int>() }
    var progress by remember(round) { mutableIntStateOf(0) }
    var won by remember(round) { mutableStateOf(false) }
    val text = instruction(targets, s.lang)

    LaunchedEffect(round) { delay(300); s.sayText(text) }
    LaunchedEffect(won) { if (won) { delay(1700); round++ } }

    GameFrame(s, g, text, { s.sayText(text) }, celebrate = won) {
        objs.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                row.forEach { o ->
                    Box(
                        Modifier.weight(1f).aspectRatio(1f).padding(6.dp).shadow(5.dp, RoundedCornerShape(22.dp))
                            .background(Color.White)
                            .border(4.dp, if (o in marks) Good else Color(0xFFDADAEA), RoundedCornerShape(22.dp))
                            .clickable {
                                if (won || o in marks) return@clickable
                                if (o == targets[progress]) {
                                    Sound.pop()
                                    marks[o] = progress + 1
                                    progress++
                                    if (progress == targets.size) {
                                        won = true; Sound.happy(); s.award(Act.MATHS, 1, g.key); s.say(S.great)
                                    }
                                } else {
                                    Sound.soft(); s.say(S.listenWrong)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(Modifier.fillMaxSize().padding(18.dp)) {
                            drawShadedPart(shapePath(o.shape, size), o.colour.color, size.width)
                        }
                        marks[o]?.let {
                            Box(
                                Modifier.align(Alignment.TopEnd).padding(6.dp).size(28.dp).clip(CircleShape).background(Good),
                                contentAlignment = Alignment.Center
                            ) { Text("$it", color = Color.White, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        BigButton("🔊 " + s.t(S.hearAgain), modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) { s.sayText(text) }
        Spacer(Modifier.height(16.dp))
    }
}

@Suppress("unused")
private fun keep(): Any = listOf(PathEffect.dashPathEffect(floatArrayOf(1f, 1f)), Stroke(1f), Offset.Zero)
