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
import com.example.core.DateTimeUtil
import com.example.core.LiteracyLogEntry
import com.example.core.LiteracyLogStore
import com.example.core.QuestionBlueprintDoc
import com.example.data.TeacherProfile
import com.example.data.findActivity
import java.io.FileOutputStream

/**
 * Mesin cetak PDF resmi Build 11 (v1.8.0):
 * 1. Surat Undangan / Laporan Perkembangan Orang Tua (Portrait A4)
 * 2. Tabel Kisi-Kisi & Kartu Soal Resmi (Landscape A4)
 * 3. Rekap Catatan Literasi & Bintang Baca GLS (Portrait A4)
 */
object Build11PdfExporter {
    private const val PORT_W = 595
    private const val PORT_H = 842
    private const val LAND_W = 842
    private const val LAND_H = 595
    private const val MX = 38f

    private val InkBlue = Color.parseColor("#1B365D")
    private val InkDeep = Color.parseColor("#12243F")
    private val Gold = Color.parseColor("#9C7A2C")
    private val Cream = Color.parseColor("#F1EADE")
    private val TextDark = Color.parseColor("#1E2430")
    private val Muted = Color.parseColor("#5B6472")
    private val Border = Color.parseColor("#D6CBB8")

    fun printParentLetter(
        context: Context,
        profile: TeacherProfile?,
        isInvitation: Boolean,
        studentName: String,
        classGroup: String,
        avgScoreText: String,
        attendanceSummary: String,
        dimensionSummary: String,
        literacySummary: String,
        meetingDateDisplay: String,
        meetingTime: String,
        teacherNote: String
    ) {
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        val docTitle = if (isInvitation) "Surat Undangan Wali Murid" else "Laporan Perkembangan Belajar"
        launchPdf(context, "${AppMetadata.APP_NAME} - $docTitle", isLandscape = false) { pdf ->
            val page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, 1).create())
            val c = page.canvas
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            var y = drawKop(context, c, p, PORT_W, profile)

            p.color = InkBlue
            c.drawRect(MX, y, PORT_W - MX, y + 24f, p)
            p.color = Color.WHITE; p.textSize = 9.6f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            p.textAlign = Paint.Align.CENTER
            c.drawText(docTitle.uppercase(), PORT_W / 2f, y + 15.5f, p)
            p.textAlign = Paint.Align.LEFT
            y += 38f

            val city = profile?.cityName?.takeIf { it.isNotBlank() } ?: "Kota"
            p.color = TextDark; p.textSize = 9.2f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            c.drawText("Perihal : $docTitle Mata Pelajaran Bahasa Indonesia", MX, y, p); y += 14f
            c.drawText("Kepada  : Yth. Orang Tua / Wali Murid dari $studentName ($classGroup)", MX, y, p); y += 14f
            c.drawText("Di Tempat", MX, y, p); y += 22f

            val bodyIntro = if (isInvitation) {
                "Dengan hormat, dalam rangka menjalin sinergi antara sekolah dan keluarga guna mendampingi perkembangan belajar Bahasa Indonesia putra/putri Bapak/Ibu, kami mengundang kehadiran Bapak/Ibu pada pertemuan konsultasi yang akan dilaksanakan pada:"
            } else {
                "Dengan hormat, bersama surat ini kami sampaikan ringkasan perkembangan belajar, kehadiran, serta pengamatan karakter 8 Dimensi Profil Lulusan (Kemendikdasmen) putra/putri Bapak/Ibu pada mata pelajaran Bahasa Indonesia:"
            }
            wrap(p, bodyIntro, PORT_W - MX * 2, 9.2f).forEach { ln ->
                c.drawText(ln, MX, y, p); y += 14f
            }
            y += 8f

            if (isInvitation) {
                drawInfoBox(
                    c, p, y,
                    listOf(
                        "Hari / Tanggal" to meetingDateDisplay,
                        "Waktu" to meetingTime.ifBlank { "08.00 – 10.00 WIB" },
                        "Tempat" to (profile?.schoolName?.ifBlank { "Ruang Guru / Kelas" } ?: "Ruang Guru / Kelas"),
                        "Agenda" to "Konsultasi Hasil Belajar & Penguatan Literasi"
                    )
                )
                y += 88f
            }

