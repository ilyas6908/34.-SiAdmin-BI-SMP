package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.print.Build21PdfExporter
import com.example.print.Build22PdfExporter

/**
 * Modal lembar cetak Label Nama Meja, Nomor Bangku (12/hal. A4) & Denah Pengawas Ruang Ujian (v2.21).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamSeatingRoomSheet(
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val availableGroups = remember(students) {
        students.map { it.classGroup }.filter { it.isNotBlank() }.distinct().sorted()
    }
    var selectedGroup by remember { mutableStateOf("SEMUA") }
    var examName by remember { mutableStateOf("Sumatif Akhir Semester Bahasa Indonesia") }
    var roomName by remember { mutableStateOf("Ruang Ujian 01") }
    var cols by remember { mutableIntStateOf(4) }
    var includeRoomMap by remember { mutableStateOf(true) }

    val targetStudents = remember(students, selectedGroup) {
        val base = if (selectedGroup == "SEMUA") students else students.filter { it.classGroup == selectedGroup }
        base.sortedWith(compareBy({ it.classGroup }, { it.fullName }))
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Label Nama Meja & Denah Ruang Ujian",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Cetak 12 kartu label nama meja & nomor bangku siap gunting per halaman A4 lengkap opsi denah pengawas ruang ujian berkop resmi.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = examName,
                onValueChange = { examName = it },
                label = { Text("Nama Ujian / Asesmen") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("desk_label_exam_input")
            )
            OutlinedTextField(
                value = roomName,
                onValueChange = { roomName = it },
                label = { Text("Nama / Nomor Ruang Ujian") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("desk_label_room_input")
            )

            if (availableGroups.isNotEmpty()) {
                Text("Filter Rombel / Kelas", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedGroup == "SEMUA",
                        onClick = { selectedGroup = "SEMUA" },
                        label = { Text("Semua (${students.size})") },
                        modifier = Modifier.testTag("desk_label_group_all")
                    )
                    availableGroups.forEach { grp ->
                        val count = students.count { it.classGroup == grp }
                        FilterChip(
                            selected = selectedGroup == grp,
                            onClick = { selectedGroup = grp },
                            label = { Text("$grp ($count)") },
                            modifier = Modifier.testTag("desk_label_group_${grp.replace(" ", "_").lowercase()}")
                        )
                    }
                }
            }

            Text("Jumlah Kolom Bangku (pada Denah Ruang)", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(2, 3, 4, 5).forEach { col ->
                    FilterChip(
                        selected = cols == col,
                        onClick = { cols = col },
                        label = { Text("$col Kolom") },
                        modifier = Modifier.testTag("desk_label_cols_$col")
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Sertakan Denah Pengawas Ruang",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Text(
                            text = "Tambahkan halaman terakhir berisi peta duduk & blok tanda tangan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Switch(
                        checked = includeRoomMap,
                        onCheckedChange = { includeRoomMap = it },
                        modifier = Modifier.testTag("desk_label_include_map_switch")
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                val pages = if (targetStudents.isEmpty()) 1 else (targetStudents.size + 11) / 12
                val totalPages = pages + if (includeRoomMap && targetStudents.isNotEmpty()) 1 else 0
                Text(
                    text = if (targetStudents.isEmpty()) {
                        "Belum ada data siswa pada filter ini. Tambahkan siswa terlebih dahulu di tab Nilai agar label terisi otomatis."
                    } else {
                        "Pratinjau cetak: ${targetStudents.size} siswa → $pages halaman label meja (12 kartu/hal. A4)${if (includeRoomMap) " + 1 halaman denah pengawas" else ""} = $totalPages halaman."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Button(
                onClick = {
                    val safeRoom = roomName.trim().ifBlank { "Ruang Ujian 01" }
                    val safeExam = examName.trim().ifBlank { "Asesmen Bahasa Indonesia" }
                    if (targetStudents.isEmpty()) {
                        onNotify("Data siswa kosong. Tambahkan siswa terlebih dahulu di menu Nilai.")
                        return@Button
                    }
                    Build21PdfExporter.printDeskLabelsAndRoomPdf(
                        context = context,
                        profile = profile,
                        students = targetStudents,
                        examName = safeExam,
                        roomName = safeRoom,
                        cols = cols,
                        includeRoomMap = includeRoomMap
                    )
                    onNotify("Menyiapkan PDF label meja & denah ($safeRoom)...")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("desk_label_print_button")
            ) {
                Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cetak Label Meja & Denah (PDF A4)")
            }

            OutlinedButton(
                onClick = {
                    val safeRoom = roomName.trim().ifBlank { "Ruang Ujian 01" }
                    val safeExam = examName.trim().ifBlank { "Asesmen Bahasa Indonesia" }
                    if (targetStudents.isEmpty()) {
                        onNotify("Data siswa kosong. Tambahkan siswa terlebih dahulu di menu Nilai.")
                        return@OutlinedButton
                    }
                    Build22PdfExporter.printExamAttendanceAndMinutesPdf(
                        context = context,
                        profile = profile,
                        students = targetStudents,
                        examName = safeExam,
                        roomName = safeRoom
                    )
                    onNotify("Menyiapkan Daftar Hadir & Berita Acara ($safeRoom)...")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("desk_label_print_attendance_ba_button")
            ) {
                Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cetak Daftar Hadir & Berita Acara (2 Hal. A4)")
            }

            Spacer(modifier = Modifier.padding(bottom = 16.dp))
        }
    }
}
