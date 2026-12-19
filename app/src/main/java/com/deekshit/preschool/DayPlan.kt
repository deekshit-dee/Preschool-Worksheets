package com.deekshit.preschool

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** One to-do item of a day's plan. [open] takes the child straight to the activity. */
class PlanTask(val key: String, val icon: String, val text: String, val open: (() -> Unit)?)

private val WORLD_TOPICS = listOf(LearnTopic.ANIMALS, LearnTopic.FRUITS, LearnTopic.VEHICLES, LearnTopic.VEGETABLES)
private val SHEETS = listOf(SheetKind.LETTERS, SheetKind.NUMBERS, SheetKind.COUNTING, SheetKind.MATCHING, SheetKind.PUZZLES, SheetKind.SHAPES, SheetKind.COLOURING)

fun isRevisionDay(day: Int) = day % 7 == 0

/** Counts only teaching days (every 7th day is revision). */
private fun teachDay(day: Int) = day - day / 7

/**
 * Builds the to-do list for [day] from the child's curriculum levels: a number, a letter,
 * tracing, a shape and colour, a picture word, a brain game, colouring, a worksheet and a talk tip.
 */
fun dayTasks(s: AppState, c: Child, day: Int): List<PlanTask> {
    val l = c.lang
    fun f(x: L, vararg a: Any) = String.format(x.get(l), *a)
    val tasks = mutableListOf<PlanTask>()
    val nLevel = c.level(Subject.NUMBERS)
    val maxN = maxNumber(nLevel)
    if (isRevisionDay(day)) {
        val t = teachDay(day)
        val perDay = if (nLevel >= 3) 2 else 1
        val upTo = minOf(maxN, t * perDay)
        val letterUpTo = EN_CAPS[minOf(25, t - 1).coerceAtLeast(0)]
        tasks += PlanTask("rev_numbers", "🔁", f(S.taskReviseNumbers, upTo)) { s.screen = Screen.Learn(LearnTopic.NUMBERS, 0) }
        tasks += PlanTask("rev_letters", "🔁", f(S.taskReviseLetters, letterUpTo)) { s.screen = Screen.Learn(LearnTopic.ABC, 0) }
        tasks += PlanTask("rev_count", "🍎", f(S.taskGame, s.t(S.counting))) { s.screen = Screen.Play(Act.COUNTING) }
        tasks += PlanTask("rev_memory", "🃏", f(S.taskGame, BrainGame.MEMORY_MATCH.title.get(l))) { s.screen = Screen.Game(BrainGame.MEMORY_MATCH) }
        tasks += PlanTask("rev_sheet", "🖨️", f(S.taskWorksheet, S.puzzlesSheet.get(l))) { s.printKind = SheetKind.PUZZLES; s.screen = Screen.Print }
        tasks += PlanTask("rev_talk", "💬", S.taskRevisionTalk.get(l), null)
        return tasks
    }
    val t = teachDay(day)
    // Number of the day (2 a day from UKG, so 50 numbers fit the year)
    val perDay = if (nLevel >= 3) 2 else 1
    val n1 = ((t - 1) * perDay) % maxN + 1
    val nums = if (perDay == 2 && n1 < maxN) "$n1, ${n1 + 1}" else "$n1"
    tasks += PlanTask("number", "🔢", f(S.taskLearnNumber, nums)) { s.screen = Screen.Learn(LearnTopic.NUMBERS, n1 - 1) }
    // Letter of the day
    val li = (t - 1) % 26
    val letter = EN_CAPS[li]
    val letterText = if (c.level(Subject.LETTERS) >= 3) "$letter ${letter.lowercase()}" else letter
    tasks += PlanTask("letter", "🔤", f(S.taskLearnLetter, letterText)) { s.screen = Screen.Learn(LearnTopic.ABC, li) }
    if (l != Lang.EN) {
        val mine = buildCards(LearnTopic.MY_LETTERS, l, c.level(Subject.LETTERS))
        if (mine.isNotEmpty()) {
            val mi = (t - 1) % mine.size
            tasks += PlanTask("my_letter", LearnTopic.MY_LETTERS.icon(l), f(S.taskLearnLetter, (mine[mi].visual as? Visual.Letter)?.big ?: mine[mi].title)) {
                s.screen = Screen.Learn(LearnTopic.MY_LETTERS, mi)
            }
        }
    }
    // Tracing
    tasks += PlanTask("trace_letter", "✏️", f(S.taskTrace, letter)) { s.traceGlyph = letter; s.screen = Screen.Play(Act.TRACE_LETTERS) }
    tasks += PlanTask("trace_number", "✏️", f(S.taskTrace, "$n1")) { s.traceGlyph = "$n1"; s.screen = Screen.Play(Act.TRACE_NUMBERS) }
    // Shape and colour
    val shapes = buildCards(LearnTopic.SHAPES, l, c.level(Subject.SHAPES))
    val si = (t - 1) % shapes.size
    tasks += PlanTask("shape", "🔷", f(S.taskShape, shapes[si].title)) { s.screen = Screen.Learn(LearnTopic.SHAPES, si) }
    val colours = buildCards(LearnTopic.COLOURS, l, c.level(Subject.SHAPES))
    val ci = (t - 1) % colours.size
    tasks += PlanTask("colour", "🎨", f(S.taskColour, colours[ci].title)) { s.screen = Screen.Learn(LearnTopic.COLOURS, ci) }
    // Picture word
    val topic = WORLD_TOPICS[(t - 1) % WORLD_TOPICS.size]
    val words = buildCards(topic, l, c.level(Subject.WORLD))
    val wi = ((t - 1) / WORLD_TOPICS.size) % words.size
    tasks += PlanTask("word", topic.emoji, f(S.taskWord, words[wi].title)) { s.screen = Screen.Learn(topic, wi) }
    // Brain game
    val games = BrainGame.entries.filter { it.minAge == 0 || nLevel >= 3 }
    val g = games[(t - 1) % games.size]
    tasks += PlanTask("game", g.emoji, f(S.taskGame, g.title.get(l))) { s.screen = Screen.Game(g) }
    // Colouring
    val pi = (t - 1) % PICTURES.size
    tasks += PlanTask("colouring", "🖍️", f(S.taskColouring, PICTURES[pi].name.get(l))) { s.colourPic = pi; s.screen = Screen.Play(Act.COLOURING) }
    // Worksheet
    val sheet = SHEETS[(t - 1) % SHEETS.size]
    tasks += PlanTask("sheet", "🖨️", f(S.taskWorksheet, sheetName(sheet, l))) { s.printKind = sheet; s.screen = Screen.Print }
    // Talk time for the parent / teacher
    val tipAct = Act.entries[(t - 1) % Act.entries.size]
    tasks += PlanTask("talk", "💬", f(S.taskTalk, tipAct.tip.get(l)), null)
    return tasks
}

