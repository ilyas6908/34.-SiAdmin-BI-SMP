package com.example.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class ExamBeritaAcaraRecord(
    val id: String = UUID.randomUUID().toString(),
    val docType: String = "BERITA_ACARA", // BERITA_ACARA | SURAT_TUGAS
    val letterNumber: String = "",
    val examType: String = "Sumatif Akhir Semester (SAS)",
    val subjectName: String = "Bahasa Indonesia",
    val classGroup: String = "VII-A",
    val roomName: String = "Ruang 01",
    val dateDisplay: String = "",
    val timeRange: String = "07.30 – 09.30 WIB",
    val proctor1Name: String = "",
    val proctor1Nip: String = "",
    val proctor2Name: String = "",
    val proctor2Nip: String = "",
    val totalExpected: Int = 0,
    val totalPresent: Int = 0,
    val totalAbsent: Int = 0,
    val absentNotes: String = "",
    val incidentNotes: String = "Pelaksanaan berjalan tertib, aman, dan lancar.",
    val assigneeName: String = "",
    val assigneeNip: String = "",
    val taskRole: String = "Pengawas Ruang Ujian",
    val taskBasis: String = "Keputusan Kepala Sekolah tentang Pelaksanaan Ujian Semester"
)

/**
 * Penyimpanan lokal arsip Berita Acara Ujian & Surat Tugas Pengawas/Panitia.
 */
object ExamAdminStore {
    const val PREFS_NAME = "siadmin_exam_admin_prefs"
    const val KEY_DOCS = "exam_admin_docs_json"

    fun loadAll(context: Context): List<ExamBeritaAcaraRecord> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_DOCS, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                ExamBeritaAcaraRecord(
                    id = o.optString("id", UUID.randomUUID().toString()),
                    docType = o.optString("docType", "BERITA_ACARA"),
                    letterNumber = o.optString("letterNumber"),
                    examType = o.optString("examType"),
                    subjectName = o.optString("subjectName", "Bahasa Indonesia"),
                    classGroup = o.optString("classGroup"),
                    roomName = o.optString("roomName"),
                    dateDisplay = o.optString("dateDisplay"),
                    timeRange = o.optString("timeRange"),
                    proctor1Name = o.optString("proctor1Name"),
                    proctor1Nip = o.optString("proctor1Nip"),
                    proctor2Name = o.optString("proctor2Name"),
                    proctor2Nip = o.optString("proctor2Nip"),
                    totalExpected = o.optInt("totalExpected", 0),
                    totalPresent = o.optInt("totalPresent", 0),
                    totalAbsent = o.optInt("totalAbsent", 0),
                    absentNotes = o.optString("absentNotes"),
                    incidentNotes = o.optString("incidentNotes"),
                    assigneeName = o.optString("assigneeName"),
                    assigneeNip = o.optString("assigneeNip"),
                    taskRole = o.optString("taskRole"),
                    taskBasis = o.optString("taskBasis")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, doc: ExamBeritaAcaraRecord) {
        val updated = (listOf(doc) + loadAll(context).filterNot { it.id == doc.id }).take(30)
        persist(context, updated)
    }

    fun delete(context: Context, id: String) {
        persist(context, loadAll(context).filterNot { it.id == id })
    }

    private fun persist(context: Context, list: List<ExamBeritaAcaraRecord>) {
        val arr = JSONArray()
        list.forEach { d ->
            arr.put(
                JSONObject().apply {
                    put("id", d.id)
                    put("docType", d.docType)
                    put("letterNumber", d.letterNumber)
                    put("examType", d.examType)
                    put("subjectName", d.subjectName)
                    put("classGroup", d.classGroup)
                    put("roomName", d.roomName)
                    put("dateDisplay", d.dateDisplay)
                    put("timeRange", d.timeRange)
                    put("proctor1Name", d.proctor1Name)
                    put("proctor1Nip", d.proctor1Nip)
                    put("proctor2Name", d.proctor2Name)
                    put("proctor2Nip", d.proctor2Nip)
                    put("totalExpected", d.totalExpected)
                    put("totalPresent", d.totalPresent)
                    put("totalAbsent", d.totalAbsent)
                    put("absentNotes", d.absentNotes)
                    put("incidentNotes", d.incidentNotes)
                    put("assigneeName", d.assigneeName)
                    put("assigneeNip", d.assigneeNip)
                    put("taskRole", d.taskRole)
                    put("taskBasis", d.taskBasis)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_DOCS, arr.toString()).apply()
    }
}
