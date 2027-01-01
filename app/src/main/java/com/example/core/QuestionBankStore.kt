package com.example.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class BankQuestionItem(
    val id: String = UUID.randomUUID().toString(),
    val grade: Int = 8,
    val topic: String = "",
    val questionText: String = "",
    val options: List<String> = emptyList(), // 4 options for PG; empty for Uraian
    val answerKey: String = "A",
    val difficultyLabel: String = "Sedang", // Mudah / Sedang / Sukar
    val qualityStatus: String = "Dipakai",  // Dipakai / Cadangan / Revisi
    val sourceAssessment: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

/**
 * Penyimpanan lokal Bank Soal Bahasa Indonesia SMP (Kelas 7–9) yang terhubung dengan Analisis Butir Soal.
 */
object QuestionBankStore {
    private const val PREFS_NAME = "siadmin_question_bank_prefs"
    private const val KEY_ITEMS = "bank_items_json"

    fun loadAll(context: Context): List<BankQuestionItem> {
        val raw = prefs(context).getString(KEY_ITEMS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i -> decode(arr.optJSONObject(i)) }
        }.getOrDefault(emptyList())
    }

    fun upsert(context: Context, item: BankQuestionItem) {
        val list = loadAll(context).toMutableList()
        val idx = list.indexOfFirst { it.id == item.id }
        if (idx >= 0) list[idx] = item else list.add(0, item)
        persist(context, list)
    }

    fun delete(context: Context, id: String) {
        persist(context, loadAll(context).filterNot { it.id == id })
    }

    fun importFromAnalysis(
        context: Context,
        session: ExamAnalysisSession,
        acceptedStats: List<ComputedQuestionStat>
    ): Int {
        val existing = loadAll(context).toMutableList()
        var added = 0
        acceptedStats.forEach { qs ->
            val duplicate = existing.any {
                it.sourceAssessment.equals(session.assessmentTitle, ignoreCase = true) &&
                    it.topic.equals("No. ${qs.questionNumber}", ignoreCase = true) &&
                    it.grade == session.grade
            }
            if (!duplicate) {
                val pFmt = String.format(java.util.Locale.US, "%.2f", qs.difficultyIndexP)
                val dpFmt = String.format(java.util.Locale.US, "%.2f", qs.discriminationIndex)
                existing.add(
                    0,
                    BankQuestionItem(
                        grade = session.grade,
                        topic = "No. ${qs.questionNumber}",
                        questionText = "Butir soal No. ${qs.questionNumber} dari \"${session.assessmentTitle}\" (Indeks P=$pFmt, DP=$dpFmt). Lengkapi redaksi stem soal.",
                        options = listOf("Opsi A", "Opsi B", "Opsi C", "Opsi D"),
                        answerKey = qs.keyChoice,
                        difficultyLabel = qs.difficultyCategory,
                        qualityStatus = "Dipakai",
                        sourceAssessment = session.assessmentTitle
                    )
                )
                added += 1
            }
        }
        persist(context, existing)
        return added
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun persist(context: Context, list: List<BankQuestionItem>) {
        val arr = JSONArray()
        list.forEach { arr.put(encode(it)) }
        prefs(context).edit().putString(KEY_ITEMS, arr.toString()).apply()
    }

    private fun encode(item: BankQuestionItem): JSONObject = JSONObject().apply {
        put("id", item.id)
        put("grade", item.grade)
        put("topic", item.topic)
        put("text", item.questionText)
        put("options", JSONArray().apply { item.options.forEach { put(it) } })
        put("key", item.answerKey)
        put("difficulty", item.difficultyLabel)
        put("status", item.qualityStatus)
        put("source", item.sourceAssessment)
        put("createdAt", item.createdAtMillis)
    }

    private fun decode(obj: JSONObject?): BankQuestionItem? {
        if (obj == null) return null
        val optArr = obj.optJSONArray("options") ?: JSONArray()
        val opts = (0 until optArr.length()).map { optArr.optString(it) }
        return BankQuestionItem(
            id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
            grade = obj.optInt("grade", 8),
            topic = obj.optString("topic"),
            questionText = obj.optString("text"),
            options = opts,
            answerKey = obj.optString("key", "A"),
            difficultyLabel = obj.optString("difficulty", "Sedang"),
            qualityStatus = obj.optString("status", "Dipakai"),
            sourceAssessment = obj.optString("source"),
            createdAtMillis = obj.optLong("createdAt", System.currentTimeMillis())
        )
    }
}
