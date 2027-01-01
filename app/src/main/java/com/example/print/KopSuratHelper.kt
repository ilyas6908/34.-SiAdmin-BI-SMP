package com.example.print

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import com.example.core.SchoolIdentity
import com.example.data.TeacherProfile
import java.util.Locale

/**
 * Standar Kop Surat Resmi (PAKETAPLIKASI.MD) untuk seluruh dokumen PDF.
 * Menampilkan Logo Kabupaten (kiri), Logo Sekolah (kanan), Pemerintah Daerah,
 * Dinas Pendidikan, Nama Sekolah, Alamat, NPSN, Mata Pelajaran, Semester & Tahun Pelajaran.
 */
object KopSuratHelper {
    private val InkBlue = Color.rgb(27, 54, 93)
    private val InkDeep = Color.rgb(18, 36, 63)
    private val Gold = Color.rgb(156, 122, 44)
    private val Muted = Color.rgb(91, 100, 114)
    private val LocaleId = Locale("id", "ID")

    fun drawOfficialKop(
        context: Context,
        canvas: Canvas,
        paint: Paint,
        pageW: Int,
        marginX: Float,
        startY: Float,
        profile: TeacherProfile?,
        logoSize: Float = 48f,
        subtitleLine: String? = null
    ): Float {
        val eff = SchoolIdentity.effective(profile, context)
        val leftLogo = SchoolLogoStore.loadLogoBitmap(context, isLeft = true)
        val rightLogo = SchoolLogoStore.loadLogoBitmap(context, isLeft = false)
        leftLogo?.let { bmp ->
            canvas.drawBitmap(bmp, null, RectF(marginX, startY, marginX + logoSize, startY + logoSize), paint)
            bmp.recycle()
        }
        rightLogo?.let { bmp ->
            val rx = pageW - marginX - logoSize
            canvas.drawBitmap(bmp, null, RectF(rx, startY, rx + logoSize, startY + logoSize), paint)
            bmp.recycle()
        }

        val cx = pageW / 2f
        val prevAlign = paint.textAlign
        paint.textAlign = Paint.Align.CENTER
        paint.style = Paint.Style.FILL

        // Baris 1: PEMERINTAH KABUPATEN MOJOKERTO
        var y = startY + 9f
        paint.color = InkDeep
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        paint.textSize = 9.0f
        canvas.drawText(eff.governmentName.uppercase(LocaleId), cx, y, paint)

        // Baris 2: DINAS PENDIDIKAN
        y += 11f
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        paint.textSize = 9.6f
        canvas.drawText(eff.departmentName.uppercase(LocaleId), cx, y, paint)

        // Baris 3: SMPN 1 GONDANG
        y += 14.5f
        paint.color = InkBlue
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        paint.textSize = 13.8f
        canvas.drawText(eff.schoolName.uppercase(LocaleId), cx, y, paint)

        // Baris 4: Alamat & NPSN (auto-shrink jika panjang)
        y += 10.5f
        paint.color = Muted
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val maxTextW = (pageW - marginX * 2f - logoSize * 2f - 16f).coerceAtLeast(180f)
        val addrLine = "${eff.schoolAddress} • NPSN: ${eff.schoolNpsn}"
        paint.textSize = fitTextSize(paint, addrLine, maxTextW, 7.6f, 6.2f)
        canvas.drawText(addrLine, cx, y, paint)

        // Baris 5: Mata Pelajaran / Semester / Tahun Pelajaran
        y += 9.5f
        val meta = subtitleLine ?: "Mata Pelajaran: Bahasa Indonesia • Semester ${eff.semester} • TP ${eff.academicYear}"
        paint.textSize = fitTextSize(paint, meta, maxTextW, 7.5f, 6.2f)
        canvas.drawText(meta, cx, y, paint)

        val ruleY = maxOf(y + 6f, startY + logoSize + 4f)
        paint.color = InkBlue
        paint.strokeWidth = 2.0f
        canvas.drawLine(marginX, ruleY, pageW - marginX, ruleY, paint)
        paint.color = Gold
        paint.strokeWidth = 0.8f
        canvas.drawLine(marginX, ruleY + 3f, pageW - marginX, ruleY + 3f, paint)
        paint.textAlign = prevAlign
        return ruleY + 12f
    }

    private fun fitTextSize(
        paint: Paint,
        text: String,
        maxWidth: Float,
        preferred: Float,
        minSize: Float
    ): Float {
        var size = preferred
        paint.textSize = size
        while (size > minSize && paint.measureText(text) > maxWidth) {
            size -= 0.25f
            paint.textSize = size
        }
        return size
    }
}
