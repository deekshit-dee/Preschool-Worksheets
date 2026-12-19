package com.deekshit.preschool

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

// ---------------------------------------------------------------- Languages

enum class Lang(val code: String, val label: String, val locale: Locale) {
    EN("en", "English", Locale("en", "IN")),
    TE("te", "తెలుగు", Locale("te", "IN")),
    HI("hi", "हिन्दी", Locale("hi", "IN"));

    companion object {
        fun from(c: String?): Lang = entries.firstOrNull { it.code == c } ?: EN
    }
}

/** One piece of text in the three languages. */
class L(val en: String, val te: String, val hi: String) {
    fun get(l: Lang): String = when (l) {
        Lang.EN -> en
        Lang.TE -> te
        Lang.HI -> hi
    }
}

object S {
    val appName = L("Little Sparks", "లిటిల్ స్పార్క్స్", "लिटिल स्पार्क्स")
    val whoIsLearning = L("Who is learning today?", "ఈరోజు ఎవరు నేర్చుకుంటున్నారు?", "आज कौन सीख रहा है?")
    val addChild = L("Add child", "పిల్లలను జోడించు", "बच्चा जोड़ें")
    val editChild = L("Child profile", "పిల్లల ప్రొఫైల్", "बच्चे की प्रोफ़ाइल")
    val childName = L("Child's name", "పిల్లల పేరు", "बच्चे का नाम")
    val age = L("Age", "వయస్సు", "उम्र")
    val years = L("years", "సంవత్సరాలు", "साल")
    val language = L("Language", "భాష", "भाषा")
    val avatar = L("Picture", "బొమ్మ", "तस्वीर")
    val save = L("Save", "సేవ్", "सेव करें")
    val cancel = L("Cancel", "రద్దు", "रद्द करें")
    val delete = L("Delete profile", "ప్రొఫైల్ తొలగించు", "प्रोफ़ाइल हटाएँ")
    val deleteConfirm = L(
        "Delete this profile and all its stars? This cannot be undone.",
        "ఈ ప్రొఫైల్, దాని నక్షత్రాలు అన్నీ తొలగించాలా? ఇది తిరిగి రాదు.",
        "यह प्रोफ़ाइल और इसके सारे सितारे हटाएँ? यह वापस नहीं होगा।"
    )
    val choosePhoto = L("Choose photo from gallery", "గ్యాలరీ నుండి ఫోటో ఎంచుకో", "गैलरी से फ़ोटो चुनें")
    val removePhoto = L("Remove photo", "ఫోటో తీసేయి", "फ़ोटो हटाएँ")
    val bubbleColour = L("Background colour", "నేపథ్య రంగు", "पीछे का रंग")
    val pick3d = L("Or pick a 3D picture", "లేదా 3D బొమ్మ ఎంచుకో", "या 3D तस्वीर चुनें")
    val photoError = L("Could not open that photo. Try another one.", "ఆ ఫోటో తెరవలేకపోయాం. వేరొకటి ప్రయత్నించండి.", "वह फ़ोटो नहीं खुली। कोई दूसरी चुनें।")
    val switchChild = L("Change child", "పిల్లలను మార్చు", "बच्चा बदलें")
    val todayPlan = L("Today's plan", "ఈరోజు ప్రణాళిక", "आज की योजना")
    val activities = L("Activities", "కార్యకలాపాలు", "गतिविधियाँ")
    val parents = L("Parents", "తల్లిదండ్రులు", "माता-पिता")
    val printables = L("Print worksheets", "వర్క్‌షీట్లు ప్రింట్", "वर्कशीट प्रिंट करें")
    val stars = L("Stars", "నక్షత్రాలు", "सितारे")

    val traceLetters = L("Trace letters", "అక్షరాలు దిద్దు", "अक्षर लिखो")
    val traceNumbers = L("Trace numbers", "అంకెలు దిద్దు", "अंक लिखो")
    val counting = L("Counting", "లెక్కపెట్టడం", "गिनती")
    val matching = L("Matching", "జత చేయడం", "मिलान")
    val shapes = L("Shapes", "ఆకారాలు", "आकार")
    val colours = L("Colours", "రంగులు", "रंग")
    val colouring = L("Colouring", "రంగులు వేయడం", "रंग भरो")

    val traceHint = L("Trace with your finger", "వేలితో దిద్దు", "उँगली से लिखो")
    val check = L("Check", "చూడు", "जाँचो")
    val clear = L("Clear", "చెరిపేయి", "मिटाओ")
    val next = L("Next", "తర్వాత", "आगे")
    val countPrompt = L("How many are there? Tap the number.", "ఎన్ని ఉన్నాయి? సంఖ్యను నొక్కు.", "कितने हैं? संख्या दबाओ।")
    val matchPrompt = L("Find the same picture", "అదే బొమ్మను వెతుకు", "वही तस्वीर ढूँढो")
    val wherePrompt = L("Where is the %s? Tap it.", "%s ఎక్కడ ఉంది? నొక్కు.", "%s कहाँ है? दबाओ।")
    val colouringPrompt = L("Pick a colour, then tap to fill", "రంగు ఎంచుకుని, నొక్కి నింపు", "रंग चुनो, फिर दबाकर भरो")
    val done = L("Done", "పూర్తి", "हो गया")
    val great = L("Well done!", "చాలా బాగుంది!", "बहुत बढ़िया!")
    val tryAgain = L("Almost! Try again.", "దాదాపు! మళ్ళీ ప్రయత్నించు.", "लगभग! फिर से कोशिश करो।")
    val traceMore = L("Trace a little more", "ఇంకా కొంచెం దిద్దు", "थोड़ा और लिखो")
    val stayOnLine = L("Stay on the letter", "అక్షరం మీదే దిద్దు", "अक्षर के ऊपर ही लिखो")

