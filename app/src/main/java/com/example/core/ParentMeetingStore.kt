package com.example.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class ParentMeetingRecord(
    val id: String = UUID.randomUUID().toString(),
    val meetingType: String = "Konsultasi Sekolah", // Konsultasi Sekolah | Home Visit | Panggilan Wali
    val dateDisplay: String = DateTimeUtil.todayDisplayLong(),
    val studentName: String,
    val classGroup: String,
    val parentName: String,
    val topic: String,
    val summary: String,
    val followUp: String,
    val parentSignatureFile: String = "",
    val teacherSignatureFile: String = ""
)

/**
 * Penyimpanan lokal catatan pertemuan wali murid/home visit beserta berkas tanda tangan digital PNG.
 */
object ParentMeetingStore {
    const val PREFS_NAME = "siadmin_parent_meeting_prefs"
    const val KEY_RECORDS = "parent_meetings_json"
    private const val SIG_DIR = "meeting_signatures"

    fun loadAll(context: Context): List<ParentMeetingRecord> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_RECORDS, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                ParentMeetingRecord(
                    id = o.optString("id", UUID.randomUUID().toString()),
                    meetingType = o.optString("meetingType", "Konsultasi Sekolah"),
                    dateDisplay = o.optString("dateDisplay", ""),
                    studentName = o.optString("studentName"),
                    classGroup = o.optString("classGroup", "VII-A"),
                    parentName = o.optString("parentName"),
                    topic = o.optString("topic"),
                    summary = o.optString("summary"),
                    followUp = o.optString("followUp"),
                    parentSignatureFile = o.optString("parentSignatureFile"),
                    teacherSignatureFile = o.optString("teacherSignatureFile")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun upsert(context: Context, record: ParentMeetingRecord) {
        val updated = (listOf(record) + loadAll(context).filterNot { it.id == record.id }).take(60)
        persist(context, updated)
    }

    fun delete(context: Context, record: ParentMeetingRecord) {
        if (record.parentSignatureFile.isNotBlank()) {
            runCatching { File(sigDir(context), record.parentSignatureFile).delete() }
        }
        if (record.teacherSignatureFile.isNotBlank()) {
            runCatching { File(sigDir(context), record.teacherSignatureFile).delete() }
        }
        persist(context, loadAll(context).filterNot { it.id == record.id })
    }

    fun saveSignatureBitmap(context: Context, recordId: String, role: String, bitmap: Bitmap): String {
        val fileName = "sig_${role}_${recordId.take(12)}.png"
        val file = File(sigDir(context), fileName)
        runCatching {
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                out.flush()
            }
        }
        return if (file.exists()) fileName else ""
    }

    fun loadSignatureBitmap(context: Context, fileName: String): Bitmap? {
        if (fileName.isBlank()) return null
        val file = File(sigDir(context), fileName)
        if (!file.exists()) return null
        return runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
    }

    private fun sigDir(context: Context): File =
        File(context.filesDir, SIG_DIR).apply { if (!exists()) mkdirs() }

    private fun persist(context: Context, list: List<ParentMeetingRecord>) {
        val arr = JSONArray()
        list.forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("meetingType", r.meetingType)
                    put("dateDisplay", r.dateDisplay)
                    put("studentName", r.studentName)
                    put("classGroup", r.classGroup)
                    put("parentName", r.parentName)
                    put("topic", r.topic)
                    put("summary", r.summary)
                    put("followUp", r.followUp)
                    put("parentSignatureFile", r.parentSignatureFile)
                    put("teacherSignatureFile", r.teacherSignatureFile)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_RECORDS, arr.toString()).apply()
    }
}
