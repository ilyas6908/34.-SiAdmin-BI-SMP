package com.example.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.UUID

data class ProjectAgendaItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val category: String, // "Puisi" | "Cerpen" | "Debat" | "Observasi" | "Drama" | "Resensi"
    val grade: Int = 7,
    val classGroup: String = "VII-A",
    val dueDateIso: String = DateTimeUtil.todayIso(),
    val notes: String = "",
    val status: String = "Aktif", // "Aktif" | "Selesai"
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    fun daysRemaining(): Long {
        return runCatching {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val target = sdf.parse(dueDateIso)?.time ?: return 0L
            val today = sdf.parse(DateTimeUtil.todayIso())?.time ?: return 0L
            (target - today) / (1000L * 60L * 60L * 24L)
        }.getOrDefault(0L)
    }

    fun badgeText(): String {
        if (status == "Selesai") return "Selesai"
        val d = daysRemaining()
        return when {
            d < 0 -> "Lewat ${-d} hr"
            d == 0L -> "Hari Ini"
            else -> "H-$d"
        }
    }
}

/**
 * Penyimpanan lokal Kalender Agenda Proyek & Tenggat Tugas Siswa per rombel (v2.18).
 */
object ProjectAgendaStore {
    const val PREFS_NAME = "siadmin_project_agenda_prefs"
    const val KEY_ITEMS = "agenda_items_json"

    val categories = listOf("Puisi", "Cerpen", "Debat", "Observasi", "Drama", "Resensi", "Teks Eksposisi", "Berita")

    private fun defaultSeed(): List<ProjectAgendaItem> = listOf(
        ProjectAgendaItem(
            id = "seed-proj-7",
            title = "Antologi Puisi Rakyat & Deklamasi",
            category = "Puisi",
            grade = 7,
            classGroup = "VII-A",
            dueDateIso = addDaysIso(7),
            notes = "Minimal 2 bait pantun atau syair bertema lingkungan sekolah.",
            status = "Aktif"
        ),
        ProjectAgendaItem(
            id = "seed-proj-8",
            title = "Proyek Menulis Cerpen Remaja",
            category = "Cerpen",
            grade = 8,
            classGroup = "VIII-A",
            dueDateIso = addDaysIso(14),
            notes = "Panjang 2–3 halaman, perhatikan kaidah EYD V dan kalimat langsung.",
            status = "Aktif"
        ),
        ProjectAgendaItem(
            id = "seed-proj-9",
            title = "Laporan Hasil Observasi & Presentasi",
            category = "Observasi",
            grade = 9,
            classGroup = "IX-A",
            dueDateIso = addDaysIso(21),
            notes = "Kerjakan berkelompok (4 siswa) berdasarkan hasil pengamatan sekitar SMPN 1 Gondang.",
            status = "Aktif"
        )
    )

    private fun addDaysIso(days: Int): String {
        val cal = java.util.Calendar.getInstance()
        cal.add(java.util.Calendar.DAY_OF_YEAR, days)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun loadAll(context: Context): List<ProjectAgendaItem> {
        val sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = sp.getString(KEY_ITEMS, null)
        if (raw == null) {
            val seeded = defaultSeed()
            saveAll(context, seeded)
            return seeded
        }
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                ProjectAgendaItem(
                    id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                    title = o.optString("title"),
                    category = o.optString("category", "Puisi"),
                    grade = o.optInt("grade", 7).coerceIn(7, 9),
                    classGroup = o.optString("classGroup", "VII-A"),
                    dueDateIso = o.optString("dueDateIso", DateTimeUtil.todayIso()),
                    notes = o.optString("notes"),
                    status = o.optString("status", "Aktif"),
                    createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                )
            }.sortedWith(compareBy<ProjectAgendaItem> { it.status == "Selesai" }.thenBy { it.dueDateIso })
        }.getOrDefault(emptyList())
    }

    fun upsert(context: Context, item: ProjectAgendaItem): List<ProjectAgendaItem> {
        val list = loadAll(context).filterNot { it.id == item.id } + item
        val sorted = list.sortedWith(compareBy<ProjectAgendaItem> { it.status == "Selesai" }.thenBy { it.dueDateIso })
        saveAll(context, sorted)
        return sorted
    }

    fun toggleStatus(context: Context, id: String): List<ProjectAgendaItem> {
        val list = loadAll(context).map {
            if (it.id == id) it.copy(status = if (it.status == "Selesai") "Aktif" else "Selesai") else it
        }
        saveAll(context, list)
        return list
    }

    fun delete(context: Context, id: String): List<ProjectAgendaItem> {
        val list = loadAll(context).filterNot { it.id == id }
        saveAll(context, list)
        return list
    }

    private fun saveAll(context: Context, items: List<ProjectAgendaItem>) {
        val arr = JSONArray()
        items.forEach { it ->
            arr.put(
                JSONObject()
                    .put("id", it.id)
                    .put("title", it.title)
                    .put("category", it.category)
                    .put("grade", it.grade)
                    .put("classGroup", it.classGroup)
                    .put("dueDateIso", it.dueDateIso)
                    .put("notes", it.notes)
                    .put("status", it.status)
                    .put("createdAtMillis", it.createdAtMillis)
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ITEMS, arr.toString())
            .apply()
    }
}
