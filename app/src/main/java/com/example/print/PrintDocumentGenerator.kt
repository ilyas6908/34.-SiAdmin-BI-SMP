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
import com.example.core.BankQuestionItem
import com.example.core.DateTimeUtil
import com.example.core.SemesterCalendarConfig
import com.example.data.AssessmentRecord
import com.example.data.DeviceCategory
import com.example.data.TeacherProfile
import com.example.data.TeachingDevice
import com.example.data.TeachingJournal
import com.example.data.findActivity
import com.example.data.gradeRoman
import com.example.data.scorePredicate
import java.io.FileOutputStream
import java.util.Locale

/**
 * Mesin cetak PDF A4 multi-halaman native Android (tanpa izin penyimpanan luas).
 * Menerapkan footer wajib PAKETAPLIKASI.MD pada SETIAP halaman:
 * - Rata kiri: SiAdmin BI SMP by Ilyas Auliya Alqarany @<tahun berjalan>
 * - Rata kanan: <tanggal & waktu unduh/cetak>
 */
object PrintDocumentGenerator {

    private const val PAGE_WIDTH = 595   // A4 @ 72dpi
    private const val PAGE_HEIGHT = 842  // A4 @ 72dpi
    private const val MARGIN_X = 44f
    private const val MARGIN_TOP = 42f
    private const val FOOTER_Y = PAGE_HEIGHT - 28f
    private const val CONTENT_BOTTOM = PAGE_HEIGHT - 56f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN_X * 2)

    fun printSingleDevice(
        context: Context,
        profile: TeacherProfile?,
        device: TeachingDevice
    ) {
        val jobName = "${AppMetadata.APP_NAME} - ${device.title.take(40)}"
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPrint(context, jobName) { pdf ->
            val writer = PdfPageWriter(context, pdf, profile, timestamp)
            writer.drawLetterhead()
            writer.drawSectionTitle(
                "${DeviceCategory.fromRaw(device.category).label.uppercase(Locale("id", "ID"))} • KELAS ${gradeRoman(device.grade)}"
            )
            writer.drawKeyValue("Judul Dokumen", device.title)
            writer.drawKeyValue("Kode / Semester", "${device.code.ifBlank { "-" }}  |  ${device.semester}")
            writer.drawKeyValue("Elemen Bahasa Indonesia", device.element.ifBlank { "Semua Elemen" })
            writer.drawKeyValue("Alokasi Waktu / Status", "${device.durationJp} JP  |  ${device.status}")
            writer.addSpace(10f)
            if (device.objectives.isNotBlank()) {
                writer.drawSubHeading("Tujuan / Capaian Pembelajaran")
                writer.drawWrappedParagraph(device.objectives)
                writer.addSpace(8f)
            }
            if (device.content.isNotBlank()) {
                writer.drawSubHeading("Uraian Materi, Langkah Pembelajaran & Instrumen")
                writer.drawWrappedParagraph(device.content)
            }
            writer.drawSignatureBlock()
            writer.finish()
        }
    }

    fun printGradeBundle(
        context: Context,
        profile: TeacherProfile?,
        grade: Int,
        devices: List<TeachingDevice>
    ) {
        val jobName = "${AppMetadata.APP_NAME} - Bundel Perangkat Kelas $grade"
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPrint(context, jobName) { pdf ->
            val writer = PdfPageWriter(context, pdf, profile, timestamp)
            writer.drawLetterhead()
            writer.drawSectionTitle("BUNDEL PERANGKAT AJAR BAHASA INDONESIA — KELAS ${gradeRoman(grade)} ($grade)")
            writer.drawKeyValue("Jumlah Dokumen", "${devices.size} perangkat terdaftar")
            writer.addSpace(8f)

            if (devices.isEmpty()) {
                writer.drawWrappedParagraph("Belum ada perangkat ajar untuk Kelas $grade.")
            } else {
                devices.forEachIndexed { idx, device ->
                    writer.ensureSpace(90f)
                    writer.drawSubHeading(
                        "${idx + 1}. [${DeviceCategory.fromRaw(device.category).shortLabel}] ${device.title}"
                    )
                    writer.drawMetaLine(
                        "Kode: ${device.code.ifBlank { "-" }} • Semester: ${device.semester} • ${device.durationJp} JP • Elemen: ${device.element} • Status: ${device.status}"
                    )
                    if (device.objectives.isNotBlank()) {
                        writer.drawWrappedParagraph("Tujuan: ${device.objectives}")
                    }
                    if (device.content.isNotBlank()) {
                        writer.drawWrappedParagraph(device.content)
                    }
                    writer.drawHairline()
                }
            }
            writer.drawSignatureBlock()
            writer.finish()
        }
    }

    fun printJournals(
        context: Context,
        profile: TeacherProfile?,
        journals: List<TeachingJournal>,
        gradeFilterLabel: String
    ) {
        val jobName = "${AppMetadata.APP_NAME} - Jurnal Mengajar"
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPrint(context, jobName) { pdf ->
            val writer = PdfPageWriter(context, pdf, profile, timestamp)
            writer.drawLetterhead()
            writer.drawSectionTitle("JURNAL MENGAJAR HARIAN — $gradeFilterLabel")
            writer.drawKeyValue("Total Entri", "${journals.size} pertemuan")
            writer.addSpace(8f)

            if (journals.isEmpty()) {
                writer.drawWrappedParagraph("Belum ada catatan jurnal mengajar.")
            } else {
                journals.forEachIndexed { idx, j ->
                    writer.ensureSpace(80f)
                    writer.drawSubHeading(
                        "${idx + 1}. ${DateTimeUtil.formatIsoToDisplay(j.dateIso)} — Kelas ${j.classGroup} (Jam ke-${j.lessonPeriod.ifBlank { "-" }})"
                    )
                    writer.drawWrappedParagraph("Materi/TP: ${j.topic}")
                    if (j.activitySummary.isNotBlank()) {
                        writer.drawWrappedParagraph("Kegiatan: ${j.activitySummary}")
                    }
                    if (j.attendanceNotes.isNotBlank()) {
                        writer.drawMetaLine("Ketidakhadiran: ${j.attendanceNotes}")
                    }
                    if (j.reflection.isNotBlank()) {
                        writer.drawMetaLine("Refleksi: ${j.reflection}")
                    }
                    writer.drawHairline()
                }
            }
            writer.drawSignatureBlock()
            writer.finish()
        }
    }

    fun printAssessments(
        context: Context,
        profile: TeacherProfile?,
        records: List<AssessmentRecord>,
        gradeFilterLabel: String
    ) {
        val jobName = "${AppMetadata.APP_NAME} - Rekap Nilai"
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPrint(context, jobName) { pdf ->
            val writer = PdfPageWriter(context, pdf, profile, timestamp)
            writer.drawLetterhead()
            writer.drawSectionTitle("REKAP NILAI & KEHADIRAN SISWA — $gradeFilterLabel")

            if (records.isEmpty()) {
                writer.drawWrappedParagraph("Belum ada data nilai untuk ditampilkan.")
            } else {
                val avg = records.map { it.score }.average()
                writer.drawKeyValue(
                    "Ringkasan",
                    "${records.size} catatan • Rata-rata ${String.format(Locale("id", "ID"), "%.1f", avg)} (${scorePredicate(avg)})"
                )
                writer.addSpace(8f)

                val cols = floatArrayOf(28f, 150f, 64f, 130f, 44f, 91f)
                val headers = listOf("No", "Nama Siswa", "Rombel", "Asesmen / Judul", "Nilai", "Kehadiran")
                writer.drawTableRow(cols, headers, isHeader = true)

                records.forEachIndexed { idx, rec ->
                    writer.ensureSpace(24f, onNewPage = {
                        writer.drawTableRow(cols, headers, isHeader = true)
                    })
                    writer.drawTableRow(
                        cols,
                        listOf(
                            (idx + 1).toString(),
                            rec.studentName.take(26),
                            rec.classGroup,
                            "${rec.assessmentType}: ${rec.title}".take(26),
                            rec.score.toString(),
                            rec.attendanceStatus
                        ),
                        isHeader = false
                    )
                }
            }
            writer.drawSignatureBlock()
            writer.finish()
        }
    }

    fun printEffectiveWeeks(
        context: Context,
        profile: TeacherProfile?,
        ganjil: SemesterCalendarConfig,
        genap: SemesterCalendarConfig
    ) {
        val jobName = "${AppMetadata.APP_NAME} - Pekan Efektif & JP"
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPrint(context, jobName) { pdf ->
            val writer = PdfPageWriter(context, pdf, profile, timestamp)
            writer.drawLetterhead()
            writer.drawSectionTitle("RINCIAN PEKAN EFEKTIF & ALOKASI JAM PELAJARAN (JP)")
            val totalWeeksYear = ganjil.effectiveWeeks + genap.effectiveWeeks
            val totalJpYear = ganjil.effectiveJp + genap.effectiveJp
            writer.drawKeyValue("Total Setahun", "$totalWeeksYear Pekan Efektif  •  $totalJpYear JP")
            writer.addSpace(8f)

            listOf(ganjil, genap).forEach { cfg ->
                writer.ensureSpace(120f)
                writer.drawSubHeading("Semester ${cfg.semester} — ${cfg.effectiveWeeks} Pekan Efektif (${cfg.effectiveJp} JP)")
                writer.drawMetaLine("Total Pekan: ${cfg.totalWeeks}  •  Tidak Efektif: ${cfg.nonEffectiveWeeks}  •  JP/Pekan: ${cfg.jpPerWeek}")
                val cols = floatArrayOf(30f, 367f, 110f)
                writer.drawTableRow(cols, listOf("No", "Kegiatan / Pekan Tidak Efektif", "Jumlah Pekan"), isHeader = true)
                cfg.nonEffectiveItems.forEachIndexed { idx, item ->
                    writer.ensureSpace(22f)
                    writer.drawTableRow(cols, listOf("${idx + 1}", item.label.take(54), "${item.weeks} pekan"), isHeader = false)
                }
                writer.addSpace(10f)
            }
            writer.drawSignatureBlock()
            writer.finish()
        }
    }

    fun printQuestionBank(
        context: Context,
        profile: TeacherProfile?,
        items: List<BankQuestionItem>,
        gradeFilterLabel: String
    ) {
        val jobName = "${AppMetadata.APP_NAME} - Bank Soal & Kisi-Kisi"
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPrint(context, jobName) { pdf ->
            val writer = PdfPageWriter(context, pdf, profile, timestamp)
            writer.drawLetterhead()
            writer.drawSectionTitle("BANK SOAL & KISI-KISI BAHASA INDONESIA — $gradeFilterLabel")
            writer.drawKeyValue("Jumlah Butir", "${items.size} soal tersimpan")
            writer.addSpace(8f)

            if (items.isEmpty()) {
                writer.drawWrappedParagraph("Belum ada soal tersimpan di Bank Soal.")
            } else {
                items.forEachIndexed { idx, q ->
                    writer.ensureSpace(64f)
                    writer.drawSubHeading("${idx + 1}. [Kelas ${q.grade} • ${q.difficultyLabel} • ${q.qualityStatus}] ${q.topic.ifBlank { "Butir Soal" }}")
                    writer.drawWrappedParagraph(q.questionText)
                    if (q.options.isNotEmpty()) {
                        val letters = listOf("A", "B", "C", "D")
                        val optsLine = q.options.mapIndexed { i, o -> "${letters.getOrElse(i) { "-" }}. $o" }.joinToString("   |   ")
                        writer.drawMetaLine(optsLine)
                    }
                    writer.drawMetaLine("Kunci Jawaban: ${q.answerKey}" + if (q.sourceAssessment.isNotBlank()) "  •  Sumber: ${q.sourceAssessment}" else "")
                    writer.drawHairline()
                }
            }
            writer.drawSignatureBlock()
            writer.finish()
        }
    }

    private fun launchPrint(
        context: Context,
        jobName: String,
        render: (PdfDocument) -> Unit
    ) {
        val activity = context.findActivity() ?: context
        val printManager = activity.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return

        val adapter = object : PrintDocumentAdapter() {
            private var pdfDocument: PdfDocument? = null

            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                pdfDocument?.close()
                val pdf = PdfDocument()
                render(pdf)
                pdfDocument = pdf
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(pdf.pages.size)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                val pdf = pdfDocument
                if (pdf == null || cancellationSignal?.isCanceled == true) {
                    callback.onWriteCancelled()
                    return
                }
                try {
                    FileOutputStream(destination.fileDescriptor).use { out ->
                        pdf.writeTo(out)
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.localizedMessage)
                }
            }

            override fun onFinish() {
                pdfDocument?.close()
                pdfDocument = null
            }
        }

        val attrs = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
            .build()
        printManager.print(jobName, adapter, attrs)
    }

    private class PdfPageWriter(
        private val context: Context,
        private val pdf: PdfDocument,
        private val profile: TeacherProfile?,
        private val downloadTimestamp: String
    ) {
        private var pageNumber = 0
        private lateinit var currentPage: PdfDocument.Page
        private lateinit var canvas: Canvas
        private var y = MARGIN_TOP

        private val inkColor = Color.parseColor("#1B365D")
        private val goldColor = Color.parseColor("#9C7A2C")
        private val textColor = Color.parseColor("#1E2430")
        private val mutedColor = Color.parseColor("#5B6472")
        private val borderColor = Color.parseColor("#D6CBB8")
        private val headerBgColor = Color.parseColor("#F1EADE")

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        init {
            startNewPage()
        }

        private fun startNewPage() {
            if (pageNumber > 0) {
                drawMandatoryFooter()
                pdf.finishPage(currentPage)
            }
            pageNumber += 1
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            currentPage = pdf.startPage(pageInfo)
            canvas = currentPage.canvas
            canvas.drawColor(Color.WHITE)
            y = MARGIN_TOP
        }

        private fun drawMandatoryFooter() {
            // Line above footer
            paint.color = borderColor
            paint.strokeWidth = 0.8f
            paint.style = Paint.Style.STROKE
            canvas.drawLine(MARGIN_X, FOOTER_Y - 12f, PAGE_WIDTH - MARGIN_X, FOOTER_Y - 12f, paint)
            paint.style = Paint.Style.FILL

            // Left: NAMA APLIKASI by Ilyas Auliya Alqarany @tahun berjalan
            paint.color = inkColor
            paint.textSize = 8.2f
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            paint.textAlign = Paint.Align.LEFT
            canvas.drawText(AppMetadata.footerCopyrightText(), MARGIN_X, FOOTER_Y, paint)

            // Right: tanggal & waktu cetak/unduh
            paint.color = mutedColor
            paint.textSize = 8.0f
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText("$downloadTimestamp  •  Hal. $pageNumber", PAGE_WIDTH - MARGIN_X, FOOTER_Y, paint)
            paint.textAlign = Paint.Align.LEFT
        }

        fun ensureSpace(needed: Float, onNewPage: (() -> Unit)? = null) {
            if (y + needed > CONTENT_BOTTOM) {
                startNewPage()
                onNewPage?.invoke()
            }
        }

        fun addSpace(amount: Float) {
            y += amount
        }

        fun drawLetterhead() {
            val school = profile?.schoolName?.takeIf { it.isNotBlank() } ?: "SMP Negeri / Swasta (Atur di Menu Lainnya)"
            val npsn = profile?.schoolNpsn?.takeIf { it.isNotBlank() }?.let { "NPSN: $it" } ?: ""
            val address = profile?.schoolAddress?.takeIf { it.isNotBlank() } ?: "Alamat Sekolah"
            val year = profile?.academicYear?.takeIf { it.isNotBlank() } ?: "2026/2027"
            val semester = profile?.semester?.takeIf { it.isNotBlank() } ?: "Genap"

            val logoLeft = SchoolLogoStore.loadLogoBitmap(context, isLeft = true)
            val logoRight = SchoolLogoStore.loadLogoBitmap(context, isLeft = false)
            val logoSize = 42f
            logoLeft?.let { bmp ->
                canvas.drawBitmap(bmp, null, RectF(MARGIN_X, y - 2f, MARGIN_X + logoSize, y - 2f + logoSize), paint)
                bmp.recycle()
            }
            logoRight?.let { bmp ->
                val rightX = PAGE_WIDTH - MARGIN_X - logoSize
                canvas.drawBitmap(bmp, null, RectF(rightX, y - 2f, rightX + logoSize, y - 2f + logoSize), paint)
                bmp.recycle()
            }

            paint.color = inkColor
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            paint.textSize = 15f
            canvas.drawText(school.uppercase(Locale("id", "ID")), PAGE_WIDTH / 2f, y + 12f, paint)
            y += 20f

            paint.color = mutedColor
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            paint.textSize = 9f
            val subLine = if (npsn.isNotEmpty()) "$address  •  $npsn" else address
            canvas.drawText(subLine, PAGE_WIDTH / 2f, y + 8f, paint)
            y += 14f
            canvas.drawText("Mata Pelajaran: Bahasa Indonesia (Kurikulum Merdeka)  •  Semester $semester TA $year", PAGE_WIDTH / 2f, y + 8f, paint)
            y += 16f

            // Double academic rule
            paint.color = inkColor
            paint.strokeWidth = 2f
            canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, paint)
            paint.color = goldColor
            paint.strokeWidth = 0.8f
            canvas.drawLine(MARGIN_X, y + 3f, PAGE_WIDTH - MARGIN_X, y + 3f, paint)
            paint.textAlign = Paint.Align.LEFT
            y += 20f
        }

        fun drawSectionTitle(title: String) {
            ensureSpace(32f)
            paint.color = headerBgColor
            paint.style = Paint.Style.FILL
            canvas.drawRect(MARGIN_X, y - 4f, PAGE_WIDTH - MARGIN_X, y + 20f, paint)
            paint.color = inkColor
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            paint.textSize = 10.5f
            canvas.drawText(title, MARGIN_X + 8f, y + 12f, paint)
            y += 32f
        }

        fun drawSubHeading(text: String) {
            ensureSpace(22f)
            paint.color = inkColor
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            paint.textSize = 10.2f
            canvas.drawText(text, MARGIN_X, y + 10f, paint)
            y += 16f
        }

        fun drawMetaLine(text: String) {
            paint.color = mutedColor
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
            paint.textSize = 8.8f
            wrapText(text, CONTENT_WIDTH).forEach { line ->
                ensureSpace(14f)
                canvas.drawText(line, MARGIN_X, y + 9f, paint)
                y += 12f
            }
            y += 2f
        }

        fun drawKeyValue(label: String, value: String) {
            val labelWidth = 148f
            paint.textSize = 9.5f
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            val lines = wrapText(value, CONTENT_WIDTH - labelWidth)
            ensureSpace((lines.size * 13f) + 4f)
            paint.color = mutedColor
            canvas.drawText(label, MARGIN_X, y + 9f, paint)
            paint.color = textColor
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            lines.forEachIndexed { idx, line ->
                val prefix = if (idx == 0) ": " else "  "
                canvas.drawText("$prefix$line", MARGIN_X + labelWidth, y + 9f, paint)
                y += 13f
            }
            y += 2f
        }

        fun drawWrappedParagraph(text: String) {
            paint.color = textColor
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            paint.textSize = 9.5f
            text.split("\n").forEach { rawLine ->
                if (rawLine.isBlank()) {
                    y += 6f
                } else {
                    wrapText(rawLine, CONTENT_WIDTH).forEach { line ->
                        ensureSpace(14f)
                        canvas.drawText(line, MARGIN_X, y + 9f, paint)
                        y += 13f
                    }
                }
            }
            y += 4f
        }

        fun drawTableRow(cols: FloatArray, values: List<String>, isHeader: Boolean) {
            val rowHeight = if (isHeader) 22f else 19f
            var x = MARGIN_X
            if (isHeader) {
                paint.color = inkColor
                paint.style = Paint.Style.FILL
                canvas.drawRect(MARGIN_X, y, MARGIN_X + cols.sum(), y + rowHeight, paint)
            } else {
                paint.color = borderColor
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 0.6f
                canvas.drawRect(MARGIN_X, y, MARGIN_X + cols.sum(), y + rowHeight, paint)
                paint.style = Paint.Style.FILL
            }
            paint.textSize = if (isHeader) 8.5f else 8.3f
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, if (isHeader) Typeface.BOLD else Typeface.NORMAL)
            paint.color = if (isHeader) Color.WHITE else textColor
            values.forEachIndexed { idx, cell ->
                canvas.drawText(cell, x + 5f, y + (if (isHeader) 14f else 12.5f), paint)
                x += cols[idx]
            }
            y += rowHeight
        }

        fun drawHairline() {
            ensureSpace(14f)
            paint.color = borderColor
            paint.strokeWidth = 0.7f
            canvas.drawLine(MARGIN_X, y + 4f, PAGE_WIDTH - MARGIN_X, y + 4f, paint)
            y += 12f
        }

        fun drawSignatureBlock() {
            ensureSpace(105f)
            y += 18f
            val leftX = MARGIN_X + 12f
            val rightX = PAGE_WIDTH - MARGIN_X - 190f
            val city = profile?.cityName?.takeIf { it.isNotBlank() } ?: "Kota"
            val teacher = profile?.teacherName?.takeIf { it.isNotBlank() } ?: "..........................."
            val teacherNip = profile?.teacherNip?.takeIf { it.isNotBlank() } ?: "..........................."
            val principal = profile?.principalName?.takeIf { it.isNotBlank() } ?: "..........................."
            val principalNip = profile?.principalNip?.takeIf { it.isNotBlank() } ?: "..........................."

            paint.color = textColor
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            paint.textSize = 9.2f

            canvas.drawText("Mengetahui,", leftX, y, paint)
            canvas.drawText("$city, ${DateTimeUtil.todayDisplayLong()}", rightX, y, paint)
            y += 13f
            canvas.drawText("Kepala Sekolah", leftX, y, paint)
            canvas.drawText("Guru Bahasa Indonesia", rightX, y, paint)
            y += 50f

            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            canvas.drawText(principal, leftX, y, paint)
            canvas.drawText(teacher, rightX, y, paint)
            y += 12f
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            paint.color = mutedColor
            paint.textSize = 8.4f
            canvas.drawText("NIP. $principalNip", leftX, y, paint)
            canvas.drawText("NIP. $teacherNip", rightX, y, paint)
            y += 12f
        }

        fun finish() {
            drawMandatoryFooter()
            pdf.finishPage(currentPage)
        }

        private fun wrapText(text: String, maxWidth: Float): List<String> {
            val words = text.split(" ")
            val result = mutableListOf<String>()
            var currentLine = ""
            for (word in words) {
                val candidate = if (currentLine.isEmpty()) word else "$currentLine $word"
                if (paint.measureText(candidate) <= maxWidth) {
                    currentLine = candidate
                } else {
                    if (currentLine.isNotEmpty()) result.add(currentLine)
                    currentLine = word
                }
            }
            if (currentLine.isNotEmpty()) result.add(currentLine)
            return if (result.isEmpty()) listOf("") else result
        }
    }
}
