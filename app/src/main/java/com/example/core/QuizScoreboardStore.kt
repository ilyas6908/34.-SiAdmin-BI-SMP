package com.example.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class ScoreboardGroup(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val score: Int = 0,
    val membersSummary: String = ""
)

data class ScoreboardEvent(
    val groupName: String,
    val delta: Int,
    val note: String,
    val timeDisplay: String
)

data class QuizScoreboardSession(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val classGroup: String,
    val groups: List<ScoreboardGroup>,
    val events: List<ScoreboardEvent> = emptyList(),
    val updatedDisplay: String = DateTimeUtil.nowDownloadTimestamp()
)

/**
 * Penyimpanan lokal Papan Skor Kelompok & Kalkulator Kuis Cepat.
 * Dapat memuat daftar kelompok langsung dari riwayat Pembagi Kelompok Spinner.
 */
object QuizScoreboardStore {
    const val PREFS_NAME = "siadmin_quiz_scoreboard_prefs"
    const val KEY_SESSIONS = "scoreboard_sessions_json"

    fun loadAll(context: Context): List<QuizScoreboardSession> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_SESSIONS, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val gArr = o.optJSONArray("groups") ?: JSONArray()
                val groups = (0 until gArr.length()).mapNotNull { gi ->
                    val g = gArr.optJSONObject(gi) ?: return@mapNotNull null
                    ScoreboardGroup(
                        id = g.optString("id", UUID.randomUUID().toString()),
                        name = g.optString("name", "Kelompok ${gi + 1}"),
                        score = g.optInt("score", 0),
                        membersSummary = g.optString("membersSummary", "")
                    )
                }
                val eArr = o.optJSONArray("events") ?: JSONArray()
                val events = (0 until eArr.length()).mapNotNull { ei ->
                    val e = eArr.optJSONObject(ei) ?: return@mapNotNull null
                    ScoreboardEvent(
                        groupName = e.optString("groupName"),
                        delta = e.optInt("delta", 0),
                        note = e.optString("note"),
                        timeDisplay = e.optString("timeDisplay")
                    )
                }
                QuizScoreboardSession(
                    id = o.optString("id", UUID.randomUUID().toString()),
                    title = o.optString("title", "Kuis Bahasa Indonesia"),
                    classGroup = o.optString("classGroup", "VII-A"),
                    groups = groups,
                    events = events,
                    updatedDisplay = o.optString("updatedDisplay", "")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun upsert(context: Context, session: QuizScoreboardSession) {
        val stamped = session.copy(
            events = session.events.take(40),
            updatedDisplay = DateTimeUtil.nowDownloadTimestamp()
        )
        val updated = (listOf(stamped) + loadAll(context).filterNot { it.id == stamped.id }).take(25)
        persist(context, updated)
    }

    fun delete(context: Context, id: String) {
        persist(context, loadAll(context).filterNot { it.id == id })
    }

    private fun persist(context: Context, list: List<QuizScoreboardSession>) {
        val arr = JSONArray()
        list.forEach { s ->
            val gArr = JSONArray()
            s.groups.forEach { g ->
                gArr.put(
                    JSONObject().apply {
                        put("id", g.id)
                        put("name", g.name)
                        put("score", g.score)
                        put("membersSummary", g.membersSummary)
                    }
                )
            }
            val eArr = JSONArray()
            s.events.forEach { e ->
                eArr.put(
                    JSONObject().apply {
                        put("groupName", e.groupName)
                        put("delta", e.delta)
                        put("note", e.note)
                        put("timeDisplay", e.timeDisplay)
                    }
                )
            }
            arr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("title", s.title)
                    put("classGroup", s.classGroup)
                    put("groups", gArr)
                    put("events", eArr)
                    put("updatedDisplay", s.updatedDisplay)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_SESSIONS, arr.toString()).apply()
    }
}