    val progress = L("Progress", "ప్రగతి", "प्रगति")
    val last7 = L("Stars in the last 7 days", "గత 7 రోజుల నక్షత్రాలు", "पिछले 7 दिनों के सितारे")
    val tips = L("Tips for parents", "తల్లిదండ్రులకు సూచనలు", "माता-पिता के लिए सुझाव")
    val totalStars = L("Total stars", "మొత్తం నక్షత్రాలు", "कुल सितारे")
    val doneToday = L("Done today", "ఈరోజు పూర్తి", "आज पूरा हुआ")
    val planDone = L("Today's plan is complete!", "ఈరోజు ప్రణాళిక పూర్తయింది!", "आज की योजना पूरी हुई!")
    val voiceMissing = L(
        "The voice for this language is not installed on this phone. Install it from Settings › Text-to-speech › Google › Install voice data.",
        "ఈ ఫోన్‌లో తెలుగు వాయిస్ లేదు. Settings › Text-to-speech › Google › Install voice data లో ఇన్‌స్టాల్ చేయండి.",
        "इस फ़ोन में हिन्दी आवाज़ नहीं है। Settings › Text-to-speech › Google › Install voice data से इंस्टॉल करें।"
    )

    // Printables
    val sheetType = L("Choose a worksheet", "వర్క్‌షీట్ ఎంచుకోండి", "वर्कशीट चुनें")
    val letterSet = L("Letters", "అక్షరాలు", "अक्षर")
    val makePdf = L("Make worksheet", "వర్క్‌షీట్ తయారుచేయి", "वर्कशीट बनाएँ")
    val print = L("Print", "ప్రింట్", "प्रिंट")
    val share = L("Share / Save", "షేర్ / సేవ్", "शेयर / सेव")
    val ready = L("Worksheet ready", "వర్క్‌షీట్ సిద్ధం", "वर्कशीट तैयार")
    val nameLabel = L("Name", "పేరు", "नाम")
    val dateLabel = L("Date", "తేదీ", "तारीख")
    val pdfTraceInstr = L("Trace the dotted letters.", "చుక్కల అక్షరాలను దిద్దు.", "बिंदु वाले अक्षरों पर लिखो।")
    val pdfNumberInstr = L("Trace the dotted numbers.", "చుక్కల అంకెలను దిద్దు.", "बिंदु वाले अंकों पर लिखो।")
    val pdfCountInstr = L("Count and write the number in the box.", "లెక్కపెట్టి పెట్టెలో సంఖ్య రాయి.", "गिनो और डिब्बे में संख्या लिखो।")
    val pdfShapeInstr = L("Colour the shapes and say their names.", "ఆకారాలకు రంగులు వేసి, వాటి పేర్లు చెప్పు.", "आकारों में रंग भरो और उनके नाम बोलो।")
    val pdfColouringInstr = L("Colour the picture.", "బొమ్మకు రంగులు వేయి.", "चित्र में रंग भरो।")
    val numbersSheet = L("Numbers", "అంకెలు", "अंक")
    val countingSheet = L("Counting", "లెక్కపెట్టడం", "गिनती")
    val shapesSheet = L("Shapes", "ఆకారాలు", "आकार")
    val colouringSheet = L("Colouring pages", "రంగుల బొమ్మలు", "रंग भरने के चित्र")

    // Updates
    val updateAvailable = L("A new version of the app is ready", "యాప్ కొత్త వెర్షన్ సిద్ధంగా ఉంది", "ऐप का नया संस्करण तैयार है")
    val updateNow = L("Update now", "ఇప్పుడే అప్‌డేట్ చేయి", "अभी अपडेट करें")
    val installNow = L("Install update", "అప్‌డేట్ ఇన్‌స్టాల్ చేయి", "अपडेट इंस्टॉल करें")
    val downloading = L("Downloading…", "డౌన్‌లోడ్ అవుతోంది…", "डाउनलोड हो रहा है…")
    val allowInstall = L(
        "Turn on \"Allow from this source\" for Little Sparks, come back, then tap Install update.",
        "Little Sparks కు \"Allow from this source\" ఆన్ చేసి, తిరిగి వచ్చి ఇన్‌స్టాల్ నొక్కండి.",
        "Little Sparks के लिए \"Allow from this source\" चालू करें, वापस आएँ और इंस्टॉल दबाएँ।"
    )
    val checkUpdates = L("Check for updates", "అప్‌డేట్‌ల కోసం చూడు", "अपडेट देखें")
    val upToDate = L("You have the latest version", "మీ దగ్గర తాజా వెర్షన్ ఉంది", "आपके पास नया संस्करण है")
    val noInternet = L("Could not reach the internet. Try again later.", "ఇంటర్నెట్ అందలేదు. తర్వాత ప్రయత్నించండి.", "इंटरनेट नहीं मिला। बाद में कोशिश करें।")
    val version = L("Version", "వెర్షన్", "संस्करण")

