package com.deekshit.preschool

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Cream = Color(0xFFFFF8E7)
val Indigo = Color(0xFF5B5BD6)
val Ink = Color(0xFF2B2B3C)
val Good = Color(0xFF2E9E44)
val Bad = Color(0xFFE53935)

class MainActivity : ComponentActivity() {
    private lateinit var speaker: Speaker

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        speaker = Speaker(this)
        val state = AppState(applicationContext, speaker)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Indigo, secondary = Color(0xFFFF8F00))) {
                App(state)
            }
        }
    }

    override fun onDestroy() {
        speaker.shutdown()
        super.onDestroy()
    }
}

@Composable
fun App(s: AppState) {
    val ctx = LocalContext.current
    LaunchedEffect(Unit) {
        val info = Updater.latest()
        if (info != null && info.build > Updater.currentBuild(ctx)) s.update = info
    }
    BackHandler(enabled = s.screen != Screen.Profiles) { s.back() }
    Surface(Modifier.fillMaxSize(), color = Cream) {
        Box(Modifier.safeDrawingPadding()) {
            when (val sc = s.screen) {
                Screen.Profiles -> ProfilesScreen(s)
                is Screen.EditChild -> EditChildScreen(s, sc.child)
                Screen.Home -> HomeScreen(s)
                Screen.Print -> PrintScreen(s)
                Screen.Parent -> ParentScreen(s)
                is Screen.Game -> GameScreen(s, sc.game)
                is Screen.Learn -> LearnScreen(s, sc.topic, sc.start)
                Screen.Curriculum -> CurriculumScreen(s)
                is Screen.Play -> when (sc.act) {
                    Act.TRACE_LETTERS -> TracingScreen(s, numbers = false)
                    Act.TRACE_NUMBERS -> TracingScreen(s, numbers = true)
                    Act.COUNTING -> CountingScreen(s)
                    Act.MATCHING -> MatchingScreen(s)
                    Act.SHAPES -> ShapesScreen(s)
                    Act.COLOURS -> ColoursScreen(s)
                    Act.COLOURING -> ColouringScreen(s)
                    Act.PUZZLES -> BrainHubScreen(s, null)
                    Act.MEMORY, Act.LOGIC, Act.SPATIAL, Act.MATHS -> BrainHubScreen(s, sc.act)
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Shared pieces

@Composable
fun TopBar(s: AppState, title: String) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(48.dp).clip(CircleShape).background(Color.White).clickable { s.back() },
            contentAlignment = Alignment.Center
        ) { Text("←", fontSize = 26.sp, color = Ink) }
        Text(
            title, Modifier.weight(1f).padding(horizontal = 12.dp),
            fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink, maxLines = 1
        )
        s.tick // re-read stars when they change
        val c = s.current
        if (c != null) {
            Text("⭐ ${c.totalStars}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
        }
    }
    VoiceWarning(s)
}

@Composable
fun VoiceWarning(s: AppState) {
    val m = s.speaker.missing ?: return
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp).clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFFFE0B2)).clickable { s.speaker.missing = null }.padding(10.dp)
    ) { Text(S.voiceMissing.get(m) + "  ✕", fontSize = 13.sp, color = Ink) }
}

