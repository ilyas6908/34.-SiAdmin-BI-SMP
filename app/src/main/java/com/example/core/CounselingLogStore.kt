package com.example.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class CounselingLogEntry(
    val id: String = UUID.randomUUID().toString(),
    val studentName: String,
    val classGroup: String,
    val entryType: String, // "Apresiasi" | "Pembinaan"
    val category: String,
    val dimensionLink: String, // 8 Dimensi Profil Lulusan Kemendikdasmen
    val description: String,
    val followUp: String,
    val dateDisplay: String,
    val resolved: Boolean = false
)

/**
 * Penyimpanan lokal catatan konseling, pembinaan & apresiasi kedisiplinan siswa.
 */
object CounselingLogStore {
    const val PREFS_NAME = "siadmin_counseling_log_prefs"
    const val KEY_LOGS = "counseling_logs_json"

    val appreciationCategories = listOf(
        "Prestasi Literasi / Bahasa",
        "Kepemimpinan & Kolaborasi",
        "Kedisiplinan & Keteladanan",
        "Kreativitas Karya"
    )

    val coachingCategories = listOf(
        "Tugas Belum Tuntas",
        "Keterlambatan / Kehadiran",
        "Fokus & Sikap Belajar",
        "Komunikasi Antar Teman"
    )

    fun loadAll(context: Context): List<CounselingLogEntry> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LOGS, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                CounselingLogEntry(
                    id = o.optString("id", UUID.randomUUID().toString()),
                    studentName = o.optString("studentName"),
                    classGroup = o.optString("classGroup"),
                    entryType = o.optString("entryType", "Apresiasi"),
                    category = o.optString("category"),
                    dimensionLink = o.optString("dimensionLink"),
                    description = o.optString("description"),
                    followUp = o.optString("followUp"),
                    dateDisplay = o.optString("dateDisplay"),
                    resolved = o.optBoolean("resolved", false)
                )
            }
        }.getOrDefault(emptyList())
    }

    fun addOrUpdate(context: Context, entry: CounselingLogEntry) {
        val existing = loadAll(context)
        val updated = listOf(entry) + existing.filterNot { it.id == entry.id }
        persist(context, updated)
    }

    fun delete(context: Context, id: String) {
        persist(context, loadAll(context).filterNot { it.id == id })
    }

    private fun persist(context: Context, list: List<CounselingLogEntry>) {
        val arr = JSONArray()
        list.forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("id", e.id)
                    put("studentName", e.studentName)
                    put("classGroup", e.classGroup)
                    put("entryType", e.entryType)
                    put("category", e.category)
                    put("dimensionLink", e.dimensionLink)
                    put("description", e.description)
                    put("followUp", e.followUp)
                    put("dateDisplay", e.dateDisplay)
                    put("resolved", e.resolved)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_LOGS, arr.toString()).apply()
    }
}
