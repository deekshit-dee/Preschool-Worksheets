package com.deekshit.preschool

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

enum class PuzzleMode(val label: L) {
    JIGSAW(S.jigsaw), MEMORY(S.memory), ODD(S.oddOne), NEXT(S.whatNext), MISSING(S.missingNum)
}

val CATEGORIES = listOf(
    listOf("🍎", "🍌", "🍇", "🍓", "🍊", "🥭", "🍉", "🍍", "🍒", "🍐"),
    listOf("🐶", "🐱", "🐘", "🦁", "🐰", "🐄", "🐒", "🐯", "🐻", "🐼"),
    listOf("🚗", "🚌", "🚲", "✈️", "🚂", "🚀", "🚜", "🛵", "🚑", "🚒"),
    listOf("🐟", "🐙", "🐬", "🦀", "🐳", "🦈", "🐠", "🦑"),
)

@Composable
fun PuzzlesScreen(s: AppState) {
    var mode by remember { mutableStateOf(PuzzleMode.JIGSAW) }
    val age = s.current?.age ?: 4
    val chips: @Composable () -> Unit = {
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp)) {
            PuzzleMode.entries.forEach { m -> Chip(s.t(m.label), mode == m) { mode = m } }
        }
    }
    key(mode) {
        when (mode) {
            PuzzleMode.JIGSAW -> JigsawGame(s, chips)
            PuzzleMode.MEMORY -> MemoryGame(s, chips)
            PuzzleMode.ODD -> ChoiceGame(
                s, Act.PUZZLES, 2,
                makeRound = {
                    val cats = CATEGORIES.shuffled()
                    val same = cats[0].shuffled().take(3)
                    val odd = cats[1].random()
                    Round(s.t(S.oddPrompt), (same + odd).shuffled(), odd, s.t(S.great))
                },
                header = {},
                option = { Text(it, fontSize = 60.sp) },
                extra = chips
            )
            PuzzleMode.NEXT -> {
                val seq = remember { arrayOf<List<String>>(emptyList()) }
                ChoiceGame(
                    s, Act.PUZZLES, 3,
                    makeRound = {
                        val c = CATEGORIES.random().shuffled()
                        val type = if (age <= 3) (0..1).random() else (0..3).random()
                        val unit = when (type) {
                            0 -> listOf(c[0], c[1])
                            1 -> listOf(c[0], c[0], c[1])
                            2 -> listOf(c[0], c[1], c[1])
                            else -> listOf(c[0], c[1], c[2])
                        }
                        val shown = unit.size * 2 + 1
                        seq[0] = List(shown) { unit[it % unit.size] }
                        val ans = unit[shown % unit.size]
                        Round(s.t(S.nextPrompt), listOf(c[0], c[1], c[2]).shuffled(), ans, s.t(S.great))
                    },
                    header = { SequenceRow(seq[0] + "❓", 34) },
                    option = { Text(it, fontSize = 56.sp) },
                    extra = chips
                )
            }
            PuzzleMode.MISSING -> {
                val seq = remember { arrayOf<List<String>>(emptyList()) }
                ChoiceGame(
                    s, Act.PUZZLES, 3,
                    makeRound = {
                        val step = if (age >= 5 && (0..2).random() == 0) 2 else 1
                        val maxStart = when {
                            age <= 3 -> 1
                            age == 4 -> 6
                            else -> 11
                        }
                        val start = (1..maxStart).random()
                        val nums = (0 until 5).map { start + it * step }
                        val hide = (1..4).random()
                        val ans = nums[hide]
                        seq[0] = nums.mapIndexed { i, v -> if (i == hide) "❓" else "$v" }
                        val opts = (listOf(ans, ans + step, ans + 2 * step, ans - step).filter { it > 0 && it != nums[hide - 1] }
                            .distinct().take(2) + ans).distinct().shuffled()
                        Round(s.t(S.missingPrompt), opts, ans, "$ans! " + s.t(S.great))
                    },
                    header = { SequenceRow(seq[0], 36, bold = true) },
                    option = { Text("$it", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = Indigo) },
                    extra = chips
                )
            }
        }
    }
}

