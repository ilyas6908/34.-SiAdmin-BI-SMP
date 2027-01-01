package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.print.PrintAttributes
import android.print.PrintManager
import android.provider.MediaStore
import android.util.Base64
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.core.SchoolIdentity
import com.example.data.AssessmentRecord
import com.example.data.AssessmentType
import com.example.data.AttendanceStatus
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.ui.theme.InkBlueDeep
import org.json.JSONArray
import org.json.JSONObject

private const val LJK_ASSET_URL = "file:///android_asset/koreksi-ljk.html"
private const val LJK_BRIDGE_NAME = "LjkDownloadBridge"

private const val CLAUDE_DOWNLOAD_SHIM_JS = """
(function() {
  if (window.__siadminLjkShimInstalled) return;
  window.__siadminLjkShimInstalled = true;
  function abToBase64(buffer) {
    var bytes = new Uint8Array(buffer);
    var chunk = 0x8000;
    var parts = [];
    for (var i = 0; i < bytes.length; i += chunk) {
      parts.push(String.fromCharCode.apply(null, bytes.subarray(i, i + chunk)));
    }
    return btoa(parts.join(''));
  }
  function inferMime(name) {
    var ext = String(name || '').split('.').pop().toLowerCase();
    var map = {
      pdf: 'application/pdf',
      xlsx: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
      docx: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
      csv: 'text/csv;charset=utf-8',
      json: 'application/json;charset=utf-8',
      png: 'image/png',
      jpg: 'image/jpeg',
      jpeg: 'image/jpeg'
    };
    return map[ext] || 'application/octet-stream';
  }
  window.claude = {
    use: async function(cap) {
      if (cap !== 'downloads') return null;
      return {
        save: async function(opts) {
          var filename = (opts && opts.filename) ? String(opts.filename) : 'hasil-ljk.bin';
          var data = opts ? opts.data : '';
          var mime = inferMime(filename);
          var b64 = '';
          if (typeof data === 'string') {
            b64 = btoa(unescape(encodeURIComponent(data)));
          } else if (data instanceof Blob) {
            if (data.type) mime = data.type;
            var buf = await data.arrayBuffer();
            b64 = abToBase64(buf);
          } else if (data instanceof ArrayBuffer) {
            b64 = abToBase64(data);
          } else if (data && ArrayBuffer.isView(data)) {
            b64 = abToBase64(data.buffer.slice(data.byteOffset, data.byteOffset + data.byteLength));
          } else {
            b64 = btoa(unescape(encodeURIComponent(String(data || ''))));
          }
          if (window.LjkDownloadBridge && window.LjkDownloadBridge.saveBase64) {
            window.LjkDownloadBridge.saveBase64(filename, mime, b64);
          } else {
            throw { code: 'unavailable' };
          }
        }
      };
    }
  };
})();
"""

private class PendingSavePayload(
    val filename: String,
    val mimeType: String,
    val bytes: ByteArray
)

