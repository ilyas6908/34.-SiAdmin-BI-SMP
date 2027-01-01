package com.example.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class StudentGroupBatch(
    val id: String = UUID.randomUUID().toString(),
    val taskTitle: String,
    val classGroup: String,
    val createdDisplay: String,
    val groups: List<List<String>>
)

data class SpinnerPickEntry(
    val id: String = UUID.randomUUID().toString(),
    val studentName: String,
    val classGroup: String,
    val taskTitle: String,
    val pickedAtDisplay: String
)

/**
 * Penyimpanan lokal riwayat putaran Spinner & hasil pembagian kelompok siswa.
 */
object SpinnerHistoryStore {
    const val PREFS_NAME = "siadmin_spinner_group_prefs"
    const val KEY_GROUPS = "group_batches_json"
    const val KEY_PICKS = "spinner_picks_json"

    fun loadGroupBatches(context: Context): List<StudentGroupBatch> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_GROUPS, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                val groupsArr = obj.optJSONArray("groups") ?: JSONArray()
                val groups = (0 until groupsArr.length()).map { gi ->
                    val memberArr = groupsArr.optJSONArray(gi) ?: JSONArray()
                    (0 until memberArr.length()).map { mi -> memberArr.optString(mi) }
                }
                StudentGroupBatch(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    taskTitle = obj.optString("taskTitle"),
                    classGroup = obj.optString("classGroup"),
                    createdDisplay = obj.optString("createdDisplay"),
                    groups = groups
                )
            }
        }.getOrDefault(emptyList())
    }

    fun saveGroupBatch(context: Context, batch: StudentGroupBatch) {
        val updated = (listOf(batch) + loadGroupBatches(context).filterNot { it.id == batch.id }).take(25)
        val arr = JSONArray()
        updated.forEach { b ->
            val groupsArr = JSONArray()
            b.groups.forEach { g ->
                val mArr = JSONArray()
                g.forEach { mArr.put(it) }
                groupsArr.put(mArr)
            }
            arr.put(
                JSONObject().apply {
                    put("id", b.id)
                    put("taskTitle", b.taskTitle)
                    put("classGroup", b.classGroup)
                    put("createdDisplay", b.createdDisplay)
                    put("groups", groupsArr)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_GROUPS, arr.toString()).apply()
    }

    fun deleteGroupBatch(context: Context, id: String) {
        val updated = loadGroupBatches(context).filterNot { it.id == id }
        val arr = JSONArray()
        updated.forEach { b ->
            val groupsArr = JSONArray()
            b.groups.forEach { g ->
                val mArr = JSONArray()
                g.forEach { mArr.put(it) }
                groupsArr.put(mArr)
            }
            arr.put(
                JSONObject().apply {
                    put("id", b.id)
                    put("taskTitle", b.taskTitle)
                    put("classGroup", b.classGroup)
                    put("createdDisplay", b.createdDisplay)
                    put("groups", groupsArr)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_GROUPS, arr.toString()).apply()
    }

    fun loadPicks(context: Context): List<SpinnerPickEntry> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_PICKS, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                SpinnerPickEntry(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    studentName = obj.optString("studentName"),
                    classGroup = obj.optString("classGroup"),
                    taskTitle = obj.optString("taskTitle"),
                    pickedAtDisplay = obj.optString("pickedAtDisplay")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun addPick(context: Context, entry: SpinnerPickEntry) {
        val updated = (listOf(entry) + loadPicks(context)).take(40)
        val arr = JSONArray()
        updated.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("studentName", p.studentName)
                    put("classGroup", p.classGroup)
                    put("taskTitle", p.taskTitle)
                    put("pickedAtDisplay", p.pickedAtDisplay)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_PICKS, arr.toString()).apply()
    }

    fun clearPicks(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().remove(KEY_PICKS).apply()
    }
}
