package com.deekshit.preschool

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// ---------------------------------------------------------------- Topics

enum class LearnTopic(val key: String, val emoji: String, val subject: Subject, val color: Long) {
    NUMBERS("numbers", "🔢", Subject.NUMBERS, 0xFFCDE7FF),
    ABC("abc", "🔤", Subject.LETTERS, 0xFFFFD6A5),
    MY_LETTERS("my_letters", "అ", Subject.LETTERS, 0xFFFFE0EC),
    SHAPES("shapes", "🔷", Subject.SHAPES, 0xFFE6D6FF),
    COLOURS("colours", "🎨", Subject.SHAPES, 0xFFFFF1A8),
    ANIMALS("animals", "🐾", Subject.WORLD, 0xFFD9F2C7),
    VEHICLES("vehicles", "🚗", Subject.WORLD, 0xFFC8F1EE),
    FRUITS("fruits", "🍎", Subject.WORLD, 0xFFFFC6C6),
    VEGETABLES("vegetables", "🥕", Subject.WORLD, 0xFFE8F5E9);

    fun title(lang: Lang): String = when (this) {
        NUMBERS -> S.numbersTopic.get(lang)
        ABC -> S.englishAbc.get(lang)
        MY_LETTERS -> S.myLetters.get(lang)
        SHAPES -> S.shapes.get(lang)
        COLOURS -> S.colours.get(lang)
        ANIMALS -> S.setAnimals.get(lang)
        VEHICLES -> S.setVehicles.get(lang)
        FRUITS -> S.setFruits.get(lang)
        VEGETABLES -> S.vegetables.get(lang)
    }

    fun icon(lang: Lang): String = if (this == MY_LETTERS && lang == Lang.HI) "अ" else emoji
}

fun topicsFor(lang: Lang): List<LearnTopic> = LearnTopic.entries.filter { it != LearnTopic.MY_LETTERS || lang != Lang.EN }

// ---------------------------------------------------------------- Cards

sealed class Visual {
    class Emoji(val e: String) : Visual()
    class Photo(val key: String, val e: String) : Visual()
    class Letter(val big: String, val small: String?, val pic: String?, val word: String?) : Visual()
    class Number(val n: Int, val emoji: String) : Visual()
    class Shape(val k: ShapeKind) : Visual()
    class Solid3D(val k: Solid) : Visual()
    class Colour(val c: ColourItem, val examples: String?) : Visual()
}

class LearnCard(val id: String, val visual: Visual, val title: String, val speak: String, val info: String? = null)

private val ABC_WORDS = listOf(
    "apple" to "🍎", "ball" to "⚽", "cat" to "🐱", "dog" to "🐶", "elephant" to "🐘", "fish" to "🐟",
    "grapes" to "🍇", "house" to "🏠", "ice cream" to "🍦", "jeep" to "🚙", "kite" to "🪁", "lion" to "🦁",
    "mango" to "🥭", "nose" to "👃", "orange" to "🍊", "parrot" to "🦜", "queen" to "👸", "rabbit" to "🐰",
    "sun" to "☀️", "tiger" to "🐯", "umbrella" to "☂️", "van" to "🚐", "watermelon" to "🍉",
    "xylophone" to "🎶", "yo-yo" to "🪀", "zebra" to "🦓",
)

/** Telugu primer words: letter → (word, picture). Letters without a simple picture are shown on their own. */
private val TE_WORDS = mapOf(
    "అ" to ("అమ్మ" to "👩"), "ఆ" to ("ఆవు" to "🐄"), "ఇ" to ("ఇల్లు" to "🏠"), "ఈ" to ("ఈగ" to "🪰"),
    "ఉ" to ("ఉడుత" to "🐿️"), "ఋ" to ("ఋషి" to "🧘"), "ఎ" to ("ఎలుక" to "🐭"), "ఏ" to ("ఏనుగు" to "🐘"),
    "ఐ" to ("ఐదు" to "5️⃣"), "ఒ" to ("ఒంటె" to "🐪"), "ఓ" to ("ఓడ" to "🚢"), "ఔ" to ("ఔషధం" to "💊"),
    "అం" to ("అంగడి" to "🏪"),
    "క" to ("కప్ప" to "🐸"), "గ" to ("గడియారం" to "🕐"), "చ" to ("చిలుక" to "🦜"), "ఛ" to ("ఛత్రి" to "☂️"),
    "జ" to ("జింక" to "🦌"), "ట" to ("టోపీ" to "🧢"), "డ" to ("డబ్బా" to "📦"), "త" to ("తాబేలు" to "🐢"),
    "ద" to ("దీపం" to "🪔"), "న" to ("నక్క" to "🦊"), "ప" to ("పడవ" to "⛵"), "ఫ" to ("ఫలం" to "🍎"),
    "బ" to ("బంతి" to "⚽"), "భ" to ("భవనం" to "🏢"), "మ" to ("మామిడి" to "🥭"), "య" to ("యంత్రం" to "⚙️"),
    "ర" to ("రైలు" to "🚂"), "ల" to ("లారీ" to "🚚"), "వ" to ("వంకాయ" to "🍆"), "శ" to ("శంఖం" to "🐚"),
    "స" to ("సింహం" to "🦁"), "హ" to ("హంస" to "🦢"),
)