    // Matching modes & sheets
    val samePicture = L("Same picture", "అదే బొమ్మ", "वही तस्वीर")
    val shadow = L("Shadows", "నీడలు", "परछाईं")
    val numberCount = L("Number & count", "సంఖ్య & లెక్క", "संख्या और गिनती")
    val bigSmall = L("A ↔ a", "A ↔ a", "A ↔ a")
    val shapeOutline = L("Shape outline", "ఆకారం గీత", "आकार की रेखा")
    val shadowPrompt = L("Whose shadow is this?", "ఈ నీడ ఎవరిది?", "यह परछाईं किसकी है?")
    val countMatchPrompt = L("Which group has %s?", "%s ఉన్న గుంపు ఏది?", "किस समूह में %s हैं?")
    val smallLetterPrompt = L("Find the small letter for %s", "%s కి చిన్న అక్షరం వెతుకు", "%s का छोटा अक्षर ढूँढो")
    val outlinePrompt = L("Which shape fits this outline?", "ఈ గీతకు ఏ ఆకారం సరిపోతుంది?", "इस रेखा में कौन सा आकार आएगा?")
    val matchingSheet = L("Matching", "జత చేయడం", "मिलान")
    val pdfMatchInstr = L("Draw a line to match.", "గీత గీసి జత చేయి.", "रेखा खींचकर मिलाओ।")
    val shapesNames = L("Shapes & names", "ఆకారాలు & పేర్లు", "आकार और नाम")
    val numbersDots = L("Numbers & dots", "సంఖ్యలు & చుక్కలు", "संख्या और बिंदु")
    val allPictures = L("All pictures", "అన్ని బొమ్మలు", "सभी चित्र")
    val puzzles = L("Brain puzzles", "మెదడు పజిల్స్", "दिमागी पहेलियाँ")
    val jigsaw = L("Jigsaw", "జిగ్సా", "जिगसॉ")
    val memory = L("Memory cards", "జ్ఞాపక కార్డులు", "याद के कार्ड")
    val oddOne = L("Odd one out", "వేరుగా ఉన్నది", "अलग कौन")
    val whatNext = L("What comes next?", "తర్వాత ఏది?", "आगे क्या?")
    val missingNum = L("Missing number", "తప్పిపోయిన సంఖ్య", "छूटी संख्या")
    val maze = L("Maze", "చిక్కుదారి", "भूलभुलैया")
    val jigsawPrompt = L("Tap two pieces to swap them and fix the picture", "రెండు ముక్కలు నొక్కి మార్చి, బొమ్మను సరిచేయి", "दो टुकड़े दबाकर बदलो और चित्र ठीक करो")
    val memoryPrompt = L("Turn the cards and find the pairs", "కార్డులు తిప్పి జతలను కనుగొను", "कार्ड पलटो और जोड़े ढूँढो")
    val oddPrompt = L("Which one is different?", "ఏది వేరుగా ఉంది?", "कौन सा अलग है?")
    val nextPrompt = L("What comes next?", "తర్వాత ఏది వస్తుంది?", "आगे क्या आएगा?")
    val missingPrompt = L("Which number is missing?", "ఏ సంఖ్య తప్పిపోయింది?", "कौन सी संख्या छूट गई?")
    val solved = L("Puzzle solved! Well done!", "పజిల్ పూర్తయింది! చాలా బాగుంది!", "पहेली हल हो गई! बहुत बढ़िया!")
    val moves = L("Moves", "కదలికలు", "चालें")
    val newPuzzle = L("New puzzle", "కొత్త పజిల్", "नई पहेली")
    val shapes3d = L("3D shapes", "3D ఆకారాలు", "3D आकार")
    val flatShapes = L("Flat shapes", "సమతల ఆకారాలు", "सपाट आकार")
    val puzzlesSheet = L("Brain puzzles", "మెదడు పజిల్స్", "दिमागी पहेलियाँ")
    val spotDiff = L("Spot the difference", "తేడాలు కనుగొను", "अंतर ढूँढो")
    val pdfSpotInstr = L("Find %d differences in picture B and circle them.", "బొమ్మ Bలో %d తేడాలు కనుగొని, వాటికి సున్నా చుట్టు.", "चित्र B में %d अंतर ढूँढो और उन पर गोला बनाओ।")
    val answerKey = L("Answer key (for parents)", "జవాబులు (తల్లిదండ్రుల కోసం)", "उत्तर कुंजी (माता-पिता के लिए)")
    val pdfMazeInstr = L("Find the way from START to the star.", "START నుండి నక్షత్రం వరకు దారి కనుగొను.", "START से तारे तक रास्ता ढूँढो।")
    val pdfOddInstr = L("Circle the one that is different.", "వేరుగా ఉన్నదానికి సున్నా చుట్టు.", "जो अलग है उस पर गोला बनाओ।")
    val pdfPatternInstr = L("Draw what comes next in the box.", "తర్వాత వచ్చేది పెట్టెలో గీయి.", "आगे आने वाला डिब्बे में बनाओ।")
    val pdfMissingInstr = L("Write the missing numbers.", "తప్పిపోయిన సంఖ్యలు రాయి.", "छूटी संख्याएँ लिखो।")
    val brainGames = L("Brain games", "మెదడు ఆటలు", "दिमागी खेल")
    val memoryGames = L("Memory games", "జ్ఞాపక ఆటలు", "याददाश्त के खेल")
    val logicGames = L("Logic & patterns", "తర్కం & నమూనాలు", "तर्क और पैटर्न")
    val spatialGames = L("Puzzles & mazes", "పజిల్స్ & చిక్కుదారులు", "पहेली और भूलभुलैया")
    val mathsGames = L("Words & numbers", "అక్షరాలు & అంకెలు", "अक्षर और अंक")
    val allGames = L("All brain games", "అన్ని మెదడు ఆటలు", "सभी दिमागी खेल")
    val playAgain = L("Play again", "మళ్ళీ ఆడు", "फिर से खेलो")
    val hearAgain = L("Hear again", "మళ్ళీ విను", "फिर से सुनो")
    val starsEarned = L("Stars earned", "గెలిచిన నక్షత్రాలు", "मिले सितारे")
    val memoryDone = L("All pairs found!", "అన్ని జతలు దొరికాయి!", "सारे जोड़े मिल गए!")
    val setAnimals = L("Animals", "జంతువులు", "जानवर")
    val setFruits = L("Fruits", "పండ్లు", "फल")
    val setVehicles = L("Vehicles", "వాహనాలు", "वाहन")
    val watchRemember = L("Look carefully and remember!", "జాగ్రత్తగా చూసి గుర్తుపెట్టుకో!", "ध्यान से देखो और याद रखो!")
    val whatWentAway = L("What went away?", "ఏది వెళ్ళిపోయింది?", "क्या गायब हो गया?")
    val copyWatch = L("Watch and listen…", "చూడు, విను…", "देखो और सुनो…")
    val copyYourTurn = L("Your turn! Tap the same colours.", "నీ వంతు! అవే రంగులు నొక్కు.", "तुम्हारी बारी! वही रंग दबाओ।")
    val copyAgain = L("Let's watch again.", "మళ్ళీ చూద్దాం.", "चलो फिर से देखें।")
    val level = L("Level", "స్థాయి", "स्तर")
    val whyNot = L("The %s is not a %s.", "%s %s కాదు.", "%s %s नहीं है।")
    val whyColour = L("That one is not %s.", "అది %s కాదు.", "वह %s नहीं है।")
    val whyShape = L("That one is not a %s.", "అది %s కాదు.", "वह %s नहीं है।")
    val sortRule = L("Drag each picture into the right basket: %s or %s.", "ప్రతి బొమ్మను సరైన బుట్టలోకి లాగు: %s లేదా %s.", "हर तस्वीर को सही टोकरी में खींचो: %s या %s।")
    val sortDone = L("All sorted!", "అన్నీ వేరు చేశావు!", "सब छँट गए!")
    val otherBasket = L("Oops! Try the other basket.", "అయ్యో! మరో బుట్ట ప్రయత్నించు.", "अरे! दूसरी टोकरी में डालो।")
    val big = L("Big", "పెద్దవి", "बड़े")
    val small = L("Small", "చిన్నవి", "छोटे")
    val vegetables = L("Vegetables", "కూరగాయలు", "सब्ज़ियाँ")
    val dayL = L("Day", "పగలు", "दिन")
    val nightL = L("Night", "రాత్రి", "रात")
    val landL = L("Land", "నేల", "ज़मीन")
    val waterL = L("Water", "నీరు", "पानी")
    val jigsawDrag = L("Drag each piece to its place in the picture", "ప్రతి ముక్కను బొమ్మలో దాని స్థానానికి లాగు", "हर टुकड़े को चित्र में सही जगह पर खींचो")
    val mazePrompt = L("Help the %s reach its food. Draw the path with your finger.", "%sని దాని ఆహారం దగ్గరకు చేర్చు. వేలితో దారి గీయి.", "%s को उसके खाने तक पहुँचाओ। उँगली से रास्ता बनाओ।")
    val stayOnPath = L("Oops! Stay on the path.", "అయ్యో! దారి మీదే ఉండు.", "अरे! रास्ते पर ही रहो।")
    val startAtDot = L("Start from the glowing spot.", "మెరిసే చోటు నుండి మొదలుపెట్టు.", "चमकती जगह से शुरू करो।")
    val spotPrompt = L("Find %d differences. Tap them!", "%d తేడాలు కనుగొను. వాటిని నొక్కు!", "%d अंतर ढूँढो। उन्हें दबाओ!")
    val firstSoundQ = L("%s. What does it start with?", "%s. ఇది ఏ అక్షరంతో మొదలవుతుంది?", "%s। यह किस अक्षर से शुरू होता है?")
    val startsWith = L("%s starts with %s.", "%s, %s తో మొదలవుతుంది.", "%s, %s से शुरू होता है।")
    val firstSoundShort = L("What does it start with?", "ఇది ఏ అక్షరంతో మొదలవుతుంది?", "यह किस अक्षर से शुरू होता है?")
    val play = L("Play", "ఆడు", "खेलो")
    val learn = L("Learn", "నేర్చుకో", "सीखो")
    val numbersTopic = L("Numbers", "సంఖ్యలు", "संख्याएँ")
    val englishAbc = L("English ABC", "ఇంగ్లీష్ ABC", "अंग्रेज़ी ABC")
    val myLetters = L("Letters", "తెలుగు అక్షరాలు", "हिन्दी वर्णमाला")
    val learnToday = L("Today's learning", "ఈరోజు నేర్చుకుందాం", "आज की सीख")
    val iKnowIt = L("I know it!", "నాకు తెలుసు!", "मुझे आता है!")
    val tensOnes = L("%d tens and %d ones", "%d పదులు, %d ఒకట్లు", "%d दहाई और %d इकाई")
    val livesLand = L("It lives on land.", "ఇది నేల మీద ఉంటుంది.", "यह ज़मीन पर रहता है।")
    val livesWater = L("It lives in water.", "ఇది నీటిలో ఉంటుంది.", "यह पानी में रहता है।")
    val isBird = L("It is a bird. It has wings.", "ఇది పక్షి. దీనికి రెక్కలు ఉంటాయి.", "यह पक्षी है। इसके पंख होते हैं।")
    val goesRoad = L("It goes on the road.", "ఇది రోడ్డు మీద వెళ్తుంది.", "यह सड़क पर चलता है।")
    val goesRail = L("It goes on rails.", "ఇది పట్టాల మీద వెళ్తుంది.", "यह पटरी पर चलती है।")
    val goesAir = L("It flies in the sky.", "ఇది ఆకాశంలో ఎగురుతుంది.", "यह आसमान में उड़ता है।")
    val goesWater = L("It sails on water.", "ఇది నీటి మీద వెళ్తుంది.", "यह पानी पर चलता है।")
    val curriculum = L("Curriculum", "పాఠ్య ప్రణాళిక", "पाठ्यक्रम")
    val changeCurriculum = L("Change curriculum", "పాఠ్య ప్రణాళిక మార్చండి", "पाठ्यक्रम बदलें")
    val curriculumNote = L(
        "Levels start from your child's age. If a subject feels too easy or too hard, move it up or down. Games, learning cards and worksheets all follow these levels.",
        "స్థాయిలు మీ పిల్లల వయస్సు నుండి మొదలవుతాయి. ఏదైనా విషయం మరీ సులభంగా లేదా కష్టంగా అనిపిస్తే, స్థాయిని పెంచండి లేదా తగ్గించండి. ఆటలు, నేర్చుకునే కార్డులు, వర్క్‌షీట్లు అన్నీ ఈ స్థాయిలనే అనుసరిస్తాయి.",
        "स्तर आपके बच्चे की उम्र से शुरू होते हैं। अगर कोई विषय बहुत आसान या कठिन लगे, तो स्तर बढ़ाएँ या घटाएँ। खेल, सीखने के कार्ड और वर्कशीट सभी इन्हीं स्तरों का पालन करते हैं।"
    )
    val autoAge = L("By age", "వయస్సు ప్రకారం", "उम्र के अनुसार")
    val recommendedFor = L("Recommended for age %d: %s", "%d ఏళ్ళ వయస్సుకు సూచించినది: %s", "%d साल की उम्र के लिए सुझाव: %s")
    val resetAll = L("Reset all to age", "అన్నీ వయస్సు ప్రకారం చేయి", "सब उम्र के अनुसार करें")
    val realPhoto = L("Real photo", "నిజమైన ఫోటో", "असली फ़ोटो")
    val pictureMode = L("Picture", "బొమ్మ", "चित्र")
    val photoCredits = L("Photo credits", "ఫోటో క్రెడిట్స్", "फ़ोटो श्रेय")
    val photoCreditsNote = L(
        "Real photos are from Wikimedia Commons, used under free licences (Creative Commons or public domain).",
        "నిజమైన ఫోటోలు Wikimedia Commons నుండి, ఉచిత లైసెన్సుల (Creative Commons లేదా పబ్లిక్ డొమైన్) కింద వాడబడ్డాయి.",
        "असली फ़ोटो Wikimedia Commons से हैं, मुफ़्त लाइसेंस (Creative Commons या पब्लिक डोमेन) के तहत।"
    )
    val zero = L("zero", "సున్నా", "शून्य")
    val smallLetter = L("small %s", "చిన్న %s", "छोटा %s")
    val showMe = L("Show me how to write", "ఎలా రాయాలో చూపించు", "लिखना दिखाओ")
    val dayPlan = L("Day-by-day plan", "రోజువారీ ప్రణాళిక", "दिन-प्रतिदिन योजना")
    val planTab = L("Plan", "ప్రణాళిక", "योजना")
    val dayN = L("Day %d", "రోజు %d", "दिन %d")
    val planIntro = L(
        "A to-do list for each day, made from your child's curriculum levels. Do the tasks in any order and tick them off. Every 7th day is a revision day.",
        "మీ పిల్లల పాఠ్య ప్రణాళిక స్థాయిల ప్రకారం ప్రతి రోజుకు పనుల జాబితా. ఏ క్రమంలోనైనా చేసి టిక్ పెట్టండి. ప్రతి 7వ రోజు పునశ్చరణ రోజు.",
        "आपके बच्चे के पाठ्यक्रम स्तरों से बनी हर दिन की कार्य-सूची। किसी भी क्रम में करें और टिक लगाएँ। हर 7वाँ दिन दोहराने का दिन है।"
    )
    val currentDay = L("Today", "ఈరోజు", "आज")
    val revisionDay = L("Revision day", "పునశ్చరణ రోజు", "दोहराने का दिन")
    val openTask = L("Open", "తెరువు", "खोलें")
    val dayComplete = L("Day complete – go to Day %d", "రోజు పూర్తి – రోజు %dకి వెళ్ళండి", "दिन पूरा – दिन %d पर जाएँ")
    val sharePlan = L("Share plan", "ప్రణాళిక షేర్", "योजना शेयर करें")
    val setAsToday = L("Make this today", "దీన్ని ఈరోజుగా చేయి", "इसे आज बनाएँ")
    val taskLearnNumber = L("Learn number %s", "సంఖ్య %s నేర్చుకోండి", "संख्या %s सीखें")
    val taskLearnLetter = L("Learn letter %s", "అక్షరం %s నేర్చుకోండి", "अक्षर %s सीखें")
    val taskTrace = L("Trace %s with a finger", "%s ని వేలితో దిద్దించండి", "%s उँगली से लिखवाएँ")
    val taskShape = L("Shape of the day: %s", "ఈరోజు ఆకారం: %s", "आज का आकार: %s")
    val taskColour = L("Colour of the day: %s", "ఈరోజు రంగు: %s", "आज का रंग: %s")
    val taskWord = L("Picture word: %s", "బొమ్మ పదం: %s", "चित्र-शब्द: %s")
    val taskGame = L("Play: %s", "ఆట: %s", "खेलें: %s")
    val taskColouring = L("Colouring: %s", "రంగులు వేయడం: %s", "रंग भरो: %s")
    val taskWorksheet = L("Print worksheet: %s", "వర్క్‌షీట్ ప్రింట్: %s", "वर्कशीट प्रिंट करें: %s")
    val taskTalk = L("Talk time: %s", "మాటల సమయం: %s", "बातचीत का समय: %s")
    val taskReviseNumbers = L("Revise numbers 1 to %d", "1 నుండి %d వరకు సంఖ్యలు మళ్ళీ చూడండి", "1 से %d तक की संख्याएँ दोहराएँ")
    val taskReviseLetters = L("Revise letters A to %s", "A నుండి %s వరకు అక్షరాలు మళ్ళీ చూడండి", "A से %s तक के अक्षर दोहराएँ")
    val taskRevisionTalk = L(
        "Talk time: ask your child to show you three things they learned this week.",
        "మాటల సమయం: ఈ వారం నేర్చుకున్న మూడు విషయాలు చూపించమని పిల్లలను అడగండి.",
        "बातचीत का समय: बच्चे से इस हफ़्ते सीखी तीन चीज़ें दिखाने को कहें।"
    )
    val countAll = L("How many in all?", "మొత్తం ఎన్ని?", "कुल कितने?")
    val flyAway = L("%d birds fly away. How many are left?", "%d పక్షులు ఎగిరిపోయాయి. ఎన్ని మిగిలాయి?", "%d चिड़ियाँ उड़ गईं। कितनी बचीं?")
    val agesFivePlus = L("For ages 5 and up", "5 ఏళ్ళు, ఆ పైబడిన వారికి", "5 साल और बड़े बच्चों के लिए")
    val listenWrong = L("Listen again and try.", "మళ్ళీ విని ప్రయత్నించు.", "फिर से सुनो और कोशिश करो।")
    val colourAgain = L("Colour again", "మళ్ళీ రంగు వేయి", "फिर से रंग भरो")
    val clearAll = L("Start again", "మళ్ళీ మొదలుపెట్టు", "फिर से शुरू")

