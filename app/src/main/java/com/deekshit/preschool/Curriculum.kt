package com.deekshit.preschool

/**
 * The learning plan. Each subject has 4 levels that follow the usual preschool years:
 * 1 = Nursery (age 3), 2 = LKG (age 4), 3 = UKG (age 5), 4 = Class 1 ready (age 6+).
 * The level starts from the child's age; parents can raise or lower it per subject.
 */
enum class Subject(val key: String, val emoji: String, val label: L, val levels: List<L>) {
    NUMBERS(
        "numbers", "🔢", L("Numbers & counting", "సంఖ్యలు & లెక్కించడం", "संख्या और गिनती"),
        listOf(
            L("Numbers 1–10. Count up to 5 objects.", "సంఖ్యలు 1–10. 5 వరకు వస్తువులు లెక్కించడం.", "संख्या 1–10। 5 तक चीज़ें गिनना।"),
            L("Numbers 1–20. Count up to 10. Easy adding within 5.", "సంఖ్యలు 1–20. 10 వరకు లెక్కించడం. 5 లోపు సులభ కూడికలు.", "संख्या 1–20। 10 तक गिनना। 5 तक आसान जोड़।"),
            L("Numbers 1–30. Count up to 15. Adding within 10, counting in 2s.", "సంఖ్యలు 1–30. 15 వరకు లెక్కించడం. 10 లోపు కూడికలు, రెండేసి లెక్కించడం.", "संख्या 1–30। 15 तक गिनना। 10 तक जोड़, दो-दो करके गिनना।"),
            L("Numbers 1–50. Count up to 20. Adding and taking away within 10, counting backwards and in 10s.", "సంఖ్యలు 1–50. 20 వరకు లెక్కించడం. 10 లోపు కూడికలు, తీసివేతలు, వెనుకకు, పదేసి లెక్కించడం.", "संख्या 1–50। 20 तक गिनना। 10 तक जोड़-घटाव, उल्टी गिनती और दस-दस करके गिनना।"),
        )
    ),
    LETTERS(
        "letters", "🔤", L("Letters & sounds", "అక్షరాలు & శబ్దాలు", "अक्षर और ध्वनि"),
        listOf(
            L("Capital letters by sight and sound, and vowels. First sound with 2 choices.", "పెద్ద ఆంగ్ల అక్షరాలు చూసి, విని గుర్తించడం, అచ్చులు. 2 ఎంపికలతో మొదటి అక్షరం.", "बड़े अंग्रेज़ी अक्षर देखकर-सुनकर पहचानना, और स्वर। 2 विकल्पों में पहला अक्षर।"),
            L("Tracing capital letters and vowels. First sound with 2 choices.", "పెద్ద అక్షరాలు, అచ్చులు దిద్దడం. 2 ఎంపికలతో మొదటి అక్షరం.", "बड़े अक्षर और स्वर लिखना। 2 विकल्पों में पहला अक्षर।"),
            L("Small letters and consonants. First sound with 3 choices.", "చిన్న ఆంగ్ల అక్షరాలు, హల్లులు. 3 ఎంపికలతో మొదటి అక్షరం.", "छोटे अंग्रेज़ी अक्षर और व्यंजन। 3 विकल्पों में पहला अक्षर।"),
            L("All letters with picture words. First sound with 4 choices.", "అన్ని అక్షరాలు బొమ్మ పదాలతో. 4 ఎంపికలతో మొదటి అక్షరం.", "सभी अक्षर चित्र-शब्दों के साथ। 4 विकल्पों में पहला अक्षर।"),
        )
    ),
    SHAPES(
        "shapes", "🔷", L("Shapes & colours", "ఆకారాలు & రంగులు", "आकार और रंग"),
        listOf(
            L("4 shapes (circle, square, triangle, star) and 4 colours.", "4 ఆకారాలు (వృత్తం, చతురస్రం, త్రిభుజం, నక్షత్రం), 4 రంగులు.", "4 आकार (गोला, वर्ग, त्रिभुज, तारा) और 4 रंग।"),
            L("6 shapes and 8 colours.", "6 ఆకారాలు, 8 రంగులు.", "6 आकार और 8 रंग।"),
            L("All flat shapes, 10 colours and first 3D shapes.", "అన్ని సమతల ఆకారాలు, 10 రంగులు, 3D ఆకారాల పరిచయం.", "सभी सपाट आकार, 10 रंग और 3D आकारों से परिचय।"),
            L("3D shapes, and light and dark shades of colours.", "3D ఆకారాలు, రంగుల లేత, ముదురు ఛాయలు.", "3D आकार, और रंगों के हल्के और गहरे शेड।"),
        )
    ),
    THINKING(
        "thinking", "🧠", L("Thinking games", "ఆలోచనా ఆటలు", "सोचने के खेल"),
        listOf(
            L("Very easy: 4 memory cards, 3 things to remember, AB patterns, 4-piece puzzles, curvy mazes, 1-step instructions.", "చాలా సులభం: 4 జ్ఞాపక కార్డులు, 3 వస్తువులు గుర్తుంచుకోవడం, AB నమూనాలు, 4 ముక్కల పజిల్, వంకర దారులు, ఒక్క అడుగు సూచనలు.", "बहुत आसान: 4 याद-कार्ड, 3 चीज़ें याद रखना, AB पैटर्न, 4 टुकड़ों की पहेली, घुमावदार रास्ते, 1 कदम वाले निर्देश।"),
            L("Easy: 6 memory cards, longer colour sequences, AB patterns, sorting 4 pictures.", "సులభం: 6 జ్ఞాపక కార్డులు, పొడవైన రంగుల వరుసలు, AB నమూనాలు, 4 బొమ్మలు వేరు చేయడం.", "आसान: 6 याद-कार्ड, लंबे रंग-क्रम, AB पैटर्न, 4 तस्वीरें छाँटना।"),
            L("Medium: 8 memory cards, AAB and ABC patterns, 6-piece puzzles, mazes with turns, 2-step instructions.", "మధ్యస్థం: 8 జ్ఞాపక కార్డులు, AAB, ABC నమూనాలు, 6 ముక్కల పజిల్, మలుపుల దారులు, రెండు అడుగుల సూచనలు.", "मध्यम: 8 याद-कार्ड, AAB और ABC पैटर्न, 6 टुकड़ों की पहेली, मोड़ वाले रास्ते, 2 कदम वाले निर्देश।"),
            L("Harder: 12 memory cards, growing patterns, 9–12 piece puzzles, mazes with dead ends, 3-step instructions.", "కొంచెం కష్టం: 12 జ్ఞాపక కార్డులు, పెరిగే నమూనాలు, 9–12 ముక్కల పజిల్, మూసుకుపోయే దారులున్న చిక్కుదారులు, మూడు అడుగుల సూచనలు.", "थोड़ा कठिन: 12 याद-कार्ड, बढ़ते पैटर्न, 9–12 टुकड़ों की पहेली, बंद रास्तों वाली भूलभुलैया, 3 कदम वाले निर्देश।"),
        )
    ),
    WORLD(
        "world", "🌍", L("Animals & our world", "జంతువులు & మన ప్రపంచం", "जानवर और हमारी दुनिया"),
        listOf(
            L("Common animals, fruits and vehicles with their names.", "తెలిసిన జంతువులు, పండ్లు, వాహనాలు పేర్లతో.", "जाने-पहचाने जानवर, फल और वाहन, उनके नामों के साथ।"),
            L("More animals, birds, fruits, vegetables and vehicles.", "మరిన్ని జంతువులు, పక్షులు, పండ్లు, కూరగాయలు, వాహనాలు.", "और जानवर, पक्षी, फल, सब्ज़ियाँ और वाहन।"),
            L("Where animals live and how vehicles move.", "జంతువులు ఎక్కడ ఉంటాయి, వాహనాలు ఎలా వెళ్తాయి.", "जानवर कहाँ रहते हैं और वाहन कैसे चलते हैं।"),
            L("All picture words with facts, day and night, big and small.", "అన్ని బొమ్మ పదాలు విశేషాలతో, పగలు-రాత్రి, పెద్ద-చిన్న.", "सभी चित्र-शब्द जानकारी के साथ, दिन-रात, बड़ा-छोटा।"),
        )
    );
}

