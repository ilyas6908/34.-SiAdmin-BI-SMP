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
import com.example.core.AcademicCalendarStore
import com.example.core.AppMetadata
import com.example.core.BankQuestionItem
import com.example.core.DateTimeUtil
import com.example.core.ExamAnalysisCalculator
import com.example.core.ExamAnalysisStore
import com.example.core.GraduateDimension
import com.example.core.GraduateObservationRecord
import com.example.core.GraduateProfileStore
import com.example.core.MasteryLevel
import com.example.data.AssessmentRecord
import com.example.data.DeviceCategory
import com.example.data.TeacherProfile
import com.example.data.TeachingDevice
import com.example.data.TeachingJournal
import com.example.data.findActivity
import com.example.data.scorePredicate
import java.io.FileOutputStream
import java.util.Locale
import kotlin.random.Random

/**
 * Mesin cetak PDF A4 terpadu untuk:
 * 1. Pengacakan Paket Soal (Paket A & Paket B) + Lembar LJK Kosong + Kunci Guru
 * 2. Portofolio 8 Dimensi Profil Lulusan (Kemendikdasmen)
 * 3. Bundel Supervisi Kepala Sekolah (1 Klik: Cover, Identitas, JP, Perangkat, Jurnal, Nilai, Analisis & 8 Dimensi)
 * Seluruh halaman wajib mematuhi footer kiri-kanan PAKETAPLIKASI.MD.
 */
object SupervisionAndExamPdfExporter {

    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val MX = 40f
    private const val CW = PAGE_W - MX * 2
    private const val CONTENT_BOTTOM = PAGE_H - 50f

    private val InkBlue = Color.parseColor("#1B365D")
    private val InkDeep = Color.parseColor("#12243F")
    private val Gold = Color.parseColor("#9C7A2C")
    private val CreamHeader = Color.parseColor("#F1EADE")
    private val TextDark = Color.parseColor("#1E2430")
    private val Muted = Color.parseColor("#5B6472")
    private val Border = Color.parseColor("#D6CBB8")
    private val ReadyBg = Color.parseColor("#DFF3EA")
    private val ReadyFg = Color.parseColor("#1E6F50")

    private data class ShuffledQuestion(
        val stem: String,
        val topic: String,
        val options: List<String>,
        val correctLetter: String
    )

    fun printRandomizedExamPackages(
        context: Context,
        profile: TeacherProfile?,
        items: List<BankQuestionItem>,
        examTitle: String
    ) {
        if (items.isEmpty()) return
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        val jobName = "${AppMetadata.APP_NAME} - Paket Soal A dan B"

        val pkgA = shufflePackage(items, seed = System.currentTimeMillis())
        val pkgB = shufflePackage(items, seed = System.currentTimeMillis() + 7919L)

        launchPdf(context, jobName) { pdf ->
            val w = PageHelper(context, pdf, profile, timestamp)

            // Paket A
            renderExamPackage(w, "PAKET A", examTitle, pkgA)
            // Paket B
            w.newPage()
            renderExamPackage(w, "PAKET B", examTitle, pkgB)
            // Blank LJK Sheet
            w.newPage()
            renderBlankLjk(w, examTitle, items.size)
            // Answer Key Page (Teacher Copy)
            w.newPage()
            w.drawLetterhead()
            w.drawBanner("KUNCI JAWABAN PAKET A & PAKET B (PEGANGAN GURU)")
            w.drawParagraph("Asesmen: $examTitle  •  Jumlah Butir: ${items.size}")
            w.addSpace(8f)
            val cols = floatArrayOf(40f, 110f, 110f, 255f)
            w.drawTableRow(cols, listOf("No", "Kunci Paket A", "Kunci Paket B", "Catatan"), isHeader = true)
            for (i in 0 until items.size) {
                w.ensureSpace(20f)
                w.drawTableRow(
                    cols,
                    listOf("${i + 1}", pkgA[i].correctLetter, pkgB[i].correctLetter, pkgA[i].topic.take(36)),
                    isHeader = false
                )
            }
            w.drawSignature()
            w.finish()
        }
    }

