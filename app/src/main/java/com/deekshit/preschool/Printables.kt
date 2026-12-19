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
    MAZE(S.maze), SPOT(S.spotDiff), ODD(S.oddOne), PATTERN(S.whatNext), MISSING(S.missingNum)
}

enum class MatchSheet(val label: L) {
    SHADOWS(S.shadow), NUMBERS(S.numbersDots), LETTERS(S.bigSmall), NAMES(S.shapesNames)
}

@Composable
fun PrintScreen(s: AppState) {
    val ctx = LocalContext.current
    val c = s.current ?: return
    var kind by remember { mutableStateOf(s.printKind ?: SheetKind.LETTERS) }
    androidx.compose.runtime.LaunchedEffect(Unit) { s.printKind = null }
    val sets = letterSets(c.lang, c.level(Subject.LETTERS))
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
        cv.drawText("Little Sparks", M, H - 18f, f)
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
        cv.save(); cv.translate(x, y); cv.drawText(g, gx, gy, p)
        if (!dotted && hasStrokes(g)) {
            val (gp, sx, sy) = glyphLayout(g, w, h, 0.72f)
            drawWritingGuides(cv, glyphStrokes(g, gp, sx, sy), minOf(w, h) * 1.6f)
        }
        cv.restore()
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
            SheetKind.NUMBERS -> traceRows(doc, (0..maxNumber(child.level(Subject.NUMBERS))).map { it.toString() }, 11, S.traceNumbers.get(l), S.pdfNumberInstr.get(l), child, 1)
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
        val maxN = minOf(10, maxCount(child.level(Subject.NUMBERS)))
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
        val maxN = minOf(10, maxCount(child.level(Subject.NUMBERS)))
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

    // ------------------------------------------------------------ Brain puzzle sheets
    // Each type: 2 puzzle pages, then 2 answer-key pages for parents.
    // Thick black outlines and no colour fills, so they print well in black and white.

    private class MazeData(val cols: Int, val rows: Int, val right: Array<BooleanArray>, val bottom: Array<BooleanArray>)
    private class OddData(val rows: List<Pair<List<ShapeKind>, Int>>)
    private class PatternData(val rows: List<Pair<List<ShapeKind>, ShapeKind>>)
    private class MissingData(val rows: List<Pair<List<Int>, Set<Int>>>)
    private class Added(val kind: ShapeKind, val x: Float, val y: Float, val size: Float)
    private class SpotData(val pic: Picture, val removed: Set<Int>, val added: List<Added>) {
        val count: Int get() = removed.size + added.size
    }

    private const val THICK = 4.5f

    private fun puzzlePages(doc: PdfDocument, child: Child, type: PuzzleSheet) {
        val l = child.lang
        val age = child.level(Subject.THINKING) + 2
        val title = S.puzzlesSheet.get(l) + " – " + type.label.get(l)
        val data: List<Any> = List(2) {
            when (type) {
                PuzzleSheet.MAZE -> makeMaze(age)
                PuzzleSheet.SPOT -> makeSpot(age)
                PuzzleSheet.ODD -> OddData(List(5) {
                    val k = ShapeKind.entries.shuffled()
                    val odd = (0..3).random()
                    List(4) { i -> if (i == odd) k[1] else k[0] } to odd
                })
                PuzzleSheet.PATTERN -> PatternData(List(5) { r ->
                    val k = ShapeKind.entries.shuffled()
                    val unit = when (if (age <= 3) r % 2 else r % 4) {
                        0 -> listOf(k[0], k[1])
                        1 -> listOf(k[0], k[0], k[1])
                        2 -> listOf(k[0], k[1], k[1])
                        else -> listOf(k[0], k[1], k[2])
                    }
                    List(6) { unit[it % unit.size] } to unit[6 % unit.size]
                })
                PuzzleSheet.MISSING -> MissingData(List(7) { r ->
                    val step = if (age >= 5 && r % 3 == 2) 2 else 1
                    val maxStart = when {
                        age <= 3 -> 1
                        age == 4 -> 5
                        else -> 14
                    }
                    val start = (1..maxStart).random()
                    List(6) { start + it * step } to (1 until 6).shuffled().take(if (age <= 3) 1 else 2).toSet()
                })
            }
        }
        var pageNo = 1
        data.forEach { d ->
            val page = doc.startPage(PdfDocument.PageInfo.Builder(W, H, pageNo++).create())
            val instr = when (type) {
                PuzzleSheet.MAZE -> S.pdfMazeInstr.get(l)
                PuzzleSheet.SPOT -> String.format(S.pdfSpotInstr.get(l), (d as SpotData).count)
                PuzzleSheet.ODD -> S.pdfOddInstr.get(l)
                PuzzleSheet.PATTERN -> S.pdfPatternInstr.get(l)
                PuzzleSheet.MISSING -> S.pdfMissingInstr.get(l)
            }
            header(page.canvas, title, instr, child)
            drawPuzzle(page.canvas, d, answers = false)
            doc.finishPage(page)
        }
        data.forEachIndexed { i, d ->
            val page = doc.startPage(PdfDocument.PageInfo.Builder(W, H, pageNo++).create())
            header(page.canvas, S.answerKey.get(l) + " – ${i + 1}", title, child)
            drawPuzzle(page.canvas, d, answers = true)
            doc.finishPage(page)
        }
    }

    private fun drawPuzzle(cv: Canvas, d: Any, answers: Boolean) {
        when (d) {
            is MazeData -> drawMaze(cv, d, answers)
            is SpotData -> drawSpot(cv, d, answers)
            is OddData -> drawOdd(cv, d, answers)
            is PatternData -> drawPattern(cv, d, answers)
            is MissingData -> drawMissing(cv, d, answers)
        }
    }

    /** Thick dashed ring used to mark answers (prints fine in black and white). */
    private fun answerRing() = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = 3.5f; color = 0xFF111111.toInt()
        pathEffect = DashPathEffect(floatArrayOf(9f, 6f), 0f)
    }

    private fun drawShapeAt(cv: Canvas, k: ShapeKind, x: Float, y: Float, sz: Float, paint: Paint = outline(THICK)) {
        val p = shapePath(k, Size(sz, sz)).asAndroidPath()
        cv.save(); cv.translate(x, y); cv.drawPath(p, paint); cv.restore()
    }

    // ---- Maze

    private fun makeMaze(age: Int): MazeData {
        val (cols, rows) = when {
            age <= 3 -> 5 to 6
            age == 4 -> 7 to 9
            age == 5 -> 9 to 11
            else -> 11 to 14
        }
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
        return MazeData(cols, rows, right, bottom)
    }

    private fun mazeSolution(m: MazeData): List<Pair<Int, Int>> {
        val prev = HashMap<Pair<Int, Int>, Pair<Int, Int>>()
        val q = ArrayDeque<Pair<Int, Int>>()
        val start = 0 to 0
        val goal = (m.rows - 1) to (m.cols - 1)
        q.addLast(start); prev[start] = start
        while (q.isNotEmpty()) {
            val cur = q.removeFirst()
            if (cur == goal) break
            val (r, c) = cur
            val nb = mutableListOf<Pair<Int, Int>>()
            if (c < m.cols - 1 && !m.right[r][c]) nb.add(r to c + 1)
            if (c > 0 && !m.right[r][c - 1]) nb.add(r to c - 1)
            if (r < m.rows - 1 && !m.bottom[r][c]) nb.add(r + 1 to c)
            if (r > 0 && !m.bottom[r - 1][c]) nb.add(r - 1 to c)
            nb.forEach { if (it !in prev) { prev[it] = cur; q.addLast(it) } }
        }
        val path = mutableListOf(goal)
        var cur = goal
        while (cur != start) { cur = prev[cur] ?: break; path.add(cur) }
        return path.reversed()
    }

    private fun drawMaze(cv: Canvas, m: MazeData, answers: Boolean) {
        val areaW = W - 2 * M
        val areaH = BOTTOM - TOP - 80f
        val cell = minOf(areaW / m.cols, areaH / m.rows)
        val x0 = (W - cell * m.cols) / 2f
        val y0 = TOP + 42f
        if (answers) {
            val sol = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = cell * 0.28f; color = 0xFF9E9E9E.toInt()
                strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
            }
            val path = android.graphics.Path()
            path.moveTo(x0 + cell / 2f, y0 - cell * 0.3f)
            mazeSolution(m).forEach { (r, c) -> path.lineTo(x0 + c * cell + cell / 2f, y0 + r * cell + cell / 2f) }
            path.lineTo(x0 + (m.cols - 0.5f) * cell, y0 + m.rows * cell + cell * 0.3f)
            cv.drawPath(path, sol)
        }
        val wall = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF111111.toInt(); strokeWidth = 5f; strokeCap = Paint.Cap.ROUND
        }
        cv.drawLine(x0 + cell, y0, x0 + m.cols * cell, y0, wall)
        cv.drawLine(x0, y0, x0, y0 + m.rows * cell, wall)
        cv.drawLine(x0 + m.cols * cell, y0, x0 + m.cols * cell, y0 + m.rows * cell, wall)
        cv.drawLine(x0, y0 + m.rows * cell, x0 + (m.cols - 1) * cell, y0 + m.rows * cell, wall)
        for (r in 0 until m.rows) for (c in 0 until m.cols) {
            val x = x0 + c * cell
            val y = y0 + r * cell
            if (m.right[r][c] && c < m.cols - 1) cv.drawLine(x + cell, y, x + cell, y + cell, wall)
            if (m.bottom[r][c] && r < m.rows - 1) cv.drawLine(x, y + cell, x + cell, y + cell, wall)
        }
        cv.drawText("START ↓", x0, y0 - 12f, text(16f, true))
        val star = 36f
        drawShapeAt(cv, ShapeKind.STAR, x0 + (m.cols - 1) * cell + (cell - star) / 2f, y0 + m.rows * cell + 4f, star)
    }

    // ---- Spot the difference

    private fun makeSpot(age: Int): SpotData {
        val n = when {
            age <= 3 -> 3
            age == 4 -> 4
            age == 5 -> 5
            else -> 6
        }
        val unit = 1000f
        var best: SpotData? = null
        for (attempt in 0 until 12) {
            val pic = PICTURES.random()
            val paths = pic.parts.map { partPath(it, unit) }
            val cands = pic.parts.indices.filter { i ->
                val b = paths[i].getBounds()
                i > 0 && b.width < unit * 0.6f && b.height < unit * 0.6f && b.width > unit * 0.04f && b.height > unit * 0.03f
            }.shuffled()
            val removeCount = minOf(cands.size, n - n / 2)
            val removed = cands.take(removeCount).toSet()
            val taken = removed.map { paths[it].getBounds().center }.toMutableList()
            val added = mutableListOf<Added>()
            var tries = 0
            while (added.size < n - removeCount && tries < 200) {
                tries++
                val x = 0.08f + Math.random().toFloat() * 0.76f
                val y = 0.08f + Math.random().toFloat() * 0.76f
                val ctr = androidx.compose.ui.geometry.Offset((x + 0.04f) * unit, (y + 0.04f) * unit)
                if (taken.any { (it - ctr).getDistance() < unit * 0.16f }) continue
                val inPart = (1 until pic.parts.size).any { i -> paths[i].getBounds().contains(ctr) }
                if (inPart && tries < 150) continue
                added.add(Added(listOf(ShapeKind.STAR, ShapeKind.HEART, ShapeKind.CIRCLE, ShapeKind.TRIANGLE).random(), x, y, 0.08f))
                taken.add(ctr)
            }
            val d = SpotData(pic, removed, added)
            if (best == null || d.count > best.count) best = d
            if (d.count >= n) break
        }
        return best!!
    }

    private fun drawSpotPicture(cv: Canvas, d: SpotData, x: Float, y: Float, side: Float, isB: Boolean) {
        cv.save(); cv.translate(x, y)
        val line = outline(3.5f)
        d.pic.parts.forEachIndexed { i, part ->
            if (isB && i in d.removed) return@forEachIndexed
            cv.drawPath(partPath(part, side).asAndroidPath(), line)
        }
        if (isB) d.added.forEach { a ->
            val p = shapePath(a.kind, Size(a.size * side, a.size * side)).asAndroidPath()
            cv.save(); cv.translate(a.x * side, a.y * side); cv.drawPath(p, line); cv.restore()
        }
        cv.restore()
    }

    private fun drawSpot(cv: Canvas, d: SpotData, answers: Boolean) {
        val side = 300f
        val x = (W - side) / 2f
        val yA = TOP + 4f
        val yB = TOP + side + 30f
        val big = text(30f, true)
        cv.drawText("A", x - 40f, yA + 34f, big)
        cv.drawText("B", x - 40f, yB + 34f, big)
        drawSpotPicture(cv, d, x, yA, side, false)
        drawSpotPicture(cv, d, x, yB, side, true)
        if (answers) {
            val ring = answerRing()
            val num = text(16f, true)
            var k = 1
            d.removed.forEach { i ->
                val b = partPath(d.pic.parts[i], side).getBounds()
                val r = maxOf(b.width, b.height) / 2f + 10f
                cv.drawCircle(x + b.center.x, yB + b.center.y, r, ring)
                cv.drawText("${k++}", x + b.center.x + r, yB + b.center.y - r, num)
            }
            d.added.forEach { a ->
                val cx = x + (a.x + a.size / 2f) * side
                val cy = yB + (a.y + a.size / 2f) * side
                val r = a.size * side / 2f + 12f
                cv.drawCircle(cx, cy, r, ring)
                cv.drawText("${k++}", cx + r, cy - r, num)
            }
        }
    }

    // ---- Odd one out

    private fun drawOdd(cv: Canvas, d: OddData, answers: Boolean) {
        val rows = d.rows.size
        val rowH = (BOTTOM - TOP) / rows
        val sz = minOf(rowH - 34f, 92f)
        val gap = (W - 2 * M - 4 * sz) / 3f
        val sep = Paint().apply { color = 0xFFBBBBBB.toInt(); strokeWidth = 1f }
        d.rows.forEachIndexed { r, (kinds, odd) ->
            val top = TOP + r * rowH + (rowH - sz) / 2f
            kinds.forEachIndexed { i, k -> drawShapeAt(cv, k, M + i * (sz + gap), top, sz) }
            if (answers) cv.drawCircle(M + odd * (sz + gap) + sz / 2f, top + sz / 2f, sz * 0.62f, answerRing())
            if (r < rows - 1) cv.drawLine(M, TOP + (r + 1) * rowH, W - M, TOP + (r + 1) * rowH, sep)
        }
    }

    // ---- What comes next

    private fun drawPattern(cv: Canvas, d: PatternData, answers: Boolean) {
        val rows = d.rows.size
        val rowH = (BOTTOM - TOP) / rows
        val sz = 62f
        val box = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 3f; color = 0xFF111111.toInt()
            pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)
        }
        d.rows.forEachIndexed { r, (shown, ans) ->
            val top = TOP + r * rowH + (rowH - sz) / 2f
            val step = (W - 2 * M - sz) / shown.size
            shown.forEachIndexed { i, k -> drawShapeAt(cv, k, M + i * step, top, sz) }
            val bx = M + shown.size * step
            cv.drawRoundRect(bx - 6f, top - 6f, bx + sz + 6f, top + sz + 6f, 10f, 10f, box)
            if (answers) drawShapeAt(cv, ans, bx, top, sz)
        }
    }

    // ---- Missing number

    private fun drawMissing(cv: Canvas, d: MissingData, answers: Boolean) {
        val rows = d.rows.size
        val rowH = (BOTTOM - TOP) / rows
        val box = minOf(rowH - 18f, 66f)
        val count = 6
        val gap = (W - 2 * M - count * box) / (count - 1)
        val num = text(32f, true)
        val ansNum = text(32f, true).apply { isUnderlineText = true }
        d.rows.forEachIndexed { r, (nums, hidden) ->
            val top = TOP + r * rowH + (rowH - box) / 2f
            nums.forEachIndexed { i, v ->
                val x = M + i * (box + gap)
                cv.drawRoundRect(x, top, x + box, top + box, 10f, 10f, outline(if (i in hidden) 4f else 2.5f))
                if (i !in hidden || answers) {
                    val str = "$v"
                    val p = if (i in hidden) ansNum else num
                    cv.drawText(str, x + (box - p.measureText(str)) / 2f, top + box / 2f + 11f, p)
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