    val generalTip = L(
        "Keep sessions short: 10–15 minutes is enough at this age. Stop while your child is still enjoying it.",
        "10–15 నిమిషాలు చాలు. పిల్లలు ఇంకా ఆనందిస్తుండగానే ఆపేయండి.",
        "10–15 मिनट काफ़ी हैं। बच्चा जब तक मज़े ले रहा हो, तभी रोक दें।"
    )
}

// ---------------------------------------------------------------- Activities

enum class Act(val key: String, val emoji: String, val color: Long) {
    TRACE_LETTERS("trace_letters", "✏️", 0xFFFFD6A5),
    TRACE_NUMBERS("trace_numbers", "🔢", 0xFFCDE7FF),
    COUNTING("counting", "🍎", 0xFFFFC6C6),
    MATCHING("matching", "🧩", 0xFFD9F2C7),
    SHAPES("shapes", "🔺", 0xFFE6D6FF),
    COLOURS("colours", "🎨", 0xFFFFF1A8),
    COLOURING("colouring", "🖍️", 0xFFC8F1EE),
    PUZZLES("puzzles", "🧠", 0xFFFFD1E8),
    MEMORY("memory", "🃏", 0xFFFFE0B2),
    LOGIC("logic", "💡", 0xFFE1F5FE),
    SPATIAL("spatial", "🗺️", 0xFFE8F5E9),
    MATHS("words_numbers", "🔤", 0xFFF3E5F5);