private class LjkDownloadBridge(
    private val context: Context,
    private val onRequestCreateDocument: (PendingSavePayload) -> Unit,
    private val onNotify: (String) -> Unit
) {
    @JavascriptInterface
    fun saveBase64(rawFilename: String?, rawMime: String?, base64Data: String?) {
        if (base64Data.isNullOrBlank()) {
            onNotify("Berkas unduhan kosong.")
            return
        }
        val safeName = sanitizeFilename(rawFilename)
        val mime = rawMime?.takeIf { it.isNotBlank() }?.substringBefore(";") ?: inferMimeType(safeName)
        val bytes = runCatching { Base64.decode(base64Data, Base64.DEFAULT) }.getOrNull()
        if (bytes == null || bytes.isEmpty()) {
            onNotify("Gagal mendekode berkas unduhan.")
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            saveToMediaStoreDownloads(safeName, mime, bytes)
        } else {
            onRequestCreateDocument(PendingSavePayload(safeName, mime, bytes))
        }
    }

    private fun saveToMediaStoreDownloads(filename: String, mime: String, bytes: ByteArray) {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, filename)
            put(MediaStore.Downloads.MIME_TYPE, mime)
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/SiAdmin-LJK")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
        }
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Downloads.EXTERNAL_CONTENT_URI
        } else {
            MediaStore.Files.getContentUri("external")
        }
        runCatching {
            val uri = resolver.insert(collection, values)
                ?: throw IllegalStateException("Tidak dapat membuat berkas di Downloads.")
            resolver.openOutputStream(uri)?.use { it.write(bytes) }
                ?: throw IllegalStateException("Tidak dapat menulis berkas.")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
        }.onSuccess {
            onNotify("Tersimpan di Downloads/SiAdmin-LJK/$filename")
        }.onFailure {
            onRequestCreateDocument(PendingSavePayload(filename, mime, bytes))
        }
    }

    private fun sanitizeFilename(raw: String?): String {
        val cleaned = raw.orEmpty()
            .trim()
            .substringAfterLast('/')
            .substringAfterLast('\\')
            .replace(Regex("[^a-zA-Z0-9._-]"), "_")
            .take(96)
        return cleaned.ifBlank { "rekap-ljk-${System.currentTimeMillis()}.bin" }
    }

    private fun inferMimeType(name: String): String {
        return when (name.substringAfterLast('.', "").lowercase()) {
            "pdf" -> "application/pdf"
            "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            "csv" -> "text/csv"
            "json" -> "application/json"
            "png" -> "image/png"
            "jpg", "jpeg" -> "image/jpeg"
            else -> "application/octet-stream"
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun KoreksiLjkEmbeddedSheet(
    profile: TeacherProfile?,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit,
    existingAssessments: List<AssessmentRecord> = emptyList(),
    students: List<StudentRecord> = emptyList(),
    onSaveAssessment: ((AssessmentRecord, () -> Unit) -> Unit)? = null
) {
    val context = LocalContext.current
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var filePathCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }
    var pendingSave by remember { mutableStateOf<PendingSavePayload?>(null) }
    var pendingWebPermission by remember { mutableStateOf<PermissionRequest?>(null) }

    val fileChooserLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val callback = filePathCallback
        filePathCallback = null
        if (callback == null) return@rememberLauncherForActivityResult
        val uris = extractSelectedUris(result.resultCode, result.data)
        callback.onReceiveValue(uris)
    }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { uri ->
        val payload = pendingSave
        pendingSave = null
        if (uri != null && payload != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { it.write(payload.bytes) }
            }.onSuccess {
                onNotify("Berkas tersimpan: ${payload.filename}")
            }.onFailure {
                onNotify("Gagal menyimpan ${payload.filename}.")
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val req = pendingWebPermission
        pendingWebPermission = null
        if (req != null) {
            if (granted) req.grant(req.resources) else req.deny()
        }
        if (!granted) {
            onNotify("Izin kamera ditolak. Anda tetap dapat memilih foto LJK dari galeri.")
        }
    }

    val bridge = remember(context) {
        LjkDownloadBridge(
            context = context,
            onRequestCreateDocument = { payload ->
                pendingSave = payload
                createDocumentLauncher.launch(payload.filename)
            },
            onNotify = { msg ->
                (webViewRef?.handler ?: android.os.Handler(android.os.Looper.getMainLooper())).post {
                    onNotify(msg)
                }
            }
        )
    }

    BackHandler(enabled = true) {
        val wv = webViewRef
        if (wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            onDismiss()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            filePathCallback?.onReceiveValue(null)
            filePathCallback = null
            pendingWebPermission?.deny()
            pendingWebPermission = null
            webViewRef?.apply {
                removeJavascriptInterface(LJK_BRIDGE_NAME)
                stopLoading()
                destroy()
            }
            webViewRef = null
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(InkBlueDeep)
                .navigationBarsPadding(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Deep Navy Header Bar
                Surface(
                    color = InkBlueDeep,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DocumentScanner,
                            contentDescription = null,
                            tint = Color(0xFFE6C875),
                            modifier = Modifier
                                .padding(start = 8.dp, end = 6.dp)
                                .size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Koreksi LJK Presisi",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFFAF6EE),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "by Ilyas • Lokal & Offline",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFE6C875),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (onSaveAssessment != null) {
                            IconButton(
                                onClick = {
                                    importLjkResultsToCloud(
                                        webView = webViewRef,
                                        profile = profile,
                                        students = students,
                                        existingAssessments = existingAssessments,
                                        onSaveAssessment = onSaveAssessment,
                                        onNotify = onNotify
                                    )
                                },
                                modifier = Modifier.testTag("ljk_embedded_import_cloud_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudUpload,
                                    contentDescription = "Impor hasil LJK ke Rekap Nilai Cloud",
                                    tint = Color(0xFF7FD1AE)
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                syncIdentityToLjkWebView(context, profile, webViewRef, onNotify)
                            },
                            modifier = Modifier.testTag("ljk_embedded_sync_identity_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sync,
                                contentDescription = "Sinkron identitas sekolah ke LJK",
                                tint = Color(0xFFE6C875)
                            )
                        }
                        IconButton(
                            onClick = {
                                webViewRef?.let { wv ->
                                    val pm = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                                    if (pm != null) {
                                        val adapter = wv.createPrintDocumentAdapter("Koreksi-LJK-SiAdmin")
                                        pm.print(
                                            "Koreksi LJK Presisi",
                                            adapter,
                                            PrintAttributes.Builder()
                                                .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                                                .build()
                                        )
                                    } else {
                                        onNotify("Layanan cetak PDF tidak tersedia.")
                                    }
                                }
                            },
                            modifier = Modifier.testTag("ljk_embedded_print_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Print,
                                contentDescription = "Cetak tampilan LJK ke PDF",
                                tint = Color(0xFFFAF6EE)
                            )
                        }
                        IconButton(
                            onClick = {
                                isLoading = true
                                webViewRef?.reload()
                            },
                            modifier = Modifier.testTag("ljk_embedded_reload_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Muat ulang Koreksi LJK",
                                tint = Color(0xFFFAF6EE)
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("ljk_embedded_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Tutup Koreksi LJK",
                                tint = Color(0xFFFAF6EE)
                            )
                        }
                    }
                }

                if (isLoading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    AndroidView(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("ljk_embedded_webview"),
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.apply {
                                    javaScriptEnabled = true
                                    domStorageEnabled = true
                                    databaseEnabled = true
                                    allowFileAccess = true
                                    allowContentAccess = true
                                    allowFileAccessFromFileURLs = false
                                    allowUniversalAccessFromFileURLs = false
                                    mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                    mediaPlaybackRequiresUserGesture = false
                                    useWideViewPort = true
                                    loadWithOverviewMode = true
                                    setSupportZoom(true)
                                    builtInZoomControls = false
                                }
                                addJavascriptInterface(bridge, LJK_BRIDGE_NAME)
                                webViewClient = object : WebViewClient() {
                                    override fun onPageStarted(
                                        view: WebView?,
                                        url: String?,
                                        favicon: android.graphics.Bitmap?
                                    ) {
                                        isLoading = true
                                        view?.evaluateJavascript(CLAUDE_DOWNLOAD_SHIM_JS, null)
                                    }

                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        isLoading = false
                                        view?.evaluateJavascript(CLAUDE_DOWNLOAD_SHIM_JS, null)
                                    }
                                }
                                webChromeClient = object : WebChromeClient() {
                                    override fun onShowFileChooser(
                                        webView: WebView?,
                                        filePathCallbackParam: ValueCallback<Array<Uri>>?,
                                        fileChooserParams: FileChooserParams?
                                    ): Boolean {
                                        filePathCallback?.onReceiveValue(null)
                                        filePathCallback = filePathCallbackParam
                                        val intent = runCatching {
                                            fileChooserParams?.createIntent()
                                        }.getOrNull() ?: Intent(Intent.ACTION_GET_CONTENT).apply {
                                            addCategory(Intent.CATEGORY_OPENABLE)
                                            type = "*/*"
                                        }
                                        if (fileChooserParams?.mode == FileChooserParams.MODE_OPEN_MULTIPLE) {
                                            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                                        }
                                        val chooser = Intent.createChooser(intent, "Pilih foto LJK atau berkas")
                                        return runCatching {
                                            fileChooserLauncher.launch(chooser)
                                            true
                                        }.getOrElse {
                                            filePathCallback?.onReceiveValue(null)
                                            filePathCallback = null
                                            onNotify("Tidak dapat membuka pemilih berkas.")
                                            false
                                        }
                                    }

                                    override fun onPermissionRequest(request: PermissionRequest?) {
                                        if (request == null) return
                                        val wantsCamera = request.resources.contains(PermissionRequest.RESOURCE_VIDEO_CAPTURE)
                                        if (!wantsCamera) {
                                            request.deny()
                                            return
                                        }
                                        val granted = ContextCompat.checkSelfPermission(
                                            ctx,
                                            Manifest.permission.CAMERA
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) {
                                            request.grant(request.resources)
                                        } else {
                                            pendingWebPermission = request
                                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                        }
                                    }
                                }
                                webViewRef = this
                                loadUrl(LJK_ASSET_URL)
                            }
                        }
                    )
                }
            }
        }
    }
}

