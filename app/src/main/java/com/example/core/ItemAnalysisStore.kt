package com.example.core

import android.content.Context
import org.json.JSONObject

data class QuestionStat(
    val questionNumber: Int,
    val correct: Int,
    val total: Int
) {
    val accuracyPercent: Int
        get() = if (total > 0) ((correct * 100.0) / total).toInt() else 0
}

/**
 * Menyimpan akumulasi analisis butir soal per judul penilaian LJK secara lokal.
 */
object ItemAnalysisStore {
    private const val PREFS_NAME = "siadmin_item_analysis_prefs"
    private const val KEY_DATA = "analysis_json"

    fun recordAttempt(
        context: Context,
        assessmentTitle: String,
        questionCount: Int,
        answerKeys: Map<Int, String>,
        studentAnswers: Map<Int, String>
    ) {
        val key = assessmentTitle.trim().ifBlank { "Koreksi LJK" }.lowercase()
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val root = try {
            JSONObject(prefs.getString(KEY_DATA, "{}") ?: "{}")
        } catch (e: Exception) {
            JSONObject()
        }
        val bucket = root.optJSONObject(key) ?: JSONObject()

        for (q in 1..questionCount) {
            val qKey = q.toString()
            val entry = bucket.optJSONObject(qKey) ?: JSONObject().apply {
                put("c", 0)
                put("t", 0)
            }
            val correct = entry.optInt("c", 0)
            val total = entry.optInt("t", 0)
            val isRight = studentAnswers[q] != null && studentAnswers[q] == answerKeys[q]
            entry.put("c", if (isRight) correct + 1 else correct)
            entry.put("t", total + 1)
            bucket.put(qKey, entry)
        }
        root.put(key, bucket)
        prefs.edit().putString(KEY_DATA, root.toString()).apply()
    }

    fun getStats(context: Context, assessmentTitle: String): List<QuestionStat> {
        val key = assessmentTitle.trim().ifBlank { "Koreksi LJK" }.lowercase()
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val root = try {
            JSONObject(prefs.getString(KEY_DATA, "{}") ?: "{}")
        } catch (e: Exception) {
            return emptyList()
        }
        val bucket = root.optJSONObject(key) ?: return emptyList()
        val stats = mutableListOf<QuestionStat>()
        val keys = bucket.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val qNum = k.toIntOrNull() ?: continue
            val entry = bucket.optJSONObject(k) ?: continue
            stats.add(
                QuestionStat(
                    questionNumber = qNum,
                    correct = entry.optInt("c", 0),
                    total = entry.optInt("t", 0)
                )
            )
        }
        return stats.sortedBy { it.questionNumber }
    }

    fun clearStats(context: Context, assessmentTitle: String) {
        val key = assessmentTitle.trim().ifBlank { "Koreksi LJK" }.lowercase()
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val root = try {
            JSONObject(prefs.getString(KEY_DATA, "{}") ?: "{}")
        } catch (e: Exception) {
            return
        }
        root.remove(key)
        prefs.edit().putString(KEY_DATA, root.toString()).apply()
    }
}
