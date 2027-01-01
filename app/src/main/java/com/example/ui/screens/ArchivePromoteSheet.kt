package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AcademicArchiveManager
import com.example.data.AssessmentRecord
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.data.TeachingDevice
import com.example.data.TeachingJournal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArchivePromoteSheet(
    profile: TeacherProfile?,
    devices: List<TeachingDevice>,
    journals: List<TeachingJournal>,
    students: List<StudentRecord>,
    assessments: List<AssessmentRecord>,
    onSaveStudent: (StudentRecord, () -> Unit) -> Unit,
    onDeleteStudent: (String) -> Unit,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var archives by remember { mutableStateOf(AcademicArchiveManager.loadAll(context)) }
    var archiveLabel by remember {
        mutableStateOf("Arsip TA ${profile?.academicYear?.ifBlank { "2026/2027" } ?: "2026/2027"} (${profile?.semester ?: "Genap"})")
    }
    var showPromoteConfirm by remember { mutableStateOf(false) }

    val k7Count = students.count { it.grade == 7 }
    val k8Count = students.count { it.grade == 8 }
    val k9Count = students.count { it.grade == 9 }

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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Archive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Arsip & Kenaikan Kelas", style = MaterialTheme.typography.headlineSmall)
            }
            Text(
                "Simpan arsip tahun pelajaran sebelum melakukan kenaikan kelas otomatis (Kelas 7→8, Kelas 8→9, Kelas 9→Lulus).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = archiveLabel,
                onValueChange = { archiveLabel = it },
                label = { Text("Label Arsip Tahun Pelajaran") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    val created = AcademicArchiveManager.createArchive(
                        context = context,
                        profile = profile,
                        devices = devices,
                        journals = journals,
                        students = students,
                        assessments = assessments,
                        customLabel = archiveLabel
                    )
                    archives = AcademicArchiveManager.loadAll(context)
                    onNotify("Arsip \"${created.label}\" berhasil disimpan di perangkat.")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_academic_archive_button")
            ) {
                Icon(Icons.Rounded.Archive, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Simpan Arsip Saat Ini")
            }

            HorizontalDivider()
            Text("Kenaikan Kelas Otomatis (1 Klik)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("• Kelas 7 → Kelas 8: $k7Count siswa", style = MaterialTheme.typography.bodySmall)
                    Text("• Kelas 8 → Kelas 9: $k8Count siswa", style = MaterialTheme.typography.bodySmall)
                    Text("• Kelas 9 → Lulus (hapus dari daftar aktif): $k9Count siswa", style = MaterialTheme.typography.bodySmall)
                }
            }
            OutlinedButton(
                onClick = { showPromoteConfirm = true },
                enabled = students.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("promote_students_button")
            ) {
                Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Naikkan Kelas Semua Siswa")
            }

            if (archives.isNotEmpty()) {
                HorizontalDivider()
                Text("Daftar Arsip Tersimpan (${archives.size})", style = MaterialTheme.typography.titleSmall)
                archives.forEach { a ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(a.label, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${a.archivedAt} • ${a.studentCount} siswa • ${a.deviceCount} perangkat • ${a.journalCount} jurnal • ${a.assessmentCount} nilai",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = {
                                    AcademicArchiveManager.delete(context, a.id)
                                    archives = AcademicArchiveManager.loadAll(context)
                                }
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus arsip", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }

    if (showPromoteConfirm) {
        AlertDialog(
            onDismissRequest = { showPromoteConfirm = false },
            title = { Text("Konfirmasi Kenaikan Kelas") },
            text = {
                Text(
                    "Proses ini akan memperbarui daftar siswa di cloud:\n" +
                        "• $k7Count siswa Kelas 7 → Kelas 8\n" +
                        "• $k8Count siswa Kelas 8 → Kelas 9\n" +
                        "• $k9Count siswa Kelas 9 → Lulus (dihapus dari daftar aktif)\n\n" +
                        "Pastikan Anda sudah menekan \"Simpan Arsip Saat Ini\" atau Ekspor JSON terlebih dahulu."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        // Promote 8 -> 9 first, then 7 -> 8, then graduate 9
                        students.filter { it.grade == 8 }.forEach { st ->
                            onSaveStudent(
                                st.copy(
                                    grade = 9,
                                    classGroup = AcademicArchiveManager.promotedClassGroup(8, st.classGroup)
                                )
                            ) {}
                        }
                        students.filter { it.grade == 7 }.forEach { st ->
                            onSaveStudent(
                                st.copy(
                                    grade = 8,
                                    classGroup = AcademicArchiveManager.promotedClassGroup(7, st.classGroup)
                                )
                            ) {}
                        }
                        students.filter { it.grade == 9 }.forEach { st ->
                            onDeleteStudent(st.id)
                        }
                        showPromoteConfirm = false
                        onNotify("Kenaikan kelas otomatis selesai diproses.")
                    }
                ) {
                    Text("Ya, Naikkan Kelas")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPromoteConfirm = false }) { Text("Batal") }
            }
        )
    }
}