@Composable
fun SequenceRow(items: List<String>, fontSize: Int, bold: Boolean = false) {
    Column(
        Modifier.fillMaxWidth().padding(12.dp).shadow(4.dp, RoundedCornerShape(20.dp))
            .background(Color(0xFFFFF0F7)).padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items.chunked(5).forEach { row ->
            Row {
                row.forEach {
                    Box(
                        Modifier.padding(3.dp).size((fontSize + 22).dp).clip(RoundedCornerShape(12.dp))
                            .background(if (it == "❓") Color(0xFFFFE082) else Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(it, fontSize = fontSize.sp, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal, color = Ink)
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Jigsaw

@Composable
fun JigsawGame(s: AppState, chips: @Composable () -> Unit) {
    val age = s.current?.age ?: 4
    val n = when {
        age <= 3 -> 2
        age <= 5 -> 3
        else -> 4
    }
    var round by remember { mutableIntStateOf(0) }
    val picIdx = remember(round) { PICTURES.indices.random() }
    val pic = PICTURES[picIdx]
    val colours = remember(round) { autoColours(pic, picIdx) }
    val order = remember(round) {
        val solvedOrder = (0 until n * n).toList()
        var p = solvedOrder.shuffled()
        while (p == solvedOrder) p = solvedOrder.shuffled()
        mutableStateListOf<Int>().apply { addAll(p) }
    }
    var sel by remember(round) { mutableIntStateOf(-1) }
    var moves by remember(round) { mutableIntStateOf(0) }
    var solved by remember(round) { mutableStateOf(false) }
    var star by remember(round) { mutableStateOf(false) }

    LaunchedEffect(round) { s.say(S.jigsawPrompt) }
    LaunchedEffect(star) { if (star) { delay(1500); star = false } }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            TopBar(s, Act.PUZZLES.emoji + " " + s.t(Act.PUZZLES.title))
            chips()
            Text(s.t(if (solved) S.solved else S.jigsawPrompt), Modifier.fillMaxWidth().padding(10.dp),
                fontSize = 19.sp, fontWeight = FontWeight.Bold, color = if (solved) Good else Ink, textAlign = TextAlign.Center)
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(86.dp).shadow(4.dp, RoundedCornerShape(12.dp)).background(Color.White)
                ) {
                    Canvas(Modifier.fillMaxSize()) { drawPicture(pic, colours, size.width) }
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(pic.name.get(s.lang), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Text(s.t(S.moves) + ": $moves", fontSize = 16.sp, color = Color.Gray)
                }
            }
            Spacer(Modifier.height(10.dp))
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp).shadow(8.dp, RoundedCornerShape(16.dp))
                    .background(Color.White).padding(4.dp)
            ) {
                for (r in 0 until n) {
                    Row(Modifier.fillMaxWidth()) {
                        for (c in 0 until n) {
                            val pos = r * n + c
                            val tile = order[pos]
                            Box(
                                Modifier.weight(1f).aspectRatio(1f).padding(if (solved) 0.dp else 2.dp)
                                    .border(if (sel == pos) 4.dp else if (solved) 0.dp else 1.dp,
                                        if (sel == pos) Indigo else Color(0xFFCCCCCC))
                                    .clickable {
                                        if (solved) return@clickable
                                        if (sel == -1) {
                                            sel = pos
                                        } else {
                                            if (sel != pos) {
                                                val tmp = order[sel]; order[sel] = order[pos]; order[pos] = tmp
                                                moves++
                                            }
                                            sel = -1
                                            if (order.indices.all { order[it] == it }) {
                                                solved = true; star = true
                                                s.award(Act.PUZZLES); s.say(S.solved)
                                            }
                                        }
                                    }
                            ) {
                                Canvas(Modifier.fillMaxSize()) {
                                    val ts = size.width
                                    val tr = tile / n
                                    val tc = tile % n
                                    clipRect(0f, 0f, ts, size.height) {
                                        translate(-tc * ts, -tr * ts) { drawPicture(pic, colours, ts * n) }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            BigButton("🔄 " + s.t(S.newPuzzle), color = if (solved) Good else Color.Gray,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) { round++ }
            Spacer(Modifier.height(16.dp))
        }
        Celebrate(star)
    }
}

// ---------------------------------------------------------------- Memory cards

@Composable
fun MemoryGame(s: AppState, chips: @Composable () -> Unit) {
    val age = s.current?.age ?: 4
    val pairs = when {
        age <= 3 -> 3
        age == 4 -> 4
        else -> 6
    }
    val cols = if (pairs == 3) 3 else 4
    var round by remember { mutableIntStateOf(0) }
    val cards = remember(round) { val e = EMOJIS.shuffled().take(pairs); (e + e).shuffled() }
    val open = remember(round) { mutableStateListOf<Int>() }
    val matched = remember(round) { mutableStateListOf<Int>() }
    var moves by remember(round) { mutableIntStateOf(0) }
    var solved by remember(round) { mutableStateOf(false) }
    var star by remember(round) { mutableStateOf(false) }

    LaunchedEffect(round) { s.say(S.memoryPrompt) }
    LaunchedEffect(open.size, round) {
        if (open.size == 2) {
            val a = open[0]
            val b = open[1]
            if (cards[a] == cards[b]) {
                delay(300)
                matched.add(a); matched.add(b); open.clear()
                if (matched.size == cards.size) {
                    solved = true; star = true
                    s.award(Act.PUZZLES); s.say(S.solved)
                }
            } else {
                delay(900)
                open.clear()
            }
        }
    }
    LaunchedEffect(star) { if (star) { delay(1500); star = false } }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            TopBar(s, Act.PUZZLES.emoji + " " + s.t(Act.PUZZLES.title))
            chips()
            Text(s.t(if (solved) S.solved else S.memoryPrompt), Modifier.fillMaxWidth().padding(10.dp),
                fontSize = 19.sp, fontWeight = FontWeight.Bold, color = if (solved) Good else Ink, textAlign = TextAlign.Center)
            Text(s.t(S.moves) + ": $moves", Modifier.fillMaxWidth(), fontSize = 16.sp, color = Color.Gray, textAlign = TextAlign.Center)
            cards.indices.chunked(cols).forEach { row ->
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                    row.forEach { i ->
                        val faceUp = i in open || i in matched
                        Box(
                            Modifier.weight(1f).aspectRatio(0.8f).padding(5.dp)
                                .shadow(if (i in matched) 1.dp else 6.dp, RoundedCornerShape(16.dp))
                                .background(
                                    if (faceUp) Brush.verticalGradient(listOf(Color.White, Color(0xFFEDEBFF)))
                                    else Brush.linearGradient(listOf(Color(0xFF8C8CF0), Indigo, Color(0xFF3A3AA8)))
                                )
                                .clickable {
                                    if (!solved && open.size < 2 && i !in open && i !in matched) {
                                        open.add(i)
                                        if (open.size == 2) moves++
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (faceUp) cards[i] else "?", fontSize = if (faceUp) 40.sp else 34.sp,
                                color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            Spacer(Modifier.height(12.dp))
            BigButton("🔄 " + s.t(S.newPuzzle), color = if (solved) Good else Color.Gray,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) { round++ }
            Spacer(Modifier.height(16.dp))
        }
        Celebrate(star)
    }
}

@Suppress("unused")
private fun keepImports(): Pair<Offset, Size> = Offset.Zero to Size.Zero
