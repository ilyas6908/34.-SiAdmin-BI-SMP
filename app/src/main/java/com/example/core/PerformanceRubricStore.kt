package com.example.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import kotlin.math.roundToInt

enum class RubricTemplateType(
    val displayTitle: String,
    val shortLabel: String,
    val criteria: List<RubricCriterion>
) {
    PIDATO(
        displayTitle = "Unjuk Kerja Pidato Persuasif",
        shortLabel = "Pidato",
        criteria = listOf(
            RubricCriterion("isi", "Isi & Struktur Teks", "Pembuka, argumen logis, dan simpulan/ajakan sesuai topik."),
            RubricCriterion("bahasa", "Bahasa & Diksi", "Kalimat efektif, kosakata baku, dan kesantunan berbahasa."),
            RubricCriterion("intonasi", "Artikulasi & Intonasi", "Pelafalan jelas, tempo tepat, dan penekanan meyakinkan."),
            RubricCriterion("gestur", "Gestur & Kontak Mata", "Sikap percaya diri, ekspresi wajah, dan komunikasi audiens.")
        )
    ),
    DISKUSI(
        displayTitle = "Unjuk Kerja Diskusi Kelompok",
        shortLabel = "Diskusi",
        criteria = listOf(
            RubricCriterion("relevansi", "Relevansi Gagasan", "Pendapat sesuai topik teks/masalah dan disertai alasan."),
            RubricCriterion("santun", "Kesantunan Berbicara", "Menghargai pendapat teman dan tidak memotong pembicaraan."),
            RubricCriterion("menyimak", "Menyimak & Menanggapi", "Menanggapi argumen lawan bicara secara kritis & runtut."),
            RubricCriterion("kolaborasi", "Peran & Kolaborasi", "Aktif bekerja sama serta merumuskan kesimpulan kelompok.")
        )
    ),
    DRAMA(
        displayTitle = "Unjuk Kerja Pementasan Drama",
        shortLabel = "Drama",
        criteria = listOf(
            RubricCriterion("penghayatan", "Penghayatan Tokoh", "Ekspresi, karakterisasi, dan emosi tokoh terasa alami."),
            RubricCriterion("dialog", "Pelafalan & Dialog", "Volume suara terdengar jelas, artikulasi & hafalan naskah baik."),
            RubricCriterion("bloking", "Bloking & Gerak Panggung", "Posisi panggung proporsional dan interaksi antartokoh hidup."),
            RubricCriterion("properti", "Kreativitas & Kekompakan", "Kostum/properti mendukung serta kerja sama tim solid.")
        )
    );

    companion object {
        fun fromRaw(raw: String): RubricTemplateType =
            entries.firstOrNull { it.name == raw } ?: PIDATO
    }
}

data class RubricCriterion(
    val key: String,
    val title: String,
    val guide: String
)

data class PerformanceRubricRecord(
    val id: String = UUID.randomUUID().toString(),
    val studentId: String = "",
    val studentName: String,
    val classGroup: String = "VIII-A",
    val templateType: String = RubricTemplateType.PIDATO.name,
    val topic: String = "",
    val levels: Map<String, Int> = emptyMap(), // criterionKey -> 1..4
    val feedback: String = "",
    val dateDisplay: String = DateTimeUtil.todayDisplayLong(),
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    fun computedScore(): Int {
        val tmpl = RubricTemplateType.fromRaw(templateType)
        val total = tmpl.criteria.sumOf { (levels[it.key] ?: 3).coerceIn(1, 4) }
        val max = tmpl.criteria.size * 4
        return if (max > 0) ((total * 100.0) / max).roundToInt() else 0
    }

    fun predicate(): String = when (computedScore()) {
        in 90..100 -> "Sangat Baik (A)"
        in 80..89 -> "Baik (B)"
        in 75..79 -> "Cukup (C)"
        else -> "Perlu Bimbingan (D)"
    }
}

/**
 * Penyimpanan lokal Rubrik Unjuk Kerja Bahasa Indonesia SMP (Pidato, Diskusi, Drama).
 */
object PerformanceRubricStore {
    const val PREFS_NAME = "siadmin_perf_rubric_prefs"
    const val KEY_RECORDS = "rubric_records_json"

    fun levelLabel(level: Int): String = when (level) {
        1 -> "1 • Kurang"
        2 -> "2 • Cukup"
        3 -> "3 • Baik"
        else -> "4 • Sangat Baik"
    }

    fun loadAll(context: Context): List<PerformanceRubricRecord> {
        val raw = prefs(context).getString(KEY_RECORDS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i -> decode(arr.optJSONObject(i)) }
        }.getOrDefault(emptyList())
    }

    fun upsert(context: Context, record: PerformanceRubricRecord) {
        val list = loadAll(context).toMutableList()
        val idx = list.indexOfFirst { it.id == record.id }
        if (idx >= 0) list[idx] = record else list.add(0, record)
        persist(context, list)
    }

    fun delete(context: Context, id: String) {
        persist(context, loadAll(context).filterNot { it.id == id })
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun persist(context: Context, list: List<PerformanceRubricRecord>) {
        val arr = JSONArray()
        list.forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("studentId", r.studentId)
                    put("studentName", r.studentName)
                    put("classGroup", r.classGroup)
                    put("templateType", r.templateType)
                    put("topic", r.topic)
                    put("levels", JSONObject().apply {
                        r.levels.forEach { (k, v) -> put(k, v.coerceIn(1, 4)) }
                    })
                    put("feedback", r.feedback)
                    put("dateDisplay", r.dateDisplay)
                    put("createdAt", r.createdAtMillis)
                }
            )
        }
        prefs(context).edit().putString(KEY_RECORDS, arr.toString()).apply()
    }

    private fun decode(o: JSONObject?): PerformanceRubricRecord? {
        if (o == null) return null
        val lvlObj = o.optJSONObject("levels")
        val lvls = mutableMapOf<String, Int>()
        lvlObj?.keys()?.forEach { k -> lvls[k] = lvlObj.optInt(k, 3).coerceIn(1, 4) }
        return PerformanceRubricRecord(
            id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
            studentId = o.optString("studentId"),
            studentName = o.optString("studentName"),
            classGroup = o.optString("classGroup", "VIII-A"),
            templateType = o.optString("templateType", RubricTemplateType.PIDATO.name),
            topic = o.optString("topic"),
            levels = lvls,
            feedback = o.optString("feedback"),
            dateDisplay = o.optString("dateDisplay", DateTimeUtil.todayDisplayLong()),
            createdAtMillis = o.optLong("createdAt", System.currentTimeMillis())
        )
    }
}
