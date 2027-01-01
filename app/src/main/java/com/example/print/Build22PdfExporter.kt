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

data class KktpTopicSummary(
    val title: String,
    val totalStudents: Int,
    val passedCount: Int,
    val remedialCount: Int,
    val enrichmentCount: Int,
    val averageScore: Int
)

/**
 * Eksportir PDF Build 22 (v2.9.0):
 * 1) Batch Piagam Juara & Sertifikat Literasi (Landscape A4) — v2.24
 * 2) Daftar Hadir & Berita Acara Ruang Ujian sinkron Label Meja (2 hal. A4) — v2.25
 * 3) Laporan Analisis Ketercapaian KKTP & Rencana Tindak Lanjut (RTL) — v2.26
 */
object Build22PdfExporter {
    private const val A4_W = 595
    private const val A4_H = 842
    private const val A4_LW = 842
    private const val A4_LH = 595
    private const val MARGIN_X = 34f

    private val InkBlue = Color.rgb(27, 54, 93)
    private val InkDeep = Color.rgb(18, 36, 63)
    private val InkText = Color.rgb(30, 36, 48)
    private val Muted = Color.rgb(91, 100, 114)
    private val Border = Color.rgb(185, 194, 206)
    private val Gold = Color.rgb(156, 122, 44)
    private val GoldLight = Color.rgb(246, 235, 208)
    private val Zebra = Color.rgb(245, 247, 250)
    private val ReadyGreen = Color.rgb(21, 101, 69)
    private val DangerRed = Color.rgb(179, 38, 30)
    private val LocaleId = Locale("id", "ID")

