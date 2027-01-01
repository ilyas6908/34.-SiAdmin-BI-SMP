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
import android.widget.Toast
import com.example.core.AchievementRecord
import com.example.core.AppMetadata
import com.example.core.DateTimeUtil
import com.example.core.SchoolIdentity
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.data.findActivity
import java.io.FileOutputStream
import java.util.Locale

/**
 * Eksportir PDF Build 21 (v2.8.0):
 * 1) Label Nama Meja, Nomor Bangku (12/halaman A4) & Denah Pengawas Ruang Ujian
 * 2) Rekap Prestasi & Kejuaraan Bahasa Indonesia (PDF untuk Kepala Sekolah)
 */
object Build21PdfExporter {
    private const val A4_W = 595
    private const val A4_H = 842
    private const val MARGIN_X = 34f

    private val InkBlue = Color.rgb(27, 54, 93)
    private val InkText = Color.rgb(30, 36, 48)
    private val Muted = Color.rgb(91, 100, 114)
    private val Border = Color.rgb(185, 194, 206)
    private val Gold = Color.rgb(156, 122, 44)
    private val Zebra = Color.rgb(245, 247, 250)
    private val AccentFill = Color.rgb(235, 241, 250)
    private val LocaleId = Locale("id", "ID")

    fun printDeskLabelsAndRoomPdf(
        context: Context,
        profile: TeacherProfile?,
        students: List<StudentRecord>,
        examName: String,
        roomName: String,
        cols: Int = 4,
        includeRoomMap: Boolean = true
    ) {
        val eff = SchoolIdentity.effective(profile, context)
        val stamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "Label_Meja_${roomName.replace(Regex("[^a-zA-Z0-9]+"), "_")}") { doc ->
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            var pageNum = 1
            val perPage = 12 // 2 kolom × 6 baris
            val gapX = 12f
            val gapY = 10f
            val cardW = (A4_W - MARGIN_X * 2f - gapX) / 2f
            val cardH = (A4_H - 94f - gapY * 5f) / 6f

            val chunks = if (students.isEmpty()) listOf(emptyList()) else students.chunked(perPage)
            chunks.forEachIndexed { pageIdx, batch ->
                val page = doc.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, pageNum++).create())
                val canvas = page.canvas

                paint.style = Paint.Style.FILL
                paint.textAlign = Paint.Align.CENTER
                paint.color = InkBlue
                paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                paint.textSize = 11f
                canvas.drawText(
                    "LABEL NAMA MEJA & NOMOR BANGKU — ${roomName.uppercase(LocaleId)}",
                    A4_W / 2f,
                    28f,
                    paint
                )
                paint.color = Muted
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                paint.textSize = 7.6f
                canvas.drawText("${eff.schoolName} • $examName • Gunting mengikuti garis tepi", A4_W / 2f, 40f, paint)