    private fun shufflePackage(items: List<BankQuestionItem>, seed: Long): List<ShuffledQuestion> {
        val rng = Random(seed)
        val letters = listOf("A", "B", "C", "D")
        return items.shuffled(rng).map { q ->
            val origOpts = if (q.options.size >= 4) q.options.take(4) else listOf("Opsi A", "Opsi B", "Opsi C", "Opsi D")
            val origIdx = letters.indexOf(q.answerKey.uppercase(Locale.ROOT)).coerceIn(0, 3)
            val tagged = origOpts.mapIndexed { idx, txt -> txt to (idx == origIdx) }.shuffled(rng)
            val newCorrectIdx = tagged.indexOfFirst { it.second }.coerceAtLeast(0)
            ShuffledQuestion(
                stem = q.questionText,
                topic = q.topic,
                options = tagged.map { it.first },
                correctLetter = letters[newCorrectIdx]
            )
        }
    }

    private fun renderExamPackage(w: PageHelper, packageLabel: String, title: String, questions: List<ShuffledQuestion>) {
        w.drawLetterhead()
        w.drawBanner("LEMBAR SOAL ASESMEN BAHASA INDONESIA — $packageLabel")
        w.drawParagraph("$title   |   Nama: ..............................   Kelas: ..........   No: ......")
        w.addSpace(6f)
        val letters = listOf("A", "B", "C", "D")
        questions.forEachIndexed { idx, sq ->
            w.ensureSpace(64f)
            w.drawSubHeading("${idx + 1}. ${sq.stem}")
            sq.options.forEachIndexed { oi, opt ->
                w.drawParagraph("    ${letters[oi]}. $opt")
            }
            w.addSpace(4f)
        }
    }

    private fun renderBlankLjk(w: PageHelper, title: String, count: Int) {
        w.drawLetterhead()
        w.drawBanner("LEMBAR JAWABAN PILIHAN GANDA (LJK)")
        w.drawParagraph("Asesmen: $title")
        w.drawParagraph("Nama: ........................................   Kelas: ...........   Paket: [ ] A   [ ] B")
        w.addSpace(10f)
        val letters = listOf("A", "B", "C", "D")
        var xBase = MX
        val rowHeight = 20f
        val startY = w.currentY
        val perCol = 15
        for (i in 0 until count.coerceAtMost(45)) {
            val col = i / perCol
            val row = i % perCol
            xBase = MX + col * 172f
            val y = startY + row * rowHeight
            w.drawLjkBubbleRow(xBase, y, i + 1, letters)
        }
        w.advanceTo(startY + minOf(count, perCol) * rowHeight + 24f)
        w.drawParagraph("Petunjuk: Silang (X) atau hitamkan bulatan jawaban yang paling tepat dengan pulpen/pensil 2B.")
    }

    fun printGraduateProfilePortfolio(
        context: Context,
        profile: TeacherProfile?,
        records: List<GraduateObservationRecord>
    ) {
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        val jobName = "${AppMetadata.APP_NAME} - Portofolio 8 Dimensi Lulusan"
        launchPdf(context, jobName) { pdf ->
            val w = PageHelper(context, pdf, profile, timestamp)
            w.drawLetterhead()
            w.drawBanner("PORTOFOLIO & OBSERVASI 8 DIMENSI PROFIL LULUSAN (KEMENDIKDASMEN)")
            w.drawParagraph("Total Catatan Observasi: ${records.size}  •  Skala: BB (Belum Berkembang), MB (Mulai Berkembang), BSH (Berkembang Sesuai Harapan), SB (Sangat Berkembang)")
            w.addSpace(8f)

            if (records.isEmpty()) {
                w.drawParagraph("Belum ada catatan observasi 8 Dimensi Profil Lulusan.")
            } else {
                records.forEachIndexed { idx, rec ->
                    val hasPhoto = rec.photoFileName.isNotBlank()
                    w.ensureSpace(if (hasPhoto) 108f else 56f)
                    val dim = GraduateDimension.fromRaw(rec.dimension)
                    val lvl = MasteryLevel.fromRaw(rec.level)
                    w.drawSubHeading("${idx + 1}. ${rec.studentName} (${rec.classGroup}) — ${dim.label}")
                    w.drawParagraph("Capaian: ${lvl.code} (${lvl.label})  •  Tanggal: ${rec.dateDisplay}")
                    if (rec.note.isNotBlank()) w.drawParagraph("Catatan: ${rec.note}")
                    if (hasPhoto) {
                        GraduateProfileStore.loadPhoto(context, rec.photoFileName)?.let { bmp ->
                            w.drawBitmapInline(bmp, width = 96f, height = 64f)
                            bmp.recycle()
                        }
                    }
                    w.drawHairline()
                }
            }
            w.drawSignature()
            w.finish()
        }
    }

