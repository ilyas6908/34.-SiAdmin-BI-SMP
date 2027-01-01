package com.example.print

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import com.example.core.AppMetadata
import com.example.core.DateTimeUtil
import com.example.core.FlashcardDeck
import com.example.core.MasteryLevel
import com.example.data.TeacherProfile
import com.example.data.findActivity
import java.io.FileOutputStream
import java.util.Locale

/**
 * Mesin cetak PDF A4 untuk Build 10 (v1.7.0):
 * 1. Kartu Belajar / Flashcard & Ringkasan Materi (siap gunting / tempel buku)
 * 2. Laporan Statistik Tren Lintas Semester & 8 Dimensi Profil Lulusan
 */
object TrendAndFlashcardPdfExporter {
    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val MX = 38f

    private val InkBlue = Color.parseColor("#1B365D")
    private val InkDeep = Color.parseColor("#12243F")
    private val Gold = Color.parseColor("#9C7A2C")
    private val Cream = Color.parseColor("#FAF6EE")
    private val TextDark = Color.parseColor("#1E2430")
    private val Muted = Color.parseColor("#5B6472")
    private val Border = Color.parseColor("#D6CBB8")
    private val ReadyFg = Color.parseColor("#1E6F50")

    fun printFlashcardDeck(
        context: Context,
        profile: TeacherProfile?,
        deck: FlashcardDeck
    ) {
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "${AppMetadata.APP_NAME} - Kartu Belajar ${deck.topic.take(20)}") { pdf ->
            var pageNo = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNo).create())
            var c = page.canvas
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            var y = drawKop(context, c, p, profile)

            p.color = InkBlue
            c.drawRect(MX, y, PAGE_W - MX, y + 24f, p)
            p.color = Color.WHITE; p.textSize = 9.5f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            p.textAlign = Paint.Align.CENTER
            c.drawText("KARTU BELAJAR (FLASHCARD) — KELAS ${deck.grade}: ${deck.topic.uppercase().take(34)}", PAGE_W / 2f, y + 15.5f, p)
            p.textAlign = Paint.Align.LEFT
            y += 32f

            if (deck.summary.isNotBlank()) {
                p.color = Cream; p.style = Paint.Style.FILL
                val sumLines = wrap(p, "Ringkasan Inti: ${deck.summary}", PAGE_W - MX * 2 - 20f, 8.2f)
                val boxH = (sumLines.size * 12f + 16f).coerceAtLeast(36f)
                c.drawRoundRect(RectF(MX, y, PAGE_W - MX, y + boxH), 8f, 8f, p)
                p.color = Gold; p.style = Paint.Style.STROKE; p.strokeWidth = 0.8f
                c.drawRoundRect(RectF(MX, y, PAGE_W - MX, y + boxH), 8f, 8f, p)
                p.style = Paint.Style.FILL; p.color = TextDark; p.textSize = 8.2f
                p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                var sy = y + 14f
                sumLines.forEach { ln -> c.drawText(ln, MX + 10f, sy, p); sy += 12f }
                y += boxH + 14f
            }

            // 2-column cut-out card grid: Left = Front, Right = Back
            val colW = (PAGE_W - MX * 2 - 14f) / 2f
            val cardH = 112f
            deck.cards.forEachIndexed { idx, card ->
                if (y + cardH > PAGE_H - 54f) {
                    drawFooter(c, p, timestamp, pageNo)
                    pdf.finishPage(page)
                    pageNo += 1
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNo).create())
                    c = page.canvas
                    y = 44f
                }

                val leftRect = RectF(MX, y, MX + colW, y + cardH)
                val rightRect = RectF(MX + colW + 14f, y, MX + colW * 2 + 14f, y + cardH)

                // Front box
                p.color = Color.WHITE; p.style = Paint.Style.FILL
                c.drawRoundRect(leftRect, 8f, 8f, p)
                p.color = InkBlue; p.style = Paint.Style.STROKE; p.strokeWidth = 1f
                p.pathEffect = DashPathEffect(floatArrayOf(5f, 3f), 0f)
                c.drawRoundRect(leftRect, 8f, 8f, p)
                p.pathEffect = null; p.style = Paint.Style.FILL

                p.color = InkBlue; p.textSize = 7.4f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                c.drawText("KARTU #${idx + 1} • PERTANYAAN / ISTILAH", leftRect.left + 10f, leftRect.top + 15f, p)
                p.color = TextDark; p.textSize = 8.4f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                var fy = leftRect.top + 32f
                wrap(p, card.frontText, colW - 20f, 8.4f).take(5).forEach { ln ->
                    c.drawText(ln, leftRect.left + 10f, fy, p); fy += 12.5f
                }

                // Back box
                p.color = Cream; p.style = Paint.Style.FILL
                c.drawRoundRect(rightRect, 8f, 8f, p)
                p.color = Gold; p.style = Paint.Style.STROKE; p.strokeWidth = 1f
                p.pathEffect = DashPathEffect(floatArrayOf(5f, 3f), 0f)
                c.drawRoundRect(rightRect, 8f, 8f, p)
                p.pathEffect = null; p.style = Paint.Style.FILL

                p.color = Gold; p.textSize = 7.4f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                c.drawText("KARTU #${idx + 1} • JAWABAN / CONTOH", rightRect.left + 10f, rightRect.top + 15f, p)
                p.color = TextDark; p.textSize = 8.0f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                var by = rightRect.top + 32f
                wrap(p, card.backText, colW - 20f, 8.0f).take(6).forEach { ln ->
                    c.drawText(ln, rightRect.left + 10f, by, p); by += 11.8f
                }

                y += cardH + 10f
            }

            drawFooter(c, p, timestamp, pageNo)
            pdf.finishPage(page)
        }
    }

    fun printSemesterTrendReport(
        context: Context,
        profile: TeacherProfile?,
        ganjilAvg: Double,
        genapAvg: Double,
        ganjilAttendancePct: Int,
        genapAttendancePct: Int,
        ganjilCount: Int,
        genapCount: Int,
        dimensionLevelCounts: Map<MasteryLevel, Int>
    ) {
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "${AppMetadata.APP_NAME} - Tren Lintas Semester") { pdf ->
            val page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, 1).create())
            val c = page.canvas
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            var y = drawKop(context, c, p, profile)

            p.color = InkBlue
            c.drawRect(MX, y, PAGE_W - MX, y + 24f, p)
            p.color = Color.WHITE; p.textSize = 9.5f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            p.textAlign = Paint.Align.CENTER
            c.drawText("LAPORAN STATISTIK TREN LINTAS SEMESTER & 8 DIMENSI LULUSAN", PAGE_W / 2f, y + 15.5f, p)
            p.textAlign = Paint.Align.LEFT
            y += 38f

            // Comparison Bars: Average Score
            p.color = InkDeep; p.textSize = 10f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText("1. Perbandingan Rata-rata Nilai", MX, y, p)
            y += 14f
            y = drawBarLine(c, p, y, "Semester Ganjil ($ganjilCount nilai)", ganjilAvg.toFloat(), InkBlue, String.format(Locale.US, "%.1f", ganjilAvg))
            y = drawBarLine(c, p, y, "Semester Genap ($genapCount nilai)", genapAvg.toFloat(), Gold, String.format(Locale.US, "%.1f", genapAvg))
            y += 18f

            // Attendance
            p.color = InkDeep; p.textSize = 10f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText("2. Persentase Kehadiran Siswa", MX, y, p)
            y += 14f
            y = drawBarLine(c, p, y, "Semester Ganjil", ganjilAttendancePct.toFloat(), ReadyFg, "$ganjilAttendancePct%")
            y = drawBarLine(c, p, y, "Semester Genap", genapAttendancePct.toFloat(), InkBlue, "$genapAttendancePct%")
            y += 18f

            // 8 Dimensi Profil Lulusan Distribution
            p.color = InkDeep; p.textSize = 10f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText("3. Sebaran Capaian 8 Dimensi Profil Lulusan (Kemendikdasmen)", MX, y, p)
            y += 14f
            val totalObs = dimensionLevelCounts.values.sum().coerceAtLeast(1)
            MasteryLevel.entries.forEach { lvl ->
                val cnt = dimensionLevelCounts[lvl] ?: 0
                val pct = (cnt * 100f) / totalObs
                val col = when (lvl) {
                    MasteryLevel.SB -> ReadyFg
                    MasteryLevel.BSH -> InkBlue
                    MasteryLevel.MB -> Gold
                    MasteryLevel.BB -> Color.parseColor("#B3261E")
                }
                y = drawBarLine(c, p, y, "${lvl.code} — ${lvl.label}", pct, col, "$cnt data")
            }

            // Signature block
            y += 32f
            val lx = MX + 10f
            val rx = PAGE_W - MX - 180f
            val city = profile?.cityName?.takeIf { it.isNotBlank() } ?: "Kota"
            p.color = TextDark; p.textSize = 8.4f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            c.drawText("Mengetahui,", lx, y, p)
            c.drawText("$city, ${DateTimeUtil.todayDisplayLong()}", rx, y, p)
            c.drawText("Kepala Sekolah", lx, y + 12f, p)
            c.drawText("Guru Bahasa Indonesia", rx, y + 12f, p)
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText(profile?.principalName?.ifBlank { "..........................." } ?: "...........................", lx, y + 58f, p)
            c.drawText(profile?.teacherName?.ifBlank { "..........................." } ?: "...........................", rx, y + 58f, p)
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL); p.color = Muted; p.textSize = 7.6f
            c.drawText("NIP. ${profile?.principalNip?.ifBlank { "-" } ?: "-"}", lx, y + 70f, p)
            c.drawText("NIP. ${profile?.teacherNip?.ifBlank { "-" } ?: "-"}", rx, y + 70f, p)

            drawFooter(c, p, timestamp, 1)
            pdf.finishPage(page)
        }
    }

    private fun drawBarLine(
        c: Canvas,
        p: Paint,
        y: Float,
        label: String,
        valuePct: Float,
        color: Int,
        badge: String
    ): Float {
        p.color = TextDark; p.textSize = 8.2f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        c.drawText(label, MX, y + 11f, p)
        val barX = MX + 190f
        val barW = PAGE_W - MX - barX - 62f
        p.color = Color.parseColor("#ECE6DA"); p.style = Paint.Style.FILL
        c.drawRoundRect(RectF(barX, y + 2f, barX + barW, y + 14f), 4f, 4f, p)
        val filled = (barW * (valuePct.coerceIn(0f, 100f) / 100f)).coerceAtLeast(if (valuePct > 0f) 4f else 0f)
        p.color = color
        c.drawRoundRect(RectF(barX, y + 2f, barX + filled, y + 14f), 4f, 4f, p)
        p.color = InkDeep; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD); p.textAlign = Paint.Align.RIGHT
        c.drawText(badge, PAGE_W - MX, y + 11f, p)
        p.textAlign = Paint.Align.LEFT
        return y + 24f
    }

    private fun drawKop(context: Context, c: Canvas, p: Paint, profile: TeacherProfile?): Float {
        val leftLogo = SchoolLogoStore.loadLogoBitmap(context, isLeft = true)
        val rightLogo = SchoolLogoStore.loadLogoBitmap(context, isLeft = false)
        leftLogo?.let { c.drawBitmap(it, null, RectF(MX, 22f, MX + 42f, 64f), p) }
        rightLogo?.let { c.drawBitmap(it, null, RectF(PAGE_W - MX - 42f, 22f, PAGE_W - MX, 64f), p) }

        p.textAlign = Paint.Align.CENTER
        p.color = InkDeep; p.textSize = 11.5f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText(profile?.schoolName?.ifBlank { "SMP NEGERI" }?.uppercase() ?: "SMP NEGERI", PAGE_W / 2f, 36f, p)
        p.color = Muted; p.textSize = 8f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        c.drawText(
            "Bahasa Indonesia • Kurikulum Merdeka Fase D • TP ${profile?.academicYear?.ifBlank { "2026/2027" } ?: "2026/2027"}",
            PAGE_W / 2f,
            51f,
            p
        )
        p.textAlign = Paint.Align.LEFT
        p.color = InkBlue; p.strokeWidth = 1.6f
        c.drawLine(MX, 70f, PAGE_W - MX, 70f, p)
        p.color = Gold; p.strokeWidth = 0.7f
        c.drawLine(MX, 73f, PAGE_W - MX, 73f, p)
        return 82f
    }

    private fun drawFooter(c: Canvas, p: Paint, timestamp: String, pageNo: Int) {
        val fy = PAGE_H - 18f
        p.color = Border; p.strokeWidth = 0.6f; p.style = Paint.Style.STROKE
        c.drawLine(MX, fy - 10f, PAGE_W - MX, fy - 10f, p)
        p.style = Paint.Style.FILL
        p.color = InkBlue; p.textSize = 7.6f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.LEFT
        c.drawText(AppMetadata.footerCopyrightText(), MX, fy, p)
        p.color = Muted; p.textSize = 7.4f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        p.textAlign = Paint.Align.RIGHT
        c.drawText("$timestamp  •  Hal. $pageNo", PAGE_W - MX, fy, p)
        p.textAlign = Paint.Align.LEFT
    }

    private fun wrap(p: Paint, text: String, maxW: Float, size: Float): List<String> {
        p.textSize = size
        val out = mutableListOf<String>()
        var cur = ""
        text.split(" ").forEach { w ->
            val next = if (cur.isEmpty()) w else "$cur $w"
            if (p.measureText(next) <= maxW) cur = next
            else { if (cur.isNotEmpty()) out.add(cur); cur = w }
        }
        if (cur.isNotEmpty()) out.add(cur)
        return out
    }

    private fun launchPdf(context: Context, jobName: String, build: (PdfDocument) -> Unit) {
        val activity = context.findActivity() ?: return
        val printManager = activity.getSystemService(Context.PRINT_SERVICE) as PrintManager
        val attrs = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .build()

        printManager.print(
            jobName,
            object : PrintDocumentAdapter() {
                private var pdf: PdfDocument? = null
                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes?,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback?,
                    extras: Bundle?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback?.onLayoutCancelled(); return
                    }
                    pdf = PdfDocument().also(build)
                    callback?.onLayoutFinished(
                        PrintDocumentInfo.Builder("$jobName.pdf")
                            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                            .setPageCount(pdf?.pages?.size ?: PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                            .build(),
                        true
                    )
                }

                override fun onWrite(
                    pages: Array<out PageRange>?,
                    destination: ParcelFileDescriptor?,
                    cancellationSignal: CancellationSignal?,
                    callback: WriteResultCallback?
                ) {
                    try {
                        destination?.fileDescriptor?.let { fd ->
                            FileOutputStream(fd).use { out -> pdf?.writeTo(out) }
                        }
                        callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                    } catch (e: Exception) {
                        callback?.onWriteFailed(e.localizedMessage)
                    } finally {
                        pdf?.close(); pdf = null
                    }
                }
            },
            attrs
        )
    }
}
