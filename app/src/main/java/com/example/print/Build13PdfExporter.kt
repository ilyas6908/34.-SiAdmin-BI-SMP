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
import com.example.core.AppMetadata
import com.example.core.DateTimeUtil
import com.example.core.MindMapDoc
import com.example.core.TaskChecklistItem
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.data.findActivity
import java.io.FileOutputStream

/**
 * Mesin cetak PDF resmi Build 13 (v2.0.0):
 * 1. Daftar Cek Kelengkapan Tugas & Tagihan Siswa (Portrait A4)
 * 2. Kartu Peserta Ujian STS/SAS/SAT siap gunting (Portrait A4, 8 kartu/hal.)
 * 3. Lembar Kerja Peta Pikiran (Mind Map) & Kerangka Teks AI (Landscape A4)
 */
object Build13PdfExporter {
    private const val PORT_W = 595
    private const val PORT_H = 842
    private const val LAND_W = 842
    private const val LAND_H = 595
    private const val MX = 34f

    private val InkBlue = Color.parseColor("#1B365D")
    private val InkDeep = Color.parseColor("#12243F")
    private val Gold = Color.parseColor("#9C7A2C")
    private val Cream = Color.parseColor("#F1EADE")
    private val TextDark = Color.parseColor("#1E2430")
    private val Muted = Color.parseColor("#5B6472")
    private val Border = Color.parseColor("#D6CBB8")
    private val BranchColors = intArrayOf(
        Color.parseColor("#1B365D"),
        Color.parseColor("#9C7A2C"),
        Color.parseColor("#1E6F50"),
        Color.parseColor("#7D3C4A")
    )

