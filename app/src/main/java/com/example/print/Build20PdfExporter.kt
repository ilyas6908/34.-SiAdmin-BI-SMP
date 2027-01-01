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
import com.example.core.DailyAttendanceEntry
import com.example.core.DateTimeUtil
import com.example.core.ExtracurricularGrade
import com.example.core.GraduateDimension
import com.example.core.GraduateObservationRecord
import com.example.core.LiteracyLogEntry
import com.example.core.MadingWorkItem
import com.example.core.MasteryLevel
import com.example.core.ParentMeetingRecord
import com.example.core.PeerAssessmentRecord
import com.example.core.ProjectAgendaItem
import com.example.core.SchoolIdentity
import com.example.data.AssessmentRecord
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.data.findActivity
import com.example.data.scorePredicate
import java.io.FileOutputStream
import java.util.Locale

/**
 * Eksportir PDF Build 20 (v2.7.0):
 * 1) Template Lembar LJK Khusus Bahasa Indonesia (PG 20/30/40 + Kolom Uraian, A4 / F4)
 * 2) Kalender Agenda Proyek & Tenggat Tugas Siswa (Papan Pengumuman PDF)
 * 3) Bundel Portofolio Digital Siswa Per Semester (1-Klik PDF)
 */
object Build20PdfExporter {
    private const val A4_W = 595
    private const val A4_H = 842
    private const val F4_W = 609
    private const val F4_H = 935
    private const val MARGIN_X = 36f

    private val InkBlue = Color.rgb(27, 54, 93)
    private val InkText = Color.rgb(30, 36, 48)
    private val Muted = Color.rgb(91, 100, 114)
    private val Border = Color.rgb(185, 194, 206)
    private val Zebra = Color.rgb(245, 247, 250)
    private val AccentFill = Color.rgb(235, 241, 250)
    private val Gold = Color.rgb(156, 122, 44)
    private val LocaleId = Locale("id", "ID")

    fun printBiLjkTemplatePdf(
        context: Context,
        profile: TeacherProfile?,
        examTitle: String,
        classLabel: String,
        pgCount: Int,
        essayCount: Int,
        paperSize: String // "A4" | "F4"
    ) {
        val eff = SchoolIdentity.effective(profile, context)
        val stamp = DateTimeUtil.nowDownloadTimestamp()
        val pageW = if (paperSize == "F4") F4_W else A4_W
        val pageH = if (paperSize == "F4") F4_H else A4_H
        val media = if (paperSize == "F4") {
            PrintAttributes.MediaSize("F4_FOLIO", "F4 Folio", 8460, 12990)
        } else {
            PrintAttributes.MediaSize.ISO_A4
        }

        launchPdf(context, "LJK_BI_${pgCount}PG_$paperSize", media) { doc ->
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            val page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, 1).create())
            val canvas = page.canvas

            // 4 corner optical fiducial markers for camera scanner precision
            paint.style = Paint.Style.FILL
            paint.color = Color.BLACK
            val mk = 18f
            canvas.drawRect(14f, 14f, 14f + mk, 14f + mk, paint)
            canvas.drawRect(pageW - 14f - mk, 14f, pageW - 14f, 14f + mk, paint)
            canvas.drawRect(14f, pageH - 34f - mk, 14f + mk, pageH - 34f, paint)
            canvas.drawRect(pageW - 14f - mk, pageH - 34f - mk, pageW - 14f, pageH - 34f, paint)

            var y = KopSuratHelper.drawOfficialKop(
                context, canvas, paint, pageW, MARGIN_X, 26f, eff,
                logoSize = 44f,
                subtitleLine = "LEMBAR JAWABAN KOMPUTER (LJK) • BAHASA INDONESIA • $classLabel"
            )

            paint.textAlign = Paint.Align.CENTER
            paint.color = InkBlue
            paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            paint.textSize = 11.5f
            canvas.drawText(examTitle.uppercase(LocaleId), pageW / 2f, y + 4f, paint)
            y += 14f