    fun printCertificateBatchPdf(
        context: Context,
        profile: TeacherProfile?,
        items: List<AchievementRecord>,
        prefixNo: String = "421.3"
    ) {
        if (items.isEmpty()) {
            Toast.makeText(context, "Belum ada catatan prestasi untuk dibuat piagam.", Toast.LENGTH_SHORT).show()
            return
        }
        val eff = SchoolIdentity.effective(profile, context)
        val stamp = DateTimeUtil.nowDownloadTimestamp()
        val year = AppMetadata.currentYear()

        launchPdf(context, "Piagam_Batch_Prestasi_BI", landscape = true) { doc ->
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            items.forEachIndexed { idx, a ->
                val page = doc.startPage(PdfDocument.PageInfo.Builder(A4_LW, A4_LH, idx + 1).create())
                val canvas = page.canvas

                // Cream subtle inner background
                paint.style = Paint.Style.FILL
                paint.color = Color.rgb(253, 251, 245)
                canvas.drawRect(0f, 0f, A4_LW.toFloat(), A4_LH.toFloat(), paint)

                // Double ornate border (Navy outer, Gold inner)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 6f
                paint.color = InkBlue
                canvas.drawRect(22f, 22f, A4_LW - 22f, A4_LH - 22f, paint)
                paint.strokeWidth = 2f
                paint.color = Gold
                canvas.drawRect(32f, 32f, A4_LW - 32f, A4_LH - 32f, paint)

                // Corner flourishes
                val corner = 18f
                listOf(
                    floatArrayOf(38f, 38f, 1f, 1f),
                    floatArrayOf(A4_LW - 38f, 38f, -1f, 1f),
                    floatArrayOf(38f, A4_LH - 38f, 1f, -1f),
                    floatArrayOf(A4_LW - 38f, A4_LH - 38f, -1f, -1f)
                ).forEach { (cx, cy, dx, dy) ->
                    canvas.drawLine(cx, cy, cx + corner * dx, cy, paint)
                    canvas.drawLine(cx, cy, cx, cy + corner * dy, paint)
                }

                // Header
                paint.style = Paint.Style.FILL
                paint.textAlign = Paint.Align.CENTER
                paint.color = InkDeep
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                paint.textSize = 10.5f
                canvas.drawText("${eff.governmentName} • ${eff.departmentName}", A4_LW / 2f, 68f, paint)
                paint.textSize = 13f
                canvas.drawText(eff.schoolName, A4_LW / 2f, 86f, paint)

                // Title
                paint.color = InkBlue
                paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                paint.textSize = 36f
                canvas.drawText("PIAGAM PENGHARGAAN", A4_LW / 2f, 142f, paint)

                // Number pill
                val certNo = "Nomor: $prefixNo/${String.format(LocaleId, "%03d", idx + 1)}/PIAGAM-BI/$year"
                paint.color = GoldLight
                canvas.drawRoundRect(RectF(A4_LW / 2f - 150f, 155f, A4_LW / 2f + 150f, 179f), 12f, 12f, paint)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 1f
                paint.color = Gold
                canvas.drawRoundRect(RectF(A4_LW / 2f - 150f, 155f, A4_LW / 2f + 150f, 179f), 12f, 12f, paint)
                paint.style = Paint.Style.FILL
                paint.color = InkDeep
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                paint.textSize = 10.5f
                canvas.drawText(certNo, A4_LW / 2f, 171f, paint)

                // Body
                paint.color = Muted
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                paint.textSize = 12f
                canvas.drawText("Diberikan dengan bangga kepada:", A4_LW / 2f, 214f, paint)

                paint.color = InkBlue
                paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
                paint.textSize = 30f
                canvas.drawText(a.studentName.take(36), A4_LW / 2f, 256f, paint)
                paint.color = Gold
                paint.strokeWidth = 1.6f
                canvas.drawLine(A4_LW / 2f - 180f, 266f, A4_LW / 2f + 180f, 266f, paint)

                paint.color = InkText
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                paint.textSize = 13f
                canvas.drawText("Kelas ${a.classGroup}", A4_LW / 2f, 288f, paint)

                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                paint.textSize = 12.5f
                canvas.drawText("Atas prestasi gemilang sebagai:", A4_LW / 2f, 320f, paint)

                paint.color = Gold
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                paint.textSize = 18f
                canvas.drawText("${a.rank.uppercase(LocaleId)} — ${a.competitionName.uppercase(LocaleId)}".take(58), A4_LW / 2f, 348f, paint)

                paint.color = Muted
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                paint.textSize = 11f
                val orgPart = if (a.organizer.isNotBlank()) " • Penyelenggara: ${a.organizer}" else ""
                canvas.drawText(
                    "Kategori ${a.category} • Tingkat ${a.level} • ${DateTimeUtil.formatIsoToDisplay(a.dateIso)}$orgPart",
                    A4_LW / 2f,
                    374f,
                    paint
                )

                // Signatures
                val sigY = 438f
                paint.color = InkText
                paint.textSize = 10.5f
                paint.textAlign = Paint.Align.LEFT
                canvas.drawText("Mengetahui,", 96f, sigY, paint)
                canvas.drawText("Kepala ${eff.schoolName}", 96f, sigY + 14f, paint)
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                canvas.drawText(eff.principalName, 96f, sigY + 66f, paint)
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                paint.textSize = 9.5f
                canvas.drawText("NIP. ${eff.principalNip}", 96f, sigY + 79f, paint)

                val rx = A4_LW - 280f
                paint.textSize = 10.5f
                canvas.drawText("Gondang, ${DateTimeUtil.todayDisplayLong()}", rx, sigY, paint)
                canvas.drawText("Guru Pembina Bahasa Indonesia", rx, sigY + 14f, paint)
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                canvas.drawText(eff.teacherName, rx, sigY + 66f, paint)
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                paint.textSize = 9.5f
                canvas.drawText("NIP. ${eff.teacherNip}", rx, sigY + 79f, paint)

                // Footer inside safe margin
                drawFooter(canvas, paint, A4_LW, A4_LH - 42f, stamp)
                doc.finishPage(page)
            }
        }
    }

