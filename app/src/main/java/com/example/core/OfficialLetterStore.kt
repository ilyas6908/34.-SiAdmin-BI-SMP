package com.example.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class OfficialLetterRecord(
    val id: String,
    val letterType: String, // "Aktif" | "Lomba" | "Dispensasi"
    val letterNumber: String,
    val studentName: String,
    val nisn: String,
    val classGroup: String,
    val eventOrPurpose: String,
    val eventDate: String,
    val eventPlace: String,
    val issuedDateIso: String
)

/**
 * Riwayat & pembuat nomor surat resmi siswa (Keterangan Aktif, Lomba & Dispensasi)
 * berkop resmi SMPN 1 Gondang.
 */
object OfficialLetterStore {
    const val PREFS_NAME = "siadmin_official_letters_prefs"
    const val KEY_LETTERS = "letters_json"

    val letterTypes = listOf("Aktif", "Lomba", "Dispensasi")

    fun suggestLetterNumber(type: String, count: Int): String {
        val code = when (type) {
            "Lomba" -> "421.3/LMB"
            "Dispensasi" -> "421.3/DSP"
            else -> "421.3/SKA"
        }
        val seq = (count + 1).toString().padStart(3, '0')
        val year = AppMetadata.currentYear()
        return "$seq/$code/$year"
    }

    fun loadAll(context: Context): List<OfficialLetterRecord> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LETTERS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                OfficialLetterRecord(
                    id = o.optString("id"),
                    letterType = o.optString("letterType", "Aktif"),
                    letterNumber = o.optString("letterNumber"),
                    studentName = o.optString("studentName"),
                    nisn = o.optString("nisn"),
                    classGroup = o.optString("classGroup"),
                    eventOrPurpose = o.optString("eventOrPurpose"),
                    eventDate = o.optString("eventDate"),
                    eventPlace = o.optString("eventPlace"),
                    issuedDateIso = o.optString("issuedDateIso")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, record: OfficialLetterRecord): List<OfficialLetterRecord> {
        val updated = listOf(record) + loadAll(context).filterNot { it.id == record.id }
        persist(context, updated)
        return updated
    }

    fun delete(context: Context, id: String): List<OfficialLetterRecord> {
        val updated = loadAll(context).filterNot { it.id == id }
        persist(context, updated)
        return updated
    }

    private fun persist(context: Context, items: List<OfficialLetterRecord>) {
        val arr = JSONArray()
        items.forEach { r ->
            arr.put(
                JSONObject()
                    .put("id", r.id)
                    .put("letterType", r.letterType)
                    .put("letterNumber", r.letterNumber)
                    .put("studentName", r.studentName)
                    .put("nisn", r.nisn)
                    .put("classGroup", r.classGroup)
                    .put("eventOrPurpose", r.eventOrPurpose)
                    .put("eventDate", r.eventDate)
                    .put("eventPlace", r.eventPlace)
                    .put("issuedDateIso", r.issuedDateIso)
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_LETTERS, arr.toString()).apply()
    }
}
