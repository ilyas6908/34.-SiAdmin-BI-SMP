package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.core.DailyAttendanceStore
import com.example.core.DateTimeUtil
import com.example.core.QrCodeHelper
import com.example.core.QrScanLogEntry
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.print.Build17PdfExporter
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrAttendanceSheet(
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Pindai QR, 1=Kartu QR, 2=Log
    var scanMode by remember { mutableStateOf("Presensi") } // "Presensi" | "Ujian"
    var roomOrNote by remember { mutableStateOf("Ruang 01") }
    var examLabel by remember { mutableStateOf("SAS Ganjil 2026/2027") }
    var manualCode by remember { mutableStateOf("") }
    var lastStatus by remember { mutableStateOf<String?>(null) }
    var lastScanMillis by remember { mutableLongStateOf(0L) }
    var logs by remember { mutableStateOf(QrCodeHelper.loadLogs(context)) }

    val classGroups = remember(students) {
        students.map { it.classGroup }.filter { it.isNotBlank() }.distinct().sorted()
    }
    var selectedClass by remember(classGroups) { mutableStateOf(classGroups.firstOrNull() ?: "Semua") }
    val filteredStudents = remember(students, selectedClass) {
        if (selectedClass == "Semua" || classGroups.isEmpty()) students.sortedBy { it.fullName }
        else students.filter { it.classGroup.equals(selectedClass, true) }.sortedBy { it.fullName }
    }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCameraPermission = granted
        if (!granted) onNotify("Izin kamera ditolak. Anda tetap bisa memakai kode/NISN manual.")
    }

    fun recordPayload(payload: String) {
        val now = System.currentTimeMillis()
        if (now - lastScanMillis < 1800L) return
        val matched = QrCodeHelper.matchStudent(payload, students)
        if (matched == null) {
            lastStatus = "Kode tidak cocok dengan daftar siswa: ${payload.take(32)}"
            return
        }
        lastScanMillis = now
        val todayIso = DateTimeUtil.todayIso()
        val timeDisp = DateTimeUtil.nowDownloadTimestamp()
        if (scanMode == "Presensi") {
            DailyAttendanceStore.markSingleStatus(
                context = context,
                dateIso = todayIso,
                classGroup = matched.classGroup,
                studentId = matched.id,
                studentName = matched.fullName,
                statusCode = "H"
            )
        }
        QrCodeHelper.appendLog(
            context,
            QrScanLogEntry(
                studentId = matched.id,
                studentName = matched.fullName,
                classGroup = matched.classGroup,
                codePayload = payload,
                mode = scanMode,
                roomOrNote = roomOrNote.trim(),
                dateIso = todayIso,
                timeDisplay = timeDisp
            )
        )
        logs = QrCodeHelper.loadLogs(context)
        val msg = "✓ ${matched.fullName} (${matched.classGroup}) — ${if (scanMode == "Presensi") "Tercatat HADIR hari ini" else "Validasi $roomOrNote"}"
        lastStatus = msg
        onNotify(msg)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.weight(1f)) {
                    Text("Kartu QR Presensi & Ujian", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Pindai kamera offline (otomatis masuk Presensi Harian) atau cetak kartu QR 8/hal A4.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Pindai QR") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Kartu QR") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Log (${logs.size})") })
            }

            when (selectedTab) {
                0 -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Presensi", "Ujian").forEach { m ->
                            FilterChip(selected = scanMode == m, onClick = { scanMode = m }, label = { Text("Mode $m") })
                        }
                    }
                    OutlinedTextField(
                        value = roomOrNote,
                        onValueChange = { roomOrNote = it },
                        label = { Text(if (scanMode == "Presensi") "Keterangan Pertemuan" else "Ruang Ujian") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (hasCameraPermission) {
                        QrCameraPreview(
                            onCodeDetected = { code -> recordPayload(code) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                        )
                    } else {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text("Aktifkan kamera untuk memindai QR siswa secara langsung.", style = MaterialTheme.typography.bodySmall)
                                Button(
                                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                                    modifier = Modifier.testTag("grant_camera_qr_button")
                                ) {
                                    Text("Izinkan Kamera")
                                }
                            }
                        }
                    }

                    lastStatus?.let { status ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (status.startsWith("✓")) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (status.startsWith("✓")) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Text(status, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                            }
                        }
                    }

                    // Manual fallback
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = manualCode,
                            onValueChange = { manualCode = it },
                            label = { Text("Input Manual (NISN / Kode QR)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                if (manualCode.isNotBlank()) {
                                    lastScanMillis = 0L
                                    recordPayload(manualCode)
                                    manualCode = ""
                                }
                            },
                            modifier = Modifier.testTag("manual_qr_validate_button")
                        ) {
                            Text("Cek")
                        }
                    }
                }

                1 -> {
                    if (classGroups.isNotEmpty()) {
                        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(selected = selectedClass == "Semua", onClick = { selectedClass = "Semua" }, label = { Text("Semua (${students.size})") })
                            classGroups.forEach { rombel ->
                                FilterChip(selected = selectedClass == rombel, onClick = { selectedClass = rombel }, label = { Text(rombel) })
                            }
                        }
                    }
                    OutlinedTextField(value = examLabel, onValueChange = { examLabel = it }, label = { Text("Judul Kegiatan / Ujian") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = roomOrNote, onValueChange = { roomOrNote = it }, label = { Text("Label Ruang / Kelas") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                    Button(
                        onClick = {
                            Build17PdfExporter.printQrStudentCardsPdf(context, profile, filteredStudents, examLabel, roomOrNote)
                            onNotify("Menyiapkan PDF ${filteredStudents.size} Kartu QR...")
                        },
                        enabled = filteredStudents.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth().testTag("print_qr_cards_pdf_button")
                    ) {
                        Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Cetak ${filteredStudents.size} Kartu QR (8/Hal A4)")
                    }

                    // Preview first 3 cards
                    filteredStudents.take(3).forEach { st ->
                        val payload = remember(st.id, st.nisn, st.classGroup) { QrCodeHelper.buildPayload(st) }
                        val bmp = remember(payload) { QrCodeHelper.generateQrBitmap(payload, 160) }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                bmp?.let {
                                    Image(bitmap = it.asImageBitmap(), contentDescription = "QR ${st.fullName}", modifier = Modifier.size(60.dp))
                                } ?: Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(48.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(st.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${st.classGroup} • NISN: ${st.nisn.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall)
                                    Text(payload, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                2 -> {
                    if (logs.isEmpty()) {
                        Text("Belum ada riwayat pemindaian QR.", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                    } else {
                        OutlinedButton(
                            onClick = {
                                QrCodeHelper.clearLogs(context)
                                logs = emptyList()
                                onNotify("Log pemindaian dibersihkan.")
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Bersihkan Log")
                        }
                        logs.take(30).forEach { e ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("${e.studentName} (${e.classGroup}) • ${e.mode}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text("${e.roomOrNote.ifBlank { "-" }} • ${e.timeDisplay}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun QrCameraPreview(
    onCodeDetected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val executor = remember { Executors.newSingleThreadExecutor() }
    val reader = remember {
        MultiFormatReader().apply {
            setHints(mapOf(DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE)))
        }
    }

    DisposableEffect(Unit) {
        onDispose { executor.shutdown() }
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
        modifier = modifier
    ) {
        Box {
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        runCatching {
                            val provider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().also {
                                it.surfaceProvider = previewView.surfaceProvider
                            }
                            val analysis = ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()
                                .also { imgAnalysis ->
                                    imgAnalysis.setAnalyzer(executor) { imageProxy ->
                                        try {
                                            val buffer = imageProxy.planes[0].buffer
                                            val data = ByteArray(buffer.remaining())
                                            buffer.get(data)
                                            val source = PlanarYUVLuminanceSource(
                                                data,
                                                imageProxy.width,
                                                imageProxy.height,
                                                0,
                                                0,
                                                imageProxy.width,
                                                imageProxy.height,
                                                false
                                            )
                                            val binary = BinaryBitmap(HybridBinarizer(source))
                                            val result = reader.decodeWithState(binary)
                                            val text = result?.text
                                            if (!text.isNullOrBlank()) {
                                                ContextCompat.getMainExecutor(context).execute {
                                                    onCodeDetected(text)
                                                }
                                            }
                                        } catch (_: Exception) {
                                            // Frame without QR code
                                        } finally {
                                            reader.reset()
                                            imageProxy.close()
                                        }
                                    }
                                }
                            provider.unbindAll()
                            provider.bindToLifecycle(
                                lifecycleOwner,
                                CameraSelector.DEFAULT_BACK_CAMERA,
                                preview,
                                analysis
                            )
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                    previewView
                },
                modifier = Modifier.fillMaxWidth().height(220.dp)
            )
        }
    }
}