            // Identity Box
            val idBox = RectF(MARGIN_X, y, pageW - MARGIN_X, y + 54f)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1f
            paint.color = InkBlue
            canvas.drawRoundRect(idBox, 4f, 4f, paint)
            paint.style = Paint.Style.FILL
            paint.textAlign = Paint.Align.LEFT
            paint.color = InkText
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            paint.textSize = 8.4f
            canvas.drawText("Nama Siswa : ________________________________________", MARGIN_X + 10f, y + 18f, paint)
            canvas.drawText("NISN / No.  : ______________________", pageW - MARGIN_X - 180f, y + 18f, paint)
            canvas.drawText("Kelas / Rbl : $classLabel  (________)", MARGIN_X + 10f, y + 36f, paint)
            canvas.drawText("Tanggal Ujian : ____________________", pageW - MARGIN_X - 180f, y + 36f, paint)
            paint.color = Muted
            paint.textSize = 7.0f
            canvas.drawText("Petunjuk: Hitamkan satu bulatan penuh (A/B/C/D) memakai pensil 2B atau bolpoin hitam.", MARGIN_X + 10f, y + 48f, paint)
            y += 66f

            // PG Bubble Grid (2 or 4 columns)
            paint.color = AccentFill
            canvas.drawRect(MARGIN_X, y, pageW - MARGIN_X, y + 18f, paint)
            paint.color = InkBlue
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            paint.textSize = 8.6f
            canvas.drawText("I. PILIHAN GANDA ($pgCount BUTIR)", MARGIN_X + 8f, y + 12.5f, paint)
            y += 26f

            val cols = when {
                pgCount <= 20 -> 2
                else -> 4
            }
            val rowsPerCol = (pgCount + cols - 1) / cols
            val colW = (pageW - MARGIN_X * 2f) / cols
            val rowH = if (rowsPerCol <= 10) 24f else 22f
            val choices = listOf("A", "B", "C", "D")

            for (idx in 0 until pgCount) {
                val c = idx / rowsPerCol
                val r = idx % rowsPerCol
                val x0 = MARGIN_X + c * colW + 4f
                val ry = y + r * rowH

                paint.style = Paint.Style.FILL
                paint.color = InkText
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                paint.textSize = 8.0f
                paint.textAlign = Paint.Align.RIGHT
                canvas.drawText("${idx + 1}.", x0 + 18f, ry + 3f, paint)

                paint.textAlign = Paint.Align.CENTER
                choices.forEachIndexed { bi, ch ->
                    val bx = x0 + 34f + bi * (if (cols == 2) 38f else 23f)
                    paint.style = Paint.Style.STROKE
                    paint.strokeWidth = 0.9f
                    paint.color = InkBlue
                    canvas.drawCircle(bx, ry, 7.2f, paint)
                    paint.style = Paint.Style.FILL
                    paint.color = Muted
                    paint.textSize = 6.6f
                    canvas.drawText(ch, bx, ry + 2.4f, paint)
                }
            }
            y += rowsPerCol * rowH + 14f

            // Essay / Uraian Score Section
            if (essayCount > 0) {
                paint.textAlign = Paint.Align.LEFT
                paint.style = Paint.Style.FILL
                paint.color = AccentFill
                canvas.drawRect(MARGIN_X, y, pageW - MARGIN_X, y + 18f, paint)
                paint.color = InkBlue
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                paint.textSize = 8.6f
                canvas.drawText("II. URAIAN / ESAI BAHASA INDONESIA ($essayCount BUTIR)", MARGIN_X + 8f, y + 12.5f, paint)
                y += 24f

                val lineH = ((pageH - y - 108f) / essayCount).coerceIn(38f, 68f)
                for (e in 1..essayCount) {
                    val box = RectF(MARGIN_X, y, pageW - MARGIN_X - 52f, y + lineH - 6f)
                    paint.style = Paint.Style.STROKE
                    paint.strokeWidth = 0.8f
                    paint.color = Border
                    canvas.drawRect(box, paint)

                    val scoreBox = RectF(pageW - MARGIN_X - 48f, y, pageW - MARGIN_X, y + lineH - 6f)
                    canvas.drawRect(scoreBox, paint)

                    paint.style = Paint.Style.FILL
                    paint.color = InkBlue
                    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    paint.textSize = 8.0f
                    canvas.drawText("$e.", MARGIN_X + 6f, y + 12f, paint)
                    paint.color = Muted
                    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                    paint.textSize = 6.5f
                    canvas.drawText("Skor", pageW - MARGIN_X - 33f, y + 10f, paint)
                    y += lineH
                }
            }