                batch.forEachIndexed { i, st ->
                    val globalNo = pageIdx * perPage + i + 1
                    val col = i % 2
                    val row = i / 2
                    val x = MARGIN_X + col * (cardW + gapX)
                    val y = 52f + row * (cardH + gapY)

                    // Outer border
                    paint.style = Paint.Style.STROKE
                    paint.strokeWidth = 1.2f
                    paint.color = InkBlue
                    canvas.drawRoundRect(RectF(x, y, x + cardW, y + cardH), 6f, 6f, paint)

                    // Top bar
                    paint.style = Paint.Style.FILL
                    paint.color = AccentFill
                    canvas.drawRect(x + 1f, y + 1f, x + cardW - 1f, y + 20f, paint)

                    paint.textAlign = Paint.Align.LEFT
                    paint.color = InkBlue
                    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    paint.textSize = 7.2f
                    canvas.drawText(roomName.uppercase(LocaleId), x + 8f, y + 13f, paint)

                    paint.textAlign = Paint.Align.RIGHT
                    paint.color = Gold
                    paint.textSize = 7.5f
                    canvas.drawText("NO. BANGKU: ${String.format(LocaleId, "%02d", globalNo)}", x + cardW - 8f, y + 13f, paint)

                    // Big Seat Number Badge
                    paint.style = Paint.Style.FILL
                    paint.color = InkBlue
                    canvas.drawRoundRect(RectF(x + 8f, y + 28f, x + 54f, y + cardH - 12f), 5f, 5f, paint)
                    paint.textAlign = Paint.Align.CENTER
                    paint.color = Color.WHITE
                    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    paint.textSize = 18f
                    canvas.drawText(String.format(LocaleId, "%02d", globalNo), x + 31f, y + cardH / 2f + 13f, paint)

                    // Student details
                    paint.textAlign = Paint.Align.LEFT
                    paint.color = InkText
                    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    paint.textSize = 9.4f
                    canvas.drawText(st.fullName.take(26), x + 64f, y + 42f, paint)

                    paint.color = Muted
                    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                    paint.textSize = 7.8f
                    canvas.drawText("NISN: ${st.nisn.ifBlank { "-" }}", x + 64f, y + 57f, paint)
                    canvas.drawText("Kelas: ${st.classGroup}", x + 64f, y + 70f, paint)
                    canvas.drawText("No. Peserta: ${String.format(LocaleId, "%03d", globalNo)}/BI/${AppMetadata.currentYear()}", x + 64f, y + 83f, paint)
                }