            drawInfoBox(
                c, p, y,
                listOf(
                    "Nama Siswa / Kelas" to "$studentName ($classGroup)",
                    "Capaian Nilai" to avgScoreText,
                    "Rekap Kehadiran" to attendanceSummary,
                    "8 Dimensi Lulusan" to dimensionSummary.ifBlank { "Belum ada catatan observasi" },
                    "Literasi (GLS)" to literacySummary.ifBlank { "Belum ada jurnal baca tercatat" }
                )
            )
            y += 106f

            if (teacherNote.isNotBlank()) {
                p.color = InkDeep; p.textSize = 9.0f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                c.drawText("Catatan & Tindak Lanjut Guru:", MX, y, p); y += 14f
                p.color = TextDark; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                wrap(p, teacherNote, PORT_W - MX * 2, 9.0f).take(5).forEach { ln ->
                    c.drawText(ln, MX, y, p); y += 13.5f
                }
                y += 10f
            }

            val closing = "Demikian informasi ini kami sampaikan. Atas perhatian dan kerja sama Bapak/Ibu, kami mengucapkan terima kasih."
            p.color = TextDark; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            wrap(p, closing, PORT_W - MX * 2, 9.2f).forEach { ln ->
                c.drawText(ln, MX, y, p); y += 14f
            }

