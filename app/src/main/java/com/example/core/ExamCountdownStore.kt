package com.example.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit

data class ExamChecklistItem(
    val label: String,
    val done: Boolean = false
)

data class ExamMilestone(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val category: String = "SAS", // STS / SAS / SAT / RAPOR / HARIAN
    val targetDateIso: String,    // yyyy-MM-dd
    val checklist: List<ExamChecklistItem> = defaultChecklist()
) {
    fun daysRemaining(): Long {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val target = runCatching { sdf.parse(targetDateIso)?.time }.getOrNull() ?: return 0L
        val targetCal = Calendar.getInstance().apply {
            timeInMillis = target
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        return TimeUnit.MILLISECONDS.toDays(targetCal - today)
    }

    fun countdownBadge(): String {
        val d = daysRemaining()
        return when {
            d > 0 -> "H-$d"
            d == 0L -> "Hari Ini"
            else -> "Lewat ${-d} hr"
        }
    }

    fun readinessPercent(): Int {
        if (checklist.isEmpty()) return 0
        return (checklist.count { it.done } * 100) / checklist.size
    }

    companion object {
        fun defaultChecklist(): List<ExamChecklistItem> = listOf(
            ExamChecklistItem("Kisi-kisi soal"),
            ExamChecklistItem("Naskah soal & paket A/B"),
            ExamChecklistItem("Kunci jawaban & rubrik"),
            ExamChecklistItem("Penggandaan / distribusi"),
            ExamChecklistItem("Koreksi & analisis butir"),
            ExamChecklistItem("Input nilai ke rapor")
        )
    }
}

/**
 * Penyimpanan lokal pengingat jadwal ujian (STS/SAS/SAT) & tenggat pembagian rapor.
 */
object ExamCountdownStore {
    const val PREFS_NAME = "siadmin_exam_countdown_prefs"
    const val KEY_MILESTONES = "milestones_json"

    fun loadAll(context: Context): List<ExamMilestone> {
        val raw = prefs(context).getString(KEY_MILESTONES, null)
        if (raw.isNullOrBlank()) {
            val defaults = seedUpcomingDefaults()
            persist(context, defaults)
            return defaults
        }
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i -> decode(arr.optJSONObject(i)) }
                .sortedBy { it.targetDateIso }
        }.getOrDefault(emptyList())
    }

    fun upsert(context: Context, item: ExamMilestone) {
        val list = loadAll(context).toMutableList()
        val idx = list.indexOfFirst { it.id == item.id }
        if (idx >= 0) list[idx] = item else list.add(item)
        persist(context, list.sortedBy { it.targetDateIso })
    }

    fun delete(context: Context, id: String) {
        persist(context, loadAll(context).filterNot { it.id == id })
    }

    private fun seedUpcomingDefaults(): List<ExamMilestone> {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        fun plusDays(days: Int): String = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, days) }.let { sdf.format(it.time) }
        return listOf(
            ExamMilestone(
                title = "Sumatif Tengah Semester (STS)",
                category = "STS",
                targetDateIso = plusDays(21)
            ),
            ExamMilestone(
                title = "Tenggat Pembagian Rapor",
                category = "RAPOR",
                targetDateIso = plusDays(65),
                checklist = listOf(
                    ExamChecklistItem("Koreksi seluruh asesmen"),
                    ExamChecklistItem("Hitung bobot nilai akhir"),
                    ExamChecklistItem("Finalisasi deskripsi e-Rapor"),
                    ExamChecklistItem("Verifikasi Kepala Sekolah")
                )
            )
        )
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun persist(context: Context, list: List<ExamMilestone>) {
        val arr = JSONArray()
        list.forEach { m ->
            arr.put(
                JSONObject().apply {
                    put("id", m.id)
                    put("title", m.title)
                    put("category", m.category)
                    put("targetDateIso", m.targetDateIso)
                    put("checklist", JSONArray().apply {
                        m.checklist.forEach { c ->
                            put(JSONObject().apply {
                                put("label", c.label)
                                put("done", c.done)
                            })
                        }
                    })
                }
            )
        }
        prefs(context).edit().putString(KEY_MILESTONES, arr.toString()).apply()
    }

    private fun decode(o: JSONObject?): ExamMilestone? {
        if (o == null) return null
        val arr = o.optJSONArray("checklist") ?: JSONArray()
        val checks = (0 until arr.length()).mapNotNull { i ->
            val co = arr.optJSONObject(i) ?: return@mapNotNull null
            ExamChecklistItem(
                label = co.optString("label"),
                done = co.optBoolean("done", false)
            )
        }
        return ExamMilestone(
            id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
            title = o.optString("title", "Ujian"),
            category = o.optString("category", "SAS"),
            targetDateIso = o.optString("targetDateIso", DateTimeUtil.todayIso()),
            checklist = if (checks.isEmpty()) ExamMilestone.defaultChecklist() else checks
        )
    }
}
