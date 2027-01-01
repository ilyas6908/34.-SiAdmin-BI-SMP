package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PhotoLibrary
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.GraduateDimension
import com.example.core.GraduateObservationRecord
import com.example.core.GraduateProfileStore
import com.example.core.MasteryLevel
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.print.SupervisionAndExamPdfExporter
import com.example.ui.theme.StatusReadyContainer
import com.example.ui.theme.StatusReadyGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GraduateProfileSheet(
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var records by remember { mutableStateOf(GraduateProfileStore.loadAll(context)) }
    var selectedStudentId by remember(students) { mutableStateOf(students.firstOrNull()?.id.orEmpty()) }
    var manualName by remember { mutableStateOf("") }
    var selectedDimension by remember { mutableStateOf(GraduateDimension.KOMUNIKASI) }
    var selectedLevel by remember { mutableStateOf(MasteryLevel.BSH) }
    var note by remember { mutableStateOf("") }
    var attachedPhotoFile by remember { mutableStateOf("") }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val saved = GraduateProfileStore.savePhoto(context, uri)
            if (saved != null) {
                attachedPhotoFile = saved
                onNotify("Foto karya siswa berhasil dilampirkan.")
            } else {
                onNotify("Gagal memproses foto karya siswa.")
            }
        }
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("8 Dimensi Profil Lulusan", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Catatan observasi karakter & portofolio karya siswa sesuai ketentuan Pembelajaran Mendalam Kemendikdasmen.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (students.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    students.forEach { st ->
                        FilterChip(
                            selected = selectedStudentId == st.id,
                            onClick = { selectedStudentId = st.id },
                            label = { Text("${st.fullName} (${st.classGroup})") }
                        )
                    }
                }
            } else {
                OutlinedTextField(
                    value = manualName,
                    onValueChange = { manualName = it },
                    label = { Text("Nama Peserta Didik") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Text("Pilih Dimensi (Kemendikdasmen)", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GraduateDimension.entries.forEach { dim ->
                    FilterChip(
                        selected = selectedDimension == dim,
                        onClick = { selectedDimension = dim },
                        label = { Text(dim.shortLabel, maxLines = 1) }
                    )
                }
            }
            Text(selectedDimension.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)

            Text("Tingkat Capaian", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MasteryLevel.entries.forEach { lvl ->
                    FilterChip(
                        selected = selectedLevel == lvl,
                        onClick = { selectedLevel = lvl },
                        label = { Text("${lvl.code} (${lvl.label})", fontSize = 11.sp) }
                    )
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Catatan Observasi / Bukti Perilaku") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (attachedPhotoFile.isBlank()) "Foto Karya" else "Foto Siap ✓")
                }
                Button(
                    onClick = {
                        val st = students.firstOrNull { it.id == selectedStudentId }
                        val sName = st?.fullName ?: manualName.trim()
                        if (sName.isBlank()) {
                            onNotify("Pilih atau ketik nama siswa terlebih dahulu.")
                            return@Button
                        }
                        GraduateProfileStore.upsert(
                            context,
                            GraduateObservationRecord(
                                studentId = st?.id.orEmpty(),
                                studentName = sName,
                                classGroup = st?.classGroup ?: "VIII-A",
                                dimension = selectedDimension.name,
                                level = selectedLevel.name,
                                note = note.trim(),
                                photoFileName = attachedPhotoFile
                            )
                        )
                        records = GraduateProfileStore.loadAll(context)
                        note = ""
                        manualName = ""
                        attachedPhotoFile = ""
                        onNotify("Observasi 8 Dimensi Lulusan disimpan.")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("graduate_save_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Simpan")
                }
            }

            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Riwayat (${records.size})", style = MaterialTheme.typography.titleSmall)
                OutlinedButton(
                    onClick = {
                        SupervisionAndExamPdfExporter.printGraduateProfilePortfolio(context, profile, records)
                        onNotify("Menyiapkan cetak PDF Portofolio 8 Dimensi Lulusan...")
                    },
                    enabled = records.isNotEmpty(),
                    modifier = Modifier.testTag("graduate_print_pdf_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Cetak PDF")
                }
            }

            records.forEach { rec ->
                val dim = GraduateDimension.fromRaw(rec.dimension)
                val lvl = MasteryLevel.fromRaw(rec.level)
                val photoBmp = remember(rec.photoFileName) { GraduateProfileStore.loadPhoto(context, rec.photoFileName) }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (photoBmp != null) {
                            Image(
                                bitmap = photoBmp.asImageBitmap(),
                                contentDescription = "Bukti karya ${rec.studentName}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(52.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${rec.studentName} (${rec.classGroup})", style = MaterialTheme.typography.titleSmall)
                            Text(dim.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            if (rec.note.isNotBlank()) Text(rec.note, style = MaterialTheme.typography.bodySmall)
                            Surface(shape = RoundedCornerShape(6.dp), color = StatusReadyContainer) {
                                Text(
                                    "${lvl.code} • ${lvl.label}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StatusReadyGreen,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                GraduateProfileStore.delete(context, rec)
                                records = GraduateProfileStore.loadAll(context)
                            }
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
