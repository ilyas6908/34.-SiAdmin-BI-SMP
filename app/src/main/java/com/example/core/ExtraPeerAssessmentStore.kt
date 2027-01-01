package com.example.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class ExtracurricularGrade(
    val id: String,
    val studentName: String,
    val classGroup: String,
    val activityName: String, // "Literasi", "Teater", "Jurnalistik", "Pramuka", "Debat BI"
    val predicate: String,    // "Sangat Baik" | "Baik" | "Cukup" | "Kurang"
    val note: String,
    val updatedAt: String
)

data class PeerAssessmentRecord(
    val id: String,
    val topic: String,
    val classGroup: String,
    val evaluatorName: String,
    val targetName: String,
    val teamwork: Int,      // 1..4
    val communication: Int, // 1..4
    val contribution: Int,  // 1..4
    val feedback: String,
    val dateIso: String
) {
    val finalScore: Int
        get() = (((teamwork + communication + contribution) / 12.0) * 100.0).toInt().coerceIn(0, 100)
}

/**
 * Penyimpanan lokal Rekap Nilai Ekstrakurikuler & Penilaian Antar-Teman (Peer Assessment).
 */
object ExtraPeerAssessmentStore {
    const val PREFS_NAME = "siadmin_extra_peer_prefs"
    const val KEY_EXTRAS = "extracurricular_json"
    const val KEY_PEERS = "peer_assessment_json"

    val defaultActivities = listOf("Literasi & Mading", "Teater & Drama", "Jurnalistik", "Debat Bahasa", "Pramuka", "PMR")
    val predicateOptions = listOf("Sangat Baik", "Baik", "Cukup", "Kurang")

    fun loadExtras(context: Context): List<ExtracurricularGrade> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_EXTRAS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                ExtracurricularGrade(
                    id = o.optString("id"),
                    studentName = o.optString("studentName"),
                    classGroup = o.optString("classGroup"),
                    activityName = o.optString("activityName"),
                    predicate = o.optString("predicate", "Baik"),
                    note = o.optString("note"),
                    updatedAt = o.optString("updatedAt")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun saveExtra(context: Context, item: ExtracurricularGrade): List<ExtracurricularGrade> {
        val updated = (listOf(item) + loadExtras(context).filterNot { it.id == item.id })
        val arr = JSONArray()
        updated.forEach { e ->
            arr.put(
                JSONObject()
                    .put("id", e.id)
                    .put("studentName", e.studentName)
                    .put("classGroup", e.classGroup)
                    .put("activityName", e.activityName)
                    .put("predicate", e.predicate)
                    .put("note", e.note)
                    .put("updatedAt", e.updatedAt)
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_EXTRAS, arr.toString()).apply()
        return updated
    }

    fun deleteExtra(context: Context, id: String): List<ExtracurricularGrade> {
        val updated = loadExtras(context).filterNot { it.id == id }
        val arr = JSONArray()
        updated.forEach { e ->
            arr.put(
                JSONObject()
                    .put("id", e.id)
                    .put("studentName", e.studentName)
                    .put("classGroup", e.classGroup)
                    .put("activityName", e.activityName)
                    .put("predicate", e.predicate)
                    .put("note", e.note)
                    .put("updatedAt", e.updatedAt)
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_EXTRAS, arr.toString()).apply()
        return updated
    }

    fun loadPeers(context: Context): List<PeerAssessmentRecord> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_PEERS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                PeerAssessmentRecord(
                    id = o.optString("id"),
                    topic = o.optString("topic"),
                    classGroup = o.optString("classGroup"),
                    evaluatorName = o.optString("evaluatorName"),
                    targetName = o.optString("targetName"),
                    teamwork = o.optInt("teamwork", 3),
                    communication = o.optInt("communication", 3),
                    contribution = o.optInt("contribution", 3),
                    feedback = o.optString("feedback"),
                    dateIso = o.optString("dateIso")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun savePeer(context: Context, item: PeerAssessmentRecord): List<PeerAssessmentRecord> {
        val updated = listOf(item) + loadPeers(context).filterNot { it.id == item.id }
        persistPeers(context, updated)
        return updated
    }

    fun deletePeer(context: Context, id: String): List<PeerAssessmentRecord> {
        val updated = loadPeers(context).filterNot { it.id == id }
        persistPeers(context, updated)
        return updated
    }

    private fun persistPeers(context: Context, list: List<PeerAssessmentRecord>) {
        val arr = JSONArray()
        list.forEach { p ->
            arr.put(
                JSONObject()
                    .put("id", p.id)
                    .put("topic", p.topic)
                    .put("classGroup", p.classGroup)
                    .put("evaluatorName", p.evaluatorName)
                    .put("targetName", p.targetName)
                    .put("teamwork", p.teamwork)
                    .put("communication", p.communication)
                    .put("contribution", p.contribution)
                    .put("feedback", p.feedback)
                    .put("dateIso", p.dateIso)
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_PEERS, arr.toString()).apply()
    }
}
