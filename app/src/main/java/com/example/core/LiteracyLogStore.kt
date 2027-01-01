package com.example.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class LiteracyLogEntry(
    val id: String = UUID.randomUUID().toString(),
    val studentId: String = "",
    val studentName: String,
    val classGroup: String = "VIII-A",
    val bookTitle: String,
    val author: String = "",
    val pagesRead: Int = 10,
    val starRating: Int = 4, // 1..5 bintang baca
    val summary: String = "",
    val dateDisplay: String = DateTimeUtil.todayDisplayLong(),
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class LiteracyStarSummary(
    val studentName: String,
    val classGroup: String,
    val bookCount: Int,
    val totalPages: Int,
    val totalStars: Int
)

/**
 * Penyimpanan lokal Catatan Literasi & Jurnal Baca Siswa (Gerakan Literasi Sekolah / GLS).
 */
object LiteracyLogStore {
    const val PREFS_NAME = "siadmin_literacy_gls_prefs"
    const val KEY_LOGS = "gls_logs_json"

    fun loadAll(context: Context): List<LiteracyLogEntry> {
        val raw = prefs(context).getString(KEY_LOGS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i -> decode(arr.optJSONObject(i)) }
        }.getOrDefault(emptyList())
    }

    fun upsert(context: Context, entry: LiteracyLogEntry) {
        val list = loadAll(context).toMutableList()
        val idx = list.indexOfFirst { it.id == entry.id }
        if (idx >= 0) list[idx] = entry else list.add(0, entry)
        persist(context, list)
    }

    fun delete(context: Context, id: String) {
        persist(context, loadAll(context).filterNot { it.id == id })
    }

    fun leaderboard(logs: List<LiteracyLogEntry>): List<LiteracyStarSummary> =
        logs.groupBy { it.studentName.trim().lowercase() }
            .values
            .map { group ->
                val first = group.first()
                LiteracyStarSummary(
                    studentName = first.studentName,
                    classGroup = first.classGroup,
                    bookCount = group.size,
                    totalPages = group.sumOf { it.pagesRead },
                    totalStars = group.sumOf { it.starRating }
                )
            }
            .sortedWith(compareByDescending<LiteracyStarSummary> { it.totalStars }.thenByDescending { it.totalPages })

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun persist(context: Context, list: List<LiteracyLogEntry>) {
        val arr = JSONArray()
        list.forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("id", e.id)
                    put("studentId", e.studentId)
                    put("studentName", e.studentName)
                    put("classGroup", e.classGroup)
                    put("bookTitle", e.bookTitle)
                    put("author", e.author)
                    put("pagesRead", e.pagesRead)
                    put("starRating", e.starRating.coerceIn(1, 5))
                    put("summary", e.summary)
                    put("dateDisplay", e.dateDisplay)
                    put("createdAt", e.createdAtMillis)
                }
            )
        }
        prefs(context).edit().putString(KEY_LOGS, arr.toString()).apply()
    }

    private fun decode(o: JSONObject?): LiteracyLogEntry? {
        if (o == null) return null
        return LiteracyLogEntry(
            id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
            studentId = o.optString("studentId"),
            studentName = o.optString("studentName"),
            classGroup = o.optString("classGroup", "VIII-A"),
            bookTitle = o.optString("bookTitle"),
            author = o.optString("author"),
            pagesRead = o.optInt("pagesRead", 10).coerceAtLeast(1),
            starRating = o.optInt("starRating", 4).coerceIn(1, 5),
            summary = o.optString("summary"),
            dateDisplay = o.optString("dateDisplay", DateTimeUtil.todayDisplayLong()),
            createdAtMillis = o.optLong("createdAt", System.currentTimeMillis())
        )
    }
}
