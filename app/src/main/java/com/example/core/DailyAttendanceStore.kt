package com.example.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class DailyAttendanceEntry(
    val dateIso: String, // yyyy-MM-dd
    val classGroup: String,
    val studentId: String,
    val studentName: String,
    val statusCode: String // H, S, I, A
)

data class MonthlyAttendanceRow(
    val studentId: String,
    val studentName: String,
    val statusByDay: Map<Int, String>,
    val hadirCount: Int,
    val sakitCount: Int,
    val izinCount: Int,
    val alphaCount: Int
) {
    val totalDays: Int get() = hadirCount + sakitCount + izinCount + alphaCount
    val percentHadir: Int get() = if (totalDays == 0) 0 else ((hadirCount * 100f) / totalDays).toInt()
}

/**
 * Penyimpanan lokal presensi harian siswa per pertemuan (H/S/I/A) untuk rekap bulanan otomatis.
 */
object DailyAttendanceStore {
    const val PREFS_NAME = "siadmin_daily_attendance_prefs"
    const val KEY_ENTRIES = "daily_attendance_json"

    fun loadAll(context: Context): List<DailyAttendanceEntry> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ENTRIES, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                DailyAttendanceEntry(
                    dateIso = obj.optString("dateIso"),
                    classGroup = obj.optString("classGroup"),
                    studentId = obj.optString("studentId"),
                    studentName = obj.optString("studentName"),
                    statusCode = obj.optString("statusCode", "H")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun saveDayBatch(
        context: Context,
        dateIso: String,
        classGroup: String,
        records: List<DailyAttendanceEntry>
    ) {
        val kept = loadAll(context).filterNot {
            it.dateIso == dateIso && it.classGroup.equals(classGroup, ignoreCase = true)
        }
        val merged = kept + records
        val arr = JSONArray()
        merged.forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("dateIso", e.dateIso)
                    put("classGroup", e.classGroup)
                    put("studentId", e.studentId)
                    put("studentName", e.studentName)
                    put("statusCode", e.statusCode)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_ENTRIES, arr.toString()).apply()
    }

    fun markSingleStatus(
        context: Context,
        dateIso: String,
        classGroup: String,
        studentId: String,
        studentName: String,
        statusCode: String = "H"
    ) {
        val existing = loadAll(context).filterNot {
            it.dateIso == dateIso &&
                it.classGroup.equals(classGroup, ignoreCase = true) &&
                it.studentId == studentId
        }
        val merged = existing + DailyAttendanceEntry(
            dateIso = dateIso,
            classGroup = classGroup,
            studentId = studentId,
            studentName = studentName,
            statusCode = statusCode
        )
        val arr = JSONArray()
        merged.forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("dateIso", e.dateIso)
                    put("classGroup", e.classGroup)
                    put("studentId", e.studentId)
                    put("studentName", e.studentName)
                    put("statusCode", e.statusCode)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_ENTRIES, arr.toString()).apply()
    }

    fun monthPrefix(year: Int, month1Based: Int): String =
        "%04d-%02d-".format(year, month1Based.coerceIn(1, 12))

    fun recordedDaysInMonth(
        entries: List<DailyAttendanceEntry>,
        classGroup: String,
        year: Int,
        month1Based: Int
    ): List<Int> {
        val prefix = monthPrefix(year, month1Based)
        return entries
            .filter { it.classGroup.equals(classGroup, ignoreCase = true) && it.dateIso.startsWith(prefix) }
            .mapNotNull { it.dateIso.substringAfterLast("-").toIntOrNull() }
            .distinct()
            .sorted()
    }

    fun buildMonthlySummary(
        entries: List<DailyAttendanceEntry>,
        studentKeys: List<Pair<String, String>>,
        classGroup: String,
        year: Int,
        month1Based: Int
    ): List<MonthlyAttendanceRow> {
        val prefix = monthPrefix(year, month1Based)
        val filtered = entries.filter {
            it.classGroup.equals(classGroup, ignoreCase = true) && it.dateIso.startsWith(prefix)
        }
        val byStudent = filtered.groupBy { it.studentId.ifBlank { it.studentName } }
        return studentKeys.map { (id, name) ->
            val key = id.ifBlank { name }
            val list = byStudent[key].orEmpty()
            val byDay = mutableMapOf<Int, String>()
            var h = 0; var s = 0; var iz = 0; var a = 0
            list.forEach { e ->
                val day = e.dateIso.substringAfterLast("-").toIntOrNull()
                if (day != null) byDay[day] = e.statusCode
                when (e.statusCode) {
                    "H" -> h++
                    "S" -> s++
                    "I" -> iz++
                    "A" -> a++
                }
            }
            MonthlyAttendanceRow(
                studentId = id,
                studentName = name,
                statusByDay = byDay,
                hadirCount = h,
                sakitCount = s,
                izinCount = iz,
                alphaCount = a
            )
        }
    }
}
