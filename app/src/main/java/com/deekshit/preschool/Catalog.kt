package com.deekshit.preschool

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

/** Age band used by every brain game: 0 = age 3–4, 1 = age 5, 2 = age 6+. */
fun ageBand(age: Int): Int = when {
    age <= 4 -> 0
    age == 5 -> 1
    else -> 2
}

// ---------------------------------------------------------------- Picture words

enum class Cat(val label: L) {
    FRUIT(L("fruit", "పండు", "फल")),
    VEG(L("vegetable", "కూరగాయ", "सब्ज़ी")),
    ANIMAL(L("animal", "జంతువు", "जानवर")),
    VEHICLE(L("vehicle", "వాహనం", "वाहन")),
    OTHER(L("thing", "వస్తువు", "चीज़")),
}

enum class Habitat(val label: L) {
    LAND(L("land animal", "నేల మీద ఉండే జంతువు", "ज़मीन का जानवर")),
    WATER(L("water animal", "నీటి జంతువు", "पानी का जानवर")),
    BIRD(L("bird", "పక్షి", "पक्षी")),
}

class Item(
    val emoji: String, val name: L, val cat: Cat,
    val habitat: Habitat? = null, val big: Boolean? = null, val day: Boolean? = null,
)

private fun mk(e: String, en: String, te: String, hi: String, cat: Cat, hab: Habitat? = null, big: Boolean? = null, day: Boolean? = null) =
    Item(e, L(en, te, hi), cat, hab, big, day)

val ITEMS = listOf(
    // Fruits
    mk("🍎", "apple", "ఆపిల్", "सेब", Cat.FRUIT),
    mk("🍌", "banana", "అరటిపండు", "केला", Cat.FRUIT),
    mk("🥭", "mango", "మామిడిపండు", "आम", Cat.FRUIT),
    mk("🍇", "grapes", "ద్రాక్ష", "अंगूर", Cat.FRUIT),
    mk("🍊", "orange", "నారింజ", "संतरा", Cat.FRUIT),
    mk("🍉", "watermelon", "పుచ్చకాయ", "तरबूज़", Cat.FRUIT),
    mk("🍍", "pineapple", "అనాస", "अनानास", Cat.FRUIT),
    mk("🍓", "strawberry", "స్ట్రాబెర్రీ", "स्ट्रॉबेरी", Cat.FRUIT),
    mk("🍒", "cherry", "చెర్రీ", "चेरी", Cat.FRUIT, big = false),
    mk("🍐", "pear", "బేరిపండు", "नाशपाती", Cat.FRUIT),
    // Vegetables
    mk("🥕", "carrot", "క్యారెట్", "गाजर", Cat.VEG),
    mk("🍅", "tomato", "టమాటా", "टमाटर", Cat.VEG),
    mk("🥔", "potato", "బంగాళదుంప", "आलू", Cat.VEG),
    mk("🧅", "onion", "ఉల్లిపాయ", "प्याज़", Cat.VEG),
    mk("🍆", "brinjal", "వంకాయ", "बैंगन", Cat.VEG),
    mk("🌽", "corn", "మొక్కజొన్న", "मक्का", Cat.VEG),
    mk("🥒", "cucumber", "దోసకాయ", "खीरा", Cat.VEG),
    mk("🌶️", "chilli", "మిరపకాయ", "मिर्च", Cat.VEG),
    // Land animals
    mk("🐶", "dog", "కుక్క", "कुत्ता", Cat.ANIMAL, Habitat.LAND),
    mk("🐱", "cat", "పిల్లి", "बिल्ली", Cat.ANIMAL, Habitat.LAND),
    mk("🐘", "elephant", "ఏనుగు", "हाथी", Cat.ANIMAL, Habitat.LAND, big = true),
    mk("🦁", "lion", "సింహం", "शेर", Cat.ANIMAL, Habitat.LAND),
    mk("🐰", "rabbit", "కుందేలు", "खरगोश", Cat.ANIMAL, Habitat.LAND),
    mk("🐄", "cow", "ఆవు", "गाय", Cat.ANIMAL, Habitat.LAND),
    mk("🐒", "monkey", "కోతి", "बंदर", Cat.ANIMAL, Habitat.LAND),
    mk("🐯", "tiger", "పులి", "बाघ", Cat.ANIMAL, Habitat.LAND),
    mk("🐴", "horse", "గుర్రం", "घोड़ा", Cat.ANIMAL, Habitat.LAND),
    mk("🐐", "goat", "మేక", "बकरी", Cat.ANIMAL, Habitat.LAND),
    mk("🐭", "mouse", "ఎలుక", "चूहा", Cat.ANIMAL, Habitat.LAND, big = false),
    mk("🐜", "ant", "చీమ", "चींटी", Cat.ANIMAL, Habitat.LAND, big = false),
    // Water animals
    mk("🐟", "fish", "చేప", "मछली", Cat.ANIMAL, Habitat.WATER),
    mk("🐬", "dolphin", "డాల్ఫిన్", "डॉल्फ़िन", Cat.ANIMAL, Habitat.WATER),
    mk("🐙", "octopus", "ఆక్టోపస్", "ऑक्टोपस", Cat.ANIMAL, Habitat.WATER),
    mk("🦀", "crab", "పీత", "केकड़ा", Cat.ANIMAL, Habitat.WATER),
    mk("🐳", "whale", "తిమింగలం", "व्हेल", Cat.ANIMAL, Habitat.WATER, big = true),
    // Birds
    mk("🦜", "parrot", "చిలుక", "तोता", Cat.ANIMAL, Habitat.BIRD),
    mk("🦆", "duck", "బాతు", "बत्तख", Cat.ANIMAL, Habitat.BIRD),
    mk("🦚", "peacock", "నెమలి", "मोर", Cat.ANIMAL, Habitat.BIRD),
    mk("🐔", "hen", "కోడి", "मुर्गी", Cat.ANIMAL, Habitat.BIRD),
    mk("🦉", "owl", "గుడ్లగూబ", "उल्लू", Cat.ANIMAL, Habitat.BIRD, day = false),
    // Vehicles
    mk("🚗", "car", "కారు", "कार", Cat.VEHICLE),
    mk("🚌", "bus", "బస్సు", "बस", Cat.VEHICLE, big = true),
    mk("🚲", "bicycle", "సైకిల్", "साइकिल", Cat.VEHICLE),
    mk("✈️", "aeroplane", "విమానం", "हवाई जहाज़", Cat.VEHICLE),
    mk("🚂", "train", "రైలు", "रेलगाड़ी", Cat.VEHICLE, big = true),
    mk("🚜", "tractor", "ట్రాక్టర్", "ट्रैक्टर", Cat.VEHICLE),
    mk("🛵", "scooter", "స్కూటర్", "स्कूटर", Cat.VEHICLE),
    mk("🚑", "ambulance", "అంబులెన్స్", "एम्बुलेंस", Cat.VEHICLE),
    mk("🚢", "ship", "ఓడ", "जहाज़", Cat.VEHICLE, big = true),
    mk("🛺", "auto rickshaw", "ఆటో", "ऑटो", Cat.VEHICLE),
    // Other things (big/small, day/night)
    mk("🌳", "tree", "చెట్టు", "पेड़", Cat.OTHER, big = true),
    mk("🏠", "house", "ఇల్లు", "घर", Cat.OTHER, big = true),
    mk("🐝", "bee", "తేనెటీగ", "मधुमक्खी", Cat.OTHER, big = false),
    mk("🔑", "key", "తాళం చెవి", "चाबी", Cat.OTHER, big = false),
    mk("🐞", "ladybug", "లేడీబగ్", "लेडीबग", Cat.OTHER, big = false),
    mk("☀️", "sun", "సూర్యుడు", "सूरज", Cat.OTHER, day = true),
    mk("🌈", "rainbow", "ఇంద్రధనుస్సు", "इंद्रधनुष", Cat.OTHER, day = true),
    mk("🌻", "sunflower", "పొద్దుతిరుగుడు పువ్వు", "सूरजमुखी", Cat.OTHER, day = true),
    mk("🏫", "school", "బడి", "स्कूल", Cat.OTHER, day = true),
    mk("🌙", "moon", "చంద్రుడు", "चाँद", Cat.OTHER, day = false),
    mk("⭐", "star", "నక్షత్రం", "तारा", Cat.OTHER, day = false),
    mk("🛏️", "bed", "మంచం", "बिस्तर", Cat.OTHER, day = false),
)