    /** Groups of brain games (opened from the Brain games tile). */
    val isGameGroup: Boolean get() = this == MEMORY || this == LOGIC || this == SPATIAL || this == MATHS

    val title: L
        get() = when (this) {
            TRACE_LETTERS -> S.traceLetters
            TRACE_NUMBERS -> S.traceNumbers
            COUNTING -> S.counting
            MATCHING -> S.matching
            SHAPES -> S.shapes
            COLOURS -> S.colours
            COLOURING -> S.colouring
            PUZZLES -> S.brainGames
            MEMORY -> S.memoryGames
            LOGIC -> S.logicGames
            SPATIAL -> S.spatialGames
            MATHS -> S.mathsGames
        }

    val tip: L
        get() = when (this) {
            TRACE_LETTERS -> L(
                "Sit beside your child and say the letter's sound while they trace. Start from the top, and praise effort, not perfection.",
                "పిల్లలు దిద్దుతున్నప్పుడు పక్కన కూర్చుని ఆ అక్షరాన్ని పలకండి. పై నుండి మొదలుపెట్టమనండి; సరిగ్గా రాకపోయినా ప్రయత్నాన్ని మెచ్చుకోండి.",
                "बच्चे के पास बैठें और लिखते समय अक्षर की आवाज़ बोलें। ऊपर से शुरू करवाएँ; सही न बने तब भी कोशिश की तारीफ़ करें।"
            )
            TRACE_NUMBERS -> L(
                "After tracing a number, count that many real things together: 3 spoons, 3 toys.",
                "అంకెను దిద్దిన తర్వాత అన్ని నిజమైన వస్తువులు కలిసి లెక్కపెట్టండి: 3 చెంచాలు, 3 బొమ్మలు.",
                "अंक लिखने के बाद उतनी ही असली चीज़ें साथ गिनें: 3 चम्मच, 3 खिलौने।"
            )
            COUNTING -> L(
                "Let your child touch each item while counting aloud. Count stairs, fruits and fingers every day.",
                "లెక్కపెడుతూ ప్రతి వస్తువును వేలితో తాకమనండి. మెట్లు, పండ్లు, వేళ్లు రోజూ లెక్కపెట్టించండి.",
                "ज़ोर से गिनते समय हर चीज़ को छूने दें। सीढ़ियाँ, फल और उँगलियाँ रोज़ गिनवाएँ।"
            )
            MATCHING -> L(
                "Ask \"Why are these the same?\" to build talking skills. At home, pair socks, shoes or cups.",
                "\"ఇవి ఎందుకు ఒకేలా ఉన్నాయి?\" అని అడగండి, మాటలు పెరుగుతాయి. ఇంట్లో సాక్సులు, చెప్పులు, కప్పులు జత చేయించండి.",
                "पूछें \"ये एक जैसे क्यों हैं?\" — इससे बोलना बढ़ता है। घर पर मोज़े, जूते या कप की जोड़ी बनवाएँ।"
            )
            SHAPES -> L(
                "Go on a shape hunt at home: a clock is a circle, a door is a rectangle, a roti is a circle too.",
                "ఇంట్లో ఆకారాల వేట ఆడండి: గడియారం వృత్తం, తలుపు దీర్ఘచతురస్రం, చపాతీ కూడా వృత్తమే.",
                "घर में आकार ढूँढने का खेल खेलें: घड़ी गोला है, दरवाज़ा आयत है, रोटी भी गोल है।"
            )
            COLOURS -> L(
                "Name colours during daily routines: \"Pass the red cup\", \"Wear the blue shirt\".",
                "రోజువారీ పనుల్లో రంగుల పేర్లు వాడండి: \"ఎరుపు గ్లాసు ఇవ్వు\", \"నీలం చొక్కా వేసుకో\".",
                "रोज़ के कामों में रंगों के नाम लें: \"लाल कप दो\", \"नीली कमीज़ पहनो\"।"
            )
            COLOURING -> L(
                "Colouring builds the finger grip needed for writing. Let your child choose the colours freely.",
                "రంగులు వేయడం రాయడానికి కావలసిన వేళ్ల పట్టును పెంచుతుంది. రంగులు వాళ్ళనే ఎంచుకోనివ్వండి.",
                "रंग भरने से लिखने के लिए उँगलियों की पकड़ मज़बूत होती है। रंग बच्चे को खुद चुनने दें।"
            )
            PUZZLES -> L(
                "Puzzles build memory, attention and problem-solving. Let your child try first, and give a small hint only when they get stuck.",
                "పజిల్స్ జ్ఞాపకశక్తి, శ్రద్ధ, ఆలోచనా శక్తిని పెంచుతాయి. ముందు పిల్లలనే ప్రయత్నించనివ్వండి; ఇరుక్కుపోయినప్పుడే చిన్న సూచన ఇవ్వండి.",
                "पहेलियाँ याददाश्त, ध्यान और सोचने की क्षमता बढ़ाती हैं। पहले बच्चे को खुद कोशिश करने दें; अटकने पर ही छोटा संकेत दें।"
            )
            MEMORY -> L(
                "Memory games train working memory. After a game, ask your child to name the pictures they remember.",
                "జ్ఞాపక ఆటలు జ్ఞాపకశక్తిని పెంచుతాయి. ఆట తర్వాత గుర్తున్న బొమ్మల పేర్లు చెప్పమనండి.",
                "याददाश्त के खेल याद रखने की क्षमता बढ़ाते हैं। खेल के बाद बच्चे से याद रही तस्वीरों के नाम पूछें।"
            )
            LOGIC -> L(
                "Ask \"Why?\" after each answer. Explaining their thinking helps children reason.",
                "ప్రతి జవాబు తర్వాత \"ఎందుకు?\" అని అడగండి. తమ ఆలోచనను వివరించడం తర్కాన్ని పెంచుతుంది.",
                "हर जवाब के बाद पूछें \"क्यों?\" अपनी सोच समझाने से तर्क करने की क्षमता बढ़ती है।"
            )
            SPATIAL -> L(
                "Puzzles and mazes build hand-eye coordination. Let your child try on their own before you help.",
                "పజిల్స్, చిక్కుదారులు చేతి-కంటి సమన్వయాన్ని పెంచుతాయి. మీరు సాయం చేసే ముందు పిల్లలనే ప్రయత్నించనివ్వండి.",
                "पहेली और भूलभुलैया से हाथ-आँख का तालमेल बढ़ता है। मदद करने से पहले बच्चे को खुद कोशिश करने दें।"
            )
            MATHS -> L(
                "Play sound and number games at home too: \"What starts with ma?\", \"Two apples and one more?\"",
                "ఇంట్లో కూడా ఆడండి: \"మ తో మొదలయ్యేది ఏది?\", \"రెండు ఆపిల్స్‌కు ఇంకొకటి కలిపితే ఎన్ని?\"",
                "घर पर भी खेलें: \"म से क्या शुरू होता है?\", \"दो सेब और एक और, कितने हुए?\""
            )
        }