    fun printSupervisionBundle(
        context: Context,
        profile: TeacherProfile?,
        devices: List<TeachingDevice>,
        journals: List<TeachingJournal>,
        assessments: List<AssessmentRecord>
    ) {
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        val jobName = "${AppMetadata.APP_NAME} - Bundel Supervisi Kepsek"
        val ganjil = AcademicCalendarStore.load(context, "Ganjil")
        val genap = AcademicCalendarStore.load(context, "Genap")
        val examSession = ExamAnalysisStore.getOrCreateActiveSession(context, profile)
        val examSummary = ExamAnalysisCalculator.compute(examSession)
        val graduateObs = GraduateProfileStore.loadAll(context)

        launchPdf(context, jobName) { pdf ->
            val w = PageHelper(context, pdf, profile, timestamp)

            // 1. Cover Page
            w.drawCoverPage(profile)

            // 2. Identitas & Daftar Isi
            w.newPage()
            w.drawLetterhead()
            w.drawBanner("DAFTAR ISI & RINGKASAN EKSEKUTIF SUPERVISI")
            val items = listOf(
                "1. Sampul Berkas Administrasi & Supervisi Guru",
                "2. Rincian Kalender Pendidikan & Pekan Efektif / JP (${ganjil.effectiveWeeks + genap.effectiveWeeks} Pekan • ${ganjil.effectiveJp + genap.effectiveJp} JP/tahun)",
                "3. Rekapitulasi Perangkat Ajar Kelas 7, 8 & 9 (${devices.size} dokumen)",
                "4. Ringkasan Jurnal Mengajar Harian (${journals.size} pertemuan)",
                "5. Rekapitulasi Nilai & Kehadiran Siswa (${assessments.size} catatan)",
                "6. Ringkasan Analisis Butir Soal PG, Remedial & Pengayaan (${examSummary.studentCount} siswa diuji)",
                "7. Portofolio 8 Dimensi Profil Lulusan Kemendikdasmen (${graduateObs.size} observasi)"
            )
            items.forEach { w.drawParagraph(it) }
            w.addSpace(10f)
            w.drawSignature()

            // 3. Pekan Efektif
            w.newPage()
            w.drawLetterhead()
            w.drawBanner("RINCIAN PEKAN EFEKTIF & JAM PELAJARAN (JP)")
            listOf(ganjil, genap).forEach { cfg ->
                w.ensureSpace(90f)
                w.drawSubHeading("Semester ${cfg.semester}: ${cfg.effectiveWeeks} Pekan Efektif (${cfg.effectiveJp} JP)")
                val cols = floatArrayOf(30f, 375f, 110f)
                w.drawTableRow(cols, listOf("No", "Uraian Pekan Tidak Efektif", "Jumlah"), isHeader = true)
                cfg.nonEffectiveItems.forEachIndexed { i, it ->
                    w.ensureSpace(20f)
                    w.drawTableRow(cols, listOf("${i + 1}", it.label.take(52), "${it.weeks} pekan"), isHeader = false)
                }
                w.addSpace(8f)
            }

            // 4. Perangkat Ajar
            w.newPage()
            w.drawLetterhead()
            w.drawBanner("REKAP PERANGKAT AJAR KURIKULUM MERDEKA (KELAS 7–9)")
            if (devices.isEmpty()) {
                w.drawParagraph("Belum ada perangkat ajar terdaftar.")
            } else {
                val cols = floatArrayOf(28f, 44f, 82f, 255f, 42f, 64f)
                w.drawTableRow(cols, listOf("No", "Kls", "Kategori", "Judul Perangkat", "JP", "Status"), isHeader = true)
                devices.forEachIndexed { i, d ->
                    w.ensureSpace(20f)
                    w.drawTableRow(
                        cols,
                        listOf("${i + 1}", "${d.grade}", DeviceCategory.fromRaw(d.category).shortLabel, d.title.take(36), "${d.durationJp}", d.status),
                        isHeader = false
                    )
                }
            }

            // 5. Jurnal Mengajar
            w.newPage()
            w.drawLetterhead()
            w.drawBanner("RINGKASAN JURNAL MENGAJAR HARIAN")
            if (journals.isEmpty()) {
                w.drawParagraph("Belum ada catatan jurnal mengajar.")
            } else {
                val cols = floatArrayOf(28f, 76f, 52f, 230f, 129f)
                w.drawTableRow(cols, listOf("No", "Tanggal", "Rombel", "Materi / TP", "Refleksi"), isHeader = true)
                journals.take(40).forEachIndexed { i, j ->
                    w.ensureSpace(20f)
                    w.drawTableRow(
                        cols,
                        listOf("${i + 1}", DateTimeUtil.formatIsoToDisplay(j.dateIso), j.classGroup, j.topic.take(34), j.reflection.take(20)),
                        isHeader = false
                    )
                }
            }

            // 6. Rekap Nilai & Kehadiran
            w.newPage()
            w.drawLetterhead()
            w.drawBanner("REKAP NILAI, ANALISIS SOAL & 8 DIMENSI LULUSAN")
            if (assessments.isNotEmpty()) {
                val avg = assessments.map { it.score }.average()
                w.drawSubHeading("Rata-Rata Nilai Keseluruhan: ${String.format(Locale("id", "ID"), "%.1f", avg)} (${scorePredicate(avg)})")
                val cols = floatArrayOf(28f, 150f, 56f, 155f, 44f, 82f)
                w.drawTableRow(cols, listOf("No", "Nama Siswa", "Rombel", "Asesmen", "Nilai", "Kehadiran"), isHeader = true)
                assessments.take(25).forEachIndexed { i, a ->
                    w.ensureSpace(20f)
                    w.drawTableRow(cols, listOf("${i + 1}", a.studentName.take(24), a.classGroup, a.title.take(24), "${a.score}", a.attendanceStatus), isHeader = false)
                }
            } else {
                w.drawParagraph("Belum ada catatan nilai siswa.")
            }
            w.addSpace(10f)
            w.drawSubHeading("Ringkasan Analisis Soal Aktif: ${examSession.assessmentTitle}")
            w.drawParagraph(
                "Siswa Diuji: ${examSummary.studentCount}  •  Ketuntasan Klasikal: ${String.format(Locale("id", "ID"), "%.1f%%", examSummary.classicalMasteryPercent)}  •  " +
                    "Tuntas: ${examSummary.tuntasCount}  •  Remedial: ${examSummary.remedialCount}  •  Pengayaan: ${examSummary.pengayaanCount}"
            )
            w.addSpace(8f)
            w.drawSubHeading("Ringkasan Observasi 8 Dimensi Profil Lulusan (${graduateObs.size} catatan)")
            val countsByDim = graduateObs.groupingBy { GraduateDimension.fromRaw(it.dimension).shortLabel }.eachCount()
            if (countsByDim.isEmpty()) {
                w.drawParagraph("Belum ada observasi 8 Dimensi Profil Lulusan.")
            } else {
                w.drawParagraph(countsByDim.entries.joinToString("  •  ") { "${it.key}: ${it.value}" })
            }
            w.drawSignature()
            w.finish()
        }
    }