fun sheetName(k: SheetKind, l: Lang): String = when (k) {
    SheetKind.LETTERS -> S.letterSet.get(l)
    SheetKind.NUMBERS -> S.numbersSheet.get(l)
    SheetKind.COUNTING -> S.countingSheet.get(l)
    SheetKind.MATCHING -> S.matchingSheet.get(l)
    SheetKind.PUZZLES -> S.puzzlesSheet.get(l)
    SheetKind.SHAPES -> S.shapesSheet.get(l)
    SheetKind.COLOURING -> S.colouringSheet.get(l)
}

fun Child.doneFor(day: Int): MutableSet<String> = planDone.getOrPut("$day") { mutableSetOf() }

/** The "Plan" tab: Day 1, Day 2 … to-do lists for the parent or teacher. */
@Composable
fun DayPlanTab(s: AppState) {
    val c = s.current ?: return
    s.tick
    val l = s.lang
    val ctx = LocalContext.current
    var view by remember(c.id) { mutableIntStateOf(c.planDay) }
    val tasks = dayTasks(s, c, view)
    val done = c.planDone["$view"] ?: emptySet()
    val doneCount = tasks.count { it.key in done }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AvatarView(c.avatar, c.photo, c.bg, 54.dp)
            Text("  🗓️ " + s.t(S.dayPlan), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
        }
        Text(s.t(S.planIntro), fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(vertical = 6.dp))

        // Day strip
        Row(Modifier.horizontalScroll(rememberScrollState())) {
            for (d in 1..maxOf(c.planDay + 6, 14)) {
                val all = dayTasks(s, c, d)
                val finished = all.all { it.key in (c.planDone["$d"] ?: emptySet<String>()) }
                Box(
                    Modifier.padding(3.dp).size(46.dp).clip(CircleShape)
                        .background(
                            when {
                                finished -> Color(0xFFC8E6C9)
                                d == c.planDay -> Color(0xFFFFE082)
                                isRevisionDay(d) -> Color(0xFFE1F5FE)
                                else -> Color.White
                            }
                        )
                        .border(if (d == view) 3.dp else 1.dp, if (d == view) Indigo else Color.LightGray, CircleShape)
                        .clickable { view = d },
                    contentAlignment = Alignment.Center
                ) { Text(if (finished) "✓$d" else "$d", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Ink) }
            }
        }
        Spacer(Modifier.height(8.dp))

        // Day header
        Column(
            Modifier.fillMaxWidth().shadow(6.dp, RoundedCornerShape(22.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFFFFF3C4), Color(0xFFE1F5FE)))).padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RoundIcon("◀") { if (view > 1) view-- }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(String.format(S.dayN.get(l), view), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Indigo)
                    Text(
                        when {
                            isRevisionDay(view) -> "🔁 " + s.t(S.revisionDay)
                            view == c.planDay -> "⭐ " + s.t(S.currentDay)
                            else -> ""
                        }, fontSize = 14.sp, color = Ink
                    )
                }
                RoundIcon("▶") { view++ }
            }
            Spacer(Modifier.height(6.dp))
            Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(Color.White)) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(doneCount.toFloat() / tasks.size).background(Good))
            }
            Text("$doneCount / ${tasks.size}", Modifier.fillMaxWidth(), textAlign = TextAlign.Center, fontSize = 14.sp, color = Ink)
        }
        Spacer(Modifier.height(10.dp))

        // Tasks
        tasks.forEach { task ->
            val isDone = task.key in done
            Row(
                Modifier.fillMaxWidth().padding(vertical = 4.dp).shadow(3.dp, RoundedCornerShape(16.dp))
                    .background(if (isDone) Color(0xFFE8F5E9) else Color.White).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(34.dp).clip(RoundedCornerShape(8.dp))
                        .background(if (isDone) Good else Color.White)
                        .border(2.dp, Good, RoundedCornerShape(8.dp))
                        .clickable {
                            val set = c.doneFor(view)
                            if (!set.remove(task.key)) set.add(task.key)
                            s.save()
                        },
                    contentAlignment = Alignment.Center
                ) { if (isDone) Text("✓", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp) }
                Text(task.icon, fontSize = 24.sp, modifier = Modifier.padding(horizontal = 8.dp))
                Text(task.text, Modifier.weight(1f), fontSize = 15.sp, color = Ink)
                task.open?.let { go ->
                    TextButton(onClick = {
                        c.doneFor(view).add(task.key); s.save()
                        go()
                    }) { Text(s.t(S.openTask) + " ▶", fontWeight = FontWeight.Bold, color = Indigo) }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        if (view == c.planDay) {
            BigButton(
                "✓ " + String.format(S.dayComplete.get(l), view + 1),
                color = if (doneCount == tasks.size) Good else Color.Gray, modifier = Modifier.fillMaxWidth()
            ) {
                c.planDay = view + 1; s.save(); view = c.planDay
                Sound.happy()
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BigButton("📤 " + s.t(S.sharePlan), color = Color(0xFF00897B), modifier = Modifier.weight(1f)) {
                val text = buildString {
                    append("Little Sparks – ${c.name}\n")
                    append(String.format(S.dayN.get(l), view)).append("\n\n")
                    tasks.forEach { append(if (it.key in done) "☑ " else "☐ ").append(it.icon).append(" ").append(it.text).append("\n") }
                }
                val i = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }
                ctx.startActivity(Intent.createChooser(i, s.t(S.sharePlan)))
            }
            if (view != c.planDay) {
                BigButton("⭐ " + s.t(S.setAsToday), color = Indigo, modifier = Modifier.weight(1f)) {
                    c.planDay = view; s.save()
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
