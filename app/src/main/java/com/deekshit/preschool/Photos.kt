package com.deekshit.preschool

import android.content.Context
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import org.json.JSONObject

/**
 * Real photos for the Learn tab, bundled in assets/photos (from Wikimedia Commons,
 * free licences that need a credit — see assets/photos/credits.json).
 */
object Photos {
    private val cache = LruCache<String, ImageBitmap>(12)
    private var credits: Map<String, Pair<String, String>>? = null

    fun key(item: Item): String = item.name.en.replace(" ", "_")

    fun load(ctx: Context, key: String): ImageBitmap? {
        cache.get(key)?.let { return it }
        return try {
            ctx.assets.open("photos/$key.jpg").use { BitmapFactory.decodeStream(it) }?.asImageBitmap()?.also { cache.put(key, it) }
        } catch (e: Exception) {
            null
        }
    }

    /** key → (artist, licence) */
    fun credits(ctx: Context): Map<String, Pair<String, String>> {
        credits?.let { return it }
        val m = try {
            val o = JSONObject(ctx.assets.open("photos/credits.json").bufferedReader().use { it.readText() })
            o.keys().asSequence().associateWith { k ->
                val e = o.getJSONObject(k)
                e.optString("artist") to e.optString("license")
            }
        } catch (e: Exception) {
            emptyMap()
        }
        credits = m
        return m
    }

    fun creditLine(ctx: Context, key: String): String? =
        credits(ctx)[key]?.let { (artist, lic) -> "📷 $artist · $lic · Wikimedia Commons" }
}