    companion object {
        fun from(k: String) = entries.firstOrNull { it.key == k }
    }
}

// ---------------------------------------------------------------- Children & storage

class Child(
    val id: String = UUID.randomUUID().toString(),
    var name: String,
    var avatar: String,
    var age: Int,
    var lang: Lang,
    val stars: MutableMap<String, Int> = mutableMapOf(),
    val daily: MutableMap<String, Int> = mutableMapOf(),
    val doneOn: MutableMap<String, MutableSet<String>> = mutableMapOf(),
    var photo: String? = null,
    var bg: Int = 0,
    /** Parent-chosen curriculum level per subject (missing = follow age). */
    val levels: MutableMap<String, Int> = mutableMapOf(),
    /** Learn tab: card ids the child has learned, per topic. */
    val learned: MutableMap<String, MutableSet<String>> = mutableMapOf(),
    /** Day-by-day plan: the current day, and ticked tasks per day. */
    var planDay: Int = 1,
    val planDone: MutableMap<String, MutableSet<String>> = mutableMapOf(),
) {
    val totalStars: Int get() = stars.filterKeys { !it.startsWith("g_") }.values.sum()
}

fun dayKey(offsetDays: Int = 0): String {
    val c = Calendar.getInstance()
    c.add(Calendar.DAY_OF_YEAR, offsetDays)
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.time)
}