            drawSignature(c, p, profile, PORT_W, y + 26f, city)
            drawFooter(c, p, PORT_W, PORT_H, timestamp, 1)
            pdf.finishPage(page)
        }
    }

    fun printQuestionBlueprint(
        context: Context,
        profile: TeacherProfile?,
        doc: QuestionBlueprintDoc
    ) {
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "${AppMetadata.APP_NAME} - Kisi-Kisi ${doc.title.take(18)}", isLandscape = true) { pdf ->
            var pageNo = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(LAND_W, LAND_H, pageNo).create())
            var c = page.canvas
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            var y = drawKop(context, c, p, LAND_W, profile)

            p.color = InkBlue
            c.drawRect(MX, y, LAND_W - MX, y + 24f, p)
            p.color = Color.WHITE; p.textSize = 9.5f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            p.textAlign = Paint.Align.CENTER
            c.drawText("KISI-KISI & KARTU SOAL RESMI — KELAS ${doc.grade}: ${doc.title.uppercase().take(42)}", LAND_W / 2f, y + 15.5f, p)
            p.textAlign = Paint.Align.LEFT
            y += 30f

            val cols = floatArrayOf(28f, 128f, 88f, 146f, 44f, 44f, 184f, 104f)
            val headers = listOf("No", "CP / TP", "Materi", "Indikator Soal", "Level", "Bentuk", "Rumusan Soal", "Kunci")
            y = drawTableRow(c, p, cols, y, headers, isHeader = true, rowH = 22f)

            doc.rows.forEach { r ->
                val rowH = 44f
                if (y + rowH > LAND_H - 56f) {
                    drawFooter(c, p, LAND_W, LAND_H, timestamp, pageNo)
                    pdf.finishPage(page)
                    pageNo += 1
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(LAND_W, LAND_H, pageNo).create())
                    c = page.canvas
                    y = 40f
                    y = drawTableRow(c, p, cols, y, headers, isHeader = true, rowH = 22f)
                }
                val vals = listOf(
                    "${r.number}",
                    r.cpTp,
                    r.material,
                    r.indicator,
                    r.cognitiveLevel,
                    r.questionType,
                    r.stem,
                    r.answerKey
                )
                y = drawWrappedRow(c, p, cols, y, vals, rowH)
            }

            if (y + 88f > LAND_H - 42f) {
                drawFooter(c, p, LAND_W, LAND_H, timestamp, pageNo)
                pdf.finishPage(page)
                pageNo += 1
                page = pdf.startPage(PdfDocument.PageInfo.Builder(LAND_W, LAND_H, pageNo).create())
                c = page.canvas
                y = 46f
            }
            val city = profile?.cityName?.takeIf { it.isNotBlank() } ?: "Kota"
            drawSignature(c, p, profile, LAND_W, y + 14f, city)
            drawFooter(c, p, LAND_W, LAND_H, timestamp, pageNo)
            pdf.finishPage(page)
        }
    }

    fun printLiteracyReport(
        context: Context,
        profile: TeacherProfile?,
        logs: List<LiteracyLogEntry>
    ) {
        if (logs.isEmpty()) return
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "${AppMetadata.APP_NAME} - Jurnal Literasi GLS", isLandscape = false) { pdf ->
            var pageNo = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageNo).create())
            var c = page.canvas
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            var y = drawKop(context, c, p, PORT_W, profile)

            p.color = InkBlue
            c.drawRect(MX, y, PORT_W - MX, y + 24f, p)
            p.color = Color.WHITE; p.textSize = 9.5f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            p.textAlign = Paint.Align.CENTER
            c.drawText("REKAP GERAKAN LITERASI SEKOLAH (GLS) & BINTANG BACA", PORT_W / 2f, y + 15.5f, p)
            p.textAlign = Paint.Align.LEFT
            y += 32f

            val top = LiteracyLogStore.leaderboard(logs).take(5)
            p.color = InkDeep; p.textSize = 8.8f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText("Peringkat Bintang Baca:", MX, y + 8f, p); y += 16f
            val lbCols = floatArrayOf(30f, 180f, 70f, 70f, 80f, 89f)
            y = drawTableRow(c, p, lbCols, y, listOf("No", "Nama Siswa", "Kelas", "Buku", "Halaman", "Bintang"), isHeader = true, rowH = 19f)
            top.forEachIndexed { idx, s ->
                y = drawTableRow(
                    c, p, lbCols, y,
                    listOf("${idx + 1}", s.studentName.take(28), s.classGroup, "${s.bookCount}", "${s.totalPages} hlm", "★ ${s.totalStars}"),
                    isHeader = false, rowH = 18f
                )
            }
            y += 14f

            p.color = InkDeep; p.textSize = 8.8f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText("Daftar Jurnal Baca Siswa:", MX, y + 8f, p); y += 16f
            val cols = floatArrayOf(26f, 114f, 44f, 146f, 48f, 42f, 99f)
            val headers = listOf("No", "Nama Siswa", "Kelas", "Judul Buku", "Hlm", "Skor", "Tanggal")
            y = drawTableRow(c, p, cols, y, headers, isHeader = true, rowH = 19f)
            logs.forEachIndexed { idx, e ->
                if (y + 20f > PORT_H - 54f) {
                    drawFooter(c, p, PORT_W, PORT_H, timestamp, pageNo)
                    pdf.finishPage(page)
                    pageNo += 1
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageNo).create())
                    c = page.canvas
                    y = 42f
                    y = drawTableRow(c, p, cols, y, headers, isHeader = true, rowH = 19f)
                }
                y = drawTableRow(
                    c, p, cols, y,
                    listOf("${idx + 1}", e.studentName.take(20), e.classGroup, e.bookTitle.take(26), "${e.pagesRead}", "★${e.starRating}", e.dateDisplay.take(16)),
                    isHeader = false, rowH = 18f
                )
            }

            if (y + 90f > PORT_H - 44f) {
                drawFooter(c, p, PORT_W, PORT_H, timestamp, pageNo)
                pdf.finishPage(page)
                pageNo += 1
                page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageNo).create())
                c = page.canvas
                y = 46f
            }
            val city = profile?.cityName?.takeIf { it.isNotBlank() } ?: "Kota"
            drawSignature(c, p, profile, PORT_W, y + 16f, city)
            drawFooter(c, p, PORT_W, PORT_H, timestamp, pageNo)
            pdf.finishPage(page)
        }
    }

    private fun drawInfoBox(c: Canvas, p: Paint, y: Float, rows: List<Pair<String, String>>) {
        val h = rows.size * 16f + 12f
        p.color = Cream; p.style = Paint.Style.FILL
        c.drawRoundRect(RectF(MX, y, PORT_W - MX, y + h), 6f, 6f, p)
        p.color = Border; p.style = Paint.Style.STROKE; p.strokeWidth = 0.7f
        c.drawRoundRect(RectF(MX, y, PORT_W - MX, y + h), 6f, 6f, p)
        p.style = Paint.Style.FILL
        var ry = y + 16f
        rows.forEach { (k, v) ->
            p.color = InkBlue; p.textSize = 8.4f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText(k, MX + 10f, ry, p)
            p.color = TextDark; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            c.drawText(": $v", MX + 122f, ry, p)
            ry += 16f
        }
    }

    private fun drawTableRow(
        c: Canvas,
        p: Paint,
        cols: FloatArray,
        y: Float,
        vals: List<String>,
        isHeader: Boolean,
        rowH: Float
    ): Float {
        p.style = Paint.Style.FILL
        p.color = if (isHeader) InkBlue else Color.WHITE
        c.drawRect(MX, y, MX + cols.sum(), y + rowH, p)
        p.style = Paint.Style.STROKE; p.color = Border; p.strokeWidth = 0.6f
        c.drawRect(MX, y, MX + cols.sum(), y + rowH, p)
        p.style = Paint.Style.FILL
        p.color = if (isHeader) Color.WHITE else TextDark
        p.textSize = if (isHeader) 7.4f else 7.2f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, if (isHeader) Typeface.BOLD else Typeface.NORMAL)
        var x = MX
        vals.forEachIndexed { idx, v ->
            c.drawText(v, x + 3.5f, y + rowH * 0.66f, p)
            x += cols[idx]
        }
        return y + rowH
    }

    private fun drawWrappedRow(c: Canvas, p: Paint, cols: FloatArray, y: Float, vals: List<String>, rowH: Float): Float {
        p.style = Paint.Style.FILL; p.color = Color.WHITE
        c.drawRect(MX, y, MX + cols.sum(), y + rowH, p)
        p.style = Paint.Style.STROKE; p.color = Border; p.strokeWidth = 0.6f
        c.drawRect(MX, y, MX + cols.sum(), y + rowH, p)
        p.style = Paint.Style.FILL; p.color = TextDark; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        var x = MX
        vals.forEachIndexed { idx, v ->
            val cw = cols[idx]
            p.color = Border; p.style = Paint.Style.STROKE; p.strokeWidth = 0.4f
            c.drawLine(x, y, x, y + rowH, p)
            p.style = Paint.Style.FILL; p.color = TextDark
            var ly = y + 10f
            wrap(p, v, cw - 6f, 6.8f).take(4).forEach { ln ->
                c.drawText(ln, x + 3f, ly, p)
                ly += 9.2f
            }
            x += cw
        }
        return y + rowH
    }

    private fun drawKop(context: Context, c: Canvas, p: Paint, pageW: Int, profile: TeacherProfile?): Float {
        val leftLogo = SchoolLogoStore.loadLogoBitmap(context, isLeft = true)
        val rightLogo = SchoolLogoStore.loadLogoBitmap(context, isLeft = false)
        leftLogo?.let { c.drawBitmap(it, null, RectF(MX, 22f, MX + 42f, 64f), p) }
        rightLogo?.let { c.drawBitmap(it, null, RectF(pageW - MX - 42f, 22f, pageW - MX, 64f), p) }

        p.textAlign = Paint.Align.CENTER
        p.color = InkDeep; p.textSize = 11.5f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText(profile?.schoolName?.ifBlank { "SMP NEGERI" }?.uppercase() ?: "SMP NEGERI", pageW / 2f, 36f, p)
        p.color = Muted; p.textSize = 8f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        c.drawText(
            "Bahasa Indonesia • Kurikulum Merdeka Fase D • TP ${profile?.academicYear?.ifBlank { "2026/2027" } ?: "2026/2027"}",
            pageW / 2f,
            51f,
            p
        )
        p.textAlign = Paint.Align.LEFT
        p.color = InkBlue; p.strokeWidth = 1.6f
        c.drawLine(MX, 70f, pageW - MX, 70f, p)
        p.color = Gold; p.strokeWidth = 0.7f
        c.drawLine(MX, 73f, pageW - MX, 73f, p)
        return 82f
    }

    private fun drawSignature(c: Canvas, p: Paint, profile: TeacherProfile?, pageW: Int, y: Float, city: String) {
        val lx = MX + 10f
        val rx = pageW - MX - 180f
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
        p.color = InkBlue; p.textSize = 7.6f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.LEFT
        c.drawText(AppMetadata.footerCopyrightText(), MX, fy, p)
        p.color = Muted; p.textSize = 7.4f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        p.textAlign = Paint.Align.RIGHT
        c.drawText("$timestamp  •  Hal. $pageNo", pageW - MX, fy, p)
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