private fun extractSelectedUris(resultCode: Int, data: Intent?): Array<Uri>? {
    if (resultCode != Activity.RESULT_OK || data == null) return null
    val clip = data.clipData
    if (clip != null && clip.itemCount > 0) {
        return Array(clip.itemCount) { i -> clip.getItemAt(i).uri }
    }
    val single = data.data ?: return null
    return arrayOf(single)
}

private fun syncIdentityToLjkWebView(
    context: Context,
    profile: TeacherProfile?,
    webView: WebView?,
    onNotify: (String) -> Unit
) {
    if (webView == null) {
        onNotify("Halaman LJK belum siap.")
        return
    }
    val eff = SchoolIdentity.effective(profile, context)
    val cfgJson = JSONObject().apply {
        put("sekolah", eff.schoolName)
        put("tp", eff.academicYear)
        put("sem", eff.semester)
        put("guru", eff.teacherName)
        put("nipG", eff.teacherNip)
        put("kepsek", eff.principalName)
        put("nipK", eff.principalNip)
    }.toString()
    val js = """
        (function() {
          try {
            var raw = localStorage.getItem('ljk1');
            var s = raw ? JSON.parse(raw) : {};
            s.cfg = s.cfg || {};
            var upd = $cfgJson;
            Object.keys(upd).forEach(function(k) { s.cfg[k] = upd[k]; });
            localStorage.setItem('ljk1', JSON.stringify(s));
            return 'OK';
          } catch (e) {
            return 'ERR';
          }
        })();
    """.trimIndent()
    webView.evaluateJavascript(js) { res ->
        if (res != null && res.contains("OK")) {
            onNotify("Identitas ${eff.schoolName} disinkronkan ke Koreksi LJK.")
            webView.reload()
        } else {
            onNotify("Gagal menyinkronkan identitas.")
        }
    }
}

