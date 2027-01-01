package com.example.print

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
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
import android.widget.Toast
import com.example.core.AppMetadata
import com.example.core.DateTimeUtil
import com.example.core.ExtracurricularGrade
import com.example.core.LiteraryEntry
import com.example.core.OfficialLetterRecord
import com.example.core.PeerAssessmentRecord
import com.example.core.SchoolIdentity
import com.example.data.TeacherProfile
import com.example.data.findActivity
import java.io.FileOutputStream

/**
 * Eksportir PDF Build 18 (v2.5.0):
 * 1) Lembar Kerja Majas, Idiom & Peribahasa SMP
 * 2) Rekap Nilai Ekstrakurikuler & Penilaian Antar-Teman
 * 3) Surat Keterangan Aktif, Lomba & Dispensasi Siswa Berkop Resmi
 */
object Build18PdfExporter {
    private const val A4_W = 595
    private const val A4_H = 842
    private const val MARGIN_X = 42f

    private val InkBlue = Color.rgb(27, 54, 93)
    private val InkText = Color.rgb(30, 36, 48)
    private val Muted = Color.rgb(91, 100, 114)
    private val Border = Color.rgb(212, 206, 194)
    private val Zebra = Color.rgb(248, 245, 238)

    fun printLiteraryWorksheetPdf(
        context: Context,
        profile: TeacherProfile?,
        categoryTitle: String,
        items: List<LiteraryEntry>
    ) {
        val eff = SchoolIdentity.effective(profile, context)
        val stamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "Bank_${categoryTitle}_BI_SMP") { doc ->
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            var pageNum = 1
            var page = doc.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, pageNum).create())
            var canvas = page.canvas
            var y = KopSuratHelper.drawOfficialKop(context, canvas, paint, A4_W, MARGIN_X, 26f, eff)

            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            paint.textSize = 12f
            paint.color = InkBlue
            canvas.drawText("BANK ${categoryTitle.uppercase()} BAHASA INDONESIA SMP", A4_W / 2f, y + 6f, paint)
            y += 22f
            paint.textAlign = Paint.Align.LEFT

            items.forEachIndexed { idx, e ->
                if (y > A4_H - 96f) {
                    drawFooter(canvas, paint, stamp)
                    doc.finishPage(page)
                    pageNum += 1
                    page = doc.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, pageNum).create())
                    canvas = page.canvas
                    y = 40f
                }
                val blockH = 44f
                if (idx % 2 == 1) {
                    paint.color = Zebra
                    canvas.drawRect(MARGIN_X, y - 10f, A4_W - MARGIN_X, y - 10f + blockH, paint)
                }
                paint.color = InkBlue
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                paint.textSize = 8.6f
                canvas.drawText("${idx + 1}. [${e.category} • ${e.subtype} • Kls ${e.grade}] ${e.phrase}", MARGIN_X + 6f, y, paint)
                paint.color = InkText
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                paint.textSize = 7.8f
                canvas.drawText("Arti: ${e.meaning}", MARGIN_X + 14f, y + 12f, paint)
                paint.color = Muted
                canvas.drawText("Contoh: ${e.example}", MARGIN_X + 14f, y + 23f, paint)
                y += blockH
            }

            drawSignatureBlock(canvas, paint, eff, y + 14f)
            drawFooter(canvas, paint, stamp)
            doc.finishPage(page)
        }
    }

    fun printExtraPeerReportPdf(
        context: Context,
        profile: TeacherProfile?,
        extras: List<ExtracurricularGrade>,
        peers: List<PeerAssessmentRecord>
    ) {
        val eff = SchoolIdentity.effective(profile, context)
        val stamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "Rekap_Ekskul_Peer_BI_SMP") { doc ->
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            var pageNum = 1
            var page = doc.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, pageNum).create())
            var canvas = page.canvas
            var y = KopSuratHelper.drawOfficialKop(context, canvas, paint, A4_W, MARGIN_X, 26f, eff)

            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            paint.textSize = 11.8f
            paint.color = InkBlue
            canvas.drawText("REKAP EKSTRAKURIKULER & PENILAIAN ANTAR-TEMAN", A4_W / 2f, y + 6f, paint)
            y += 22f
            paint.textAlign = Paint.Align.LEFT

            paint.color = InkBlue
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            paint.textSize = 9.5f
            canvas.drawText("A. Nilai Ekstrakurikuler (${extras.size} catatan)", MARGIN_X, y, paint)
            y += 14f

            if (extras.isEmpty()) {
                paint.color = Muted
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
                paint.textSize = 8.2f
                canvas.drawText("Belum ada catatan nilai ekstrakurikuler.", MARGIN_X + 8f, y, paint)
                y += 18f
            } else {
                extras.forEachIndexed { idx, e ->
                    if (y > A4_H - 92f) {
                        drawFooter(canvas, paint, stamp)
                        doc.finishPage(page)
                        pageNum += 1
                        page = doc.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, pageNum).create())
                        canvas = page.canvas
                        y = 40f
                    }
                    paint.color = if (idx % 2 == 1) Zebra else Color.WHITE
                    canvas.drawRect(MARGIN_X, y - 9f, A4_W - MARGIN_X, y + 18f, paint)
                    paint.color = Border
                    paint.style = Paint.Style.STROKE
                    paint.strokeWidth = 0.5f
                    canvas.drawRect(MARGIN_X, y - 9f, A4_W - MARGIN_X, y + 18f, paint)
                    paint.style = Paint.Style.FILL
                    paint.color = InkText
                    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    paint.textSize = 8.2f
                    canvas.drawText("${idx + 1}. ${e.studentName} (${e.classGroup}) — ${e.activityName} [${e.predicate}]", MARGIN_X + 6f, y + 1f, paint)
                    paint.color = Muted
                    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                    paint.textSize = 7.4f
                    canvas.drawText("Deskripsi: ${e.note.ifBlank { "-" }}", MARGIN_X + 14f, y + 12f, paint)
                    y += 28f
                }
            }

            y += 10f
            paint.color = InkBlue
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            paint.textSize = 9.5f
            canvas.drawText("B. Penilaian Antar-Teman / Peer Assessment (${peers.size} catatan)", MARGIN_X, y, paint)
            y += 14f

            if (peers.isEmpty()) {
                paint.color = Muted
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
                paint.textSize = 8.2f
                canvas.drawText("Belum ada catatan penilaian antar-teman.", MARGIN_X + 8f, y, paint)
                y += 18f
            } else {
                peers.forEachIndexed { idx, p ->
                    if (y > A4_H - 92f) {
                        drawFooter(canvas, paint, stamp)
                        doc.finishPage(page)
                        pageNum += 1
                        page = doc.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, pageNum).create())
                        canvas = page.canvas
                        y = 40f
                    }
                    paint.color = if (idx % 2 == 1) Zebra else Color.WHITE
                    canvas.drawRect(MARGIN_X, y - 9f, A4_W - MARGIN_X, y + 18f, paint)
                    paint.color = InkText
                    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    paint.textSize = 8.1f
                    canvas.drawText("${idx + 1}. ${p.targetName} (${p.classGroup}) • Skor ${p.finalScore}/100 — Dinilai: ${p.evaluatorName}", MARGIN_X + 6f, y + 1f, paint)
                    paint.color = Muted
                    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                    paint.textSize = 7.4f
                    canvas.drawText("Topik: ${p.topic} (Kerjasama:${p.teamwork}, Kom:${p.communication}, Kontr:${p.contribution}) • ${p.feedback}", MARGIN_X + 14f, y + 12f, paint)
                    y += 28f
                }
            }

            drawSignatureBlock(canvas, paint, eff, y + 16f)
            drawFooter(canvas, paint, stamp)
            doc.finishPage(page)
        }
    }

    fun printOfficialLetterPdf(
        context: Context,
        profile: TeacherProfile?,
        record: OfficialLetterRecord
    ) {
        val eff = SchoolIdentity.effective(profile, context)
        val stamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "Surat_${record.letterType}_${record.studentName.replace(" ", "_")}") { doc ->
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            val page = doc.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, 1).create())
            val canvas = page.canvas
            var y = KopSuratHelper.drawOfficialKop(
                context = context,
                canvas = canvas,
                paint = paint,
                pageW = A4_W,
                marginX = MARGIN_X,
                startY = 30f,
                profile = eff
            )

            val title = when (record.letterType) {
                "Lomba" -> "SURAT TUGAS / PENGANTAR LOMBA SISWA"
                "Dispensasi" -> "SURAT KETERANGAN DISPENSASI SISWA"
                else -> "SURAT KETERANGAN SISWA AKTIF"
            }

            y += 16f
            paint.textAlign = Paint.Align.CENTER
            paint.color = InkBlue
            paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            paint.textSize = 13.5f
            canvas.drawText(title, A4_W / 2f, y, paint)
            paint.strokeWidth = 1f
            val tw = paint.measureText(title)
            canvas.drawLine((A4_W - tw) / 2f, y + 3f, (A4_W + tw) / 2f, y + 3f, paint)
            y += 15f
            paint.color = Muted
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            paint.textSize = 9.5f
            canvas.drawText("Nomor: ${record.letterNumber}", A4_W / 2f, y, paint)

            paint.textAlign = Paint.Align.LEFT
            paint.color = InkText
            paint.textSize = 10.2f
            y += 30f

            val opening = "Yang bertanda tangan di bawah ini, Kepala ${eff.schoolName} Kabupaten Mojokerto, menerangkan dengan sesungguhnya bahwa:"
            y = drawWrappedText(canvas, paint, opening, MARGIN_X, y, A4_W - MARGIN_X * 2f, 16f)
            y += 10f

            val fields = listOf(
                "Nama Lengkap" to record.studentName,
                "NISN" to record.nisn.ifBlank { "-" },
                "Kelas / Rombel" to record.classGroup,
                "Sekolah Asal" to "${eff.schoolName} (NPSN: ${eff.schoolNpsn})",
                "Tahun Pelajaran" to "${eff.academicYear} (Semester ${eff.semester})"
            )
            fields.forEach { (label, value) ->
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                canvas.drawText(label, MARGIN_X + 24f, y, paint)
                canvas.drawText(":", MARGIN_X + 150f, y, paint)
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                canvas.drawText(value, MARGIN_X + 162f, y, paint)
                y += 19f
            }

            y += 14f
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            val bodyText = when (record.letterType) {
                "Lomba" -> "Benar-benar merupakan peserta didik aktif ${eff.schoolName} dan ditugaskan/direkomendasikan untuk mengikuti kegiatan ${record.eventOrPurpose.ifBlank { "lomba literasi/Bahasa Indonesia" }} pada tanggal ${record.eventDate.ifBlank { "-" }} bertempat di ${record.eventPlace.ifBlank { "-" }}."
                "Dispensasi" -> "Memohon diberikan izin dispensasi tidak mengikuti kegiatan belajar mengajar sementara waktu guna mengikuti kegiatan ${record.eventOrPurpose.ifBlank { "kegiatan resmi sekolah" }} pada tanggal ${record.eventDate.ifBlank { "-" }} bertempat di ${record.eventPlace.ifBlank { "-" }}."
                else -> "Adalah benar-benar tercatat sebagai peserta didik aktif pada ${eff.schoolName} Tahun Pelajaran ${eff.academicYear}. Surat keterangan ini dibuat untuk keperluan ${record.eventOrPurpose.ifBlank { "administrasi pendidikan" }}."
            }
            y = drawWrappedText(canvas, paint, bodyText, MARGIN_X, y, A4_W - MARGIN_X * 2f, 16.5f)
            y += 16f
            val closing = "Demikian surat ini dibuat dengan sebenarnya untuk dapat dipergunakan sebagaimana mestinya."
            y = drawWrappedText(canvas, paint, closing, MARGIN_X, y, A4_W - MARGIN_X * 2f, 16f)

            val sigX = A4_W - MARGIN_X - 185f
            val sigY = maxOf(y + 42f, 520f)
            paint.textAlign = Paint.Align.LEFT
            paint.textSize = 9.5f
            canvas.drawText("Gondang, ${DateTimeUtil.todayDisplayLong()}", sigX, sigY, paint)
            canvas.drawText("Kepala Sekolah,", sigX, sigY + 14f, paint)
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            canvas.drawText(eff.principalName, sigX, sigY + 66f, paint)
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            canvas.drawText("NIP. ${eff.principalNip}", sigX, sigY + 79f, paint)

            drawFooter(canvas, paint, stamp)
            doc.finishPage(page)
        }
    }

    private fun drawWrappedText(
        canvas: Canvas,
        paint: Paint,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        lineHeight: Float
    ): Float {
        val words = text.split(" ")
        var line = ""
        var y = startY
        words.forEach { w ->
            val candidate = if (line.isEmpty()) w else "$line $w"
            if (paint.measureText(candidate) > maxWidth && line.isNotEmpty()) {
                canvas.drawText(line, x, y, paint)
                line = w
                y += lineHeight
            } else {
                line = candidate
            }
        }
        if (line.isNotEmpty()) {
            canvas.drawText(line, x, y, paint)
            y += lineHeight
        }
        return y
    }

    private fun drawSignatureBlock(canvas: Canvas, paint: Paint, eff: TeacherProfile, startY: Float) {
        if (startY > A4_H - 115f) return
        paint.color = InkText
        paint.textSize = 8.4f
        paint.textAlign = Paint.Align.LEFT
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        canvas.drawText("Mengetahui,", MARGIN_X, startY, paint)
        canvas.drawText("Kepala Sekolah", MARGIN_X, startY + 11f, paint)
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText(eff.principalName, MARGIN_X, startY + 46f, paint)
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        canvas.drawText("NIP. ${eff.principalNip}", MARGIN_X, startY + 57f, paint)

        val rightX = A4_W - MARGIN_X - 165f
        canvas.drawText("Gondang, ${DateTimeUtil.todayDisplayLong()}", rightX, startY, paint)
        canvas.drawText("Guru Bahasa Indonesia", rightX, startY + 11f, paint)
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText(eff.teacherName, rightX, startY + 46f, paint)
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        canvas.drawText("NIP. ${eff.teacherNip}", rightX, startY + 57f, paint)
    }

    private fun drawFooter(canvas: Canvas, paint: Paint, stamp: String) {
        val fy = A4_H - 22f
        paint.color = Border
        paint.strokeWidth = 0.7f
        canvas.drawLine(MARGIN_X, fy - 11f, A4_W - MARGIN_X, fy - 11f, paint)
        paint.color = InkBlue
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        paint.textSize = 7.4f
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText(AppMetadata.footerCopyrightText(), MARGIN_X, fy, paint)
        paint.color = Muted
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(stamp, A4_W - MARGIN_X, fy, paint)
        paint.textAlign = Paint.Align.LEFT
    }

    private fun launchPdf(
        context: Context,
        jobName: String,
        build: (PdfDocument) -> Unit
    ) {
        val activity = context.findActivity()
        if (activity == null) {
            Toast.makeText(context, "Tidak dapat membuka layanan cetak pada konteks ini.", Toast.LENGTH_SHORT).show()
            return
        }
        val printManager = activity.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
            private var doc: PdfDocument? = null
            override fun onLayout(
                oldAttributes: PrintAttributes?, newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?, callback: LayoutResultCallback?, extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) { callback?.onLayoutCancelled(); return }
                doc?.close()
                doc = PdfDocument().also(build)
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(doc?.pages?.size ?: 1)
                    .build()
                callback?.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?, destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?, callback: WriteResultCallback?
            ) {
                try {
                    destination?.let { pfd -> FileOutputStream(pfd.fileDescriptor).use { doc?.writeTo(it) } }
                    callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback?.onWriteFailed(e.localizedMessage)
                } finally {
                    doc?.close(); doc = null
                }
            }
        }
        val attrs = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4.asPortrait())
            .build()
        printManager.print(jobName, adapter, attrs)
    }
}
