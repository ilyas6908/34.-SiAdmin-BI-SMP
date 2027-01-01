package com.example.core

import android.content.Context
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.provider.OpenableColumns
import com.example.data.DeviceCategory
import com.example.data.findActivity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.Locale
import java.util.UUID

data class ImportedPdfDevice(
    val id: String = UUID.randomUUID().toString(),
    val grade: Int = 7,
    val category: String = DeviceCategory.MODUL_AJAR.name,
    val semester: String = "Ganjil",
    val title: String,
    val originalFileName: String,
    val storedFileName: String,
    val fileSizeBytes: Long,
    val pageCount: Int,
    val importedAtDisplay: String
)

/**
 * Penyimpanan lokal file PDF asli Perangkat Ajar Kelas 7, 8, dan 9.
 * Menyalin stream biner secara mentah TANPA kompresi atau perubahan apa pun
 * sehingga kualitas vektor, teks, dan ukuran asli berkas tetap 100% utuh.
 */
object ImportedPdfStore {
    const val PREFS_NAME = "siadmin_imported_pdfs_prefs"
    const val KEY_PDFS = "imported_pdfs_json"
    private const val PDF_DIR = "imported_pdfs"

    fun loadAll(context: Context): List<ImportedPdfDevice> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_PDFS, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val stored = o.optString("storedFileName")
                if (stored.isBlank()) return@mapNotNull null
                ImportedPdfDevice(
                    id = o.optString("id", UUID.randomUUID().toString()),
                    grade = o.optInt("grade", 7),
                    category = o.optString("category", DeviceCategory.MODUL_AJAR.name),
                    semester = o.optString("semester", "Ganjil"),
                    title = o.optString("title", "Dokumen PDF"),
                    originalFileName = o.optString("originalFileName", "perangkat.pdf"),
                    storedFileName = stored,
                    fileSizeBytes = o.optLong("fileSizeBytes", 0L),
                    pageCount = o.optInt("pageCount", 1).coerceAtLeast(1),
                    importedAtDisplay = o.optString("importedAtDisplay", "")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun resolveFile(context: Context, entry: ImportedPdfDevice): File =
        File(pdfDir(context), entry.storedFileName)

    /**
     * Impor berkas PDF dari URI (SAF OpenDocument) secara byte-for-byte tanpa kompresi.
     */
    fun importOriginalPdf(
        context: Context,
        sourceUri: Uri,
        grade: Int,
        category: String,
        semester: String,
        customTitle: String = ""
    ): Result<ImportedPdfDevice> = runCatching {
        val originalName = queryDisplayName(context, sourceUri)
            ?.takeIf { it.isNotBlank() }
            ?: "Perangkat_Kelas_${grade}.pdf"
        val cleanTitle = customTitle.trim().ifBlank {
            originalName.removeSuffix(".pdf").removeSuffix(".PDF")
                .replace('_', ' ')
                .replace('-', ' ')
                .trim()
                .ifBlank { "Perangkat Kelas $grade" }
        }
        val id = UUID.randomUUID().toString()
        val storedFileName = "raw_${grade}_${id.take(12)}.pdf"
        val destFile = File(pdfDir(context), storedFileName)

        // Salin byte asli secara mentah tanpa kompresi apa pun
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            FileOutputStream(destFile).use { output ->
                input.copyTo(output, bufferSize = 64 * 1024)
                output.flush()
            }
        } ?: throw IllegalStateException("Tidak dapat membuka berkas PDF yang dipilih.")

        val bytes = destFile.length()
        if (bytes <= 0L) {
            destFile.delete()
            throw IllegalStateException("Berkas PDF kosong atau tidak terbaca.")
        }

        // Hitung jumlah halaman asli tanpa memodifikasi berkas
        val pages = runCatching {
            ParcelFileDescriptor.open(destFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer -> renderer.pageCount }
            }
        }.getOrElse {
            destFile.delete()
            throw IllegalStateException("Berkas yang dipilih bukan PDF valid atau terkunci kata sandi.")
        }.coerceAtLeast(1)