/** Hindi primer words: letter → (word, picture). */
private val HI_WORDS = mapOf(
    "अ" to ("अखबार" to "📰"), "आ" to ("आम" to "🥭"), "इ" to ("इमारत" to "🏢"), "ई" to ("ईंट" to "🧱"),
    "उ" to ("उल्लू" to "🦉"), "ऊ" to ("ऊन" to "🧶"), "ऋ" to ("ऋषि" to "🧘"), "ए" to ("एक" to "1️⃣"),
    "ऐ" to ("ऐनक" to "👓"), "ओ" to ("ओस" to "💧"), "औ" to ("औरत" to "👩"), "अं" to ("अंगूर" to "🍇"),
    "क" to ("कबूतर" to "🕊️"), "ख" to ("खरगोश" to "🐰"), "ग" to ("गाय" to "🐄"), "घ" to ("घर" to "🏠"),
    "च" to ("चम्मच" to "🥄"), "छ" to ("छतरी" to "☂️"), "ज" to ("जहाज़" to "🚢"), "झ" to ("झंडा" to "🚩"),
    "ट" to ("टमाटर" to "🍅"), "ड" to ("डिब्बा" to "📦"), "ढ" to ("ढोल" to "🥁"), "त" to ("तरबूज़" to "🍉"),
    "थ" to ("थाली" to "🍽️"), "द" to ("दरवाज़ा" to "🚪"), "ध" to ("धागा" to "🧵"), "न" to ("नल" to "🚰"),
    "प" to ("पतंग" to "🪁"), "फ" to ("फूल" to "🌸"), "ब" to ("बत्तख" to "🦆"), "भ" to ("भालू" to "🐻"),
    "म" to ("मछली" to "🐟"), "य" to ("योगी" to "🧘"), "र" to ("रेल" to "🚂"), "ल" to ("लालटेन" to "🏮"),
    "व" to ("वायुयान" to "✈️"), "श" to ("शेर" to "🦁"), "स" to ("सेब" to "🍎"), "ह" to ("हाथी" to "🐘"),
    "त्र" to ("त्रिभुज" to "🔺"),
)

private val SHAPE_EXAMPLES = mapOf(
    ShapeKind.CIRCLE to "🕐 🍪 🪙", ShapeKind.SQUARE to "🎲 🧇 🟦", ShapeKind.TRIANGLE to "🍕 ⛺ 🔺",
    ShapeKind.RECTANGLE to "🚪 📱 📺", ShapeKind.STAR to "⭐ 🌟 ✨", ShapeKind.HEART to "❤️ 💌 💗",
)
private val SOLID_EXAMPLES = mapOf(
    Solid.SPHERE to "⚽ 🌍 🏀", Solid.CUBE to "🎲 🧊 📦", Solid.CYLINDER to "🥫 🔋 🥤",
    Solid.CONE to "🍦 🥳 🚧", Solid.PYRAMID to "🔺 🏜️ ⛰️",
)
private val COLOUR_EXAMPLES = listOf("🍎 🍓 🚒", "🐳 💧 🫐", "🌳 🥦 🐸", "🍌 🌻 ⭐", "🍊 🥕 🎃", "🍇 🍆 🔮", "🌸 🐷 🎀", "🐻 🍫 🪵", "🐜 🎱 🕶️", "🐑 ☁️ 🥛")

