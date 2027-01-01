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
import com.example.core.CounselingLogEntry
import com.example.core.DateTimeUtil
import com.example.core.ExamBeritaAcaraRecord
import com.example.core.MonthlyAttendanceRow
import com.example.core.SeatingChartPlan
import com.example.core.StudentGroupBatch
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.data.findActivity
import java.io.FileOutputStream

/**
 * Mesin cetak PDF resmi Build 12 (v1.9.0):
 * 1. Daftar Kelompok Siswa Acak (Portrait A4)
 * 2. Denah Tempat Duduk Kelas (Landscape A4)
 * 3. Rekap Presensi Bulanan H/S/I/A (Landscape A4)
 * 4. Berita Acara Ujian + Daftar Hadir Peserta (Portrait A4, 2 hal.)
 * 5. Surat Tugas Pengawas / Panitia Ujian (Portrait A4)
 * 6. Rekap Catatan Konseling & Apresiasi Kedisiplinan (Portrait A4)
 */
object Build12PdfExporter {
    private const val PORT_W = 595
    private const val PORT_H = 842
    private const val LAND_W = 842
    private const val LAND_H = 595
    private const val MX = 36f

    private val InkBlue = Color.parseColor("#1B365D")
    private val InkDeep = Color.parseColor("#12243F")
    private val Gold = Color.parseColor("#9C7A2C")
    private val Cream = Color.parseColor("#F1EADE")
    private val TextDark = Color.parseColor("#1E2430")
    private val Muted = Color.parseColor("#5B6472")
    private val Border = Color.parseColor("#D6CBB8")
    private val GreenBg = Color.parseColor("#D9F0E6")
    private val GreenFg = Color.parseColor("#1E6F50")
    private val RoseBg = Color.parseColor("#F9E1DF")
    private val RoseFg = Color.parseColor("#8C2D25")
    private val BoyBg = Color.parseColor("#E3EDF8")
    private val GirlBg = Color.parseColor("#F8E6EE")

