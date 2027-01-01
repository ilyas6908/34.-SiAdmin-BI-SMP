package com.example.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class TaskChecklistItem(
    val id: String = UUID.randomUUID().toString(),
    val classGroup: String,
    val title: String,
    val taskType: String = "LKPD", // LKPD | Proyek | Harian | Remedi
    val dueDisplay: String = "",
    val statusByStudent: Map<String, String> = emptyMap() // key = studentId or fullName -> "BELUM" | "SELESAI" | "TERLAMBAT"
) {
    fun completionPercent(studentKeys: List<String>): Int {
        if (studentKeys.isEmpty()) return 0
        val done = studentKeys.count { statusByStudent[it] == "SELESAI" || statusByStudent[it] == "TERLAMBAT" }
        return ((done * 100f) / studentKeys.size).toInt()
    }
}

/**
 * Penyimpanan lokal Daftar Cek Kelengkapan Tugas & Tagihan Siswa (LKPD/Proyek/Harian/Remedi).
 */
object TaskChecklistStore {
    const val PREFS_NAME = "siadmin_task_checklist_prefs"
    const val KEY_TASKS = "task_checklists_json"

    fun loadAll(context: Context): List<TaskChecklistItem> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_TASKS, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val mapObj = o.optJSONObject("statusByStudent") ?: JSONObject()
                val map = mutableMapOf<String, String>()
                val keys = mapObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    map[k] = mapObj.optString(k, "BELUM")
                }
                TaskChecklistItem(
                    id = o.optString("id", UUID.randomUUID().toString()),
                    classGroup = o.optString("classGroup", "VII-A"),
                    title = o.optString("title"),
                    taskType = o.optString("taskType", "LKPD"),
                    dueDisplay = o.optString("dueDisplay"),
                    statusByStudent = map
                )
            }
        }.getOrDefault(emptyList())
    }

    fun upsert(context: Context, item: TaskChecklistItem) {
        val updated = listOf(item) + loadAll(context).filterNot { it.id == item.id }
        persist(context, updated.take(40))
    }

    fun delete(context: Context, id: String) {
        persist(context, loadAll(context).filterNot { it.id == id })
    }

    private fun persist(context: Context, list: List<TaskChecklistItem>) {
        val arr = JSONArray()
        list.forEach { t ->
            val mapObj = JSONObject()
            t.statusByStudent.forEach { (k, v) -> mapObj.put(k, v) }
            arr.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("classGroup", t.classGroup)
                    put("title", t.title)
                    put("taskType", t.taskType)
                    put("dueDisplay", t.dueDisplay)
                    put("statusByStudent", mapObj)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_TASKS, arr.toString()).apply()
    }
}
