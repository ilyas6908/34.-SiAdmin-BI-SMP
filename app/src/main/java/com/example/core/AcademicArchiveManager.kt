package com.example.core

import android.content.Context
import com.example.data.AssessmentRecord
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.data.TeachingDevice
import com.example.data.TeachingJournal
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class AcademicArchiveEntry(
    val id: String = UUID.randomUUID().toString(),
    val label: String,
    val academicYear: String,
    val semester: String,
    val archivedAt: String,
    val deviceCount: Int,
    val journalCount: Int,
    val studentCount: Int,
    val assessmentCount: Int,
    val snapshotJson: String
)

/**
 * Arsip Tahun Pelajaran (snapshot lokal) & utilitas Kenaikan Kelas otomatis (7→8, 8→9, 9→Lulus).
 */
object AcademicArchiveManager {
    private const val PREFS_NAME = "siadmin_academic_archive_prefs"
    private const val KEY_ARCHIVES = "archives_json"

    fun loadAll(context: Context): List<AcademicArchiveEntry> {
        val raw = prefs(context).getString(KEY_ARCHIVES, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i -> decode(arr.optJSONObject(i)) }
        }.getOrDefault(emptyList())
    }

    fun createArchive(
        context: Context,
        profile: TeacherProfile?,
        devices: List<TeachingDevice>,
        journals: List<TeachingJournal>,
        students: List<StudentRecord>,
        assessments: List<AssessmentRecord>,
        customLabel: String
    ): AcademicArchiveEntry {
        val ay = profile?.academicYear?.ifBlank { "2026/2027" } ?: "2026/2027"
        val sem = profile?.semester?.ifBlank { "Genap" } ?: "Genap"
        val timestamp = DateTimeUtil.nowDownloadTimestamp()
        val label = customLabel.trim().ifBlank { "Arsip $ay ($sem)" }

        val snapshot = JSONObject().apply {
            put("label", label)
            put("academicYear", ay)
            put("semester", sem)
            put("archivedAt", timestamp)
            put("deviceCount", devices.size)
            put("journalCount", journals.size)
            put("studentCount", students.size)
            put("assessmentCount", assessments.size)
            put("localBackup", LocalBackupManager.exportBackupJson(context))
        }.toString()

        val entry = AcademicArchiveEntry(
            label = label,
            academicYear = ay,
            semester = sem,
            archivedAt = timestamp,
            deviceCount = devices.size,
            journalCount = journals.size,
            studentCount = students.size,
            assessmentCount = assessments.size,
            snapshotJson = snapshot
        )
        val list = loadAll(context).toMutableList()
        list.add(0, entry)
        persist(context, list.take(12))
        return entry
    }

    fun delete(context: Context, id: String) {
        persist(context, loadAll(context).filterNot { it.id == id })
    }

    fun promotedClassGroup(oldGrade: Int, oldClassGroup: String): String {
        val trimmed = oldClassGroup.trim()
        return when (oldGrade) {
            7 -> trimmed.replaceFirst("VII", "VIII", ignoreCase = true)
                .replaceFirst("7", "8")
                .ifBlank { "VIII-A" }
            8 -> trimmed.replaceFirst("VIII", "IX", ignoreCase = true)
                .replaceFirst("8", "9")
                .ifBlank { "IX-A" }
            else -> trimmed
        }
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun persist(context: Context, list: List<AcademicArchiveEntry>) {
        val arr = JSONArray()
        list.forEach { a ->
            arr.put(
                JSONObject().apply {
                    put("id", a.id)
                    put("label", a.label)
                    put("academicYear", a.academicYear)
                    put("semester", a.semester)
                    put("archivedAt", a.archivedAt)
                    put("deviceCount", a.deviceCount)
                    put("journalCount", a.journalCount)
                    put("studentCount", a.studentCount)
                    put("assessmentCount", a.assessmentCount)
                    put("snapshotJson", a.snapshotJson)
                }
            )
        }
        prefs(context).edit().putString(KEY_ARCHIVES, arr.toString()).apply()
    }

    private fun decode(o: JSONObject?): AcademicArchiveEntry? {
        if (o == null) return null
        return AcademicArchiveEntry(
            id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
            label = o.optString("label", "Arsip"),
            academicYear = o.optString("academicYear", "2026/2027"),
            semester = o.optString("semester", "Genap"),
            archivedAt = o.optString("archivedAt", "-"),
            deviceCount = o.optInt("deviceCount", 0),
            journalCount = o.optInt("journalCount", 0),
            studentCount = o.optInt("studentCount", 0),
            assessmentCount = o.optInt("assessmentCount", 0),
            snapshotJson = o.optString("snapshotJson", "{}")
        )
    }
}