    fun printStudentGroups(
        context: Context,
        profile: TeacherProfile?,
        batch: StudentGroupBatch
    ) {
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "${AppMetadata.APP_NAME} - Kelompok ${batch.classGroup}", isLandscape = false) { pdf ->
            val page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, 1).create())
            val c = page.canvas
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            var y = drawKop(context, c, p, PORT_W, profile)
            y = drawBanner(c, p, PORT_W, y, "DAFTAR PEMBAGIAN KELOMPOK — ${batch.classGroup.uppercase()}")

            p.color = TextDark; p.textSize = 9f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            c.drawText("Tugas / Kegiatan : ${batch.taskTitle.ifBlank { "Tugas Kelompok Bahasa Indonesia" }}", MX, y + 6f, p)
            c.drawText("Dibuat           : ${batch.createdDisplay}", MX, y + 20f, p)
            y += 32f

            val cols = 2
            val gap = 12f
            val cardW = (PORT_W - MX * 2 - gap) / cols
            var idx = 0
            while (idx < batch.groups.size) {
                val g1 = batch.groups[idx]
                val g2 = batch.groups.getOrNull(idx + 1)
                val maxMembers = maxOf(g1.size, g2?.size ?: 0).coerceAtLeast(1)
                val cardH = 26f + maxMembers * 14.5f + 8f
                if (y + cardH > PORT_H - 120f) break

                drawGroupCard(c, p, MX, y, cardW, cardH, "Kelompok ${idx + 1}", g1)
                if (g2 != null) {
                    drawGroupCard(c, p, MX + cardW + gap, y, cardW, cardH, "Kelompok ${idx + 2}", g2)
                }
                y += cardH + 10f
                idx += 2
            }

            val city = profile?.cityName?.takeIf { it.isNotBlank() } ?: "Kota"
            drawSignature(c, p, profile, PORT_W, maxOf(y + 18f, PORT_H - 135f), city)
            drawFooter(c, p, PORT_W, PORT_H, timestamp, 1)
            pdf.finishPage(page)
        }
    }

    private fun drawGroupCard(
        c: Canvas,
        p: Paint,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        title: String,
        members: List<String>
    ) {
        p.style = Paint.Style.FILL; p.color = Color.WHITE
        c.drawRoundRect(RectF(x, y, x + w, y + h), 6f, 6f, p)
        p.style = Paint.Style.STROKE; p.color = Border; p.strokeWidth = 0.8f
        c.drawRoundRect(RectF(x, y, x + w, y + h), 6f, 6f, p)
        p.style = Paint.Style.FILL; p.color = InkBlue
        c.drawRoundRect(RectF(x, y, x + w, y + 20f), 6f, 6f, p)
        c.drawRect(x, y + 12f, x + w, y + 20f, p)
        p.color = Color.WHITE; p.textSize = 8.4f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText("$title (${members.size} siswa)", x + 8f, y + 13.5f, p)

        p.color = TextDark; p.textSize = 8.0f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        var my = y + 34f
        members.forEachIndexed { i, name ->
            c.drawText("${i + 1}. ${name.take(30)}", x + 8f, my, p)
            my += 14.5f
        }
    }

    fun printSeatingChart(
        context: Context,
        profile: TeacherProfile?,
        plan: SeatingChartPlan
    ) {
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "${AppMetadata.APP_NAME} - Denah ${plan.classGroup}", isLandscape = true) { pdf ->
            val page = pdf.startPage(PdfDocument.PageInfo.Builder(LAND_W, LAND_H, 1).create())
            val c = page.canvas
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            var y = drawKop(context, c, p, LAND_W, profile)
            y = drawBanner(c, p, LAND_W, y, "DENAH TEMPAT DUDUK KELAS ${plan.classGroup.uppercase()} — ${plan.label.uppercase()}")

            // Papan Tulis & Meja Guru
            val boardW = 260f
            val boardX = (LAND_W - boardW) / 2f
            p.style = Paint.Style.FILL; p.color = InkDeep
            c.drawRoundRect(RectF(boardX, y, boardX + boardW, y + 18f), 4f, 4f, p)
            p.color = Color.WHITE; p.textSize = 7.8f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            p.textAlign = Paint.Align.CENTER
            c.drawText("PAPAN TULIS", LAND_W / 2f, y + 12f, p)

            p.color = Cream; p.style = Paint.Style.FILL
            c.drawRoundRect(RectF(MX + 8f, y, MX + 118f, y + 22f), 4f, 4f, p)
            p.color = Border; p.style = Paint.Style.STROKE; p.strokeWidth = 0.8f
            c.drawRoundRect(RectF(MX + 8f, y, MX + 118f, y + 22f), 4f, 4f, p)
            p.style = Paint.Style.FILL; p.color = InkBlue; p.textSize = 7.5f
            c.drawText("MEJA GURU", MX + 63f, y + 14f, p)
            p.textAlign = Paint.Align.LEFT
            y += 30f

            val availH = (LAND_H - 125f) - y
            val gapX = 8f
            val gapY = 8f
            val cellW = (LAND_W - MX * 2 - gapX * (plan.cols - 1)) / plan.cols
            val cellH = ((availH - gapY * (plan.rows - 1)) / plan.rows).coerceIn(32f, 62f)
            val byIndex = plan.slots.associateBy { it.seatIndex }

            for (r in 0 until plan.rows) {
                for (col in 0 until plan.cols) {
                    val idx = r * plan.cols + col
                    val sx = MX + col * (cellW + gapX)
                    val sy = y + r * (cellH + gapY)
                    val slot = byIndex[idx]
                    val fillCol = when {
                        slot == null || slot.studentName.isBlank() -> Color.parseColor("#FAF8F4")
                        slot.gender == "P" -> GirlBg
                        else -> BoyBg
                    }
                    p.style = Paint.Style.FILL; p.color = fillCol
                    c.drawRoundRect(RectF(sx, sy, sx + cellW, sy + cellH), 5f, 5f, p)
                    p.style = Paint.Style.STROKE; p.color = Border; p.strokeWidth = 0.7f
                    c.drawRoundRect(RectF(sx, sy, sx + cellW, sy + cellH), 5f, 5f, p)

                    p.style = Paint.Style.FILL; p.color = Muted; p.textSize = 6.2f
                    p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    c.drawText("Kursi ${idx + 1}", sx + 5f, sy + 9.5f, p)
                    if (slot != null && slot.studentName.isNotBlank()) {
                        p.color = InkBlue
                        p.textAlign = Paint.Align.RIGHT
                        c.drawText(slot.gender, sx + cellW - 5f, sy + 9.5f, p)
                        p.textAlign = Paint.Align.LEFT

                        p.color = TextDark; p.textSize = 7.4f
                        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                        var ly = sy + 21f
                        wrap(p, slot.studentName, cellW - 10f, 7.2f).take(2).forEach { ln ->
                            c.drawText(ln, sx + 5f, ly, p)
                            ly += 9.5f
                        }
                    } else {
                        p.color = Muted; p.textSize = 6.6f
                        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
                        c.drawText("(Kosong)", sx + 5f, sy + cellH * 0.62f, p)
                    }
                }
            }

            val city = profile?.cityName?.takeIf { it.isNotBlank() } ?: "Kota"
            drawSignatureCompact(c, p, profile, LAND_W, LAND_H - 92f, city)
            drawFooter(c, p, LAND_W, LAND_H, timestamp, 1)
            pdf.finishPage(page)
        }
    }

    fun printMonthlyAttendance(
        context: Context,
        profile: TeacherProfile?,
        classGroup: String,
        monthLabel: String,
        days: List<Int>,
        rows: List<MonthlyAttendanceRow>
    ) {
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "${AppMetadata.APP_NAME} - Presensi $classGroup $monthLabel", isLandscape = true) { pdf ->
            val shownDays = days.take(20)
            val totalW = LAND_W - MX * 2
            val noW = 24f
            val nameW = 148f
            val sumW = 26f
            val pctW = 38f
            val daysAreaW = totalW - noW - nameW - (sumW * 4) - pctW
            val dayW = if (shownDays.isEmpty()) 0f else (daysAreaW / shownDays.size).coerceAtMost(28f)

            val headers = mutableListOf("No", "Nama Siswa")
            shownDays.forEach { headers.add("$it") }
            headers.addAll(listOf("H", "S", "I", "A", "%"))

            val widths = mutableListOf(noW, nameW)
            shownDays.forEach { widths.add(dayW) }
            widths.addAll(listOf(sumW, sumW, sumW, sumW, pctW))
            val cols = widths.toFloatArray()

            var pageNo = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(LAND_W, LAND_H, pageNo).create())
            var c = page.canvas
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            var y = drawKop(context, c, p, LAND_W, profile)
            y = drawBanner(c, p, LAND_W, y, "REKAP PRESENSI BULANAN — $classGroup ($monthLabel)".uppercase())
            y = drawTableRow(c, p, cols, y, headers, isHeader = true, rowH = 20f)

            rows.forEachIndexed { idx, row ->
                if (y + 18f > LAND_H - 96f) {
                    drawFooter(c, p, LAND_W, LAND_H, timestamp, pageNo)
                    pdf.finishPage(page)
                    pageNo += 1
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(LAND_W, LAND_H, pageNo).create())
                    c = page.canvas
                    y = 40f
                    y = drawTableRow(c, p, cols, y, headers, isHeader = true, rowH = 20f)
                }
                val vals = mutableListOf("${idx + 1}", row.studentName.take(26))
                shownDays.forEach { d -> vals.add(row.statusByDay[d] ?: "-") }
                vals.addAll(
                    listOf(
                        "${row.hadirCount}",
                        "${row.sakitCount}",
                        "${row.izinCount}",
                        "${row.alphaCount}",
                        "${row.percentHadir}%"
                    )
                )
                y = drawTableRow(c, p, cols, y, vals, isHeader = false, rowH = 16.5f)
            }

            if (days.size > 20) {
                p.color = Muted; p.textSize = 7.0f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
                c.drawText("*Menampilkan 20 tanggal pertama tercatat; total H/S/I/A & % menghitung seluruh bulan.", MX, y + 12f, p)
                y += 14f
            }

            val city = profile?.cityName?.takeIf { it.isNotBlank() } ?: "Kota"
            drawSignatureCompact(c, p, profile, LAND_W, maxOf(y + 16f, LAND_H - 92f), city)
            drawFooter(c, p, LAND_W, LAND_H, timestamp, pageNo)
            pdf.finishPage(page)
        }
    }

    fun printExamBeritaAcara(
        context: Context,
        profile: TeacherProfile?,
        doc: ExamBeritaAcaraRecord,
        students: List<StudentRecord>
    ) {
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "${AppMetadata.APP_NAME} - Berita Acara ${doc.classGroup}", isLandscape = false) { pdf ->
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            val city = profile?.cityName?.takeIf { it.isNotBlank() } ?: "Kota"

            // Halaman 1: Berita Acara Pelaksanaan Ujian
            val p1 = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, 1).create())
            val c1 = p1.canvas
            var y = drawKop(context, c1, p, PORT_W, profile)
            y = drawBanner(c1, p, PORT_W, y, "BERITA ACARA PELAKSANAAN ${doc.examType.uppercase()}")

            val intro = "Pada hari ini, ${doc.dateDisplay.ifBlank { DateTimeUtil.todayDisplayLong() }}, telah diselenggarakan kegiatan ${doc.examType} di ${profile?.schoolName?.ifBlank { "SMP Negeri" } ?: "SMP Negeri"} dengan rincian sebagai berikut:"
            p.color = TextDark; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            wrap(p, intro, PORT_W - MX * 2, 9.2f).forEach { ln -> c1.drawText(ln, MX, y + 8f, p); y += 14f }
            y += 10f

            y = drawInfoBox(
                c1, p, y,
                listOf(
                    "Mata Pelajaran" to doc.subjectName,
                    "Kelas / Rombel" to doc.classGroup,
                    "Ruang Ujian" to doc.roomName,
                    "Waktu Pelaksanaan" to doc.timeRange,
                    "Jumlah Peserta Seharusnya" to "${doc.totalExpected} siswa",
                    "Jumlah Peserta Hadir" to "${doc.totalPresent} siswa",
                    "Jumlah Peserta Tidak Hadir" to "${doc.totalAbsent} siswa",
                    "No./Nama Tidak Hadir" to doc.absentNotes.ifBlank { "- (Nihil)" }
                )
            ) + 14f

            p.color = InkDeep; p.textSize = 9.0f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c1.drawText("Catatan Selama Pelaksanaan Ujian:", MX, y, p); y += 14f
            p.style = Paint.Style.STROKE; p.color = Border; p.strokeWidth = 0.8f
            c1.drawRoundRect(RectF(MX, y, PORT_W - MX, y + 58f), 6f, 6f, p)
            p.style = Paint.Style.FILL; p.color = TextDark; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            var ny = y + 16f
            wrap(p, doc.incidentNotes.ifBlank { "Pelaksanaan berjalan tertib, aman, dan lancar." }, PORT_W - MX * 2 - 18f, 8.8f).take(3).forEach { ln ->
                c1.drawText(ln, MX + 9f, ny, p); ny += 13f
            }
            y += 74f

            val closing = "Demikian berita acara ini dibuat dengan sesungguhnya untuk dapat dipergunakan sebagaimana mestinya."
            p.color = TextDark; p.textSize = 9.0f
            wrap(p, closing, PORT_W - MX * 2, 9.0f).forEach { ln -> c1.drawText(ln, MX, y, p); y += 13.5f }

            // Tanda tangan Pengawas 1 & Pengawas 2
            val lx = MX + 16f
            val rx = PORT_W - MX - 185f
            val sy = y + 26f
            c1.drawText("Pengawas Ruang 1,", lx, sy, p)
            c1.drawText("$city, ${doc.dateDisplay.ifBlank { DateTimeUtil.todayDisplayLong() }}", rx, sy - 12f, p)
            c1.drawText("Pengawas Ruang 2,", rx, sy, p)
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c1.drawText(doc.proctor1Name.ifBlank { profile?.teacherName?.ifBlank { "........................." } ?: "........................." }, lx, sy + 52f, p)
            c1.drawText(doc.proctor2Name.ifBlank { "........................." }, rx, sy + 52f, p)
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL); p.color = Muted; p.textSize = 7.6f
            c1.drawText("NIP. ${doc.proctor1Nip.ifBlank { profile?.teacherNip?.ifBlank { "-" } ?: "-" }}", lx, sy + 64f, p)
            c1.drawText("NIP. ${doc.proctor2Nip.ifBlank { "-" }}", rx, sy + 64f, p)

            drawFooter(c1, p, PORT_W, PORT_H, timestamp, 1)
            pdf.finishPage(p1)

            // Halaman 2: Daftar Hadir Peserta Ujian
            val p2 = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, 2).create())
            val c2 = p2.canvas
            var y2 = drawKop(context, c2, p, PORT_W, profile)
            y2 = drawBanner(c2, p, PORT_W, y2, "DAFTAR HADIR PESERTA UJIAN — ${doc.classGroup.uppercase()} (${doc.roomName.uppercase()})")
            val cols = floatArrayOf(28f, 92f, 223f, 52f, 128f)
            y2 = drawTableRow(c2, p, cols, y2, listOf("No", "NISN", "Nama Peserta Didik", "L/P", "Tanda Tangan"), isHeader = true, rowH = 20f)
            val rows = if (students.isNotEmpty()) students else emptyList()
            val rowCount = maxOf(rows.size, 15).coerceAtMost(32)
            for (i in 0 until rowCount) {
                if (y2 + 19f > PORT_H - 105f) break
                val st = rows.getOrNull(i)
                val sigMark = if (i % 2 == 0) "${i + 1}. ............" else "         ${i + 1}. ............"
                y2 = drawTableRow(
                    c2, p, cols, y2,
                    listOf("${i + 1}", st?.nisn?.ifBlank { "-" } ?: "", st?.fullName?.take(34) ?: "", st?.gender ?: "", sigMark),
                    isHeader = false,
                    rowH = 18.2f
                )
            }
            drawSignature(c2, p, profile, PORT_W, maxOf(y2 + 16f, PORT_H - 125f), city)
            drawFooter(c2, p, PORT_W, PORT_H, timestamp, 2)
            pdf.finishPage(p2)
        }
    }

    fun printExamSuratTugas(
        context: Context,
        profile: TeacherProfile?,
        doc: ExamBeritaAcaraRecord
    ) {
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "${AppMetadata.APP_NAME} - Surat Tugas Ujian", isLandscape = false) { pdf ->
            val page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, 1).create())
            val c = page.canvas
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            var y = drawKop(context, c, p, PORT_W, profile)

            p.textAlign = Paint.Align.CENTER
            p.color = InkDeep; p.textSize = 11.5f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText("SURAT TUGAS", PORT_W / 2f, y + 10f, p)
            p.color = InkBlue; p.strokeWidth = 1f
            c.drawLine(PORT_W / 2f - 48f, y + 14f, PORT_W / 2f + 48f, y + 14f, p)
            p.color = Muted; p.textSize = 8.6f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            c.drawText("Nomor: ${doc.letterNumber.ifBlank { "421.3/ ... /${AppMetadata.currentYear()}" }}", PORT_W / 2f, y + 27f, p)
            p.textAlign = Paint.Align.LEFT
            y += 46f

            p.color = TextDark; p.textSize = 9.2f
            wrap(p, "Dasar: ${doc.taskBasis.ifBlank { "Keputusan Kepala Sekolah tentang Pelaksanaan Ujian Semester" }}.", PORT_W - MX * 2, 9.2f)
                .forEach { ln -> c.drawText(ln, MX, y, p); y += 14f }
            y += 10f

            p.textAlign = Paint.Align.CENTER
            p.color = InkDeep; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText("MENUGASKAN:", PORT_W / 2f, y, p)
            p.textAlign = Paint.Align.LEFT
            y += 16f

            y = drawInfoBox(
                c, p, y,
                listOf(
                    "Nama" to doc.assigneeName.ifBlank { profile?.teacherName ?: "-" },
                    "NIP / NUPTK" to doc.assigneeNip.ifBlank { profile?.teacherNip ?: "-" },
                    "Jabatan / Tugas" to doc.taskRole.ifBlank { "Pengawas Ruang Ujian" },
                    "Kegiatan" to doc.examType,
                    "Hari / Tanggal" to doc.dateDisplay.ifBlank { DateTimeUtil.todayDisplayLong() },
                    "Waktu" to doc.timeRange,
                    "Tempat / Ruang" to doc.roomName
                )
            ) + 18f

            p.color = TextDark; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            wrap(p, "Demikian surat tugas ini dibuat untuk dilaksanakan dengan penuh tanggung jawab serta melaporkan hasilnya kepada Kepala Sekolah.", PORT_W - MX * 2, 9.2f)
                .forEach { ln -> c.drawText(ln, MX, y, p); y += 14f }

            val city = profile?.cityName?.takeIf { it.isNotBlank() } ?: "Kota"
            val rx = PORT_W - MX - 185f
            val sy = y + 32f
            c.drawText("$city, ${DateTimeUtil.todayDisplayLong()}", rx, sy, p)
            c.drawText("Kepala Sekolah,", rx, sy + 13f, p)
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText(profile?.principalName?.ifBlank { "..........................." } ?: "...........................", rx, sy + 64f, p)
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL); p.color = Muted; p.textSize = 7.8f
            c.drawText("NIP. ${profile?.principalNip?.ifBlank { "-" } ?: "-"}", rx, sy + 76f, p)

            drawFooter(c, p, PORT_W, PORT_H, timestamp, 1)
            pdf.finishPage(page)
        }
    }

    fun printCounselingReport(
        context: Context,
        profile: TeacherProfile?,
        logs: List<CounselingLogEntry>
    ) {
        if (logs.isEmpty()) return
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "${AppMetadata.APP_NAME} - Konseling & Apresiasi", isLandscape = false) { pdf ->
            var pageNo = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageNo).create())
            var c = page.canvas
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            var y = drawKop(context, c, p, PORT_W, profile)
            y = drawBanner(c, p, PORT_W, y, "CATATAN KONSELING & APRESIASI KEDISIPLINAN SISWA")

            val apprCount = logs.count { it.entryType == "Apresiasi" }
            val coachCount = logs.count { it.entryType != "Apresiasi" }
            p.color = InkDeep; p.textSize = 8.8f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText("Ringkasan: $apprCount Apresiasi Positif  •  $coachCount Pembinaan / Konseling  •  Total ${logs.size} catatan", MX, y + 6f, p)
            y += 18f

            val cols = floatArrayOf(24f, 108f, 44f, 64f, 143f, 94f, 46f)
            val headers = listOf("No", "Nama Siswa", "Kelas", "Jenis", "Uraian / Kategori", "Tindak Lanjut", "Status")
            y = drawTableRow(c, p, cols, y, headers, isHeader = true, rowH = 20f)
            logs.forEachIndexed { idx, e ->
                val rowH = 34f
                if (y + rowH > PORT_H - 58f) {
                    drawFooter(c, p, PORT_W, PORT_H, timestamp, pageNo)
                    pdf.finishPage(page)
                    pageNo += 1
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageNo).create())
                    c = page.canvas
                    y = 40f
                    y = drawTableRow(c, p, cols, y, headers, isHeader = true, rowH = 20f)
                }
                y = drawWrappedRow(
                    c, p, cols, y,
                    listOf(
                        "${idx + 1}",
                        e.studentName,
                        e.classGroup,
                        e.entryType,
                        "${e.category}: ${e.description}",
                        e.followUp.ifBlank { "-" },
                        if (e.resolved) "Selesai" else "Pantau"
                    ),
                    rowH,
                    badgeCol = if (e.entryType == "Apresiasi") GreenBg to GreenFg else RoseBg to RoseFg
                )
            }
            val city = profile?.cityName?.takeIf { it.isNotBlank() } ?: "Kota"
            drawSignature(c, p, profile, PORT_W, maxOf(y + 18f, PORT_H - 125f), city)
            drawFooter(c, p, PORT_W, PORT_H, timestamp, pageNo)
            pdf.finishPage(page)
        }
    }

    private fun drawBanner(c: Canvas, p: Paint, pageW: Int, y: Float, text: String): Float {
        p.style = Paint.Style.FILL; p.color = InkBlue
        c.drawRect(MX, y, pageW - MX, y + 22f, p)
        p.color = Color.WHITE; p.textSize = 9.0f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        c.drawText(text, pageW / 2f, y + 14.5f, p)
        p.textAlign = Paint.Align.LEFT
        return y + 30f
    }

    private fun drawInfoBox(c: Canvas, p: Paint, y: Float, rows: List<Pair<String, String>>): Float {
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
            c.drawText(": ${v.take(66)}", MX + 138f, ry, p)
            ry += 16f
        }
        return y + h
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
        p.style = Paint.Style.STROKE; p.color = Border; p.strokeWidth = 0.55f
        c.drawRect(MX, y, MX + cols.sum(), y + rowH, p)
        var x = MX
        cols.forEach { cw ->
            c.drawLine(x, y, x, y + rowH, p)
            x += cw
        }
        p.style = Paint.Style.FILL
        p.color = if (isHeader) Color.WHITE else TextDark
        p.textSize = if (isHeader) 7.1f else 6.9f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, if (isHeader) Typeface.BOLD else Typeface.NORMAL)
        x = MX
        vals.forEachIndexed { idx, v ->
            val cw = cols[idx]
            if (idx == 1) {
                p.textAlign = Paint.Align.LEFT
                c.drawText(v, x + 3f, y + rowH * 0.66f, p)
            } else {
                p.textAlign = Paint.Align.CENTER
                c.drawText(v, x + cw / 2f, y + rowH * 0.66f, p)
            }
            x += cw
        }
        p.textAlign = Paint.Align.LEFT
        return y + rowH
    }

    private fun drawWrappedRow(
        c: Canvas,
        p: Paint,
        cols: FloatArray,
        y: Float,
        vals: List<String>,
        rowH: Float,
        badgeCol: Pair<Int, Int>? = null
    ): Float {
        p.style = Paint.Style.FILL; p.color = Color.WHITE
        c.drawRect(MX, y, MX + cols.sum(), y + rowH, p)
        var x = MX
        vals.forEachIndexed { idx, v ->
            val cw = cols[idx]
            if (idx == 3 && badgeCol != null) {
                p.style = Paint.Style.FILL; p.color = badgeCol.first
                c.drawRect(x, y, x + cw, y + rowH, p)
            }
            p.style = Paint.Style.STROKE; p.color = Border; p.strokeWidth = 0.45f
            c.drawRect(x, y, x + cw, y + rowH, p)
            p.style = Paint.Style.FILL
            p.color = if (idx == 3 && badgeCol != null) badgeCol.second else TextDark
            p.typeface = Typeface.create(Typeface.SANS_SERIF, if (idx == 3) Typeface.BOLD else Typeface.NORMAL)
            var ly = y + 10.5f
            wrap(p, v, cw - 6f, 6.7f).take(3).forEach { ln ->
                c.drawText(ln, x + 3f, ly, p)
                ly += 9.0f
            }
            x += cw
        }
        return y + rowH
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

    private fun drawSignatureCompact(c: Canvas, p: Paint, profile: TeacherProfile?, pageW: Int, y: Float, city: String) {
        val lx = MX + 16f
        val rx = pageW - MX - 190f
        p.color = TextDark; p.textSize = 7.8f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        c.drawText("Mengetahui, Kepala Sekolah", lx, y, p)
        c.drawText("$city, ${DateTimeUtil.todayDisplayLong()} • Guru Bahasa Indonesia", rx, y, p)
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText(profile?.principalName?.ifBlank { "..........................." } ?: "...........................", lx, y + 38f, p)
        c.drawText(profile?.teacherName?.ifBlank { "..........................." } ?: "...........................", rx, y + 38f, p)
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL); p.color = Muted; p.textSize = 7.0f
        c.drawText("NIP. ${profile?.principalNip?.ifBlank { "-" } ?: "-"}", lx, y + 48f, p)
        c.drawText("NIP. ${profile?.teacherNip?.ifBlank { "-" } ?: "-"}", rx, y + 48f, p)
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

    private fun wrap(p: Paint, text: String, maxW: Float, size: Float): List<String> {
        p.textSize = size
        val out = mutableListOf<String>()
        var cur = ""
        text.split(" ").forEach { w ->
            val next = if (cur.isEmpty()) w else "$cur $w"
            if (p.measureText(next) <= maxW) cur = next
            else {
                if (cur.isNotEmpty()) out.add(cur)
                cur = w
            }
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