    fun printExamAttendanceAndMinutesPdf(
        context: Context,
        profile: TeacherProfile?,
        students: List<StudentRecord>,
        examName: String,
        roomName: String
    ) {
        val eff = SchoolIdentity.effective(profile, context)
        val stamp = DateTimeUtil.nowDownloadTimestamp()
        val year = AppMetadata.currentYear()

        launchPdf(context, "Hadir_BA_${roomName.replace(Regex("[^a-zA-Z0-9]+"), "_")}", landscape = false) { doc ->
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            var pageNum = 1
            var page = doc.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, pageNum).create())
            var canvas = page.canvas

            var y = KopSuratHelper.drawOfficialKop(
                context, canvas, paint, A4_W, MARGIN_X, 26f, eff,
                subtitleLine = "DAFTAR HADIR PESERTA UJIAN • ${roomName.uppercase(LocaleId)}"
            )
            paint.textAlign = Paint.Align.CENTER
            paint.color = InkBlue
            paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            paint.textSize = 11.5f
            canvas.drawText(examName.uppercase(LocaleId), A4_W / 2f, y + 6f, paint)
            y += 18f
            paint.color = Muted
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            paint.textSize = 8f
            canvas.drawText(
                "Ruang: $roomName • Jumlah Peserta: ${students.size} siswa • TP ${eff.academicYear} (Semester ${eff.semester})",
                A4_W / 2f, y, paint
            )
            y += 14f

            val tableW = A4_W - MARGIN_X * 2f
            fun drawTableHeader(topY: Float) {
                paint.style = Paint.Style.FILL
                paint.color = InkBlue
                canvas.drawRect(MARGIN_X, topY, MARGIN_X + tableW, topY + 22f, paint)
                paint.textAlign = Paint.Align.LEFT
                paint.color = Color.WHITE
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                paint.textSize = 7.6f
                canvas.drawText("Bangku", MARGIN_X + 4f, topY + 14f, paint)
                canvas.drawText("No. Peserta", MARGIN_X + 44f, topY + 14f, paint)
                canvas.drawText("Nama Lengkap Siswa", MARGIN_X + 122f, topY + 14f, paint)
                canvas.drawText("Kelas", MARGIN_X + 305f, topY + 14f, paint)
                canvas.drawText("Tanda Tangan", MARGIN_X + 362f, topY + 14f, paint)
                canvas.drawText("Ket.", MARGIN_X + 478f, topY + 14f, paint)
            }
            drawTableHeader(y)
            y += 22f

