package com.example.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class NonEffectiveWeekItem(
    val id: String = UUID.randomUUID().toString(),
    val label: String,
    val weeks: Int
)

data class SemesterCalendarConfig(
    val semester: String, // "Ganjil" or "Genap"
    val totalWeeks: Int,
    val jpPerWeek: Int,
    val nonEffectiveItems: List<NonEffectiveWeekItem>
) {
    val nonEffectiveWeeks: Int
        get() = nonEffectiveItems.sumOf { it.weeks.coerceAtLeast(0) }

    val effectiveWeeks: Int
        get() = (totalWeeks - nonEffectiveWeeks).coerceAtLeast(0)

    val effectiveJp: Int
        get() = effectiveWeeks * jpPerWeek.coerceAtLeast(1)
}

/**
 * Penyimpanan lokal Kalender Pendidikan & Perhitungan Pekan Efektif / JP Bahasa Indonesia SMP.
 */
object AcademicCalendarStore {
    private const val PREFS_NAME = "siadmin_academic_calendar_prefs"
    private const val KEY_GANJIL = "ganjil_json"
    private const val KEY_GENAP = "genap_json"

    fun load(context: Context, semester: String): SemesterCalendarConfig {
        val key = if (semester.equals("Genap", ignoreCase = true)) KEY_GENAP else KEY_GANJIL
        val raw = prefs(context).getString(key, null)
        if (!raw.isNullOrBlank()) {
            val parsed = runCatching { decode(JSONObject(raw)) }.getOrNull()
            if (parsed != null) return parsed
        }
        return defaultConfig(semester)
    }

    fun save(context: Context, config: SemesterCalendarConfig) {
        val key = if (config.semester.equals("Genap", ignoreCase = true)) KEY_GENAP else KEY_GANJIL
        prefs(context).edit().putString(key, encode(config).toString()).apply()
    }

    private fun defaultConfig(semester: String): SemesterCalendarConfig {
        val isGenap = semester.equals("Genap", ignoreCase = true)
        val items = if (isGenap) {
            listOf(
                NonEffectiveWeekItem(label = "Libur Awal Semester / Hari Besar", weeks = 1),
                NonEffectiveWeekItem(label = "Penilaian Tengah Semester (STS)", weeks = 1),
                NonEffectiveWeekItem(label = "Sumatif Akhir Tahun (SAT)", weeks = 1),
                NonEffectiveWeekItem(label = "Pengolahan Nilai & Pembagian Rapor", weeks = 1),
                NonEffectiveWeekItem(label = "Libur Kenaikan Kelas / Kegiatan Sekolah", weeks = 2)
            )
        } else {
            listOf(
                NonEffectiveWeekItem(label = "MPLS & Pengenalan Sekolah", weeks = 1),
                NonEffectiveWeekItem(label = "Sumatif Tengah Semester (STS)", weeks = 1),
                NonEffectiveWeekItem(label = "Sumatif Akhir Semester (SAS)", weeks = 1),
                NonEffectiveWeekItem(label = "Classmeeting & Pembagian Rapor", weeks = 1),
                NonEffectiveWeekItem(label = "Libur Akhir Semester Ganjil", weeks = 2)
            )
        }
        return SemesterCalendarConfig(
            semester = if (isGenap) "Genap" else "Ganjil",
            totalWeeks = 24,
            jpPerWeek = 6,
            nonEffectiveItems = items
        )
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun encode(c: SemesterCalendarConfig): JSONObject = JSONObject().apply {
        put("semester", c.semester)
        put("totalWeeks", c.totalWeeks)
        put("jpPerWeek", c.jpPerWeek)
        put("items", JSONArray().apply {
            c.nonEffectiveItems.forEach { item ->
                put(JSONObject().apply {
                    put("id", item.id)
                    put("label", item.label)
                    put("weeks", item.weeks)
                })
            }
        })
    }

    private fun decode(obj: JSONObject): SemesterCalendarConfig {
        val arr = obj.optJSONArray("items") ?: JSONArray()
        val list = (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            NonEffectiveWeekItem(
                id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                label = o.optString("label"),
                weeks = o.optInt("weeks", 1)
            )
        }
        return SemesterCalendarConfig(
            semester = obj.optString("semester", "Ganjil"),
            totalWeeks = obj.optInt("totalWeeks", 24).coerceIn(10, 32),
            jpPerWeek = obj.optInt("jpPerWeek", 6).coerceIn(1, 12),
            nonEffectiveItems = list
        )
    }
}
