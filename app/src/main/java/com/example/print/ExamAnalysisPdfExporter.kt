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
import com.example.core.ComputedExamSummary
import com.example.core.DateTimeUtil
import com.example.core.ExamAnalysisCalculator
import com.example.core.ExamAnalysisSession
import com.example.data.TeacherProfile
import com.example.data.findActivity
import java.io.FileOutputStream
import java.util.Locale

/**
 * Mesin cetak PDF resmi 4 bagian (5+ halaman A4) sesuai format Analisis Butir Soal,
 * Remedial & Pengayaan Kurikulum Merdeka:
 * 1. Halaman 1 (Portrait) : 1_IDENTITAS & Ringkasan Hasil Kelas Otomatis
 * 2. Halaman 2+ (Landscape): 2_ANALISIS_PG (matriks jawaban + Kunci + Indeks Kesukaran P + Rekomendasi)
 * 3. Halaman N-1 (Portrait): 3_PROGRAM_REMEDIAL (Nilai Akhir = MAX(Awal, Remedial))
 * 4. Halaman N (Portrait)  : 4_PROGRAM_PENGAYAAN
 * Setiap halaman memuat footer wajib PAKETAPLIKASI.MD kiri-kanan murni.
 */
object ExamAnalysisPdfExporter {

    private const val PORTRAIT_W = 595
    private const val PORTRAIT_H = 842
    private const val LANDSCAPE_W = 842
    private const val LANDSCAPE_H = 595

    private val InkBlue = Color.parseColor("#1B365D")
    private val InkBlueDeep = Color.parseColor("#12243F")
    private val Gold = Color.parseColor("#9C7A2C")
    private val SubHeaderBg = Color.parseColor("#DCE4F0")
    private val EditableYellow = Color.parseColor("#FFF8DC")
    private val KeyRowYellow = Color.parseColor("#FFF0B8")
    private val TuntasBg = Color.parseColor("#DFF3EA")
    private val TuntasFg = Color.parseColor("#1E6F50")
    private val RemedialBg = Color.parseColor("#FADBD8")
    private val RemedialFg = Color.parseColor("#96281B")
    private val EnrichBg = Color.parseColor("#DCEAF8")
    private val EnrichFg = Color.parseColor("#1B4F72")
    private val TextDark = Color.parseColor("#1E2430")
    private val Muted = Color.parseColor("#5B6472")
    private val Border = Color.parseColor("#C7BDA9")
    private val AltRow = Color.parseColor("#FAF8F3")

    fun printFullReport(
        context: Context,
        profile: TeacherProfile?,
        session: ExamAnalysisSession
    ) {
        val summary = ExamAnalysisCalculator.compute(session)
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        val jobName = "${AppMetadata.APP_NAME} - Analisis Soal ${session.classGroup}"

        val activity = context.findActivity() ?: context
        val printManager = activity.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return

        val adapter = object : PrintDocumentAdapter() {
            private var pdfDoc: PdfDocument? = null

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
                pdfDoc?.close()
                val pdf = PdfDocument()
                renderAll(context, pdf, profile, session, summary, timestamp)
                pdfDoc = pdf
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
                val doc = pdfDoc
                if (doc == null || cancellationSignal?.isCanceled == true) {
                    callback.onWriteCancelled()
                    return
                }
                try {
                    FileOutputStream(destination.fileDescriptor).use { out -> doc.writeTo(out) }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.localizedMessage)
                }
            }

