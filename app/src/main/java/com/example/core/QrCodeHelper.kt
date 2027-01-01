package com.example.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import com.example.data.StudentRecord
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class QrScanLogEntry(
    val id: String = UUID.randomUUID().toString(),
    val studentId: String,
    val studentName: String,
    val classGroup: String,
    val codePayload: String,
    val mode: String, // "Presensi" | "Ujian"
    val roomOrNote: String,
    val dateIso: String,
    val timeDisplay: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

/**
 * Generator & pengurai payload QR resmi SiAdmin BI SMP menggunakan ZXing Core.
 * Format payload: SIADMIN|<studentId>|<nisn atau ->|<classGroup>
 */
object QrCodeHelper {
    const val PREFS_NAME = "siadmin_qr_scan_logs_prefs"
    const val KEY_LOGS = "scan_logs_json"
    private const val PREFIX = "SIADMIN"

    fun buildPayload(student: StudentRecord): String {
        val safeNisn = student.nisn.trim().ifBlank { "-" }
        val safeClass = student.classGroup.trim().ifBlank { "VII-A" }
        return "$PREFIX|${student.id}|$safeNisn|$safeClass"
    }

    fun generateQrBitmap(content: String, sizePx: Int = 240): Bitmap? {
        return runCatching {
            val hints = mapOf(
                EncodeHintType.MARGIN to 1,
                EncodeHintType.CHARACTER_SET to "UTF-8"
            )
            val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.RGB_565)
            for (y in 0 until sizePx) {
                for (x in 0 until sizePx) {
                    bmp.setPixel(x, y, if (matrix.get(x, y)) Color.BLACK else Color.WHITE)
                }
            }
            bmp
        }.getOrNull()
    }

    fun matchStudent(payload: String, students: List<StudentRecord>): StudentRecord? {
        val clean = payload.trim()
        if (clean.isBlank()) return null
        if (clean.startsWith("$PREFIX|")) {
            val parts = clean.split("|")
            val id = parts.getOrNull(1).orEmpty()
            val nisn = parts.getOrNull(2).orEmpty().takeIf { it != "-" }.orEmpty()
            if (id.isNotBlank()) {
                students.firstOrNull { it.id == id }?.let { return it }
            }
            if (nisn.isNotBlank()) {
                students.firstOrNull { it.nisn.equals(nisn, ignoreCase = true) }?.let { return it }
            }
        }
        // Fallback: match direct NISN, ID, or exact name
        return students.firstOrNull { it.nisn.isNotBlank() && it.nisn.equals(clean, ignoreCase = true) }
            ?: students.firstOrNull { it.id.equals(clean, ignoreCase = true) }
            ?: students.firstOrNull { it.fullName.equals(clean, ignoreCase = true) }
    }

    fun loadLogs(context: Context): List<QrScanLogEntry> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LOGS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                QrScanLogEntry(
                    id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                    studentId = o.optString("studentId"),
                    studentName = o.optString("studentName"),
                    classGroup = o.optString("classGroup"),
                    codePayload = o.optString("codePayload"),
                    mode = o.optString("mode", "Presensi"),
                    roomOrNote = o.optString("roomOrNote"),
                    dateIso = o.optString("dateIso"),
                    timeDisplay = o.optString("timeDisplay"),
                    createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                )
            }
        }.getOrDefault(emptyList()).sortedByDescending { it.createdAtMillis }
    }

    fun appendLog(context: Context, entry: QrScanLogEntry) {
        val list = loadLogs(context).toMutableList()
        list.add(0, entry)
        persist(context, list.take(250))
    }

    fun clearLogs(context: Context) {
        persist(context, emptyList())
    }

    private fun persist(context: Context, list: List<QrScanLogEntry>) {
        val arr = JSONArray()
        list.forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("id", e.id)
                    put("studentId", e.studentId)
                    put("studentName", e.studentName)
                    put("classGroup", e.classGroup)
                    put("codePayload", e.codePayload)
                    put("mode", e.mode)
                    put("roomOrNote", e.roomOrNote)
                    put("dateIso", e.dateIso)
                    put("timeDisplay", e.timeDisplay)
                    put("createdAtMillis", e.createdAtMillis)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LOGS, arr.toString())
            .apply()
    }
}
