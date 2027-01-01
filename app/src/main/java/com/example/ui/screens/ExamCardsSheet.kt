package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.print.Build13PdfExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamCardsSheet(
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val classGroups = remember(students) {
        students.map { it.classGroup }.filter { it.isNotBlank() }.distinct().sorted()
    }
    var selectedClass by remember(classGroups) {
        mutableStateOf(classGroups.firstOrNull() ?: "Semua")
    }
    var examTitle by remember { mutableStateOf("SAS Ganjil 2026/2027") }
    var roomName by remember { mutableStateOf("Ruang 01") }
    var numberPrefix by remember { mutableStateOf("27-07") }

    val targetStudents = remember(students, selectedClass) {
        val list = if (selectedClass == "Semua" || classGroups.isEmpty()) students
        else students.filter { it.classGroup.equals(selectedClass, ignoreCase = true) }
        list.sortedBy { it.fullName.lowercase() }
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Badge, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text("Kartu Peserta Ujian (PDF)", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Otomatis cetak 8 kartu siap gunting per halaman A4 lengkap nomor peserta & garis potong.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (classGroups.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedClass == "Semua",
                        onClick = { selectedClass = "Semua" },
                        label = { Text("Semua (${students.size})") }
                    )
                    classGroups.forEach { rombel ->
                        FilterChip(
                            selected = selectedClass == rombel,
                            onClick = { selectedClass = rombel },
                            label = { Text("$rombel (${students.count { it.classGroup == rombel }})") }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = examTitle,
                onValueChange = { examTitle = it },
                label = { Text("Nama Ujian (mis. SAS Ganjil 2026/2027)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = roomName,
                    onValueChange = { roomName = it },
                    label = { Text("Ruang Ujian") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = numberPrefix,
                    onValueChange = { numberPrefix = it },
                    label = { Text("Awalan No.") },
                    singleLine = true,
                    modifier = Modifier.weight(0.75f)
                )
            }

            val previewStudent = targetStudents.firstOrNull()
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "PRATINJAU KARTU • $examTitle",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = previewStudent?.fullName ?: "Belum ada data siswa",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "No. Peserta: ${numberPrefix.ifBlank { "27-01" }}-001  •  NISN: ${previewStudent?.nisn?.ifBlank { "-" } ?: "-"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Rombel: ${previewStudent?.classGroup ?: selectedClass}  •  Ruang: $roomName  •  Total ${targetStudents.size} kartu",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = {
                    if (targetStudents.isEmpty()) {
                        onNotify("Daftar siswa masih kosong.")
                        return@Button
                    }
                    Build13PdfExporter.printExamParticipantCards(
                        context = context,
                        profile = profile,
                        examTitle = examTitle.ifBlank { "Ujian Semester" },
                        roomPrefix = roomName.ifBlank { "Ruang 01" },
                        classGroup = selectedClass,
                        numberPrefix = numberPrefix.ifBlank { "27-01" },
                        students = targetStudents
                    )
                    onNotify("Menyiapkan cetak ${targetStudents.size} kartu peserta ujian PDF...")
                },
                enabled = targetStudents.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("print_exam_cards_pdf_button")
            ) {
                Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Cetak Kartu Peserta PDF (${targetStudents.size} Siswa)")
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
