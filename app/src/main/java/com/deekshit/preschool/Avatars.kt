package com.deekshit.preschool

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min

/** Pictures a child can choose for their profile. */
val AVATARS = listOf(
    "🦁", "🐯", "🐼", "🐰", "🦊", "🐻", "🐨", "🐸", "🦄", "🐥", "🐶", "🐱",
    "🐵", "🐧", "🐮", "🐷", "🐙", "🦋", "🐢", "🐬", "🦖", "🐳", "🦉", "🐝",
    "🐞", "🦒", "🐘", "🦓", "🦜", "🦚", "🐿️", "🦔",
    "👦", "👧", "🧒", "👸", "🤴", "🦸", "🧚", "🧜", "🤖", "🧑‍🚀",
    "⭐", "🌈", "🚀", "⚽", "🎈", "🌻",
)

/** Colours for the shiny 3D bubble behind the picture. */
val BUBBLE_COLOURS = listOf(
    0xFFFFC93C, 0xFF8FD3FF, 0xFFFF9EBB, 0xFF9BE08F,
    0xFFCDB4F5, 0xFFFFB067, 0xFF7FE3D8, 0xFFFF7A7A,
).map { Color(it) }

/**
 * A child's picture as a glossy 3D bubble: their gallery photo if they chose one,
 * otherwise their emoji picture floating on a shaded ball.
 */
@Composable
fun AvatarView(emoji: String, photo: String?, bg: Int, size: Dp, modifier: Modifier = Modifier) {
    val bmp = remember(photo) {
        photo?.let { p -> try { BitmapFactory.decodeFile(p)?.asImageBitmap() } catch (e: Exception) { null } }
    }
    val c = BUBBLE_COLOURS[bg.mod(BUBBLE_COLOURS.size)]
    Box(
        modifier.size(size).shadow(size * 0.14f, CircleShape).clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                Brush.radialGradient(
                    listOf(c.lighter(0.65f), c, c.darker(0.4f)),
                    center = Offset(this.size.width * 0.35f, this.size.height * 0.3f),
                    radius = this.size.width * 0.85f
                )
            )
        }
        if (bmp != null) {
            Image(
                bmp, contentDescription = null, contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().padding(size * 0.07f).clip(CircleShape)
            )
        } else {
            Text(
                emoji,
                style = TextStyle(
                    fontSize = (size.value * 0.56f).sp,
                    shadow = Shadow(Color.Black.copy(alpha = 0.35f), Offset(size.value * 0.06f, size.value * 0.09f), size.value * 0.12f)
                )
            )
        }
        Canvas(Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            drawOval(
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = if (bmp != null) 0.35f else 0.6f), Color.Transparent),
                    startY = h * 0.04f, endY = h * 0.42f
                ),
                topLeft = Offset(w * 0.2f, h * 0.05f), size = Size(w * 0.6f, h * 0.34f)
            )
            drawCircle(c.darker(0.25f), style = Stroke(width = w * 0.04f))
        }
    }
}

/** Copies a gallery photo into the app as a small square JPEG and returns its path. */
fun importPhoto(ctx: Context, uri: Uri, childId: String): String? = try {
    val bmp: Bitmap = if (Build.VERSION.SDK_INT >= 28) {
        val src = ImageDecoder.createSource(ctx.contentResolver, uri)
        ImageDecoder.decodeBitmap(src) { dec, info, _ ->
            val s = info.size
            val k = max(1, min(s.width, s.height) / 600)
            dec.setTargetSize(s.width / k, s.height / k)
            dec.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }
    } else {
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, o) }
        var k = 1
        while (min(o.outWidth, o.outHeight) / (k * 2) >= 600) k *= 2
        val o2 = BitmapFactory.Options().apply { inSampleSize = k }
        ctx.contentResolver.openInputStream(uri)!!.use { BitmapFactory.decodeStream(it, null, o2)!! }
    }
    val side = min(bmp.width, bmp.height)
    val square = Bitmap.createBitmap(bmp, (bmp.width - side) / 2, (bmp.height - side) / 2, side, side)
    val out = Bitmap.createScaledBitmap(square, 400, 400, true)
    val dir = File(ctx.filesDir, "avatars").apply { mkdirs() }
    val f = File(dir, "${childId}_${System.currentTimeMillis()}.jpg")
    FileOutputStream(f).use { out.compress(Bitmap.CompressFormat.JPEG, 90, it) }
    f.absolutePath
} catch (e: Exception) {
    null
}

/** Deletes this child's old photo files, keeping [keep]. */
fun cleanPhotos(ctx: Context, childId: String, keep: String?) {
    File(ctx.filesDir, "avatars").listFiles()
        ?.filter { it.name.startsWith(childId + "_") && it.absolutePath != keep }
        ?.forEach { it.delete() }
}
