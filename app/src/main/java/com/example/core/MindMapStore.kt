package com.example.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class MindMapBranch(
    val title: String,
    val points: List<String>
)

data class MindMapDoc(
    val id: String = UUID.randomUUID().toString(),
    val grade: Int = 7,
    val textType: String,
    val topic: String,
    val centralIdea: String,
    val branches: List<MindMapBranch>,
    val createdDisplay: String = DateTimeUtil.todayDisplayLong()
)

/**
 * Penyimpanan lokal hasil Peta Pikiran (Mind Map) & Kerangka Teks AI Bahasa Indonesia.
 */
object MindMapStore {
    const val PREFS_NAME = "siadmin_mind_map_prefs"
    const val KEY_DOCS = "mind_maps_json"

    fun loadAll(context: Context): List<MindMapDoc> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_DOCS, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val brArr = o.optJSONArray("branches") ?: JSONArray()
                val branches = (0 until brArr.length()).mapNotNull { bi ->
                    val b = brArr.optJSONObject(bi) ?: return@mapNotNull null
                    val ptsArr = b.optJSONArray("points") ?: JSONArray()
                    val pts = (0 until ptsArr.length()).map { pi -> ptsArr.optString(pi) }
                    MindMapBranch(title = b.optString("title"), points = pts)
                }
                MindMapDoc(
                    id = o.optString("id", UUID.randomUUID().toString()),
                    grade = o.optInt("grade", 7),
                    textType = o.optString("textType"),
                    topic = o.optString("topic"),
                    centralIdea = o.optString("centralIdea"),
                    branches = branches,
                    createdDisplay = o.optString("createdDisplay", "")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, doc: MindMapDoc) {
        val updated = (listOf(doc) + loadAll(context).filterNot { it.id == doc.id }).take(25)
        persist(context, updated)
    }

    fun delete(context: Context, id: String) {
        persist(context, loadAll(context).filterNot { it.id == id })
    }

    private fun persist(context: Context, list: List<MindMapDoc>) {
        val arr = JSONArray()
        list.forEach { d ->
            val brArr = JSONArray()
            d.branches.forEach { b ->
                val ptsArr = JSONArray()
                b.points.forEach { ptsArr.put(it) }
                brArr.put(
                    JSONObject().apply {
                        put("title", b.title)
                        put("points", ptsArr)
                    }
                )
            }
            arr.put(
                JSONObject().apply {
                    put("id", d.id)
                    put("grade", d.grade)
                    put("textType", d.textType)
                    put("topic", d.topic)
                    put("centralIdea", d.centralIdea)
                    put("branches", brArr)
                    put("createdDisplay", d.createdDisplay)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_DOCS, arr.toString()).apply()
    }
}
