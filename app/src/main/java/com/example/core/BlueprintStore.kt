package com.example.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class QuestionBlueprintRow(
    val number: Int,
    val cpTp: String,
    val material: String,
    val indicator: String,
    val cognitiveLevel: String, // C1..C6
    val questionType: String,   // PG / Uraian
    val stem: String,
    val answerKey: String
)

data class QuestionBlueprintDoc(
    val id: String = UUID.randomUUID().toString(),
    val grade: Int = 8,
    val title: String,
    val rows: List<QuestionBlueprintRow>,
    val createdAtDisplay: String = DateTimeUtil.todayDisplayLong()
)

/**
 * Penyimpanan lokal Kisi-Kisi & Kartu Soal Resmi (CP/TP, Level Kognitif C1–C6, Indikator, Kunci).
 */
object BlueprintStore {
    const val PREFS_NAME = "siadmin_blueprint_prefs"
    const val KEY_DOCS = "blueprint_docs_json"

    fun loadAll(context: Context): List<QuestionBlueprintDoc> {
        val raw = prefs(context).getString(KEY_DOCS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i -> decodeDoc(arr.optJSONObject(i)) }
        }.getOrDefault(emptyList())
    }

    fun upsert(context: Context, doc: QuestionBlueprintDoc) {
        val list = loadAll(context).toMutableList()
        val idx = list.indexOfFirst { it.id == doc.id }
        if (idx >= 0) list[idx] = doc else list.add(0, doc)
        persist(context, list)
    }

    fun delete(context: Context, id: String) {
        persist(context, loadAll(context).filterNot { it.id == id })
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun persist(context: Context, list: List<QuestionBlueprintDoc>) {
        val arr = JSONArray()
        list.forEach { d ->
            arr.put(
                JSONObject().apply {
                    put("id", d.id)
                    put("grade", d.grade)
                    put("title", d.title)
                    put("createdAtDisplay", d.createdAtDisplay)
                    put("rows", JSONArray().apply {
                        d.rows.forEach { r ->
                            put(JSONObject().apply {
                                put("number", r.number)
                                put("cpTp", r.cpTp)
                                put("material", r.material)
                                put("indicator", r.indicator)
                                put("cognitiveLevel", r.cognitiveLevel)
                                put("questionType", r.questionType)
                                put("stem", r.stem)
                                put("answerKey", r.answerKey)
                            })
                        }
                    })
                }
            )
        }
        prefs(context).edit().putString(KEY_DOCS, arr.toString()).apply()
    }

    private fun decodeDoc(o: JSONObject?): QuestionBlueprintDoc? {
        if (o == null) return null
        val arr = o.optJSONArray("rows") ?: JSONArray()
        val rows = (0 until arr.length()).mapNotNull { i ->
            val r = arr.optJSONObject(i) ?: return@mapNotNull null
            QuestionBlueprintRow(
                number = r.optInt("number", i + 1),
                cpTp = r.optString("cpTp"),
                material = r.optString("material"),
                indicator = r.optString("indicator"),
                cognitiveLevel = r.optString("cognitiveLevel", "C3"),
                questionType = r.optString("questionType", "PG"),
                stem = r.optString("stem"),
                answerKey = r.optString("answerKey")
            )
        }
        return QuestionBlueprintDoc(
            id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
            grade = o.optInt("grade", 8),
            title = o.optString("title", "Kisi-Kisi Bahasa Indonesia"),
            rows = rows,
            createdAtDisplay = o.optString("createdAtDisplay", DateTimeUtil.todayDisplayLong())
        )
    }
}
