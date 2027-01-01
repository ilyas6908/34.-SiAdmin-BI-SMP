package com.example.print

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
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
import com.example.core.AnbkPacket
import com.example.core.AppMetadata
import com.example.core.DateTimeUtil
import com.example.core.MadingPortfolioStore
import com.example.core.MadingWorkItem
import com.example.core.QrCodeHelper
import com.example.core.SchoolIdentity
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.data.findActivity
import java.io.FileOutputStream

data class JpRombelRow(
    val grade: Int,
    val classGroup: String,
    val targetJp: Int,
    val realizedJp: Int,
    val journalCount: Int
) {
    val percent: Int get() = if (targetJp <= 0) 0 else ((realizedJp * 100f) / targetJp).toInt().coerceAtLeast(0)
}

/**
 * Mesin cetak PDF resmi Build 17 (v2.4.0) dengan KopSuratHelper SMPN 1 Gondang
 * serta footer wajib PAKETAPLIKASI.MD pada setiap halaman.
 */
object Build17PdfExporter {
    private const val PORT_W = 595
    private const val PORT_H = 842
    private const val LAND_W = 842
    private const val LAND_H = 595
    private const val MX = 34f

    private val InkBlue = Color.rgb(27, 54, 93)
    private val InkDeep = Color.rgb(18, 36, 63)
    private val Gold = Color.rgb(156, 122, 44)
    private val GoldLight = Color.rgb(218, 193, 128)
    private val CreamCert = Color.rgb(253, 250, 241)
    private val CreamHeader = Color.rgb(241, 234, 222)
    private val Border = Color.rgb(209, 200, 182)
    private val TextDark = Color.rgb(30, 36, 48)
    private val Muted = Color.rgb(91, 100, 114)
    private val ReadyGreen = Color.rgb(30, 111, 80)
    private val WarnAmber = Color.rgb(176, 108, 12)
    private val DangerRed = Color.rgb(168, 42, 42)