    fun printTaskChecklist(
        context: Context,
        profile: TeacherProfile?,
        task: TaskChecklistItem,
        students: List<StudentRecord>
    ) {
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "${AppMetadata.APP_NAME} - Cek Tugas ${task.classGroup}", isLandscape = false) { pdf ->
            var pageNo = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageNo).create())
            var c = page.canvas
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            var y = drawKop(context, c, p, PORT_W, profile)
            y = drawBanner(c, p, PORT_W, y, "DAFTAR CEK KELENGKAPAN TUGAS — ${task.classGroup.uppercase()}")

            val studentKeys = students.map { it.id.ifBlank { it.fullName } }
            val pct = task.completionPercent(studentKeys)
            p.color = TextDark; p.textSize = 8.8f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            c.drawText("Tugas / Tagihan : ${task.title} (${task.taskType})", MX, y + 6f, p)
            c.drawText("Tenggat         : ${task.dueDisplay.ifBlank { "-" }}  •  Ketuntasan Kumpul: $pct%", MX, y + 19f, p)
            y += 30f

            val cols = floatArrayOf(28f, 110f, 223f, 88f, 78f)
            val headers = listOf("No", "NISN", "Nama Peserta Didik", "Status", "Keterangan")
            y = drawTableRow(c, p, cols, y, headers, isHeader = true, rowH = 20f)

            students.forEachIndexed { idx, st ->
                if (y + 18f > PORT_H - 96f) {
                    drawFooter(c, p, PORT_W, PORT_H, timestamp, pageNo)
                    pdf.finishPage(page)
                    pageNo += 1
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageNo).create())
                    c = page.canvas
                    y = 40f
                    y = drawTableRow(c, p, cols, y, headers, isHeader = true, rowH = 20f)
                }
                val key = st.id.ifBlank { st.fullName }
                val raw = task.statusByStudent[key] ?: "BELUM"
                val label = when (raw) {
                    "SELESAI" -> "Selesai"
                    "TERLAMBAT" -> "Terlambat"
                    else -> "Belum"
                }
                val note = when (raw) {
                    "SELESAI" -> "Sudah diterima"
                    "TERLAMBAT" -> "Diterima susulan"
                    else -> "Perlu ditagih"
                }
                y = drawTableRow(
                    c, p, cols, y,
                    listOf("${idx + 1}", st.nisn.ifBlank { "-" }, st.fullName.take(34), label, note),
                    isHeader = false,
                    rowH = 18f
                )
            }

            val city = profile?.cityName?.takeIf { it.isNotBlank() } ?: "Kota"
            drawSignature(c, p, profile, PORT_W, maxOf(y + 18f, PORT_H - 125f), city)
            drawFooter(c, p, PORT_W, PORT_H, timestamp, pageNo)
            pdf.finishPage(page)
        }
    }

    fun printExamParticipantCards(
        context: Context,
        profile: TeacherProfile?,
        examTitle: String,
        roomPrefix: String,
        classGroup: String,
        numberPrefix: String,
        students: List<StudentRecord>
    ) {
        if (students.isEmpty()) return
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "${AppMetadata.APP_NAME} - Kartu Ujian $classGroup", isLandscape = false) { pdf ->
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            val leftLogo = SchoolLogoStore.loadLogoBitmap(context, isLeft = true)
            val perPage = 8 // 2 columns x 4 rows
            val gapX = 16f
            val gapY = 14f
            val cardW = (PORT_W - MX * 2 - gapX) / 2f
            val cardH = 172f
            val startY = 36f
            val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 0.8f
                color = Gold
                pathEffect = DashPathEffect(floatArrayOf(5f, 4f), 0f)
            }

            val chunks = students.chunked(perPage)
            chunks.forEachIndexed { pageIdx, group ->
                val page = pdf.startPage(PdfDocument.PageInfo.Builder(PORT_W, PORT_H, pageIdx + 1).create())
                val c = page.canvas

                group.forEachIndexed { i, st ->
                    val col = i % 2
                    val row = i / 2
                    val cx = MX + col * (cardW + gapX)
                    val cy = startY + row * (cardH + gapY)
                    val seqNum = pageIdx * perPage + i + 1
                    val participantNo = "${numberPrefix.ifBlank { "27-01" }}-${"%03d".format(seqNum)}"

                    // Outer dashed cut guide
                    c.drawRoundRect(RectF(cx - 2f, cy - 2f, cx + cardW + 2f, cy + cardH + 2f), 8f, 8f, dashPaint)

                    // Card base
                    p.style = Paint.Style.FILL; p.color = Color.WHITE
                    c.drawRoundRect(RectF(cx, cy, cx + cardW, cy + cardH), 6f, 6f, p)
                    p.style = Paint.Style.STROKE; p.color = InkBlue; p.strokeWidth = 1.1f
                    c.drawRoundRect(RectF(cx, cy, cx + cardW, cy + cardH), 6f, 6f, p)

                    // Header bar
                    p.style = Paint.Style.FILL; p.color = InkBlue
                    c.drawRoundRect(RectF(cx, cy, cx + cardW, cy + 36f), 6f, 6f, p)
                    c.drawRect(cx, cy + 20f, cx + cardW, cy + 36f, p)
                    leftLogo?.let { c.drawBitmap(it, null, RectF(cx + 8f, cy + 6f, cx + 30f, cy + 28f), p) }
                    p.color = Color.WHITE; p.textSize = 7.4f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    p.textAlign = Paint.Align.CENTER
                    val centerOffset = if (leftLogo != null) 12f else 0f
                    c.drawText("KARTU PESERTA UJIAN", cx + cardW / 2f + centerOffset, cy + 15f, p)
                    p.color = Color.parseColor("#F6EBD0"); p.textSize = 6.5f
                    c.drawText(
                        "${profile?.schoolName?.ifBlank { "SMP NEGERI" }?.take(26) ?: "SMP NEGERI"} • ${examTitle.take(24)}",
                        cx + cardW / 2f + centerOffset,
                        cy + 27f,
                        p
                    )
                    p.textAlign = Paint.Align.LEFT

                    // Fields
                    var fy = cy + 52f
                    val fields = listOf(
                        "No. Peserta" to participantNo,
                        "Nama" to st.fullName.take(26),
                        "NISN" to st.nisn.ifBlank { "-" },
                        "Kelas / Rombel" to st.classGroup,
                        "Ruang Ujian" to roomPrefix.ifBlank { "Ruang 01" }
                    )
                    fields.forEach { (k, v) ->
                        p.color = Muted; p.textSize = 7.1f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                        c.drawText(k, cx + 10f, fy, p)
                        p.color = TextDark; p.textSize = 7.6f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        c.drawText(": $v", cx + 76f, fy, p)
                        fy += 15f
                    }

                    // Photo placeholder + signature strip
                    p.style = Paint.Style.STROKE; p.color = Border; p.strokeWidth = 0.7f
                    c.drawRect(cx + 12f, cy + 128f, cx + 48f, cy + 164f, p)
                    p.style = Paint.Style.FILL; p.color = Muted; p.textSize = 6.0f
                    p.textAlign = Paint.Align.CENTER
                    c.drawText("FOTO", cx + 30f, cy + 145f, p)
                    c.drawText("2×3", cx + 30f, cy + 154f, p)

                    p.textAlign = Paint.Align.LEFT; p.color = Muted; p.textSize = 6.4f
                    c.drawText("Kepala Sekolah,", cx + 116f, cy + 134f, p)
                    p.color = InkDeep; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    c.drawText((profile?.principalName?.ifBlank { ".................." } ?: "..................").take(24), cx + 116f, cy + 158f, p)
                }

                drawFooter(c, p, PORT_W, PORT_H, timestamp, pageIdx + 1)
                pdf.finishPage(page)
            }
        }
    }

    fun printMindMapWorksheet(
        context: Context,
        profile: TeacherProfile?,
        doc: MindMapDoc
    ) {
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        launchPdf(context, "${AppMetadata.APP_NAME} - Peta Pikiran ${doc.topic.take(18)}", isLandscape = true) { pdf ->
            val page = pdf.startPage(PdfDocument.PageInfo.Builder(LAND_W, LAND_H, 1).create())
            val c = page.canvas
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            var y = drawKop(context, c, p, LAND_W, profile)
            y = drawBanner(c, p, LAND_W, y, "PETA PIKIRAN (MIND MAP) & KERANGKA TEKS — KELAS ${doc.grade} (${doc.textType.uppercase()})")

            val cx = LAND_W / 2f
            val cy = (y + (LAND_H - 96f)) / 2f
            val cardW = 248f
            val cardH = 148f
            val positions = listOf(
                Pair(MX, y + 8f),
                Pair(LAND_W - MX - cardW, y + 8f),
                Pair(MX, LAND_H - 96f - cardH),
                Pair(LAND_W - MX - cardW, LAND_H - 96f - cardH)
            )

            // Connector lines
            p.style = Paint.Style.STROKE; p.strokeWidth = 2.0f
            doc.branches.take(4).forEachIndexed { idx, _ ->
                val (bx, by) = positions[idx]
                p.color = BranchColors[idx % BranchColors.size]
                c.drawLine(cx, cy, bx + cardW / 2f, by + cardH / 2f, p)
            }

            // Central idea oval
            val hubW = 200f
            val hubH = 92f
            p.style = Paint.Style.FILL; p.color = InkBlue
            c.drawRoundRect(RectF(cx - hubW / 2f, cy - hubH / 2f, cx + hubW / 2f, cy + hubH / 2f), 20f, 20f, p)
            p.style = Paint.Style.STROKE; p.color = Gold; p.strokeWidth = 2.0f
            c.drawRoundRect(RectF(cx - hubW / 2f, cy - hubH / 2f, cx + hubW / 2f, cy + hubH / 2f), 20f, 20f, p)
            p.style = Paint.Style.FILL; p.textAlign = Paint.Align.CENTER
            p.color = Color.parseColor("#F6EBD0"); p.textSize = 7.4f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText(doc.textType.uppercase(), cx, cy - 22f, p)
            p.color = Color.WHITE; p.textSize = 9.0f
            var hy = cy - 6f
            wrap(p, doc.centralIdea, hubW - 24f, 8.2f).take(3).forEach { ln ->
                c.drawText(ln, cx, hy, p)
                hy += 11.5f
            }
            p.textAlign = Paint.Align.LEFT

            // 4 Branch cards
            doc.branches.take(4).forEachIndexed { idx, br ->
                val (bx, by) = positions[idx]
                val bCol = BranchColors[idx % BranchColors.size]
                p.style = Paint.Style.FILL; p.color = Color.WHITE
                c.drawRoundRect(RectF(bx, by, bx + cardW, by + cardH), 8f, 8f, p)
                p.style = Paint.Style.STROKE; p.color = bCol; p.strokeWidth = 1.2f
                c.drawRoundRect(RectF(bx, by, bx + cardW, by + cardH), 8f, 8f, p)

                p.style = Paint.Style.FILL; p.color = bCol
                c.drawRoundRect(RectF(bx, by, bx + cardW, by + 24f), 8f, 8f, p)
                c.drawRect(bx, by + 12f, bx + cardW, by + 24f, p)
                p.color = Color.WHITE; p.textSize = 8.4f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                c.drawText("${idx + 1}. ${br.title.take(34)}", bx + 10f, by + 15.5f, p)

                p.color = TextDark; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                var py = by + 39f
                br.points.take(4).forEach { pt ->
                    wrap(p, "• $pt", cardW - 18f, 7.6f).take(2).forEach { ln ->
                        c.drawText(ln, bx + 9f, py, p)
                        py += 11f
                    }
                    py += 3f
                }
            }

            // Student identity strip bottom
            p.style = Paint.Style.FILL; p.color = Cream
            c.drawRoundRect(RectF(MX, LAND_H - 78f, LAND_W - MX, LAND_H - 42f), 6f, 6f, p)
            p.color = InkDeep; p.textSize = 8.0f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText("Nama Siswa: ...........................................    Kelas: ................    Tanggal: ${DateTimeUtil.todayDisplayLong()}", MX + 14f, LAND_H - 57f, p)

            drawFooter(c, p, LAND_W, LAND_H, timestamp, 1)
            pdf.finishPage(page)
        }
    }

    private fun drawBanner(c: Canvas, p: Paint, pageW: Int, y: Float, text: String): Float {
        p.style = Paint.Style.FILL; p.color = InkBlue
        c.drawRect(MX, y, pageW - MX, y + 22f, p)
        p.color = Color.WHITE; p.textSize = 8.9f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        c.drawText(text, pageW / 2f, y + 14.5f, p)
        p.textAlign = Paint.Align.LEFT
        return y + 30f
    }

    private fun drawTableRow(c: Canvas, p: Paint, cols: FloatArray, y: Float, vals: List<String>, isHeader: Boolean, rowH: Float): Float {
        p.style = Paint.Style.FILL; p.color = if (isHeader) InkBlue else Color.WHITE
        c.drawRect(MX, y, MX + cols.sum(), y + rowH, p)
        p.style = Paint.Style.STROKE; p.color = Border; p.strokeWidth = 0.55f
        c.drawRect(MX, y, MX + cols.sum(), y + rowH, p)
        var x = MX
        cols.forEach { cw -> c.drawLine(x, y, x, y + rowH, p); x += cw }
        p.style = Paint.Style.FILL; p.color = if (isHeader) Color.WHITE else TextDark
        p.textSize = if (isHeader) 7.4f else 7.2f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, if (isHeader) Typeface.BOLD else Typeface.NORMAL)
        x = MX
        vals.forEachIndexed { idx, v ->
            if (idx == 2) {
                p.textAlign = Paint.Align.LEFT
                c.drawText(v, x + 4f, y + rowH * 0.66f, p)
            } else {
                p.textAlign = Paint.Align.CENTER
                c.drawText(v, x + cols[idx] / 2f, y + rowH * 0.66f, p)
            }
            x += cols[idx]
        }
        p.textAlign = Paint.Align.LEFT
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