fun prettyDate(): String = SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date())

object Store {
    private const val PREFS = "preschool_store"

    fun load(ctx: Context): List<Child> {
        val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("children", null)
            ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { fromJson(arr.getJSONObject(it)) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun save(ctx: Context, list: List<Child>) {
        val arr = JSONArray()
        list.forEach { arr.put(toJson(it)) }
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("children", arr.toString()).apply()
    }

    private fun toJson(c: Child): JSONObject {
        val o = JSONObject()
        o.put("id", c.id); o.put("name", c.name); o.put("avatar", c.avatar)
        o.put("age", c.age); o.put("lang", c.lang.code)
        o.put("stars", JSONObject(c.stars as Map<*, *>))
        o.put("daily", JSONObject(c.daily as Map<*, *>))
        val d = JSONObject()
        c.doneOn.forEach { (k, v) -> d.put(k, JSONArray(v.toList())) }
        o.put("doneOn", d)
        o.put("photo", c.photo ?: "")
        o.put("bg", c.bg)
        o.put("levels", JSONObject(c.levels as Map<*, *>))
        val ln = JSONObject()
        c.learned.forEach { (k, v) -> ln.put(k, JSONArray(v.toList())) }
        o.put("learned", ln)
        o.put("planDay", c.planDay)
        val pd = JSONObject()
        c.planDone.forEach { (k, v) -> pd.put(k, JSONArray(v.toList())) }
        o.put("planDone", pd)
        return o
    }

    private fun intMap(o: JSONObject?): MutableMap<String, Int> {
        val m = mutableMapOf<String, Int>()
        o ?: return m
        o.keys().forEach { k -> m[k] = o.optInt(k) }
        return m
    }

    private fun setMap(o: JSONObject?): MutableMap<String, MutableSet<String>> {
        val m = mutableMapOf<String, MutableSet<String>>()
        o ?: return m
        o.keys().forEach { k ->
            val a = o.getJSONArray(k)
            m[k] = MutableList(a.length()) { a.getString(it) }.toMutableSet()
        }
        return m
    }

    private fun fromJson(o: JSONObject): Child {
        val done = mutableMapOf<String, MutableSet<String>>()
        o.optJSONObject("doneOn")?.let { d ->
            d.keys().forEach { k ->
                val a = d.getJSONArray(k)
                done[k] = MutableList(a.length()) { a.getString(it) }.toMutableSet()
            }
        }
        return Child(
            id = o.getString("id"),
            name = o.optString("name"),
            avatar = o.optString("avatar", "🦁"),
            age = o.optInt("age", 4),
            lang = Lang.from(o.optString("lang")),
            stars = intMap(o.optJSONObject("stars")),
            daily = intMap(o.optJSONObject("daily")),
            doneOn = done,
            photo = o.optString("photo").ifEmpty { null },
            bg = o.optInt("bg", 0),
            levels = intMap(o.optJSONObject("levels")),
            learned = setMap(o.optJSONObject("learned")),
            planDay = o.optInt("planDay", 1).coerceAtLeast(1),
            planDone = setMap(o.optJSONObject("planDone")),
        )
    }
}

// ---------------------------------------------------------------- Voice

class Speaker(ctx: Context) : TextToSpeech.OnInitListener {
    private val tts = TextToSpeech(ctx.applicationContext, this)
    private var ready = false
    var missing by mutableStateOf<Lang?>(null)

    override fun onInit(status: Int) {
        ready = status == TextToSpeech.SUCCESS
    }

    fun say(text: String, lang: Lang) {
        if (!ready) return
        val r = tts.setLanguage(lang.locale)
        if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
            if (lang != Lang.EN) missing = lang
            return
        }
        tts.setSpeechRate(0.85f)
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "pw")
    }