@Composable
fun BigButton(text: String, color: Color = Indigo, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick, modifier = modifier.height(56.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = RoundedCornerShape(18.dp)
    ) { Text(text, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
}

@Composable
fun Chip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.padding(4.dp).clip(RoundedCornerShape(20.dp))
            .background(if (selected) Indigo else Color.White)
            .border(2.dp, Indigo, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 8.dp)
    ) { Text(text, color = if (selected) Color.White else Indigo, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
fun Celebrate(show: Boolean) {
    if (!show) return
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("⭐", fontSize = 140.sp)
    }
}

@Composable
fun Card(color: Color = Color.White, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(color).padding(14.dp),
        content = content
    )
}

// ---------------------------------------------------------------- Profiles

@Composable
fun ProfilesScreen(s: AppState) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("✨⭐✨", fontSize = 44.sp)
        Text(S.appName.en, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Indigo)
        Spacer(Modifier.height(8.dp))
        listOf(Lang.EN, Lang.TE, Lang.HI).forEach {
            Text(S.whoIsLearning.get(it), fontSize = 17.sp, color = Ink, textAlign = TextAlign.Center)
        }
        UpdateBanner(s)
        Spacer(Modifier.height(10.dp))
        s.tick
        s.children.forEach { c ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(20.dp))
                    .background(Color.White).clickable {
                        s.current = c; s.screen = Screen.Home
                    }.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvatarView(c.avatar, c.photo, c.bg, 68.dp)
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(c.name, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Text("⭐ ${c.totalStars}   ·   ${c.lang.label}", fontSize = 15.sp, color = Color.Gray)
                }
                Text("✎", fontSize = 26.sp, color = Indigo,
                    modifier = Modifier.clickable { s.screen = Screen.EditChild(c) }.padding(8.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        BigButton("+  " + S.addChild.en + " / " + S.addChild.te + " / " + S.addChild.hi,
            modifier = Modifier.fillMaxWidth()) { s.screen = Screen.EditChild(null) }
    }
}


@Composable
fun EditChildScreen(s: AppState, child: Child?) {
    var name by remember { mutableStateOf(child?.name ?: "") }
    var avatar by remember { mutableStateOf(child?.avatar ?: AVATARS.random()) }
    var age by remember { mutableStateOf(child?.age ?: 4) }
    var lang by remember { mutableStateOf(child?.lang ?: Lang.EN) }
    var confirmDelete by remember { mutableStateOf(false) }
    val childId = remember { child?.id ?: java.util.UUID.randomUUID().toString() }
    var photo by remember { mutableStateOf(child?.photo) }
    var bg by remember { mutableStateOf(child?.bg ?: (0 until BUBBLE_COLOURS.size).random()) }
    var loading by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            loading = true
            scope.launch {
                val p = withContext(Dispatchers.IO) { importPhoto(ctx, uri, childId) }
                loading = false
                if (p != null) photo = p else Toast.makeText(ctx, S.photoError.get(lang), Toast.LENGTH_LONG).show()
            }
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text(S.editChild.get(lang), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            AvatarView(avatar, photo, bg, 130.dp)
            if (loading) Text("⏳", fontSize = 40.sp)
        }
        Spacer(Modifier.height(10.dp))
        BigButton("🖼️ " + S.choosePhoto.get(lang), color = Color(0xFF00897B), modifier = Modifier.fillMaxWidth()) {
            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        if (photo != null) {
            TextButton(onClick = { photo = null }, modifier = Modifier.fillMaxWidth()) {
                Text("✕ " + S.removePhoto.get(lang), color = Bad, fontSize = 16.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = name, onValueChange = { name = it.take(20) },
            label = { Text(S.childName.get(lang)) }, singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        Text(S.language.get(lang), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Row { Lang.entries.forEach { l -> Chip(l.label, lang == l) { lang = l } } }
        Spacer(Modifier.height(12.dp))
        Text(S.age.get(lang), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Row { (2..6).forEach { a -> Chip("$a", age == a) { age = a } } }
        Spacer(Modifier.height(12.dp))
        Text(S.bubbleColour.get(lang), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            BUBBLE_COLOURS.forEachIndexed { i, col ->
                Box(
                    Modifier.padding(3.dp).size(34.dp).clip(CircleShape).background(col)
                        .border(if (bg == i) 4.dp else 1.dp, if (bg == i) Indigo else Color.LightGray, CircleShape)
                        .clickable { bg = i }
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(S.pick3d.get(lang), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        AVATARS.chunked(6).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                row.forEach { a ->
                    Box(
                        Modifier.padding(4.dp).border(if (a == avatar && photo == null) 4.dp else 0.dp, Indigo, CircleShape)
                            .clickable { avatar = a; photo = null },
                        contentAlignment = Alignment.Center
                    ) { AvatarView(a, null, bg, 50.dp) }
                }
                repeat(6 - row.size) { Spacer(Modifier.size(58.dp)) }
            }
        }
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BigButton(S.save.get(lang), modifier = Modifier.weight(1f)) {
                val n = name.trim()
                if (n.isNotEmpty()) {
                    if (child == null) {
                        val c = Child(id = childId, name = n, avatar = avatar, age = age, lang = lang, photo = photo, bg = bg)
                        s.children.add(c)
                    } else {
                        child.name = n; child.avatar = avatar; child.age = age; child.lang = lang
                        child.photo = photo; child.bg = bg
                    }
                    cleanPhotos(ctx, childId, photo)
                    s.save()
                    s.screen = Screen.Profiles
                }
            }
            BigButton(S.cancel.get(lang), color = Color.Gray, modifier = Modifier.weight(1f)) {
                s.screen = Screen.Profiles
            }
        }
        if (child != null) {
            Spacer(Modifier.height(24.dp))
            TextButton(onClick = { confirmDelete = true }) {
                Text(S.delete.get(lang), color = Bad, fontSize = 16.sp)
            }
        }
    }
    if (confirmDelete && child != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            text = { Text(S.deleteConfirm.get(lang)) },
            confirmButton = {
                TextButton(onClick = {
                    s.children.remove(child)
                    cleanPhotos(ctx, child.id, null)
                    if (s.current == child) s.current = null
                    s.save(); confirmDelete = false; s.screen = Screen.Profiles
                }) { Text(S.delete.get(lang), color = Bad) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(S.cancel.get(lang)) } }
        )
    }
}

// ---------------------------------------------------------------- Home

@Composable
fun HomeScreen(s: AppState) {
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) {
            when (s.homeTab) {
                1 -> LearnTab(s)
                2 -> DayPlanTab(s)
                else -> PlayTab(s)
            }
        }
        BottomBar(s)
    }
}

@Composable
fun BottomBar(s: AppState) {
    Row(
        Modifier.fillMaxWidth().shadow(10.dp).background(Color.White).padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        listOf(
            Triple("🎮", S.play, 0), Triple("📖", S.learn, 1), Triple("🗓️", S.planTab, 2),
            Triple("🖨️", S.printables, 3), Triple("👪", S.parents, 4),
        ).forEach { (icon, label, i) ->
            val selected = i == s.homeTab
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                    .background(if (selected) Color(0xFFE8E6FF) else Color.Transparent)
                    .clickable {
                        when (i) {
                            0, 1, 2 -> s.homeTab = i
                            3 -> s.screen = Screen.Print
                            else -> s.screen = Screen.Parent
                        }
                    }.padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(icon, fontSize = 24.sp)
                Text(s.t(label), fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    color = if (selected) Indigo else Ink, maxLines = 1)
            }
        }
    }
}

@Composable
fun PlayTab(s: AppState) {
    val c = s.current ?: run { s.screen = Screen.Profiles; return }
    s.tick
    val done = c.doneOn[dayKey()] ?: emptySet<String>()
    val plan = s.planFor(c)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AvatarView(c.avatar, c.photo, c.bg, 64.dp)
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text(c.name, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("⭐ ${c.totalStars}", fontSize = 18.sp, color = Ink)
            }
            TextButton(onClick = { s.screen = Screen.Profiles }) { Text(s.t(S.switchChild)) }
        }
        Row { Lang.entries.forEach { l -> Chip(l.label, c.lang == l) { c.lang = l; s.save() } } }
        VoiceWarning(s)
        UpdateBanner(s)
        Spacer(Modifier.height(10.dp))

        Card(color = Color(0xFFFFF0C2)) {
            Text("📅 " + s.t(S.todayPlan), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(6.dp))
            plan.forEach { a ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(14.dp))
                        .background(Color.White).clickable { s.screen = Screen.Play(a) }.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(a.emoji, fontSize = 26.sp)
                    Text(s.t(a.title), Modifier.weight(1f).padding(start = 10.dp), fontSize = 18.sp, color = Ink)
                    Text(if (a.key in done) "✅" else "⬜", fontSize = 22.sp)
                }
            }
            Spacer(Modifier.height(6.dp))
            TodaysLearning(s)
            if (plan.all { it.key in done }) {
                Text("🎉 " + s.t(S.planDone), fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Good,
                    modifier = Modifier.padding(top = 6.dp))
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(s.t(S.activities), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(6.dp))
        Act.entries.filter { !it.isGameGroup }.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { a ->
                    Column(
                        Modifier.weight(1f).padding(vertical = 5.dp).height(120.dp)
                            .clip(RoundedCornerShape(22.dp)).background(Color(a.color))
                            .clickable { s.screen = Screen.Play(a) }.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(a.emoji, fontSize = 40.sp)
                        Text(s.t(a.title), fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink,
                            textAlign = TextAlign.Center)
                        Text("⭐ ${c.stars[a.key] ?: 0}", fontSize = 14.sp, color = Ink)
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

// ---------------------------------------------------------------- Parents

@Composable
fun ParentScreen(s: AppState) {
    val c = s.current ?: return
    s.tick
    var tipLang by remember { mutableStateOf(c.lang) }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize()) {
        TopBar(s, "👪 " + s.t(S.parents))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)) {
            Card {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarView(c.avatar, c.photo, c.bg, 52.dp)
                    Text("  ${c.name} · ${c.age} ${s.t(S.years)}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Text(s.t(S.totalStars) + ": ⭐ ${c.totalStars}", fontSize = 17.sp)
            }
            Spacer(Modifier.height(12.dp))
            Card {
                Text(s.t(S.last7), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                val days = (-6..0).map { dayKey(it) }
                val vals = days.map { c.daily[it] ?: 0 }
                val max = (vals.maxOrNull() ?: 0).coerceAtLeast(1)
                Row(Modifier.fillMaxWidth().height(140.dp), verticalAlignment = Alignment.Bottom) {
                    days.forEachIndexed { i, d ->
                        Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom) {
                            Text("${vals[i]}", fontSize = 12.sp)
                            Box(
                                Modifier.width(22.dp).height((100f * vals[i] / max).dp.coerceAtLeast(2.dp))
                                    .clip(RoundedCornerShape(6.dp)).background(Indigo)
                            )
                            Text(d.substring(8), fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Card(color = Color(0xFFEDE7F6)) {
                Text("📚 " + s.t(S.curriculum), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Subject.entries.forEach { sub ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                        Text(sub.emoji + " " + s.t(sub.label), Modifier.weight(1f), fontSize = 14.sp)
                        Text(LEVEL_NAMES[c.level(sub) - 1].get(s.lang) + if (sub.key in c.levels) " ✎" else "",
                            fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Indigo)
                    }
                }
                Spacer(Modifier.height(6.dp))
                BigButton("✎ " + s.t(S.changeCurriculum), modifier = Modifier.fillMaxWidth()) { s.screen = Screen.Curriculum }
            }
            Spacer(Modifier.height(12.dp))
            Card {
                Text(s.t(S.progress), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                val max = (Act.entries.maxOfOrNull { c.stars[it.key] ?: 0 } ?: 0).coerceAtLeast(1)
                Act.entries.forEach { a ->
                    val v = c.stars[a.key] ?: 0
                    Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(a.emoji + " " + s.t(a.title), Modifier.width(150.dp), fontSize = 14.sp, maxLines = 1)
                        Box(Modifier.weight(1f).height(16.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFEDEDF7))) {
                            Box(Modifier.fillMaxHeight().fillMaxWidth(v.toFloat() / max).background(Color(a.color).copy(alpha = 1f))
                                .border(1.dp, Indigo.copy(alpha = 0.4f), RoundedCornerShape(8.dp)))
                        }
                        Text(" $v", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Card {
                Text("🧠 " + s.t(S.brainGames), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                GAME_GROUPS.forEach { gr ->
                    Text(gr.emoji + " " + s.t(gr.title), fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 8.dp))
                    BrainGame.entries.filter { it.group == gr }.forEach { g ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                            Text(g.emoji + " " + s.t(g.title), Modifier.weight(1f), fontSize = 14.sp)
                            Text("⭐ ${c.stars["g_" + g.key] ?: 0}", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Card {
                var open by remember { mutableStateOf(false) }
                Row(Modifier.fillMaxWidth().clickable { open = !open }, verticalAlignment = Alignment.CenterVertically) {
                    Text("📷 " + s.t(S.photoCredits), Modifier.weight(1f), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(if (open) "▲" else "▼", fontSize = 16.sp)
                }
                Text(s.t(S.photoCreditsNote), fontSize = 13.sp, color = Color.Gray)
                if (open) {
                    Photos.credits(ctx).toSortedMap().forEach { (k, v) ->
                        Text("• ${k.replace('_', ' ')}: ${v.first} (${v.second})", fontSize = 12.sp, color = Ink,
                            modifier = Modifier.padding(top = 3.dp))
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Card(color = Color(0xFFE8F5E9)) {
                Text("💡 " + S.tips.get(tipLang), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Row { Lang.entries.forEach { l -> Chip(l.label, tipLang == l) { tipLang = l } } }
                Text("• " + S.generalTip.get(tipLang), fontSize = 15.sp, modifier = Modifier.padding(vertical = 6.dp))
                Act.entries.forEach { a ->
                    Text(a.emoji + " " + a.title.get(tipLang), fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 8.dp))
                    Text(a.tip.get(tipLang), fontSize = 15.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            UpdateBanner(s)
            Card {
                Text(s.t(S.version) + " " + Updater.currentBuild(ctx), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                BigButton("🔄 " + s.t(S.checkUpdates), modifier = Modifier.fillMaxWidth()) {
                    scope.launch {
                        val info = Updater.latest()
                        when {
                            info == null -> Toast.makeText(ctx, s.t(S.noInternet), Toast.LENGTH_LONG).show()
                            info.build > Updater.currentBuild(ctx) -> s.update = info
                            else -> Toast.makeText(ctx, s.t(S.upToDate), Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }
    }
}