    // 1. Paket Tryout ANBK/Literasi + Kunci & Rubrik
    fun printAnbkPacketPdf(
        context: Context,
        profile: TeacherProfile?,
        packet: AnbkPacket
    ) {
        val eff = SchoolIdentity.effective(profile, context)
        val ts = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "${AppMetadata.APP_NAME} - ${packet.title}", isLandscape = false) { pdf ->
            var pageNo = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageNo).create())
            var c = page.canvas
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            var y = KopSuratHelper.drawOfficialKop(context, c, p, PORT_W, MX, 18f, eff, 46f)
            y = drawBanner(c, p, PORT_W, y, "LATIHAN SOAL HOTS & TRYOUT LITERASI ANBK — KELAS IX")

            p.color = InkDeep; p.textSize = 9.8f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText(packet.title, MX, y + 10f, p)
            y += 15f
            p.color = Muted; p.textSize = 7.8f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            c.drawText("Kategori: ${packet.textCategory}  •  Alokasi Waktu: ${packet.targetMinutes} menit  •  Nama/Kelas: ________________________", MX, y + 8f, p)
            y += 18f

            // Stimulus Box
            p.color = CreamHeader; p.style = Paint.Style.FILL
            val stimLines = wrap(p, packet.stimulusBody, PORT_W - MX * 2 - 20f, 8.2f)
            val boxH = stimLines.size * 11.4f + 30f
            c.drawRoundRect(RectF(MX, y, PORT_W - MX, y + boxH), 6f, 6f, p)
            p.style = Paint.Style.STROKE; p.color = Gold; p.strokeWidth = 0.8f
            c.drawRoundRect(RectF(MX, y, PORT_W - MX, y + boxH), 6f, 6f, p)
            p.style = Paint.Style.FILL
            p.color = InkBlue; p.textSize = 9.0f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText("STIMULUS: ${packet.stimulusTitle}", MX + 10f, y + 15f, p)
            p.color = TextDark; p.textSize = 8.2f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            var sy = y + 28f
            stimLines.forEach { line ->
                c.drawText(line, MX + 10f, sy, p)
                sy += 11.4f
            }
            y += boxH + 14f

            packet.questions.forEachIndexed { idx, q ->
                val need = if (q.type == "URAIAN") 92f else 82f
                if (y + need > PORT_H - 46f) {
                    drawFooter(c, p, PORT_W, PORT_H, ts, pageNo)
                    pdf.finishPage(page)
                    pageNo++
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageNo).create())
                    c = page.canvas
                    y = KopSuratHelper.drawOfficialKop(context, c, p, PORT_W, MX, 18f, eff, 42f)
                }
                p.color = InkBlue; p.textSize = 8.4f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                val qLabel = "${idx + 1}. [${q.type.replace("_", " ")} • ${q.level}]"
                c.drawText(qLabel, MX, y + 9f, p)
                y += 12f
                p.color = TextDark; p.textSize = 8.3f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                wrap(p, q.prompt, PORT_W - MX * 2 - 8f, 8.3f).forEach { line ->
                    c.drawText(line, MX + 6f, y + 9f, p)
                    y += 11.5f
                }
                if (q.options.isNotEmpty()) {
                    q.options.forEach { opt ->
                        wrap(p, opt, PORT_W - MX * 2 - 20f, 8.1f).forEach { line ->
                            c.drawText(line, MX + 14f, y + 9f, p)
                            y += 11f
                        }
                    }
                } else {
                    p.style = Paint.Style.STROKE; p.color = Border; p.strokeWidth = 0.7f
                    c.drawLine(MX + 10f, y + 18f, PORT_W - MX - 10f, y + 18f, p)
                    c.drawLine(MX + 10f, y + 34f, PORT_W - MX - 10f, y + 34f, p)
                    p.style = Paint.Style.FILL
                    y += 40f
                }
                y += 10f
            }

            drawFooter(c, p, PORT_W, PORT_H, ts, pageNo)
            pdf.finishPage(page)

            // Halaman Kunci Jawaban & Rubrik Pembahasan
            pageNo++
            val keyPage = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageNo).create())
            val kc = keyPage.canvas
            var ky = KopSuratHelper.drawOfficialKop(context, kc, p, PORT_W, MX, 18f, eff, 44f)
            ky = drawBanner(kc, p, PORT_W, ky, "KUNCI JAWABAN & RUBRIK PEMBAHASAN (PEGANGAN GURU)")
            packet.questions.forEachIndexed { idx, q ->
                val ansText = if (q.options.isNotEmpty()) {
                    q.correctIndices.mapNotNull { q.options.getOrNull(it)?.take(2) }.joinToString(", ")
                } else "Lihat rubrik uraian"
                p.color = InkBlue; p.textSize = 8.5f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                kc.drawText("${idx + 1}. Kunci: $ansText  (${q.level})", MX, ky + 10f, p)
                ky += 13f
                p.color = TextDark; p.textSize = 8.1f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                wrap(p, q.rubricOrExplanation, PORT_W - MX * 2 - 10f, 8.1f).forEach { line ->
                    kc.drawText(line, MX + 10f, ky + 8f, p)
                    ky += 11.2f
                }
                ky += 8f
            }
            drawSignature(kc, p, eff, PORT_W, maxOf(ky + 18f, PORT_H - 120f))
            drawFooter(kc, p, PORT_W, PORT_H, ts, pageNo)
            pdf.finishPage(keyPage)
        }
    }

    // 2. Edisi Mading Literasi Sekolah (Portrait A4)
    fun printMadingEditionPdf(
        context: Context,
        profile: TeacherProfile?,
        editionTitle: String,
        works: List<MadingWorkItem>
    ) {
        if (works.isEmpty()) return
        val eff = SchoolIdentity.effective(profile, context)
        val ts = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "${AppMetadata.APP_NAME} - Mading $editionTitle", isLandscape = false) { pdf ->
            var pageNo = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageNo).create())
            var c = page.canvas
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            var y = KopSuratHelper.drawOfficialKop(context, c, p, PORT_W, MX, 18f, eff, 46f)
            y = drawBanner(c, p, PORT_W, y, "EDISI MADING & PORTOFOLIO LITERASI — ${editionTitle.uppercase()}")

            works.forEach { w ->
                val excerptLines = wrap(p, w.excerpt, PORT_W - MX * 2 - 92f, 8.0f).take(6)
                val cardH = maxOf(82f, excerptLines.size * 11f + 38f)
                if (y + cardH > PORT_H - 46f) {
                    drawFooter(c, p, PORT_W, PORT_H, ts, pageNo)
                    pdf.finishPage(page)
                    pageNo++
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageNo).create())
                    c = page.canvas
                    y = KopSuratHelper.drawOfficialKop(context, c, p, PORT_W, MX, 18f, eff, 42f)
                }
                p.color = Color.WHITE; p.style = Paint.Style.FILL
                c.drawRoundRect(RectF(MX, y, PORT_W - MX, y + cardH), 8f, 8f, p)
                p.color = if (w.isFeaturedBest) Gold else Border
                p.style = Paint.Style.STROKE; p.strokeWidth = if (w.isFeaturedBest) 1.5f else 0.8f
                c.drawRoundRect(RectF(MX, y, PORT_W - MX, y + cardH), 8f, 8f, p)
                p.style = Paint.Style.FILL

                val bmp = MadingPortfolioStore.loadPhotoBitmap(w.photoPath)
                if (bmp != null) {
                    c.drawBitmap(bmp, null, RectF(MX + 10f, y + 10f, MX + 72f, y + 72f), p)
                    bmp.recycle()
                } else {
                    p.color = CreamHeader
                    c.drawRoundRect(RectF(MX + 10f, y + 10f, MX + 72f, y + 72f), 6f, 6f, p)
                    p.color = InkBlue; p.textSize = 8f; p.textAlign = Paint.Align.CENTER
                    p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    c.drawText(w.category.uppercase(), MX + 41f, y + 44f, p)
                    p.textAlign = Paint.Align.LEFT
                }

                val tx = MX + 82f
                p.color = InkBlue; p.textSize = 9.4f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                val badge = if (w.isFeaturedBest) " ★ KARYA TERBAIK" else ""
                c.drawText("${w.title}$badge", tx, y + 19f, p)
                p.color = Gold; p.textSize = 7.6f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                c.drawText("${w.category} • Oleh: ${w.authorName} (${w.classGroup}) • ${w.editionMonth} • ${w.status}", tx, y + 31f, p)
                p.color = TextDark; p.textSize = 8.0f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                var ey = y + 44f
                excerptLines.forEach { ln ->
                    c.drawText(ln, tx, ey, p)
                    ey += 11f
                }
                y += cardH + 10f
            }

            drawSignature(c, p, eff, PORT_W, maxOf(y + 12f, PORT_H - 120f))
            drawFooter(c, p, PORT_W, PORT_H, ts, pageNo)
            pdf.finishPage(page)
        }
    }

    // 3. Sertifikat Penulis Terbaik Mading (Landscape A4)
    fun printMadingBestAuthorCertificatePdf(
        context: Context,
        profile: TeacherProfile?,
        work: MadingWorkItem
    ) {
        val eff = SchoolIdentity.effective(profile, context)
        val ts = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "${AppMetadata.APP_NAME} - Piagam Mading ${work.authorName}", isLandscape = true) { pdf ->
            val page = pdf.startPage(PdfDocument.PageInfo.Builder(LAND_W, LAND_H, 1).create())
            val c = page.canvas
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            p.color = CreamCert; p.style = Paint.Style.FILL
            c.drawRect(0f, 0f, LAND_W.toFloat(), LAND_H.toFloat(), p)

            p.style = Paint.Style.STROKE
            p.color = InkBlue; p.strokeWidth = 6f; c.drawRect(22f, 22f, LAND_W - 22f, LAND_H - 42f, p)
            p.color = Gold; p.strokeWidth = 2f; c.drawRect(34f, 34f, LAND_W - 34f, LAND_H - 54f, p)
            p.color = GoldLight; p.strokeWidth = 0.9f; c.drawRect(39f, 39f, LAND_W - 39f, LAND_H - 59f, p)
            p.style = Paint.Style.FILL

            SchoolLogoStore.loadLogoBitmap(context, true)?.let { c.drawBitmap(it, null, RectF(66f, 54f, 122f, 110f), p); it.recycle() }
            SchoolLogoStore.loadLogoBitmap(context, false)?.let { c.drawBitmap(it, null, RectF(LAND_W - 122f, 54f, LAND_W - 66f, 110f), p); it.recycle() }

            p.textAlign = Paint.Align.CENTER
            p.color = InkDeep; p.textSize = 9.2f; p.typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            c.drawText(eff.governmentName.uppercase(), LAND_W / 2f, 62f, p)
            p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD); p.textSize = 9.8f
            c.drawText(eff.departmentName.uppercase(), LAND_W / 2f, 74f, p)
            p.color = InkBlue; p.textSize = 14f
            c.drawText(eff.schoolName.uppercase(), LAND_W / 2f, 90f, p)
            p.color = Muted; p.textSize = 8.4f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            c.drawText("${eff.schoolAddress} • NPSN: ${eff.schoolNpsn}", LAND_W / 2f, 104f, p)

            p.color = InkBlue; p.textSize = 28f; p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            c.drawText("PIAGAM PENULIS TERBAIK MADING", LAND_W / 2f, 164f, p)
            p.color = Gold; p.textSize = 11.5f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText("EKSTRAKURIKULER LITERASI & BAHASA INDONESIA • EDISI ${work.editionMonth.uppercase()}", LAND_W / 2f, 186f, p)

            p.color = TextDark; p.textSize = 11f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            c.drawText("Diberikan sebagai penghargaan kepada:", LAND_W / 2f, 224f, p)
            p.color = InkDeep; p.textSize = 25f; p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            c.drawText(work.authorName.uppercase(), LAND_W / 2f, 260f, p)
            p.color = Muted; p.textSize = 10.5f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText("Kelas ${work.classGroup}", LAND_W / 2f, 280f, p)

            p.color = TextDark; p.textSize = 11f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            c.drawText("Atas karya ${work.category} terbaik berjudul \"${work.title}\"", LAND_W / 2f, 314f, p)
            c.drawText("yang terpilih dan diterbitkan pada Majalah Dinding Literasi ${eff.schoolName}.", LAND_W / 2f, 332f, p)

            p.textAlign = Paint.Align.LEFT
            drawSignature(c, p, eff, LAND_W, 392f)
            drawFooter(c, p, LAND_W, LAND_H, ts, 1)
            pdf.finishPage(page)
        }
    }

    // 4. Kartu QR Presensi & Peserta Ujian (8 kartu/hal A4 Portrait)
    fun printQrStudentCardsPdf(
        context: Context,
        profile: TeacherProfile?,
        students: List<StudentRecord>,
        examLabel: String,
        roomLabel: String
    ) {
        if (students.isEmpty()) return
        val eff = SchoolIdentity.effective(profile, context)
        val ts = DateTimeUtil.nowDownloadTimestamp()
        val cardsPerPage = 8
        val cols = 2
        val rows = 4
        val gapX = 14f
        val gapY = 12f
        val cardW = (PORT_W - MX * 2 - gapX) / cols
        val cardH = (PORT_H - 96f - gapY * (rows - 1)) / rows

        launchPdf(context, "${AppMetadata.APP_NAME} - Kartu QR $examLabel", isLandscape = false) { pdf ->
            students.chunked(cardsPerPage).forEachIndexed { pageIdx, chunk ->
                val pageNo = pageIdx + 1
                val page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageNo).create())
                val c = page.canvas
                val p = Paint(Paint.ANTI_ALIAS_FLAG)

                p.color = InkBlue; p.textSize = 9.5f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                c.drawText("KARTU QR PRESENSI & PESERTA UJIAN — ${eff.schoolName.uppercase()}", MX, 28f, p)
                p.color = Muted; p.textSize = 7.6f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                c.drawText("$examLabel  •  $roomLabel  •  Gunting sepanjang garis putus-putus", MX, 40f, p)

                val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Border
                    style = Paint.Style.STROKE
                    strokeWidth = 0.8f
                    pathEffect = DashPathEffect(floatArrayOf(4f, 4f), 0f)
                }

                chunk.forEachIndexed { idx, st ->
                    val r = idx / cols
                    val col = idx % cols
                    val x = MX + col * (cardW + gapX)
                    val y = 52f + r * (cardH + gapY)

                    p.color = Color.WHITE; p.style = Paint.Style.FILL
                    c.drawRect(x, y, x + cardW, y + cardH, p)
                    c.drawRect(x, y, x + cardW, y + cardH, dashPaint)

                    // Top bar
                    p.color = InkBlue
                    c.drawRect(x + 2f, y + 2f, x + cardW - 2f, y + 26f, p)
                    p.color = Color.WHITE; p.textSize = 7.2f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    c.drawText(eff.schoolName.uppercase().take(28), x + 8f, y + 12f, p)
                    p.color = GoldLight; p.textSize = 6.5f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                    c.drawText("$examLabel • $roomLabel", x + 8f, y + 21f, p)

                    // QR Code
                    val payload = QrCodeHelper.buildPayload(st)
                    val qrBmp = QrCodeHelper.generateQrBitmap(payload, 220)
                    val qrSize = minOf(82f, cardH - 54f)
                    val qrX = x + cardW - qrSize - 10f
                    val qrY = y + 36f
                    qrBmp?.let {
                        c.drawBitmap(it, null, RectF(qrX, qrY, qrX + qrSize, qrY + qrSize), p)
                        it.recycle()
                    }

                    // Student metadata
                    val maxInfoW = cardW - qrSize - 24f
                    p.color = InkDeep; p.textSize = 8.4f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    var iy = y + 46f
                    wrap(p, st.fullName.uppercase(), maxInfoW, 8.2f).take(2).forEach { ln ->
                        c.drawText(ln, x + 8f, iy, p)
                        iy += 10.5f
                    }
                    p.color = TextDark; p.textSize = 7.5f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                    c.drawText("Kelas: ${st.classGroup} (${if (st.gender == "P") "P" else "L"})", x + 8f, iy + 6f, p)
                    c.drawText("NISN: ${st.nisn.ifBlank { "-" }}", x + 8f, iy + 18f, p)
                    p.color = Muted; p.textSize = 6.4f
                    c.drawText("ID: ${st.id.take(10)}", x + 8f, y + cardH - 12f, p)
                    c.drawText("Pindai QR untuk presensi", x + 8f, y + cardH - 4f, p)
                }

                drawFooter(c, p, PORT_W, PORT_H, ts, pageNo)
                pdf.finishPage(page)
            }
        }
    }

    // 5. Laporan Progres Prota/Promes vs Realisasi JP (Landscape A4)
    fun printJpProgressReportPdf(
        context: Context,
        profile: TeacherProfile?,
        semesterLabel: String,
        targetSemesterJp: Int,
        plannedDeviceJp: Int,
        rows: List<JpRombelRow>
    ) {
        val eff = SchoolIdentity.effective(profile, context)
        val ts = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "${AppMetadata.APP_NAME} - Progres JP $semesterLabel", isLandscape = true) { pdf ->
            val page = pdf.startPage(PdfDocument.PageInfo.Builder(LAND_W, LAND_H, 1).create())
            val c = page.canvas
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            var y = KopSuratHelper.drawOfficialKop(context, c, p, LAND_W, MX, 16f, eff, 46f)
            y = drawBanner(c, p, LAND_W, y, "DASHBOARD PROGRES TARGET PROTA/PROMES VS REALISASI JP — SEMESTER ${semesterLabel.uppercase()}")

            val totalRealized = rows.sumOf { it.realizedJp }
            p.color = CreamHeader; p.style = Paint.Style.FILL
            c.drawRoundRect(RectF(MX, y, LAND_W - MX, y + 32f), 6f, 6f, p)
            p.color = InkDeep; p.textSize = 8.8f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText(
                "Target Kalender/Rombel: $targetSemesterJp JP   •   JP Perangkat Terdaftar: $plannedDeviceJp JP   •   Total Realisasi Jurnal: $totalRealized JP   •   Jumlah Rombel: ${rows.size}",
                MX + 12f, y + 20f, p
            )
            y += 44f

            val cols = floatArrayOf(40f, 110f, 95f, 95f, 95f, 240f, 99f)
            val headers = listOf("No", "Rombel / Kelas", "Target JP", "Realisasi JP", "Pertemuan", "Grafik Ketercapaian", "Status")
            y = drawTableRow(c, p, MX, y, cols, headers, true, null)
            rows.forEachIndexed { idx, r ->
                val statusColor = when {
                    r.percent >= 80 -> ReadyGreen
                    r.percent >= 50 -> WarnAmber
                    else -> DangerRed
                }
                val statusLabel = when {
                    r.percent >= 80 -> "Sesuai Target"
                    r.percent >= 50 -> "Perlu Pantau"
                    else -> "Tertinggal"
                }
                val rowTop = y
                y = drawTableRow(
                    c, p, MX, y, cols,
                    listOf(
                        "${idx + 1}",
                        "${r.classGroup} (Kls ${r.grade})",
                        "${r.targetJp} JP",
                        "${r.realizedJp} JP",
                        "${r.journalCount}x",
                        "",
                        "${r.percent}% $statusLabel"
                    ),
                    false,
                    statusColor
                )
                // Draw horizontal progress bar inside col 5
                val barX = MX + cols[0] + cols[1] + cols[2] + cols[3] + cols[4] + 8f
                val barW = cols[5] - 16f
                p.color = CreamHeader; p.style = Paint.Style.FILL
                c.drawRoundRect(RectF(barX, rowTop + 6f, barX + barW, rowTop + 15f), 4f, 4f, p)
                p.color = statusColor
                val fillW = (barW * (r.percent.coerceIn(0, 100) / 100f)).coerceAtLeast(if (r.realizedJp > 0) 4f else 0f)
                if (fillW > 0f) c.drawRoundRect(RectF(barX, rowTop + 6f, barX + fillW, rowTop + 15f), 4f, 4f, p)
            }

            if (rows.isEmpty()) {
                p.color = Muted; p.textSize = 8.4f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
                c.drawText("Belum ada data jurnal mengajar atau perangkat ajar yang tercatat.", MX + 8f, y + 18f, p)
                y += 30f
            }

            drawSignature(c, p, eff, LAND_W, maxOf(y + 24f, LAND_H - 118f))
            drawFooter(c, p, LAND_W, LAND_H, ts, 1)
            pdf.finishPage(page)
        }
    }

    private fun drawBanner(c: Canvas, p: Paint, pageW: Int, y: Float, title: String): Float {
        p.color = InkBlue; p.style = Paint.Style.FILL
        c.drawRect(MX, y, pageW - MX, y + 22f, p)
        p.color = Gold; c.drawRect(MX, y + 22f, pageW - MX, y + 24f, p)
        p.color = Color.WHITE; p.textSize = 8.8f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        c.drawText(title, pageW / 2f, y + 14.5f, p)
        p.textAlign = Paint.Align.LEFT
        return y + 32f
    }

    private fun drawTableRow(
        c: Canvas, p: Paint, startX: Float, y: Float, cols: FloatArray,
        vals: List<String>, isHeader: Boolean, accentTextColor: Int?
    ): Float {
        val h = if (isHeader) 22f else 21f
        p.style = Paint.Style.FILL
        p.color = if (isHeader) CreamHeader else Color.WHITE
        c.drawRect(startX, y, startX + cols.sum(), y + h, p)
        p.style = Paint.Style.STROKE; p.color = Border; p.strokeWidth = 0.6f
        c.drawRect(startX, y, startX + cols.sum(), y + h, p)
        p.style = Paint.Style.FILL
        p.typeface = Typeface.create(Typeface.SANS_SERIF, if (isHeader) Typeface.BOLD else Typeface.NORMAL)
        p.textSize = if (isHeader) 7.7f else 7.6f
        var x = startX
        vals.forEachIndexed { idx, v ->
            p.color = if (isHeader) InkBlue else if (idx == vals.lastIndex && accentTextColor != null) accentTextColor else TextDark
            c.drawText(v, x + 5f, y + 13.5f, p)
            x += cols[idx]
        }
        return y + h
    }

    private fun drawSignature(c: Canvas, p: Paint, eff: TeacherProfile, pageW: Int, y: Float) {
        val lx = MX + 10f
        val rx = pageW - MX - 185f
        p.color = TextDark; p.textSize = 8.2f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        c.drawText("Mengetahui,", lx, y, p)
        c.drawText("${eff.cityName}, ${DateTimeUtil.todayDisplayLong()}", rx, y, p)
        c.drawText("Kepala Sekolah", lx, y + 11.5f, p)
        c.drawText("Guru Bahasa Indonesia", rx, y + 11.5f, p)
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText(eff.principalName, lx, y + 54f, p)
        c.drawText(eff.teacherName, rx, y + 54f, p)
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL); p.color = Muted; p.textSize = 7.4f
        c.drawText("NIP. ${eff.principalNip}", lx, y + 66f, p)
        c.drawText("NIP. ${eff.teacherNip}", rx, y + 66f, p)
    }

    private fun drawFooter(c: Canvas, p: Paint, pageW: Int, pageH: Int, timestamp: String, pageNo: Int) {
        val fy = pageH - 16f
        p.color = Border; p.strokeWidth = 0.6f; p.style = Paint.Style.STROKE
        c.drawLine(MX, fy - 10f, pageW - MX, fy - 10f, p)
        p.style = Paint.Style.FILL
        p.color = InkBlue; p.textSize = 7.4f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.LEFT
        c.drawText(AppMetadata.footerCopyrightText(), MX, fy, p)
        p.color = Muted; p.textSize = 7.2f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        p.textAlign = Paint.Align.RIGHT
        c.drawText("$timestamp  •  Hal. $pageNo", pageW - MX, fy, p)
        p.textAlign = Paint.Align.LEFT
    }

    private fun wrap(p: Paint, text: String, maxW: Float, size: Float): List<String> {
        p.textSize = size
        val out = mutableListOf<String>()
        text.split("\n").forEach { para ->
            if (para.isBlank()) {
                out.add("")
                return@forEach
            }
            var cur = ""
            para.split(" ").forEach { w ->
                val cand = if (cur.isEmpty()) w else "$cur $w"
                if (p.measureText(cand) <= maxW) cur = cand
                else {
                    if (cur.isNotEmpty()) out.add(cur)
                    cur = w
                }
            }
            if (cur.isNotEmpty()) out.add(cur)
        }
        return out
    }

    private fun launchPdf(
        context: Context,
        jobName: String,
        isLandscape: Boolean,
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
            .setMediaSize(if (isLandscape) PrintAttributes.MediaSize.ISO_A4.asLandscape() else PrintAttributes.MediaSize.ISO_A4.asPortrait())
            .build()
        printManager.print(jobName, adapter, attrs)
    }
}
