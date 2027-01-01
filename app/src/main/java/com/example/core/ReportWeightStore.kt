package com.example.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import kotlin.math.roundToInt

data class ReportWeightConfig(
    val formatifPercent: Int = 30,
    val sumatifLmPercent: Int = 40,
    val sasPercent: Int = 30,
    val kktp: Int = 75,
    val enrichmentMin: Int = 90
) {
    val totalPercent: Int
        get() = formatifPercent + sumatifLmPercent + sasPercent

    fun normalized(): ReportWeightConfig {
        val sum = totalPercent.coerceAtLeast(1)
        val f = ((formatifPercent * 100.0) / sum).roundToInt()
        val s = ((sumatifLmPercent * 100.0) / sum).roundToInt()
        val a = (100 - f - s).coerceAtLeast(0)
        return copy(formatifPercent = f, sumatifLmPercent = s, sasPercent = a)
    }
}

data class ReportGradeEntry(
    val id: String = UUID.randomUUID().toString(),
    val studentId: String = "",
    val studentName: String,
    val classGroup: String = "VIII-A",
    val formatifScore: Int = 80,
    val sumatifLmScore: Int = 80,
    val sasScore: Int = 80,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class ComputedReportGrade(
    val entry: ReportGradeEntry,
    val finalScore: Int,
    val predicate: String, // A / B / C / D
    val status: String     // PENGAYAAN / TUNTAS / BELUM TUNTAS
)

/**
 * Penyimpanan lokal & perhitungan bobot Nilai Akhir Rapor Bahasa Indonesia SMP:
 * Nilai Akhir = (Formatif x %F + Sumatif LM x %SLM + SAS/SAT x %SAS) / 100.
 */
object ReportWeightStore {
    const val PREFS_NAME = "siadmin_report_weight_prefs"
    const val KEY_WEIGHTS = "weights_json"
    const val KEY_ENTRIES = "entries_json"

    fun loadConfig(context: Context): ReportWeightConfig {
        val raw = prefs(context).getString(KEY_WEIGHTS, null) ?: return ReportWeightConfig()
        return runCatching {
            val o = JSONObject(raw)
            ReportWeightConfig(
                formatifPercent = o.optInt("formatif", 30).coerceIn(0, 100),
                sumatifLmPercent = o.optInt("sumatifLm", 40).coerceIn(0, 100),
                sasPercent = o.optInt("sas", 30).coerceIn(0, 100),
                kktp = o.optInt("kktp", 75).coerceIn(0, 100),
                enrichmentMin = o.optInt("enrichmentMin", 90).coerceIn(0, 100)
            )
        }.getOrDefault(ReportWeightConfig())
    }

    fun saveConfig(context: Context, config: ReportWeightConfig) {
        val o = JSONObject().apply {
            put("formatif", config.formatifPercent.coerceIn(0, 100))
            put("sumatifLm", config.sumatifLmPercent.coerceIn(0, 100))
            put("sas", config.sasPercent.coerceIn(0, 100))
            put("kktp", config.kktp.coerceIn(0, 100))
            put("enrichmentMin", config.enrichmentMin.coerceIn(config.kktp.coerceIn(0, 100), 100))
        }
        prefs(context).edit().putString(KEY_WEIGHTS, o.toString()).apply()
    }

    fun loadEntries(context: Context): List<ReportGradeEntry> {
        val raw = prefs(context).getString(KEY_ENTRIES, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i -> decodeEntry(arr.optJSONObject(i)) }
        }.getOrDefault(emptyList())
    }

    fun upsertEntry(context: Context, entry: ReportGradeEntry) {
        val list = loadEntries(context).toMutableList()
        val idx = list.indexOfFirst {
            it.id == entry.id ||
                (entry.studentId.isNotBlank() && it.studentId == entry.studentId) ||
                (it.studentName.equals(entry.studentName, ignoreCase = true) &&
                    it.classGroup.equals(entry.classGroup, ignoreCase = true))
        }
        val clean = entry.copy(
            formatifScore = entry.formatifScore.coerceIn(0, 100),
            sumatifLmScore = entry.sumatifLmScore.coerceIn(0, 100),
            sasScore = entry.sasScore.coerceIn(0, 100),
            updatedAtMillis = System.currentTimeMillis()
        )
        if (idx >= 0) list[idx] = clean.copy(id = list[idx].id) else list.add(0, clean)
        persistEntries(context, list)
    }

    fun deleteEntry(context: Context, id: String) {
        persistEntries(context, loadEntries(context).filterNot { it.id == id })
    }

    fun compute(entry: ReportGradeEntry, config: ReportWeightConfig): ComputedReportGrade {
        val norm = config.normalized()
        val weighted = (
            entry.formatifScore * norm.formatifPercent +
                entry.sumatifLmScore * norm.sumatifLmPercent +
                entry.sasScore * norm.sasPercent
            ) / 100.0
        val finalScore = weighted.roundToInt().coerceIn(0, 100)
        val predicate = when {
            finalScore >= 90 -> "A"
            finalScore >= 80 -> "B"
            finalScore >= norm.kktp -> "C"
            else -> "D"
        }
        val status = when {
            finalScore >= norm.enrichmentMin -> "PENGAYAAN"
            finalScore >= norm.kktp -> "TUNTAS"
            else -> "BELUM TUNTAS"
        }
        return ComputedReportGrade(
            entry = entry,
            finalScore = finalScore,
            predicate = predicate,
            status = status
        )
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun persistEntries(context: Context, list: List<ReportGradeEntry>) {
        val arr = JSONArray()
        list.forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("id", e.id)
                    put("studentId", e.studentId)
                    put("studentName", e.studentName)
                    put("classGroup", e.classGroup)
                    put("formatif", e.formatifScore)
                    put("sumatifLm", e.sumatifLmScore)
                    put("sas", e.sasScore)
                    put("updatedAt", e.updatedAtMillis)
                }
            )
        }
        prefs(context).edit().putString(KEY_ENTRIES, arr.toString()).apply()
    }

    private fun decodeEntry(o: JSONObject?): ReportGradeEntry? {
        if (o == null) return null
        return ReportGradeEntry(
            id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
            studentId = o.optString("studentId"),
            studentName = o.optString("studentName"),
            classGroup = o.optString("classGroup", "VIII-A"),
            formatifScore = o.optInt("formatif", 80).coerceIn(0, 100),
            sumatifLmScore = o.optInt("sumatifLm", 80).coerceIn(0, 100),
            sasScore = o.optInt("sas", 80).coerceIn(0, 100),
            updatedAtMillis = o.optLong("updatedAt", System.currentTimeMillis())
        )
    }
}