        val item = ImportedPdfDevice(
            id = id,
            grade = grade.coerceIn(7, 9),
            category = category,
            semester = semester,
            title = cleanTitle,
            originalFileName = originalName,
            storedFileName = storedFileName,
            fileSizeBytes = bytes,
            pageCount = pages,
            importedAtDisplay = DateTimeUtil.nowDownloadTimestamp()
        )
        persist(context, listOf(item) + loadAll(context))
        item
    }

    fun updateMetadata(context: Context, updated: ImportedPdfDevice) {
        val list = loadAll(context).map { if (it.id == updated.id) updated else it }
        persist(context, list)
    }

    fun delete(context: Context, entry: ImportedPdfDevice) {
        runCatching { resolveFile(context, entry).delete() }
        persist(context, loadAll(context).filterNot { it.id == entry.id })
    }

    fun copyOriginalToUri(context: Context, entry: ImportedPdfDevice, destUri: Uri): Boolean = runCatching {
        val src = resolveFile(context, entry)
        if (!src.exists()) return false
        context.contentResolver.openOutputStream(destUri)?.use { out ->
            FileInputStream(src).use { input ->
                input.copyTo(out, bufferSize = 64 * 1024)
                out.flush()
            }
        } ?: return false
        true
    }.getOrDefault(false)

    /**
     * Cetak / Ekspor stream berkas PDF asli tanpa re-encode / tanpa kompresi ulang.
     */
    fun printOriginalPdf(context: Context, entry: ImportedPdfDevice) {
        val activity = context.findActivity() ?: return
        val file = resolveFile(context, entry)
        if (!file.exists()) return
        val printManager = activity.getSystemService(Context.PRINT_SERVICE) as PrintManager
        printManager.print(
            entry.originalFileName.ifBlank { "${entry.title}.pdf" },
            object : PrintDocumentAdapter() {
                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes?,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback?,
                    extras: Bundle?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback?.onLayoutCancelled(); return
                    }
                    callback?.onLayoutFinished(
                        PrintDocumentInfo.Builder(entry.originalFileName.ifBlank { "perangkat.pdf" })
                            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                            .setPageCount(entry.pageCount)
                            .build(),
                        true
                    )
                }

                override fun onWrite(
                    pages: Array<out PageRange>?,
                    destination: ParcelFileDescriptor?,
                    cancellationSignal: CancellationSignal?,
                    callback: WriteResultCallback?
                ) {
                    try {
                        destination?.fileDescriptor?.let { fd ->
                            FileInputStream(file).use { input ->
                                FileOutputStream(fd).use { output ->
                                    input.copyTo(output, bufferSize = 64 * 1024)
                                    output.flush()
                                }
                            }
                        }
                        callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                    } catch (e: Exception) {
                        callback?.onWriteFailed(e.localizedMessage)
                    }
                }
            },
            null
        )
    }

    fun formatBytes(bytes: Long): String {
        if (bytes < 1024L) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return String.format(Locale("id", "ID"), "%.1f KB", kb)
        val mb = kb / 1024.0
        return String.format(Locale("id", "ID"), "%.2f MB", mb)
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
    }.getOrNull()

    private fun pdfDir(context: Context): File =
        File(context.filesDir, PDF_DIR).apply { if (!exists()) mkdirs() }

    private fun persist(context: Context, list: List<ImportedPdfDevice>) {
        val arr = JSONArray()
        list.forEach { d ->
            arr.put(
                JSONObject().apply {
                    put("id", d.id)
                    put("grade", d.grade)
                    put("category", d.category)
                    put("semester", d.semester)
                    put("title", d.title)
                    put("originalFileName", d.originalFileName)
                    put("storedFileName", d.storedFileName)
                    put("fileSizeBytes", d.fileSizeBytes)
                    put("pageCount", d.pageCount)
                    put("importedAtDisplay", d.importedAtDisplay)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_PDFS, arr.toString()).apply()
    }
}