            // Bottom Score Recap Box
            val recY = (pageH - 96f).coerceAtLeast(y + 6f)
            paint.style = Paint.Style.STROKE
            paint.color = InkBlue
            paint.strokeWidth = 1f
            val scoreSummaryW = (pageW - MARGIN_X * 2f)
            canvas.drawRect(MARGIN_X, recY, MARGIN_X + scoreSummaryW, recY + 34f, paint)
            paint.style = Paint.Style.FILL
            paint.color = InkText
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            paint.textSize = 8.0f
            paint.textAlign = Paint.Align.LEFT
            canvas.drawText("Benar PG: ______ / $pgCount", MARGIN_X + 10f, recY + 21f, paint)
            canvas.drawText("Skor Uraian: ______", MARGIN_X + 150f, recY + 21f, paint)
            canvas.drawText("NILAI AKHIR: ______", MARGIN_X + 275f, recY + 21f, paint)
            canvas.drawText("Paraf Guru: _________", pageW - MARGIN_X - 115f, recY + 21f, paint)

            drawFooter(canvas, paint, pageW, pageH, stamp)
            doc.finishPage(page)
        }
    }

    fun printProjectAgendaPdf(
        context: Context,
        profile: TeacherProfile?,
        items: List<ProjectAgendaItem>,
        filterLabel: String
    ) {
        val eff = SchoolIdentity.effective(profile, context)
        val stamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "Agenda_Proyek_BI_SMP", PrintAttributes.MediaSize.ISO_A4) { doc ->
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            var pageNum = 1
            var page = doc.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, pageNum).create())
            var canvas = page.canvas
            var y = KopSuratHelper.drawOfficialKop(context, canvas, paint, A4_W, MARGIN_X, 26f, eff)

            paint.textAlign = Paint.Align.CENTER
            paint.color = InkBlue
            paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            paint.textSize = 12f
            canvas.drawText("PAPAN PENGUMUMAN AGENDA PROYEK & TENGGAT TUGAS", A4_W / 2f, y + 6f, paint)
            paint.color = Muted
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            paint.textSize = 8.4f
            canvas.drawText("Bahasa Indonesia SMP • Filter: $filterLabel", A4_W / 2f, y + 18f, paint)
            y += 30f

            // Table header
            val tableW = A4_W - MARGIN_X * 2f
            paint.style = Paint.Style.FILL
            paint.color = InkBlue
            canvas.drawRect(MARGIN_X, y, MARGIN_X + tableW, y + 22f, paint)
            paint.textAlign = Paint.Align.LEFT
            paint.color = Color.WHITE
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            paint.textSize = 8.0f
            canvas.drawText("No", MARGIN_X + 6f, y + 14f, paint)
            canvas.drawText("Judul Proyek & Catatan", MARGIN_X + 28f, y + 14f, paint)
            canvas.drawText("Rombel", MARGIN_X + 290f, y + 14f, paint)
            canvas.drawText("Tenggat", MARGIN_X + 345f, y + 14f, paint)
            canvas.drawText("Status", MARGIN_X + 438f, y + 14f, paint)
            y += 22f

            items.forEachIndexed { idx, item ->
                if (y > A4_H - 108f) {
                    drawFooter(canvas, paint, A4_W, A4_H, stamp)
                    doc.finishPage(page)
                    pageNum += 1
                    page = doc.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, pageNum).create())
                    canvas = page.canvas
                    y = 40f
                }
                val rowH = 38f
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
                paint.textSize = 8.0f
                canvas.drawText("${idx + 1}", MARGIN_X + 6f, y + 14f, paint)
                canvas.drawText("[${item.category}] ${item.title}".take(54), MARGIN_X + 28f, y + 14f, paint)
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                paint.color = Muted
                paint.textSize = 7.2f
                canvas.drawText(item.notes.ifBlank { "-" }.take(64), MARGIN_X + 28f, y + 27f, paint)
                paint.color = InkText
                paint.textSize = 8.0f
                canvas.drawText(item.classGroup, MARGIN_X + 290f, y + 18f, paint)
                canvas.drawText(DateTimeUtil.formatIsoToDisplay(item.dueDateIso), MARGIN_X + 345f, y + 18f, paint)
                paint.color = if (item.status == "Selesai") Color.rgb(30, 111, 80) else Gold
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                canvas.drawText(item.badgeText(), MARGIN_X + 438f, y + 18f, paint)
                y += rowH
            }

            drawSignatureBlock(canvas, paint, A4_W, eff, y + 20f)
            drawFooter(canvas, paint, A4_W, A4_H, stamp)
            doc.finishPage(page)
        }
    }

    fun printStudentPortfolioBundlePdf(
        context: Context,
        profile: TeacherProfile?,
        student: StudentRecord,
        assessments: List<AssessmentRecord>,
        attendance: List<DailyAttendanceEntry>,
        literacyLogs: List<LiteracyLogEntry>,
        madingWorks: List<MadingWorkItem>,
        extras: List<ExtracurricularGrade>,
        peers: List<PeerAssessmentRecord>,
        graduateObs: List<GraduateObservationRecord>,
        meetings: List<ParentMeetingRecord>
    ) {
        val eff = SchoolIdentity.effective(profile, context)
        val stamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "Portofolio_${student.fullName.replace(Regex("[^a-zA-Z0-9]+"), "_")}", PrintAttributes.MediaSize.ISO_A4) { doc ->
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            var pageNum = 1
            var page = doc.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, pageNum).create())
            var canvas = page.canvas
            var y = KopSuratHelper.drawOfficialKop(context, canvas, paint, A4_W, MARGIN_X, 26f, eff)

            fun ensureSpace(needed: Float) {
                if (y + needed > A4_H - 64f) {
                    drawFooter(canvas, paint, A4_W, A4_H, stamp)
                    doc.finishPage(page)
                    pageNum += 1
                    page = doc.startPage(PdfDocument.PageInfo.Builder(A4_W, A4_H, pageNum).create())
                    canvas = page.canvas
                    y = 38f
                }
            }

            fun sectionHeader(title: String) {
                ensureSpace(34f)
                paint.style = Paint.Style.FILL
                paint.color = AccentFill
                canvas.drawRect(MARGIN_X, y, A4_W - MARGIN_X, y + 18f, paint)
                paint.color = InkBlue
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                paint.textSize = 8.8f
                paint.textAlign = Paint.Align.LEFT
                canvas.drawText(title, MARGIN_X + 8f, y + 12.5f, paint)
                y += 26f
            }

            fun lineText(text: String, muted: Boolean = false) {
                ensureSpace(15f)
                paint.style = Paint.Style.FILL
                paint.color = if (muted) Muted else InkText
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                paint.textSize = 8.0f
                paint.textAlign = Paint.Align.LEFT
                canvas.drawText(text.take(96), MARGIN_X + 10f, y, paint)
                y += 13f
            }

            paint.textAlign = Paint.Align.CENTER
            paint.color = InkBlue
            paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            paint.textSize = 12.5f
            canvas.drawText("PORTOFOLIO DIGITAL SISWA PER SEMESTER", A4_W / 2f, y + 6f, paint)
            y += 22f

            // Identity summary box
            paint.style = Paint.Style.STROKE
            paint.color = Gold
            paint.strokeWidth = 1.2f
            canvas.drawRoundRect(RectF(MARGIN_X, y, A4_W - MARGIN_X, y + 48f), 6f, 6f, paint)
            paint.style = Paint.Style.FILL
            paint.textAlign = Paint.Align.LEFT
            paint.color = InkBlue
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            paint.textSize = 10.5f
            canvas.drawText(student.fullName, MARGIN_X + 12f, y + 19f, paint)
            paint.color = InkText
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            paint.textSize = 8.2f
            canvas.drawText(
                "NISN: ${student.nisn.ifBlank { "-" }}  •  Kelas: ${student.classGroup}  •  Semester ${eff.semester}  •  TP ${eff.academicYear}",
                MARGIN_X + 12f,
                y + 35f,
                paint
            )
            y += 60f

            // 1. Akademik
            val avg = if (assessments.isNotEmpty()) assessments.map { it.score }.average() else 0.0
            sectionHeader("1. REKAP NILAI BAHASA INDONESIA (${assessments.size} Asesmen)")
            if (assessments.isEmpty()) {
                lineText("Belum ada nilai tercatat.", muted = true)
            } else {
                lineText("Rata-rata: ${String.format(LocaleId, "%.1f", avg)} • Predikat: ${scorePredicate(avg)}")
                assessments.take(15).forEachIndexed { i, a ->
                    lineText("${i + 1}. [${a.assessmentType}] ${a.title} — Skor: ${a.score} (${a.attendanceStatus})")
                }
            }
            y += 6f

            // 2. Presensi
            val h = attendance.count { it.statusCode == "H" }
            val s = attendance.count { it.statusCode == "S" }
            val iz = attendance.count { it.statusCode == "I" }
            val aCnt = attendance.count { it.statusCode == "A" }
            val totalAtt = h + s + iz + aCnt
            val pctH = if (totalAtt > 0) (h * 100 / totalAtt) else 0
            sectionHeader("2. RINGKASAN PRESENSI KEHADIRAN")
            lineText("Hadir (H): $h  •  Sakit (S): $s  •  Izin (I): $iz  •  Alpha (A): $aCnt  •  Persentase Hadir: $pctH%")
            y += 6f

            // 3. GLS & Mading
            sectionHeader("3. LITERASI SEKOLAH (GLS) & KARYA MADING")
            val totalPages = literacyLogs.sumOf { it.pagesRead }
            val totalStars = literacyLogs.sumOf { it.starRating }
            lineText("Buku dibaca: ${literacyLogs.size} buku • Total halaman: $totalPages hlm • Bintang literasi: $totalStars")
            literacyLogs.take(5).forEach { l -> lineText("• ${l.bookTitle} (${l.pagesRead} hlm, ${l.starRating}★)", muted = true) }
            if (madingWorks.isNotEmpty()) {
                lineText("Karya Mading Terpublikasi: ${madingWorks.size} karya")
                madingWorks.take(5).forEach { m ->
                    val tag = if (m.isFeaturedBest) " [Karya Terbaik]" else ""
                    lineText("• [${m.category}] ${m.title}$tag (${m.editionMonth})", muted = true)
                }
            }
            y += 6f

            // 4. Ekskul & Peer
            sectionHeader("4. EKSTRAKURIKULER & PENILAIAN ANTAR-TEMAN")
            if (extras.isEmpty() && peers.isEmpty()) {
                lineText("Belum ada catatan ekstrakurikuler atau penilaian antar-teman.", muted = true)
            } else {
                extras.forEach { e -> lineText("• Ekskul ${e.activityName}: ${e.predicate} — ${e.note.ifBlank { "-" }}") }
                peers.forEach { p -> lineText("• Peer (${p.topic}): Skor ${p.finalScore} (Penilai: ${p.evaluatorName})", muted = true) }
            }
            y += 6f

            // 5. 8 Dimensi Lulusan
            sectionHeader("5. OBSERVASI 8 DIMENSI PROFIL LULUSAN (KEMENDIKDASMEN)")
            if (graduateObs.isEmpty()) {
                lineText("Belum ada catatan observasi karakter.", muted = true)
            } else {
                graduateObs.take(8).forEach { g ->
                    val dim = GraduateDimension.fromRaw(g.dimension).shortLabel
                    val lv = MasteryLevel.fromRaw(g.level).code
                    lineText("• $dim: [$lv] ${g.note.ifBlank { "-" }} (${g.dateDisplay})")
                }
            }
            y += 6f

            // 6. Wali Murid
            sectionHeader("6. CATATAN PERTEMUAN WALI MURID")
            if (meetings.isEmpty()) {
                lineText("Tidak ada catatan pertemuan wali murid pada periode ini.", muted = true)
            } else {
                meetings.take(5).forEach { m ->
                    lineText("• ${m.dateDisplay} [${m.meetingType}] Topik: ${m.topic} — Tindak lanjut: ${m.followUp.ifBlank { "-" }}")
                }
            }

            ensureSpace(92f)
            drawSignatureBlock(canvas, paint, A4_W, eff, y + 18f)
            drawFooter(canvas, paint, A4_W, A4_H, stamp)
            doc.finishPage(page)
        }
    }

    private fun drawSignatureBlock(
        canvas: Canvas,
        paint: Paint,
        pageW: Int,
        eff: TeacherProfile,
        startY: Float
    ) {
        val y = startY.coerceAtMost(A4_H - 96f)
        paint.textAlign = Paint.Align.LEFT
        paint.style = Paint.Style.FILL
        paint.color = InkText
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        paint.textSize = 8.2f
        val rightX = pageW - MARGIN_X - 180f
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

    private fun drawFooter(canvas: Canvas, paint: Paint, pageW: Int, pageH: Int, stamp: String) {
        val fy = pageH - 18f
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
        mediaSize: PrintAttributes.MediaSize,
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
        val attrs = PrintAttributes.Builder()
            .setMediaSize(mediaSize)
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
                    FileOutputStream(destination.fileDescriptor).use { out ->
                        doc.writeTo(out)
                    }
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
