package com.example.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.UUID

data class ScheduleEntry(
    val id: String = UUID.randomUUID().toString(),
    val dayOfWeek: Int, // 1 = Senin .. 6 = Sabtu
    val grade: Int,
    val classGroup: String,
    val lessonPeriod: String,
    val room: String = "",
    val startTime: String = "07:00", // HH:mm
    val reminderEnabled: Boolean = true,
    val reminderMinutesBefore: Int = 10
)

val IndonesianDays = listOf(
    1 to "Senin",
    2 to "Selasa",
    3 to "Rabu",
    4 to "Kamis",
    5 to "Jumat",
    6 to "Sabtu"
)

fun dayName(dayOfWeek: Int): String =
    IndonesianDays.firstOrNull { it.first == dayOfWeek }?.second ?: "Hari Lain"

fun todayScheduleDayOfWeek(): Int = when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
    Calendar.MONDAY -> 1
    Calendar.TUESDAY -> 2
    Calendar.WEDNESDAY -> 3
    Calendar.THURSDAY -> 4
    Calendar.FRIDAY -> 5
    Calendar.SATURDAY -> 6
    else -> 0 // Minggu
}

/**
 * Penyimpanan jadwal mengajar Bahasa Indonesia mingguan di perangkat (SharedPreferences JSON).
 */
object ScheduleStore {
    private const val PREFS_NAME = "siadmin_schedule_prefs"
    private const val KEY_ENTRIES = "weekly_schedule_json"

    fun loadAll(context: Context): List<ScheduleEntry> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ENTRIES, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                ScheduleEntry(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    dayOfWeek = obj.optInt("dayOfWeek", 1),
                    grade = obj.optInt("grade", 7),
                    classGroup = obj.optString("classGroup", "VII-A"),
                    lessonPeriod = obj.optString("lessonPeriod", "1-2"),
                    room = obj.optString("room", ""),
                    startTime = obj.optString("startTime", "07:00").ifBlank { "07:00" },
                    reminderEnabled = obj.optBoolean("reminderEnabled", true),
                    reminderMinutesBefore = obj.optInt("reminderMinutesBefore", 10).coerceIn(5, 60)
                )
            }.sortedWith(compareBy({ it.dayOfWeek }, { it.startTime }, { it.lessonPeriod }))
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveAll(context: Context, entries: List<ScheduleEntry>) {
        val arr = JSONArray()
        entries.forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("id", e.id)
                    put("dayOfWeek", e.dayOfWeek)
                    put("grade", e.grade)
                    put("classGroup", e.classGroup)
                    put("lessonPeriod", e.lessonPeriod)
                    put("room", e.room)
                    put("startTime", e.startTime)
                    put("reminderEnabled", e.reminderEnabled)
                    put("reminderMinutesBefore", e.reminderMinutesBefore)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ENTRIES, arr.toString())
            .apply()
    }
}
