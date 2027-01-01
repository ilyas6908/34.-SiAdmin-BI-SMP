package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint as AndroidPaint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.DateTimeUtil
import com.example.core.ParentMeetingRecord
import com.example.core.ParentMeetingStore
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.print.Build14PdfExporter
import java.util.UUID

private data class StrokeSegment(val points: List<Offset>)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentMeetingSheet(
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var records by remember { mutableStateOf(ParentMeetingStore.loadAll(context)) }
    var showForm by remember { mutableStateOf(records.isEmpty()) }

    val meetingTypes = remember { listOf("Konsultasi Sekolah", "Home Visit", "Panggilan Wali") }
    var meetingType by remember { mutableStateOf(meetingTypes.first()) }
    var selectedStudent by remember { mutableStateOf(students.firstOrNull()) }
    var studentName by remember { mutableStateOf(selectedStudent?.fullName.orEmpty()) }
    var classGroup by remember { mutableStateOf(selectedStudent?.classGroup ?: "VII-A") }
    var parentName by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var followUp by remember { mutableStateOf("") }

    var parentSigBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var teacherSigBitmap by remember { mutableStateOf<Bitmap?>(null) }
    // null = closed, "parent" / "teacher" = dedicated non-scrolling signature dialog
    var activeSignatureTarget by remember { mutableStateOf<String?>(null) }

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
                Icon(Icons.Rounded.Handshake, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.weight(1f)) {
                    Text("Catatan Wali Murid & TTD Digital", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Dokumentasi konsultasi/home visit dengan tanda tangan layar penuh anti-geser & berita acara PDF.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = { showForm = !showForm },
                    modifier = Modifier.testTag("toggle_meeting_form_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (showForm) "Daftar" else "Baru")
                }
            }

            if (showForm) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    meetingTypes.forEach { mt ->
                        FilterChip(
                            selected = meetingType == mt,
                            onClick = { meetingType = mt },
                            label = { Text(mt) }
                        )
                    }
                }

                if (students.isNotEmpty()) {
                    Text("Pilih Siswa Cepat", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        students.take(25).forEach { st ->
                            FilterChip(
                                selected = selectedStudent?.id == st.id,
                                onClick = {
                                    selectedStudent = st
                                    studentName = st.fullName
                                    classGroup = st.classGroup
                                },
                                label = { Text("${st.fullName.substringBefore(" ")} (${st.classGroup})") }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = studentName,
                        onValueChange = { studentName = it },
                        label = { Text("Nama Siswa *") },
                        singleLine = true,
                        modifier = Modifier.weight(0.68f)
                    )
                    OutlinedTextField(
                        value = classGroup,
                        onValueChange = { classGroup = it },
                        label = { Text("Rombel") },
                        singleLine = true,
                        modifier = Modifier.weight(0.32f)
                    )
                }
                OutlinedTextField(
                    value = parentName,
                    onValueChange = { parentName = it },
                    label = { Text("Nama Orang Tua / Wali *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text("Topik Pertemuan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("Ringkasan Hasil Konsultasi") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = followUp,
                    onValueChange = { followUp = it },
                    label = { Text("Kesepakatan & Tindak Lanjut") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                SignaturePreviewCard(
                    title = "Tanda Tangan Orang Tua / Wali",
                    bitmap = parentSigBitmap,
                    testTag = "open_parent_sig_pad_button",
                    onOpenPad = { activeSignatureTarget = "parent" },
                    onClear = { parentSigBitmap = null }
                )

                SignaturePreviewCard(
                    title = "Tanda Tangan Guru Bahasa Indonesia",
                    bitmap = teacherSigBitmap,
                    testTag = "open_teacher_sig_pad_button",
                    onOpenPad = { activeSignatureTarget = "teacher" },
                    onClear = { teacherSigBitmap = null }
                )

                Button(
                    onClick = {
                        if (studentName.isBlank() || parentName.isBlank()) {
                            onNotify("Nama siswa dan nama orang tua/wali wajib diisi.")
                            return@Button
                        }
                        val id = UUID.randomUUID().toString()
                        val parentSigFile = parentSigBitmap?.let { bmp ->
                            ParentMeetingStore.saveSignatureBitmap(context, id, "parent", bmp)
                        }.orEmpty()
                        val teacherSigFile = teacherSigBitmap?.let { bmp ->
                            ParentMeetingStore.saveSignatureBitmap(context, id, "teacher", bmp)
                        }.orEmpty()

                        val record = ParentMeetingRecord(
                            id = id,
                            meetingType = meetingType,
                            dateDisplay = DateTimeUtil.todayDisplayLong(),
                            studentName = studentName.trim(),
                            classGroup = classGroup.trim().ifBlank { "VII-A" },
                            parentName = parentName.trim(),
                            topic = topic.trim().ifBlank { "Perkembangan Belajar" },
                            summary = summary.trim(),
                            followUp = followUp.trim(),
                            parentSignatureFile = parentSigFile,
                            teacherSignatureFile = teacherSigFile
                        )
                        ParentMeetingStore.upsert(context, record)
                        records = ParentMeetingStore.loadAll(context)
                        parentSigBitmap = null
                        teacherSigBitmap = null
                        topic = ""; summary = ""; followUp = ""; parentName = ""
                        showForm = false
                        onNotify("Berita acara pertemuan tersimpan. Siap dicetak PDF.")
                    },
                    modifier = Modifier.fillMaxWidth().testTag("save_parent_meeting_button")
                ) {
                    Text("Simpan Berita Acara & TTD")
                }
            } else {
                if (records.isEmpty()) {
                    Text(
                        "Belum ada catatan pertemuan wali murid. Ketuk tombol + Baru untuk menambahkan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    records.forEach { rec ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = rec.meetingType,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(rec.dateDisplay, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text("${rec.studentName} (${rec.classGroup}) — Wali: ${rec.parentName}", style = MaterialTheme.typography.titleSmall)
                                Text("Topik: ${rec.topic}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                val hasParentSig = rec.parentSignatureFile.isNotBlank()
                                val hasTeacherSig = rec.teacherSignatureFile.isNotBlank()
                                Text(
                                    text = "TTD Digital: Ortu ${if (hasParentSig) "✓" else "—"} • Guru ${if (hasTeacherSig) "✓" else "—"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                HorizontalDivider()
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    OutlinedButton(
                                        onClick = {
                                            Build14PdfExporter.printParentMeetingMinutes(context, profile, rec)
                                            onNotify("Menyiapkan berita acara PDF bertanda tangan...")
                                        }
                                    ) {
                                        Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Cetak PDF")
                                    }
                                    IconButton(
                                        onClick = {
                                            ParentMeetingStore.delete(context, rec)
                                            records = ParentMeetingStore.loadAll(context)
                                            onNotify("Catatan pertemuan dihapus.")
                                        }
                                    ) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus berita acara", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
        }
    }

    if (activeSignatureTarget != null) {
        val isParent = activeSignatureTarget == "parent"
        SignatureCaptureDialog(
            title = if (isParent) "Tanda Tangan Orang Tua / Wali" else "Tanda Tangan Guru Bahasa Indonesia",
            onCancel = { activeSignatureTarget = null },
            onSave = { bmp ->
                if (isParent) parentSigBitmap = bmp else teacherSigBitmap = bmp
                activeSignatureTarget = null
            }
        )
    }
}

@Composable
private fun SignaturePreviewCard(
    title: String,
    bitmap: Bitmap?,
    testTag: String,
    onOpenPad: () -> Unit,
    onClear: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Rounded.Draw, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(title, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
            if (bitmap != null) {
                TextButton(onClick = onClear) { Text("Hapus") }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .background(Color.White, RoundedCornerShape(12.dp))
                .border(
                    width = 1.dp,
                    color = if (bitmap != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(12.dp)
                )
                .clickable(onClick = onOpenPad)
                .testTag(testTag),
            contentAlignment = Alignment.Center
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(82.dp)
                        .padding(horizontal = 12.dp)
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Draw, contentDescription = null, tint = Color(0xFF6B7280), modifier = Modifier.size(18.dp))
                    Text(
                        text = "Ketuk untuk membuka kanvas tanda tangan",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF6B7280)
                    )
                }
            }
        }
    }
}

@Composable
private fun SignatureCaptureDialog(
    title: String,
    onCancel: () -> Unit,
    onSave: (Bitmap) -> Unit
) {
    val strokes = remember { mutableStateListOf<StrokeSegment>() }
    var padSize by remember { mutableStateOf(IntSize(480, 220)) }

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Draw, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Area gambar terkunci (tidak tergeser scroll). Goreskan tanda tangan dengan jari.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .background(Color.White, RoundedCornerShape(14.dp))
                        .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        .onSizeChanged { padSize = it }
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { start ->
                                    strokes.add(StrokeSegment(listOf(start)))
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val lastIdx = strokes.lastIndex
                                    if (lastIdx >= 0) {
                                        val clamped = Offset(
                                            change.position.x.coerceIn(0f, padSize.width.toFloat()),
                                            change.position.y.coerceIn(0f, padSize.height.toFloat())
                                        )
                                        strokes[lastIdx] = StrokeSegment(strokes[lastIdx].points + clamped)
                                    }
                                }
                            )
                        }
                ) {
                    if (strokes.isEmpty()) {
                        Text(
                            text = "Tanda tangan di dalam kotak ini",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF9AA3B2),
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    Canvas(modifier = Modifier.fillMaxWidth().height(220.dp)) {
                        // Subtle baseline
                        drawLine(
                            color = Color(0xFFE5E7EB),
                            start = Offset(24f, size.height * 0.78f),
                            end = Offset(size.width - 24f, size.height * 0.78f),
                            strokeWidth = 2f
                        )
                        strokes.forEach { seg ->
                            if (seg.points.size >= 2) {
                                val path = Path().apply {
                                    moveTo(seg.points.first().x, seg.points.first().y)
                                    seg.points.drop(1).forEach { lineTo(it.x, it.y) }
                                }
                                drawPath(
                                    path = path,
                                    color = Color(0xFF12243F),
                                    style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            } else if (seg.points.size == 1) {
                                drawCircle(color = Color(0xFF12243F), radius = 2.5f, center = seg.points.first())
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = { strokes.clear() }, modifier = Modifier.weight(1f)) {
                        Text("Ulangi")
                    }
                    OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                        Text("Batal")
                    }
                    Button(
                        onClick = {
                            val bmp = renderStrokesToBitmap(strokes, padSize)
                            onSave(bmp)
                        },
                        enabled = strokes.isNotEmpty(),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Pakai")
                    }
                }
            }
        }
    }
}

private fun renderStrokesToBitmap(strokes: List<StrokeSegment>, srcSize: IntSize): Bitmap {
    val targetW = 480
    val targetH = 180
    val bmp = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
    bmp.eraseColor(AndroidColor.WHITE)
    val canvas = AndroidCanvas(bmp)
    val paint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#12243F")
        strokeWidth = 5f
        style = AndroidPaint.Style.STROKE
        strokeCap = AndroidPaint.Cap.ROUND
        strokeJoin = AndroidPaint.Join.ROUND
    }
    val sx = targetW.toFloat() / srcSize.width.coerceAtLeast(1)
    val sy = targetH.toFloat() / srcSize.height.coerceAtLeast(1)
    strokes.forEach { seg ->
        if (seg.points.size >= 2) {
            val path = android.graphics.Path()
            path.moveTo(seg.points.first().x * sx, seg.points.first().y * sy)
            seg.points.drop(1).forEach { pt ->
                path.lineTo(pt.x * sx, pt.y * sy)
            }
            canvas.drawPath(path, paint)
        }
    }
    return bmp
}