                drawFooter(canvas, paint, stamp)
                doc.finishPage(page)
            }

            // Room Seating Map Page
            if (includeRoomMap && students.isNotEmpty()) {
                val page = doc.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, pageNum).create())
                val canvas = page.canvas
                var y = KopSuratHelper.drawOfficialKop(
                    context, canvas, paint, A4_W, MARGIN_X, 26f, eff,
                    subtitleLine = "DENAH PENGAWAS & TEMPAT DUDUK RUANG UJIAN • ${roomName.uppercase(LocaleId)}"
                )

                paint.textAlign = Paint.Align.CENTER
                paint.color = InkBlue
                paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                paint.textSize = 11.5f
                canvas.drawText(examName.uppercase(LocaleId), A4_W / 2f, y + 6f, paint)
                y += 22f

                // Front teacher desk
                paint.style = Paint.Style.FILL
                paint.color = AccentFill
                canvas.drawRect(MARGIN_X + 120f, y, A4_W - MARGIN_X - 120f, y + 26f, paint)
                paint.style = Paint.Style.STROKE
                paint.color = InkBlue
                canvas.drawRect(MARGIN_X + 120f, y, A4_W - MARGIN_X - 120f, y + 26f, paint)
                paint.style = Paint.Style.FILL
                paint.color = InkBlue
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                paint.textSize = 8.4f
                canvas.drawText("MEJA PENGAWAS / PAPAN TULIS", A4_W / 2f, y + 16f, paint)
                y += 40f

                val safeCols = cols.coerceIn(2, 5)
                val rows = (students.size + safeCols - 1) / safeCols
                val cellGap = 8f
                val cellW = (A4_W - MARGIN_X * 2f - cellGap * (safeCols - 1)) / safeCols
                val cellH = ((A4_H - y - 126f) / rows.coerceAtLeast(1) - cellGap).coerceIn(42f, 64f)

                students.forEachIndexed { idx, st ->
                    val r = idx / safeCols
                    val c = idx % safeCols
                    val cx = MARGIN_X + c * (cellW + cellGap)
                    val cy = y + r * (cellH + cellGap)

                    paint.style = Paint.Style.STROKE
                    paint.color = Border
                    paint.strokeWidth = 0.9f
                    canvas.drawRoundRect(RectF(cx, cy, cx + cellW, cy + cellH), 5f, 5f, paint)

                    paint.style = Paint.Style.FILL
                    paint.color = InkBlue
                    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    paint.textSize = 7.4f
                    paint.textAlign = Paint.Align.CENTER
                    canvas.drawText("Bangku ${String.format(LocaleId, "%02d", idx + 1)}", cx + cellW / 2f, cy + 14f, paint)

                    paint.color = InkText
                    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    paint.textSize = 7.6f
                    canvas.drawText(st.fullName.take(16), cx + cellW / 2f, cy + 28f, paint)
                    paint.color = Muted
                    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                    paint.textSize = 6.8f
                    canvas.drawText(st.classGroup, cx + cellW / 2f, cy + 39f, paint)
                }

                drawSignatureBlock(canvas, paint, eff, A4_H - 96f)
                drawFooter(canvas, paint, stamp)
                doc.finishPage(page)
            }
        }
    }

    fun printAchievementReportPdf(
        context: Context,
        profile: TeacherProfile?,
        items: List<AchievementRecord>
    ) {
        val eff = SchoolIdentity.effective(profile, context)
        val stamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "Rekap_Prestasi_BI_SMP") { doc ->
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            var pageNum = 1
            var page = doc.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, pageNum).create())
            var canvas = page.canvas
            var y = KopSuratHelper.drawOfficialKop(
                context, canvas, paint, A4_W, MARGIN_X, 26f, eff,
                subtitleLine = "REKAP PRESTASI & KEJUARAAN BAHASA INDONESIA • TP ${eff.academicYear}"
            )

            paint.textAlign = Paint.Align.CENTER
            paint.color = InkBlue
            paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            paint.textSize = 12f
            canvas.drawText("LAPORAN PRESTASI & KEJUARAAN SISWA", A4_W / 2f, y + 6f, paint)
            y += 22f

            val tableW = A4_W - MARGIN_X * 2f
            paint.style = Paint.Style.FILL
            paint.color = InkBlue
            canvas.drawRect(MARGIN_X, y, MARGIN_X + tableW, y + 22f, paint)
            paint.textAlign = Paint.Align.LEFT
            paint.color = Color.WHITE
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            paint.textSize = 7.8f
            canvas.drawText("No", MARGIN_X + 5f, y + 14f, paint)
            canvas.drawText("Nama Siswa / Kelas", MARGIN_X + 26f, y + 14f, paint)
            canvas.drawText("Nama Lomba / Kategori", MARGIN_X + 165f, y + 14f, paint)
            canvas.drawText("Peringkat", MARGIN_X + 345f, y + 14f, paint)
            canvas.drawText("Tingkat & Tgl", MARGIN_X + 422f, y + 14f, paint)
            y += 22f

            items.forEachIndexed { idx, a ->
                if (y > A4_H - 108f) {
                    drawFooter(canvas, paint, stamp)
                    doc.finishPage(page)
                    pageNum += 1
                    page = doc.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, pageNum).create())
                    canvas = page.canvas
                    y = 40f
                }
                val rowH = 34f
                if (idx % 2 == 1) {
                    paint.style = Paint.Style.FILL
                    paint.color = Zebra
                    canvas.drawRect(MARGIN_X, y, MARGIN_X + tableW, y + rowH, paint)
                }
                paint.style = Paint.Style.STROKE
                paint.color = Border
                paint.strokeWidth = 0.6f
                canvas.drawRect(MARGIN_X, y, MARGIN_X + tableW, y + rowH, paint)

                paint.style = Paint.Style.FILL
                paint.color = InkText
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                paint.textSize = 7.8f
                canvas.drawText("${idx + 1}", MARGIN_X + 5f, y + 15f, paint)
                canvas.drawText(a.studentName.take(24), MARGIN_X + 26f, y + 13f, paint)
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                paint.color = Muted
                paint.textSize = 7.0f
                canvas.drawText(a.classGroup, MARGIN_X + 26f, y + 24f, paint)

                paint.color = InkText
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                paint.textSize = 7.8f
                canvas.drawText(a.competitionName.take(30), MARGIN_X + 165f, y + 13f, paint)
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                paint.color = Muted
                paint.textSize = 7.0f
                canvas.drawText("${a.category}${if (a.organizer.isNotBlank()) " • ${a.organizer}" else ""}".take(34), MARGIN_X + 165f, y + 24f, paint)

                paint.color = Gold
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                paint.textSize = 7.8f
                canvas.drawText(a.rank, MARGIN_X + 345f, y + 16f, paint)

                paint.color = InkText
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                paint.textSize = 7.2f
                canvas.drawText(a.level, MARGIN_X + 422f, y + 13f, paint)
                paint.color = Muted
                canvas.drawText(DateTimeUtil.formatIsoToDisplay(a.dateIso), MARGIN_X + 422f, y + 24f, paint)
                y += rowH
            }

            drawSignatureBlock(canvas, paint, eff, y + 22f)
            drawFooter(canvas, paint, stamp)
            doc.finishPage(page)
        }
    }

    private fun drawSignatureBlock(canvas: Canvas, paint: Paint, eff: TeacherProfile, startY: Float) {
        val y = startY.coerceAtMost(A4_H - 96f)
        paint.textAlign = Paint.Align.LEFT
        paint.style = Paint.Style.FILL
        paint.color = InkText
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        paint.textSize = 8.2f
        val rightX = A4_W - MARGIN_X - 180f
        canvas.drawText("Mengetahui,", MARGIN_X + 8f, y, paint)
        canvas.drawText("Kepala Sekolah", MARGIN_X + 8f, y + 11f, paint)
        canvas.drawText("Gondang, ${DateTimeUtil.todayDisplayLong()}", rightX, y, paint)
        canvas.drawText("Guru Bahasa Indonesia", rightX, y + 11f, paint)
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText(eff.principalName, MARGIN_X + 8f, y + 50f, paint)
        canvas.drawText(eff.teacherName, rightX, y + 50f, paint)
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        paint.textSize = 7.6f
        canvas.drawText("NIP. ${eff.principalNip}", MARGIN_X + 8f, y + 60f, paint)
        canvas.drawText("NIP. ${eff.teacherNip}", rightX, y + 60f, paint)
    }

    private fun drawFooter(canvas: Canvas, paint: Paint, stamp: String) {
        val fy = A4_H - 18f
        paint.style = Paint.Style.FILL
        paint.color = Border
        canvas.drawLine(MARGIN_X, fy - 11f, A4_W - MARGIN_X, fy - 11f, paint)
        paint.color = Muted
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        paint.textSize = 7.4f
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText(AppMetadata.footerCopyrightText(), MARGIN_X, fy, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(stamp, A4_W - MARGIN_X, fy, paint)
        paint.textAlign = Paint.Align.LEFT
    }

    private fun launchPdf(context: Context, jobName: String, build: (PdfDocument) -> Unit) {
        val activity = context.findActivity()
        if (activity == null) {
            Toast.makeText(context, "Layanan cetak PDF tidak tersedia.", Toast.LENGTH_SHORT).show()
            return
        }
        val doc = PdfDocument()
        build(doc)
        val printManager = activity.getSystemService(Context.PRINT_SERVICE) as PrintManager
        val attrs = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .build()
        printManager.print(jobName, object : PrintDocumentAdapter() {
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
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(doc.pages.size)
                    .build()
                callback?.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                if (destination == null) {
                    callback?.onWriteFailed("Tujuan berkas kosong.")
                    return
                }
                runCatching {
                    FileOutputStream(destination.fileDescriptor).use { out -> doc.writeTo(out) }
                    callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                }.onFailure { e ->
                    callback?.onWriteFailed(e.localizedMessage ?: "Gagal menulis PDF.")
                }
            }

            override fun onFinish() {
                runCatching { doc.close() }
            }
        }, attrs)
    }
}
