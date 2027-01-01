package com.example.print

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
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
import com.example.core.ComputedReportGrade
import com.example.core.DateTimeUtil
import com.example.core.PerformanceRubricRecord
import com.example.core.ReportWeightConfig
import com.example.core.RubricTemplateType
import com.example.data.TeacherProfile
import com.example.data.findActivity
import java.io.FileOutputStream

data class CertificatePrintItem(
    val studentName: String,
    val classGroup: String,
    val achievementTitle: String,
    val description: String
)

/**
 * Mesin cetak PDF resmi Build 9 (v1.6.0):
 * 1. Leger Nilai Akhir Rapor (berbobot Formatif, Sumatif LM, SAS/SAT)
 * 2. Piagam / Sertifikat Apresiasi Pengayaan & 8 Dimensi Lulusan (Landscape A4 berbingkai emas)
 * 3. Rekap Rubrik Unjuk Kerja (Pidato, Diskusi Kelompok, Drama)
 * Seluruh halaman wajib mematuhi footer kiri-kanan PAKETAPLIKASI.MD.
 */
object NextGenPdfExporter {
    private const val PORT_W = 595
    private const val PORT_H = 842
    private const val LAND_W = 842
    private const val LAND_H = 595
    private const val MX = 40f

    private val InkBlue = Color.parseColor("#1B365D")
    private val InkDeep = Color.parseColor("#12243F")
    private val Gold = Color.parseColor("#9C7A2C")
    private val GoldLight = Color.parseColor("#D4B15C")
    private val CreamHeader = Color.parseColor("#F1EADE")
    private val CreamCert = Color.parseColor("#FFFDF7")
    private val TextDark = Color.parseColor("#1E2430")
    private val Muted = Color.parseColor("#5B6472")
    private val Border = Color.parseColor("#D6CBB8")
    private val ReadyFg = Color.parseColor("#1E6F50")

