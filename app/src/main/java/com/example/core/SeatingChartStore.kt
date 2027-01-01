package com.example.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class SeatingSlot(
    val seatIndex: Int,
    val studentName: String,
    val gender: String
)

data class SeatingChartPlan(
    val classGroup: String,
    val rows: Int = 5,
    val cols: Int = 6,
    val label: String = "Denah Reguler",
    val updatedDisplay: String = "",
    val slots: List<SeatingSlot> = emptyList()
)

/**
 * Penyimpanan lokal denah tempat duduk siswa per rombel (untuk harian maupun ujian STS/SAS).
 */
object SeatingChartStore {
    const val PREFS_NAME = "siadmin_seating_chart_prefs"
    const val KEY_CHARTS = "seating_charts_json"

    fun loadAll(context: Context): List<SeatingChartPlan> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_CHARTS, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                val slotsArr = obj.optJSONArray("slots") ?: JSONArray()
                val slots = (0 until slotsArr.length()).mapNotNull { si ->
                    val s = slotsArr.optJSONObject(si) ?: return@mapNotNull null
                    SeatingSlot(
                        seatIndex = s.optInt("seatIndex", si),
                        studentName = s.optString("studentName"),
                        gender = s.optString("gender", "L")
                    )
                }
                SeatingChartPlan(
                    classGroup = obj.optString("classGroup"),
                    rows = obj.optInt("rows", 5).coerceIn(2, 8),
                    cols = obj.optInt("cols", 6).coerceIn(2, 8),
                    label = obj.optString("label", "Denah Reguler"),
                    updatedDisplay = obj.optString("updatedDisplay"),
                    slots = slots
                )
            }
        }.getOrDefault(emptyList())
    }

    fun getForClass(context: Context, classGroup: String): SeatingChartPlan? =
        loadAll(context).firstOrNull { it.classGroup.equals(classGroup, ignoreCase = true) }

    fun savePlan(context: Context, plan: SeatingChartPlan) {
        val all = loadAll(context).filterNot { it.classGroup.equals(plan.classGroup, ignoreCase = true) } + plan
        val arr = JSONArray()
        all.forEach { p ->
            val slotsArr = JSONArray()
            p.slots.forEach { s ->
                slotsArr.put(
                    JSONObject().apply {
                        put("seatIndex", s.seatIndex)
                        put("studentName", s.studentName)
                        put("gender", s.gender)
                    }
                )
            }
            arr.put(
                JSONObject().apply {
                    put("classGroup", p.classGroup)
                    put("rows", p.rows)
                    put("cols", p.cols)
                    put("label", p.label)
                    put("updatedDisplay", p.updatedDisplay)
                    put("slots", slotsArr)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_CHARTS, arr.toString()).apply()
    }
}
