package com.example.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class MadingWorkItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val category: String, // "Puisi" | "Cerpen" | "Opini" | "Resensi" | "Pantun" | "Berita"
    val authorName: String,
    val classGroup: String,
    val editionMonth: String, // e.g., "Januari 2027"
    val excerpt: String,
    val status: String = "Terbit", // "Draf" | "Terbit"
    val isFeaturedBest: Boolean = false,
    val photoPath: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

/**
 * Portofolio Mading & Ekstrakurikuler Literasi Sekolah (v2.5).
 * Foto karya disimpan lokal via Android Photo Picker (tanpa izin penyimpanan luas).
 */
object MadingPortfolioStore {
    const val PREFS_NAME = "siadmin_mading_portfolio_prefs"
    const val KEY_WORKS = "works_json"
    private const val PHOTO_DIR = "mading_photos"

    val categories = listOf("Puisi", "Cerpen", "Opini", "Resensi", "Pantun", "Berita")

    fun loadAll(context: Context): List<MadingWorkItem> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_WORKS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                MadingWorkItem(
                    id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                    title = o.optString("title"),
                    category = o.optString("category", "Puisi"),
                    authorName = o.optString("authorName"),
                    classGroup = o.optString("classGroup", "IX-A"),
                    editionMonth = o.optString("editionMonth", "Januari 2027"),
                    excerpt = o.optString("excerpt"),
                    status = o.optString("status", "Terbit"),
                    isFeaturedBest = o.optBoolean("isFeaturedBest", false),
                    photoPath = o.optString("photoPath", ""),
                    createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                )
            }
        }.getOrDefault(emptyList()).sortedByDescending { it.createdAtMillis }
    }

    fun upsert(context: Context, item: MadingWorkItem) {
        val list = loadAll(context).toMutableList()
        val idx = list.indexOfFirst { it.id == item.id }
        if (idx >= 0) list[idx] = item else list.add(0, item)
        persist(context, list)
    }

    fun delete(context: Context, id: String) {
        val existing = loadAll(context)
        existing.firstOrNull { it.id == id }?.photoPath?.takeIf { it.isNotBlank() }?.let { path ->
            runCatching { File(path).delete() }
        }
        persist(context, existing.filterNot { it.id == id })
    }

    fun savePhotoFromUri(context: Context, uri: Uri): String? {
        return runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it)
            } ?: return null
            val maxDim = 900f
            val scale = minOf(1f, maxDim / maxOf(raw.width, raw.height).coerceAtLeast(1))
            val w = (raw.width * scale).toInt().coerceAtLeast(1)
            val h = (raw.height * scale).toInt().coerceAtLeast(1)
            val resized = Bitmap.createScaledBitmap(raw, w, h, true)
            val dir = File(context.filesDir, PHOTO_DIR).apply { if (!exists()) mkdirs() }
            val outFile = File(dir, "karya_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { out ->
                resized.compress(Bitmap.CompressFormat.JPEG, 82, out)
            }
            if (resized !== raw) resized.recycle()
            raw.recycle()
            outFile.absolutePath
        }.getOrNull()
    }

    fun loadPhotoBitmap(path: String): Bitmap? {
        if (path.isBlank()) return null
        val file = File(path)
        if (!file.exists()) return null
        return runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
    }

    private fun persist(context: Context, list: List<MadingWorkItem>) {
        val arr = JSONArray()
        list.forEach { w ->
            arr.put(
                JSONObject().apply {
                    put("id", w.id)
                    put("title", w.title)
                    put("category", w.category)
                    put("authorName", w.authorName)
                    put("classGroup", w.classGroup)
                    put("editionMonth", w.editionMonth)
                    put("excerpt", w.excerpt)
                    put("status", w.status)
                    put("isFeaturedBest", w.isFeaturedBest)
                    put("photoPath", w.photoPath)
                    put("createdAtMillis", w.createdAtMillis)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_WORKS, arr.toString())
            .apply()
    }
}