    private fun launchPdf(context: Context, jobName: String, render: (PdfDocument) -> Unit) {
        val activity = context.findActivity() ?: context
        val pm = activity.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
            private var pdf: PdfDocument? = null
            override fun onLayout(
                oldAttributes: PrintAttributes?, newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?, callback: LayoutResultCallback, extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) { callback.onLayoutCancelled(); return }
                pdf?.close()
                val doc = PdfDocument()
                render(doc)
                pdf = doc
                callback.onLayoutFinished(
                    PrintDocumentInfo.Builder("$jobName.pdf")
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(doc.pages.size)
                        .build(),
                    true
                )
            }
            override fun onWrite(
                pages: Array<out PageRange>?, destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?, callback: WriteResultCallback
            ) {
                val doc = pdf
                if (doc == null || cancellationSignal?.isCanceled == true) { callback.onWriteCancelled(); return }
                try {
                    FileOutputStream(destination.fileDescriptor).use { doc.writeTo(it) }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.localizedMessage)
                }
            }
            override fun onFinish() { pdf?.close(); pdf = null }
        }
        pm.print(
            jobName, adapter,
            PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).setColorMode(PrintAttributes.COLOR_MODE_COLOR).build()
        )
    }

    private class PageHelper(
        private val context: Context,
        private val pdf: PdfDocument,
        private val profile: TeacherProfile?,
        private val timestamp: String
    ) {
        private var pageNo = 0
        private lateinit var page: PdfDocument.Page
        private lateinit var canvas: Canvas
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        var currentY = 42f
            private set

        init { startPage() }

        private fun startPage() {
            if (pageNo > 0) {
                drawMandatoryFooter()
                pdf.finishPage(page)
            }
            pageNo += 1
            page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNo).create())
            canvas = page.canvas
            canvas.drawColor(Color.WHITE)
            currentY = 40f
        }

        fun newPage() { startPage() }
        fun addSpace(amount: Float) { currentY += amount }
        fun advanceTo(y: Float) { currentY = y }
        fun ensureSpace(needed: Float) { if (currentY + needed > CONTENT_BOTTOM) startPage() }

        fun drawCoverPage(profile: TeacherProfile?) {
            // Academic cover frame
            paint.color = InkDeep
            paint.style = Paint.Style.FILL
            canvas.drawRect(0f, 0f, PAGE_W.toFloat(), 260f, paint)
            paint.color = Gold
            canvas.drawRect(0f, 260f, PAGE_W.toFloat(), 266f, paint)

            SchoolLogoStore.loadLogoBitmap(context, isLeft = true)?.let { bmp ->
                canvas.drawBitmap(bmp, null, RectF(MX, 40f, MX + 58f, 98f), paint)
                bmp.recycle()
            }
            SchoolLogoStore.loadLogoBitmap(context, isLeft = false)?.let { bmp ->
                canvas.drawBitmap(bmp, null, RectF(PAGE_W - MX - 58f, 40f, PAGE_W - MX, 98f), paint)
                bmp.recycle()
            }

            paint.color = Color.WHITE
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            paint.textSize = 22f
            canvas.drawText("BERKAS ADMINISTRASI &", PAGE_W / 2f, 146f, paint)
            canvas.drawText("SUPERVISI GURU", PAGE_W / 2f, 176f, paint)
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            paint.textSize = 12f
            paint.color = Color.parseColor("#F6EBD0")
            canvas.drawText("BAHASA INDONESIA SMP • KURIKULUM MERDEKA (FASE D)", PAGE_W / 2f, 214f, paint)

            paint.color = InkBlue
            paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            paint.textSize = 18f
            canvas.drawText((profile?.schoolName?.ifBlank { "SMP NEGERI / SWASTA" } ?: "SMP NEGERI / SWASTA").uppercase(Locale("id", "ID")), PAGE_W / 2f, 360f, paint)

            paint.color = Muted
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            paint.textSize = 11f
            canvas.drawText("Tahun Pelajaran ${profile?.academicYear?.ifBlank { "2026/2027" } ?: "2026/2027"}  •  Semester ${profile?.semester?.ifBlank { "Genap" } ?: "Genap"}", PAGE_W / 2f, 386f, paint)

            val boxTop = 460f
            paint.color = CreamHeader
            canvas.drawRoundRect(RectF(80f, boxTop, PAGE_W - 80f, boxTop + 140f), 14f, 14f, paint)
            paint.color = TextDark
            paint.textSize = 11f
            canvas.drawText("Disusun Oleh:", PAGE_W / 2f, boxTop + 32f, paint)
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            paint.textSize = 14f
            paint.color = InkBlue
            canvas.drawText(profile?.teacherName?.ifBlank { "Guru Bahasa Indonesia" } ?: "Guru Bahasa Indonesia", PAGE_W / 2f, boxTop + 56f, paint)
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            paint.textSize = 10f
            paint.color = Muted
            canvas.drawText("NIP. ${profile?.teacherNip?.ifBlank { "-" } ?: "-"}", PAGE_W / 2f, boxTop + 74f, paint)
            canvas.drawText("Mengetahui Kepala Sekolah: ${profile?.principalName?.ifBlank { "-" } ?: "-"}", PAGE_W / 2f, boxTop + 106f, paint)
            canvas.drawText("NIP. ${profile?.principalNip?.ifBlank { "-" } ?: "-"}", PAGE_W / 2f, boxTop + 122f, paint)
            paint.textAlign = Paint.Align.LEFT
        }

        fun drawLetterhead() {
            val school = profile?.schoolName?.takeIf { it.isNotBlank() } ?: "SMP Negeri / Swasta"
            val npsn = profile?.schoolNpsn?.takeIf { it.isNotBlank() }?.let { " • NPSN: $it" }.orEmpty()
            val addr = profile?.schoolAddress?.takeIf { it.isNotBlank() } ?: "Alamat Sekolah"
            SchoolLogoStore.loadLogoBitmap(context, isLeft = true)?.let { bmp ->
                canvas.drawBitmap(bmp, null, RectF(MX, currentY, MX + 38f, currentY + 38f), paint)
                bmp.recycle()
            }
            SchoolLogoStore.loadLogoBitmap(context, isLeft = false)?.let { bmp ->
                canvas.drawBitmap(bmp, null, RectF(PAGE_W - MX - 38f, currentY, PAGE_W - MX, currentY + 38f), paint)
                bmp.recycle()
            }
            paint.color = InkBlue; paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD); paint.textSize = 13.5f
            canvas.drawText(school.uppercase(Locale("id", "ID")), PAGE_W / 2f, currentY + 13f, paint)
            paint.color = Muted; paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL); paint.textSize = 8.4f
            canvas.drawText("$addr$npsn", PAGE_W / 2f, currentY + 26f, paint)
            currentY += 42f
            paint.color = InkBlue; paint.strokeWidth = 1.6f; canvas.drawLine(MX, currentY, PAGE_W - MX, currentY, paint)
            paint.color = Gold; paint.strokeWidth = 0.8f; canvas.drawLine(MX, currentY + 2.5f, PAGE_W - MX, currentY + 2.5f, paint)
            paint.textAlign = Paint.Align.LEFT
            currentY += 12f
        }

        fun drawBanner(text: String) {
            ensureSpace(28f)
            paint.color = InkBlue; paint.style = Paint.Style.FILL
            canvas.drawRect(MX, currentY, PAGE_W - MX, currentY + 22f, paint)
            paint.color = Color.WHITE; paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD); paint.textSize = 9.0f
            canvas.drawText(text, MX + 8f, currentY + 14.5f, paint)
            currentY += 30f
        }

        fun drawSubHeading(text: String) {
            ensureSpace(18f)
            paint.color = InkBlue; paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD); paint.textSize = 9.4f
            canvas.drawText(text, MX, currentY + 10f, paint)
            currentY += 14f
        }

        fun drawParagraph(text: String) {
            paint.color = TextDark; paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL); paint.textSize = 8.6f
            wrap(text, CW).forEach { line ->
                ensureSpace(13f)
                canvas.drawText(line, MX, currentY + 9f, paint)
                currentY += 12f
            }
        }

        fun drawBitmapInline(bmp: android.graphics.Bitmap, width: Float, height: Float) {
            ensureSpace(height + 8f)
            canvas.drawBitmap(bmp, null, RectF(MX, currentY + 2f, MX + width, currentY + 2f + height), paint)
            currentY += height + 8f
        }

        fun drawHairline() {
            ensureSpace(10f)
            paint.color = Border; paint.strokeWidth = 0.6f
            canvas.drawLine(MX, currentY + 3f, PAGE_W - MX, currentY + 3f, paint)
            currentY += 9f
        }

        fun drawTableRow(cols: FloatArray, vals: List<String>, isHeader: Boolean) {
            val h = if (isHeader) 20f else 18f
            var x = MX
            paint.color = if (isHeader) InkBlue else Color.WHITE
            paint.style = Paint.Style.FILL
            canvas.drawRect(MX, currentY, MX + cols.sum(), currentY + h, paint)
            paint.color = Border; paint.style = Paint.Style.STROKE; paint.strokeWidth = 0.6f
            canvas.drawRect(MX, currentY, MX + cols.sum(), currentY + h, paint)
            paint.style = Paint.Style.FILL
            paint.color = if (isHeader) Color.WHITE else TextDark
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, if (isHeader) Typeface.BOLD else Typeface.NORMAL)
            paint.textSize = 7.6f
            vals.forEachIndexed { idx, v ->
                canvas.drawText(v, x + 4f, currentY + 12.5f, paint)
                x += cols[idx]
            }
            currentY += h
        }

        fun drawLjkBubbleRow(x: Float, y: Float, num: Int, letters: List<String>) {
            paint.color = TextDark; paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD); paint.textSize = 8.4f
            canvas.drawText(String.format(Locale.US, "%2d.", num), x, y + 10f, paint)
            paint.strokeWidth = 0.8f
            letters.forEachIndexed { idx, ch ->
                val cx = x + 30f + idx * 28f
                val cy = y + 7f
                paint.style = Paint.Style.STROKE; paint.color = InkBlue
                canvas.drawCircle(cx, cy, 7f, paint)
                paint.style = Paint.Style.FILL; paint.textAlign = Paint.Align.CENTER; paint.textSize = 7f
                canvas.drawText(ch, cx, cy + 2.5f, paint)
            }
            paint.textAlign = Paint.Align.LEFT
        }

        fun drawSignature() {
            ensureSpace(92f)
            currentY += 16f
            val lx = MX + 10f
            val rx = PAGE_W - MX - 180f
            val city = profile?.cityName?.takeIf { it.isNotBlank() } ?: "Kota"
            paint.color = TextDark; paint.textSize = 8.6f; paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            canvas.drawText("Mengetahui,", lx, currentY, paint)
            canvas.drawText("$city, ${DateTimeUtil.todayDisplayLong()}", rx, currentY, paint)
            canvas.drawText("Kepala Sekolah", lx, currentY + 12f, paint)
            canvas.drawText("Guru Bahasa Indonesia", rx, currentY + 12f, paint)
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            canvas.drawText(profile?.principalName?.ifBlank { "..........................." } ?: "...........................", lx, currentY + 58f, paint)
            canvas.drawText(profile?.teacherName?.ifBlank { "..........................." } ?: "...........................", rx, currentY + 58f, paint)
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL); paint.color = Muted; paint.textSize = 7.8f
            canvas.drawText("NIP. ${profile?.principalNip?.ifBlank { "-" } ?: "-"}", lx, currentY + 70f, paint)
            canvas.drawText("NIP. ${profile?.teacherNip?.ifBlank { "-" } ?: "-"}", rx, currentY + 70f, paint)
        }

        private fun drawMandatoryFooter() {
            val fy = PAGE_H - 22f
            paint.color = Border; paint.strokeWidth = 0.7f; paint.style = Paint.Style.STROKE
            canvas.drawLine(MX, fy - 10f, PAGE_W - MX, fy - 10f, paint)
            paint.style = Paint.Style.FILL
            paint.color = InkBlue; paint.textSize = 7.8f
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            paint.textAlign = Paint.Align.LEFT
            canvas.drawText(AppMetadata.footerCopyrightText(), MX, fy, paint)
            paint.color = Muted; paint.textSize = 7.6f
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText("$timestamp  •  Hal. $pageNo", PAGE_W - MX, fy, paint)
            paint.textAlign = Paint.Align.LEFT
        }

        fun finish() {
            drawMandatoryFooter()
            pdf.finishPage(page)
        }

        private fun wrap(text: String, maxW: Float): List<String> {
            val words = text.split(" ")
            val out = mutableListOf<String>()
            var cur = ""
            for (w in words) {
                val next = if (cur.isEmpty()) w else "$cur $w"
                if (paint.measureText(next) <= maxW) cur = next
                else { if (cur.isNotEmpty()) out.add(cur); cur = w }
            }
            if (cur.isNotEmpty()) out.add(cur)
            return if (out.isEmpty()) listOf("") else out
        }
    }
}
