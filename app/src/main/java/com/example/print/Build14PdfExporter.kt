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
import com.example.ai.GeneratedQuickQuizResult
import com.example.core.AppMetadata
import com.example.core.DateTimeUtil
import com.example.core.ERaporRow
import com.example.core.ParentMeetingRecord
import com.example.core.ParentMeetingStore
import com.example.core.QuizScoreboardSession
import com.example.data.TeacherProfile
import com.example.data.findActivity
import java.io.FileOutputStream

/**
 * Mesin cetak PDF resmi Build 14 (v2.1.0):
 * 1. Ringkasan Template e-Rapor SMP (Landscape A4)
 * 2. Paket Soal Cepat dari Materi PDF/Teks AI + Kunci Jawaban (Portrait A4)
 * 3. Rekap Papan Skor Kelompok & Kuis Cepat (Portrait A4)
 * 4. Berita Acara Pertemuan Wali Murid + Tanda Tangan Digital (Portrait A4)
 */
object Build14PdfExporter {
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
    private val ReadyGreen = Color.parseColor("#1E6F50")

    fun printERaporSummary(
        context: Context,
        profile: TeacherProfile?,
        rows: List<ERaporRow>,
        classLabel: String,
        kktp: Int
    ) {
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "${AppMetadata.APP_NAME} - Rekap e-Rapor $classLabel", isLandscape = true) { pdf ->
            var pageNo = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(LAND_W, LAND_H, pageNo).create())
            var c = page.canvas
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            var y = drawKop(context, c, p, LAND_W, profile)
            y = drawBanner(c, p, LAND_W, y, "REKAP NILAI & DESKRIPSI e-RAPOR BAHASA INDONESIA — ${classLabel.uppercase()} (KKTP $kktp)")

            val cols = floatArrayOf(24f, 68f, 128f, 48f, 40f, 36f, 62f, 368f) // total 774 = 842 - 68
            val headers = listOf("No", "NISN", "Nama Peserta Didik", "Rombel", "NA", "Pred.", "Status", "Deskripsi Capaian Kompetensi")
            y = drawERaporRow(c, p, cols, y, headers, isHeader = true, minH = 22f)