fun itemsOf(cat: Cat) = ITEMS.filter { it.cat == cat }
val ANIMALS get() = itemsOf(Cat.ANIMAL)
val FRUITS get() = itemsOf(Cat.FRUIT)
val VEHICLES get() = itemsOf(Cat.VEHICLE)

/** The letter a word starts with, using only letters from the tracing sets; null if it starts with a joined letter. */
fun firstLetter(item: Item, lang: Lang): String? {
    val w = item.name.get(lang)
    if (w.isEmpty()) return null
    return when (lang) {
        Lang.EN -> w.first().uppercaseChar().toString().takeIf { it in EN_CAPS }
        Lang.TE, Lang.HI -> {
            val first = w.substring(0, w.offsetByCodePoints(0, 1))
            val rest = w.substring(first.length)
            if (rest.startsWith("్") || rest.startsWith("्")) return null
            val set = if (lang == Lang.TE) TE_VOWELS + TE_CONS else HI_VOWELS + HI_CONS
            first.takeIf { it in set }
        }
    }
}

fun lettersFor(lang: Lang): List<String> = when (lang) {
    Lang.EN -> EN_CAPS
    Lang.TE -> TE_VOWELS.filter { it.length == 1 } + TE_CONS.filter { it.length == 1 }
    Lang.HI -> HI_VOWELS.filter { it.length == 1 } + HI_CONS.filter { it.length == 1 }
}

// ---------------------------------------------------------------- Gentle sounds

/** Soft, friendly tones made in the app (no harsh buzzers). */
object Sound {
    private val exec = Executors.newSingleThreadExecutor()
    private const val SR = 22050

    fun play(notes: List<Pair<Double, Int>>, vol: Float = 0.3f) {
        exec.execute {
            try {
                val total = notes.sumOf { it.second } * SR / 1000
                val buf = ShortArray(total + 16)
                var pos = 0
                for ((f, ms) in notes) {
                    val n = ms * SR / 1000
                    for (i in 0 until n) {
                        val t = i.toDouble() / SR
                        val env = min(1.0, i / (SR * 0.012)) * exp(-3.0 * i / n)
                        buf[pos + i] = (sin(2 * PI * f * t) * env * vol * 32767).toInt().toShort()
                    }
                    pos += n
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(SR)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()
                    )
                    .setBufferSizeInBytes(buf.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(buf, 0, buf.size)
                track.play()
                Thread.sleep(notes.sumOf { it.second }.toLong() + 80)
                track.release()
            } catch (e: Exception) {
                // sound is optional
            }
        }
    }

    fun happy() = play(listOf(523.25 to 110, 659.25 to 110, 783.99 to 240))
    fun soft() = play(listOf(440.0 to 150, 392.0 to 240), 0.16f)
    fun pop() = play(listOf(880.0 to 80), 0.2f)
    fun tone(f: Double) = play(listOf(f to 360), 0.3f)
}
