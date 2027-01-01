package com.example.print

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

/**
 * Menyimpan logo kop surat PDF (Pemda kiri & Sekolah kanan) secara lokal
 * menggunakan Android Photo Picker (tanpa izin penyimpanan luas).
 */
object SchoolLogoStore {
    private const val DIR_NAME = "logos"
    private const val LEFT_FILE = "logo_left.png"
    private const val RIGHT_FILE = "logo_right.png"
    private const val MAX_DIM = 180

    private fun logoDir(context: Context): File =
        File(context.filesDir, DIR_NAME).apply { if (!exists()) mkdirs() }

    fun leftLogoFile(context: Context): File = File(logoDir(context), LEFT_FILE)
    fun rightLogoFile(context: Context): File = File(logoDir(context), RIGHT_FILE)

    fun saveLogoFromUri(context: Context, uri: Uri, isLeft: Boolean): Boolean {
        return try {
            val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return false

            val scale = minOf(
                1f,
                MAX_DIM.toFloat() / maxOf(raw.width, raw.height).coerceAtLeast(1)
            )
            val targetW = (raw.width * scale).toInt().coerceAtLeast(1)
            val targetH = (raw.height * scale).toInt().coerceAtLeast(1)
            val resized = Bitmap.createScaledBitmap(raw, targetW, targetH, true)

            val outFile = if (isLeft) leftLogoFile(context) else rightLogoFile(context)
            FileOutputStream(outFile).use { out ->
                resized.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            if (resized !== raw) resized.recycle()
            raw.recycle()
            true
        } catch (e: Exception) {
            false
        }
    }

    fun loadLogoBitmap(context: Context, isLeft: Boolean): Bitmap? {
        val file = if (isLeft) leftLogoFile(context) else rightLogoFile(context)
        if (!file.exists()) return null
        return try {
            BitmapFactory.decodeFile(file.absolutePath)
        } catch (e: Exception) {
            null
        }
    }

    fun clearLogo(context: Context, isLeft: Boolean) {
        val file = if (isLeft) leftLogoFile(context) else rightLogoFile(context)
        if (file.exists()) file.delete()
    }
}