            students.forEachIndexed { idx, st ->
                if (y > A4_H - 110f) {
                    drawFooter(canvas, paint, A4_W, A4_H - 18f, stamp)
                    doc.finishPage(page)
                    pageNum += 1
                    page = doc.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, pageNum).create())
                    canvas = page.canvas
                    y = 38f
                    drawTableHeader(y)
                    y += 22f
                }
                val rowH = 24f
                if (idx % 2 == 1) {
                    paint.style = Paint.Style.FILL
                    paint.color = Zebra
                    canvas.drawRect(MARGIN_X, y, MARGIN_X + tableW, y + rowH, paint)
                }
                paint.style = Paint.Style.STROKE
                paint.color = Border
                paint.strokeWidth = 0.6f
                canvas.drawRect(MARGIN_X, y, MARGIN_X + tableW, y + rowH, paint)

                val no = idx + 1
                paint.style = Paint.Style.FILL
                paint.color = InkBlue
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                paint.textSize = 7.8f
                paint.textAlign = Paint.Align.LEFT
                canvas.drawText(String.format(LocaleId, "%02d", no), MARGIN_X + 12f, y + 15f, paint)
                paint.color = InkText
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                canvas.drawText("${String.format(LocaleId, "%03d", no)}/BI/$year", MARGIN_X + 44f, y + 15f, paint)
                canvas.drawText(st.fullName.take(30), MARGIN_X + 122f, y + 15f, paint)
                canvas.drawText(st.classGroup, MARGIN_X + 305f, y + 15f, paint)

                // Zig-zag signature numbering
                val sigX = if (no % 2 == 1) MARGIN_X + 362f else MARGIN_X + 416f
                paint.color = Muted
                paint.textSize = 7.2f
                canvas.drawText("$no. ..............", sigX, y + 16f, paint)
                y += rowH
            }

            drawDualSignatures(canvas, paint, eff, y + 20f, "Pengawas Ruang,", "Guru Bahasa Indonesia,")
            drawFooter(canvas, paint, A4_W, A4_H - 18f, stamp)
            doc.finishPage(page)

            // Page 2: Berita Acara Pelaksanaan Ujian
            val baPage = doc.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, pageNum + 1).create())
            val ba = baPage.canvas
            var by = KopSuratHelper.drawOfficialKop(
                context, ba, paint, A4_W, MARGIN_X, 26f, eff,
                subtitleLine = "BERITA ACARA PELAKSANAAN UJIAN • ${roomName.uppercase(LocaleId)}"
            )
            paint.textAlign = Paint.Align.CENTER
            paint.color = InkBlue
            paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            paint.textSize = 13f
            ba.drawText("BERITA ACARA PELAKSANAAN ASESMEN", A4_W / 2f, by + 10f, paint)
            by += 32f

            paint.textAlign = Paint.Align.LEFT
            paint.color = InkText
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            paint.textSize = 9.8f
            val lines = listOf(
                "Pada hari ini, .........................., tanggal ${DateTimeUtil.todayDisplayLong()}, telah diselenggarakan:",
                "    1. Nama Ujian / Asesmen : $examName",
                "    2. Mata Pelajaran             : Bahasa Indonesia (Fase D)",
                "    3. Ruang Ujian                 : $roomName",
                "    4. Waktu Pelaksanaan      : pukul .......... WIB s.d. .......... WIB",
                "    5. Jumlah Peserta Seharusnya : ${students.size} orang",
                "    6. Jumlah Peserta Hadir           : .......... orang",
                "    7. Jumlah Peserta Tidak Hadir  : .......... orang (No. Bangku: ..........................................)",
                "",
                "Catatan kejadian khusus selama pelaksanaan ujian berlangsung:"
            )
            lines.forEach { ln ->
                ba.drawText(ln, MARGIN_X + 6f, by, paint)
                by += 22f
            }

            // Box for notes
            paint.style = Paint.Style.STROKE
            paint.color = Border
            paint.strokeWidth = 1f
            ba.drawRoundRect(RectF(MARGIN_X + 6f, by, A4_W - MARGIN_X - 6f, by + 120f), 6f, 6f, paint)
            paint.color = Muted
            paint.textSize = 8f
            for (k in 1..4) {
                ba.drawLine(MARGIN_X + 18f, by + k * 24f, A4_W - MARGIN_X - 18f, by + k * 24f, paint)
            }
            by += 145f

            paint.style = Paint.Style.FILL
            paint.color = InkText
            paint.textSize = 9.5f
            ba.drawText("Demikian berita acara ini dibuat dengan sebenarnya untuk dipergunakan sebagaimana mestinya.", MARGIN_X + 6f, by, paint)

            drawDualSignatures(ba, paint, eff, by + 32f, "Mengetahui, Kepala Sekolah", "Pengawas Ruang Ujian")
            drawFooter(ba, paint, A4_W, A4_H - 18f, stamp)
            doc.finishPage(baPage)
        }
    }

    fun printKktpRtlReportPdf(
        context: Context,
        profile: TeacherProfile?,
        classGroup: String,
        kktp: Int,
        topics: List<KktpTopicSummary>,
        remedialList: List<String>,
        enrichmentList: List<String>,
        rtlText: String
    ) {
        val eff = SchoolIdentity.effective(profile, context)
        val stamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "KKTP_RTL_${classGroup.replace(Regex("[^a-zA-Z0-9]+"), "_")}", landscape = false) { doc ->
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            var pageNum = 1
            var page = doc.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, pageNum).create())
            var canvas = page.canvas
            var y = KopSuratHelper.drawOfficialKop(
                context, canvas, paint, A4_W, MARGIN_X, 26f, eff,
                subtitleLine = "ANALISIS KETERCAPAIAN KKTP & RENCANA TINDAK LANJUT (RTL)"
            )
            paint.textAlign = Paint.Align.CENTER
            paint.color = InkBlue
            paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            paint.textSize = 11.5f
            canvas.drawText("KELAS: $classGroup • BATAS KKTP: $kktp", A4_W / 2f, y + 6f, paint)
            y += 22f

            val tableW = A4_W - MARGIN_X * 2f
            paint.style = Paint.Style.FILL
            paint.color = InkBlue
            canvas.drawRect(MARGIN_X, y, MARGIN_X + tableW, y + 22f, paint)
            paint.textAlign = Paint.Align.LEFT
            paint.color = Color.WHITE
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            paint.textSize = 7.6f
            canvas.drawText("Materi / Asesmen", MARGIN_X + 6f, y + 14f, paint)
            canvas.drawText("Siswa", MARGIN_X + 240f, y + 14f, paint)
            canvas.drawText("Rata2", MARGIN_X + 292f, y + 14f, paint)
            canvas.drawText("Tuntas", MARGIN_X + 344f, y + 14f, paint)
            canvas.drawText("Remedial", MARGIN_X + 398f, y + 14f, paint)
            canvas.drawText("Pengayaan", MARGIN_X + 462f, y + 14f, paint)
            y += 22f

            topics.forEachIndexed { idx, t ->
                if (idx % 2 == 1) {
                    paint.style = Paint.Style.FILL
                    paint.color = Zebra
                    canvas.drawRect(MARGIN_X, y, MARGIN_X + tableW, y + 22f, paint)
                }
                paint.style = Paint.Style.STROKE
                paint.color = Border
                paint.strokeWidth = 0.6f
                canvas.drawRect(MARGIN_X, y, MARGIN_X + tableW, y + 22f, paint)

                paint.style = Paint.Style.FILL
                paint.color = InkText
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                paint.textSize = 7.6f
                canvas.drawText(t.title.take(36), MARGIN_X + 6f, y + 14f, paint)
                canvas.drawText("${t.totalStudents}", MARGIN_X + 246f, y + 14f, paint)
                paint.color = if (t.averageScore >= kktp) ReadyGreen else DangerRed
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                canvas.drawText("${t.averageScore}", MARGIN_X + 298f, y + 14f, paint)
                paint.color = InkText
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                canvas.drawText("${t.passedCount}", MARGIN_X + 350f, y + 14f, paint)
                canvas.drawText("${t.remedialCount}", MARGIN_X + 408f, y + 14f, paint)
                canvas.drawText("${t.enrichmentCount}", MARGIN_X + 474f, y + 14f, paint)
                y += 22f
            }

            y += 14f
            paint.color = InkBlue
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            paint.textSize = 9f
            canvas.drawText("Daftar Remedial: ${remedialList.joinToString(", ").ifBlank { "Nihil (Semua Tuntas)" }}".take(95), MARGIN_X, y, paint)
            y += 14f
            paint.color = ReadyGreen
            canvas.drawText("Daftar Pengayaan: ${enrichmentList.joinToString(", ").ifBlank { "Nihil" }}".take(95), MARGIN_X, y, paint)
            y += 20f

            paint.color = InkBlue
            paint.textSize = 9.5f
            canvas.drawText("RENCANA TINDAK LANJUT (RTL)", MARGIN_X, y, paint)
            y += 14f

            paint.color = InkText
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            paint.textSize = 8.4f
            wrapText(rtlText.ifBlank { "Belum ada catatan RTL." }, 92).forEach { ln ->
                if (y > A4_H - 108f) {
                    drawFooter(canvas, paint, A4_W, A4_H - 18f, stamp)
                    doc.finishPage(page)
                    pageNum += 1
                    page = doc.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, pageNum).create())
                    canvas = page.canvas
                    y = 38f
                }
                canvas.drawText(ln, MARGIN_X, y, paint)
                y += 13f
            }

            drawDualSignatures(canvas, paint, eff, y + 18f, "Mengetahui, Kepala Sekolah", "Guru Bahasa Indonesia")
            drawFooter(canvas, paint, A4_W, A4_H - 18f, stamp)
            doc.finishPage(page)
        }
    }

    private fun wrapText(text: String, maxChars: Int): List<String> {
        val out = mutableListOf<String>()
        text.lines().forEach { para ->
            if (para.isBlank()) {
                out.add("")
                return@forEach
            }
            var cur = StringBuilder()
            para.split(" ").forEach { w ->
                if (cur.length + w.length + 1 > maxChars && cur.isNotEmpty()) {
                    out.add(cur.toString())
                    cur = StringBuilder(w)
                } else {
                    if (cur.isNotEmpty()) cur.append(' ')
                    cur.append(w)
                }
            }
            if (cur.isNotEmpty()) out.add(cur.toString())
        }
        return out
    }

    private fun drawDualSignatures(
        canvas: Canvas,
        paint: Paint,
        eff: TeacherProfile,
        startY: Float,
        leftTitle: String,
        rightTitle: String
    ) {
        val y = startY.coerceAtMost(A4_H - 96f)
        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.LEFT
        paint.color = InkText
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        paint.textSize = 8.2f
        val rx = A4_W - MARGIN_X - 185f
        canvas.drawText(leftTitle, MARGIN_X + 6f, y, paint)
        canvas.drawText("Gondang, ${DateTimeUtil.todayDisplayLong()}", rx, y, paint)
        canvas.drawText(rightTitle, rx, y + 11f, paint)
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText(eff.principalName, MARGIN_X + 6f, y + 50f, paint)
        canvas.drawText(eff.teacherName, rx, y + 50f, paint)
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        paint.textSize = 7.5f
        canvas.drawText("NIP. ${eff.principalNip}", MARGIN_X + 6f, y + 60f, paint)
        canvas.drawText("NIP. ${eff.teacherNip}", rx, y + 60f, paint)
    }

    private fun drawFooter(canvas: Canvas, paint: Paint, pageW: Int, fy: Float, stamp: String) {
        paint.style = Paint.Style.FILL
        paint.color = Border
        canvas.drawLine(MARGIN_X, fy - 11f, pageW - MARGIN_X, fy - 11f, paint)
        paint.color = Muted
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        paint.textSize = 7.4f
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText(AppMetadata.footerCopyrightText(), MARGIN_X, fy, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(stamp, pageW - MARGIN_X, fy, paint)
        paint.textAlign = Paint.Align.LEFT
    }

    private fun launchPdf(
        context: Context,
        jobName: String,
        landscape: Boolean,
        build: (PdfDocument) -> Unit
    ) {
        val activity = context.findActivity()
        if (activity == null) {
            Toast.makeText(context, "Layanan cetak PDF tidak tersedia.", Toast.LENGTH_SHORT).show()
            return
        }
        val doc = PdfDocument()
        build(doc)
        val printManager = activity.getSystemService(Context.PRINT_SERVICE) as PrintManager
        val media = if (landscape) PrintAttributes.MediaSize.ISO_A4.asLandscape() else PrintAttributes.MediaSize.ISO_A4
        val attrs = PrintAttributes.Builder()
            .setMediaSize(media)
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
