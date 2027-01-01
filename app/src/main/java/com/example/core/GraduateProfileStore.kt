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

/**
 * 8 Dimensi Profil Lulusan resmi berdasarkan kebijakan Pembelajaran Mendalam
 * Kementerian Pendidikan Dasar dan Menengah (Kemendikdasmen).
 */
enum class GraduateDimension(val label: String, val shortLabel: String) {
    KEIMANAN("Keimanan dan Ketakwaan terhadap Tuhan YME", "Keimanan"),
    KEWARGAAN("Kewargaan", "Kewargaan"),
    PENALARAN_KRITIS("Penalaran Kritis", "Penalaran Kritis"),
    KREATIVITAS("Kreativitas", "Kreativitas"),
    KOLABORASI("Kolaborasi", "Kolaborasi"),
    KEMANDIRIAN("Kemandirian", "Kemandirian"),
    KESEHATAN("Kesehatan", "Kesehatan"),
    KOMUNIKASI("Komunikasi", "Komunikasi");

    companion object {
        fun fromRaw(raw: String): GraduateDimension =
            entries.firstOrNull { it.name == raw } ?: KOMUNIKASI
    }
}

enum class MasteryLevel(val code: String, val label: String) {
    BB("BB", "Belum Berkembang"),
    MB("MB", "Mulai Berkembang"),
    BSH("BSH", "Berkembang Sesuai Harapan"),
    SB("SB", "Sangat Berkembang");

    companion object {
        fun fromRaw(raw: String): MasteryLevel =
            entries.firstOrNull { it.name == raw || it.code == raw } ?: BSH
    }
}

data class GraduateObservationRecord(
    val id: String = UUID.randomUUID().toString(),
    val studentId: String = "",
    val studentName: String,
    val classGroup: String = "VIII-A",
    val dimension: String = GraduateDimension.KOMUNIKASI.name,
    val level: String = MasteryLevel.BSH.name,
    val note: String = "",
    val dateDisplay: String = DateTimeUtil.todayDisplayLong(),
    val photoFileName: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

object GraduateProfileStore {
    private const val PREFS_NAME = "siadmin_graduate_profile_prefs"
    private const val KEY_RECORDS = "observations_json"
    private const val PHOTO_DIR = "portfolio_photos"

    fun loadAll(context: Context): List<GraduateObservationRecord> {
        val raw = prefs(context).getString(KEY_RECORDS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i -> decode(arr.optJSONObject(i)) }
        }.getOrDefault(emptyList())
    }

    fun upsert(context: Context, record: GraduateObservationRecord) {
        val list = loadAll(context).toMutableList()
        val idx = list.indexOfFirst { it.id == record.id }
        if (idx >= 0) list[idx] = record else list.add(0, record)
        persist(context, list)
    }

    fun delete(context: Context, record: GraduateObservationRecord) {
        if (record.photoFileName.isNotBlank()) {
            runCatching { File(photoDir(context), record.photoFileName).delete() }
        }
        persist(context, loadAll(context).filterNot { it.id == record.id })
    }

    fun savePhoto(context: Context, uri: Uri): String? {
        return runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } ?: return null
            val maxDim = 640
            val scale = minOf(1f, maxDim.toFloat() / maxOf(raw.width, raw.height).coerceAtLeast(1))
            val w = (raw.width * scale).toInt().coerceAtLeast(1)
            val h = (raw.height * scale).toInt().coerceAtLeast(1)
            val scaled = Bitmap.createScaledBitmap(raw, w, h, true)
            if (scaled !== raw) raw.recycle()
            val fileName = "porto_${UUID.randomUUID().toString().take(8)}.jpg"
            val outFile = File(photoDir(context), fileName)
            FileOutputStream(outFile).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
            }
            scaled.recycle()
            fileName
        }.getOrNull()
    }

    fun loadPhoto(context: Context, fileName: String): Bitmap? {
        if (fileName.isBlank()) return null
        val file = File(photoDir(context), fileName)
        if (!file.exists()) return null
        return runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
    }

    private fun photoDir(context: Context): File =
        File(context.filesDir, PHOTO_DIR).apply { if (!exists()) mkdirs() }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun persist(context: Context, list: List<GraduateObservationRecord>) {
        val arr = JSONArray()
        list.forEach { arr.put(encode(it)) }
        prefs(context).edit().putString(KEY_RECORDS, arr.toString()).apply()
    }

    private fun encode(r: GraduateObservationRecord): JSONObject = JSONObject().apply {
        put("id", r.id)
        put("studentId", r.studentId)
        put("studentName", r.studentName)
        put("classGroup", r.classGroup)
        put("dimension", r.dimension)
        put("level", r.level)
        put("note", r.note)
        put("dateDisplay", r.dateDisplay)
        put("photoFileName", r.photoFileName)
        put("createdAt", r.createdAtMillis)
    }

    private fun decode(obj: JSONObject?): GraduateObservationRecord? {
        if (obj == null) return null
        return GraduateObservationRecord(
            id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
            studentId = obj.optString("studentId"),
            studentName = obj.optString("studentName"),
            classGroup = obj.optString("classGroup", "VIII-A"),
            dimension = obj.optString("dimension", GraduateDimension.KOMUNIKASI.name),
            level = obj.optString("level", MasteryLevel.BSH.name),
            note = obj.optString("note"),
            dateDisplay = obj.optString("dateDisplay", DateTimeUtil.todayDisplayLong()),
            photoFileName = obj.optString("photoFileName"),
            createdAtMillis = obj.optLong("createdAt", System.currentTimeMillis())
        )
    }
}