            rows.forEach { r ->
                val descLines = wrap(p, r.competencyDescription, cols[7] - 8f, 6.7f).take(3)
                val rowH = maxOf(20f, descLines.size * 9.5f + 7f)
                if (y + rowH > LAND_H - 96f) {
                    drawFooter(c, p, LAND_W, LAND_H, timestamp, pageNo)
                    pdf.finishPage(page)
                    pageNo += 1
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(LAND_W, LAND_H, pageNo).create())
                    c = page.canvas
                    y = 34f
                    y = drawERaporRow(c, p, cols, y, headers, isHeader = true, minH = 22f)
                }
                y = drawERaporRow(
                    c, p, cols, y,
                    listOf(
                        r.no.toString(),
                        r.nisn,
                        r.studentName.take(26),
                        r.classGroup,
                        r.finalScore.toString(),
                        r.predicate,
                        r.status,
                        descLines.joinToString("\n")
                    ),
                    isHeader = false,
                    minH = rowH
                )
            }

            if (y + 82f > LAND_H - 36f) {
                drawFooter(c, p, LAND_W, LAND_H, timestamp, pageNo)
                pdf.finishPage(page)
                pageNo += 1
                page = pdf.startPage(PdfDocument.PageInfo.Builder(LAND_W, LAND_H, pageNo).create())
                c = page.canvas
                y = 44f
            }
            drawSignature(c, p, profile, LAND_W, y + 14f, profile?.cityName?.ifBlank { "Kota" } ?: "Kota")
            drawFooter(c, p, LAND_W, LAND_H, timestamp, pageNo)
            pdf.finishPage(page)
        }
    }

    fun printQuickQuiz(
        context: Context,
        profile: TeacherProfile?,
        grade: Int,
        result: GeneratedQuickQuizResult
    ) {
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "${AppMetadata.APP_NAME} - Soal Cepat Kls $grade", isLandscape = false) { pdf ->
            var pageNo = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageNo).create())
            var c = page.canvas
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            var y = drawKop(context, c, p, PORT_W, profile)
            y = drawBanner(c, p, PORT_W, y, "LEMBAR LATIHAN / KUIS — KELAS $grade • ${result.topic.uppercase().take(36)}")

            p.color = TextDark; p.textSize = 8.4f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            c.drawText("Nama Siswa : ____________________________   Kelas : __________   Tanggal : ______________", MX, y + 4f, p)
            y += 20f

            result.items.forEachIndexed { idx, item ->
                val qLines = wrap(p, "${idx + 1}. [${item.questionType}] ${item.questionText}", PORT_W - MX * 2 - 4f, 8.6f)
                val estH = qLines.size * 12f + if (item.questionType == "PG") item.options.size * 12f + 12f else 54f
                if (y + estH > PORT_H - 48f) {
                    drawFooter(c, p, PORT_W, PORT_H, timestamp, pageNo)
                    pdf.finishPage(page)
                    pageNo += 1
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageNo).create())
                    c = page.canvas
                    y = 40f
                }
                p.color = InkDeep; p.textSize = 8.6f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                qLines.forEach { ln -> c.drawText(ln, MX, y, p); y += 12f }
                p.color = TextDark; p.textSize = 8.2f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                if (item.questionType == "PG") {
                    val letters = listOf("A", "B", "C", "D")
                    item.options.forEachIndexed { oi, opt ->
                        val optLines = wrap(p, "${letters.getOrElse(oi) { "-" }}. $opt", PORT_W - MX * 2 - 18f, 8.2f)
                        optLines.forEach { ln -> c.drawText(ln, MX + 14f, y, p); y += 11.5f }
                    }
                } else {
                    p.color = Border; p.strokeWidth = 0.7f
                    repeat(3) {
                        y += 14f
                        c.drawLine(MX + 10f, y, PORT_W - MX, y, p)
                    }
                }
                y += 10f
            }
            drawFooter(c, p, PORT_W, PORT_H, timestamp, pageNo)
            pdf.finishPage(page)

            // Halaman Kunci Jawaban Guru
            pageNo += 1
            page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageNo).create())
            c = page.canvas
            y = drawKop(context, c, p, PORT_W, profile)
            y = drawBanner(c, p, PORT_W, y, "KUNCI JAWABAN & PEGANGAN GURU — ${result.topic.uppercase().take(36)}")
            result.items.forEachIndexed { idx, item ->
                val lines = wrap(p, "${idx + 1}. (${item.questionType} • ${item.difficultyLabel}) — Kunci: ${item.answerKey}", PORT_W - MX * 2, 8.5f)
                lines.forEach { ln ->
                    if (y > PORT_H - 96f) {
                        drawFooter(c, p, PORT_W, PORT_H, timestamp, pageNo)
                        pdf.finishPage(page)
                        pageNo += 1
                        page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageNo).create())
                        c = page.canvas
                        y = 40f
                    }
                    p.color = TextDark; p.textSize = 8.5f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                    c.drawText(ln, MX, y, p)
                    y += 13f
                }
                y += 4f
            }
            drawSignature(c, p, profile, PORT_W, maxOf(y + 18f, PORT_H - 120f), profile?.cityName?.ifBlank { "Kota" } ?: "Kota")
            drawFooter(c, p, PORT_W, PORT_H, timestamp, pageNo)
            pdf.finishPage(page)
        }
    }

    fun printScoreboardRecap(
        context: Context,
        profile: TeacherProfile?,
        session: QuizScoreboardSession
    ) {
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "${AppMetadata.APP_NAME} - Papan Skor ${session.classGroup}", isLandscape = false) { pdf ->
            val page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, 1).create())
            val c = page.canvas
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            var y = drawKop(context, c, p, PORT_W, profile)
            y = drawBanner(c, p, PORT_W, y, "REKAP PAPAN SKOR KELOMPOK — ${session.classGroup.uppercase()}")

            p.color = TextDark; p.textSize = 9f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText("Kegiatan / Kuis : ${session.title}", MX, y + 6f, p)
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL); p.color = Muted; p.textSize = 8f
            c.drawText("Diperbarui: ${session.updatedDisplay}", MX, y + 19f, p)
            y += 30f

            val ranked = session.groups.sortedByDescending { it.score }
            val maxScore = ranked.maxOfOrNull { it.score }?.coerceAtLeast(1) ?: 1
            ranked.forEachIndexed { idx, g ->
                if (y + 38f > PORT_H - 150f) return@forEachIndexed
                p.style = Paint.Style.FILL; p.color = if (idx == 0) Cream else Color.WHITE
                c.drawRoundRect(MX, y, PORT_W - MX, y + 34f, 6f, 6f, p)
                p.style = Paint.Style.STROKE; p.color = if (idx == 0) Gold else Border; p.strokeWidth = 0.8f
                c.drawRoundRect(MX, y, PORT_W - MX, y + 34f, 6f, 6f, p)

                p.style = Paint.Style.FILL
                p.color = if (idx == 0) Gold else InkBlue; p.textSize = 10f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                c.drawText("#${idx + 1}", MX + 10f, y + 15f, p)
                p.color = TextDark; p.textSize = 9.2f
                c.drawText(g.name, MX + 36f, y + 15f, p)
                if (g.membersSummary.isNotBlank()) {
                    p.color = Muted; p.textSize = 7.2f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                    c.drawText(g.membersSummary.take(64), MX + 36f, y + 27f, p)
                }

                // Simple progress bar
                val barX = PORT_W - MX - 165f
                val barW = 100f
                val ratio = (g.score.toFloat() / maxScore).coerceIn(0f, 1f)
                p.color = Color.parseColor("#E6DEC8")
                c.drawRoundRect(barX, y + 12f, barX + barW, y + 21f, 4f, 4f, p)
                p.color = if (idx == 0) ReadyGreen else InkBlue
                c.drawRoundRect(barX, y + 12f, barX + barW * ratio, y + 21f, 4f, 4f, p)

                p.textAlign = Paint.Align.RIGHT; p.color = InkDeep; p.textSize = 12f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                c.drawText("${g.score} pt", PORT_W - MX - 10f, y + 21f, p)
                p.textAlign = Paint.Align.LEFT
                y += 42f
            }

            if (session.events.isNotEmpty()) {
                y += 8f
                p.color = InkBlue; p.textSize = 8.8f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                c.drawText("Riwayat Poin Terbaru", MX, y, p)
                y += 12f
                p.color = Muted; p.textSize = 7.6f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                session.events.take(8).forEach { ev ->
                    if (y < PORT_H - 120f) {
                        val sign = if (ev.delta >= 0) "+${ev.delta}" else ev.delta.toString()
                        c.drawText("• [${ev.timeDisplay}] ${ev.groupName} ($sign pt) ${ev.note}", MX + 6f, y, p)
                        y += 11.5f
                    }
                }
            }

            drawSignature(c, p, profile, PORT_W, maxOf(y + 18f, PORT_H - 122f), profile?.cityName?.ifBlank { "Kota" } ?: "Kota")
            drawFooter(c, p, PORT_W, PORT_H, timestamp, 1)
            pdf.finishPage(page)
        }
    }

    fun printParentMeetingMinutes(
        context: Context,
        profile: TeacherProfile?,
        record: ParentMeetingRecord
    ) {
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "${AppMetadata.APP_NAME} - Berita Acara Wali Murid", isLandscape = false) { pdf ->
            val page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, 1).create())
            val c = page.canvas
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            var y = drawKop(context, c, p, PORT_W, profile)
            y = drawBanner(c, p, PORT_W, y, "BERITA ACARA ${record.meetingType.uppercase()}")

            fun drawField(label: String, value: String) {
                p.color = InkBlue; p.textSize = 8.4f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                c.drawText(label, MX, y, p)
                p.color = TextDark; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                c.drawText(": $value", MX + 125f, y, p)
                y += 15f
            }

            drawField("Tanggal Pertemuan", record.dateDisplay.ifBlank { DateTimeUtil.todayDisplayLong() })
            drawField("Nama Peserta Didik", "${record.studentName} (${record.classGroup})")
            drawField("Nama Orang Tua / Wali", record.parentName.ifBlank { "-" })
            drawField("Jenis Pertemuan", record.meetingType)
            drawField("Topik Pembahasan", record.topic.ifBlank { "-" })
            y += 8f

            y = drawNoteBox(c, p, y, "Ringkasan Hasil Konsultasi / Pertemuan", record.summary.ifBlank { "-" }, minHeight = 130f)
            y += 14f
            y = drawNoteBox(c, p, y, "Kesepakatan & Tindak Lanjut Bersama", record.followUp.ifBlank { "-" }, minHeight = 110f)
            y += 28f

            // Digital Signature Blocks
            val lx = MX + 12f
            val rx = PORT_W - MX - 200f
            val city = profile?.cityName?.ifBlank { "Kota" } ?: "Kota"
            p.color = TextDark; p.textSize = 8.4f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            c.drawText("Orang Tua / Wali Murid,", lx, y, p)
            c.drawText("$city, ${record.dateDisplay.ifBlank { DateTimeUtil.todayDisplayLong() }}", rx, y, p)
            c.drawText("Guru Bahasa Indonesia,", rx, y + 12f, p)

            val parentSigBmp = ParentMeetingStore.loadSignatureBitmap(context, record.parentSignatureFile)
            val teacherSigBmp = ParentMeetingStore.loadSignatureBitmap(context, record.teacherSignatureFile)

            val sigBoxTop = y + 20f
            val sigBoxH = 62f
            p.style = Paint.Style.STROKE; p.color = Border; p.strokeWidth = 0.6f
            c.drawRoundRect(lx, sigBoxTop, lx + 170f, sigBoxTop + sigBoxH, 4f, 4f, p)
            c.drawRoundRect(rx, sigBoxTop, rx + 170f, sigBoxTop + sigBoxH, 4f, 4f, p)

            parentSigBmp?.let { bmp ->
                c.drawBitmap(bmp, null, RectF(lx + 6f, sigBoxTop + 4f, lx + 164f, sigBoxTop + sigBoxH - 4f), p)
            }
            teacherSigBmp?.let { bmp ->
                c.drawBitmap(bmp, null, RectF(rx + 6f, sigBoxTop + 4f, rx + 164f, sigBoxTop + sigBoxH - 4f), p)
            }

            p.style = Paint.Style.FILL; p.color = TextDark; p.textSize = 8.6f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText(record.parentName.ifBlank { "..........................." }, lx, sigBoxTop + sigBoxH + 16f, p)
            c.drawText(profile?.teacherName?.ifBlank { "..........................." } ?: "...........................", rx, sigBoxTop + sigBoxH + 16f, p)
            p.color = Muted; p.textSize = 7.4f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            c.drawText("Wali Murid dari ${record.studentName}", lx, sigBoxTop + sigBoxH + 28f, p)
            c.drawText("NIP. ${profile?.teacherNip?.ifBlank { "-" } ?: "-"}", rx, sigBoxTop + sigBoxH + 28f, p)

            drawFooter(c, p, PORT_W, PORT_H, timestamp, 1)
            pdf.finishPage(page)
        }
    }

    private fun drawNoteBox(c: Canvas, p: Paint, yStart: Float, title: String, body: String, minHeight: Float): Float {
        val lines = wrap(p, body, PORT_W - MX * 2 - 20f, 8.6f)
        val boxH = maxOf(minHeight, lines.size * 13f + 34f)
        p.style = Paint.Style.FILL; p.color = Cream
        c.drawRoundRect(MX, yStart, PORT_W - MX, yStart + boxH, 6f, 6f, p)
        p.style = Paint.Style.STROKE; p.color = Border; p.strokeWidth = 0.8f
        c.drawRoundRect(MX, yStart, PORT_W - MX, yStart + boxH, 6f, 6f, p)
        p.style = Paint.Style.FILL; p.color = InkBlue; p.textSize = 8.6f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText(title, MX + 10f, yStart + 16f, p)
        p.color = TextDark; p.textSize = 8.6f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        var ty = yStart + 32f
        lines.forEach { ln ->
            if (ty < yStart + boxH - 8f) {
                c.drawText(ln, MX + 10f, ty, p)
                ty += 13f
            }
        }
        return yStart + boxH
    }

    private fun drawERaporRow(
        c: Canvas,
        p: Paint,
        cols: FloatArray,
        y: Float,
        vals: List<String>,
        isHeader: Boolean,
        minH: Float
    ): Float {
        p.style = Paint.Style.FILL; p.color = if (isHeader) InkBlue else Color.WHITE
        c.drawRect(MX, y, MX + cols.sum(), y + minH, p)
        p.style = Paint.Style.STROKE; p.color = Border; p.strokeWidth = 0.55f
        c.drawRect(MX, y, MX + cols.sum(), y + minH, p)
        var x = MX
        cols.forEach { cw -> c.drawLine(x, y, x, y + minH, p); x += cw }
        p.style = Paint.Style.FILL; p.color = if (isHeader) Color.WHITE else TextDark
        p.textSize = if (isHeader) 7.1f else 6.8f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, if (isHeader) Typeface.BOLD else Typeface.NORMAL)
        x = MX
        vals.forEachIndexed { idx, v ->
            if (idx == 7 && !isHeader) {
                p.textAlign = Paint.Align.LEFT
                val lines = v.split("\n")
                var ly = y + 10f
                lines.forEach { ln -> c.drawText(ln, x + 4f, ly, p); ly += 9.5f }
            } else if (idx == 2 || idx == 7) {
                p.textAlign = Paint.Align.LEFT
                c.drawText(v, x + 4f, y + minH * 0.58f, p)
            } else {
                p.textAlign = Paint.Align.CENTER
                c.drawText(v, x + cols[idx] / 2f, y + minH * 0.58f, p)
            }
            x += cols[idx]
        }
        p.textAlign = Paint.Align.LEFT
        return y + minH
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

    private fun launchPdf(context: Context, jobName: String, isLandscape: Boolean, build: (PdfDocument) -> Unit) {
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
