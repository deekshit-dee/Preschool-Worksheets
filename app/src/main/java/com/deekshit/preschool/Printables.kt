package com.deekshit.preschool

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

enum class SheetKind { LETTERS, NUMBERS, COUNTING, MATCHING, PUZZLES, SHAPES, COLOURING }

enum class PuzzleSheet(val label: L) {
    MAZE(S.maze), ODD(S.oddOne), PATTERN(S.whatNext), MISSING(S.missingNum)
}

enum class MatchSheet(val label: L) {
    SHADOWS(S.shadow), NUMBERS(S.numbersDots), LETTERS(S.bigSmall), NAMES(S.shapesNames)
}

@Composable
fun PrintScreen(s: AppState) {
    val ctx = LocalContext.current
    val c = s.current ?: return
    var kind by remember { mutableStateOf(SheetKind.LETTERS) }
    val sets = letterSets(c.lang)
    var setIdx by remember { mutableIntStateOf(0) }
    var matchType by remember { mutableStateOf(MatchSheet.SHADOWS) }
    var picIdx by remember { mutableIntStateOf(-1) }
    var puzzleType by remember { mutableStateOf(PuzzleSheet.MAZE) }
    var file by remember { mutableStateOf<File?>(null) }
    var preview by remember { mutableStateOf<ImageBitmap?>(null) }

    fun kindLabel(k: SheetKind): String = when (k) {
        SheetKind.LETTERS -> s.t(S.letterSet)
        SheetKind.NUMBERS -> s.t(S.numbersSheet)
        SheetKind.COUNTING -> s.t(S.countingSheet)
        SheetKind.MATCHING -> s.t(S.matchingSheet)
        SheetKind.PUZZLES -> s.t(S.puzzlesSheet)
        SheetKind.SHAPES -> s.t(S.shapesSheet)
        SheetKind.COLOURING -> s.t(S.colouringSheet)
    }

    Column(Modifier.fillMaxSize()) {
        TopBar(s, "🖨️ " + s.t(S.printables))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp)) {
            Text(s.t(S.sheetType), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
            Row(Modifier.horizontalScroll(rememberScrollState())) {
                SheetKind.entries.forEach { k ->
                    Chip(kindLabel(k), kind == k) { kind = k; file = null; preview = null }
                }
            }
            if (kind == SheetKind.LETTERS) {
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    sets.forEachIndexed { i, g ->
                        Chip(g.label, setIdx == i) { setIdx = i; file = null; preview = null }
                    }
                }
            }
            if (kind == SheetKind.MATCHING) {
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    MatchSheet.entries.forEach { m ->
                        Chip(s.t(m.label), matchType == m) { matchType = m; file = null; preview = null }
                    }
                }
            }
            if (kind == SheetKind.PUZZLES) {
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    PuzzleSheet.entries.forEach { m ->
                        Chip(s.t(m.label), puzzleType == m) { puzzleType = m; file = null; preview = null }
                    }
                }
            }
            if (kind == SheetKind.COLOURING) {
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    Chip(s.t(S.allPictures), picIdx == -1) { picIdx = -1; file = null; preview = null }
                    PICTURES.forEachIndexed { i, pc ->
                        Chip(pc.name.get(c.lang), picIdx == i) { picIdx = i; file = null; preview = null }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            BigButton("📄 " + s.t(S.makePdf), color = Color(0xFF00897B), modifier = Modifier.fillMaxWidth()) {
                try {
                    val glyphs = sets[setIdx.coerceIn(0, sets.size - 1)].items
                    val f = Pdf.make(ctx, kind, glyphs, c, matchType, picIdx, puzzleType)
                    file = f
                    preview = Pdf.preview(f)
                } catch (e: Exception) {
                    Toast.makeText(ctx, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
            val f = file
            if (f != null) {
                Spacer(Modifier.height(10.dp))
                Text("✅ " + s.t(S.ready), fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Good)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BigButton("🖨️ " + s.t(S.print), modifier = Modifier.weight(1f)) { Pdf.print(ctx, f) }
                    BigButton("📤 " + s.t(S.share), color = Color(0xFFFF8F00), modifier = Modifier.weight(1f)) {
                        Pdf.share(ctx, f)
                    }
                }
                preview?.let {
                    Spacer(Modifier.height(10.dp))
                    Image(
                        it, contentDescription = null,
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color.White)
                            .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

object Pdf {
    private const val W = 595
    private const val H = 842
    private const val M = 36f
    private const val TOP = 140f
    private const val BOTTOM = 806f

    private fun text(size: Float, bold: Boolean = false, color: Int = 0xFF222222.toInt()) =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size; this.color = color
            typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        }

    private fun header(cv: Canvas, title: String, instr: String, child: Child) {
        val l = child.lang
        val t = text(22f, true, 0xFF3F3FB0.toInt())
        cv.drawText(title, (W - t.measureText(title)) / 2f, 62f, t)
        val n = text(13f)
        cv.drawText(S.nameLabel.get(l) + ": " + child.name, M, 94f, n)
        val d = S.dateLabel.get(l) + ": ____________"
        cv.drawText(d, W - M - n.measureText(d), 94f, n)
        val line = Paint().apply { color = 0xFFBBBBBB.toInt(); strokeWidth = 1f }
        cv.drawLine(M, 104f, W - M, 104f, line)
        cv.drawText(instr, M, 126f, text(14f, true))
        val f = text(9f, color = 0xFF999999.toInt())
        cv.drawText("Preschool Worksheets", M, H - 18f, f)
    }

    private fun drawGlyph(cv: Canvas, g: String, x: Float, y: Float, w: Float, h: Float, dotted: Boolean) {
        val (p, gx, gy) = glyphLayout(g, w, h, 0.72f)
        if (dotted) {
            p.style = Paint.Style.STROKE
            p.strokeWidth = 1.4f
            p.pathEffect = DashPathEffect(floatArrayOf(2.5f, 2.5f), 0f)
            p.color = 0xFF808080.toInt()
        } else {
            p.color = 0xFF2B2B3C.toInt()
        }
        cv.save(); cv.translate(x, y); cv.drawText(g, gx, gy, p); cv.restore()
    }

    private fun traceRows(doc: PdfDocument, glyphs: List<String>, perPage: Int, title: String, instr: String, child: Child, startPage: Int): Int {
        var pageNo = startPage
        glyphs.chunked(perPage).take(6).forEach { chunk ->
            val page = doc.startPage(PdfDocument.PageInfo.Builder(W, H, pageNo++).create())
            val cv = page.canvas
            header(cv, title, instr, child)
            val rowH = (BOTTOM - TOP) / perPage
            val cellW = (W - 2 * M) / 6f
            val guide = Paint().apply { color = 0xFFCFD8F0.toInt(); strokeWidth = 1f }
            val mid = Paint().apply {
                color = 0xFFE6B0B0.toInt(); strokeWidth = 1f
                pathEffect = DashPathEffect(floatArrayOf(4f, 4f), 0f)
            }
            chunk.forEachIndexed { r, g ->
                val top = TOP + r * rowH
                cv.drawLine(M, top + 6f, W - M, top + 6f, guide)
                cv.drawLine(M, top + rowH / 2f, W - M, top + rowH / 2f, mid)
                cv.drawLine(M, top + rowH - 6f, W - M, top + rowH - 6f, guide)
                for (i in 0 until 6) {
                    drawGlyph(cv, g, M + i * cellW, top + 6f, cellW, rowH - 12f, dotted = i > 0)
                }
            }
            doc.finishPage(page)
        }
        return pageNo
    }

    fun make(ctx: Context, kind: SheetKind, letters: List<String>, child: Child, match: MatchSheet = MatchSheet.SHADOWS, picture: Int = -1, puzzle: PuzzleSheet = PuzzleSheet.MAZE): File {
        val l = child.lang
        val doc = PdfDocument()
        when (kind) {
            SheetKind.LETTERS -> traceRows(doc, letters, 8, S.traceLetters.get(l), S.pdfTraceInstr.get(l), child, 1)
            SheetKind.NUMBERS -> traceRows(doc, NUMBERS, 11, S.traceNumbers.get(l), S.pdfNumberInstr.get(l), child, 1)
            SheetKind.COUNTING -> countingPages(doc, child)
            SheetKind.SHAPES -> shapesPage(doc, child)
            SheetKind.COLOURING -> colouringPages(doc, child, picture)
            SheetKind.MATCHING -> matchingPages(doc, child, match)
            SheetKind.PUZZLES -> puzzlePages(doc, child, puzzle)
        }
        val dir = File(ctx.cacheDir, "pdfs").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        val f = File(dir, "Worksheet_${child.name.filter { it.isLetterOrDigit() }}_${kind.name.lowercase()}_${dayKey()}.pdf")
        FileOutputStream(f).use { doc.writeTo(it) }
        doc.close()
        return f
    }

    private fun outline(w: Float = 2.5f) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = w; color = 0xFF2B2B3C.toInt()
        strokeJoin = Paint.Join.ROUND
    }

    private fun countingPages(doc: PdfDocument, child: Child) {
        val l = child.lang
        val maxN = if (child.age <= 3) 5 else 10
        val kinds = listOf(ShapeKind.CIRCLE, ShapeKind.STAR, ShapeKind.HEART, ShapeKind.TRIANGLE, ShapeKind.SQUARE)
        for (pg in 1..2) {
            val page = doc.startPage(PdfDocument.PageInfo.Builder(W, H, pg).create())
            val cv = page.canvas
            header(cv, S.counting.get(l), S.pdfCountInstr.get(l), child)
            val rows = 6
            val rowH = (BOTTOM - TOP) / rows
            val sep = Paint().apply { color = 0xFFDDDDDD.toInt(); strokeWidth = 1f }
            val nums = (1..maxN).shuffled() + (1..maxN).shuffled()
            for (r in 0 until rows) {
                val top = TOP + r * rowH
                val n = nums[r]
                val kind = kinds[(r + pg) % kinds.size]
                val sz = 40f
                for (i in 0 until n) {
                    val col = i % 8
                    val line = i / 8
                    val x = M + 6f + col * (sz + 8f)
                    val y = top + 8f + line * (sz + 6f)
                    val p = shapePath(kind, Size(sz, sz)).asAndroidPath()
                    cv.save(); cv.translate(x, y); cv.drawPath(p, outline(2f)); cv.restore()
                }
                val box = 64f
                cv.drawRoundRect(W - M - box, top + (rowH - box) / 2f, W - M, top + (rowH + box) / 2f, 8f, 8f, outline(2f))
                if (r < rows - 1) cv.drawLine(M, top + rowH, W - M, top + rowH, sep)
            }
            doc.finishPage(page)
        }
    }

    private fun shapesPage(doc: PdfDocument, child: Child) {
        val l = child.lang
        val page = doc.startPage(PdfDocument.PageInfo.Builder(W, H, 1).create())
        val cv = page.canvas
        header(cv, S.shapes.get(l), S.pdfShapeInstr.get(l), child)
        val kinds = ShapeKind.entries
        val cellW = (W - 2 * M) / 2f
        val cellH = (BOTTOM - TOP) / 3f
        val label = text(16f, true)
        kinds.forEachIndexed { i, k ->
            val cx = M + (i % 2) * cellW
            val cy = TOP + (i / 2) * cellH
            val sz = minOf(cellW, cellH) - 50f
            val p = shapePath(k, Size(sz, sz)).asAndroidPath()
            cv.save(); cv.translate(cx + (cellW - sz) / 2f, cy + 8f); cv.drawPath(p, outline(3f)); cv.restore()
            val name = k.label.get(l) + if (l != Lang.EN) " (${k.label.en})" else ""
            cv.drawText(name, cx + (cellW - label.measureText(name)) / 2f, cy + sz + 30f, label)
        }
        doc.finishPage(page)
    }

    private fun colouringPages(doc: PdfDocument, child: Child, only: Int) {
        val l = child.lang
        val list = if (only in PICTURES.indices) listOf(PICTURES[only]) else PICTURES
        list.forEachIndexed { i, pic ->
            val page = doc.startPage(PdfDocument.PageInfo.Builder(W, H, i + 1).create())
            val cv = page.canvas
            header(cv, pic.name.get(l), S.pdfColouringInstr.get(l), child)
            val side = W - 2 * M - 20f
            cv.save(); cv.translate((W - side) / 2f, TOP + 20f)
            pic.parts.forEach { part -> cv.drawPath(partPath(part, side).asAndroidPath(), outline(3f)) }
            cv.restore()
            doc.finishPage(page)
        }
    }

    /** "Draw a line to match" sheets: left column items, right column the same items shuffled. */
    private fun matchingPages(doc: PdfDocument, child: Child, type: MatchSheet) {
        val l = child.lang
        val rows = if (type == MatchSheet.LETTERS) 6 else 5
        val maxN = if (child.age <= 3) 5 else 10
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF2B2B3C.toInt() }
        val black = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF263238.toInt() }
        val big = text(46f, true)
        val label = text(20f, true)
        for (pg in 1..2) {
            val page = doc.startPage(PdfDocument.PageInfo.Builder(W, H, pg).create())
            val cv = page.canvas
            header(cv, S.matchingSheet.get(l) + " – " + type.label.get(l), S.pdfMatchInstr.get(l), child)
            val rowH = (BOTTOM - TOP) / rows
            val cell = minOf(rowH - 16f, 110f)
            val leftX = M + 10f
            val rightX = W - M - 10f - cell
            val n = rows
            val leftItems: List<Int> = when (type) {
                MatchSheet.SHADOWS, MatchSheet.NAMES -> ShapeKind.entries.indices.shuffled().take(n)
                MatchSheet.NUMBERS -> (1..maxN).shuffled().take(n)
                MatchSheet.LETTERS -> (0 until 26).shuffled().take(n)
            }
            val rightItems = leftItems.shuffled()

            fun drawItem(v: Int, right: Boolean, x: Float, y: Float) {
                when (type) {
                    MatchSheet.SHADOWS -> {
                        val p = shapePath(ShapeKind.entries[v], Size(cell, cell)).asAndroidPath()
                        cv.save(); cv.translate(x, y); cv.drawPath(p, if (right) black else outline(3f)); cv.restore()
                    }
                    MatchSheet.NAMES -> {
                        if (!right) {
                            val p = shapePath(ShapeKind.entries[v], Size(cell, cell)).asAndroidPath()
                            cv.save(); cv.translate(x, y); cv.drawPath(p, outline(3f)); cv.restore()
                        } else {
                            val k = ShapeKind.entries[v]
                            val name = k.label.get(l)
                            cv.drawText(name, x + cell - label.measureText(name), y + cell / 2f + 7f, label)
                            if (l != Lang.EN) {
                                val sub = text(12f)
                                cv.drawText(k.label.en, x + cell - sub.measureText(k.label.en), y + cell / 2f + 26f, sub)
                            }
                        }
                    }
                    MatchSheet.NUMBERS -> {
                        if (!right) {
                            val str = "$v"
                            cv.drawText(str, x + (cell - big.measureText(str)) / 2f, y + cell / 2f + 16f, big)
                        } else {
                            val r = 7f
                            for (i in 0 until v) {
                                val cx = x + 12f + (i % 5) * (r * 2 + 6f)
                                val cy = y + cell / 2f - 10f + (i / 5) * (r * 2 + 6f)
                                cv.drawCircle(cx, cy, r, outline(2f))
                            }
                        }
                    }
                    MatchSheet.LETTERS -> {
                        val ch = if (right) EN_SMALL[v] else EN_CAPS[v]
                        cv.drawText(ch, x + (cell - big.measureText(ch)) / 2f, y + cell / 2f + 16f, big)
                    }
                }
            }

            for (i in 0 until n) {
                val top = TOP + i * rowH + (rowH - cell) / 2f
                drawItem(leftItems[i], false, leftX, top)
                drawItem(rightItems[i], true, rightX, top)
                cv.drawCircle(leftX + cell + 22f, top + cell / 2f, 6f, dotPaint)
                cv.drawCircle(rightX - 22f, top + cell / 2f, 6f, dotPaint)
            }
            doc.finishPage(page)
        }
    }

    private fun puzzlePages(doc: PdfDocument, child: Child, type: PuzzleSheet) {
        val l = child.lang
        val instr = when (type) {
            PuzzleSheet.MAZE -> S.pdfMazeInstr
            PuzzleSheet.ODD -> S.pdfOddInstr
            PuzzleSheet.PATTERN -> S.pdfPatternInstr
            PuzzleSheet.MISSING -> S.pdfMissingInstr
        }
        for (pg in 1..2) {
            val page = doc.startPage(PdfDocument.PageInfo.Builder(W, H, pg).create())
            val cv = page.canvas
            header(cv, S.puzzlesSheet.get(l) + " – " + type.label.get(l), instr.get(l), child)
            when (type) {
                PuzzleSheet.MAZE -> drawMaze(cv, child.age)
                PuzzleSheet.ODD -> drawOddOneOut(cv)
                PuzzleSheet.PATTERN -> drawPatterns(cv, child.age)
                PuzzleSheet.MISSING -> drawMissing(cv, child.age)
            }
            doc.finishPage(page)
        }
    }

    private fun drawMaze(cv: Canvas, age: Int) {
        val (cols, rows) = when {
            age <= 3 -> 5 to 6
            age == 4 -> 7 to 9
            age == 5 -> 9 to 11
            else -> 11 to 14
        }
        val areaW = W - 2 * M
        val areaH = BOTTOM - TOP - 70f
        val cell = minOf(areaW / cols, areaH / rows)
        val x0 = (W - cell * cols) / 2f
        val y0 = TOP + 40f
        val right = Array(rows) { BooleanArray(cols) { true } }
        val bottom = Array(rows) { BooleanArray(cols) { true } }
        val seen = Array(rows) { BooleanArray(cols) }
        val stack = ArrayDeque<Pair<Int, Int>>()
        stack.addLast(0 to 0); seen[0][0] = true
        while (stack.isNotEmpty()) {
            val (r, c) = stack.last()
            val next = listOf(r - 1 to c, r + 1 to c, r to c - 1, r to c + 1)
                .filter { (a, b) -> a in 0 until rows && b in 0 until cols && !seen[a][b] }
            if (next.isEmpty()) { stack.removeLast(); continue }
            val (a, b) = next.random()
            when {
                a == r + 1 -> bottom[r][c] = false
                a == r - 1 -> bottom[a][b] = false
                b == c + 1 -> right[r][c] = false
                else -> right[a][b] = false
            }
            seen[a][b] = true
            stack.addLast(a to b)
        }
        val wall = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF2B2B3C.toInt(); strokeWidth = 3f; strokeCap = Paint.Cap.ROUND
        }
        cv.drawLine(x0 + cell, y0, x0 + cols * cell, y0, wall)
        cv.drawLine(x0, y0, x0, y0 + rows * cell, wall)
        cv.drawLine(x0 + cols * cell, y0, x0 + cols * cell, y0 + rows * cell, wall)
        cv.drawLine(x0, y0 + rows * cell, x0 + (cols - 1) * cell, y0 + rows * cell, wall)
        for (r in 0 until rows) for (c in 0 until cols) {
            val x = x0 + c * cell
            val y = y0 + r * cell
            if (right[r][c] && c < cols - 1) cv.drawLine(x + cell, y, x + cell, y + cell, wall)
            if (bottom[r][c] && r < rows - 1) cv.drawLine(x, y + cell, x + cell, y + cell, wall)
        }
        val lbl = text(14f, true, 0xFF2E9E44.toInt())
        cv.drawText("START ↓", x0, y0 - 10f, lbl)
        val starSize = 34f
        val sp = shapePath(ShapeKind.STAR, Size(starSize, starSize)).asAndroidPath()
        cv.save(); cv.translate(x0 + (cols - 1) * cell + (cell - starSize) / 2f, y0 + rows * cell + 4f)
        cv.drawPath(sp, outline(2.5f)); cv.restore()
    }

    private fun drawOddOneOut(cv: Canvas) {
        val rows = 5
        val rowH = (BOTTOM - TOP) / rows
        val sz = minOf(rowH - 30f, 80f)
        val gap = (W - 2 * M - 4 * sz) / 3f
        val sep = Paint().apply { color = 0xFFDDDDDD.toInt(); strokeWidth = 1f }
        for (r in 0 until rows) {
            val kinds = ShapeKind.entries.shuffled()
            val oddAt = (0..3).random()
            val top = TOP + r * rowH + (rowH - sz) / 2f
            for (i in 0 until 4) {
                val k = if (i == oddAt) kinds[1] else kinds[0]
                val p = shapePath(k, Size(sz, sz)).asAndroidPath()
                cv.save(); cv.translate(M + i * (sz + gap), top); cv.drawPath(p, outline(2.5f)); cv.restore()
            }
            if (r < rows - 1) cv.drawLine(M, TOP + (r + 1) * rowH, W - M, TOP + (r + 1) * rowH, sep)
        }
    }

    private fun drawPatterns(cv: Canvas, age: Int) {
        val rows = 5
        val rowH = (BOTTOM - TOP) / rows
        val sz = 54f
        val dash = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 2f; color = 0xFF808080.toInt()
            pathEffect = DashPathEffect(floatArrayOf(6f, 5f), 0f)
        }
        for (r in 0 until rows) {
            val k = ShapeKind.entries.shuffled()
            val type = if (age <= 3) r % 2 else r % 4
            val unit = when (type) {
                0 -> listOf(k[0], k[1])
                1 -> listOf(k[0], k[0], k[1])
                2 -> listOf(k[0], k[1], k[1])
                else -> listOf(k[0], k[1], k[2])
            }
            val shown = 6
            val top = TOP + r * rowH + (rowH - sz) / 2f
            val step = (W - 2 * M - sz) / shown
            for (i in 0 until shown) {
                val p = shapePath(unit[i % unit.size], Size(sz, sz)).asAndroidPath()
                cv.save(); cv.translate(M + i * step, top); cv.drawPath(p, outline(2.5f)); cv.restore()
            }
            cv.drawRoundRect(M + shown * step - 4f, top - 4f, M + shown * step + sz + 4f, top + sz + 4f, 8f, 8f, dash)
        }
    }

    private fun drawMissing(cv: Canvas, age: Int) {
        val rows = 8
        val rowH = (BOTTOM - TOP) / rows
        val box = minOf(rowH - 16f, 58f)
        val count = 6
        val gap = (W - 2 * M - count * box) / (count - 1)
        val num = text(28f, true)
        for (r in 0 until rows) {
            val step = if (age >= 5 && r % 3 == 2) 2 else 1
            val maxStart = when {
                age <= 3 -> 1
                age == 4 -> 5
                else -> 14
            }
            val start = (1..maxStart).random()
            val hidden = (1 until count).shuffled().take(if (age <= 3) 1 else 2).toSet()
            val top = TOP + r * rowH + (rowH - box) / 2f
            for (i in 0 until count) {
                val x = M + i * (box + gap)
                cv.drawRoundRect(x, top, x + box, top + box, 8f, 8f, outline(2f))
                if (i !in hidden) {
                    val str = "${start + i * step}"
                    cv.drawText(str, x + (box - num.measureText(str)) / 2f, top + box / 2f + 10f, num)
                }
            }
        }
    }

    fun preview(f: File): ImageBitmap? = try {
        ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
            PdfRenderer(fd).use { r ->
                r.openPage(0).use { pg ->
                    val bmp = Bitmap.createBitmap(pg.width * 2, pg.height * 2, Bitmap.Config.ARGB_8888)
                    bmp.eraseColor(android.graphics.Color.WHITE)
                    pg.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bmp.asImageBitmap()
                }
            }
        }
    } catch (e: Exception) {
        null
    }

    fun share(ctx: Context, f: File) {
        val uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".files", f)
        val i = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        ctx.startActivity(Intent.createChooser(i, f.name))
    }

    fun print(ctx: Context, f: File) {
        val pm = ctx.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        pm.print(f.nameWithoutExtension, FilePrintAdapter(f), null)
    }
}

class FilePrintAdapter(private val file: File) : PrintDocumentAdapter() {
    override fun onLayout(
        oldAttributes: PrintAttributes?, newAttributes: PrintAttributes?,
        cancellationSignal: CancellationSignal?, callback: LayoutResultCallback?, extras: Bundle?
    ) {
        if (cancellationSignal?.isCanceled == true) {
            callback?.onLayoutCancelled(); return
        }
        val info = PrintDocumentInfo.Builder(file.name)
            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).build()
        callback?.onLayoutFinished(info, true)
    }

    override fun onWrite(
        pages: Array<out PageRange>?, destination: ParcelFileDescriptor?,
        cancellationSignal: CancellationSignal?, callback: WriteResultCallback?
    ) {
        try {
            FileInputStream(file).use { input ->
                FileOutputStream(destination!!.fileDescriptor).use { out -> input.copyTo(out) }
            }
            callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        } catch (e: Exception) {
            callback?.onWriteFailed(e.message)
        }
    }
}
