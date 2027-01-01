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
import com.example.core.AppMetadata
import com.example.core.CounselingLogEntry
import com.example.core.DateTimeUtil
import com.example.core.ParentMeetingRecord
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.data.TeachingJournal
import com.example.data.findActivity
import java.io.FileOutputStream

data class MonthlyPrincipalReportData(
    val monthLabel: String,
    val year: Int,
    val journalCount: Int,
    val estimatedJp: Int,
    val journals: List<TeachingJournal>,
    val hadirCount: Int,
    val sakitCount: Int,
    val izinCount: Int,
    val alphaCount: Int,
    val assessmentCount: Int,
    val averageScore: Double,
    val masteryPct: Int,
    val kktp: Int,
    val counselingLogs: List<CounselingLogEntry>,
    val parentMeetings: List<ParentMeetingRecord>
)

/**
 * Mesin cetak PDF resmi Build 15 (v2.2.0):
 * 1. Peta Panas (Heatmap) Ketuntasan per Rombel & TP/Materi (Landscape A4)
 * 2. Laporan Kinerja Bulanan Guru untuk Kepala Sekolah (Portrait A4, 1-Klik)
 */
object Build15PdfExporter {
    private const val PORT_W = 595
    private const val PORT_H = 842
    private const val LAND_W = 842
    private const val LAND_H = 595
    private const val MX = 34f

    private val InkBlue = Color.parseColor("#1B365D")
    private val InkDeep = Color.parseColor("#12243F")
    private val Gold = Color.parseColor("#9C7A2C")
    private val Cream = Color.parseColor("#F7F2E7")
    private val TextDark = Color.parseColor("#1E2430")
    private val Muted = Color.parseColor("#5B6472")
    private val Border = Color.parseColor("#D6CBB8")
    private val GreenBg = Color.parseColor("#D6F0E4")
    private val GreenFg = Color.parseColor("#13523A")
    private val BlueBg = Color.parseColor("#D7E9F7")
    private val BlueFg = Color.parseColor("#144263")
    private val RedBg = Color.parseColor("#FBDCD9")
    private val RedFg = Color.parseColor("#93271D")

