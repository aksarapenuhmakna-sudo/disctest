package com.example.disctest.pdf

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.disctest.data.DiscData
import com.example.disctest.data.DiscResult
import com.example.disctest.data.Participant
import java.io.OutputStream
import java.util.Locale

/** Membuat laporan hasil DISC (A4, beberapa halaman) memakai android.graphics.pdf.PdfDocument. */
internal class PdfReport(
    private val p: Participant,
    private val r: DiscResult,
    private val logo: android.graphics.Bitmap? = null,
) {

    private val pageW = 595
    private val pageH = 842
    private val margin = 40f
    private val contentW = pageW - 2 * margin
    private val bottomLimit = pageH - 52f

    private val navy = Color.parseColor("#0B1026")
    private val indigoDeep = Color.parseColor("#312E81")
    private val cyan = Color.parseColor("#0891B2")
    private val ink = Color.parseColor("#0F172A")
    private val muted = Color.parseColor("#64748B")
    private val line = Color.parseColor("#E2E8F0")
    private val soft = Color.parseColor("#F1F5F9")

    private fun dimColor(c: Char): Int = when (c) {
        'D' -> Color.parseColor("#4F46E5")
        'I' -> Color.parseColor("#0891B2")
        'S' -> Color.parseColor("#059669")
        else -> Color.parseColor("#7C3AED")
    }

    private val doc = PdfDocument()
    private var page: PdfDocument.Page? = null
    private lateinit var canvas: Canvas
    private var pageNo = 0
    private var y = 0f

    fun write(out: OutputStream) {
        newPage()
        header()
        identity()
        summary()
        charts()
        graphDetails()
        scoreTable()
        notes()
        section("Deskripsi Kepribadian", cyan)
        paragraph(r.graph3.type.desc, 10f)
        section("Profesi yang Cocok", cyan)
        paragraph(r.graph3.type.jobs, 10f)
        letterProfile()
        gap(10f)
        paragraph(ReportText.DISCLAIMER, 8f, color = muted, italic = true)
        closePage()
        doc.writeTo(out)
        doc.close()
    }

    // ------------------------------------------------------------ halaman

    private fun newPage() {
        pageNo++
        val info = PdfDocument.PageInfo.Builder(pageW, pageH, pageNo).create()
        val pg = doc.startPage(info)
        page = pg
        canvas = pg.canvas
        y = margin
        if (pageNo > 1) {
            // pita tipis pada halaman lanjutan
            val bar = Paint().apply { color = navy }
            canvas.drawRect(0f, 0f, pageW.toFloat(), 26f, bar)
            val t = textPaint(9f, Color.WHITE, bold = true)
            canvas.drawText("HASIL TES KEPRIBADIAN D.I.S.C", margin, 17f, t)
            y = 48f
        }
    }

    private fun closePage() {
        val pg = page ?: return
        val f = textPaint(8f, muted)
        canvas.drawLine(margin, pageH - 38f, pageW - margin, pageH - 38f, Paint().apply { color = line; strokeWidth = 0.8f })
        canvas.drawText("Tes Kepribadian D.I.S.C  •  ${p.name}", margin, pageH - 24f, f)
        val right = textPaint(8f, muted).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("Halaman $pageNo", pageW - margin, pageH - 24f, right)
        doc.finishPage(pg)
        page = null
    }

    private fun ensure(h: Float) {
        if (y + h > bottomLimit) {
            closePage()
            newPage()
        }
    }

    private fun gap(h: Float) { y += h }

    // ------------------------------------------------------------ teks

    private fun textPaint(size: Float, color: Int, bold: Boolean = false, italic: Boolean = false) =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            this.color = color
            typeface = Typeface.create(
                Typeface.DEFAULT,
                when {
                    bold && italic -> Typeface.BOLD_ITALIC
                    bold -> Typeface.BOLD
                    italic -> Typeface.ITALIC
                    else -> Typeface.NORMAL
                },
            )
        }

    private fun wrap(text: String, paint: TextPaint, width: Float): StaticLayout =
        StaticLayout.Builder.obtain(text, 0, text.length, paint, width.toInt().coerceAtLeast(10))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setIncludePad(false)
            .build()

    /** Menggambar teks berbaris-baris mulai dari [y] dan memindahkan y; mendukung pindah halaman. */
    private fun drawLines(
        text: String, paint: TextPaint, x: Float, width: Float,
        lineSpacing: Float = 1.3f, bulletColor: Int? = null,
    ) {
        val layout = wrap(text, paint, width)
        val lineH = paint.fontSpacing * lineSpacing
        for (i in 0 until layout.lineCount) {
            ensure(lineH)
            val s = text.substring(layout.getLineStart(i), layout.getLineEnd(i)).trimEnd()
            val baseline = y - paint.ascent() + (lineH - paint.fontSpacing) / 2f
            if (i == 0 && bulletColor != null) {
                val bp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bulletColor }
                canvas.drawCircle(x - 8f, baseline - paint.textSize * 0.32f, 2.2f, bp)
            }
            canvas.drawText(s, x, baseline, paint)
            y += lineH
        }
    }

    private fun paragraph(
        text: String, size: Float, color: Int = ink, bold: Boolean = false, italic: Boolean = false,
        after: Float = 6f,
    ) {
        drawLines(text, textPaint(size, color, bold, italic), margin, contentW)
        y += after
    }

    private fun section(title: String, color: Int) {
        ensure(46f)
        gap(8f)
        val bar = Paint().apply { this.color = color }
        canvas.drawRoundRect(RectF(margin, y, margin + 4f, y + 14f), 2f, 2f, bar)
        canvas.drawText(title, margin + 10f, y + 11.5f, textPaint(12.5f, ink, bold = true))
        y += 24f
    }

    private fun bullets(items: List<String>, color: Int) {
        val tp = textPaint(10f, ink)
        for (item in items) {
            drawLines(item, tp, margin + 14f, contentW - 14f, 1.25f, bulletColor = color)
            y += 2f
        }
        y += 4f
    }

    // ------------------------------------------------------------ blok

    private fun header() {
        val h = 118f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, pageW.toFloat(), h, navy, indigoDeep, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, pageW.toFloat(), h, paint)
        // logo DISC (ubin putih membulat)
        val ls = 52f
        val lx = margin
        val ly = 22f
        val tile = RectF(lx, ly, lx + ls, ly + ls)
        if (logo != null) {
            canvas.save()
            val clip = Path().apply { addRoundRect(tile, 12f, 12f, Path.Direction.CW) }
            canvas.clipPath(clip)
            canvas.drawBitmap(logo, null, tile, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            canvas.restore()
        }
        val tx = lx + ls + 14f
        canvas.drawText("HASIL TES KEPRIBADIAN D.I.S.C", tx, 46f, textPaint(20f, Color.WHITE, bold = true))
        canvas.drawText("SELF INVENTORY PERSONALITY TEST", tx, 64f, textPaint(9.5f, Color.parseColor("#67E8F9"), bold = true))
        y = h + 16f
    }

    private fun brighter(c: Int): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(c, hsv)
        hsv[2] = (hsv[2] + 0.25f).coerceAtMost(1f)
        hsv[1] = (hsv[1] - 0.1f).coerceAtLeast(0f)
        return Color.HSVToColor(hsv)
    }

    private fun identity() {
        val h = 62f
        val box = RectF(margin, y, margin + contentW, y + h)
        canvas.drawRoundRect(box, 10f, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = soft })
        val lab = textPaint(8f, muted)
        val v = textPaint(11f, ink, bold = true)
        val colW = contentW / 2f
        fun cell(col: Int, row: Int, label: String, value: String) {
            val x = margin + 14f + col * colW
            val yy = y + 18f + row * 26f
            canvas.drawText(label, x, yy, lab)
            val maxW = colW - 24f
            var shown = value
            while (shown.length > 1 && v.measureText(shown) > maxW) shown = shown.dropLast(1)
            if (shown != value) shown = shown.dropLast(1) + "…"
            canvas.drawText(shown, x, yy + 12f, v)
        }
        cell(0, 0, "NAMA", p.name)
        cell(1, 0, "USIA", "${p.age} tahun")
        cell(0, 1, "JENIS KELAMIN", p.gender)
        cell(1, 1, "TANGGAL TES", p.testDate)
        y += h + 4f
    }

    private fun summary() {
        gap(10f)
        ensure(92f)
        val d = r.dominantLetter
        val c = dimColor(d)
        val top = y
        val box = RectF(margin, top, margin + contentW, top + 78f)
        canvas.drawRoundRect(box, 12f, 12f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        canvas.drawRoundRect(box, 12f, 12f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 1.2f; color = line
        })
        val cx = margin + 44f
        val cy = top + 39f
        canvas.drawCircle(cx, cy, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c })
        val lp = textPaint(32f, Color.WHITE, bold = true).apply { textAlign = Paint.Align.CENTER }
        canvas.drawText(d.toString(), cx, cy + 11.5f, lp)
        val info = DiscData.LETTERS.getValue(d)
        val tx = margin + 90f
        canvas.drawText("TIPE DOMINAN", tx, top + 22f, textPaint(8f, muted, bold = true))
        canvas.drawText(info.name, tx, top + 44f, textPaint(20f, ink, bold = true))
        val sub = "Pola ${r.graph3.type.label.trim()}  •  ${r.graph3.type.title}"
        canvas.drawText(sub, tx, top + 62f, textPaint(10f, c, bold = true))
        y = top + 78f + 8f
        paragraph(ReportText.DOMINANT_HINT, 8f, color = muted, italic = true, after = 4f)
    }

    private fun charts() {
        section("Grafik Kepribadian", cyan)
        val cardH = 176f
        ensure(cardH + 6f)
        val gapX = 10f
        val w = (contentW - 2 * gapX) / 3f
        val graphs = listOf(r.graph1, r.graph2, r.graph3)
        for (i in 0..2) {
            val x = margin + i * (w + gapX)
            val card = RectF(x, y, x + w, y + cardH)
            canvas.drawRoundRect(card, 10f, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = soft })
            canvas.drawText("GRAFIK ${i + 1}", x + 8f, y + 14f, textPaint(8f, cyan, bold = true))
            // judul bisa 2 baris
            val tl = wrap(ReportText.GRAPH_TITLES[i], textPaint(8f, ink, bold = true), w - 16f)
            var ty = y + 26f
            for (li in 0 until minOf(tl.lineCount, 2)) {
                val s = ReportText.GRAPH_TITLES[i].substring(tl.getLineStart(li), tl.getLineEnd(li)).trimEnd()
                canvas.drawText(s, x + 8f, ty, textPaint(8f, ink, bold = true))
                ty += 10f
            }
            drawChart(x + 4f, y + 48f, w - 8f, 106f, graphs[i].line)
            val lab = textPaint(8.5f, ink, bold = true).apply { textAlign = Paint.Align.CENTER }
            canvas.drawText(graphs[i].type.label.trim().take(24), x + w / 2f, y + cardH - 8f, lab)
        }
        y += cardH + 8f
    }

    private fun drawChart(x: Float, top: Float, w: Float, h: Float, values: DoubleArray) {
        val left = x + 20f
        val pw = w - 24f
        val t = top + 6f
        val ph = h - 24f
        fun yOf(v: Double) = t + ((8.0 - v) / 16.0).toFloat() * ph
        val grid = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#CBD5E1"); strokeWidth = 0.6f }
        val zero = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#64748B"); strokeWidth = 1.1f }
        val ax = textPaint(6.5f, muted).apply { textAlign = Paint.Align.RIGHT }
        for (g in listOf(-8, -4, 0, 4, 8)) {
            val yy = yOf(g.toDouble())
            canvas.drawLine(left, yy, left + pw, yy, if (g == 0) zero else grid)
            canvas.drawText(if (g > 0) "+$g" else "$g", left - 3f, yy + 2.3f, ax)
        }
        val xs = FloatArray(4) { left + pw * (it + 0.5f) / 4f }
        val ys = FloatArray(4) { yOf(values[it]) }
        val path = Path().apply {
            moveTo(xs[0], ys[0]); for (i in 1..3) lineTo(xs[i], ys[i])
        }
        canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 1.8f; color = Color.parseColor("#475569")
            strokeJoin = Paint.Join.ROUND; strokeCap = Paint.Cap.ROUND
        })
        val letters = "DISC"
        val vp = textPaint(7f, ink, bold = true).apply { textAlign = Paint.Align.CENTER }
        for (i in 0..3) {
            val c = dimColor(letters[i])
            canvas.drawCircle(xs[i], ys[i], 3.6f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c })
            canvas.drawCircle(xs[i], ys[i], 1.3f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
            val ty = if (values[i] >= 0) ys[i] - 6f else ys[i] + 11f
            canvas.drawText(fmt(values[i]), xs[i], ty, vp)
            canvas.drawText(
                letters[i].toString(), xs[i], t + ph + 14f,
                textPaint(9f, c, bold = true).apply { textAlign = Paint.Align.CENTER },
            )
        }
    }

    private fun fmt(v: Double): String =
        if (v == Math.rint(v)) String.format(Locale.US, "%.0f", v) else String.format(Locale.US, "%.1f", v)

    private fun graphDetails() {
        val gs = listOf(r.graph1, r.graph2, r.graph3)
        for (i in 0..2) {
            val g = gs[i]
            ensure(60f)
            gap(4f)
            paragraph("Grafik ${i + 1} · ${ReportText.GRAPH_TITLES[i]}", 10.5f, bold = true, after = 1f)
            paragraph("${g.type.label.trim()}  •  ${g.type.title}", 10f, color = cyan, bold = true, after = 2f)
            paragraph(g.type.traits.joinToString("  •  "), 9f, color = muted, after = 4f)
        }
    }

    private fun scoreTable() {
        section("Rekap Skor", cyan)
        val rowH = 20f
        ensure(rowH * 6 + 8f)
        val cols = floatArrayOf(0f, 0.34f, 0.56f, 0.78f)
        val heads = listOf("Dimensi", "P (Paling)", "K (Paling Tidak)", "Perubahan (P − K)")
        val hdr = RectF(margin, y, margin + contentW, y + rowH)
        canvas.drawRoundRect(hdr, 6f, 6f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = navy })
        val hp = textPaint(8.5f, Color.WHITE, bold = true)
        for (i in 0..3) canvas.drawText(heads[i], margin + contentW * cols[i] + 10f, y + 13.5f, hp)
        y += rowH
        val letters = "DISC"
        for (i in 0..3) {
            if (i % 2 == 0) canvas.drawRect(margin, y, margin + contentW, y + rowH, Paint().apply { color = soft })
            val c = dimColor(letters[i])
            canvas.drawCircle(margin + 16f, y + rowH / 2f, 4f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c })
            canvas.drawText("${letters[i]}  ${DiscData.LETTERS.getValue(letters[i]).name}", margin + 26f, y + 13.5f, textPaint(9.5f, c, bold = true))
            val tp = textPaint(10f, ink)
            canvas.drawText("${r.most[i]}", margin + contentW * cols[1] + 10f, y + 13.5f, tp)
            canvas.drawText("${r.least[i]}", margin + contentW * cols[2] + 10f, y + 13.5f, tp)
            val ch = (if (r.change[i] > 0) "+" else "") + r.change[i]
            canvas.drawText(ch, margin + contentW * cols[3] + 10f, y + 13.5f, textPaint(10f, ink, bold = true))
            y += rowH
        }
        val tp = textPaint(9f, muted)
        canvas.drawText("* (tidak dihitung)", margin + 10f, y + 13.5f, tp)
        canvas.drawText("${r.most[4]}", margin + contentW * cols[1] + 10f, y + 13.5f, tp)
        canvas.drawText("${r.least[4]}", margin + contentW * cols[2] + 10f, y + 13.5f, tp)
        y += rowH + 4f
    }

    private fun notes() {
        section("Catatan", cyan)
        paragraph("Kepribadian Alami", 10f, bold = true, color = cyan, after = 1f)
        paragraph(ReportText.NOTE_NATURAL, 9.5f)
        paragraph("Kepribadian Adaptif", 10f, bold = true, color = dimColor('C'), after = 1f)
        paragraph(ReportText.NOTE_ADAPTIVE, 9.5f)
    }

    private fun letterProfile() {
        val d = r.dominantLetter
        val info = DiscData.LETTERS.getValue(d)
        val c = dimColor(d)
        section("Profil ${info.name} ($d)", c)
        paragraph(info.typeDesc, 10f)
        subHeading("Kelebihan", dimColor('S')); bullets(info.strengths, dimColor('S'))
        subHeading("Kekurangan", dimColor('C')); bullets(info.weaknesses, dimColor('C'))
        subHeading("Kecenderungan yang Anda miliki", cyan); bullets(info.tendencies, cyan)
        subHeading("Lingkungan / Posisi yang Cocok", dimColor('D')); bullets(info.environment, dimColor('D'))
        subHeading("Perbaikan & Pengembangan", cyan); bullets(info.improvements, cyan)
    }

    private fun subHeading(t: String, color: Int) {
        ensure(34f)
        gap(2f)
        paragraph(t, 10.5f, color = color, bold = true, after = 3f)
    }
}