    fun shutdown() {
        tts.shutdown()
    }
}

// ---------------------------------------------------------------- App state & navigation

sealed class Screen {
    data object Profiles : Screen()
    data class EditChild(val child: Child?) : Screen()
    data object Home : Screen()
    data class Play(val act: Act) : Screen()
    data object Print : Screen()
    data object Parent : Screen()
    data class Game(val game: BrainGame) : Screen()
    data class Learn(val topic: LearnTopic, val start: Int = -1) : Screen()
    data object Curriculum : Screen()
}

class AppState(private val ctx: Context, val speaker: Speaker) {
    val children = mutableStateListOf<Child>().apply { addAll(Store.load(ctx)) }
    var current by mutableStateOf<Child?>(null)
    var screen by mutableStateOf<Screen>(Screen.Profiles)
    var tick by mutableIntStateOf(0)
    /** Home screen tab: 0 = Play, 1 = Learn, 2 = Day plan. */
    var homeTab by mutableIntStateOf(0)
    /** Where the day plan sends the child (picked up by the activity, then cleared). */
    var traceGlyph: String? = null
    var colourPic: Int? = null
    var printKind: SheetKind? = null

    // In-app update
    var update by mutableStateOf<Updater.Info?>(null)
    var updateFile by mutableStateOf<java.io.File?>(null)
    var downloading by mutableStateOf(false)
    var progress by mutableFloatStateOf(0f)

    val lang: Lang get() = current?.lang ?: Lang.EN
    fun t(l: L): String = l.get(lang)
    fun say(l: L) = speaker.say(l.get(lang), lang)
    fun sayText(text: String) = speaker.say(text, lang)

    fun save() {
        Store.save(ctx, children)
        tick++
    }

    fun back() {
        screen = when (screen) {
            is Screen.Game -> Screen.Play(Act.PUZZLES)
            is Screen.Learn -> { homeTab = 1; Screen.Home }
            Screen.Curriculum -> Screen.Parent
            is Screen.Play, Screen.Print, Screen.Parent -> Screen.Home
            else -> Screen.Profiles
        }
    }

    fun award(act: Act, n: Int = 1, game: String? = null) {
        val c = current ?: return
        c.stars[act.key] = (c.stars[act.key] ?: 0) + n
        if (game != null) c.stars["g_$game"] = (c.stars["g_$game"] ?: 0) + n
        val d = dayKey()
        c.daily[d] = (c.daily[d] ?: 0) + n
        c.doneOn.getOrPut(d) { mutableSetOf() }.add(act.key)
        val keep = (0 downTo -30).map { dayKey(it) }.toSet()
        c.doneOn.keys.retainAll(keep)
        save()
    }

    fun planFor(c: Child): List<Act> {
        val rnd = kotlin.random.Random((c.id + dayKey()).hashCode())
        val pool = Act.entries.filter { it != Act.PUZZLES }.shuffled(rnd)
        return pool.take(4)
    }
}