private fun importLjkResultsToCloud(
    webView: WebView?,
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    existingAssessments: List<AssessmentRecord>,
    onSaveAssessment: (AssessmentRecord, () -> Unit) -> Unit,
    onNotify: (String) -> Unit
) {
    if (webView == null) {
        onNotify("Halaman Koreksi LJK belum siap.")
        return
    }
    val js = """
        (function() {
          try {
            var raw = localStorage.getItem('ljk1');
            if (!raw) return '[]';
            var s = JSON.parse(raw);
            return JSON.stringify(Array.isArray(s.hasil) ? s.hasil : []);
          } catch (e) {
            return 'ERR';
          }
        })();
    """.trimIndent()
    webView.evaluateJavascript(js) { rawResult ->
        val decoded = decodeEvaluateJsString(rawResult)
        if (decoded == null || decoded == "ERR") {
            onNotify("Gagal membaca hasil Koreksi LJK.")
            return@evaluateJavascript
        }
        val arr = runCatching { JSONArray(decoded) }.getOrNull()
        if (arr == null || arr.length() == 0) {
            onNotify("Belum ada hasil koreksi di Koreksi LJK Presisi.")
            return@evaluateJavascript
        }
        var imported = 0
        var skipped = 0
        val existingMarkers = existingAssessments.mapNotNull { rec ->
            Regex("\\[LJK:([^\\]]+)\\]").find(rec.notes)?.groupValues?.getOrNull(1)
        }.toSet()

        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val ljkId = o.optString("id").ifBlank { "${o.optString("nama")}_${o.optString("mapel")}_${o.optString("tgl")}" }
            if (existingMarkers.contains(ljkId)) {
                skipped += 1
                continue
            }
            val studentName = o.optString("nama").trim().ifBlank { "Siswa ${i + 1}" }
            val classGroup = o.optString("kelas").trim().ifBlank { "VII-A" }
            val gradeNum = when {
                classGroup.startsWith("IX", true) || classGroup.startsWith("9") -> 9
                classGroup.startsWith("VIII", true) || classGroup.startsWith("8") -> 8
                else -> 7
            }
            val matchedStudent = students.firstOrNull {
                it.fullName.trim().equals(studentName, ignoreCase = true)
            }
            val mapel = o.optString("mapel").ifBlank { "Bahasa Indonesia" }
            val asesmen = o.optString("as").ifBlank { "ASAS" }
            val scoreVal = when {
                o.has("fin") -> o.optDouble("fin", 0.0)
                o.optJSONObject("n") != null -> o.optJSONObject("n")!!.optDouble("tot", 0.0)
                else -> 0.0
            }.toInt().coerceIn(0, 100)
            val record = AssessmentRecord(
                studentId = matchedStudent?.id.orEmpty(),
                studentName = matchedStudent?.fullName ?: studentName,
                grade = matchedStudent?.grade ?: gradeNum,
                classGroup = matchedStudent?.classGroup ?: classGroup,
                semester = profile?.semester ?: "Ganjil",
                assessmentType = AssessmentType.Sumatif.name,
                title = "$asesmen $mapel (LJK Presisi)",
                score = scoreVal,
                attendanceStatus = AttendanceStatus.Hadir.name,
                notes = "Diimpor otomatis dari Koreksi LJK Presisi [LJK:$ljkId]"
            )
            onSaveAssessment(record) {}
            imported += 1
        }
        val msg = when {
            imported > 0 && skipped > 0 -> "Berhasil mengimpor $imported hasil LJK ke Cloud ($skipped duplikat dilewati)."
            imported > 0 -> "Berhasil mengimpor $imported hasil LJK ke Rekap Nilai Cloud!"
            else -> "Semua ($skipped) hasil LJK sudah ada di Rekap Nilai Cloud."
        }
        onNotify(msg)
    }
}

private fun decodeEvaluateJsString(raw: String?): String? {
    if (raw == null || raw == "null") return null
    return runCatching {
        if (raw.startsWith("\"") && raw.endsWith("\"")) {
            JSONObject("{\"v\":$raw}").getString("v")
        } else {
            raw
        }
    }.getOrNull()
}