    fun printReportGradeLedger(
        context: Context,
        profile: TeacherProfile?,
        config: ReportWeightConfig,
        rows: List<ComputedReportGrade>
    ) {
        if (rows.isEmpty()) return
        val norm = config.normalized()
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "${AppMetadata.APP_NAME} - Nilai Akhir Rapor", isLandscape = false) { pdf ->
            var pageNo = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageNo).create())
            var c = page.canvas
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            var y = drawPortraitKop(context, c, p, profile)

            p.color = InkBlue
            c.drawRect(MX, y, PORT_W - MX, y + 24f, p)
            p.color = Color.WHITE; p.textSize = 9.5f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            p.textAlign = Paint.Align.CENTER
            c.drawText("LEGER PERHITUNGAN BOBOT NILAI AKHIR RAPOR", PORT_W / 2f, y + 15.5f, p)
            p.textAlign = Paint.Align.LEFT
            y += 32f

            p.color = TextDark; p.textSize = 8.2f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            c.drawText(
                "Bobot: Formatif ${norm.formatifPercent}%  •  Sumatif LM ${norm.sumatifLmPercent}%  •  SAS/SAT ${norm.sasPercent}%  •  KKTP: ${norm.kktp}  •  Pengayaan ≥ ${norm.enrichmentMin}",
                MX,
                y + 8f,
                p
            )
            y += 18f

            val cols = floatArrayOf(28f, 152f, 52f, 50f, 56f, 44f, 46f, 34f, 53f)
            val headers = listOf("No", "Nama Peserta Didik", "Kelas", "Form.", "Sum. LM", "SAS", "Akhir", "Pred.", "Status")
            y = drawTableRow(c, p, MX, y, cols, headers, isHeader = true)

            rows.forEachIndexed { idx, r ->
                if (y + 20f > PORT_H - 58f) {
                    drawFooter(c, p, PORT_W, PORT_H, timestamp, pageNo)
                    pdf.finishPage(page)
                    pageNo += 1
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageNo).create())
                    c = page.canvas
                    y = drawPortraitKop(context, c, p, profile)
                    y = drawTableRow(c, p, MX, y, cols, headers, isHeader = true)
                }
                val vals = listOf(
                    "${idx + 1}",
                    r.entry.studentName.take(28),
                    r.entry.classGroup,
                    "${r.entry.formatifScore}",
                    "${r.entry.sumatifLmScore}",
                    "${r.entry.sasScore}",
                    "${r.finalScore}",
                    r.predicate,
                    if (r.status == "BELUM TUNTAS") "REM." else if (r.status == "PENGAYAAN") "PENG." else "TUNTAS"
                )
                y = drawTableRow(c, p, MX, y, cols, vals, isHeader = false)
            }

            if (y + 92f > PORT_H - 48f) {
                drawFooter(c, p, PORT_W, PORT_H, timestamp, pageNo)
                pdf.finishPage(page)
                pageNo += 1
                page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageNo).create())
                c = page.canvas
                y = 48f
            }
            drawSignature(c, p, profile, PORT_W, y + 18f)
            drawFooter(c, p, PORT_W, PORT_H, timestamp, pageNo)
            pdf.finishPage(page)
        }
    }

    fun printPerformanceRubric(
        context: Context,
        profile: TeacherProfile?,
        records: List<PerformanceRubricRecord>
    ) {
        if (records.isEmpty()) return
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "${AppMetadata.APP_NAME} - Rubrik Unjuk Kerja", isLandscape = false) { pdf ->
            var pageNo = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageNo).create())
            var c = page.canvas
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            var y = drawPortraitKop(context, c, p, profile)

            p.color = InkBlue
            c.drawRect(MX, y, PORT_W - MX, y + 24f, p)
            p.color = Color.WHITE; p.textSize = 9.5f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            p.textAlign = Paint.Align.CENTER
            c.drawText("REKAP PENILAIAN RUBRIK UNJUK KERJA BAHASA INDONESIA", PORT_W / 2f, y + 15.5f, p)
            p.textAlign = Paint.Align.LEFT
            y += 32f

            val cols = floatArrayOf(28f, 134f, 48f, 58f, 42f, 80f, 125f)
            val headers = listOf("No", "Nama Siswa", "Kelas", "Jenis", "Skor", "Predikat", "Catatan / Topik")
            y = drawTableRow(c, p, MX, y, cols, headers, isHeader = true)

            records.forEachIndexed { idx, r ->
                if (y + 22f > PORT_H - 58f) {
                    drawFooter(c, p, PORT_W, PORT_H, timestamp, pageNo)
                    pdf.finishPage(page)
                    pageNo += 1
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageNo).create())
                    c = page.canvas
                    y = drawPortraitKop(context, c, p, profile)
                    y = drawTableRow(c, p, MX, y, cols, headers, isHeader = true)
                }
                val tmpl = RubricTemplateType.fromRaw(r.templateType)
                val notePreview = listOf(r.topic, r.feedback).filter { it.isNotBlank() }.joinToString(" • ").take(28)
                val vals = listOf(
                    "${idx + 1}",
                    r.studentName.take(24),
                    r.classGroup,
                    tmpl.shortLabel,
                    "${r.computedScore()}",
                    r.predicate().substringBefore(" ("),
                    notePreview.ifBlank { "-" }
                )
                y = drawTableRow(c, p, MX, y, cols, vals, isHeader = false)
            }

            if (y + 92f > PORT_H - 48f) {
                drawFooter(c, p, PORT_W, PORT_H, timestamp, pageNo)
                pdf.finishPage(page)
                pageNo += 1
                page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageNo).create())
                c = page.canvas
                y = 48f
            }
            drawSignature(c, p, profile, PORT_W, y + 18f)
            drawFooter(c, p, PORT_W, PORT_H, timestamp, pageNo)
            pdf.finishPage(page)
        }
    }

    fun printCertificates(
        context: Context,
        profile: TeacherProfile?,
        items: List<CertificatePrintItem>
    ) {
        if (items.isEmpty()) return
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        val schoolName = profile?.schoolName?.takeIf { it.isNotBlank() } ?: "SMP Negeri"
        val cityName = profile?.cityName?.takeIf { it.isNotBlank() } ?: "Indonesia"
        val leftLogo = SchoolLogoStore.loadLogoBitmap(context, isLeft = true)
        val rightLogo = SchoolLogoStore.loadLogoBitmap(context, isLeft = false)

        launchPdf(context, "${AppMetadata.APP_NAME} - Piagam Apresiasi Siswa", isLandscape = true) { pdf ->
            items.forEachIndexed { index, item ->
                val pageNo = index + 1
                val page = pdf.startPage(PdfDocument.PageInfo.Builder(LAND_W, LAND_H, pageNo).create())
                val c = page.canvas
                val p = Paint(Paint.ANTI_ALIAS_FLAG)

                // Soft cream parchment background
                p.color = CreamCert; p.style = Paint.Style.FILL
                c.drawRect(0f, 0f, LAND_W.toFloat(), LAND_H.toFloat(), p)

                // Double ornate border (InkBlue outer + Gold inner)
                p.style = Paint.Style.STROKE
                p.color = InkBlue; p.strokeWidth = 6f
                c.drawRect(22f, 22f, LAND_W - 22f, LAND_H - 42f, p)
                p.color = Gold; p.strokeWidth = 2f
                c.drawRect(34f, 34f, LAND_W - 34f, LAND_H - 54f, p)
                p.color = GoldLight; p.strokeWidth = 0.9f
                c.drawRect(39f, 39f, LAND_W - 39f, LAND_H - 59f, p)
                p.style = Paint.Style.FILL

                // Corner accent triangles
                drawCornerMark(c, p, 34f, 34f, 18f, 18f)
                drawCornerMark(c, p, LAND_W - 34f, 34f, -18f, 18f)
                drawCornerMark(c, p, 34f, LAND_H - 54f, 18f, -18f)
                drawCornerMark(c, p, LAND_W - 34f, LAND_H - 54f, -18f, -18f)

                // Logos
                leftLogo?.let { c.drawBitmap(it, null, RectF(66f, 54f, 122f, 110f), p) }
                rightLogo?.let { c.drawBitmap(it, null, RectF(LAND_W - 122f, 54f, LAND_W - 66f, 110f), p) }

                // Header school & title
                p.textAlign = Paint.Align.CENTER
                p.color = InkDeep; p.textSize = 13f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                c.drawText(schoolName.uppercase(), LAND_W / 2f, 76f, p)
                p.color = Muted; p.textSize = 9.5f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                c.drawText(
                    "Mata Pelajaran Bahasa Indonesia  •  Kurikulum Merdeka Fase D  •  TP ${profile?.academicYear?.ifBlank { "2026/2027" } ?: "2026/2027"}",
                    LAND_W / 2f,
                    94f,
                    p
                )

                p.color = Gold; p.strokeWidth = 1.4f
                c.drawLine(LAND_W / 2f - 140f, 110f, LAND_W / 2f + 140f, 110f, p)

                p.color = InkBlue; p.textSize = 31f; p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                c.drawText("PIAGAM APRESIASI", LAND_W / 2f, 156f, p)

                p.color = Gold; p.textSize = 11.5f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                c.drawText(item.achievementTitle.uppercase(), LAND_W / 2f, 178f, p)

                p.color = TextDark; p.textSize = 11f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                c.drawText("Dengan bangga diberikan kepada:", LAND_W / 2f, 214f, p)

                // Student Name highlight
                p.color = InkDeep; p.textSize = 28f; p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
                c.drawText(item.studentName, LAND_W / 2f, 258f, p)

                p.color = Gold; p.strokeWidth = 1.5f
                val nameW = p.measureText(item.studentName).coerceIn(220f, 520f)
                c.drawLine(LAND_W / 2f - nameW / 2f, 268f, LAND_W / 2f + nameW / 2f, 268f, p)

                p.color = ReadyFg; p.textSize = 11.5f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                c.drawText("Kelas / Rombel: ${item.classGroup}", LAND_W / 2f, 290f, p)

                // Citation paragraph wrapped centered
                p.color = TextDark; p.textSize = 11.5f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                val descLines = wrapText(p, item.description, 590f)
                var dy = 322f
                descLines.take(3).forEach { ln ->
                    c.drawText(ln, LAND_W / 2f, dy, p)
                    dy += 18f
                }

                // Signatures inside landscape certificate
                p.textAlign = Paint.Align.LEFT
                val lx = 112f
                val rx = LAND_W - 296f
                val sy = 408f
                p.color = TextDark; p.textSize = 9.5f
                c.drawText("Mengetahui,", lx, sy, p)
                c.drawText("$cityName, ${DateTimeUtil.todayDisplayLong()}", rx, sy, p)
                c.drawText("Kepala Sekolah", lx, sy + 14f, p)
                c.drawText("Guru Bahasa Indonesia", rx, sy + 14f, p)
                p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                c.drawText(profile?.principalName?.ifBlank { "..........................." } ?: "...........................", lx, sy + 64f, p)
                c.drawText(profile?.teacherName?.ifBlank { "..........................." } ?: "...........................", rx, sy + 64f, p)
                p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL); p.color = Muted; p.textSize = 8.4f
                c.drawText("NIP. ${profile?.principalNip?.ifBlank { "-" } ?: "-"}", lx, sy + 78f, p)
                c.drawText("NIP. ${profile?.teacherNip?.ifBlank { "-" } ?: "-"}", rx, sy + 78f, p)

                // Mandatory PAKETAPLIKASI.MD footer strictly outside bottom border
                drawFooter(c, p, LAND_W, LAND_H, timestamp, pageNo)
                pdf.finishPage(page)
            }
        }
    }

    private fun drawCornerMark(c: Canvas, p: Paint, cx: Float, cy: Float, dx: Float, dy: Float) {
        p.color = Gold; p.style = Paint.Style.FILL
        val path = android.graphics.Path().apply {
            moveTo(cx, cy)
            lineTo(cx + dx, cy)
            lineTo(cx, cy + dy)
            close()
        }
        c.drawPath(path, p)
    }

    private fun drawPortraitKop(context: Context, c: Canvas, p: Paint, profile: TeacherProfile?): Float {
        val leftLogo = SchoolLogoStore.loadLogoBitmap(context, isLeft = true)
        val rightLogo = SchoolLogoStore.loadLogoBitmap(context, isLeft = false)
        leftLogo?.let { c.drawBitmap(it, null, RectF(MX, 24f, MX + 42f, 66f), p) }
        rightLogo?.let { c.drawBitmap(it, null, RectF(PORT_W - MX - 42f, 24f, PORT_W - MX, 66f), p) }

        p.textAlign = Paint.Align.CENTER
        p.color = InkDeep; p.textSize = 11.5f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText(profile?.schoolName?.ifBlank { "SMP NEGERI" }?.uppercase() ?: "SMP NEGERI", PORT_W / 2f, 38f, p)
        p.color = Muted; p.textSize = 8f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val addr = listOfNotNull(
            profile?.schoolAddress?.takeIf { it.isNotBlank() },
            profile?.schoolNpsn?.takeIf { it.isNotBlank() }?.let { "NPSN: $it" }
        ).joinToString(" • ").ifBlank { "Kurikulum Merdeka Fase D • Bahasa Indonesia" }
        c.drawText(addr, PORT_W / 2f, 51f, p)
        c.drawText(
            "Semester ${profile?.semester?.ifBlank { "Ganjil" } ?: "Ganjil"} • TP ${profile?.academicYear?.ifBlank { "2026/2027" } ?: "2026/2027"}",
            PORT_W / 2f,
            62f,
            p
        )
        p.textAlign = Paint.Align.LEFT
        p.color = InkBlue; p.strokeWidth = 1.6f
        c.drawLine(MX, 72f, PORT_W - MX, 72f, p)
        p.color = Gold; p.strokeWidth = 0.7f
        c.drawLine(MX, 75f, PORT_W - MX, 75f, p)
        return 84f
    }

    private fun drawTableRow(
        c: Canvas,
        p: Paint,
        startX: Float,
        y: Float,
        cols: FloatArray,
        vals: List<String>,
        isHeader: Boolean
    ): Float {
        val h = if (isHeader) 20f else 18f
        p.style = Paint.Style.FILL
        p.color = if (isHeader) CreamHeader else Color.WHITE
        c.drawRect(startX, y, startX + cols.sum(), y + h, p)
        p.style = Paint.Style.STROKE; p.color = Border; p.strokeWidth = 0.6f
        c.drawRect(startX, y, startX + cols.sum(), y + h, p)
        p.style = Paint.Style.FILL
        p.color = if (isHeader) InkBlue else TextDark
        p.typeface = Typeface.create(Typeface.SANS_SERIF, if (isHeader) Typeface.BOLD else Typeface.NORMAL)
        p.textSize = if (isHeader) 7.4f else 7.3f
        var x = startX
        vals.forEachIndexed { i, v ->
            c.drawText(v, x + 3.5f, y + 12.5f, p)
            x += cols[i]
        }
        return y + h
    }

    private fun drawSignature(c: Canvas, p: Paint, profile: TeacherProfile?, pageW: Int, y: Float) {
        val lx = MX + 10f
        val rx = pageW - MX - 180f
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
    }

    private fun drawFooter(c: Canvas, p: Paint, pageW: Int, pageH: Int, timestamp: String, pageNo: Int) {
        val fy = pageH - 18f
        p.color = Border; p.strokeWidth = 0.6f; p.style = Paint.Style.STROKE
        c.drawLine(MX, fy - 10f, pageW - MX, fy - 10f, p)
        p.style = Paint.Style.FILL
        p.color = InkBlue; p.textSize = 7.6f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.LEFT
        c.drawText(AppMetadata.footerCopyrightText(), MX, fy, p)
        p.color = Muted; p.textSize = 7.4f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        p.textAlign = Paint.Align.RIGHT
        c.drawText("$timestamp  •  Hal. $pageNo", pageW - MX, fy, p)
        p.textAlign = Paint.Align.LEFT
    }

    private fun wrapText(p: Paint, text: String, maxW: Float): List<String> {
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

    private fun launchPdf(
        context: Context,
        jobName: String,
        isLandscape: Boolean,
        build: (PdfDocument) -> Unit
    ) {
        val activity = context.findActivity() ?: return
        val printManager = activity.getSystemService(Context.PRINT_SERVICE) as PrintManager
        val attrs = PrintAttributes.Builder()
            .setMediaSize(if (isLandscape) PrintAttributes.MediaSize.ISO_A4.asLandscape() else PrintAttributes.MediaSize.ISO_A4)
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
                        callback?.onLayoutCancelled()
                        return
                    }
                    pdf = PdfDocument().also(build)
                    val info = PrintDocumentInfo.Builder("$jobName.pdf")
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(pdf?.pages?.size ?: PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                        .build()
                    callback?.onLayoutFinished(info, true)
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
                        pdf?.close()
                        pdf = null
                    }
                }
            },
            attrs
        )
    }
}