private val ROAD = setOf("🚗", "🚌", "🚲", "🚜", "🛵", "🚑", "🛺")

fun buildCards(topic: LearnTopic, lang: Lang, level: Int): List<LearnCard> = when (topic) {
    LearnTopic.NUMBERS -> {
        val pics = listOf("🍎", "⭐", "🐟", "🌸", "🎈", "🍌", "🚗", "🐥", "🍓", "⚽")
        (1..maxNumber(level)).map { n ->
            val info = if (level >= 3 && n >= 10) String.format(S.tensOnes.get(lang), n / 10, n % 10) else null
            LearnCard("$n", Visual.Number(n, pics[(n - 1) % pics.size]), "$n", "$n", info)
        }
    }
    LearnTopic.ABC -> EN_CAPS.mapIndexed { i, ch ->
        val (word, pic) = ABC_WORDS[i]
        val small = if (level >= 3) ch.lowercase() else null
        LearnCard(ch, Visual.Letter(ch, small, pic, word), "$ch – $word", "$ch. $ch for $word.")
    }
    LearnTopic.MY_LETTERS -> {
        val (vowels, cons, words) = when (lang) {
            Lang.HI -> Triple(HI_VOWELS, HI_CONS, HI_WORDS)
            else -> Triple(TE_VOWELS, TE_CONS, TE_WORDS)
        }
        val list = if (level >= 3) vowels + cons else vowels
        list.map { letter ->
            val w = words[letter]
            LearnCard(
                letter, Visual.Letter(letter, null, w?.second, w?.first),
                if (w != null) "$letter – ${w.first}" else letter,
                if (w != null) "$letter. ${w.first}." else letter
            )
        }
    }
    LearnTopic.SHAPES -> shapesFor(level).map { k ->
        LearnCard(k.name, Visual.Shape(k), k.label.get(lang), k.label.get(lang), SHAPE_EXAMPLES[k])
    } + (if (level >= 3) Solid.entries.map { k ->
        LearnCard("3d_" + k.name, Visual.Solid3D(k), k.label.get(lang), k.label.get(lang), SOLID_EXAMPLES[k])
    } else emptyList())
    LearnTopic.COLOURS -> coloursFor(level).mapIndexed { i, c ->
        LearnCard(c.label.en, Visual.Colour(c, COLOUR_EXAMPLES.getOrNull(i)), c.label.get(lang), c.label.get(lang))
    }
    LearnTopic.ANIMALS -> {
        val basic = listOf("🐶", "🐱", "🐄", "🐘", "🦁", "🐟", "🦆", "🦜")
        val list = when (level) {
            1 -> ANIMALS.filter { it.emoji in basic }
            2 -> ANIMALS.filter { it.habitat != Habitat.WATER || it.emoji in basic }
            else -> ANIMALS
        }
        list.map { a ->
            val info = if (level >= 3) when (a.habitat) {
                Habitat.LAND -> S.livesLand.get(lang)
                Habitat.WATER -> S.livesWater.get(lang)
                Habitat.BIRD -> S.isBird.get(lang)
                null -> null
            } else null
            LearnCard(a.emoji, Visual.Photo(Photos.key(a), a.emoji), a.name.get(lang), a.name.get(lang) + (info?.let { ". $it" } ?: ""), info)
        }
    }
    LearnTopic.VEHICLES -> {
        val basic = listOf("🚗", "🚌", "🚲", "🚂", "✈️")
        val list = if (level == 1) VEHICLES.filter { it.emoji in basic } else VEHICLES
        list.map { v ->
            val info = if (level >= 3) when (v.emoji) {
                "🚂" -> S.goesRail.get(lang)
                "✈️" -> S.goesAir.get(lang)
                "🚢" -> S.goesWater.get(lang)
                else -> if (v.emoji in ROAD) S.goesRoad.get(lang) else null
            } else null
            LearnCard(v.emoji, Visual.Photo(Photos.key(v), v.emoji), v.name.get(lang), v.name.get(lang) + (info?.let { ". $it" } ?: ""), info)
        }
    }
    LearnTopic.FRUITS -> {
        val basic = listOf("🍎", "🍌", "🥭", "🍇", "🍊")
        (if (level == 1) FRUITS.filter { it.emoji in basic } else FRUITS).map {
            LearnCard(it.emoji, Visual.Photo(Photos.key(it), it.emoji), it.name.get(lang), it.name.get(lang))
        }
    }
    LearnTopic.VEGETABLES -> {
        val basic = listOf("🥕", "🍅", "🥔", "🧅", "🍆")
        (if (level == 1) itemsOf(Cat.VEG).filter { it.emoji in basic } else itemsOf(Cat.VEG)).map {
            LearnCard(it.emoji, Visual.Photo(Photos.key(it), it.emoji), it.name.get(lang), it.name.get(lang))
        }
    }
}