    fun printMasteryHeatmapPdf(
        context: Context,
        profile: TeacherProfile?,
        classLabel: String,
        kktp: Int,
        students: List<StudentRecord>,
        topics: List<String>,
        scoreMatrix: Map<String, Map<String, Int?>>
    ) {
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "${AppMetadata.APP_NAME} - Heatmap Ketuntasan $classLabel", isLandscape = true) { pdf ->
            val maxTopicsPerPage = 10
            val topicChunks = if (topics.isEmpty()) listOf(emptyList()) else topics.chunked(maxTopicsPerPage)
            var pageNo = 1

            topicChunks.forEachIndexed { chunkIdx, chunk ->
                var page = pdf.startPage(PdfDocument.PageInfo.Builder(LAND_W, LAND_H, pageNo).create())
                var c = page.canvas
                val p = Paint(Paint.ANTI_ALIAS_FLAG)
                var y = drawKop(context, c, p, LAND_W, profile)
                val partSuffix = if (topicChunks.size > 1) " (Bagian ${chunkIdx + 1}/${topicChunks.size})" else ""
                y = drawBanner(
                    c, p, LAND_W, y,
                    "HEATMAP KETUNTASAN TP / MATERI — ${classLabel.uppercase()} (KKTP $kktp)$partSuffix"
                )

                val tableW = LAND_W - MX * 2
                val noW = 24f
                val nameW = 148f
                val cellW = if (chunk.isEmpty()) 60f else (tableW - noW - nameW) / chunk.size

                fun drawHeader(cy: Float): Float {
                    val h = 28f
                    p.style = Paint.Style.FILL; p.color = InkBlue
                    c.drawRect(MX, cy, MX + tableW, cy + h, p)
                    p.style = Paint.Style.STROKE; p.color = Border; p.strokeWidth = 0.55f
                    c.drawRect(MX, cy, MX + tableW, cy + h, p)
                    p.style = Paint.Style.FILL; p.color = Color.WHITE
                    p.textSize = 6.9f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    p.textAlign = Paint.Align.CENTER
                    c.drawText("No", MX + noW / 2f, cy + 17f, p)
                    p.textAlign = Paint.Align.LEFT
                    c.drawText("Nama Peserta Didik", MX + noW + 5f, cy + 17f, p)
                    var x = MX + noW + nameW
                    chunk.forEach { tp ->
                        p.textAlign = Paint.Align.CENTER
                        c.drawText(tp.take(14), x + cellW / 2f, cy + 17f, p)
                        x += cellW
                    }
                    p.textAlign = Paint.Align.LEFT
                    return cy + h
                }

                y = drawHeader(y)
                students.forEachIndexed { idx, st ->
                    val rowH = 18f
                    if (y + rowH > LAND_H - 96f) {
                        drawFooter(c, p, LAND_W, LAND_H, timestamp, pageNo)
                        pdf.finishPage(page)
                        pageNo += 1
                        page = pdf.startPage(PdfDocument.PageInfo.Builder(LAND_W, LAND_H, pageNo).create())
                        c = page.canvas
                        y = 34f
                        y = drawHeader(y)
                    }
                    p.style = Paint.Style.FILL
                    p.color = if (idx % 2 == 0) Color.WHITE else Color.parseColor("#FAF7F1")
                    c.drawRect(MX, y, MX + noW + nameW, y + rowH, p)
                    p.style = Paint.Style.STROKE; p.color = Border; p.strokeWidth = 0.45f
                    c.drawRect(MX, y, MX + noW, y + rowH, p)
                    c.drawRect(MX + noW, y, MX + noW + nameW, y + rowH, p)

                    p.style = Paint.Style.FILL; p.color = TextDark; p.textSize = 7.0f
                    p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                    p.textAlign = Paint.Align.CENTER
                    c.drawText((idx + 1).toString(), MX + noW / 2f, y + 12f, p)
                    p.textAlign = Paint.Align.LEFT
                    c.drawText(st.fullName.take(28), MX + noW + 5f, y + 12f, p)

                    var x = MX + noW + nameW
                    chunk.forEach { tp ->
                        val sc = scoreMatrix[st.id]?.get(tp)
                        val (bg, fg) = when {
                            sc == null -> Color.parseColor("#F3F4F6") to Muted
                            sc >= 90 -> GreenBg to GreenFg
                            sc >= kktp -> BlueBg to BlueFg
                            else -> RedBg to RedFg
                        }
                        p.style = Paint.Style.FILL; p.color = bg
                        c.drawRect(x, y, x + cellW, y + rowH, p)
                        p.style = Paint.Style.STROKE; p.color = Border; p.strokeWidth = 0.45f
                        c.drawRect(x, y, x + cellW, y + rowH, p)
                        p.style = Paint.Style.FILL; p.color = fg
                        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        p.textAlign = Paint.Align.CENTER
                        c.drawText(sc?.toString() ?: "-", x + cellW / 2f, y + 12f, p)
                        x += cellW
                    }
                    p.textAlign = Paint.Align.LEFT
                    y += rowH
                }

                // Summary row: % Tuntas
                val sumH = 20f
                p.style = Paint.Style.FILL; p.color = Cream
                c.drawRect(MX, y, MX + tableW, y + sumH, p)
                p.style = Paint.Style.STROKE; p.color = Border; p.strokeWidth = 0.6f
                c.drawRect(MX, y, MX + tableW, y + sumH, p)
                p.style = Paint.Style.FILL; p.color = InkDeep
                p.textSize = 7.1f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                c.drawText("% KETUNTASAN PER MATERI", MX + noW + 5f, y + 13f, p)
                var sx = MX + noW + nameW
                chunk.forEach { tp ->
                    val vals = students.mapNotNull { scoreMatrix[it.id]?.get(tp) }
                    val pct = if (vals.isEmpty()) 0 else ((vals.count { it >= kktp } * 100f) / vals.size).toInt()
                    p.color = if (pct >= 75) GreenFg else RedFg
                    p.textAlign = Paint.Align.CENTER
                    c.drawText("$pct%", sx + cellW / 2f, y + 13f, p)
                    sx += cellW
                }
                p.textAlign = Paint.Align.LEFT
                y += sumH + 8f

                // Legend line
                p.color = Muted; p.textSize = 6.9f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                c.drawText("Keterangan Warna:  Hijau (≥90 Pengayaan)  •  Biru ($kktp–89 Tuntas)  •  Merah (<$kktp Remedial)", MX, y + 8f, p)
                y += 18f

                if (chunkIdx == topicChunks.lastIndex) {
                    if (y + 76f > LAND_H - 36f) {
                        drawFooter(c, p, LAND_W, LAND_H, timestamp, pageNo)
                        pdf.finishPage(page)
                        pageNo += 1
                        page = pdf.startPage(PdfDocument.PageInfo.Builder(LAND_W, LAND_H, pageNo).create())
                        c = page.canvas
                        y = 44f
                    }
                    drawSignature(c, p, profile, LAND_W, y, profile?.cityName?.ifBlank { "Kota" } ?: "Kota")
                }

                drawFooter(c, p, LAND_W, LAND_H, timestamp, pageNo)
                pdf.finishPage(page)
                pageNo += 1
            }
        }
    }

    fun printMonthlyPrincipalReport(
        context: Context,
        profile: TeacherProfile?,
        data: MonthlyPrincipalReportData
    ) {
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(
            context,
            "${AppMetadata.APP_NAME} - Laporan Bulanan ${data.monthLabel} ${data.year}",
            isLandscape = false
        ) { pdf ->
            var pageNo = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageNo).create())
            var c = page.canvas
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            var y = drawKop(context, c, p, PORT_W, profile)
            y = drawBanner(
                c, p, PORT_W, y,
                "LAPORAN KINERJA BULANAN GURU — ${data.monthLabel.uppercase()} ${data.year}"
            )

            fun ensureSpace(needed: Float) {
                if (y + needed > PORT_H - 42f) {
                    drawFooter(c, p, PORT_W, PORT_H, timestamp, pageNo)
                    pdf.finishPage(page)
                    pageNo += 1
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageNo).create())
                    c = page.canvas
                    y = 36f
                }
            }

            // Identitas guru & bulan
            p.color = TextDark; p.textSize = 8.4f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            c.drawText("Guru Mata Pelajaran : ${profile?.teacherName?.ifBlank { "-" } ?: "-"}  (NIP: ${profile?.teacherNip?.ifBlank { "-" } ?: "-"})", MX, y, p); y += 13f
            c.drawText("Mata Pelajaran      : Bahasa Indonesia (Kurikulum Merdeka Fase D — Kelas VII, VIII & IX)", MX, y, p); y += 13f
            c.drawText("Periode Laporan     : ${data.monthLabel} ${data.year}  |  Tahun Pelajaran ${profile?.academicYear?.ifBlank { "2026/2027" } ?: "2026/2027"}", MX, y, p); y += 18f

            // Ringkasan KPI 4 kotak
            val totalAtt = data.hadirCount + data.sakitCount + data.izinCount + data.alphaCount
            val hadirPct = if (totalAtt == 0) 0 else ((data.hadirCount * 100f) / totalAtt).toInt()
            val gap = 8f
            val boxW = (PORT_W - MX * 2 - gap * 3) / 4f
            val kpis = listOf(
                Triple("Tatap Muka", "${data.journalCount} Sesi", "Estimasi ${data.estimatedJp} JP"),
                Triple("Kehadiran", "$hadirPct%", "H:${data.hadirCount} S:${data.sakitCount} I:${data.izinCount} A:${data.alphaCount}"),
                Triple("Rata-rata Nilai", if (data.assessmentCount == 0) "-" else String.format("%.1f", data.averageScore), "${data.assessmentCount} catatan"),
                Triple("Ketuntasan", "${data.masteryPct}%", "KKTP ${data.kktp}")
            )
            kpis.forEachIndexed { idx, (lbl, valTxt, sub) ->
                val bx = MX + idx * (boxW + gap)
                p.style = Paint.Style.FILL; p.color = Cream
                c.drawRoundRect(bx, y, bx + boxW, y + 52f, 6f, 6f, p)
                p.style = Paint.Style.STROKE; p.color = Border; p.strokeWidth = 0.7f
                c.drawRoundRect(bx, y, bx + boxW, y + 52f, 6f, 6f, p)
                p.style = Paint.Style.FILL; p.color = Muted; p.textSize = 7.0f
                p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                c.drawText(lbl.uppercase(), bx + 8f, y + 14f, p)
                p.color = InkBlue; p.textSize = 13.0f
                c.drawText(valTxt, bx + 8f, y + 32f, p)
                p.color = Muted; p.textSize = 6.5f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                c.drawText(sub, bx + 8f, y + 45f, p)
            }
            y += 66f

            // Bagian A: Ringkasan Jurnal Mengajar
            y = drawSectionHeading(c, p, y, "A. RINGKASAN PELAKSANAAN PEMBELAJARAN (JURNAL MENGAJAR)")
            if (data.journals.isEmpty()) {
                p.color = Muted; p.textSize = 8.0f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
                c.drawText("Belum ada catatan jurnal pada periode ${data.monthLabel} ${data.year}.", MX + 6f, y, p); y += 16f
            } else {
                val cols = floatArrayOf(68f, 52f, 44f, 200f, 163f) // sum 527
                y = drawSimpleRow(c, p, cols, y, listOf("Tanggal", "Rombel", "Jam", "Materi Pokok / TP", "Refleksi / Absensi"), isHeader = true)
                data.journals.take(18).forEach { j ->
                    ensureSpace(22f)
                    y = drawSimpleRow(
                        c, p, cols, y,
                        listOf(
                            DateTimeUtil.formatIsoToDisplay(j.dateIso).take(12),
                            j.classGroup.take(8),
                            j.lessonPeriod.take(6),
                            j.topic.take(36),
                            j.attendanceNotes.ifBlank { j.reflection.ifBlank { "-" } }.take(28)
                        ),
                        isHeader = false
                    )
                }
                y += 10f
            }

            // Bagian B: Konseling & Apresiasi Kedisiplinan
            ensureSpace(50f)
            y = drawSectionHeading(c, p, y, "B. CATATAN KONSELING & APRESIASI KEDISIPLINAN")
            val apprCount = data.counselingLogs.count { it.entryType == "Apresiasi" }
            val coachCount = data.counselingLogs.count { it.entryType != "Apresiasi" }
            p.color = TextDark; p.textSize = 8.0f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            c.drawText("Total log tercatat: ${data.counselingLogs.size}  (Apresiasi Positif: $apprCount  •  Pembinaan: $coachCount)", MX + 4f, y, p)
            y += 13f
            data.counselingLogs.take(6).forEach { log ->
                ensureSpace(14f)
                c.drawText("• [${log.entryType}] ${log.studentName} (${log.classGroup}) — ${log.category}: ${log.description.take(55)}", MX + 8f, y, p)
                y += 12f
            }
            y += 8f

            // Bagian C: Pertemuan Orang Tua / Wali Murid
            ensureSpace(50f)
            y = drawSectionHeading(c, p, y, "C. REKAP PERTEMUAN WALI MURID & TINDAK LANJUT")
            if (data.parentMeetings.isEmpty()) {
                p.color = Muted; p.textSize = 8.0f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
                c.drawText("Tidak ada berita acara pertemuan wali murid yang tercatat.", MX + 4f, y, p); y += 16f
            } else {
                data.parentMeetings.take(6).forEach { pm ->
                    ensureSpace(14f)
                    p.color = TextDark; p.textSize = 8.0f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                    c.drawText("• [${pm.meetingType}] ${pm.studentName} (${pm.classGroup}) — Wali: ${pm.parentName} | Topik: ${pm.topic.take(36)}", MX + 8f, y, p)
                    y += 12f
                }
                y += 8f
            }

            ensureSpace(88f)
            drawSignature(c, p, profile, PORT_W, y + 10f, profile?.cityName?.ifBlank { "Kota" } ?: "Kota")
            drawFooter(c, p, PORT_W, PORT_H, timestamp, pageNo)
            pdf.finishPage(page)
        }
    }

    private fun drawSectionHeading(c: Canvas, p: Paint, y: Float, title: String): Float {
        p.style = Paint.Style.FILL; p.color = InkDeep
        p.textSize = 8.4f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText(title, MX, y, p)
        p.color = Gold; p.strokeWidth = 0.9f
        c.drawLine(MX, y + 4f, PORT_W - MX, y + 4f, p)
        return y + 15f
    }

    private fun drawSimpleRow(c: Canvas, p: Paint, cols: FloatArray, y: Float, vals: List<String>, isHeader: Boolean): Float {
        val h = if (isHeader) 18f else 17f
        p.style = Paint.Style.FILL; p.color = if (isHeader) InkBlue else Color.WHITE
        c.drawRect(MX, y, MX + cols.sum(), y + h, p)
        p.style = Paint.Style.STROKE; p.color = Border; p.strokeWidth = 0.5f
        c.drawRect(MX, y, MX + cols.sum(), y + h, p)
        var x = MX
        cols.forEach { cw -> c.drawLine(x, y, x, y + h, p); x += cw }
        p.style = Paint.Style.FILL; p.color = if (isHeader) Color.WHITE else TextDark
        p.textSize = if (isHeader) 7.0f else 6.8f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, if (isHeader) Typeface.BOLD else Typeface.NORMAL)
        x = MX
        vals.forEachIndexed { i, v ->
            c.drawText(v, x + 4f, y + h * 0.65f, p)
            x += cols[i]
        }
        return y + h
    }

    private fun drawBanner(c: Canvas, p: Paint, pageW: Int, y: Float, title: String): Float {
        p.style = Paint.Style.FILL; p.color = InkBlue
        c.drawRoundRect(MX, y, pageW - MX, y + 22f, 4f, 4f, p)
        p.color = Color.WHITE; p.textSize = 9.0f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        c.drawText(title, pageW / 2f, y + 14.5f, p)
        p.textAlign = Paint.Align.LEFT
        return y + 32f
    }

    private fun drawKop(context: Context, c: Canvas, p: Paint, pageW: Int, profile: TeacherProfile?): Float {
        val leftLogo = SchoolLogoStore.loadLogoBitmap(context, isLeft = true)
        val rightLogo = SchoolLogoStore.loadLogoBitmap(context, isLeft = false)
        leftLogo?.let { c.drawBitmap(it, null, RectF(MX, 20f, MX + 40f, 60f), p) }
        rightLogo?.let { c.drawBitmap(it, null, RectF(pageW - MX - 40f, 20f, pageW - MX, 60f), p) }

        p.textAlign = Paint.Align.CENTER
        p.color = InkDeep; p.textSize = 11.2f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText(profile?.schoolName?.ifBlank { "SMP NEGERI" }?.uppercase() ?: "SMP NEGERI", pageW / 2f, 34f, p)
        p.color = Muted; p.textSize = 7.8f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        c.drawText(
            "Bahasa Indonesia • Kurikulum Merdeka Fase D • TP ${profile?.academicYear?.ifBlank { "2026/2027" } ?: "2026/2027"}",
            pageW / 2f,
            49f,
            p
        )
        p.textAlign = Paint.Align.LEFT
        p.color = InkBlue; p.strokeWidth = 1.5f
        c.drawLine(MX, 66f, pageW - MX, 66f, p)
        p.color = Gold; p.strokeWidth = 0.7f
        c.drawLine(MX, 69f, pageW - MX, 69f, p)
        return 78f
    }

    private fun drawSignature(c: Canvas, p: Paint, profile: TeacherProfile?, pageW: Int, y: Float, city: String) {
        val lx = MX + 10f
        val rx = pageW - MX - 180f
        p.color = TextDark; p.textSize = 8.2f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        c.drawText("Mengetahui,", lx, y, p)
        c.drawText("$city, ${DateTimeUtil.todayDisplayLong()}", rx, y, p)
        c.drawText("Kepala Sekolah", lx, y + 11.5f, p)
        c.drawText("Guru Bahasa Indonesia", rx, y + 11.5f, p)
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText(profile?.principalName?.ifBlank { "..........................." } ?: "...........................", lx, y + 54f, p)
        c.drawText(profile?.teacherName?.ifBlank { "..........................." } ?: "...........................", rx, y + 54f, p)
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL); p.color = Muted; p.textSize = 7.4f
        c.drawText("NIP. ${profile?.principalNip?.ifBlank { "-" } ?: "-"}", lx, y + 66f, p)
        c.drawText("NIP. ${profile?.teacherNip?.ifBlank { "-" } ?: "-"}", rx, y + 66f, p)
    }

    private fun drawFooter(c: Canvas, p: Paint, pageW: Int, pageH: Int, timestamp: String, pageNo: Int) {
        val fy = pageH - 18f
        p.color = Border; p.strokeWidth = 0.6f; p.style = Paint.Style.STROKE
        c.drawLine(MX, fy - 10f, pageW - MX, fy - 10f, p)
        p.style = Paint.Style.FILL
        p.color = InkBlue; p.textSize = 7.5f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.LEFT
        c.drawText(AppMetadata.footerCopyrightText(), MX, fy, p)
        p.color = Muted; p.textSize = 7.3f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        p.textAlign = Paint.Align.RIGHT
        c.drawText("$timestamp  •  Hal. $pageNo", pageW - MX, fy, p)
        p.textAlign = Paint.Align.LEFT
    }

    private fun launchPdf(context: Context, jobName: String, isLandscape: Boolean, build: (PdfDocument) -> Unit) {
        val activity = context.findActivity()
        if (activity == null) {
            Toast.makeText(context, "Tidak dapat membuka layanan cetak pada konteks ini.", Toast.LENGTH_SHORT).show()
            return
        }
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