            override fun onFinish() {
                pdfDoc?.close()
                pdfDoc = null
            }
        }

        val attrs = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
            .build()
        printManager.print(jobName, adapter, attrs)
    }

    private fun renderAll(
        context: Context,
        pdf: PdfDocument,
        profile: TeacherProfile?,
        session: ExamAnalysisSession,
        summary: ComputedExamSummary,
        timestamp: String
    ) {
        var pageNo = 0

        // 1. IDENTITAS (Portrait)
        pageNo += 1
        drawIdentityPage(context, pdf, pageNo, profile, session, summary, timestamp)

        // 2. ANALISIS PG (Landscape — chunked max 20 questions per horizontal block for crisp cells)
        val qChunks = (1..session.questionCount).chunked(20)
        qChunks.forEach { qRange ->
            pageNo = drawAnalysisPages(pdf, pageNo, profile, session, summary, qRange, timestamp)
        }

        // 3. PROGRAM REMEDIAL (Portrait)
        pageNo += 1
        drawRemedialPage(context, pdf, pageNo, profile, session, summary, timestamp)

        // 4. PROGRAM PENGAYAAN (Portrait)
        pageNo += 1
        drawEnrichmentPage(context, pdf, pageNo, profile, session, summary, timestamp)
    }

    private fun drawIdentityPage(
        context: Context,
        pdf: PdfDocument,
        pageNo: Int,
        profile: TeacherProfile?,
        session: ExamAnalysisSession,
        summary: ComputedExamSummary,
        timestamp: String
    ) {
        val page = pdf.startPage(PdfDocument.PageInfo.Builder(PORTRAIT_W, PORTRAIT_H, pageNo).create())
        val c = page.canvas
        c.drawColor(Color.WHITE)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val mx = 36f
        val contentW = PORTRAIT_W - mx * 2

        drawSheetTag(c, p, "1_IDENTITAS", PORTRAIT_W - mx, 24f)
        var y = 32f
        y = drawLogosAndBanner(
            context, c, p, mx, y, contentW,
            "ANALISIS BUTIR SOAL, REMEDIAL & PENGAYAAN",
            "KURIKULUM MERDEKA — PENDEKATAN PEMBELAJARAN MENDALAM (${session.academicYear})"
        )
        y += 14f

        val school = profile?.schoolName?.takeIf { it.isNotBlank() } ?: "SMP Negeri / Swasta"
        val teacher = profile?.teacherName?.takeIf { it.isNotBlank() } ?: "-"
        val teacherNip = profile?.teacherNip?.takeIf { it.isNotBlank() } ?: "-"
        val principal = profile?.principalName?.takeIf { it.isNotBlank() } ?: "-"
        val principalNip = profile?.principalNip?.takeIf { it.isNotBlank() } ?: "-"

        val gap = 14f
        val leftW = contentW * 0.59f
        val rightX = mx + leftW + gap
        val rightW = contentW - leftW - gap

        // Section A: Identitas
        drawSectionHeader(c, p, mx, y, leftW, "A. IDENTITAS & PENGATURAN")
        var ly = y + 20f
        val idRows = listOf(
            "Nama Satuan Pendidikan" to school,
            "Mata Pelajaran" to session.subject,
            "Kelas / Fase" to "${session.classGroup} / ${session.phase}",
            "Semester / Tahun Pelajaran" to "${session.semester} / ${session.academicYear}",
            "Jenis Asesmen" to session.assessmentType,
            "Judul Asesmen" to session.assessmentTitle,
            "Tanggal Pelaksanaan" to session.executionDateDisplay,
            "Nama Guru Mapel" to teacher,
            "NIP / NBM Guru" to teacherNip,
            "Nama Kepala Sekolah" to principal,
            "NIP / NBM Kepsek" to principalNip,
            "KKTP (Batas Minimal Tuntas)" to session.kktp.toString(),
            "Batas Minimal Pengayaan" to session.enrichmentMin.toString()
        )
        val lblW = leftW * 0.48f
        idRows.forEach { (k, v) ->
            drawCell(c, p, mx, ly, lblW, 20f, k, Color.WHITE, TextDark, 7.6f, bold = false, alignLeft = true)
            drawCell(c, p, mx + lblW, ly, leftW - lblW, 20f, v.take(32), EditableYellow, TextDark, 7.6f, bold = k.startsWith("KKTP") || k.startsWith("Batas"), alignLeft = true)
            ly += 20f
        }

        // Section B: Ringkasan Hasil Kelas
        drawSectionHeader(c, p, rightX, y, rightW, "B. RINGKASAN HASIL KELAS (OTOMATIS)")
        var ry = y + 20f
        val pctFmt = String.format(Locale("id", "ID"), "%.1f%%", summary.classicalMasteryPercent)
        val avgFmt = String.format(Locale("id", "ID"), "%.1f", summary.averageScore)
        val sumRows = listOf(
            "Jumlah Soal PG Aktif" to summary.activeQuestions.toString(),
            "Jumlah Peserta Didik Terisi" to summary.studentCount.toString(),
            "Rata-Rata Nilai Kelas" to if (summary.studentCount > 0) avgFmt else "-",
            "Nilai Tertinggi" to if (summary.studentCount > 0) summary.maxScore.toString() else "-",
            "Nilai Terendah" to if (summary.studentCount > 0) summary.minScore.toString() else "-",
            "Jumlah Siswa TUNTAS" to summary.tuntasCount.toString(),
            "Jumlah Siswa REMEDIAL" to summary.remedialCount.toString(),
            "Jumlah Siswa PENGAYAAN" to summary.pengayaanCount.toString(),
            "Ketuntasan Klasikal" to if (summary.studentCount > 0) pctFmt else "-"
        )
        val rLblW = rightW * 0.65f
        sumRows.forEach { (k, v) ->
            val bg = when {
                k.contains("TUNTAS") -> TuntasBg
                k.contains("REMEDIAL") -> RemedialBg
                k.contains("PENGAYAAN") -> EnrichBg
                else -> Color.WHITE
            }
            drawCell(c, p, rightX, ry, rLblW, 20f, k, bg, TextDark, 7.4f, bold = false, alignLeft = true)
            drawCell(c, p, rightX + rLblW, ry, rightW - rLblW, 20f, v, bg, InkBlueDeep, 7.8f, bold = true, alignLeft = false)
            ry += 20f
        }

        // Section C: Petunjuk Singkat
        val noteY = maxOf(ly, ry) + 22f
        drawSectionHeader(c, p, mx, noteY, contentW, "C. PETUNJUK & KRITERIA ANALISIS BUTIR SOAL")
        p.color = Border
        p.style = Paint.Style.STROKE
        p.strokeWidth = 0.7f
        c.drawRect(mx, noteY + 20f, mx + contentW, noteY + 102f, p)
        p.style = Paint.Style.FILL
        p.color = TextDark
        p.textSize = 8.2f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val notes = listOf(
            "1. Identitas sekolah, guru, kepala sekolah, KKTP, dan Batas Pengayaan diatur langsung dari aplikasi SiAdmin BI SMP.",
            "2. Jawaban siswa dapat diisi manual di tab Analisis PG atau masuk otomatis setiap kali guru menyimpan hasil Scan LJK AI.",
            "3. Indeks Kesukaran (P = B/JS): P > 0,70 = Mudah (Revisi/Mudah)  •  0,31–0,70 = Sedang (Dipakai)  •  P ≤ 0,30 = Sukar (Revisi/Sukar).",
            "4. Daftar siswa Remedial (Nilai < KKTP) dan Pengayaan (Nilai ≥ Batas Pengayaan) tersusun otomatis beserta Nilai Akhir MAX.",
            "5. Dokumen ini mengikuti standar header, tanda tangan, dan footer cetak resmi PAKETAPLIKASI.MD."
        )
        var ny = noteY + 35f
        notes.forEach { line ->
            c.drawText(line, mx + 10f, ny, p)
            ny += 14.5f
        }

        // Quick distribution bar card
        if (summary.studentCount > 0) {
            val barY = noteY + 124f
            drawSectionHeader(c, p, mx, barY, contentW, "D. GRAFIK SEBARAN KETUNTASAN SISWA")
            val total = summary.studentCount.toFloat().coerceAtLeast(1f)
            val passOnly = (summary.tuntasCount - summary.pengayaanCount).coerceAtLeast(0)
            val wRem = (summary.remedialCount / total) * (contentW - 20f)
            val wPass = (passOnly / total) * (contentW - 20f)
            val wEnr = (summary.pengayaanCount / total) * (contentW - 20f)
            val bx = mx + 10f
            val by = barY + 34f
            val bh = 22f
            p.color = RemedialBg; c.drawRect(bx, by, bx + wRem, by + bh, p)
            p.color = TuntasBg; c.drawRect(bx + wRem, by, bx + wRem + wPass, by + bh, p)
            p.color = EnrichBg; c.drawRect(bx + wRem + wPass, by, bx + wRem + wPass + wEnr, by + bh, p)
            p.style = Paint.Style.STROKE; p.color = Border; c.drawRect(bx, by, bx + contentW - 20f, by + bh, p)
            p.style = Paint.Style.FILL; p.textSize = 8f; p.color = TextDark
            c.drawText("■ Remedial: ${summary.remedialCount} siswa    ■ Tuntas Biasa: $passOnly siswa    ■ Pengayaan: ${summary.pengayaanCount} siswa", bx, by + 38f, p)
        }

        drawMandatoryFooter(c, p, PORTRAIT_W, PORTRAIT_H, mx, timestamp, pageNo)
        pdf.finishPage(page)
    }

    private fun drawAnalysisPages(
        pdf: PdfDocument,
        startPageNo: Int,
        profile: TeacherProfile?,
        session: ExamAnalysisSession,
        summary: ComputedExamSummary,
        qRange: List<Int>,
        timestamp: String
    ): Int {
        var pageNo = startPageNo
        val mx = 28f
        val contentW = LANDSCAPE_W - mx * 2
        val noW = 22f
        val nameW = 128f
        val rightColsW = 28f + 28f + 30f + 56f + 56f // Benar, Salah, Nilai, Status, Tindak Lanjut = 198f
        val qAreaW = contentW - noW - nameW - rightColsW
        val qColW = qAreaW / qRange.size.coerceAtLeast(1)

        val rowsPerPage = 16
        val studentChunks = if (summary.studentResults.isEmpty()) listOf(emptyList()) else summary.studentResults.chunked(rowsPerPage)

        studentChunks.forEachIndexed { chunkIdx, chunk ->
            pageNo += 1
            val page = pdf.startPage(PdfDocument.PageInfo.Builder(LANDSCAPE_W, LANDSCAPE_H, pageNo).create())
            val c = page.canvas
            c.drawColor(Color.WHITE)
            val p = Paint(Paint.ANTI_ALIAS_FLAG)

            drawSheetTag(c, p, "2_ANALISIS_PG (No. ${qRange.first()}–${qRange.last()})", LANDSCAPE_W - mx, 18f)
            var y = 24f
            drawBanner(c, p, mx, y, contentW, 24f, "ANALISIS BUTIR SOAL PILIHAN GANDA & KETUNTASAN BELAJAR (${session.academicYear})")
            y += 30f

            val school = profile?.schoolName?.takeIf { it.isNotBlank() } ?: "SMP Negeri / Swasta"
            p.color = TextDark; p.textSize = 7.4f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText("Satuan Pendidikan: $school   •   Mapel: ${session.subject}   •   Kelas/Fase: ${session.classGroup}/${session.phase}", mx, y + 8f, p)
            c.drawText("Asesmen: ${session.assessmentTitle}   •   Semester/TP: ${session.semester}/${session.academicYear}   •   KKTP: ${session.kktp}  |  Pengayaan ≥ ${session.enrichmentMin}", mx, y + 18f, p)
            y += 26f

            // Table Header
            val h1 = 15f; val h2 = 14f
            drawCell(c, p, mx, y, noW, h1 + h2, "No", InkBlue, Color.WHITE, 6.8f, bold = true, alignLeft = false)
            drawCell(c, p, mx + noW, y, nameW, h1 + h2, "Nama Peserta Didik", InkBlue, Color.WHITE, 7.0f, bold = true, alignLeft = true)
            drawCell(c, p, mx + noW + nameW, y, qAreaW, h1, "JAWABAN SISWA PER NOMOR SOAL (${qRange.first()}–${qRange.last()})", InkBlue, Color.WHITE, 6.5f, bold = true, alignLeft = false)
            qRange.forEachIndexed { i, q ->
                drawCell(c, p, mx + noW + nameW + i * qColW, y + h1, qColW, h2, q.toString(), InkBlue, Color.WHITE, 6.2f, bold = true, alignLeft = false)
            }
            var rx = mx + noW + nameW + qAreaW
            drawCell(c, p, rx, y, 28f, h1 + h2, "Benar", InkBlue, Color.WHITE, 6.2f, bold = true, alignLeft = false); rx += 28f
            drawCell(c, p, rx, y, 28f, h1 + h2, "Salah", InkBlue, Color.WHITE, 6.2f, bold = true, alignLeft = false); rx += 28f
            drawCell(c, p, rx, y, 30f, h1 + h2, "Nilai", InkBlue, Color.WHITE, 6.5f, bold = true, alignLeft = false); rx += 30f
            drawCell(c, p, rx, y, 56f, h1 + h2, "Status KKTP", InkBlue, Color.WHITE, 6.2f, bold = true, alignLeft = false); rx += 56f
            drawCell(c, p, rx, y, 56f, h1 + h2, "Tindak Lanjut", InkBlue, Color.WHITE, 6.0f, bold = true, alignLeft = false)
            y += h1 + h2

            // Kunci Jawaban Row
            val rowH = 15.5f
            drawCell(c, p, mx, y, noW + nameW, rowH, "KUNCI JAWABAN", KeyRowYellow, InkBlueDeep, 6.8f, bold = true, alignLeft = true)
            qRange.forEachIndexed { i, q ->
                drawCell(c, p, mx + noW + nameW + i * qColW, y, qColW, rowH, session.answerKeys[q].orEmpty(), KeyRowYellow, InkBlueDeep, 6.8f, bold = true, alignLeft = false)
            }
            rx = mx + noW + nameW + qAreaW
            drawCell(c, p, rx, y, 28f, rowH, session.questionCount.toString(), KeyRowYellow, InkBlueDeep, 6.4f, bold = true, alignLeft = false); rx += 28f
            drawCell(c, p, rx, y, 28f, rowH, "-", KeyRowYellow, InkBlueDeep, 6.4f, bold = true, alignLeft = false); rx += 28f
            drawCell(c, p, rx, y, 30f, rowH, "100", KeyRowYellow, InkBlueDeep, 6.4f, bold = true, alignLeft = false); rx += 30f
            drawCell(c, p, rx, y, 56f, rowH, "KKTP: ${session.kktp}", KeyRowYellow, InkBlueDeep, 6.2f, bold = true, alignLeft = false); rx += 56f
            drawCell(c, p, rx, y, 56f, rowH, "Otomatis", KeyRowYellow, InkBlueDeep, 6.2f, bold = true, alignLeft = false)
            y += rowH

            // Student Rows
            chunk.forEachIndexed { idx, sr ->
                val globalNo = chunkIdx * rowsPerPage + idx + 1
                val bg = if (idx % 2 == 1) AltRow else Color.WHITE
                drawCell(c, p, mx, y, noW, rowH, globalNo.toString(), bg, TextDark, 6.5f, bold = false, alignLeft = false)
                drawCell(c, p, mx + noW, y, nameW, rowH, sr.row.studentName.take(24), bg, TextDark, 6.6f, bold = false, alignLeft = true)
                qRange.forEachIndexed { i, q ->
                    val ans = sr.row.answers[q].orEmpty()
                    val key = session.answerKeys[q].orEmpty()
                    val cellBg = if (ans.isNotEmpty() && ans != key) Color.parseColor("#FFF0EE") else bg
                    val cellFg = if (ans.isNotEmpty() && ans != key) RemedialFg else TextDark
                    drawCell(c, p, mx + noW + nameW + i * qColW, y, qColW, rowH, ans, cellBg, cellFg, 6.5f, bold = false, alignLeft = false)
                }
                rx = mx + noW + nameW + qAreaW
                drawCell(c, p, rx, y, 28f, rowH, sr.correct.toString(), bg, TextDark, 6.5f, bold = false, alignLeft = false); rx += 28f
                drawCell(c, p, rx, y, 28f, rowH, sr.wrong.toString(), bg, TextDark, 6.5f, bold = false, alignLeft = false); rx += 28f
                drawCell(c, p, rx, y, 30f, rowH, sr.score.toString(), bg, InkBlueDeep, 6.8f, bold = true, alignLeft = false); rx += 30f
                val stBg = if (sr.isTuntas) TuntasBg else RemedialBg
                val stFg = if (sr.isTuntas) TuntasFg else RemedialFg
                drawCell(c, p, rx, y, 56f, rowH, sr.statusKktp, stBg, stFg, 5.9f, bold = true, alignLeft = false); rx += 56f
                val flBg = when (sr.followUp) { "PENGAYAAN" -> EnrichBg; "TUNTAS" -> TuntasBg; else -> RemedialBg }
                val flFg = when (sr.followUp) { "PENGAYAAN" -> EnrichFg; "TUNTAS" -> TuntasFg; else -> RemedialFg }
                drawCell(c, p, rx, y, 56f, rowH, sr.followUp, flBg, flFg, 5.9f, bold = true, alignLeft = false)
                y += rowH
            }

            // Summary statistics rows on the last student chunk of each qRange
            if (chunkIdx == studentChunks.lastIndex) {
                y += 4f
                val statsByQ = summary.questionStats.associateBy { it.questionNumber }
                val statRows = listOf(
                    "Jumlah Siswa Benar" to { q: Int -> statsByQ[q]?.correctCount?.toString() ?: "0" },
                    "Jumlah Siswa Salah" to { q: Int -> statsByQ[q]?.wrongCount?.toString() ?: "0" },
                    "Indeks Kesukaran (P = B/JS)" to { q: Int -> String.format(Locale.US, "%.2f", statsByQ[q]?.difficultyIndexP ?: 0.0) },
                    "Kategori Kesukaran" to { q: Int ->
                        when (statsByQ[q]?.difficultyCategory) { "Mudah" -> "Mdh"; "Sedang" -> "Sdg"; "Sukar" -> "Skr"; else -> "-" }
                    },
                    "Daya Pembeda (DP)" to { q: Int -> String.format(Locale.US, "%.2f", statsByQ[q]?.discriminationIndex ?: 0.0) },
                    "Persentase Benar (%)" to { q: Int -> "${statsByQ[q]?.percentCorrect ?: 0}%" },
                    "Rekomendasi Butir" to { q: Int ->
                        when (statsByQ[q]?.difficultyCategory) { "Sedang" -> "Pakai"; "Mudah" -> "Rev-M"; "Sukar" -> "Rev-S"; else -> "-" }
                    }
                )
                val rightSummary = listOf(
                    "Rata-Rata Nilai" to String.format(Locale("id", "ID"), "%.1f", summary.averageScore),
                    "Nilai Tertinggi" to summary.maxScore.toString(),
                    "Nilai Terendah" to summary.minScore.toString(),
                    "Siswa Tuntas" to summary.tuntasCount.toString(),
                    "Siswa Remedial" to summary.remedialCount.toString(),
                    "Siswa Pengayaan" to summary.pengayaanCount.toString(),
                    "Ketuntasan Klasikal" to String.format(Locale("id", "ID"), "%.1f%%", summary.classicalMasteryPercent)
                )
                statRows.forEachIndexed { rIdx, (label, fn) ->
                    val sbg = if (rIdx % 2 == 0) SubHeaderBg else Color.WHITE
                    drawCell(c, p, mx, y, noW + nameW, 14.5f, label, sbg, InkBlueDeep, 6.4f, bold = true, alignLeft = true)
                    qRange.forEachIndexed { i, q ->
                        val txt = fn(q)
                        val cfg = when (txt) { "Rev-M", "Rev-S" -> RemedialFg; "Pakai" -> TuntasFg; else -> TextDark }
                        drawCell(c, p, mx + noW + nameW + i * qColW, y, qColW, 14.5f, txt, sbg, cfg, 5.5f, bold = rIdx == 6, alignLeft = false)
                    }
                    val (rk, rv) = rightSummary[rIdx]
                    drawCell(c, p, mx + noW + nameW + qAreaW, y, 142f, 14.5f, rk, SubHeaderBg, InkBlueDeep, 6.2f, bold = true, alignLeft = true)
                    drawCell(c, p, mx + noW + nameW + qAreaW + 142f, y, 56f, 14.5f, rv, Color.WHITE, InkBlueDeep, 6.5f, bold = true, alignLeft = false)
                    y += 14.5f
                }
                p.color = Muted; p.textSize = 6.0f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
                c.drawText("Keterangan: Mdh = Mudah (>0,70) • Sdg = Sedang (0,31–0,70) • Skr = Sukar (≤0,30) • DP = Daya Pembeda (≥0,40 Baik, ≥0,20 Cukup) • Pakai = Dipakai • Rev-M/Rev-S = Revisi", mx, y + 10f, p)
            }

            drawMandatoryFooter(c, p, LANDSCAPE_W, LANDSCAPE_H, mx, timestamp, pageNo)
            pdf.finishPage(page)
        }
        return pageNo
    }

    private fun drawRemedialPage(
        context: Context,
        pdf: PdfDocument,
        pageNo: Int,
        profile: TeacherProfile?,
        session: ExamAnalysisSession,
        summary: ComputedExamSummary,
        timestamp: String
    ) {
        val page = pdf.startPage(PdfDocument.PageInfo.Builder(PORTRAIT_W, PORTRAIT_H, pageNo).create())
        val c = page.canvas
        c.drawColor(Color.WHITE)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val mx = 34f
        val contentW = PORTRAIT_W - mx * 2

        drawSheetTag(c, p, "3_PROGRAM_REMEDIAL", PORTRAIT_W - mx, 24f)
        var y = 32f
        y = drawLogosAndBanner(
            context, c, p, mx, y, contentW,
            "PROGRAM & DAFTAR PELAKSANAAN REMEDIAL (OTOMATIS DARI ANALISIS SOAL)",
            "Satuan Pendidikan: ${profile?.schoolName.orEmpty().ifBlank { "SMP Negeri/Swasta" }}  •  ${session.subject}  •  ${session.classGroup} (${session.phase})  •  KKTP: ${session.kktp}"
        )
        y += 8f
        p.color = TextDark; p.textSize = 7.8f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText("Jenis Asesmen: ${session.assessmentTitle}  •  Semester ${session.semester} TA ${session.academicYear}", mx, y + 8f, p)
        y += 18f

        val cols = floatArrayOf(22f, 108f, 40f, 108f, 96f, 45f, 45f, 63f) // sum = 527f
        val headers = listOf("No", "Nama Peserta Didik\n(Otomatis)", "Nilai\nAwal", "TP / Materi yang\nBelum Dikuasai", "Bentuk Pembelajaran\nRemedial", "Nilai\nRemedial", "Nilai\nAkhir", "Keterangan\n(Otomatis)")
        var x = mx
        headers.forEachIndexed { idx, h ->
            drawCellMulti(c, p, x, y, cols[idx], 28f, h, InkBlue, Color.WHITE, 6.2f, bold = true, alignLeft = idx == 1)
            x += cols[idx]
        }
        y += 28f

        val totalRows = maxOf(15, summary.remedialRows.size)
        for (i in 0 until totalRows) {
            val row = summary.remedialRows.getOrNull(i)
            x = mx
            drawCell(c, p, x, y, cols[0], 21f, (i + 1).toString(), Color.WHITE, TextDark, 6.8f, false, false); x += cols[0]
            drawCell(c, p, x, y, cols[1], 21f, row?.studentName?.take(22).orEmpty(), Color.WHITE, TextDark, 6.8f, false, true); x += cols[1]
            drawCell(c, p, x, y, cols[2], 21f, row?.initialScore?.toString().orEmpty(), Color.WHITE, TextDark, 6.8f, false, false); x += cols[2]
            drawCell(c, p, x, y, cols[3], 21f, row?.plan?.weakTopics?.take(24).orEmpty(), EditableYellow, TextDark, 6.5f, false, true); x += cols[3]
            drawCell(c, p, x, y, cols[4], 21f, row?.plan?.remedialMethod?.take(21).orEmpty(), EditableYellow, TextDark, 6.5f, false, true); x += cols[4]
            drawCell(c, p, x, y, cols[5], 21f, row?.plan?.remedialScore?.toString().orEmpty(), EditableYellow, TextDark, 6.8f, false, false); x += cols[5]
            drawCell(c, p, x, y, cols[6], 21f, row?.finalScore?.toString().orEmpty(), Color.WHITE, InkBlueDeep, 7.0f, row != null, false); x += cols[6]
            val rBg = if (row == null) Color.WHITE else if (row.remark == "TUNTAS") TuntasBg else RemedialBg
            val rFg = if (row == null) TextDark else if (row.remark == "TUNTAS") TuntasFg else RemedialFg
            drawCell(c, p, x, y, cols[7], 21f, row?.remark.orEmpty(), rBg, rFg, 6.2f, true, false)
            y += 21f
        }

        y += 8f
        p.color = Muted; p.textSize = 7.2f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
        c.drawText("*Catatan: Kolom berwarna kuning diisi guru setelah remedial. Nilai Akhir mengambil nilai terbaik (MAX) antara Nilai Awal dan Nilai Remedial.", mx, y + 8f, p)
        y += 24f

        drawSignatures(c, p, mx, y, contentW, profile, session.executionDateDisplay)
        drawMandatoryFooter(c, p, PORTRAIT_W, PORTRAIT_H, mx, timestamp, pageNo)
        pdf.finishPage(page)
    }

    private fun drawEnrichmentPage(
        context: Context,
        pdf: PdfDocument,
        pageNo: Int,
        profile: TeacherProfile?,
        session: ExamAnalysisSession,
        summary: ComputedExamSummary,
        timestamp: String
    ) {
        val page = pdf.startPage(PdfDocument.PageInfo.Builder(PORTRAIT_W, PORTRAIT_H, pageNo).create())
        val c = page.canvas
        c.drawColor(Color.WHITE)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val mx = 34f
        val contentW = PORTRAIT_W - mx * 2

        drawSheetTag(c, p, "4_PROGRAM_PENGAYAAN", PORTRAIT_W - mx, 24f)
        var y = 32f
        y = drawLogosAndBanner(
            context, c, p, mx, y, contentW,
            "PROGRAM & DAFTAR PELAKSANAAN PENGAYAAN (OTOMATIS DARI ANALISIS SOAL)",
            "Satuan Pendidikan: ${profile?.schoolName.orEmpty().ifBlank { "SMP Negeri/Swasta" }}  •  ${session.subject}  •  ${session.classGroup} (${session.phase})  •  Pengayaan ≥ ${session.enrichmentMin}"
        )
        y += 8f
        p.color = TextDark; p.textSize = 7.8f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText("Jenis Asesmen: ${session.assessmentTitle}  •  Semester ${session.semester} TA ${session.academicYear}", mx, y + 8f, p)
        y += 18f

        val cols = floatArrayOf(22f, 122f, 52f, 128f, 105f, 98f) // sum = 527f
        val headers = listOf("No", "Nama Peserta Didik\n(Otomatis)", "Nilai\nAsesmen", "Bentuk Kegiatan Pengayaan\n(Proyek / HOTS / Tutor Sebaya)", "Produk / Hasil\nPengayaan", "Catatan / Apresiasi\nGuru")
        var x = mx
        headers.forEachIndexed { idx, h ->
            drawCellMulti(c, p, x, y, cols[idx], 28f, h, InkBlue, Color.WHITE, 6.2f, bold = true, alignLeft = idx == 1)
            x += cols[idx]
        }
        y += 28f

        val totalRows = maxOf(15, summary.enrichmentRows.size)
        for (i in 0 until totalRows) {
            val row = summary.enrichmentRows.getOrNull(i)
            x = mx
            drawCell(c, p, x, y, cols[0], 21f, (i + 1).toString(), Color.WHITE, TextDark, 6.8f, false, false); x += cols[0]
            drawCell(c, p, x, y, cols[1], 21f, row?.studentName?.take(25).orEmpty(), Color.WHITE, TextDark, 6.8f, false, true); x += cols[1]
            drawCell(c, p, x, y, cols[2], 21f, row?.score?.toString().orEmpty(), if (row != null) EnrichBg else Color.WHITE, EnrichFg, 7.0f, row != null, false); x += cols[2]
            drawCell(c, p, x, y, cols[3], 21f, row?.plan?.activityType?.take(28).orEmpty(), EditableYellow, TextDark, 6.5f, false, true); x += cols[3]
            drawCell(c, p, x, y, cols[4], 21f, row?.plan?.productOutput?.take(23).orEmpty(), EditableYellow, TextDark, 6.5f, false, true); x += cols[4]
            drawCell(c, p, x, y, cols[5], 21f, row?.plan?.teacherNote?.take(21).orEmpty(), EditableYellow, TextDark, 6.5f, false, true)
            y += 21f
        }

        y += 32f
        drawSignatures(c, p, mx, y, contentW, profile, session.executionDateDisplay)
        drawMandatoryFooter(c, p, PORTRAIT_W, PORTRAIT_H, mx, timestamp, pageNo)
        pdf.finishPage(page)
    }

    private fun drawLogosAndBanner(
        context: Context,
        c: Canvas,
        p: Paint,
        x: Float,
        startY: Float,
        w: Float,
        title: String,
        subtitle: String
    ): Float {
        val bannerH = 44f
        p.color = InkBlue
        p.style = Paint.Style.FILL
        c.drawRect(x, startY, x + w, startY + bannerH, p)
        p.color = Gold
        c.drawRect(x, startY + bannerH, x + w, startY + bannerH + 2.5f, p)

        val logoSize = 34f
        SchoolLogoStore.loadLogoBitmap(context, isLeft = true)?.let { bmp ->
            c.drawBitmap(bmp, null, RectF(x + 6f, startY + 5f, x + 6f + logoSize, startY + 5f + logoSize), p)
            bmp.recycle()
        }
        SchoolLogoStore.loadLogoBitmap(context, isLeft = false)?.let { bmp ->
            c.drawBitmap(bmp, null, RectF(x + w - 6f - logoSize, startY + 5f, x + w - 6f, startY + 5f + logoSize), p)
            bmp.recycle()
        }

        p.color = Color.WHITE
        p.textAlign = Paint.Align.CENTER
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        p.textSize = 10.5f
        c.drawText(title, x + w / 2f, startY + 19f, p)
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        p.textSize = 7.4f
        p.color = Color.parseColor("#E6EEF8")
        c.drawText(subtitle, x + w / 2f, startY + 34f, p)
        p.textAlign = Paint.Align.LEFT
        return startY + bannerH + 4f
    }

    private fun drawBanner(c: Canvas, p: Paint, x: Float, y: Float, w: Float, h: Float, text: String) {
        p.color = InkBlue; p.style = Paint.Style.FILL
        c.drawRect(x, y, x + w, y + h, p)
        p.color = Color.WHITE; p.textAlign = Paint.Align.CENTER
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD); p.textSize = 9.5f
        c.drawText(text, x + w / 2f, y + h / 2f + 3.5f, p)
        p.textAlign = Paint.Align.LEFT
    }

    private fun drawSectionHeader(c: Canvas, p: Paint, x: Float, y: Float, w: Float, text: String) {
        p.color = SubHeaderBg; p.style = Paint.Style.FILL
        c.drawRect(x, y, x + w, y + 20f, p)
        p.color = Border; p.style = Paint.Style.STROKE; p.strokeWidth = 0.6f
        c.drawRect(x, y, x + w, y + 20f, p)
        p.style = Paint.Style.FILL; p.color = InkBlueDeep
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD); p.textSize = 7.6f
        c.drawText(text, x + 6f, y + 13f, p)
    }

    private fun drawCell(
        c: Canvas,
        p: Paint,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        text: String,
        bgColor: Int,
        fgColor: Int,
        textSize: Float,
        bold: Boolean,
        alignLeft: Boolean
    ) {
        p.color = bgColor; p.style = Paint.Style.FILL
        c.drawRect(x, y, x + w, y + h, p)
        p.color = Border; p.style = Paint.Style.STROKE; p.strokeWidth = 0.55f
        c.drawRect(x, y, x + w, y + h, p)
        p.style = Paint.Style.FILL; p.color = fgColor; p.textSize = textSize
        p.typeface = Typeface.create(Typeface.SANS_SERIF, if (bold) Typeface.BOLD else Typeface.NORMAL)
        val textY = y + h / 2f + textSize * 0.34f
        if (alignLeft) {
            p.textAlign = Paint.Align.LEFT
            c.drawText(text, x + 4f, textY, p)
        } else {
            p.textAlign = Paint.Align.CENTER
            c.drawText(text, x + w / 2f, textY, p)
        }
        p.textAlign = Paint.Align.LEFT
    }

    private fun drawCellMulti(
        c: Canvas,
        p: Paint,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        text: String,
        bgColor: Int,
        fgColor: Int,
        textSize: Float,
        bold: Boolean,
        alignLeft: Boolean
    ) {
        p.color = bgColor; p.style = Paint.Style.FILL
        c.drawRect(x, y, x + w, y + h, p)
        p.color = Border; p.style = Paint.Style.STROKE; p.strokeWidth = 0.55f
        c.drawRect(x, y, x + w, y + h, p)
        p.style = Paint.Style.FILL; p.color = fgColor; p.textSize = textSize
        p.typeface = Typeface.create(Typeface.SANS_SERIF, if (bold) Typeface.BOLD else Typeface.NORMAL)
        val lines = text.split("\n")
        val lineStep = textSize + 2f
        val startY = y + (h - lines.size * lineStep) / 2f + textSize
        lines.forEachIndexed { idx, line ->
            if (alignLeft) {
                p.textAlign = Paint.Align.LEFT
                c.drawText(line, x + 4f, startY + idx * lineStep, p)
            } else {
                p.textAlign = Paint.Align.CENTER
                c.drawText(line, x + w / 2f, startY + idx * lineStep, p)
            }
        }
        p.textAlign = Paint.Align.LEFT
    }

    private fun drawSheetTag(c: Canvas, p: Paint, tag: String, rightX: Float, y: Float) {
        p.color = Muted
        p.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        p.textSize = 7.4f
        p.textAlign = Paint.Align.RIGHT
        c.drawText(tag, rightX, y, p)
        p.textAlign = Paint.Align.LEFT
    }

    private fun drawSignatures(
        c: Canvas,
        p: Paint,
        mx: Float,
        startY: Float,
        contentW: Float,
        profile: TeacherProfile?,
        dateDisplay: String
    ) {
        val leftX = mx + 12f
        val rightX = mx + contentW - 185f
        val city = profile?.cityName?.takeIf { it.isNotBlank() } ?: "Kota"
        val principal = profile?.principalName?.takeIf { it.isNotBlank() } ?: "..........................."
        val principalNip = profile?.principalNip?.takeIf { it.isNotBlank() } ?: "..........................."
        val teacher = profile?.teacherName?.takeIf { it.isNotBlank() } ?: "..........................."
        val teacherNip = profile?.teacherNip?.takeIf { it.isNotBlank() } ?: "..........................."

        p.color = TextDark; p.textSize = 8.4f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        c.drawText("Mengetahui,", leftX, startY, p)
        c.drawText("$city, $dateDisplay", rightX, startY, p)
        c.drawText("Kepala Sekolah,", leftX, startY + 12f, p)
        c.drawText("Guru Mata Pelajaran,", rightX, startY + 12f, p)

        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText(principal, leftX, startY + 62f, p)
        c.drawText(teacher, rightX, startY + 62f, p)
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        p.color = Muted; p.textSize = 7.8f
        c.drawText("NIP/NBM. $principalNip", leftX, startY + 74f, p)
        c.drawText("NIP/NBM. $teacherNip", rightX, startY + 74f, p)
    }

    private fun drawMandatoryFooter(
        c: Canvas,
        p: Paint,
        pageW: Int,
        pageH: Int,
        mx: Float,
        timestamp: String,
        pageNo: Int
    ) {
        val fy = pageH - 20f
        p.color = Border; p.strokeWidth = 0.7f; p.style = Paint.Style.STROKE
        c.drawLine(mx, fy - 10f, pageW - mx, fy - 10f, p)
        p.style = Paint.Style.FILL
        p.color = InkBlue; p.textSize = 7.5f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.LEFT
        c.drawText(AppMetadata.footerCopyrightText(), mx, fy, p)
        p.color = Muted; p.textSize = 7.3f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        p.textAlign = Paint.Align.RIGHT
        c.drawText("$timestamp  •  Hal. $pageNo", pageW - mx, fy, p)
        p.textAlign = Paint.Align.LEFT
    }
}