val LEVEL_NAMES = listOf(
    L("Nursery", "నర్సరీ", "नर्सरी"),
    L("LKG", "ఎల్‌కేజీ", "एलकेजी"),
    L("UKG", "యూకేజీ", "यूकेजी"),
    L("Class 1 ready", "1వ తరగతి సన్నద్ధత", "कक्षा 1 की तैयारी"),
)

/** Level that matches the child's age. */
fun levelForAge(age: Int): Int = when {
    age <= 3 -> 1
    age == 4 -> 2
    age == 5 -> 3
    else -> 4
}

/** Level for a subject: the parent's choice if they set one, otherwise from age. */
fun Child.level(sub: Subject): Int = (levels[sub.key] ?: levelForAge(age)).coerceIn(1, 4)

/** Difficulty band used by the games (0 easy, 1 medium, 2 harder). */
fun bandOf(level: Int): Int = when (level) {
    1, 2 -> 0
    3 -> 1
    else -> 2
}

/** Biggest number for each numbers level. */
fun maxNumber(level: Int): Int = when (level) {
    1 -> 10
    2 -> 20
    3 -> 30
    else -> 50
}

/** How many objects a child counts at each numbers level. */
fun maxCount(level: Int): Int = when (level) {
    1 -> 5
    2 -> 10
    3 -> 15
    else -> 20
}

fun AppState.lvl(sub: Subject): Int = current?.level(sub) ?: 2
fun AppState.band(sub: Subject): Int = bandOf(lvl(sub))

/** Flat shapes taught at each level. */
fun shapesFor(level: Int): List<ShapeKind> =
    if (level <= 1) listOf(ShapeKind.CIRCLE, ShapeKind.SQUARE, ShapeKind.TRIANGLE, ShapeKind.STAR) else ShapeKind.entries

/** Colours taught at each level. */
fun coloursFor(level: Int): List<ColourItem> = when (level) {
    1 -> COLOURS.take(4)
    2 -> COLOURS.take(8)
    3 -> COLOURS
    else -> PALETTE
}

/** Number tracing groups, in tens, up to the level's biggest number. */
fun numberSets(level: Int): List<GlyphSet> {
    val max = maxNumber(level)
    val out = mutableListOf(GlyphSet("0 – 10", (0..10).map { it.toString() }))
    var a = 11
    while (a <= max) {
        val b = minOf(a + 9, max)
        out.add(GlyphSet("$a – $b", (a..b).map { it.toString() }))
        a = b + 1
    }
    return out
}
