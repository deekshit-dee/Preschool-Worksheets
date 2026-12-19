package com.deekshit.preschool

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Checks the GitHub "latest release" of this repo. Every GitHub build publishes
 * release "build-N" with versionCode N, so a bigger N means a newer app.
 */
object Updater {
    private const val REPO = "deekshit-dee/Preschool-Worksheets"

    class Info(val build: Int, val url: String)

    fun currentBuild(ctx: Context): Int = try {
        val pi = ctx.packageManager.getPackageInfo(ctx.packageName, 0)
        if (Build.VERSION.SDK_INT >= 28) pi.longVersionCode.toInt()
        else @Suppress("DEPRECATION") pi.versionCode
    } catch (e: Exception) {
        0
    }

    suspend fun latest(): Info? = withContext(Dispatchers.IO) {
        try {
            val c = URL("https://api.github.com/repos/$REPO/releases/latest").openConnection() as HttpURLConnection
            c.setRequestProperty("Accept", "application/vnd.github+json")
            c.connectTimeout = 10000
            c.readTimeout = 15000
            if (c.responseCode != 200) return@withContext null
            val o = JSONObject(c.inputStream.bufferedReader().use { it.readText() })
            val n = o.optString("tag_name").removePrefix("build-").toIntOrNull() ?: return@withContext null
            val assets = o.getJSONArray("assets")
            var url: String? = null
            for (i in 0 until assets.length()) {
                val a = assets.getJSONObject(i)
                if (a.optString("name").endsWith(".apk")) url = a.optString("browser_download_url")
            }
            url?.let { Info(n, it) }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun download(ctx: Context, url: String, onProgress: (Float) -> Unit): File = withContext(Dispatchers.IO) {
        var u = URL(url)
        var c: HttpURLConnection
        var hops = 0
        while (true) {
            c = u.openConnection() as HttpURLConnection
            c.instanceFollowRedirects = false
            c.connectTimeout = 15000
            c.readTimeout = 30000
            val code = c.responseCode
            if (code in 300..399) {
                u = URL(u, c.getHeaderField("Location"))
                c.disconnect()
                if (++hops > 6) throw Exception("Too many redirects")
                continue
            }
            if (code != 200) throw Exception("HTTP $code")
            break
        }
        val total = c.contentLength.toLong()
        val dir = File(ctx.cacheDir, "apk").apply { mkdirs() }
        val f = File(dir, "update.apk")
        c.inputStream.use { input ->
            FileOutputStream(f).use { out ->
                val buf = ByteArray(64 * 1024)
                var read = 0L
                while (true) {
                    val k = input.read(buf)
                    if (k < 0) break
                    out.write(buf, 0, k)
                    read += k
                    if (total > 0) onProgress(read.toFloat() / total)
                }
            }
        }
        f
    }

    /** Opens Android's installer. Returns false if the user must first allow installs from this app. */
    fun install(ctx: Context, f: File): Boolean {
        if (Build.VERSION.SDK_INT >= 26 && !ctx.packageManager.canRequestPackageInstalls()) {
            val i = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + ctx.packageName))
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(i)
            return false
        }
        val uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".files", f)
        val i = Intent(Intent.ACTION_VIEW)
        i.setDataAndType(uri, "application/vnd.android.package-archive")
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(i)
        return true
    }
}

/** Starts download (or install, if already downloaded) of the waiting update. */
fun startUpdate(s: AppState, ctx: Context, scope: kotlinx.coroutines.CoroutineScope) {
    val info = s.update ?: return
    val ready = s.updateFile
    if (ready != null && ready.exists()) {
        if (!Updater.install(ctx, ready)) Toast.makeText(ctx, s.t(S.allowInstall), Toast.LENGTH_LONG).show()
        return
    }
    if (s.downloading) return
    scope.launch {
        s.downloading = true
        s.progress = 0f
        try {
            val f = Updater.download(ctx, info.url) { s.progress = it }
            s.updateFile = f
            if (!Updater.install(ctx, f)) Toast.makeText(ctx, s.t(S.allowInstall), Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(ctx, s.t(S.noInternet), Toast.LENGTH_LONG).show()
        } finally {
            s.downloading = false
        }
    }
}

@Composable
fun UpdateBanner(s: AppState) {
    val info = s.update ?: return
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    Column(
        Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFDFF5E1)).padding(12.dp)
    ) {
        Text("🎉 " + s.t(S.updateAvailable) + " (${s.t(S.version)} ${info.build})", fontSize = 16.sp,
            fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(6.dp))
        if (s.downloading) {
            Text(s.t(S.downloading) + " ${(s.progress * 100).toInt()}%", fontSize = 14.sp)
            LinearProgressIndicator(progress = { s.progress }, modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
        } else {
            val label = if (s.updateFile?.exists() == true) S.installNow else S.updateNow
            BigButton("⬇️ " + s.t(label), color = Good, modifier = Modifier.fillMaxWidth()) {
                startUpdate(s, ctx, scope)
            }
        }
    }
}
