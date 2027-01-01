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

data class AchievementRecord(
    val id: String = UUID.randomUUID().toString(),
    val studentName: String,
    val classGroup: String = "VIII-A",
    val competitionName: String,
    val category: String = "FLS2N", // FLS2N, Puisi, Cerpen, Debat, Pidato, Pantun, Jurnalistik
    val rank: String = "Juara 1",   // Juara 1, Juara 2, Juara 3, Harapan, Finalis
    val level: String = "Kabupaten", // Sekolah, Kecamatan, Kabupaten, Provinsi, Nasional
    val dateIso: String = DateTimeUtil.todayIso(),
    val organizer: String = "",
    val photoPath: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

/**
 * Penyimpanan lokal Rekap Prestasi & Sertifikat Kejuaraan Bahasa Indonesia (v2.22).
 * Foto piagam disimpan via Android Photo Picker (tanpa izin penyimpanan luas).
 */
object AchievementStore {
    const val PREFS_NAME = "siadmin_achievements_prefs"
    const val KEY_ITEMS = "achievements_json"
    private const val PHOTO_DIR = "achievement_photos"

    val categories = listOf("FLS2N", "Puisi", "Cerpen", "Debat", "Pidato", "Cipta Pantun", "Jurnalistik", "Literasi")
    val ranks = listOf("Juara 1", "Juara 2", "Juara 3", "Juara Harapan", "Finalis", "Peserta Terbaik")
    val levels = listOf("Sekolah", "Kecamatan", "Kabupaten", "Provinsi", "Nasional")

    fun loadAll(context: Context): List<AchievementRecord> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ITEMS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                AchievementRecord(
                    id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                    studentName = o.optString("studentName"),
                    classGroup = o.optString("classGroup", "VIII-A"),
                    competitionName = o.optString("competitionName"),
                    category = o.optString("category", "FLS2N"),
                    rank = o.optString("rank", "Juara 1"),
                    level = o.optString("level", "Kabupaten"),
                    dateIso = o.optString("dateIso", DateTimeUtil.todayIso()),
                    organizer = o.optString("organizer"),
                    photoPath = o.optString("photoPath"),
                    createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                )
            }.sortedByDescending { it.dateIso }
        }.getOrDefault(emptyList())
    }

    fun upsert(context: Context, item: AchievementRecord): List<AchievementRecord> {
        val updated = (listOf(item) + loadAll(context).filterNot { it.id == item.id })
            .sortedByDescending { it.dateIso }
        saveAll(context, updated)
        return updated
    }

    fun delete(context: Context, id: String): List<AchievementRecord> {
        val all = loadAll(context)
        all.firstOrNull { it.id == id }?.photoPath?.takeIf { it.isNotBlank() }?.let { path ->
            runCatching { File(path).delete() }
        }
        val updated = all.filterNot { it.id == id }
        saveAll(context, updated)
        return updated
    }

    fun saveCertificatePhoto(context: Context, uri: Uri): String {
        return runCatching {
            val dir = File(context.filesDir, PHOTO_DIR).apply { mkdirs() }
            val outFile = File(dir, "piagam_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val bmp = BitmapFactory.decodeStream(stream) ?: return ""
                FileOutputStream(outFile).use { fos ->
                    bmp.compress(Bitmap.CompressFormat.JPEG, 85, fos)
                }
                bmp.recycle()
            }
            outFile.absolutePath
        }.getOrDefault("")
    }

    fun loadPhotoBitmap(path: String): Bitmap? {
        if (path.isBlank()) return null
        val file = File(path)
        if (!file.exists()) return null
        return runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
    }

    private fun saveAll(context: Context, list: List<AchievementRecord>) {
        val arr = JSONArray()
        list.forEach { a ->
            arr.put(
                JSONObject()
                    .put("id", a.id)
                    .put("studentName", a.studentName)
                    .put("classGroup", a.classGroup)
                    .put("competitionName", a.competitionName)
                    .put("category", a.category)
                    .put("rank", a.rank)
                    .put("level", a.level)
                    .put("dateIso", a.dateIso)
                    .put("organizer", a.organizer)
                    .put("photoPath", a.photoPath)
                    .put("createdAtMillis", a.createdAtMillis)
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ITEMS, arr.toString())
            .apply()
    }
}