fun Child.learnedIn(topic: LearnTopic): Set<String> = learned[topic.key] ?: emptySet()

fun nextToLearn(c: Child, topic: LearnTopic, lang: Lang): Int {
    val cards = buildCards(topic, lang, c.level(topic.subject))
    val done = c.learnedIn(topic)
    val i = cards.indexOfFirst { it.id !in done }
    return if (i < 0) 0 else i
}

// ---------------------------------------------------------------- Learn tab (on the home screen)

@Composable
fun LearnTab(s: AppState) {
    val c = s.current ?: return
    s.tick
    val lang = s.lang
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AvatarView(c.avatar, c.photo, c.bg, 54.dp)
            Text("  📖 " + s.t(S.learn), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
        }
        Spacer(Modifier.height(10.dp))
        TodaysLearning(s)
        Spacer(Modifier.height(12.dp))
        topicsFor(lang).chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { t ->
                    val total = buildCards(t, lang, c.level(t.subject)).size
                    val done = c.learnedIn(t).size.coerceAtMost(total)
                    Column(
                        Modifier.weight(1f).padding(vertical = 5.dp).height(140.dp)
                            .shadow(6.dp, RoundedCornerShape(24.dp))
                            .background(Brush.verticalGradient(listOf(Color(t.color).lighter(0.5f), Color(t.color))))
                            .clickable { s.screen = Screen.Learn(t) }.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(t.icon(lang), fontSize = 42.sp, fontWeight = FontWeight.Bold, color = Indigo)
                        Text(t.title(lang), fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink, textAlign = TextAlign.Center)
                        Box(Modifier.fillMaxWidth().padding(top = 6.dp).height(8.dp).clip(RoundedCornerShape(4.dp)).background(Color.White)) {
                            Box(Modifier.fillMaxHeight().fillMaxWidth(if (total == 0) 0f else done.toFloat() / total).background(Good))
                        }
                        Text("✓ $done / $total", fontSize = 13.sp, color = Ink)
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

/** "Today's learning": the next number and letter the child has not learned yet. */
@Composable
fun TodaysLearning(s: AppState) {
    val c = s.current ?: return
    val lang = s.lang
    val nIdx = nextToLearn(c, LearnTopic.NUMBERS, lang)
    val letterTopic = if (lang == Lang.EN) LearnTopic.ABC else LearnTopic.MY_LETTERS
    val lIdx = nextToLearn(c, letterTopic, lang)
    val nCard = buildCards(LearnTopic.NUMBERS, lang, c.level(Subject.NUMBERS)).getOrNull(nIdx)
    val lCard = buildCards(letterTopic, lang, c.level(Subject.LETTERS)).getOrNull(lIdx)
    Column(
        Modifier.fillMaxWidth().shadow(6.dp, RoundedCornerShape(22.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFFFFF3C4), Color(0xFFFFE0EC)))).padding(12.dp)
    ) {
        Text("🌟 " + s.t(S.learnToday), fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink)
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(Triple(LearnTopic.NUMBERS, nIdx, nCard), Triple(letterTopic, lIdx, lCard)).forEach { (t, i, card) ->
                Row(
                    Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(Color.White)
                        .clickable { s.screen = Screen.Learn(t, i) }.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(card?.let { (it.visual as? Visual.Letter)?.big ?: it.title } ?: "✓",
                        fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Indigo)
                    Text("  " + t.title(lang), fontSize = 14.sp, color = Ink, maxLines = 2)
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Learning cards screen

private val CARD_BG = listOf(0xFFFFF3C4, 0xFFE1F5FE, 0xFFFFE0EC, 0xFFE8F5E9, 0xFFF3E5F5, 0xFFFFE0B2).map { Color(it) }

@Composable
fun CardVisual(v: Visual, lang: Lang, realPhoto: Boolean = true) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val big = TextStyle(
        fontWeight = FontWeight.Bold,
        shadow = Shadow(Color.Black.copy(alpha = 0.3f), Offset(6f, 9f), 10f)
    )
    when (v) {
        is Visual.Emoji -> Text(v.e, style = big.copy(fontSize = 150.sp))
        is Visual.Photo -> {
            val bmp = if (realPhoto) remember(v.key) { Photos.load(ctx, v.key) } else null
            if (bmp != null) {
                androidx.compose.foundation.Image(
                    bmp, contentDescription = null,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().padding(14.dp).shadow(8.dp, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                )
            } else {
                Text(v.e, style = big.copy(fontSize = 150.sp))
            }
        }
        is Visual.Letter -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(v.big, style = big.copy(fontSize = 120.sp, color = Indigo))
                if (v.small != null) Text("  " + v.small, style = big.copy(fontSize = 80.sp, color = Color(0xFFFF6B3D)))
            }
            if (v.pic != null) Text(v.pic, style = big.copy(fontSize = 84.sp))
        }
        is Visual.Number -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${v.n}", style = big.copy(fontSize = if (v.n < 10) 120.sp else 96.sp, color = Indigo))
            if (v.n <= 20) {
                val sz = if (v.n <= 10) 30.sp else 22.sp
                List(v.n) { v.emoji }.chunked(5).forEach { row ->
                    Row { row.forEach { Text(it, fontSize = sz) } }
                }
            } else {
                // Tens as bars of 10 blocks, then the ones
                Canvas(Modifier.fillMaxWidth().height(((v.n / 10) * 22 + 30).dp).padding(horizontal = 20.dp)) {
                    val cell = size.width / 11f
                    val tens = v.n / 10
                    val ones = v.n % 10
                    for (t in 0 until tens) for (i in 0 until 10) {
                        drawShadedPart(
                            shapePath(ShapeKind.SQUARE, Size(cell * 1.15f, cell * 1.15f)).also { p -> p.translate(Offset(i * cell, t * cell * 1.05f)) },
                            Color(0xFF1E63E9), size.width, outline = false
                        )
                    }
                    for (i in 0 until ones) {
                        drawShadedPart(
                            shapePath(ShapeKind.CIRCLE, Size(cell, cell)).also { p -> p.translate(Offset(i * cell, tens * cell * 1.05f + 4f)) },
                            Color(0xFFFF8F00), size.width, outline = false
                        )
                    }
                }
            }
        }
        is Visual.Shape -> Canvas(Modifier.size(220.dp)) { drawShadedPart(shapePath(v.k, size), Color(0xFFFF6FB0), size.width) }
        is Visual.Solid3D -> Canvas(Modifier.size(220.dp)) { drawSolid(v.k, Color(0xFF1E63E9)) }
        is Visual.Colour -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(Modifier.size(180.dp)) {
                drawCircle(
                    Brush.radialGradient(
                        listOf(v.c.color.lighter(0.6f), v.c.color, v.c.color.darker(0.3f)),
                        center = Offset(size.width * 0.35f, size.height * 0.3f), radius = size.width * 0.8f
                    )
                )
                drawCircle(Color(0xFFBDBDBD), style = androidx.compose.ui.graphics.drawscope.Stroke(4f))
            }
            if (v.examples != null) Text(v.examples, fontSize = 46.sp)
        }
    }
}

@Composable
fun LearnScreen(s: AppState, topic: LearnTopic, start: Int) {
    val c = s.current ?: return
    val lang = s.lang
    val level = c.level(topic.subject)
    val cards = remember(topic, lang, level) { buildCards(topic, lang, level) }
    if (cards.isEmpty()) return
    var idx by remember(topic) { mutableIntStateOf(if (start in cards.indices) start else nextToLearn(c, topic, lang)) }
    var auto by remember { mutableStateOf(false) }
    var realPhoto by remember { mutableStateOf(true) }
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val card = cards[idx.coerceIn(0, cards.size - 1)]
    val pop = remember { Animatable(1f) }
    s.tick
    val learnedSet = c.learnedIn(topic)
    val voiceLang = if (topic == LearnTopic.ABC) Lang.EN else lang
    fun speak() = s.speaker.say(card.speak, voiceLang)

    LaunchedEffect(idx) {
        speak()
        pop.snapTo(0.55f)
        pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 300f))
    }
    LaunchedEffect(auto, idx) {
        if (auto) {
            delay(3800)
            if (idx < cards.size - 1) idx++ else auto = false
        }
    }

    Column(Modifier.fillMaxSize()) {
        TopBar(s, topic.icon(lang) + " " + topic.title(lang))
        Text(
            s.t(S.level) + ": " + LEVEL_NAMES[level - 1].get(lang) + "   ·   ${idx + 1} / ${cards.size}   ·   ✓ ${learnedSet.size}",
            Modifier.fillMaxWidth(), fontSize = 14.sp, color = Color.Gray, textAlign = TextAlign.Center
        )
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp)) {
            if (card.visual is Visual.Photo) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    Chip("📷 " + s.t(S.realPhoto), realPhoto) { realPhoto = true }
                    Chip("🎨 " + s.t(S.pictureMode), !realPhoto) { realPhoto = false }
                }
            }
            var dragSum by remember { mutableStateOf(0f) }
            Box(
                Modifier.fillMaxWidth().aspectRatio(0.95f)
                    .graphicsLayer { scaleX = pop.value; scaleY = pop.value }
                    .shadow(10.dp, RoundedCornerShape(30.dp))
                    .background(Brush.radialGradient(listOf(Color.White, CARD_BG[idx % CARD_BG.size], CARD_BG[idx % CARD_BG.size].darker(0.08f))))
                    .border(if (card.id in learnedSet) 5.dp else 0.dp, Good, RoundedCornerShape(30.dp))
                    .pointerInput(topic) {
                        detectHorizontalDragGestures(
                            onDragStart = { dragSum = 0f },
                            onDragEnd = {
                                if (dragSum < -80f && idx < cards.size - 1) idx++
                                else if (dragSum > 80f && idx > 0) idx--
                            },
                            onHorizontalDrag = { ch, d -> ch.consume(); dragSum += d }
                        )
                    }
                    .clickable { speak() },
                contentAlignment = Alignment.Center
            ) { CardVisual(card.visual, lang, realPhoto) }
            val v = card.visual
            if (realPhoto && v is Visual.Photo) {
                Photos.creditLine(ctx, v.key)?.let {
                    Text(it, Modifier.fillMaxWidth().padding(top = 4.dp), fontSize = 10.sp, color = Color.Gray,
                        textAlign = TextAlign.Center, maxLines = 2)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(card.title, Modifier.fillMaxWidth(), fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Ink, textAlign = TextAlign.Center)
            card.info?.let { Text(it, Modifier.fillMaxWidth(), fontSize = 18.sp, color = Ink, textAlign = TextAlign.Center) }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                RoundIcon("◀") { if (idx > 0) idx-- }
                RoundIcon("🔊") { speak() }
                RoundIcon(if (auto) "⏸" else "▶️") { auto = !auto }
                RoundIcon("▶") { if (idx < cards.size - 1) idx++ }
            }
            Spacer(Modifier.height(10.dp))
            BigButton("✓ " + s.t(S.iKnowIt), color = Good, modifier = Modifier.fillMaxWidth()) {
                val set = c.learned.getOrPut(topic.key) { mutableSetOf() }
                if (set.add(card.id)) s.save()
                Sound.happy(); s.say(S.great)
                if (idx < cards.size - 1) idx++
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.horizontalScroll(rememberScrollState())) {
                cards.forEachIndexed { i, cd ->
                    Box(
                        Modifier.padding(3.dp).size(44.dp).clip(CircleShape)
                            .background(if (cd.id in learnedSet) Color(0xFFC8E6C9) else Color.White)
                            .border(if (i == idx) 3.dp else 1.dp, if (i == idx) Indigo else Color.LightGray, CircleShape)
                            .clickable { idx = i },
                        contentAlignment = Alignment.Center
                    ) {
                        val label = when (val v = cd.visual) {
                            is Visual.Emoji -> v.e
                            is Visual.Photo -> v.e
                            is Visual.Letter -> v.big
                            is Visual.Number -> "${v.n}"
                            is Visual.Shape, is Visual.Solid3D -> "◆"
                            is Visual.Colour -> "●"
                        }
                        Text(label, fontSize = 16.sp, color = if (cd.visual is Visual.Colour) (cd.visual as Visual.Colour).c.color else Ink,
                            fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
